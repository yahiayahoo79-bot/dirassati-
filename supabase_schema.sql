-- دراستي: قاعدة البيانات الأساسية
-- نفّذ هذا الملف كاملاً من Supabase > SQL Editor > New query

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text,
  full_name text,
  school_stream text,
  exam_date date,
  plan text not null default 'free' check (plan in ('free','premium')),
  premium_until timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.student_data (
  user_id uuid primary key references auth.users(id) on delete cascade,
  payload jsonb not null default '{}'::jsonb,
  updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;
alter table public.student_data enable row level security;

-- حماية حقول الاشتراك: لا يستطيع الطالب إنشاء/ترقية ملفه بنفسه.
revoke insert, update on public.profiles from authenticated;
grant update (email, full_name, school_stream, exam_date, updated_at)
  on public.profiles to authenticated;

drop policy if exists "read own profile" on public.profiles;
create policy "read own profile" on public.profiles
for select to authenticated using (auth.uid() = id);

drop policy if exists "insert own profile" on public.profiles;
create policy "insert own profile" on public.profiles
for insert to authenticated with check (auth.uid() = id);

drop policy if exists "update own profile fields" on public.profiles;
create policy "update own profile fields" on public.profiles
for update to authenticated
using (auth.uid() = id)
with check (auth.uid() = id);

drop policy if exists "read own student data" on public.student_data;
create policy "read own student data" on public.student_data
for select to authenticated using (auth.uid() = user_id);

drop policy if exists "insert own student data" on public.student_data;
create policy "insert own student data" on public.student_data
for insert to authenticated with check (auth.uid() = user_id);

drop policy if exists "update own student data" on public.student_data;
create policy "update own student data" on public.student_data
for update to authenticated
using (auth.uid() = user_id)
with check (auth.uid() = user_id);

-- إنشاء ملف شخصي تلقائياً عند التسجيل.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  insert into public.profiles (id, email)
  values (new.id, new.email)
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute procedure public.handle_new_user();

-- مهم: لا تمنح المستخدم صلاحية تعديل plan أو premium_until.
-- ترقية طالب إلى Premium تتم من لوحة الإدارة فقط بعد التحقق من الدفع.

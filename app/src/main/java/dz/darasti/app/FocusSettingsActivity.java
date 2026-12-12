package dz.darasti.app;

import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class FocusSettingsActivity extends Activity {
    private final ArrayList<CheckBox> checks = new ArrayList<>();
    private SharedPreferences prefs;
    private LinearLayout list;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("darasti_focus", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setPadding(20,18,20,24); root.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this); title.setText("جلسة التركيز"); title.setTextSize(24); title.setTypeface(null, Typeface.BOLD); title.setTextColor(0xFF006233); root.addView(title);
        TextView info = new TextView(this); info.setText("اختر التطبيقات التي تريد حجبها أثناء المراجعة. لا يعمل الحجب إلا بعد تفعيل خدمة دراستي من إعدادات إمكانية الوصول."); info.setTextSize(15); root.addView(info);
        Button access = new Button(this); access.setText("1 ـ تفعيل خدمة دراستي من إمكانية الوصول"); access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(access);
        TextView sub = new TextView(this); sub.setText("2 ـ اختر التطبيقات المراد حجبها"); sub.setTypeface(null, Typeface.BOLD); sub.setPadding(0,18,0,4); root.addView(sub);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); root.addView(list);
        loadApps();
        TextView durationLabel = new TextView(this); durationLabel.setText("3 ـ مدة جلسة التركيز"); durationLabel.setPadding(0,16,0,4); root.addView(durationLabel);
        Spinner duration = new Spinner(this); ArrayList<String> durations = new ArrayList<>(); for(int m=30;m<=600;m+=30) durations.add(m<60?m+" دقيقة":(m%60==0?(m/60)+" ساعة":(m/60)+" ساعة و"+(m%60)+" دقيقة"));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, durations); duration.setAdapter(adapter); root.addView(duration);
        Button start = new Button(this); start.setText("بدء جلسة التركيز"); start.setTextColor(0xFFFFFFFF); start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF006233)); start.setOnClickListener(v -> {
            HashSet<String> selected = new HashSet<>(); for(CheckBox c:checks) if(c.isChecked()) selected.add((String)c.getTag());
            if(selected.isEmpty()){ Toast.makeText(this,"اختر تطبيقاً واحداً على الأقل",Toast.LENGTH_SHORT).show(); return; }
            int mins=(duration.getSelectedItemPosition()+1)*30;
            prefs.edit().putStringSet("blocked",selected).putLong("until",System.currentTimeMillis()+mins*60_000L).apply();
            Toast.makeText(this,"بدأت جلسة التركيز. يمكنك العودة إلى دراستي.",Toast.LENGTH_LONG).show(); finish();
        }); root.addView(start);
        Button stop = new Button(this); stop.setText("إيقاف جلسة التركيز الحالية"); stop.setOnClickListener(v -> { prefs.edit().putLong("until",0).apply(); finish(); }); root.addView(stop);
        TextView note = new TextView(this); note.setText("ملاحظة: الحجب اختياري ويعتمد على خدمة إمكانية الوصول التي تفعّلها بنفسك. يمكنك إيقاف الجلسة من هذه الصفحة أو تعطيل الخدمة من إعدادات الهاتف."); note.setTextSize(12); note.setPadding(0,16,0,0); root.addView(note);
        scroll.addView(root); setContentView(scroll);
    }
    private void loadApps(){
        PackageManager pm=getPackageManager(); Intent i=new Intent(Intent.ACTION_MAIN,null); i.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> apps=pm.queryIntentActivities(i,0); Collections.sort(apps,(a,b)->String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
        Set<String> old=prefs.getStringSet("blocked",Collections.emptySet());
        for(android.content.pm.ResolveInfo ri:apps){ String pkg=ri.activityInfo.packageName; if(pkg.equals(getPackageName())) continue;
            CheckBox c=new CheckBox(this); c.setText(ri.loadLabel(pm)); c.setTag(pkg); c.setChecked(old.contains(pkg)); list.addView(c); checks.add(c);
        }
    }
}

package dz.darasti.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.WindowManager;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.content.SharedPreferences;
import android.view.WindowManager.LayoutParams;
import java.util.Set;

public class FocusAccessibilityService extends AccessibilityService {
    private WindowManager wm; private View overlay; private String shownFor=""; private final Handler handler=new Handler(Looper.getMainLooper()); private Runnable expiryCheck;
    @Override public void onServiceConnected(){ super.onServiceConnected(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); }
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event==null || event.getPackageName()==null) return;
        String pkg=event.getPackageName().toString(); if(pkg.equals(getPackageName())) { hide(); return; }
        SharedPreferences p=getSharedPreferences("darasti_focus",MODE_PRIVATE); long until=p.getLong("until",0); Set<String> blocked=p.getStringSet("blocked",java.util.Collections.emptySet());
        if(System.currentTimeMillis()>=until){ hide(); return; }
        if(blocked.contains(pkg)) show(until); else hide();
    }
    private void show(long until){
        if(wm==null) wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        if(overlay!=null){ update(until); return; }
        LinearLayout panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setGravity(Gravity.CENTER); panel.setPadding(34,36,34,36); panel.setBackgroundColor(Color.rgb(6,38,22));
        TextView title=new TextView(this); title.setText("وقت المراجعة 🌿"); title.setTextColor(Color.WHITE); title.setTextSize(27); title.setTypeface(null,Typeface.BOLD); title.setGravity(Gravity.CENTER); panel.addView(title);
        TextView msg=new TextView(this); msg.setText("هذا التطبيق ضمن قائمة الحجب التي اخترتها. ارجع إلى دراستي وأكمل جلستك."); msg.setTextColor(Color.WHITE); msg.setTextSize(17); msg.setGravity(Gravity.CENTER); msg.setPadding(0,18,0,18); panel.addView(msg);
        TextView time=new TextView(this); time.setTag("time"); time.setTextColor(0xFF9BE0B5); time.setTextSize(20); time.setGravity(Gravity.CENTER); panel.addView(time); updateTime(time,until);
        Button back=new Button(this); back.setText("العودة إلى الشاشة الرئيسية"); back.setOnClickListener(v->{ hide(); performGlobalAction(GLOBAL_ACTION_HOME); }); panel.addView(back);
        overlay=panel; expiryCheck=()->{ if(overlay!=null){ SharedPreferences pref=getSharedPreferences("darasti_focus",MODE_PRIVATE); long end=pref.getLong("until",0); if(System.currentTimeMillis()>=end) hide(); else { View tv=overlay.findViewWithTag("time"); if(tv instanceof TextView) updateTime((TextView)tv,end); handler.postDelayed(expiryCheck,1000); } } }; handler.removeCallbacks(expiryCheck); handler.postDelayed(expiryCheck,1000); LayoutParams lp=new LayoutParams(-1,-1,LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,LayoutParams.FLAG_LAYOUT_IN_SCREEN|LayoutParams.FLAG_FULLSCREEN,android.graphics.PixelFormat.TRANSLUCENT); lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
        try{wm.addView(overlay,lp); shownFor="blocked";}catch(Exception e){overlay=null;}
    }
    private void update(long until){ if(overlay!=null){ View t=overlay.findViewWithTag("time"); if(t instanceof TextView) updateTime((TextView)t,until); } }
    private void updateTime(TextView t,long until){ long sec=Math.max(0,(until-System.currentTimeMillis())/1000); t.setText("الوقت المتبقي: "+(sec/3600)+"س "+((sec%3600)/60)+"د"); }
    private void hide(){ if(expiryCheck!=null) handler.removeCallbacks(expiryCheck); if(overlay!=null){try{wm.removeView(overlay);}catch(Exception ignored){} overlay=null; shownFor="";} }
    @Override public void onInterrupt(){hide();}
    @Override public void onDestroy(){hide();super.onDestroy();}
}

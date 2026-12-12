package dz.darasti.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.View;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF3F7F4);
        Button focus = new Button(this);
        focus.setText("إعداد جلسة التركيز وحجب التطبيقات");
        focus.setTextColor(0xFFFFFFFF);
        focus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF006233));
        focus.setOnClickListener(v -> startActivity(new android.content.Intent(this, FocusSettingsActivity.class)));
        root.addView(focus, new LinearLayout.LayoutParams(-1, -2));
        WebView web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("file:///android_asset/index.html");
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }
    @Override public void onBackPressed() { super.onBackPressed(); }
}

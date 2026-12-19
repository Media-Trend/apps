package com.mediatrend.daftar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
  private WebView web;
  private SharedPreferences sp;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    sp = getSharedPreferences("daftar", MODE_PRIVATE);
    web = new WebView(this);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(true);
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    web.setBackgroundColor(Color.parseColor("#F6F1E5"));
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        String u = r.getUrl().toString();
        if (u.startsWith("file://")) return false;
        if (u.contains("k=")) { openLink(u); return true; }
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (Exception e) {}
        return true;
      }
    });
    setContentView(web, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    String token = sp.getString("token", "");
    if (token == null || token.isEmpty()) askLink();
    else load(token);
  }

  private void load(String token) {
    web.loadUrl("file:///android_asset/index.html#k=" + token);
  }

  private void openLink(String url) {
    String token = "";
    int i = url.indexOf("k=");
    if (i >= 0) {
      token = url.substring(i + 2);
      int amp = token.indexOf('&');
      if (amp >= 0) token = token.substring(0, amp);
    }
    if (token.isEmpty()) { askLink(); return; }
    sp.edit().putString("token", token).apply();
    load(token);
  }

  private void askLink() {
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(48, 24, 48, 8);
    TextView t1 = new TextView(this);
    t1.setText("افتح اللينك اللي جالك على الواتس وانسخه والصقه هنا مرة واحدة بس.");
    t1.setTextSize(15);
    box.addView(t1);
    final EditText in = new EditText(this);
    in.setHint("https://...");
    in.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
    box.addView(in);
    new AlertDialog.Builder(this)
      .setTitle("لينكك الشخصي")
      .setView(box)
      .setCancelable(false)
      .setPositiveButton("تمام", (d, w) -> {
        String v = in.getText().toString().trim();
        if (v.contains("k=")) openLink(v); else askLink();
      })
      .show();
  }

  @Override public void onBackPressed() {
    if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
}

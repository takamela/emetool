package com.hbx.fbtool;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String HOME    = "https://www.facebook.com/";
    private static final String SIGNUP  = "https://www.facebook.com/r.php";
    private static final String TWOFA   = "https://accountscenter.facebook.com/password_and_security/two_factor";

    private static final String UA_MOBILE  = "Mozilla/5.0 (Linux; Android 13; SM-G991B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    private static final String UA_DESKTOP = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private WebView web;
    private EditText urlBar;
    private ProgressBar bar;
    private boolean desktop = false;

    private int dp(int v) { return Math.round(getResources().getDisplayMetrics().density * v); }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        // ---------- title row ----------
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setPadding(dp(14), dp(12), dp(10), dp(6));

        TextView title = new TextView(this);
        title.setText("EME Team");
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#111827"));
        titleRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button uaBtn = new Button(this);
        uaBtn.setAllCaps(false);
        uaBtn.setText("UA: Mobile");
        uaBtn.setTextSize(11f);
        uaBtn.setOnClickListener(v -> {
            desktop = !desktop;
            uaBtn.setText(desktop ? "UA: Desktop" : "UA: Mobile");
            web.getSettings().setUserAgentString(desktop ? UA_DESKTOP : UA_MOBILE);
            web.reload();
        });
        titleRow.addView(uaBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        root.addView(titleRow);

        // ---------- url row ----------
        LinearLayout urlRow = new LinearLayout(this);
        urlRow.setOrientation(LinearLayout.HORIZONTAL);
        urlRow.setGravity(Gravity.CENTER_VERTICAL);
        urlRow.setPadding(dp(10), 0, dp(10), dp(8));

        urlBar = new EditText(this);
        urlBar.setSingleLine(true);
        urlBar.setTextSize(12f);
        urlBar.setHint(HOME);
        urlBar.setText(HOME);
        urlBar.setPadding(dp(10), dp(6), dp(10), dp(6));
        urlBar.setBackgroundColor(Color.parseColor("#F3F4F6"));
        urlRow.addView(urlBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button go = new Button(this);
        go.setAllCaps(false);
        go.setText("GO");
        go.setTextSize(12f);
        go.setOnClickListener(v -> {
            String u = urlBar.getText().toString().trim();
            if (!u.startsWith("http")) u = "https://" + u;
            web.loadUrl(u);
        });
        urlRow.addView(go, new LinearLayout.LayoutParams(dp(56), dp(40)));
        root.addView(urlRow);

        // ---------- action buttons ----------
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setPadding(dp(6), 0, dp(6), dp(8));

        addBtn(btnRow, "Create", "#1D4ED8", v -> web.loadUrl(SIGNUP));
        addBtn(btnRow, "Cookies", "#2563EB", v -> {
            CookieManager cm = CookieManager.getInstance();
            cm.flush();
            String c = cm.getCookie("https://www.facebook.com/");
            if (c == null || c.isEmpty()) c = cm.getCookie(HOME);
            copy("Cookies", c);
        });
        addBtn(btnRow, "Token", "#3B82F6", v -> grabToken());
        addBtn(btnRow, "2FA", "#1E40AF", v -> web.loadUrl(TWOFA));
        addBtn(btnRow, "Clear", "#0F172A", v -> clearAll());

        root.addView(btnRow);

        // ---------- progress ----------
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));

        // ---------- webview ----------
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setUserAgentString(UA_MOBILE);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                v.loadUrl(url);
                return true;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int p) {
                bar.setProgress(p);
                bar.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
            }
            @Override
            public void onReceivedTitle(WebView v, String t) {
                if (t != null && !t.isEmpty() && v.getUrl() != null) urlBar.setText(v.getUrl());
            }
        });

        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        web.loadUrl(HOME);
    }

    private void addBtn(LinearLayout parent, String label, String hex, View.OnClickListener l) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(11f);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor(hex));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        parent.addView(b);
    }

    private void grabToken() {
        String js = "(function(){try{"
                + "var h=document.documentElement.innerHTML;"
                + "var m=h.match(/\"DTSGInitialData\",\\[\\],\\{\"token\":\"([^\"]+)\"/);"
                + "if(m)return m[1];"
                + "var i=document.querySelector('input[name=\"fb_dtsg\"]');"
                + "if(i&&i.value)return i.value;"
                + "var m2=h.match(/name=\"fb_dtsg\" value=\"([^\"]+)\"/);"
                + "if(m2)return m2[1];"
                + "return '';}catch(e){return '';}})()";

        web.evaluateJavascript(js, value -> copy("Token", unq(value)));
    }

    private void clearAll() {
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(null);
        cm.flush();
        WebStorage.getInstance().deleteAllData();
        web.clearCache(true);
        web.clearHistory();
        web.clearFormData();
        web.loadUrl(HOME);
        toast("History & Cache Cleared!");
    }

    private static String unq(String s) {
        if (s == null) return "";
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length() - 1);
        return s.replace("\\\"", "\"").replace("\\/", "/").replace("\\\\", "\\");
    }

    private void copy(String label, String text) {
        if (text == null || text.trim().isEmpty()) {
            toast(label + " not found — login first");
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText(label, text));
        toast(label + " copied (" + text.length() + " chars)");
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
  }

package com.rafi.antibrsr30;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

public class AiWebActivity extends Activity {
    private WebView webView;
    private ProgressBar progressBar;
    private boolean desktop = false;
    private int curZoom = 85;
    private ValueCallback<Uri[]> uploadCb;
    private static final int REQ_AI_UPLOAD = 771;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private GradientDrawable pill(String hex) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(hex));
        g.setCornerRadius(dp(12));
        return g;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        curZoom = DevConfigStore.getDefaultZoomPct(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#05130E"));
        root.setFitsSystemWindows(true);
        if (Build.VERSION.SDK_INT >= 20) {
            root.setOnApplyWindowInsetsListener((v, in) -> {
                v.setPadding(0, in.getSystemWindowInsetTop(), 0, in.getSystemWindowInsetBottom());
                return in;
            });
        }

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setBackgroundColor(Color.parseColor("#0A1F17"));
        top.setPadding(dp(7), dp(8), dp(7), dp(6));
        top.addView(mkBtn("◀ ব্যাক", "#E11D48", v -> finish()));

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        bar.addView(mkBtn("✨ Gemini", "#0284C7", v -> webView.loadUrl("https://gemini.google.com/")));
        bar.addView(mkBtn("🤖 ChatGPT", "#10B981", v -> webView.loadUrl("https://chatgpt.com/")));
        bar.addView(mkBtn("🧠 Claude", "#D97706", v -> webView.loadUrl("https://claude.ai/")));
        bar.addView(mkBtn("⚡ Grok", "#7C3AED", v -> webView.loadUrl("https://grok.com/")));
        bar.addView(mkBtn("🔍 DeepSeek", "#2563EB", v -> webView.loadUrl("https://chat.deepseek.com/")));
        bar.addView(mkBtn("🌐 Perplexity", "#0D9488", v -> webView.loadUrl("https://www.perplexity.ai/")));
        bar.addView(mkBtn("💬 Poe", "#6366F1", v -> webView.loadUrl("https://poe.com/")));
        bar.addView(mkBtn("🪟 Copilot", "#0369A1", v -> webView.loadUrl("https://copilot.microsoft.com/")));
        bar.addView(mkBtn("🌪️ Mistral", "#EA580C", v -> webView.loadUrl("https://chat.mistral.ai/")));
        bar.addView(mkBtn("🔵 Meta AI", "#1D4ED8", v -> webView.loadUrl("https://www.meta.ai/")));
        bar.addView(mkBtn("🤗 HF Chat", "#CA8A04", v -> webView.loadUrl("https://huggingface.co/chat/")));
        bar.addView(mkBtn("🔎 " + curZoom + "%", "#14532D", v -> {
            curZoom = (curZoom == 85) ? 100 : (curZoom == 100 ? 75 : 85);
            ((Button) v).setText("🔎 " + curZoom + "%");
            webView.setInitialScale(curZoom);
            webView.evaluateJavascript(StealthInjector.buildZoomCssJs(curZoom), null);
            Toast.makeText(this, "AI Zoom: " + curZoom + "%", Toast.LENGTH_SHORT).show();
        }));
        bar.addView(mkBtn("🖥️ Desk", "#475569", v -> {
            desktop = !desktop;
            webView.getSettings().setUserAgentString(desktop ? FingerprintDatabase.pickRandomDesktopUA(this) : FingerprintDatabase.pickRandomMobileUA(this));
            webView.reload();
        }));
        bar.addView(mkBtn("📋 URL", "#0F766E", v -> {
            String u = webView.getUrl();
            if (u != null) {
                ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("AI URL", u));
                Toast.makeText(this, "📋 AI লিংক কপি হয়েছে ✅", Toast.LENGTH_SHORT).show();
            }
        }));
        bar.addView(mkBtn("🔗 কাস্টম", "#F59E0B", v -> {
            final EditText et = new EditText(this);
            et.setHint("https://...");
            et.setText(webView.getUrl());
            new AlertDialog.Builder(this).setTitle("কাস্টম AI ওয়েবসাইট").setView(et).setPositiveButton("ওপেন", (d, w) -> {
                String u = et.getText().toString().trim();
                if (!u.isEmpty()) webView.loadUrl(u.startsWith("http") ? u : "https://" + u);
            }).setNegativeButton("বাতিল", null).show();
        }));
        bar.addView(mkBtn("↻", "#334155", v -> webView.reload()));
        hsv.addView(bar);
        top.addView(hsv);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(3)));

        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        webView.setInitialScale(curZoom);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setUserAgentString(FingerprintDatabase.pickRandomMobileUA(this));
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String u) {
                v.evaluateJavascript(StealthInjector.buildZoomCssJs(curZoom), null);
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) { progressBar.setProgress(p >= 100 ? 0 : p); }
            @Override public void onPermissionRequest(PermissionRequest r) { runOnUiThread(() -> { try { r.grant(r.getResources()); } catch (Exception ignored) {} }); }
            @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (uploadCb != null) uploadCb.onReceiveValue(null);
                uploadCb = cb;
                Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                in.addCategory(Intent.CATEGORY_OPENABLE);
                in.setType("*/*");
                startActivityForResult(Intent.createChooser(in, "ফাইল সিলেক্ট করো"), REQ_AI_UPLOAD);
                return true;
            }
        });

        root.addView(top);
        root.addView(progressBar);
        root.addView(webView);
        setContentView(root);
        String start = getIntent().getStringExtra("ai_url");
        webView.loadUrl(start != null && !start.isEmpty() ? start : "https://gemini.google.com/");
    }

    private Button mkBtn(String txt, String hex, android.view.View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(Color.WHITE);
        b.setTextSize(10.5f);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(9), dp(6), dp(9), dp(6));
        b.setBackground(pill(hex));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(click);
        return b;
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_AI_UPLOAD && uploadCb != null) {
            uploadCb.onReceiveValue((res == RESULT_OK && data != null && data.getData() != null) ? new Uri[]{data.getData()} : null);
            uploadCb = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}

package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebViewDatabase;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrowserActivity extends AppCompatActivity {

    public static final String ACTION_STOP_SLOT = "com.rafi.browser40.ACTION_STOP_SLOT";

    private FrameLayout rootFrame, primarySlot, secondarySlot;
    private LinearLayout browserTopBar, brTabStrip, dualDividerBar;
    private TextView tvDualSecondName;
    private EditText etUrl;
    private ProgressBar progressBar;
    private View dimmerOverlay, djCornerFrameBrowser;
    private ImageButton floatingOrb;
    private ValueAnimator djAnimator;

    private final List<WebView> tabs = new ArrayList<>();
    private final List<String> tabTitles = new ArrayList<>();
    private final List<String> tabUrls = new ArrayList<>();
    private int activeTabIdx = 0;

    private WebView secondaryWeb;
    private JSONObject profile;
    private String activeLoadedPid = "";
    private volatile boolean sessionRestored = false;
    private boolean dualViewActive = false;

    private ValueCallback<Uri[]> pendingUpload;
    private PermissionRequest pendingWebPerm;
    private String pendingDlUrl;
    private static final int REQ_UPLOAD = 901, REQ_DL_PERM = 902, REQ_MEDIA_PERM = 903;
    private long lastBackMs = 0L;
    private final Map<String, String> jsCache = new HashMap<>();

    private final BroadcastReceiver stopReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            String tPid = intent.getStringExtra("pid");
            int tSlot = intent.getIntExtra("slot", -1);
            if ((tPid != null && tPid.equals(activeLoadedPid)) || (tSlot > 0 && tSlot == getSlotNumber()) || intent.getBooleanExtra("stop_all", false)) {
                saveSessionSnapshot();
                if (Build.VERSION.SDK_INT >= 21) finishAndRemoveTask();
                else finish();
            }
        }
    };

    protected int getSlotNumber() { return 0; }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        HapticEngine.play(this, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    private String loadAsset(String name) {
        if (jsCache.containsKey(name)) return jsCache.get(name);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open(name), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l).append("\n");
            br.close();
            String res = sb.toString();
            jsCache.put(name, res);
            return res;
        } catch (Exception e) { return ""; }
    }

    private WebView curWeb() {
        return (tabs.isEmpty() || activeTabIdx < 0 || activeTabIdx >= tabs.size()) ? null : tabs.get(activeTabIdx);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        RefreshRateHelper.forceMaxRefreshRate(this);
        setContentView(R.layout.activity_browser);

        IntentFilter flt = new IntentFilter(ACTION_STOP_SLOT);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(stopReceiver, flt, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(stopReceiver, flt);

        rootFrame = findViewById(R.id.browserRootFrame);
        browserTopBar = findViewById(R.id.browserTopBar);
        primarySlot = findViewById(R.id.primaryWebSlot);
        secondarySlot = findViewById(R.id.secondaryWebSlot);
        brTabStrip = findViewById(R.id.brTabStrip);
        dualDividerBar = findViewById(R.id.dualDividerBar);
        tvDualSecondName = findViewById(R.id.tvDualSecondName);
        etUrl = findViewById(R.id.etBrUrl);
        progressBar = findViewById(R.id.brProgress);
        dimmerOverlay = findViewById(R.id.dimmerOverlay);
        djCornerFrameBrowser = findViewById(R.id.djCornerFrameBrowser);
        floatingOrb = findViewById(R.id.floatingOrb);

        findViewById(R.id.btnBrBack).setOnClickListener(v -> { bounce(v); onBackPressed(); });
        findViewById(R.id.btnBrSites).setOnClickListener(v -> { bounce(v); showTop10ColorfulSitesModal(false); });
        findViewById(R.id.btnBrHome).setOnClickListener(v -> { bounce(v); minimizeToController(); });
        findViewById(R.id.btnBrStopSlot).setOnClickListener(v -> {
            HapticEngine.play(this, v, HapticEngine.PATTERN_DELETE_WIPE);
            stopAndReturnToController();
        });

        findViewById(R.id.btnDualBack2).setOnClickListener(v -> { bounce(v); if (secondaryWeb != null && secondaryWeb.canGoBack()) secondaryWeb.goBack(); });
        findViewById(R.id.btnDualSites2).setOnClickListener(v -> { bounce(v); showTop10ColorfulSitesModal(true); });
        findViewById(R.id.btnDualReload2).setOnClickListener(v -> { bounce(v); if (secondaryWeb != null) secondaryWeb.reload(); });
        findViewById(R.id.btnDualClose).setOnClickListener(v -> { bounce(v); setDualViewVisible(false); });

        etUrl.setOnEditorActionListener((v, actId, ev) -> {
            if (actId == EditorInfo.IME_ACTION_GO || actId == EditorInfo.IME_ACTION_DONE) {
                navigateSmart(curWeb(), etUrl.getText().toString().trim());
                etUrl.clearFocus();
                return true;
            }
            return false;
        });

        setupClampedGlobalOrb();
        applyBrowserChromeTheme();
        loadFromIntent(getIntent());
    }

    private void applyBrowserChromeTheme() {
        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(this);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(this));
        browserTopBar.setBackgroundColor(th.bgBar);
        ThemeMorphEngine.applyFontRecursive(browserTopBar, tf);
        if (djAnimator != null) { djAnimator.cancel(); djAnimator = null; }
        djAnimator = ThemeMorphEngine.attachOptionalDjCornerGlow(djCornerFrameBrowser, ConfigStore.isDjLightingEnabled(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshRateHelper.forceMaxRefreshRate(this);
        applyBrowserChromeTheme();
        syncGlobalOrbState();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        try {
            String raw = intent.getStringExtra("profile_json");
            if (raw != null && !raw.isEmpty()) {
                String inId = new JSONObject(raw).optString("id", "");
                if (!inId.isEmpty() && inId.equals(activeLoadedPid) && !tabs.isEmpty()) {
                    Toast.makeText(this, "⚡ রিজিউম হয়েছে (কোনো রিফ্রেশ ছাড়াই!) ✓", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {}
        saveSessionSnapshot();
        loadFromIntent(intent);
    }

    private void syncGlobalOrbState() {
        dimmerOverlay.setAlpha(ConfigStore.getDimmerAlpha(this));
        floatingOrb.setAlpha(ConfigStore.getOrbOpacity(this));
        rootFrame.post(() -> {
            int pw = rootFrame.getWidth(), ph = rootFrame.getHeight();
            int ow = floatingOrb.getWidth(), oh = floatingOrb.getHeight();
            if (pw > 0 && ph > 0 && ow > 0 && oh > 0) {
                int m = dp(10);
                float maxX = Math.max(m, pw - ow - m);
                float maxY = Math.max(dp(74), ph - oh - m);
                float tx = ConfigStore.getOrbXRatio(this) * maxX;
                float ty = ConfigStore.getOrbYRatio(this) * maxY;
                floatingOrb.setX(Math.max(m, Math.min(maxX, tx)));
                floatingOrb.setY(Math.max(dp(74), Math.min(maxY, ty)));
            }
        });
    }

    private void setupClampedGlobalOrb() {
        floatingOrb.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY, downRawX, downRawY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                int pw = rootFrame.getWidth(), ph = rootFrame.getHeight(), m = dp(10);
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = v.getX() - ev.getRawX(); dY = v.getY() - ev.getRawY();
                        downRawX = ev.getRawX(); downRawY = ev.getRawY(); moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.hypot(ev.getRawX() - downRawX, ev.getRawY() - downRawY) > dp(6)) moved = true;
                        float maxX = Math.max(m, pw - v.getWidth() - m);
                        float maxY = Math.max(dp(74), ph - v.getHeight() - m);
                        v.setX(Math.max(m, Math.min(maxX, ev.getRawX() + dX)));
                        v.setY(Math.max(dp(74), Math.min(maxY, ev.getRawY() + dY)));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            bounce(v);
                            showMillionDollarOrbPanel();
                        } else {
                            float maxX2 = Math.max(m, pw - v.getWidth() - m);
                            float maxY2 = Math.max(dp(74), ph - v.getHeight() - m);
                            float snapX = (v.getX() + v.getWidth() / 2f < pw / 2f) ? m : maxX2;
                            v.animate().x(snapX).setDuration(130).withLayer().start();
                            ConfigStore.saveOrbPosRatio(BrowserActivity.this, snapX / Math.max(1f, maxX2), v.getY() / Math.max(1f, maxY2));
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void loadFromIntent(Intent intent) {
        sessionRestored = false;
        try {
            String raw = intent.getStringExtra("profile_json");
            profile = (raw != null && !raw.isEmpty()) ? new JSONObject(raw) : ProfileDatabase.createNewProfile(this, 1, "X Main");
        } catch (Exception e) { profile = ProfileDatabase.createNewProfile(this, 1, "X Main"); }

        final String pid = profile.optString("id", "def");
        activeLoadedPid = pid;
        setTaskDescription(new ActivityManager.TaskDescription("Browser 4.0 [#" + getSlotNumber() + "] " + profile.optString("name", "X-PRO")));

        for (WebView w : tabs) { try { w.stopLoading(); w.destroy(); } catch (Exception ignored) {} }
        tabs.clear(); tabTitles.clear(); tabUrls.clear();
        primarySlot.removeAllViews();

        final String fallbackHdr = profile.optString("cookies_header", "");
        final String startUrl = profile.optString("start_url", ConfigStore.getDefaultStartUrl(this));

        CookieVault.restoreAsync(this, pid, fallbackHdr, false, () -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || !pid.equals(activeLoadedPid)) return;
            sessionRestored = true;
            JSONArray savedTabs = profile.optJSONArray("saved_tabs");
            if (savedTabs != null && savedTabs.length() > 0) {
                for (int i = 0; i < Math.min(savedTabs.length(), 6); i++) {
                    JSONObject t = savedTabs.optJSONObject(i);
                    if (t != null && t.optString("url").startsWith("http")) {
                        createNewTab(t.optString("title", "X Tab"), t.optString("url"), true);
                    }
                }
            }
            if (tabs.isEmpty()) {
                createNewTab("X Home", startUrl.isEmpty() ? "https://x.com/home" : startUrl, true);
            }
            if (ConfigStore.isMultiViewEnabled(this)) setDualViewVisible(true);
            syncGlobalOrbState();
        }));
    }

    private WebView buildHardenedWebView(final JSONObject prof, final boolean isPrimary) {
        final WebView wv = new WebView(this);
        wv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        wv.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        wv.setInitialScale(prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(this)));

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setSupportMultipleWindows(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);

        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                WebSettingsCompat.setRequestedWithHeaderOriginAllowList(ws, Collections.emptySet());
            }
        } catch (Throwable ignored) {}

        String ua = prof.optString("ua", "").trim();
        if (!FingerprintMatrixEngine.isAuthenticUA(ua)) ua = FingerprintMatrixEngine.generateValidatedMobileUA();
        ws.setUserAgentString(ua);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true);
        wv.addJavascriptInterface(new B40Bridge(), "B40Bridge");
        wv.setDownloadListener((u, ua2, cd, mime, len) -> runOnUiThread(() -> triggerDownload(u, mime)));

        wv.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("intent://") || u.startsWith("twitter://") || u.startsWith("fb://") || u.contains("play.google.com/store")) return true;
                if (r.isForMainFrame() && !u.contains("x.com") && !u.contains("twitter.com") && !u.contains("google.com") && !u.contains("twimg.com")) {
                    createNewTab("Link", u, true);
                    return true;
                }
                return false;
            }
            @Override public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                if (isPrimary) {
                    int idx = tabs.indexOf(view);
                    if (idx >= 0 && url != null && url.startsWith("http")) {
                        tabUrls.set(idx, url);
                        if (idx == activeTabIdx && !etUrl.hasFocus()) etUrl.setText(url);
                    }
                }
            }
            @Override public void onPageStarted(WebView v, String url, Bitmap fav) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) {
                    if (url != null && url.startsWith("http") && !etUrl.hasFocus()) etUrl.setText(url);
                    progressBar.setProgress(25);
                }
                v.evaluateJavascript(StealthJsBuilder.buildStealth(getApplicationContext(), prof), null);
                String sn = loadAsset("x_sniffer_v4.js");
                if (!sn.isEmpty()) v.evaluateJavascript(sn, null);
                String au = loadAsset("x_automator_v4.js");
                if (!au.isEmpty()) v.evaluateJavascript(au, null);
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) {
                    progressBar.setProgress(0);
                    if (url != null && url.startsWith("http") && !etUrl.hasFocus()) etUrl.setText(url);
                    if (sessionRestored && url != null && url.contains("x.com")) saveSessionSnapshot();
                }
                if (url != null && url.startsWith("http") && !url.contains(".mp4")) {
                    HistoryManager.recordVisit(getApplicationContext(), url, v.getTitle(), prof.optString("name", "X-PRO"));
                }
                v.evaluateJavascript(StealthJsBuilder.buildZoomCss(prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(getApplicationContext()))), null);
                String sn = loadAsset("x_sniffer_v4.js");
                if (!sn.isEmpty()) v.evaluateJavascript(sn, null);
                String au = loadAsset("x_automator_v4.js");
                if (!au.isEmpty()) v.evaluateJavascript(au, null);
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) progressBar.setProgress(p >= 100 ? 0 : p);
            }
            @Override public void onReceivedTitle(WebView v, String t) {
                if (isPrimary && t != null && !t.isEmpty()) {
                    int i = tabs.indexOf(v);
                    if (i >= 0) {
                        tabTitles.set(i, t.length() > 11 ? t.substring(0, 11) + ".." : t);
                        renderTabStrip();
                    }
                }
            }
            @Override public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                createNewTab("New Tab", "about:blank", false);
                WebView newWv = curWeb();
                if (newWv != null && resultMsg != null && resultMsg.obj instanceof WebView.WebViewTransport) {
                    ((WebView.WebViewTransport) resultMsg.obj).setWebView(newWv);
                    resultMsg.sendToTarget();
                    return true;
                }
                return false;
            }
            @Override public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(() -> {
                    if (Build.VERSION.SDK_INT >= 23) {
                        List<String> need = new ArrayList<>();
                        for (String res : r.getResources()) {
                            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res) && checkSelfPermission("android.permission.CAMERA") != PackageManager.PERMISSION_GRANTED) need.add("android.permission.CAMERA");
                            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res) && checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) need.add("android.permission.RECORD_AUDIO");
                        }
                        if (!need.isEmpty()) {
                            pendingWebPerm = r;
                            requestPermissions(need.toArray(new String[0]), REQ_MEDIA_PERM);
                            return;
                        }
                    }
                    try { r.grant(r.getResources()); } catch (Exception ignored) {}
                });
            }
            @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (pendingUpload != null) pendingUpload.onReceiveValue(null);
                pendingUpload = cb;
                Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                in.addCategory(Intent.CATEGORY_OPENABLE);
                in.setType("*/*");
                startActivityForResult(Intent.createChooser(in, "মিডিয়া সিলেক্ট করো"), REQ_UPLOAD);
                return true;
            }
        });
        return wv;
    }

    private void createNewTab(String title, String url, boolean loadNow) {
        WebView wv = buildHardenedWebView(profile, true);
        tabs.add(wv);
        tabTitles.add(title);
        tabUrls.add(url != null ? url : "https://x.com/home");
        primarySlot.addView(wv);
        switchTab(tabs.size() - 1);
        if (loadNow && url != null && !url.isEmpty() && !"about:blank".equals(url)) wv.loadUrl(url);
    }

    private void switchTab(int idx) {
        if (idx < 0 || idx >= tabs.size()) return;
        activeTabIdx = idx;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).setVisibility(i == idx ? View.VISIBLE : View.GONE);
        }
        if (!etUrl.hasFocus()) etUrl.setText(tabUrls.get(idx));
        renderTabStrip();
    }

    private void closeTab(int idx) {
        if (tabs.size() <= 1) return;
        WebView w = tabs.remove(idx);
        primarySlot.removeView(w);
        try { w.destroy(); } catch (Exception ignored) {}
        tabTitles.remove(idx); tabUrls.remove(idx);
        if (activeTabIdx >= tabs.size()) activeTabIdx = tabs.size() - 1;
        switchTab(activeTabIdx);
    }

    private void renderTabStrip() {
        brTabStrip.removeAllViews();
        for (int i = 0; i < tabs.size(); i++) {
            final int ti = i; boolean act = (i == activeTabIdx);
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.HORIZONTAL); pill.setGravity(android.view.Gravity.CENTER_VERTICAL);
            pill.setBackgroundResource(act ? R.drawable.bg_btn_cyan : R.drawable.bg_btn_surface);
            pill.setPadding(dp(7), dp(1), dp(6), dp(1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(22));
            lp.setMargins(0, 0, dp(4), 0); pill.setLayoutParams(lp);
            TextView t = new TextView(this);
            t.setText(tabTitles.get(i)); t.setTextColor(act ? Color.parseColor("#060B16") : Color.WHITE); t.setTextSize(9.5f); t.setTypeface(null, Typeface.BOLD);
            t.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); switchTab(ti); });
            TextView x = new TextView(this);
            x.setText(" ✕"); x.setTextColor(act ? Color.parseColor("#7F1D1D") : Color.parseColor("#FB7185")); x.setTextSize(9.5f); x.setTypeface(null, Typeface.BOLD);
            x.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); closeTab(ti); });
            pill.addView(t); pill.addView(x); brTabStrip.addView(pill);
        }
        TextView add = new TextView(this);
        add.setText(" + "); add.setTextColor(Color.parseColor("#060B16")); add.setTextSize(11f); add.setTypeface(null, Typeface.BOLD);
        add.setGravity(android.view.Gravity.CENTER); add.setBackgroundResource(R.drawable.bg_btn_primary);
        add.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(22)));
        add.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); createNewTab("X Home", "https://x.com/home", true); });
        brTabStrip.addView(add);
    }

    private void setDualViewVisible(boolean show) {
        dualViewActive = show;
        if (!show) {
            dualDividerBar.setVisibility(View.GONE);
            secondarySlot.setVisibility(View.GONE);
            if (secondaryWeb != null) { try { secondaryWeb.stopLoading(); secondaryWeb.destroy(); } catch (Exception ignored) {} secondaryWeb = null; }
            secondarySlot.removeAllViews();
            return;
        }
        dualDividerBar.setVisibility(View.VISIBLE);
        secondarySlot.setVisibility(View.VISIBLE);
        if (secondaryWeb == null) {
            secondaryWeb = buildHardenedWebView(profile, false);
            secondarySlot.removeAllViews();
            secondarySlot.addView(secondaryWeb);
            tvDualSecondName.setText("⚡ View 2: X Ads Manager");
            secondaryWeb.loadUrl("https://ads.x.com/");
        }
    }

    private void showTop10ColorfulSitesModal(final boolean loadInView2) {
        JSONArray sites = ProfileDatabase.loadTop10Sites(this);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(12), dp(12), dp(12), dp(12));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText(loadInView2 ? "🌐 View 2-এ কোন সাইট খুলবে?" : "🌐 ১০টি গুরুত্বপূর্ণ X ও সিকিউরিটি সাইট");
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(10));
        lay.addView(head);

        for (int i = 0; i < sites.length(); i += 2) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, dp(8)); row.setLayoutParams(rlp);
            for (int j = 0; j < 2; j++) {
                if (i + j >= sites.length()) break;
                final JSONObject s = sites.optJSONObject(i + j); if (s == null) continue;
                LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
                c.setBackgroundResource(resolveColorCard(s.optString("color", "cyan")));
                c.setPadding(dp(12), dp(11), dp(12), dp(11));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                clp.setMargins(dp(3), 0, dp(3), 0); c.setLayoutParams(clp);
                TextView t1 = new TextView(this); t1.setText(s.optString("title")); t1.setTextColor(Color.WHITE); t1.setTextSize(12.2f); t1.setTypeface(null, Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(s.optString("sub")); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(10f); t2.setPadding(0, dp(2), 0, 0);
                c.addView(t1); c.addView(t2);
                c.setOnClickListener(v -> {
                    bounce(v); dlg.dismiss();
                    String url = s.optString("url", "https://x.com/home");
                    if (url.contains("/i/profile") && profile != null && !profile.optString("x_user").isEmpty()) url = "https://x.com/" + profile.optString("x_user");
                    if (loadInView2 && secondaryWeb != null) {
                        tvDualSecondName.setText("⚡ View 2: " + s.optString("title"));
                        secondaryWeb.loadUrl(url);
                    } else navigateSmart(curWeb(), url);
                });
                row.addView(c);
            }
            lay.addView(row);
        }
        sv.addView(lay);
        dlg.show();
    }

    private int resolveColorCard(String col) {
        if ("emerald".equals(col)) return R.drawable.bg_card_emerald;
        if ("gold".equals(col)) return R.drawable.bg_card_gold;
        if ("purple".equals(col)) return R.drawable.bg_card_purple;
        if ("pink".equals(col)) return R.drawable.bg_card_pink;
        if ("blue".equals(col)) return R.drawable.bg_card_blue;
        return R.drawable.bg_card_cyan;
    }

    private void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) deleteRecursive(k);
        }
        try { f.delete(); } catch (Exception ignored) {}
    }

    private void nuclearFaceCaptchaWipe() {
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        CookieVault.clearVault(this, activeLoadedPid);
        try {
            for (WebView w : tabs) {
                try { w.stopLoading(); w.clearCache(true); w.clearHistory(); w.clearFormData(); w.destroy(); } catch (Exception ignored) {}
            }
            tabs.clear(); tabTitles.clear(); tabUrls.clear();
            primarySlot.removeAllViews();

            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null); cm.removeSessionCookies(null); cm.flush();
            WebStorage.getInstance().deleteAllData();
            try { WebViewDatabase.getInstance(this).clearFormData(); WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword(); } catch (Throwable ignored) {}

            File dataDir = new File(getApplicationInfo().dataDir);
            File[] subDirs = dataDir.listFiles();
            if (subDirs != null) {
                String slotTag = "slot" + getSlotNumber();
                for (File d : subDirs) {
                    String n = d.getName();
                    if (n.contains("webview") && (n.endsWith(slotTag) || getSlotNumber() == 0)) {
                        deleteRecursive(new File(d, "Default/Local Storage"));
                        deleteRecursive(new File(d, "Default/IndexedDB"));
                        deleteRecursive(new File(d, "Default/Service Worker"));
                        deleteRecursive(new File(d, "Default/Session Storage"));
                        deleteRecursive(new File(d, "Default/GPUCache"));
                        deleteRecursive(new File(d, "Default/Cookies"));
                        deleteRecursive(new File(d, "Cache"));
                    }
                }
            }

            JSONObject freshFp = FingerprintMatrixEngine.buildIdentity(activeLoadedPid);
            JSONObject clr = new JSONObject()
                .put("auth_token", "").put("cookies_header", "").put("x_user", "")
                .put("x_status", "NEW")
                .put("saved_tabs", new JSONArray())
                .put("ua", freshFp.optString("ua")).put("device_name", freshFp.optString("device_name")).put("chrome", freshFp.optString("chrome"));
            ProfileDatabase.updateProfileFields(this, activeLoadedPid, clr);
            if (profile != null) {
                profile.put("auth_token", ""); profile.put("cookies_header", ""); profile.put("x_user", ""); profile.put("x_status", "NEW");
                profile.put("ua", freshFp.optString("ua")); profile.put("device_name", freshFp.optString("device_name"));
            }

            createNewTab("X Fresh", "https://x.com/i/flow/signup", true);
            new AlertDialog.Builder(this)
                .setTitle("💣 Deep Face Captcha Wipe সম্পন্ন ✓")
                .setMessage("কুকি, IndexedDB, LocalStorage, ServiceWorker এবং পুরানো ব্যান স্ট্যাটাস রিসেট হয়ে নতুন Chrome " + freshFp.optString("chrome") + " (" + freshFp.optString("device_name") + ") সিড বসেছে!\n\n⚠️ নতুন সাইনআপের আগে SIM Airplane Mode ON/OFF করে IP বদলে নাও:")
                .setPositiveButton("✈️ Airplane Mode", (d, w) -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} })
                .setNegativeButton("ঠিক আছে", null).show();
        } catch (Exception ignored) {}
    }

    private void showMillionDollarOrbPanel() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(13), dp(13), dp(13), dp(13));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText("⚡ " + (profile != null ? profile.optString("name") : "X-PRO") + " • " + DailyPointsEngine.getTodayPoints(this) + "/" + DailyPointsEngine.getDailyTarget(this) + " pts");
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(13.2f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(9));
        lay.addView(head);

        LinearLayout heroCard = makeOrbCard("🎬 X Video Card Post (Highlighted)", "card:// XRay + Spintax + Auto Post + Auto Pin (+30 pts)", R.drawable.bg_card_highlight, v -> {
            dlg.dismiss();
            evalCur(loadAsset("x_card_v4.js") + ";if(window.__b40Card)window.__b40Card.open();");
        });
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, 0, 0, dp(8)); heroCard.setLayoutParams(hlp);
        lay.addView(heroCard);

        lay.addView(orbRow2(
            makeOrbCard("💣 1-Click All Del", "Deep Face Captcha Wipe + Reset", R.drawable.bg_card_banned, v -> { dlg.dismiss(); nuclearFaceCaptchaWipe(); }),
            makeOrbCard("🍪 Cookie Editor", "Full Editor + Auto @User + Copy", R.drawable.bg_card_gold, v -> {
                dlg.dismiss();
                CookieEditorDialog.show(this, profile, true, () -> {
                    CookieVault.restoreAsync(this, activeLoadedPid, profile.optString("cookies_header", ""), false, () -> runOnUiThread(() -> {
                        WebView cw = curWeb(); if (cw != null) cw.loadUrl("https://x.com/home");
                        Toast.makeText(this, "🍪 কুকি আপডেট হয়ে রিলোড হয়েছে ✓", Toast.LENGTH_SHORT).show();
                    }));
                });
            })
        ));

        lay.addView(orbRow2(
            makeOrbCard("🌐 ১০টি X সাইট", "Ads / Home / Profile / Scan", R.drawable.bg_card_cyan, v -> { dlg.dismiss(); showTop10ColorfulSitesModal(false); }),
            makeOrbCard("📥 Video & Image", "High/Med/Low New Tab/Copy/DL", R.drawable.bg_card_emerald, v -> { dlg.dismiss(); evalCur("if(window.__b40Sniff)window.__b40Sniff.scanCurrent();"); })
        ));

        lay.addView(orbRow2(
            makeOrbCard("⚡ X Storm Runner", "তুফান স্পিড + মিনিমাইজ/ড্র্যাগ", R.drawable.bg_card_purple, v -> { dlg.dismiss(); showAntiBotPicker(); }),
            makeOrbCard("🎲 Spintax & ID (#35)", "অফলাইন Viral Hook + ID", R.drawable.bg_card_pink, v -> { dlg.dismiss(); showOfflineSpintaxModal(); })
        ));

        lay.addView(orbRow2(
            makeOrbCard("🔖 Custom JS / BM", "সেফ ১-ট্যাপ রান (নো ডিলিট!)", R.drawable.bg_card_blue, v -> { dlg.dismiss(); showProtectedBookmarkletsDialog(); }),
            makeOrbCard("🕒 History (Dedup)", "Chrome/GoLogin অর্গানাইজড লগ", R.drawable.bg_card_cyan, v -> { dlg.dismiss(); showDedupHistoryModal(); })
        ));

        lay.addView(orbRow2(
            makeOrbCard(dualViewActive ? "🪟 Multi-View OFF" : "🪟 Multi-View ON", "২ স্ক্রিনে X ভিউ", R.drawable.bg_card_emerald, v -> { dlg.dismiss(); setDualViewVisible(!dualViewActive); }),
            makeOrbCard("✈️ SIM IP & Audit", "Airplane IP + Cromite চেক", R.drawable.bg_card_purple, v -> {
                dlg.dismiss();
                new AlertDialog.Builder(this).setTitle("🛡️ Security & SIM IP")
                    .setMessage(FingerprintMatrixEngine.getSelfAuditSummary(profile) + "\n\n" + CromiteBridge.getActiveWebViewEngineInfo(this))
                    .setPositiveButton("✈️ Airplane Mode", (d, w) -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} })
                    .setNegativeButton("ঠিক আছে", null).show();
            })
        ));

        LinearLayout slCard = new LinearLayout(this); slCard.setOrientation(LinearLayout.VERTICAL);
        slCard.setBackgroundResource(R.drawable.bg_card_obsidian); slCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(2), 0, dp(9)); slCard.setLayoutParams(slp);

        final TextView tvDim = new TextView(this);
        tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট): " + Math.round(ConfigStore.getDimmerAlpha(this) * 100) + "%");
        tvDim.setTextColor(Color.WHITE); tvDim.setTextSize(11.5f);
        SeekBar sbDim = new SeekBar(this); sbDim.setMax(75); sbDim.setProgress(Math.round(ConfigStore.getDimmerAlpha(this) * 100));
        sbDim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float a = p / 100f; ConfigStore.setDimmerAlpha(BrowserActivity.this, a);
                dimmerOverlay.setAlpha(a); tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট): " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        final TextView tvOp = new TextView(this);
        tvOp.setText("🔘 ফ্লোটিং বাটন অপাসিটি: " + Math.round(ConfigStore.getOrbOpacity(this) * 100) + "%");
        tvOp.setTextColor(Color.WHITE); tvOp.setTextSize(11.5f); tvOp.setPadding(0, dp(6), 0, 0);
        SeekBar sbOp = new SeekBar(this); sbOp.setMax(75); sbOp.setProgress(Math.max(0, Math.round(ConfigStore.getOrbOpacity(this) * 100) - 25));
        sbOp.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                int pct = p + 25; float a = pct / 100f; ConfigStore.setOrbOpacity(BrowserActivity.this, a);
                floatingOrb.setAlpha(a); tvOp.setText("🔘 ফ্লোটিং বাটন অপাসিটি: " + pct + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        slCard.addView(tvDim); slCard.addView(sbDim); slCard.addView(tvOp); slCard.addView(sbOp);
        lay.addView(slCard);

        Button bClose = new Button(this); bClose.setText("✕ বন্ধ করো"); bClose.setTextColor(Color.WHITE); bClose.setAllCaps(false);
        bClose.setBackgroundResource(R.drawable.bg_btn_danger);
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private LinearLayout orbRow2(View c1, View c2) {
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8)); r.setLayoutParams(lp);
        r.addView(c1); r.addView(c2); return r;
    }

    private LinearLayout makeOrbCard(String title, String sub, int bgRes, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(bgRes); c.setPadding(dp(11), dp(10), dp(11), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0); c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(12f); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(9.8f); t2.setPadding(0, dp(2), 0, 0);
        c.addView(t1); c.addView(t2);
        c.setOnClickListener(v -> { bounce(v); click.onClick(v); }); return c;
    }

    private void showOfflineSpintaxModal() {
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this); head.setText("🎲 অফলাইন Spintax, Viral Hooks ও ID (#35)");
        head.setTextColor(Color.parseColor("#A855F7")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(8)); lay.addView(head);

        final EditText etOut = new EditText(this);
        etOut.setHint("এখানে জেনারেট/অফলাইন বাটন চাপলে স্পিনট্যাক্স লিখবে...");
        etOut.setTextColor(Color.WHITE); etOut.setHintTextColor(Color.parseColor("#94A3B8"));
        etOut.setBackgroundResource(R.drawable.bg_input_dark); etOut.setPadding(dp(10), dp(10), dp(10), dp(10));
        etOut.setMinLines(4); etOut.setTextSize(12f);
        lay.addView(etOut);

        LinearLayout r1 = orbRow2(
            makeOrbCard("🔥 Viral Hook", "র‍্যান্ডম X ক্যাপশন", R.drawable.bg_card_cyan, v -> etOut.setText(OfflineSpintaxEngine.genViralHook(this))),
            makeOrbCard("💬 Viral Reply", "কমেন্ট ড্রপ টেক্সট", R.drawable.bg_card_emerald, v -> etOut.setText(OfflineSpintaxEngine.genViralReply(this)))
        );
        r1.setPadding(0, dp(8), 0, 0); lay.addView(r1);

        lay.addView(orbRow2(
            makeOrbCard("👤 Offline ID", "নাম + @user + Pass", R.drawable.bg_card_gold, v -> etOut.setText(OfflineSpintaxEngine.genOfflineIdentitySummary(this))),
            makeOrbCard("🎲 Spin {a|b}", "বক্সের স্পিনট্যাক্স ঘোরাও", R.drawable.bg_card_purple, v -> etOut.setText(OfflineSpintaxEngine.spin(etOut.getText().toString())))
        ));

        lay.addView(orbRow2(
            makeOrbCard("📋 কপি করো", "ক্লিপবোর্ডে কপি", R.drawable.bg_card_pink, v -> copyClip("Offline Text", etOut.getText().toString().trim())),
            makeOrbCard("✍️ পেজে বসাও", "X টেক্সট বক্সে ইনসার্ট", R.drawable.bg_card_blue, v -> {
                String t = etOut.getText().toString().trim().replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n");
                dlg.dismiss();
                evalCur("(()=>{let tb=document.querySelector('[data-testid=\"tweetTextarea_0\"],[role=\"textbox\"],textarea');if(tb){tb.focus();document.execCommand('insertText',false,'" + t + "');}})();");
            })
        ));

        sv.addView(lay); dlg.show();
    }

    private void showProtectedBookmarkletsDialog() {
        final JSONArray bms = ProfileDatabase.loadBookmarklets(this);
        if (bms.length() == 0) {
            Toast.makeText(this, "কোনো Bookmarklet সেভ নেই — Settings থেকে যোগ করো!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (int i = 0; i < bms.length(); i++) {
            final JSONObject item = bms.optJSONObject(i);
            cards.add(new NeonCardDialogHelper.CardOption(
                "🔖 " + item.optString("name"),
                "১-ট্যাপে নিরাপদ এক্সিকিউশন (ভেতরে ডিলিট লক করা)",
                "▶ RUN",
                "#142B59", "#0A1630", "#00E5FF",
                () -> {
                    String c = item.optString("code", "").trim();
                    if (c.startsWith("javascript:")) c = c.substring(11);
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    if (c.contains("__b40Card")) evalCur(loadAsset("x_card_v4.js") + ";" + c);
                    else evalCur(c);
                    Toast.makeText(this, "⚡ রান হয়েছে: " + item.optString("name"), Toast.LENGTH_SHORT).show();
                }
            ));
        }
        NeonCardDialogHelper.showCardMenu(this, "🔖 Custom JS / Bookmarklets", "Safe Run Mode (প্রোফাইলের ভেতর থেকে ডিলিট বন্ধ)", cards, null, null);
    }

    private void showDedupHistoryModal() {
        final JSONArray hist = HistoryManager.loadHistory(this);
        if (hist.length() == 0) {
            Toast.makeText(this, "এখনো কোনো ব্রাউজিং হিস্ট্রি জমা হয়নি!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (int i = 0; i < hist.length(); i++) {
            final JSONObject h = hist.optJSONObject(i);
            cards.add(new NeonCardDialogHelper.CardOption(
                "🌐 " + h.optString("title"),
                h.optString("url") + " • " + h.optString("time"),
                h.optInt("visits", 1) + "x",
                "#0E3554", "#081A2E", "#10B981",
                () -> createNewTab(h.optString("title", "History"), h.optString("url"), true)
            ));
        }
        NeonCardDialogHelper.showCardMenu(this, "🕒 Chrome/GoLogin History (" + hist.length() + ")", "ট্যাপ করলে নতুন ট্যাবে ওপেন হবে", cards, "🗑️ ক্লিয়ার", () -> {
            HistoryManager.clearHistory(this);
            Toast.makeText(this, "🗑️ হিস্ট্রি ক্লিয়ার হয়েছে!", Toast.LENGTH_SHORT).show();
        });
    }

    private void showAntiBotPicker() {
        String[][] items = {
            {"⚡ Storm Mix (Like+Bookmark+Follow+RT)", "সব অ্যাকশন একসাথে তুফান গতিতে", "STORM", "mix", "#2E1954", "#160C2B", "#A855F7"},
            {"❤️ Rapid Like (তুফান স্পিড)", "0ms ডিলেতে অটো লাইক", "LIKE", "like", "#471435", "#220A1A", "#EC4899"},
            {"🔖 Rapid Bookmark (তুফান স্পিড)", "দ্রুত বুকমার্ক বুস্ট", "SAVE", "bookmark", "#0E3554", "#081A2E", "#00E5FF"},
            {"➕ Rapid Follow (ফলোয়ার গ্রোথ)", "অটো ফলোয়ার গ্রোথ ইঞ্জিন", "GROW", "follow", "#0C3D31", "#071E19", "#10B981"},
            {"🔁 Rapid Repost / Retweet", "অটো রিট্যুইট বুস্ট", "RT", "retweet", "#422E0B", "#1F1607", "#F59E0B"},
            {"💬 Auto Smart Reply (Spintax)", "র‍্যান্ডম স্পিনট্যাক্স কমেন্ট", "REPLY", "reply", "#142B59", "#0A1630", "#3B82F6"},
            {"👀 Auto Feed Scroll & Engagement", "ন্যাচারাল ফিড স্ক্রল বুস্ট", "BOOST", "scroll", "#152138", "#0C1322", "#38BDF8"},
            {"🧹 Unfollow / Unlike ক্লিনার", "পুরানো ফলো/লাইক ক্লিন", "CLEAN", "unfollow", "#450A0A", "#1F0505", "#EF4444"}
        };
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (final String[] it : items) {
            cards.add(new NeonCardDialogHelper.CardOption(it[0], it[1], it[2], it[4], it[5], it[6], () -> {
                String code = loadAsset("x_automator_v4.js") + ";if(window.__b40Auto)window.__b40Auto.open('" + it[3] + "','" + it[0].substring(0, Math.min(22, it[0].length())) + "');";
                evalCur(code);
            }));
        }
        NeonCardDialogHelper.showCardMenu(this, "⚡ X Storm Automation Studio", "ডিফল্ট 0ms তুফান স্পিড + মিনিমাইজ ও ড্র্যাগ সুবিধা", cards, null, null);
    }

    private void evalCur(String js) {
        WebView w = curWeb();
        if (w != null && js != null && !js.isEmpty()) w.evaluateJavascript(js, null);
    }

    private void navigateSmart(WebView w, String in) {
        if (w == null || in.isEmpty()) return;
        if (in.startsWith("http://") || in.startsWith("https://")) w.loadUrl(in);
        else if (!in.contains(" ") && in.contains(".")) w.loadUrl("https://" + in);
        else { try { w.loadUrl("https://www.google.com/search?q=" + URLEncoder.encode(in, "UTF-8")); } catch (Exception e) { w.loadUrl("https://www.google.com/search?q=" + in); } }
    }

    private void saveSessionSnapshot() {
        if (!sessionRestored || activeLoadedPid.isEmpty()) return;
        CookieVault.snapshot(this, activeLoadedPid);
        try {
            JSONArray saved = new JSONArray();
            for (int i = 0; i < tabUrls.size(); i++) {
                String u = tabUrls.get(i);
                if (u != null && u.startsWith("http")) saved.put(new JSONObject().put("title", tabTitles.get(i)).put("url", u));
            }
            if (saved.length() > 0) ProfileDatabase.updateProfileFields(this, activeLoadedPid, new JSONObject().put("saved_tabs", saved));
        } catch (Exception ignored) {}
    }

    private void minimizeToController() {
        saveSessionSnapshot();
        ConfigStore.setLastReturnedProfile(this, activeLoadedPid, "MINIMIZED");
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    private void stopAndReturnToController() {
        saveSessionSnapshot();
        String pid = activeLoadedPid;
        SlotManager.stopAndGetSlot(this, pid);
        ConfigStore.setLastReturnedProfile(this, pid, "STOPPED");
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        if (Build.VERSION.SDK_INT >= 21) finishAndRemoveTask();
        else finish();
    }

    private void triggerDownload(String url, String mime) {
        if (Build.VERSION.SDK_INT < 29 && Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != PackageManager.PERMISSION_GRANTED) {
            pendingDlUrl = url;
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, REQ_DL_PERM);
            return;
        }
        WebView cw = curWeb();
        String ua = cw != null ? cw.getSettings().getUserAgentString() : FingerprintMatrixEngine.generateValidatedMobileUA();
        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
        Toast.makeText(this, CleanDownloader.startCleanDownload(this, url, mime, ua), Toast.LENGTH_LONG).show();
    }

    private Uri copyToCache(Uri src) {
        try {
            String fn = "up40_" + System.currentTimeMillis();
            Cursor c = getContentResolver().query(src, null, null, null, null);
            if (c != null) {
                if (c.moveToFirst()) {
                    int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0 && c.getString(idx) != null) fn = c.getString(idx).replaceAll("[^a-zA-Z0-9._-]", "_");
                }
                c.close();
            }
            File dir = new File(getCacheDir(), "uploads"); if (!dir.exists()) dir.mkdirs();
            File dst = new File(dir, fn);
            InputStream is = getContentResolver().openInputStream(src); if (is == null) return src;
            FileOutputStream fos = new FileOutputStream(dst);
            byte[] b = new byte[8192]; int n;
            while ((n = is.read(b)) > 0) fos.write(b, 0, n);
            fos.close(); is.close();
            return Uri.fromFile(dst);
        } catch (Exception e) { return src; }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_UPLOAD && pendingUpload != null) {
            pendingUpload.onReceiveValue((res == RESULT_OK && data != null && data.getData() != null) ? new Uri[]{ copyToCache(data.getData()) } : null);
            pendingUpload = null;
        }
    }

    @Override public void onRequestPermissionsResult(int req, String[] p, int[] g) {
        super.onRequestPermissionsResult(req, p, g);
        if (req == REQ_DL_PERM && pendingDlUrl != null) { String u = pendingDlUrl; pendingDlUrl = null; triggerDownload(u, null); }
        if (req == REQ_MEDIA_PERM && pendingWebPerm != null) {
            try { pendingWebPerm.grant(pendingWebPerm.getResources()); } catch (Exception ignored) {}
            pendingWebPerm = null;
        }
    }

    @Override public void onBackPressed() {
        WebView cw = curWeb();
        if (cw != null && cw.canGoBack()) { cw.goBack(); return; }
        if (tabs.size() > 1) { closeTab(activeTabIdx); return; }
        long now = System.currentTimeMillis();
        if (now - lastBackMs < 2000) minimizeToController();
        else { lastBackMs = now; Toast.makeText(this, "← আবার Back চাপলে কন্ট্রোলারে মিনিমাইজ হবে", Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onPause() { super.onPause(); saveSessionSnapshot(); }

    @Override protected void onDestroy() {
        try { unregisterReceiver(stopReceiver); } catch (Exception ignored) {}
        if (djAnimator != null) djAnimator.cancel();
        saveSessionSnapshot();
        for (WebView w : tabs) { try { w.destroy(); } catch (Exception ignored) {} }
        tabs.clear();
        if (secondaryWeb != null) { try { secondaryWeb.destroy(); } catch (Exception ignored) {} }
        super.onDestroy();
    }

    private class B40Bridge {
        @JavascriptInterface public void onUserDetected(String u) {
            if (u == null || u.trim().isEmpty() || !sessionRestored || activeLoadedPid.isEmpty()) return;
            final String clean = u.trim().replace("@", "");
            final String pidSnap = activeLoadedPid;
            new Thread(() -> {
                String liveCheck = AccountCheckerEngine.checkPublicUserSafe(clean);
                final String nextSt = "SUSPENDED".equals(liveCheck) ? "SUSPENDED" : "LIVE";
                try {
                    JSONObject upd = new JSONObject().put("x_user", clean).put("x_status", nextSt);
                    if (profile != null && pidSnap.equals(profile.optString("id"))) {
                        profile.put("x_user", clean);
                        profile.put("x_status", nextSt);
                        if (profile.optString("name", "").startsWith("X-PRO")) {
                            profile.put("name", "@" + clean);
                            upd.put("name", "@" + clean);
                        }
                    }
                    ProfileDatabase.updateProfileFields(getApplicationContext(), pidSnap, upd);
                    runOnUiThread(() -> setTaskDescription(new ActivityManager.TaskDescription("Browser 4.0 [#" + getSlotNumber() + "] @" + clean)));
                } catch (Exception ignored) {}
            }).start();
        }
        @JavascriptInterface public void onAccountSuspended() {
            if (!sessionRestored || activeLoadedPid.isEmpty()) return;
            try { if (profile != null) profile.put("x_status", "SUSPENDED"); } catch (Exception ignored) {}
            ProfileDatabase.updateProfileField(getApplicationContext(), activeLoadedPid, "x_status", "SUSPENDED");
            runOnUiThread(() -> {
                HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_SUSPENDED);
                Toast.makeText(BrowserActivity.this, "⚠️ অ্যাকাউন্ট SUSPENDED/LOCKED ধরা পড়েছে!", Toast.LENGTH_LONG).show();
            });
        }
        @JavascriptInterface public void awardPoints(int pts, String label) {
            final String msg = DailyPointsEngine.award(getApplicationContext(), pts, label);
            runOnUiThread(() -> {
                HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_FUNNY);
                Toast.makeText(BrowserActivity.this, msg, Toast.LENGTH_SHORT).show();
            });
        }
        @JavascriptInterface public void openInNewTab(String u) {
            if (u != null && u.startsWith("http")) {
                runOnUiThread(() -> {
                    HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_TAP);
                    createNewTab("Media", u, true);
                });
            }
        }
        @JavascriptInterface public void downloadUrl(String u) {
            if (u != null && u.startsWith("http")) runOnUiThread(() -> triggerDownload(u, "video/mp4"));
        }
        @JavascriptInterface public void copyText(String lbl, String txt) {
            runOnUiThread(() -> copyClip(lbl, txt));
        }
    }
}

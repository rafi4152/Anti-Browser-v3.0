package com.rafi.browser40;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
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
import android.webkit.WebView;
import android.webkit.WebViewClient;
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

    private FrameLayout rootFrame, primarySlot, secondarySlot;
    private LinearLayout dualDividerBar;
    private TextView tvDualSecondName;
    private EditText etUrl;
    private ProgressBar progressBar;
    private View dimmerOverlay;
    private ImageButton floatingOrb;

    private WebView primaryWeb, secondaryWeb;
    private JSONObject profile, secondaryProfile;
    private String activeLoadedPid = "";
    private volatile boolean sessionRestored = false;
    private boolean dualViewActive = false;

    private ValueCallback<Uri[]> pendingUpload;
    private PermissionRequest pendingWebPerm;
    private String pendingDlUrl;
    private static final int REQ_UPLOAD = 901, REQ_DL_PERM = 902, REQ_MEDIA_PERM = 903;
    private long lastBackMs = 0L;
    private final Map<String, String> jsCache = new HashMap<>();

    protected int getSlotNumber() { return 0; }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60).withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(85).start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✅", Toast.LENGTH_SHORT).show();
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        setContentView(R.layout.activity_browser);

        rootFrame = findViewById(R.id.browserRootFrame);
        primarySlot = findViewById(R.id.primaryWebSlot);
        secondarySlot = findViewById(R.id.secondaryWebSlot);
        dualDividerBar = findViewById(R.id.dualDividerBar);
        tvDualSecondName = findViewById(R.id.tvDualSecondName);
        etUrl = findViewById(R.id.etBrUrl);
        progressBar = findViewById(R.id.brProgress);
        dimmerOverlay = findViewById(R.id.dimmerOverlay);
        floatingOrb = findViewById(R.id.floatingOrb);

        findViewById(R.id.btnBrBack).setOnClickListener(v -> { bounce(v); onBackPressed(); });
        findViewById(R.id.btnBrHome).setOnClickListener(v -> { bounce(v); minimizeToController(); });
        findViewById(R.id.btnBrBookmarks).setOnClickListener(v -> { bounce(v); showBookmarksDialog(); });
        findViewById(R.id.btnDualPick).setOnClickListener(v -> { bounce(v); pickSecondProfileForDualView(); });
        findViewById(R.id.btnDualReload2).setOnClickListener(v -> { bounce(v); if (secondaryWeb != null) secondaryWeb.reload(); });
        findViewById(R.id.btnDualClose).setOnClickListener(v -> { bounce(v); setDualViewVisible(false); });

        etUrl.setOnEditorActionListener((v, actId, ev) -> {
            if (actId == EditorInfo.IME_ACTION_GO || actId == EditorInfo.IME_ACTION_DONE) {
                navigateSmart(primaryWeb, etUrl.getText().toString().trim());
                etUrl.clearFocus();
                return true;
            }
            return false;
        });

        applyVisualPreferences();
        setupClampedFloatingOrb();
        loadFromIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("force_stop", false)) {
            if (sessionRestored && !activeLoadedPid.isEmpty()) CookieVault.snapshot(this, activeLoadedPid);
            finish();
            return;
        }
        try {
            String raw = intent.getStringExtra("profile_json");
            if (raw != null && !raw.isEmpty()) {
                String inId = new JSONObject(raw).optString("id", "");
                if (!inId.isEmpty() && inId.equals(activeLoadedPid) && primaryWeb != null) {
                    Toast.makeText(this, "⚡ রিজিউম হয়েছে (কোনো রিফ্রেশ ছাড়াই!) ✅", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {}
        if (sessionRestored && !activeLoadedPid.isEmpty()) CookieVault.snapshot(this, activeLoadedPid);
        loadFromIntent(intent);
    }

    private void applyVisualPreferences() {
        dimmerOverlay.setAlpha(ConfigStore.getDimmerAlpha(this));
        floatingOrb.setAlpha(ConfigStore.getOrbOpacity(this));
    }

    // CLAMPED GLOBAL FLOATING ORB: Smooth drag, STRICT screen boundary lock (NEVER escapes off-screen!)
    private void setupClampedFloatingOrb() {
        floatingOrb.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY, downRawX, downRawY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                int parentW = rootFrame.getWidth();
                int parentH = rootFrame.getHeight();
                int margin = dp(10);
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = v.getX() - ev.getRawX();
                        dY = v.getY() - ev.getRawY();
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.hypot(ev.getRawX() - downRawX, ev.getRawY() - downRawY) > dp(6)) moved = true;
                        float targetX = ev.getRawX() + dX;
                        float targetY = ev.getRawY() + dY;
                        float maxX = Math.max(margin, parentW - v.getWidth() - margin);
                        float maxY = Math.max(dp(52), parentH - v.getHeight() - margin);
                        v.setX(Math.max(margin, Math.min(maxX, targetX)));
                        v.setY(Math.max(dp(52), Math.min(maxY, targetY)));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            bounce(v);
                            showFloatingControllerPanel();
                        } else {
                            // Snap smoothly to nearest left/right edge inside safe margin
                            float midX = parentW / 2f;
                            float snapX = (v.getX() + v.getWidth() / 2f < midX) ? margin : Math.max(margin, parentW - v.getWidth() - margin);
                            v.animate().x(snapX).setDuration(140).start();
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
        SlotManager.allocateSlot(this, profile);
        setTaskDescription(new ActivityManager.TaskDescription("Browser 4.0 [#" + getSlotNumber() + "] " + profile.optString("name", "X-PRO")));

        if (primaryWeb != null) {
            try { primaryWeb.stopLoading(); primaryWeb.destroy(); } catch (Exception ignored) {}
            primaryWeb = null;
        }
        primarySlot.removeAllViews();

        final String fallbackHdr = profile.optString("cookies_header", "");
        final String startUrl = profile.optString("start_url", ConfigStore.getDefaultStartUrl(this));

        CookieVault.restoreAsync(this, pid, fallbackHdr, () -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || !pid.equals(activeLoadedPid)) return;
            sessionRestored = true;
            primaryWeb = buildHardenedWebView(profile, true);
            primarySlot.addView(primaryWeb);
            primaryWeb.loadUrl(startUrl.isEmpty() ? "https://x.com/home" : startUrl);

            // Auto-enable Dual Multi-View if user turned it ON globally in Control Hub!
            if (ConfigStore.isMultiViewEnabled(this)) {
                setDualViewVisible(true);
            }
        }));
    }

    private WebView buildHardenedWebView(final JSONObject prof, final boolean isPrimary) {
        WebView wv = new WebView(this);
        wv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        int zoomPct = prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(this));
        wv.setInitialScale(zoomPct);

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

        // Strip X-Requested-With package header so X cannot detect embedded WebView!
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
                return u.startsWith("intent://") || u.startsWith("twitter://") || u.startsWith("fb://");
            }
            @Override public void onPageStarted(WebView v, String url, Bitmap fav) {
                if (isPrimary && url != null && url.startsWith("http")) {
                    if (!etUrl.hasFocus()) etUrl.setText(url);
                    progressBar.setProgress(25);
                }
                v.evaluateJavascript(StealthJsBuilder.buildStealth(getApplicationContext(), prof), null);
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (isPrimary) {
                    progressBar.setProgress(0);
                    if (url != null && url.startsWith("http") && !etUrl.hasFocus()) etUrl.setText(url);
                    if (sessionRestored && url != null && url.contains("x.com")) CookieVault.snapshot(getApplicationContext(), activeLoadedPid);
                }
                v.evaluateJavascript(StealthJsBuilder.buildZoomCss(prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(getApplicationContext()))), null);
                // Lazy Lightweight Load: ONLY sniffer + passive username sync (Zero lag!)
                String sn = loadAsset("x_sniffer_v4.js");
                if (!sn.isEmpty()) v.evaluateJavascript(sn, null);
                String au = loadAsset("x_automator_v4.js");
                if (!au.isEmpty()) v.evaluateJavascript(au, null);
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) {
                if (isPrimary) progressBar.setProgress(p >= 100 ? 0 : p);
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
                startActivityForResult(Intent.createChooser(in, "ফাইল সিলেক্ট করো"), REQ_UPLOAD);
                return true;
            }
        });
        return wv;
    }

    // DUAL MULTI-VIEW CONTROLLER (2 Profiles on 1 Screen!)
    private void setDualViewVisible(boolean show) {
        dualViewActive = show;
        if (!show) {
            dualDividerBar.setVisibility(View.GONE);
            secondarySlot.setVisibility(View.GONE);
            if (secondaryWeb != null) {
                try { secondaryWeb.stopLoading(); secondaryWeb.destroy(); } catch (Exception ignored) {}
                secondaryWeb = null;
            }
            secondarySlot.removeAllViews();
            return;
        }
        dualDividerBar.setVisibility(View.VISIBLE);
        secondarySlot.setVisibility(View.VISIBLE);
        if (secondaryProfile == null) {
            JSONArray all = ProfileDatabase.loadProfiles(this);
            for (int i = 0; i < all.length(); i++) {
                JSONObject o = all.optJSONObject(i);
                if (o != null && !o.optString("id").equals(activeLoadedPid)) { secondaryProfile = o; break; }
            }
            if (secondaryProfile == null) secondaryProfile = profile;
        }
        loadSecondaryView(secondaryProfile);
    }

    private void loadSecondaryView(JSONObject prof2) {
        if (prof2 == null) return;
        secondaryProfile = prof2;
        tvDualSecondName.setText("⚡ View 2: " + prof2.optString("name", "X-PRO 2"));
        if (secondaryWeb != null) {
            try { secondaryWeb.stopLoading(); secondaryWeb.destroy(); } catch (Exception ignored) {}
        }
        secondarySlot.removeAllViews();
        secondaryWeb = buildHardenedWebView(prof2, false);
        secondarySlot.addView(secondaryWeb);
        secondaryWeb.loadUrl(prof2.optString("start_url", "https://x.com/home"));
    }

    private void pickSecondProfileForDualView() {
        final JSONArray all = ProfileDatabase.loadProfiles(this);
        if (all.length() == 0) return;
        String[] labels = new String[all.length()];
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            labels[i] = o.optString("name") + (o.optString("x_user").isEmpty() ? "" : (" (@" + o.optString("x_user") + ")"));
        }
        new AlertDialog.Builder(this).setTitle("🖥️ View 2-এর জন্য প্রোফাইল বেছে নাও")
            .setItems(labels, (d, w) -> loadSecondaryView(all.optJSONObject(w)))
            .setNegativeButton("বাতিল", null).show();
    }

    // COMPACT GLASS FLOATING CONTROLLER (Inside Screen Bounds — Light, Opacity, X Tools, Multi-View!)
    private void showFloatingControllerPanel() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#0C1221"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(16), dp(14), dp(16), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText("⚡ Browser 4.0 — " + (profile != null ? profile.optString("name", "X-PRO") : "X-PRO"));
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(15f); head.setPadding(0, 0, 0, dp(10));
        lay.addView(head);

        // 🔆 Screen Light / Dimmer Slider
        final TextView tvDim = new TextView(this);
        tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট কমানো/বাড়ানো): " + Math.round(ConfigStore.getDimmerAlpha(this) * 100) + "%");
        tvDim.setTextColor(Color.WHITE); tvDim.setTextSize(12f);
        SeekBar sbDim = new SeekBar(this); sbDim.setMax(75);
        sbDim.setProgress(Math.round(ConfigStore.getDimmerAlpha(this) * 100));
        sbDim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float a = p / 100f; ConfigStore.setDimmerAlpha(BrowserActivity.this, a);
                dimmerOverlay.setAlpha(a); tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট কমানো/বাড়ানো): " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        lay.addView(tvDim); lay.addView(sbDim);

        // 👻 Floating Button Opacity Slider
        final TextView tvOp = new TextView(this);
        tvOp.setText("👻 ফ্লোটিং বাটন অপাসিটি: " + Math.round(ConfigStore.getOrbOpacity(this) * 100) + "%");
        tvOp.setTextColor(Color.WHITE); tvOp.setTextSize(12f); tvOp.setPadding(0, dp(8), 0, 0);
        SeekBar sbOp = new SeekBar(this); sbOp.setMax(80);
        sbOp.setProgress(Math.max(0, Math.round(ConfigStore.getOrbOpacity(this) * 100) - 20));
        sbOp.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                int pct = p + 20; float a = pct / 100f;
                ConfigStore.setOrbOpacity(BrowserActivity.this, a);
                floatingOrb.setAlpha(a); tvOp.setText("👻 ফ্লোটিং বাটন অপাসিটি: " + pct + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        lay.addView(tvOp); lay.addView(sbOp);

        // Action Buttons (Clean, Spacious, Tactile)
        lay.addView(panelBtn(dualViewActive ? "🖥️ Dual Multi-View বন্ধ করো" : "🖥️ Dual Multi-View চালু করো (১ স্ক্রিনে ২টা)", R.drawable.bg_btn_cyan, "#060B16", v -> { dlg.dismiss(); setDualViewVisible(!dualViewActive); }));
        lay.addView(panelBtn("🔑 কুকি ভল্ট ও user:pass:authtoken লগইন", R.drawable.bg_btn_primary, "#060B16", v -> { dlg.dismiss(); showCookieVaultDialog(); }));
        lay.addView(panelBtn("⚡ X Anti-Bot কাস্টম রানার (Like / Follow / Mix)", R.drawable.bg_btn_surface, "#FFFFFF", v -> { dlg.dismiss(); showAntiBotPicker(); }));
        lay.addView(panelBtn("🎬 X Video Card Studio (Auto Post + Pin)", R.drawable.bg_btn_surface, "#FFFFFF", v -> { dlg.dismiss(); evalPrimary(loadAsset("x_card_v4.js") + ";if(window.__b40Card)window.__b40Card.open();"); }));
        lay.addView(panelBtn("🛡️ ফিঙ্গারপ্রিন্ট ও স্টিলথ সেলফ-অডিট", R.drawable.bg_btn_surface, "#FFFFFF", v -> {
            dlg.dismiss();
            new AlertDialog.Builder(this).setTitle("🛡️ Fingerprint Self-Audit")
                .setMessage(FingerprintMatrixEngine.getSelfAuditSummary(profile) + "\n\n" + CromiteBridge.getActiveWebViewEngineInfo(this))
                .setPositiveButton("ঠিক আছে", null).show();
        }));
        lay.addView(panelBtn("🚀 Cromite-এ এই পেজ ওপেন করো (Cromite Bridge)", R.drawable.bg_btn_surface, "#00E5FF", v -> {
            dlg.dismiss();
            String u = primaryWeb != null && primaryWeb.getUrl() != null ? primaryWeb.getUrl() : "https://x.com/home";
            if (!CromiteBridge.openInCromiteCustomTab(this, u)) {
                Toast.makeText(this, "⚠️ ফোনে Cromite ইনস্টল নেই — Control Hub থেকে অফিশিয়াল Cromite নামাও!", Toast.LENGTH_LONG).show();
            }
        }));
        lay.addView(panelBtn("↻ পেজ রিলোড করো", R.drawable.bg_btn_surface, "#FFFFFF", v -> { dlg.dismiss(); if (primaryWeb != null) primaryWeb.reload(); }));
        lay.addView(panelBtn("✕ বন্ধ করো", R.drawable.bg_btn_danger, "#FFFFFF", v -> dlg.dismiss()));

        sv.addView(lay);
        dlg.show();
    }

    private Button panelBtn(String txt, int bgRes, String txtHex, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(txt); b.setTextColor(Color.parseColor(txtHex)); b.setTextSize(12.2f); b.setAllCaps(false);
        b.setBackgroundResource(bgRes);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        lp.setMargins(0, dp(7), 0, 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> { bounce(v); click.onClick(v); });
        return b;
    }

    private void showAntiBotPicker() {
        String[] modes = {
            "❤️ অটো-লাইক (10/30/50/70/100 + কাস্টম)",
            "🔥 নিউ অ্যাকাউন্ট গ্রোথ মিক্স (Like+Bookmark+Follow)",
            "➕ অটো-ফলো (কাস্টম সংখ্যা + হিউম্যান ডিলে)",
            "🔖 অটো-বুকমার্ক (কাস্টম সংখ্যা)",
            "🔁 অটো-রিপোস্ট / Retweet",
            "🧹 আনলাইক ক্লিনার",
            "🧹 আনফলো ক্লিনার"
        };
        final String[] keys = {"like", "mix", "follow", "bookmark", "retweet", "unlike", "unfollow"};
        new AlertDialog.Builder(this).setTitle("⚡ X Anti-Bot কাস্টম রানার").setItems(modes, (d, w) -> {
            String code = loadAsset("x_automator_v4.js") + ";if(window.__b40Auto)window.__b40Auto.open('" + keys[w] + "','" + modes[w].substring(0, Math.min(24, modes[w].length())) + "');";
            evalPrimary(code);
        }).setNegativeButton("বাতিল", null).show();
    }

    private void showCookieVaultDialog() {
        JSONObject live = CookieVault.readLiveCookies();
        String tok = live.optString("authToken", profile != null ? profile.optString("auth_token", "") : "");
        final EditText et = new EditText(this);
        et.setHint("user:pass:authtoken অথবা শুধু authtoken পেস্ট করো");
        et.setText(tok.isEmpty() ? "" : ("auth_token=" + tok + ";"));
        et.setMinLines(3); et.setTextSize(12f);
        new AlertDialog.Builder(this).setTitle("🔑 কুকি ও টোকেন ভল্ট (" + live.optInt("count", 0) + ")").setView(et)
            .setPositiveButton("লগইন ও সেভ 🚀", (d, w) -> {
                String raw = et.getText().toString().trim();
                if (raw.isEmpty()) return;
                CredentialParser.Parsed p = CredentialParser.parseLine(raw);
                CredentialParser.applyToProfile(profile, p);
                ProfileDatabase.updateProfileFields(this, activeLoadedPid, profile);
                CookieVault.restoreAsync(this, activeLoadedPid, profile.optString("cookies_header", raw), () -> runOnUiThread(() -> {
                    if (primaryWeb != null) primaryWeb.loadUrl("https://x.com/home");
                    Toast.makeText(this, "🍪 লগইন সফল ✅", Toast.LENGTH_SHORT).show();
                }));
            })
            .setNeutralButton("📋 কপি Token", (d, w) -> copyClip("auth_token", tok))
            .setNegativeButton("বন্ধ", null).show();
    }

    private void showBookmarksDialog() {
        final JSONArray bms = ProfileDatabase.loadBookmarks(this);
        String[] labels = new String[bms.length() + 1];
        for (int i = 0; i < bms.length(); i++) labels[i] = bms.optJSONObject(i).optString("title");
        labels[bms.length()] = "＋ বর্তমান পেজ বুকমার্ক করো";
        new AlertDialog.Builder(this).setTitle("🔖 X কুইক বুকমার্কস").setItems(labels, (d, w) -> {
            if (w == bms.length()) {
                if (primaryWeb != null && primaryWeb.getUrl() != null) {
                    try {
                        bms.put(new JSONObject().put("title", "⭐ " + (primaryWeb.getTitle() == null ? "Page" : primaryWeb.getTitle())).put("url", primaryWeb.getUrl()));
                        ProfileDatabase.saveBookmarks(this, bms);
                        Toast.makeText(this, "⭐ বুকমার্ক সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {}
                }
            } else {
                String u = bms.optJSONObject(w).optString("url", "https://x.com/home");
                navigateSmart(primaryWeb, u);
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void evalPrimary(String js) {
        if (primaryWeb != null && js != null && !js.isEmpty()) primaryWeb.evaluateJavascript(js, null);
    }

    private void navigateSmart(WebView w, String in) {
        if (w == null || in.isEmpty()) return;
        if (in.startsWith("http://") || in.startsWith("https://")) w.loadUrl(in);
        else if (!in.contains(" ") && in.contains(".")) w.loadUrl("https://" + in);
        else { try { w.loadUrl("https://www.google.com/search?q=" + URLEncoder.encode(in, "UTF-8")); } catch (Exception e) { w.loadUrl("https://www.google.com/search?q=" + in); } }
    }

    private void minimizeToController() {
        if (sessionRestored && !activeLoadedPid.isEmpty()) CookieVault.snapshot(this, activeLoadedPid);
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(i);
    }

    private void triggerDownload(String url, String mime) {
        if (Build.VERSION.SDK_INT < 29 && Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != PackageManager.PERMISSION_GRANTED) {
            pendingDlUrl = url;
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, REQ_DL_PERM);
            return;
        }
        String ua = primaryWeb != null ? primaryWeb.getSettings().getUserAgentString() : FingerprintMatrixEngine.generateValidatedMobileUA();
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
        if (primaryWeb != null && primaryWeb.canGoBack()) { primaryWeb.goBack(); return; }
        long now = System.currentTimeMillis();
        if (now - lastBackMs < 2000) minimizeToController();
        else { lastBackMs = now; Toast.makeText(this, "◀ আবার Back চাপলে ব্যাকগ্রাউন্ডে মিনিমাইজ হবে (রিফ্রেশ হবে না!)", Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onPause() {
        super.onPause();
        if (sessionRestored && !activeLoadedPid.isEmpty()) CookieVault.snapshot(this, activeLoadedPid);
    }

    @Override protected void onDestroy() {
        if (sessionRestored && !activeLoadedPid.isEmpty()) CookieVault.snapshot(this, activeLoadedPid);
        if (primaryWeb != null) { try { primaryWeb.destroy(); } catch (Exception ignored) {} }
        if (secondaryWeb != null) { try { secondaryWeb.destroy(); } catch (Exception ignored) {} }
        super.onDestroy();
    }

    private class B40Bridge {
        @JavascriptInterface public void onUserDetected(String u) {
            if (u == null || u.trim().isEmpty() || !sessionRestored || activeLoadedPid.isEmpty()) return;
            String clean = u.trim();
            try {
                String cur = profile != null ? profile.optString("x_status", "NEW") : "NEW";
                String nextSt = "SUSPENDED".equals(cur) ? "SUSPENDED" : "LIVE";
                if (profile != null) { profile.put("x_user", clean); profile.put("x_status", nextSt); }
                ProfileDatabase.updateProfileFields(getApplicationContext(), activeLoadedPid, new JSONObject().put("x_user", clean).put("x_status", nextSt));
            } catch (Exception ignored) {}
        }
        @JavascriptInterface public void onAccountSuspended() {
            if (!sessionRestored || activeLoadedPid.isEmpty()) return;
            try { if (profile != null) profile.put("x_status", "SUSPENDED"); } catch (Exception ignored) {}
            ProfileDatabase.updateProfileField(getApplicationContext(), activeLoadedPid, "x_status", "SUSPENDED");
            runOnUiThread(() -> Toast.makeText(BrowserActivity.this, "🔴 অ্যাকাউন্ট SUSPENDED/LOCKED ধরা পড়েছে!", Toast.LENGTH_LONG).show());
        }
        @JavascriptInterface public void downloadUrl(String u) {
            if (u != null && u.startsWith("http")) runOnUiThread(() -> triggerDownload(u, "video/mp4"));
        }
        @JavascriptInterface public void copyText(String lbl, String txt) {
            runOnUiThread(() -> copyClip(lbl, txt));
        }
    }
}

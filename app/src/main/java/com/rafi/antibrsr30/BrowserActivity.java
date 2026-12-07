package com.rafi.antibrsr30;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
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
import java.util.concurrent.CopyOnWriteArrayList;

public class BrowserActivity extends Activity {

    private static final String[] AD_DOMAINS = {"doubleclick.net","googlesyndication.com","googleadservices.com","adnxs.com","taboola.com","outbrain.com","popads.net","exoclick.com"};
    private FrameLayout webContainer;
    private LinearLayout tabStrip, shortcutStrip, floatingToolsPanel;
    private ProgressBar progressBar;
    private EditText etUrl;
    private SharedPreferences sp;
    private JSONObject profile;
    private String activeLoadedPid = "";
    private volatile boolean sessionRestored = false;
    private int currentProfileIdx = 0;

    private List<WebView> tabs = new ArrayList<>();
    private List<String> tabTitles = new ArrayList<>(), tabUrls = new ArrayList<>();
    private int activeIdx = 0;

    private CopyOnWriteArrayList<String> sniffedMp4 = new CopyOnWriteArrayList<>();
    private ValueCallback<Uri[]> pendingUploadCallback;
    private String pendingDownloadUrl;
    private static final int REQ_FILE_UPLOAD = 907, REQ_DL_PERM = 908, REQ_MEDIA_PERM = 909;
    private PermissionRequest pendingWebPermReq = null;
    protected int getSlotNumber() { return 0; }
    private boolean desktopMode = false, forceDarkLocal = false, adBlockLocal = false;
    private int liveZoomPct = 85;
    private long lastBackPressMs = 0L;
    private final Map<String, String> assetJsCache = new HashMap<>();

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    public void feedback(View v) {
        if (DevConfigStore.isSoundOn(this) && v != null) { try { v.playSoundEffect(SoundEffectConstants.CLICK); } catch (Exception ignored) {} }
        int ms = DevConfigStore.getVibrateMs(this);
        if (ms > 0) {
            try {
                Vibrator vb = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (vb != null && vb.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= 26) vb.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                    else vb.vibrate(ms);
                }
            } catch (Exception ignored) {}
        }
    }

    private Drawable btn3DBox(String tH, String bH, String strk, int rad) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ Color.parseColor(tH), Color.parseColor(bH) });
        g.setCornerRadius(dp(rad));
        if (strk != null) g.setStroke(dp(1), Color.parseColor(strk));
        if (Build.VERSION.SDK_INT >= 21) return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#44FFFFFF")), g, null);
        return g;
    }

    public void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✅", Toast.LENGTH_SHORT).show();
    }

    private String loadAssetJs(String name) {
        if (assetJsCache.containsKey(name)) return assetJsCache.get(name);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open(name), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l).append("\n");
            br.close();
            String res = sb.toString();
            assetJsCache.put(name, res);
            return res;
        } catch (Exception ignored) { return ""; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        sp = getSharedPreferences("ANTIBRSR_V30", MODE_PRIVATE);
        forceDarkLocal = sp.getBoolean("global_force_dark", false);
        adBlockLocal = sp.getBoolean("global_adblock", false);
        liveZoomPct = DevConfigStore.getDefaultZoomPct(this);
        buildBrowserUI();
        loadProfileFromIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // Check if user wants to STOP & destroy background session
        if (intent.getBooleanExtra("force_stop", false)) {
            safeSnapshotAndTabs();
            finish();
            return;
        }
        // ZERO-REFRESH RESUME: If reopening the SAME running profile, do NOT reload or clear WebView!
        try {
            String raw = intent.getStringExtra("profile_json");
            if (raw != null && !raw.isEmpty()) {
                String incomingId = new JSONObject(raw).optString("id", "");
                if (!incomingId.isEmpty() && incomingId.equals(activeLoadedPid) && !tabs.isEmpty()) {
                    Toast.makeText(this, "⚡ রিজিউম হয়েছে (কোনো রিফ্রেশ ছাড়াই!) ✅", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {}
        safeSnapshotAndTabs();
        loadProfileFromIntent(intent);
    }

    private void minimizeToControllerRoom() {
        safeSnapshotAndTabs();
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(i);
    }

    private void safeSnapshotAndTabs() {
        if (sessionRestored && profile != null && !activeLoadedPid.isEmpty() && activeLoadedPid.equals(profile.optString("id"))) {
            if (DevConfigStore.isAutoSnapshot(this)) CookieVaultEngine.snapshotProfileCookies(this, activeLoadedPid);
            try {
                JSONArray saved = new JSONArray();
                for (int i = 0; i < tabUrls.size(); i++) {
                    String u = tabUrls.get(i);
                    if (u != null && u.startsWith("http")) {
                        saved.put(new JSONObject().put("title", tabTitles.get(i)).put("url", u));
                    }
                }
                if (saved.length() > 0) {
                    profile.put("saved_tabs", saved);
                    ProfileStore.updateProfileFields(this, activeLoadedPid, new JSONObject().put("saved_tabs", saved));
                }
            } catch (Exception ignored) {}
        }
    }

    public void showActiveProfilesSwitcher() {
        final List<JSONObject> running = ActiveSessionRegistry.getRunningList();
        if (running.isEmpty()) { Toast.makeText(this, "কোনো অ্যাক্টিভ প্রোফাইল নেই!", Toast.LENGTH_SHORT).show(); return; }
        String[] labels = new String[running.size()];
        for (int i = 0; i < running.size(); i++) {
            JSONObject o = running.get(i);
            boolean cur = profile != null && o.optString("id").equals(profile.optString("id"));
            labels[i] = (cur ? "🟢 [ACTIVE] " : "⚡ ") + o.optString("name") + " (" + o.optString("last_opened", "") + ")";
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("🔄 খোলা প্রোফাইল সুইচার (" + running.size() + "/" + ActiveSessionRegistry.getMaxOpenLimit(this) + ")")
            .setItems(labels, (d, w) -> {
                JSONObject target = running.get(w);
                safeSnapshotAndTabs();
                Intent fake = new Intent();
                fake.putExtra("profile_json", target.toString());
                loadProfileFromIntent(fake);
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    private void loadProfileFromIntent(Intent intent) {
        sessionRestored = false;
        sniffedMp4.clear();
        try {
            currentProfileIdx = intent.getIntExtra("profile_idx", 0);
            String raw = intent.getStringExtra("profile_json");
            profile = (raw != null && !raw.isEmpty()) ? new JSONObject(raw) : new JSONObject().put("id", "def").put("name", "TWITTER 1");
            desktopMode = profile.optBoolean("desktop", false);
            liveZoomPct = profile.has("zoom_pct") ? profile.optInt("zoom_pct", DevConfigStore.getDefaultZoomPct(this)) : DevConfigStore.getDefaultZoomPct(this);
        } catch (Exception e) { profile = new JSONObject(); }

        final String targetPid = profile.optString("id", "def");
        activeLoadedPid = targetPid;
        ActiveSessionRegistry.markOpened(this, profile);
        setTaskDescription(new ActivityManager.TaskDescription("⚡ [#" + getSlotNumber() + "] " + profile.optString("name", "Profile")));

        for (WebView w : tabs) {
            try { w.stopLoading(); w.clearCache(true); w.clearFormData(); w.destroy(); } catch (Exception ignored) {}
        }
        tabs.clear(); tabTitles.clear(); tabUrls.clear();
        webContainer.removeAllViews();

        applyProxy(profile.optString("proxy", ""));
        renderShortcuts();

        final String fallbackHeader = profile.optString("cookies_header", "");
        final String startUrl = profile.optString("start_url", DevConfigStore.getDefaultStartUrl(this));

        CookieVaultEngine.restoreProfileCookiesAsync(this, targetPid, fallbackHeader, () -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || !targetPid.equals(activeLoadedPid)) return;
            sessionRestored = true;
            // Restore saved open tabs for this profile (Normal Browser Behavior!)
            JSONArray saved = profile.optJSONArray("saved_tabs");
            if (saved != null && saved.length() > 0) {
                for (int i = 0; i < Math.min(saved.length(), 8); i++) {
                    JSONObject t = saved.optJSONObject(i);
                    if (t != null && t.optString("url").startsWith("http")) {
                        createNewTab(t.optString("title", "Tab"), t.optString("url"), true);
                    }
                }
            }
            if (tabs.isEmpty()) {
                createNewTab("Home", startUrl.isEmpty() ? "https://x.com/" : startUrl, true);
            }
        }));
    }

    private void applyProxy(String px) {
        try {
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) return;
            String s = px == null ? "" : px.trim();
            if (s.isEmpty()) { ProxyController.getInstance().clearProxyOverride(Runnable::run, () -> {}); return; }
            String sch = s.startsWith("socks5://") ? "socks5://" : "http://";
            String c = s.replaceFirst("^(socks5|https|http)://", "");
            if (c.contains("@")) c = c.substring(c.indexOf("@") + 1);
            String[] p = c.split(":");
            if (p.length >= 2) {
                ProxyController.getInstance().setProxyOverride(new ProxyConfig.Builder().addProxyRule(sch + p[0] + ":" + p[1]).build(), Runnable::run, () -> {});
            }
        } catch (Throwable ignored) {}
    }

    public int getLiveZoomPct() { return liveZoomPct; }
    public boolean isForceDark() { return forceDarkLocal; }
    public boolean isDesktopMode() { return desktopMode; }
    public List<String> getSniffedMediaSnapshot() { return new ArrayList<>(sniffedMp4); }
    public String getActiveUrl() { return tabs.isEmpty() ? "" : tabUrls.get(activeIdx); }
    public void loadActiveUrl(String u) { if (!tabs.isEmpty() && u != null && !u.isEmpty()) tabs.get(activeIdx).loadUrl(u); }
    public void evalActiveJs(String js) {
        if (tabs.isEmpty() || js == null || js.isEmpty()) return;
        WebView w = tabs.get(activeIdx);
        // Lazy-inject required engine right before executing script!
        if (js.contains("__b33AntiBot")) { String c = loadAssetJs("x_antibot_runner_v3.js"); if (!c.isEmpty()) w.evaluateJavascript(c, null); }
        if (js.contains("__b30Auto"))    { String c = loadAssetJs("x_turbo_automator_v3.js"); if (!c.isEmpty()) w.evaluateJavascript(c, null); }
        if (js.contains("__b30Card"))    { String c = loadAssetJs("x_card_studio_v3.js"); if (!c.isEmpty()) w.evaluateJavascript(c, null); }
        if (js.contains("__b32AdsAuto")) { String c = loadAssetJs("x_ads_automator_v3.js"); if (!c.isEmpty()) w.evaluateJavascript(c, null); }
        if (js.contains("__b30ToggleHub")) { String c = loadAssetJs("x_hub_v3.js"); if (!c.isEmpty()) w.evaluateJavascript(c, null); }
        w.evaluateJavascript(js, null);
    }

    public void showBookmarksDrawer() {
        final JSONArray bms = ProfileStore.loadBookmarks(this);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#0B1120"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(12), dp(12), dp(12), dp(12));
        final android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText("🔖 কুইক বুকমার্কস (" + bms.length() + "টি)");
        head.setTextColor(Color.parseColor("#38BDF8")); head.setTextSize(14f); head.setTypeface(UiTheme3D.FONT_TITLE);
        head.setPadding(0, 0, 0, dp(10));
        lay.addView(head);

        for (int i = 0; i < bms.length(); i += 3) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, dp(6)); row.setLayoutParams(rlp);
            for (int j = 0; j < 3; j++) {
                if (i + j >= bms.length()) break;
                final JSONObject o = bms.optJSONObject(i + j);
                if (o == null) continue;
                final String title = o.optString("title"), targetUrl = o.optString("url");
                Button b = new Button(this);
                b.setText(title); b.setTextColor(Color.WHITE); b.setTextSize(10.5f); b.setAllCaps(false); b.setTypeface(UiTheme3D.FONT_TITLE);
                b.setMinHeight(0); b.setMinimumHeight(0); b.setSingleLine(true); b.setPadding(dp(4), dp(9), dp(4), dp(9));
                b.setBackground(UiTheme3D.make3DButton(this, "#1E293B", "#0F172A", "#38BDF8", 10));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                blp.setMargins(dp(2), 0, dp(2), 0); b.setLayoutParams(blp);
                b.setOnClickListener(v -> {
                    feedback(v); dlg.dismiss();
                    if (targetUrl.contains("/i/profile") || title.contains("Prof")) {
                        String u = profile != null ? profile.optString("x_user", "").trim() : "";
                        if (!u.isEmpty()) navigateSmart("https://x.com/" + u);
                        else evalActiveJs("(function(){let p=document.querySelector('a[data-testid=\"AppTabBar_Profile_Link\"]');if(p)p.click();else location.href='https://x.com/i/profile';})();");
                    } else navigateSmart(targetUrl);
                });
                row.addView(b);
            }
            lay.addView(row);
        }

        LinearLayout fRow = new LinearLayout(this); fRow.setOrientation(LinearLayout.HORIZONTAL); fRow.setPadding(0, dp(6), 0, 0);
        Button bAdd = new Button(this); bAdd.setText("＋ বর্তমান পেজ সেভ"); bAdd.setTextColor(Color.parseColor("#0B1120")); bAdd.setAllCaps(false); bAdd.setTypeface(UiTheme3D.FONT_TITLE);
        bAdd.setBackground(UiTheme3D.make3DButton(this, "#10B981", "#059669", "#A7F3D0", 10));
        bAdd.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        bAdd.setOnClickListener(v -> {
            if (tabs.isEmpty()) return;
            try {
                JSONArray a = ProfileStore.loadBookmarks(this);
                a.put(new JSONObject().put("title", "⭐ " + tabTitles.get(activeIdx)).put("url", tabUrls.get(activeIdx)));
                ProfileStore.saveBookmarks(this, a); dlg.dismiss();
                Toast.makeText(this, "⭐ বুকমার্ক সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {}
        });
        Button bX = new Button(this); bX.setText("✕ বন্ধ"); bX.setTextColor(Color.WHITE); bX.setAllCaps(false); bX.setTypeface(UiTheme3D.FONT_TITLE);
        bX.setBackground(UiTheme3D.make3DButton(this, "#EF4444", "#991B1B", "#FCA5A5", 10));
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); xlp.setMargins(dp(6), 0, 0, 0); bX.setLayoutParams(xlp);
        bX.setOnClickListener(v -> dlg.dismiss());
        fRow.addView(bAdd); fRow.addView(bX); lay.addView(fRow);
        sv.addView(lay); dlg.show();
    }

    public void showUnifiedToolsSheet() {
        String[] items = {
            "📜 ৫০টি ওয়ার্কিং স্ক্রিপ্ট (Anti-Bot কাস্টম রানার)",
            "🎬 X Video Card Studio (অটো কার্ড পোস্ট)",
            "🎯 X Ads Auto-Setup & ৩-পোস্ট ওয়ার্মআপ",
            "⚡ X Pro Hub প্যানেল (টগল)",
            "🧰 ফ্লোটিং Mail + Number + Shortener পপআপ",
            "🔖 ম্যানুয়াল Bookmarklets ভল্ট",
            "⚙️ কাস্টম স্ক্রিপ্ট ON/OFF ম্যানেজার"
        };
        new android.app.AlertDialog.Builder(this).setTitle("⚡ ব্রাউজার প্রো টুলবক্স").setItems(items, (d, w) -> {
            if (w == 0) BrowserDialogsHelper.show50ScriptsDialog(this);
            else if (w == 1) launchCardStudio();
            else if (w == 2) launchAdsAutoSetup();
            else if (w == 3) evalActiveJs("if(window.__b30ToggleHub)window.__b30ToggleHub();");
            else if (w == 4) toggleFloatingToolsPopup();
            else if (w == 5) BrowserDialogsHelper.openBookmarklets(this);
            else BrowserDialogsHelper.showInBrowserScriptsToggle(this);
        }).setNegativeButton("বন্ধ", null).show();
    }

    public void setLiveZoom(int pct) {
        liveZoomPct = Math.max(50, Math.min(130, pct));
        if (!tabs.isEmpty()) {
            WebView w = tabs.get(activeIdx);
            w.setInitialScale(liveZoomPct);
            w.evaluateJavascript(StealthInjector.buildZoomCssJs(liveZoomPct), null);
        }
    }

    public void adjustLiveZoom(int delta) { setLiveZoom(liveZoomPct + delta); }

    public void rotateActiveUa() {
        if (tabs.isEmpty()) return;
        String ua = desktopMode ? FingerprintDatabase.pickRandomDesktopUA(this) : FingerprintDatabase.pickRandomMobileUA(this);
        tabs.get(activeIdx).getSettings().setUserAgentString(ua);
        tabs.get(activeIdx).reload();
        Toast.makeText(this, "🎭 ফ্রেশ রিয়েল Chrome UA সেট হয়েছে ✅", Toast.LENGTH_SHORT).show();
    }

    public void toggleForceDark() {
        forceDarkLocal = !forceDarkLocal;
        if (!tabs.isEmpty()) tabs.get(activeIdx).reload();
    }

    public void toggleDesktopMode() {
        desktopMode = !desktopMode;
        if (!tabs.isEmpty()) {
            tabs.get(activeIdx).getSettings().setUserAgentString(desktopMode ? FingerprintDatabase.pickRandomDesktopUA(this) : FingerprintDatabase.pickRandomMobileUA(this));
            tabs.get(activeIdx).reload();
        }
    }

    public void deepWipeActiveProfile() {
        final String pid = profile != null ? profile.optString("id", "") : "";
        CookieVaultEngine.clearProfileVaultFile(this, pid);
        try {
            JSONObject clr = new JSONObject().put("auth_token", "").put("cookies_header", "").put("cookies_json", "[]").put("x_user", "").put("saved_tabs", new JSONArray());
            ProfileStore.updateProfileFields(this, pid, clr);
            if (profile != null) { profile.put("auth_token", ""); profile.put("cookies_header", ""); profile.put("x_user", ""); profile.put("saved_tabs", new JSONArray()); }
        } catch (Exception ignored) {}
        CookieVaultEngine.restoreProfileCookiesAsync(this, pid, "", () -> runOnUiThread(() -> {
            if (!tabs.isEmpty()) {
                WebView w = tabs.get(activeIdx);
                w.clearCache(true);
                w.getSettings().setUserAgentString(FingerprintDatabase.pickRandomMobileUA(this));
                w.loadUrl("https://x.com/");
            }
            Toast.makeText(this, "🧹 প্রোফাইলের সব ডাটা ও কুকি ক্লিয়ার হয়েছে ✅", Toast.LENGTH_SHORT).show();
        }));
    }

    public void setAutoSpeedMode(String mode) {
        sp.edit().putString("auto_speed_mode", mode).apply();
        Toast.makeText(this, "⚡ অটোমেশন স্পিড: " + mode + " ✅", Toast.LENGTH_SHORT).show();
    }

    public void togglePauseOnChallenge() {
        boolean next = !DevConfigStore.isPauseOnChallenge(this);
        sp.edit().putBoolean("auto_pause_challenge", next).apply();
        Toast.makeText(this, next ? "🛡️ Pause-on-Challenge: ON" : "⚠️ Pause-on-Challenge: OFF", Toast.LENGTH_SHORT).show();
    }

    public void launchCardStudio() {
        if (tabs.isEmpty()) return;
        String cardJs = loadAssetJs("x_card_studio_v3.js");
        if (!cardJs.isEmpty()) tabs.get(activeIdx).evaluateJavascript(cardJs + ";if(window.__b30Card)window.__b30Card.open();", null);
        else tabs.get(activeIdx).evaluateJavascript(ProfileStore.BUILTIN_X_VIDEO_CARD_JS, null);
        Toast.makeText(this, BarakahHudEngine.awardAction(this, 25, "X Video Card Studio"), Toast.LENGTH_SHORT).show();
    }

    public void launchAdsAutoSetup() {
        if (tabs.isEmpty()) return;
        String js = loadAssetJs("x_ads_automator_v3.js");
        if (!js.isEmpty()) tabs.get(activeIdx).evaluateJavascript(js + ";if(window.__b32AdsAuto)window.__b32AdsAuto.open();", null);
    }

    public void toggleFloatingToolsPopup() {
        if (floatingToolsPanel == null) return;
        floatingToolsPanel.setVisibility(floatingToolsPanel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    public void turboNextProfile(boolean isBanComeback) {
        String pid = profile.optString("id");
        if (isBanComeback) {
            ProfileStore.updateProfileById(this, pid, "x_status", "SUSPENDED", "SUSPENDED");
            Toast.makeText(this, BarakahHudEngine.triggerBanComeback(this), Toast.LENGTH_LONG).show();
        } else {
            safeSnapshotAndTabs();
            Toast.makeText(this, BarakahHudEngine.awardAction(this, 40, "NEXT ID TURBO"), Toast.LENGTH_SHORT).show();
        }
        JSONArray all = ProfileStore.loadProfiles(this);
        if (all.length() == 0) { finish(); return; }
        int nextIdx = (currentProfileIdx + 1) % all.length();
        try {
            Intent fake = new Intent();
            fake.putExtra("profile_idx", nextIdx);
            fake.putExtra("profile_json", all.getJSONObject(nextIdx).toString());
            loadProfileFromIntent(fake);
        } catch (Exception e) { finish(); }
    }

    private void syncUrlBar(final String u) {
        if (u == null || u.isEmpty() || u.startsWith("javascript:") || u.equals("about:blank")) return;
        runOnUiThread(() -> {
            if (activeIdx >= 0 && activeIdx < tabUrls.size()) tabUrls.set(activeIdx, u);
            if (etUrl != null && !etUrl.hasFocus()) etUrl.setText(u);
        });
    }

    // 🧰 NATIVE PERSISTENT FLOATING POPUP (Survives ALL tab switches & page refreshes!)
    private LinearLayout buildPersistentFloatingToolsPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(btn3DBox("#111827", "#0B0F17", "#38BDF8", 14));
        if (Build.VERSION.SDK_INT >= 21) panel.setElevation(dp(12));
        panel.setPadding(dp(10), dp(8), dp(10), dp(10));
        panel.setVisibility(View.GONE);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(295), FrameLayout.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        flp.topMargin = dp(8);
        panel.setLayoutParams(flp);

        LinearLayout hdr = new LinearLayout(this); hdr.setOrientation(LinearLayout.HORIZONTAL); hdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvH = new TextView(this); tvH.setText("🧰 ফ্লোটিং টুলবক্স (ট্যাব বদলালেও কাটবে না!)");
        tvH.setTextColor(Color.parseColor("#38BDF8")); tvH.setTextSize(11f); tvH.setTypeface(null, Typeface.BOLD);
        tvH.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button bX = new Button(this); bX.setText("✕"); bX.setTextColor(Color.WHITE); bX.setTextSize(11f); bX.setMinHeight(0); bX.setMinimumHeight(0);
        bX.setPadding(dp(8), dp(3), dp(8), dp(3)); bX.setBackground(btn3DBox("#E11D48", "#9F1239", null, 8));
        bX.setOnClickListener(v -> panel.setVisibility(View.GONE));
        hdr.addView(tvH); hdr.addView(bX); panel.addView(hdr);

        final LinearLayout tabMail = new LinearLayout(this); tabMail.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout tabShort = new LinearLayout(this); tabShort.setOrientation(LinearLayout.VERTICAL); tabShort.setVisibility(View.GONE);

        LinearLayout tRow = new LinearLayout(this); tRow.setOrientation(LinearLayout.HORIZONTAL); tRow.setPadding(0, dp(6), 0, dp(6));
        Button bT1 = new Button(this); bT1.setText("📧 মেইল + 📱 নাম্বার (১২+)"); bT1.setTextColor(Color.parseColor("#0B0F17")); bT1.setTextSize(10.5f); bT1.setAllCaps(false); bT1.setTypeface(null, Typeface.BOLD);
        bT1.setMinHeight(0); bT1.setMinimumHeight(0); bT1.setPadding(dp(6), dp(6), dp(6), dp(6)); bT1.setBackground(btn3DBox("#10B981", "#059669", null, 8));
        bT1.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button bT2 = new Button(this); bT2.setText("🔗 লিংক শর্টনার (৫-API)"); bT2.setTextColor(Color.WHITE); bT2.setTextSize(10.5f); bT2.setAllCaps(false); bT2.setTypeface(null, Typeface.BOLD);
        bT2.setMinHeight(0); bT2.setMinimumHeight(0); bT2.setPadding(dp(6), dp(6), dp(6), dp(6)); bT2.setBackground(btn3DBox("#F59E0B", "#B45309", null, 8));
        LinearLayout.LayoutParams t2lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); t2lp.setMargins(dp(5), 0, 0, 0); bT2.setLayoutParams(t2lp);
        bT1.setOnClickListener(v -> { tabMail.setVisibility(View.VISIBLE); tabShort.setVisibility(View.GONE); });
        bT2.setOnClickListener(v -> { tabMail.setVisibility(View.GONE); tabShort.setVisibility(View.VISIBLE); });
        tRow.addView(bT1); tRow.addView(bT2); panel.addView(tRow);

        // TAB 1: Instant 1secmail API + 12 Temp Mail & Temp Number Providers!
        final EditText etMail = new EditText(this); etMail.setHint("টেম্প মেইল এখানে আসবে..."); etMail.setTextColor(Color.parseColor("#10B981")); etMail.setHintTextColor(Color.parseColor("#64748B"));
        etMail.setTextSize(11.5f); etMail.setSingleLine(true); etMail.setBackground(btn3DBox("#1E293B", "#0F172A", "#334155", 8)); etMail.setPadding(dp(8), dp(6), dp(8), dp(6));
        final TextView tvOtp = new TextView(this); tvOtp.setText("১ ক্লিকে মেইল বানাও বা নিচের ১২টি সাইট ওপেন করো!"); tvOtp.setTextColor(Color.parseColor("#CBD5E1")); tvOtp.setTextSize(10f); tvOtp.setPadding(0, dp(4), 0, dp(5));

        LinearLayout mBtns = new LinearLayout(this); mBtns.setOrientation(LinearLayout.HORIZONTAL); mBtns.setPadding(0, dp(5), 0, 0);
        Button bGen = smallPopBtn("🎲 নতুন মেইল", "#10B981", v -> new Thread(() -> {
            final String m = AllInOneTools.generateTempMail().optString("email", "");
            runOnUiThread(() -> { etMail.setText(m); copyClip("Temp Mail", m); tvOtp.setText("✅ কপি হয়েছে! সাইনআপে পেস্ট করে OTP চেক করো।"); });
        }).start());
        Button bOtp = smallPopBtn("📬 OTP চেক", "#38BDF8", v -> {
            final String m = etMail.getText().toString().trim(); if (m.isEmpty()) return;
            tvOtp.setText("🔍 ইনবক্স চেক হচ্ছে...");
            new Thread(() -> {
                final JSONObject r = AllInOneTools.checkTempMailInboxRich(m);
                runOnUiThread(() -> {
                    String otp = r.optString("otp", "");
                    if (!otp.isEmpty()) copyClip("OTP Code", otp);
                    tvOtp.setText(otp.isEmpty() ? r.optString("text", "খালি").substring(0, Math.min(110, r.optString("text", "খালি").length())) : ("🔑 OTP: " + otp + " (কপি হয়েছে!)"));
                });
            }).start();
        });
        mBtns.addView(bGen); mBtns.addView(bOtp);
        tabMail.addView(etMail); tabMail.addView(mBtns); tabMail.addView(tvOtp);

        ScrollView siteSv = new ScrollView(this);
        siteSv.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(118)));
        final LinearLayout siteList = new LinearLayout(this); siteList.setOrientation(LinearLayout.VERTICAL);
        populateTempSitesGrid(siteList);
        siteSv.addView(siteList); tabMail.addView(siteSv);

        Button bEditSites = smallPopBtn("✏️ মেইল/নাম্বার সাইট ম্যানুয়ালি এডিট করো", "#6366F1", v -> showEditTempSitesDialog(siteList));
        LinearLayout.LayoutParams eslp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        eslp.setMargins(0, dp(5), 0, 0); bEditSites.setLayoutParams(eslp);
        tabMail.addView(bEditSites);

        // TAB 2: Persistent 5-API Link Shortener
        final EditText etLong = new EditText(this); etLong.setHint("লম্বা অফার লিংক পেস্ট করো..."); etLong.setTextColor(Color.WHITE); etLong.setHintTextColor(Color.parseColor("#64748B"));
        etLong.setTextSize(11.5f); etLong.setSingleLine(true); etLong.setBackground(btn3DBox("#1E293B", "#0F172A", "#334155", 8)); etLong.setPadding(dp(8), dp(6), dp(8), dp(6));
        final EditText etShortOut = new EditText(this); etShortOut.setHint("শর্ট লিংক এখানে আসবে..."); etShortOut.setTextColor(Color.parseColor("#F59E0B")); etShortOut.setHintTextColor(Color.parseColor("#64748B"));
        etShortOut.setTextSize(11.5f); etShortOut.setSingleLine(true); etShortOut.setBackground(btn3DBox("#1E293B", "#0F172A", "#334155", 8)); etShortOut.setPadding(dp(8), dp(6), dp(8), dp(6));
        LinearLayout sBtns = new LinearLayout(this); sBtns.setOrientation(LinearLayout.HORIZONTAL); sBtns.setPadding(0, dp(5), 0, dp(5));
        sBtns.addView(smallPopBtn("⚡ শর্ট করো (5-API)", "#F59E0B", v -> {
            final String u = etLong.getText().toString().trim(); if (u.isEmpty()) return;
            etShortOut.setText("শর্ট হচ্ছে...");
            new Thread(() -> {
                final String res = AllInOneTools.shortenUrlMulti(u);
                runOnUiThread(() -> { etShortOut.setText(res); if (res.startsWith("http")) copyClip("Short Link", res); });
            }).start();
        }));
        sBtns.addView(smallPopBtn("📋 কপি", "#10B981", v -> copyClip("Short Link", etShortOut.getText().toString().trim())));
        tabShort.addView(etLong); tabShort.addView(sBtns); tabShort.addView(etShortOut);

        panel.addView(tabMail); panel.addView(tabShort);
        return panel;
    }


    private void populateTempSitesGrid(LinearLayout siteList) {
        siteList.removeAllViews();
        JSONArray arr = ProfileStore.loadTempSites(this);
        for (int i = 0; i < arr.length(); i += 2) {
            LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setPadding(0, dp(2), 0, dp(2));
            JSONObject o1 = arr.optJSONObject(i);
            if (o1 != null) {
                final String n1 = o1.optString("name", "Mail"), u1 = o1.optString("url", "https://mail.tm/");
                r.addView(smallPopBtn(n1, "#1E293B", v -> createNewTab(n1.length() > 8 ? n1.substring(0, 8) : n1, u1, true)));
            }
            if (i + 1 < arr.length()) {
                JSONObject o2 = arr.optJSONObject(i + 1);
                if (o2 != null) {
                    final String n2 = o2.optString("name", "Temp"), u2 = o2.optString("url", "https://temp-mail.org/");
                    r.addView(smallPopBtn(n2, "#1E293B", v -> createNewTab(n2.length() > 8 ? n2.substring(0, 8) : n2, u2, true)));
                }
            }
            siteList.addView(r);
        }
    }

    private void showEditTempSitesDialog(final LinearLayout siteList) {
        JSONArray arr = ProfileStore.loadTempSites(this);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) sb.append(o.optString("name")).append("|").append(o.optString("url")).append("\n");
        }
        final EditText et = new EditText(this);
        et.setHint("প্রতি লাইনে: নাম|https://site.com");
        et.setText(sb.toString().trim());
        et.setMinLines(8); et.setTextSize(11.5f);
        new android.app.AlertDialog.Builder(this).setTitle("✏️ টেম্প মেইল/নাম্বার সাইট এডিট")
            .setView(et)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                JSONArray next = new JSONArray();
                for (String line : et.getText().toString().split("\n")) {
                    String s = line.trim(); if (s.isEmpty()) continue;
                    String[] p = s.split("\\|", 2);
                    try {
                        String nm = p.length > 1 ? p[0].trim() : "📧 Site";
                        String ul = p.length > 1 ? p[1].trim() : p[0].trim();
                        if (!ul.startsWith("http")) ul = "https://" + ul;
                        next.put(new JSONObject().put("name", nm).put("url", ul));
                    } catch (Exception ignored) {}
                }
                if (next.length() > 0) {
                    ProfileStore.saveTempSites(this, next);
                    populateTempSitesGrid(siteList);
                    Toast.makeText(this, "✅ " + next.length() + "টি সাইট সেভ হয়েছে!", Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("বাতিল", null).show();
    }

    private Button smallPopBtn(String txt, String hex, View.OnClickListener click) {
        Button b = new Button(this); b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(9.6f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setSingleLine(true); b.setPadding(dp(5), dp(6), dp(5), dp(6));
        b.setBackground(btn3DBox(hex, hex, "#33FFFFFF", 7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp.setMargins(dp(2), 0, dp(2), 0);
        b.setLayoutParams(lp); b.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return b;
    }

    private void buildBrowserUI() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor(DevConfigStore.bgMain(this)));
        root.setFitsSystemWindows(true);
        if (Build.VERSION.SDK_INT >= 20) {
            root.setOnApplyWindowInsetsListener((v, in) -> {
                v.setPadding(0, in.getSystemWindowInsetTop(), 0, in.getSystemWindowInsetBottom());
                return in;
            });
        }

        // ULTRA-SLIM TOP BAR (Fixes bloated header in screenshot!)
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setBackgroundColor(Color.parseColor(DevConfigStore.bgBar(this)));
        top.setPadding(dp(6), dp(4), dp(6), dp(3));

        LinearLayout urlRow = new LinearLayout(this);
        urlRow.setOrientation(LinearLayout.HORIZONTAL);
        urlRow.setGravity(Gravity.CENTER_VERTICAL);

        etUrl = new EditText(this);
        etUrl.setHint("সার্চ বা URL...");
        etUrl.setTextColor(Color.parseColor("#F8FAFC"));
        etUrl.setHintTextColor(Color.parseColor("#94A3B8"));
        etUrl.setTextSize(12.2f);
        etUrl.setSingleLine(true);
        etUrl.setSelectAllOnFocus(true);
        etUrl.setImeOptions(EditorInfo.IME_ACTION_GO);
        etUrl.setBackground(btn3DBox("#1B2536", "#111827", "#38BDF8", 9));
        etUrl.setPadding(dp(9), dp(6), dp(9), dp(6));
        etUrl.setLayoutParams(new LinearLayout.LayoutParams(0, dp(34), 1f));

        Button bGo = new Button(this);
        bGo.setText("Go"); bGo.setTextColor(Color.parseColor("#0B0F17")); bGo.setTextSize(11f); bGo.setTypeface(null, Typeface.BOLD); bGo.setAllCaps(false);
        bGo.setMinHeight(0); bGo.setMinimumHeight(0); bGo.setPadding(dp(8), 0, dp(8), 0);
        bGo.setBackground(UiTheme3D.make3DButton(this, "#00E5FF", "#0284C7", "#E0F2FE", 9));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(40), dp(34)); glp.setMargins(dp(4), 0, dp(3), 0); bGo.setLayoutParams(glp);

        Button bPop = new Button(this);
        bPop.setText("🔖"); bPop.setTextSize(13f); bPop.setMinHeight(0); bPop.setMinimumHeight(0); bPop.setPadding(0, 0, 0, 0);
        bPop.setBackground(UiTheme3D.make3DButton(this, "#00FF9D", "#059669", "#D1FAE5", 9));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(34), dp(34)); plp.setMargins(0, 0, dp(3), 0); bPop.setLayoutParams(plp);
        bPop.setOnClickListener(v -> { feedback(v); showBookmarksDrawer(); });

        Button bMenu = new Button(this);
        bMenu.setText("⋮"); bMenu.setTextColor(Color.WHITE); bMenu.setTextSize(16); bMenu.setMinHeight(0); bMenu.setMinimumHeight(0); bMenu.setPadding(0, 0, 0, 0);
        bMenu.setBackground(UiTheme3D.make3DButton(this, "#7C3AED", "#4C1D95", "#DDD6FE", 9));
        bMenu.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        urlRow.addView(etUrl); urlRow.addView(bGo); urlRow.addView(bPop); urlRow.addView(bMenu);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(2)));

        HorizontalScrollView sScr = new HorizontalScrollView(this);
        sScr.setHorizontalScrollBarEnabled(false);
        sScr.setPadding(0, dp(3), 0, dp(1));
        sScr.setVisibility(View.GONE);
        shortcutStrip = new LinearLayout(this);
        shortcutStrip.setOrientation(LinearLayout.HORIZONTAL);
        sScr.addView(shortcutStrip);

        HorizontalScrollView tScr = new HorizontalScrollView(this);
        tScr.setHorizontalScrollBarEnabled(false);
        tScr.setPadding(0, dp(2), 0, 0);
        tabStrip = new LinearLayout(this);
        tabStrip.setOrientation(LinearLayout.HORIZONTAL);
        tScr.addView(tabStrip);

        top.addView(urlRow); top.addView(progressBar); top.addView(sScr); top.addView(tScr);

        // Center FrameLayout holds WebViews + Persistent Native Floating Popup above them!
        FrameLayout centerStack = new FrameLayout(this);
        centerStack.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        webContainer = new FrameLayout(this);
        webContainer.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        floatingToolsPanel = buildPersistentFloatingToolsPanel();
        centerStack.addView(webContainer);
        centerStack.addView(floatingToolsPanel);

        LinearLayout bot = new LinearLayout(this);
        bot.setOrientation(LinearLayout.HORIZONTAL);
        bot.setBackgroundColor(Color.parseColor("#090F1D"));
        bot.setPadding(dp(6), dp(5), dp(6), dp(6));
        bot.addView(botBtn("◀", "#1E293B", "#0F172A", Color.WHITE, 0.72f, v -> onBackPressed()));
        bot.addView(botBtn("🏠 হোম", "#0284C7", "#075985", Color.WHITE, 1.0f, v -> minimizeToControllerRoom()));
        bot.addView(botBtn("🤖 AI", "#6366F1", "#3730A3", Color.WHITE, 0.90f, v -> {
            Intent ai = new Intent(this, AiWebActivity.class);
            ai.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(ai);
        }));
        bot.addView(botBtn("🍪 ভল্ট", "#D97706", "#92400E", Color.WHITE, 1.0f, v -> BrowserDialogsHelper.openCookieVaultDialog(this, profile)));
        bot.addView(botBtn("⚡ টুলস", "#10B981", "#047857", Color.parseColor("#060B16"), 1.15f, v -> showUnifiedToolsSheet()));

        root.addView(top); root.addView(centerStack); root.addView(bot);
        setContentView(root);
        bGo.setOnClickListener(v -> { feedback(v); etUrl.clearFocus(); navigateSmart(etUrl.getText().toString().trim()); });
        etUrl.setOnEditorActionListener((v, a, e) -> { bGo.performClick(); return true; });
        bMenu.setOnClickListener(v -> { feedback(v); if (!tabs.isEmpty()) BrowserDialogsHelper.showPro3DMenu(this, tabs.get(activeIdx)); });
    }

    private Button botBtn(String t, String tH, String bH, int tc, float w, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(t); b.setTextColor(tc); b.setTextSize(10.2f); b.setTypeface(UiTheme3D.FONT_TITLE);
        b.setAllCaps(false); b.setMinHeight(0); b.setMinimumHeight(0); b.setSingleLine(true); b.setPadding(dp(2), dp(9), dp(2), dp(9));
        b.setBackground(UiTheme3D.make3DButton(this, tH, bH, "#88FFFFFF", 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, w);
        lp.setMargins(dp(2), 0, dp(2), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> { feedback(v); click.onClick(v); });
        return b;
    }

    private WebView createNewTab(String title, String url, boolean loadNow) {
        final WebView wv = new WebView(this);
        wv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        wv.setInitialScale(liveZoomPct);

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setSupportMultipleWindows(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);

        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                WebSettingsCompat.setRequestedWithHeaderOriginAllowList(ws, Collections.emptySet());
            }
        } catch (Throwable ignored) {}

        String ua = profile.optString("ua", "").trim();
        if (ua.isEmpty() || ua.contains("; wv)")) ua = FingerprintDatabase.pickRandomMobileUA(this);
        if (desktopMode) ua = FingerprintDatabase.pickRandomDesktopUA(this);
        ws.setUserAgentString(ua);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true);
        wv.addJavascriptInterface(new BrsrBridge(), "BrsrBridge");
        wv.setDownloadListener((u, ua2, cd, mime, len) -> runOnUiThread(() -> triggerDownload(u, mime)));

        wv.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                return u.startsWith("intent://") || u.startsWith("twitter://") || u.startsWith("fb://");
            }
            @Override public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                int i = tabs.indexOf(view);
                if (i >= 0 && url != null && url.startsWith("http")) {
                    tabUrls.set(i, url);
                    if (i == activeIdx) syncUrlBar(url);
                    if (url.toLowerCase().contains("/account/access") && profile != null) {
                        ProfileStore.updateProfileById(getApplicationContext(), profile.optString("id"), "x_status", "SUSPENDED", "SUSPENDED");
                    }
                }
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String raw = r.getUrl().toString(), low = raw.toLowerCase();
                if (adBlockLocal) {
                    for (String ad : AD_DOMAINS) {
                        if (low.contains(ad)) return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                    }
                }
                if (MediaDownloadEngine.isPlayableDirectMedia(raw)) {
                    if (!sniffedMp4.contains(raw)) {
                        sniffedMp4.add(0, raw);
                        if (sniffedMp4.size() > 12) sniffedMp4.remove(sniffedMp4.size() - 1);
                    }
                }
                return super.shouldInterceptRequest(v, r);
            }
            @Override public void onPageStarted(WebView v, String u, Bitmap fav) {
                if (u != null && u.startsWith("javascript:")) return;
                int i = tabs.indexOf(v); if (i >= 0) tabUrls.set(i, u);
                if (i == activeIdx) { syncUrlBar(u); progressBar.setProgress(20); }
                v.evaluateJavascript(StealthInjector.buildStealthJs(getApplicationContext(), profile), null);
            }
            @Override public void onPageFinished(WebView v, String u) {
                if (tabs.indexOf(v) == activeIdx) { progressBar.setProgress(0); syncUrlBar(u); }
                v.evaluateJavascript(StealthInjector.buildZoomCssJs(liveZoomPct), null);
                if (sessionRestored && u != null && (u.contains("x.com") || u.contains("twitter.com"))) {
                    safeSnapshotAndTabs();
                }
                if (forceDarkLocal) {
                    v.evaluateJavascript("(function(){if(!document.getElementById('_b30_dk')){let s=document.createElement('style');s.id='_b30_dk';s.textContent='html{filter:invert(0.92) hue-rotate(180deg)!important;background:#111!important;}img,video,canvas{filter:invert(1) hue-rotate(180deg)!important;}';(document.head||document.documentElement).appendChild(s);}})();", null);
                }
                // LAZY ENGINE (Zero Lag 60fps!): Only load lightweight media sniffer on page finish.
                // Heavy Hub/Card/AntiBot/Ads scripts load on-demand in <15ms when clicked!
                String sniffCode = loadAssetJs("universal_sniffer_v3.js");
                if (!sniffCode.isEmpty()) v.evaluateJavascript(sniffCode, null);
                if (!DevConfigStore.isSafeMode(getApplicationContext())) {
                    try {
                        JSONArray gs = ProfileStore.loadGlobalScripts(getApplicationContext());
                        for (int i = 0; i < gs.length(); i++) {
                            JSONObject sc = gs.optJSONObject(i);
                            if (sc != null && sc.optBoolean("enabled", false) && !sc.optString("code").trim().isEmpty()) {
                                v.evaluateJavascript("try{" + sc.optString("code") + "}catch(e){}", null);
                            }
                        }
                    } catch (Exception ignored) {}
                    String hp = AppPaths.readHotPatchCode(getApplicationContext()).trim();
                    if (hp.length() > 20) v.evaluateJavascript("try{" + hp + "}catch(e){}", null);
                }
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) { if (tabs.indexOf(v) == activeIdx) progressBar.setProgress(p >= 100 ? 0 : p); }
            @Override public void onReceivedTitle(WebView v, String t) {
                int i = tabs.indexOf(v);
                if (i >= 0 && t != null && !t.isEmpty()) {
                    tabTitles.set(i, t.length() > 11 ? t.substring(0, 11) + ".." : t);
                    ProfileStore.addHistory(getApplicationContext(), t, tabUrls.get(i));
                    renderTabs();
                }
            }
            @Override public boolean onCreateWindow(WebView v, boolean dlg, boolean ug, Message msg) {
                WebView nt = createNewTab("New Tab", "about:blank", false);
                ((WebView.WebViewTransport) msg.obj).setWebView(nt);
                msg.sendToTarget();
                return true;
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
                            pendingWebPermReq = r;
                            requestPermissions(need.toArray(new String[0]), REQ_MEDIA_PERM);
                            return;
                        }
                    }
                    try { r.grant(r.getResources()); } catch (Exception ignored) {}
                });
            }
            @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (pendingUploadCallback != null) pendingUploadCallback.onReceiveValue(null);
                pendingUploadCallback = cb;
                Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                in.addCategory(Intent.CATEGORY_OPENABLE);
                in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                in.setType("*/*");
                startActivityForResult(Intent.createChooser(in, "মিডিয়া সিলেক্ট করো"), REQ_FILE_UPLOAD);
                return true;
            }
        });

        tabs.add(wv); tabTitles.add(title); tabUrls.add(url != null ? url : "about:blank");
        switchTab(tabs.size() - 1);
        if (loadNow && url != null && !url.isEmpty()) wv.loadUrl(url);
        return wv;
    }

    private void renderShortcuts() {
        if (shortcutStrip == null) return;
        shortcutStrip.removeAllViews();
        JSONArray bms = ProfileStore.loadBookmarks(this);
        for (int i = 0; i < bms.length(); i++) {
            final JSONObject o = bms.optJSONObject(i); if (o == null) continue;
            final String title = o.optString("title"), targetUrl = o.optString("url");
            Button b = new Button(this);
            b.setText(title); b.setTextColor(Color.WHITE); b.setTextSize(10.2f); b.setAllCaps(false); b.setTypeface(UiTheme3D.FONT_TITLE);
            b.setMinHeight(0); b.setMinimumHeight(0); b.setMinWidth(0); b.setMinimumWidth(0);
            b.setPadding(dp(9), dp(4), dp(9), dp(4));
            b.setBackground(UiTheme3D.make3DButton(this, "#1E3A5F", "#0F172A", "#00E5FF", 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(29));
            lp.setMargins(0, 0, dp(4), 0); b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                feedback(v);
                if (targetUrl.contains("/i/profile") || title.contains("Profile")) {
                    String u = profile != null ? profile.optString("x_user", "").trim() : "";
                    if (!u.isEmpty()) navigateSmart("https://x.com/" + u);
                    else evalActiveJs("(function(){let p=document.querySelector('a[data-testid=\"AppTabBar_Profile_Link\"]');if(p)p.click();else location.href='https://x.com/i/profile';})();");
                } else navigateSmart(targetUrl);
            });
            shortcutStrip.addView(b);
        }
        Button add = new Button(this);
        add.setText("＋"); add.setTextColor(Color.parseColor("#0B0F17")); add.setTextSize(10f); add.setAllCaps(false); add.setTypeface(null, Typeface.BOLD);
        add.setMinHeight(0); add.setMinimumHeight(0); add.setPadding(dp(7), 0, dp(7), 0);
        add.setBackground(btn3DBox("#F59E0B", "#D97706", null, 9));
        add.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(29)));
        add.setOnClickListener(v -> {
            if (tabs.isEmpty()) return;
            try {
                JSONArray a = ProfileStore.loadBookmarks(this);
                a.put(new JSONObject().put("title", "⭐ " + tabTitles.get(activeIdx)).put("url", tabUrls.get(activeIdx)));
                ProfileStore.saveBookmarks(this, a); renderShortcuts();
                Toast.makeText(this, "⭐ শর্টকাট সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {}
        });
        shortcutStrip.addView(add);
    }

    private void switchTab(int idx) {
        if (idx < 0 || idx >= tabs.size()) return;
        activeIdx = idx;
        webContainer.removeAllViews();
        webContainer.addView(tabs.get(activeIdx));
        syncUrlBar(tabUrls.get(activeIdx));
        renderTabs();
    }

    private void closeTab(int idx) {
        if (tabs.size() <= 1) return;
        try { tabs.remove(idx).destroy(); } catch (Exception ignored) {}
        tabTitles.remove(idx); tabUrls.remove(idx);
        if (activeIdx >= tabs.size()) activeIdx = tabs.size() - 1;
        switchTab(activeIdx);
    }

    private void renderTabs() {
        tabStrip.removeAllViews();
        for (int i = 0; i < tabs.size(); i++) {
            final int ti = i; boolean act = (i == activeIdx);
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.HORIZONTAL); pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setBackground(btn3DBox(act ? "#1E293B" : "#111827", act ? "#161F30" : "#0B0F17", act ? "#38BDF8" : "#263349", 8));
            pill.setPadding(dp(7), dp(2), dp(6), dp(2));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(23));
            lp.setMargins(0, 0, dp(4), 0); pill.setLayoutParams(lp);
            TextView t = new TextView(this);
            t.setText(tabTitles.get(i)); t.setTextColor(act ? Color.WHITE : Color.parseColor("#94A3B8")); t.setTextSize(9.6f);
            t.setOnClickListener(v -> switchTab(ti));
            TextView x = new TextView(this);
            x.setText(" ✕"); x.setTextColor(Color.parseColor("#F43F5E")); x.setTextSize(9.6f);
            x.setOnClickListener(v -> closeTab(ti));
            pill.addView(t); pill.addView(x); tabStrip.addView(pill);
        }
        Button add = new Button(this);
        add.setText("+"); add.setTextColor(Color.parseColor("#0B0F17")); add.setTextSize(11); add.setTypeface(null, Typeface.BOLD);
        add.setMinHeight(0); add.setMinimumHeight(0); add.setPadding(dp(8), 0, dp(8), 0);
        add.setBackground(btn3DBox("#38BDF8", "#0284C7", null, 8));
        add.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(23)));
        add.setOnClickListener(v -> createNewTab("Google", "https://www.google.com", true));
        tabStrip.addView(add);
    }

    private void navigateSmart(String in) {
        if (in.isEmpty() || tabs.isEmpty()) return;
        WebView w = tabs.get(activeIdx);
        if (in.startsWith("http://") || in.startsWith("https://")) w.loadUrl(in);
        else if (!in.contains(" ") && in.contains(".")) w.loadUrl("https://" + in);
        else { try { w.loadUrl("https://www.google.com/search?q=" + URLEncoder.encode(in, "UTF-8")); } catch (Exception e) { w.loadUrl("https://www.google.com/search?q=" + in); } }
    }

    public void triggerDownload(String url, String mime) {
        if (Build.VERSION.SDK_INT < 29 && Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != PackageManager.PERMISSION_GRANTED) {
            pendingDownloadUrl = url;
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, REQ_DL_PERM);
            return;
        }
        String ua = tabs.isEmpty() ? FingerprintDatabase.pickRandomMobileUA(this) : tabs.get(activeIdx).getSettings().getUserAgentString();
        String msg = MediaDownloadEngine.enqueueDownload(this, url, mime, ua);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private Uri copyUriToTemp(Uri src) {
        try {
            String fn = "up30_" + System.currentTimeMillis();
            Cursor c = getContentResolver().query(src, null, null, null, null);
            if (c != null) {
                if (c.moveToFirst()) {
                    int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (i >= 0 && c.getString(i) != null) fn = c.getString(i).replaceAll("[^a-zA-Z0-9._-]", "_");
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
        if (req == REQ_FILE_UPLOAD && pendingUploadCallback != null) {
            pendingUploadCallback.onReceiveValue((res == RESULT_OK && data != null && data.getData() != null) ? new Uri[]{ copyUriToTemp(data.getData()) } : null);
            pendingUploadCallback = null;
        }
    }

    @Override public void onRequestPermissionsResult(int req, String[] p, int[] g) {
        super.onRequestPermissionsResult(req, p, g);
        if (req == REQ_DL_PERM && pendingDownloadUrl != null) { String u = pendingDownloadUrl; pendingDownloadUrl = null; triggerDownload(u, null); }
        if (req == REQ_MEDIA_PERM && pendingWebPermReq != null) {
            try { pendingWebPermReq.grant(pendingWebPermReq.getResources()); } catch (Exception ignored) {}
            pendingWebPermReq = null;
        }
    }

    // FIXED v3.2: NORMAL BROWSER BACK BEHAVIOR (History -> Previous Tab -> Double-Back Exit!)
    @Override public void onBackPressed() {
        if (floatingToolsPanel != null && floatingToolsPanel.getVisibility() == View.VISIBLE) {
            floatingToolsPanel.setVisibility(View.GONE);
            return;
        }
        if (!tabs.isEmpty() && tabs.get(activeIdx).canGoBack()) {
            tabs.get(activeIdx).goBack();
            return;
        }
        if (tabs.size() > 1) {
            closeTab(activeIdx);
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackPressMs < 2000) {
            minimizeToControllerRoom();
        } else {
            lastBackPressMs = now;
            Toast.makeText(this, "◀ আবার Back চাপলে ব্যাকগ্রাউন্ডে মিনিমাইজ হবে (রিফ্রেশ হবে না!)", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onPause() {
        super.onPause();
        safeSnapshotAndTabs();
    }

    @Override protected void onDestroy() {
        safeSnapshotAndTabs();
        for (WebView w : tabs) { try { w.destroy(); } catch (Exception ignored) {} }
        tabs.clear();
        super.onDestroy();
    }

    private class BrsrBridge {
        @JavascriptInterface public void onUrlChanged(String u) { syncUrlBar(u); }
        @JavascriptInterface public void onAccountSuspended(String status) {
            if (profile == null || !sessionRestored) return;
            try { profile.put("x_status", "SUSPENDED"); } catch (Exception ignored) {}
            ProfileStore.updateProfileById(getApplicationContext(), profile.optString("id"), "x_status", "SUSPENDED", "SUSPENDED");
            runOnUiThread(() -> Toast.makeText(BrowserActivity.this, "🔴 এই অ্যাকাউন্ট SUSPENDED/LOCKED ধরা পড়েছে!", Toast.LENGTH_LONG).show());
        }
        @JavascriptInterface public void onUserDetected(String u) {
            if (u == null || u.trim().isEmpty() || profile == null || !sessionRestored) return;
            final String clean = u.trim();
            // Do NOT override SUSPENDED with LIVE!
            String curSt = profile.optString("x_status", "NEW");
            String nextSt = "SUSPENDED".equals(curSt) ? "SUSPENDED" : "LIVE";
            try { profile.put("x_user", clean); profile.put("x_status", nextSt); } catch (Exception ignored) {}
            ProfileStore.updateProfileById(getApplicationContext(), profile.optString("id"), "x_user", clean, nextSt);
        }
        @JavascriptInterface public void onCredsCaptured(String u, String em, String pw) {
            if (profile == null || !sessionRestored) return;
            try {
                JSONObject upd = new JSONObject();
                if (u != null && !u.isEmpty()) { profile.put("x_user", u); upd.put("x_user", u); }
                if (em != null && !em.isEmpty()) { profile.put("x_email", em); upd.put("x_email", em); }
                if (pw != null && !pw.isEmpty()) { profile.put("x_pass", pw); upd.put("x_pass", pw); }
                ProfileStore.updateProfileFields(getApplicationContext(), profile.optString("id"), upd);
            } catch (Exception ignored) {}
        }
        @JavascriptInterface public String getAiConfig() {
            try {
                return new JSONObject().put("provider", sp.getString("ai_provider", "gemini")).put("key", sp.getString("ai_key", ""))
                    .put("model", sp.getString("ai_model", "gemini-2.0-flash")).put("url", sp.getString("ai_url", "")).toString();
            } catch (Exception e) { return "{}"; }
        }
        @JavascriptInterface public String getHubState() {
            try {
                return new JSONObject().put("zoom", liveZoomPct).put("speed", DevConfigStore.getAutoSpeedMode(getApplicationContext()))
                    .put("pauseChallenge", DevConfigStore.isPauseOnChallenge(getApplicationContext()))
                    .put("profileName", profile != null ? profile.optString("name", "Profile") : "Profile").toString();
            } catch (Exception e) { return "{}"; }
        }
        @JavascriptInterface public void setSpeedMode(String m) { runOnUiThread(() -> setAutoSpeedMode(m)); }
        @JavascriptInterface public void setZoomPct(int z) { runOnUiThread(() -> setLiveZoom(z)); }
        @JavascriptInterface public String genOfflineId() { return LocalAiEngine.generateOfflineIdentity(getApplicationContext()).toString(); }
        @JavascriptInterface public String genOfflineAi(String category, String topic) { return LocalAiEngine.generateByCategory(getApplicationContext(), category, topic); }
        @JavascriptInterface public String spinText(String raw) { return LocalAiEngine.parseSpintax(raw); }
        @JavascriptInterface public String getPromptPresets() {
            JSONArray a = LocalAiEngine.loadAiDb(getApplicationContext()).optJSONArray("prompt_presets");
            return a != null ? a.toString() : "[]";
        }
        @JavascriptInterface public String getAiHistory() { return ProfileStore.loadAiChatHistory(getApplicationContext()).toString(); }
        @JavascriptInterface public void saveAiTurn(String q, String a) {
            try {
                JSONArray arr = ProfileStore.loadAiChatHistory(getApplicationContext()), next = new JSONArray();
                next.put(new JSONObject().put("q", q).put("a", a).put("t", ProfileStore.bdTimeShort()));
                for (int i = 0; i < Math.min(arr.length(), 49); i++) next.put(arr.get(i));
                ProfileStore.saveAiChatHistory(getApplicationContext(), next);
            } catch (Exception ignored) {}
        }
        @JavascriptInterface public void openAiStudio() { runOnUiThread(() -> startActivity(new Intent(BrowserActivity.this, AiWebActivity.class))); }
        @JavascriptInterface public void openTempMailDialog() { runOnUiThread(() -> toggleFloatingToolsPopup()); }
        @JavascriptInterface public void openShortenerDialog() { runOnUiThread(() -> toggleFloatingToolsPopup()); }
        @JavascriptInterface public void openSuperKitDialog() { runOnUiThread(() -> BrowserDialogsHelper.showQuickSuperKitDialog(BrowserActivity.this)); }
        @JavascriptInterface public void awardXp(int xp, String action) {
            runOnUiThread(() -> Toast.makeText(BrowserActivity.this, BarakahHudEngine.awardAction(BrowserActivity.this, xp, action), Toast.LENGTH_SHORT).show());
        }
        @JavascriptInterface public String getSniffedVideos() {
            JSONArray a = new JSONArray();
            for (String s : sniffedMp4) a.put(s);
            return a.toString();
        }
        @JavascriptInterface public void downloadUrl(String u) { if (u != null && u.startsWith("http")) runOnUiThread(() -> triggerDownload(u, "video/mp4")); }
        @JavascriptInterface public void copyText(String lbl, String txt) { runOnUiThread(() -> copyClip(lbl, txt)); }
        @JavascriptInterface public void triggerBanComeback() { runOnUiThread(() -> turboNextProfile(true)); }
        @JavascriptInterface public void logDebug(String tag, String msg) { ProfileStore.logBug(getApplicationContext(), tag, msg); }
    }
}

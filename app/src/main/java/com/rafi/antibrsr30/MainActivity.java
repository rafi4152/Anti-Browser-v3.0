package com.rafi.antibrsr30;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {

    private SharedPreferences sp;
    private LinearLayout rootLayout, contentContainer, bottomBar, bulkBar;
    private ScrollView mainScroll;
    private JSONArray profiles = new JSONArray(), trash = new JSONArray();
    private List<String> folders = new ArrayList<>();
    private Set<String> selectedIds = new HashSet<>();

    private String currentFolder = "All Profiles", searchQ = "", statusFilter = "ALL";
    private boolean selectMode = false;
    private int activeTab = 0, quoteIdx = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private final List<GradientDrawable> neonGlowDrawables = new ArrayList<>();
    private int neonTick = 0;
    private Runnable neonPulseTask;
    private static final int REQ_RESTORE_ZIP = 401, REQ_TEMP_UPLOAD = 402;
    private String pendingUploadHost = "ALL";
    private int actionCardCounter = 0;
    private float pullStartY = 0f;
    private boolean pulling = false;

    public SharedPreferences getSp() { return sp; }
    public JSONArray getProfilesRef() { return profiles; }
    public Set<String> getSelectedIdsRef() { return selectedIds; }
    public String getCurrentFolder() { return currentFolder; }

    public int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    public void feedback(View v) {
        if (v != null) {
            if (DevConfigStore.isSoundOn(this)) { try { v.playSoundEffect(SoundEffectConstants.CLICK); } catch (Exception ignored) {} }
            if (DevConfigStore.isDanceAnim(this)) {
                v.animate().translationY(-dp(6)).scaleX(1.06f).scaleY(1.06f).setDuration(70).withEndAction(() ->
                    v.animate().translationY(0f).scaleX(1f).scaleY(1f).setDuration(110).start()
                ).start();
            }
        }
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

    public Drawable btn3DBox(String tH, String bH, String strk, int rad) {
        return btn3DBoxGlow(tH, bH, strk, rad, false);
    }

    public Drawable btn3DBoxGlow(String tH, String bH, String strk, int rad, boolean animateNeon) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ Color.parseColor(tH), Color.parseColor(bH) });
        g.setCornerRadius(dp(rad));
        if (strk != null) g.setStroke(dp(animateNeon ? 2 : 1), Color.parseColor(strk));
        if (animateNeon && DevConfigStore.isNeonGlow(this)) neonGlowDrawables.add(g);
        if (Build.VERSION.SDK_INT >= 21) return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), g, null);
        return g;
    }

    private void startWeddingNeonLights() {
        stopWeddingNeonLights();
        if (!DevConfigStore.isNeonGlow(this)) return;
        final int[] borders = {
            Color.parseColor("#00FF9D"), Color.parseColor("#00E5FF"), Color.parseColor("#FFD600"),
            Color.parseColor("#FF2E93"), Color.parseColor("#C084FC"), Color.parseColor("#FF6B00")
        };
        neonPulseTask = new Runnable() {
            @Override public void run() {
                if (isFinishing() || isDestroyed()) return;
                neonTick++;
                for (int i = 0; i < neonGlowDrawables.size(); i++) {
                    try {
                        neonGlowDrawables.get(i).setStroke(dp(2), borders[(neonTick + i) % borders.length]);
                    } catch (Exception ignored) {}
                }
                if (neonTick % 30 == 0) {
                    TextView qt = contentContainer != null ? contentContainer.findViewWithTag("HUD_QUOTE") : null;
                    if (qt != null) {
                        long earned = BarakahHudEngine.getBdtEarned(MainActivity.this), goal = BarakahHudEngine.getBdtGoal(MainActivity.this);
                        int pct = (int) Math.min(100L, (earned * 100L) / Math.max(1L, goal));
                        qt.setText("💰 ৳" + earned + " / ৳" + goal + "+ (" + pct + "%) • " + BarakahHudEngine.getCurrentOrIdleRefreshQuote(MainActivity.this));
                    }
                }
                handler.postDelayed(this, 900);
            }
        };
        handler.postDelayed(neonPulseTask, 900);
    }

    private void stopWeddingNeonLights() {
        if (neonPulseTask != null) { handler.removeCallbacks(neonPulseTask); neonPulseTask = null; }
    }

    public void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✅", Toast.LENGTH_SHORT).show();
    }

    public void refreshUi() { renderActiveTab(); }
    public void rebuildShellAndRefresh() { buildRootShell(); renderActiveTab(); }
    public void reloadProfilesAndRefresh() {
        profiles = ProfileStore.loadProfiles(this);
        trash = ProfileStore.loadTrash(this);
        renderActiveTab();
    }
    public void ensureFolderExists(String f) {
        if (f != null && !f.trim().isEmpty() && !folders.contains(f.trim())) { folders.add(f.trim()); saveFolders(); }
    }
    public void launchZipRestorePicker() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*"); startActivityForResult(i, REQ_RESTORE_ZIP);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final Thread.UncaughtExceptionHandler def = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            SecurityGuardEngine.recordCrashAndAutoSafeMode(getApplicationContext(), e);
            if (def != null) def.uncaughtException(t, e);
        });
        setTaskDescription(new ActivityManager.TaskDescription("Anti Brsr 3.0"));
        sp = getSharedPreferences("ANTIBRSR_V30", MODE_PRIVATE);
        loadFolders();
        ScriptPackManager.seedDefaultProScriptsIfEmpty(this);
        buildRootShell();
        askEssentialPerms();
        AppPaths.getHotPatchFile(this);
        SecurityGuardEngine.markStableLaunch(this);
        if (!sp.getBoolean("asked_bat", false)) { sp.edit().putBoolean("asked_bat", true).apply(); requestBatteryIgnore(); }
    }

    @Override
    protected void onResume() {
        super.onResume();
        profiles = ProfileStore.loadProfiles(this);
        trash = ProfileStore.loadTrash(this);
        quoteIdx = new Random().nextInt(Math.max(1, BarakahHudEngine.getQuoteCount(this)));
        if (profiles.length() == 0) bulkCreateWithPreset(3, "STANDARD", "Twitter All Account", "");
        renderActiveTab();
        startWeddingNeonLights();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopWeddingNeonLights();
    }

    private void askEssentialPerms() {
        if (Build.VERSION.SDK_INT >= 23) {
            List<String> req = new ArrayList<>();
            if (Build.VERSION.SDK_INT >= 33) {
                req.add("android.permission.POST_NOTIFICATIONS");
                req.add("android.permission.READ_MEDIA_IMAGES");
                req.add("android.permission.READ_MEDIA_VIDEO");
            } else {
                req.add("android.permission.WRITE_EXTERNAL_STORAGE");
                req.add("android.permission.READ_EXTERNAL_STORAGE");
            }
            List<String> need = new ArrayList<>();
            for (String p : req) if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) need.add(p);
            if (!need.isEmpty()) requestPermissions(need.toArray(new String[0]), 101);
        }
    }

    public void requestAllFilesPermission() {
        if (Build.VERSION.SDK_INT >= 30) {
            try { Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION); i.setData(Uri.parse("package:" + getPackageName())); startActivity(i); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)); }
        }
    }

    private void loadFolders() {
        folders.clear();
        try { JSONArray a = new JSONArray(sp.getString("folders", "[\"All Profiles\",\"Twitter All Account\",\"Facebook Profiles\",\"VIP Hustle\"]")); for (int i = 0; i < a.length(); i++) folders.add(a.getString(i)); }
        catch (Exception e) { folders.add("All Profiles"); folders.add("Twitter All Account"); }
    }
    private void saveFolders() { JSONArray a = new JSONArray(); for (String f : folders) a.put(f); sp.edit().putString("folders", a.toString()).apply(); }

    private void buildRootShell() {
        rootLayout = new LinearLayout(this); rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor(DevConfigStore.bgMain(this))); rootLayout.setFitsSystemWindows(true);
        if (Build.VERSION.SDK_INT >= 20) rootLayout.setOnApplyWindowInsetsListener((v, in) -> { v.setPadding(0, in.getSystemWindowInsetTop(), 0, in.getSystemWindowInsetBottom()); return in; });

        // Clean Modern Top Header (Full App Name Always Visible!)
        LinearLayout topBar = new LinearLayout(this); topBar.setOrientation(LinearLayout.HORIZONTAL); topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor(DevConfigStore.bgBar(this))); topBar.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (Build.VERSION.SDK_INT >= 21) topBar.setElevation(dp(4));

        TextView badge = new TextView(this); badge.setText("⚡"); badge.setTextSize(17); badge.setGravity(Gravity.CENTER);
        badge.setBackground(btn3DBox("#38BDF8", "#0284C7", "#7DD3FC", 11));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(34), dp(34)); blp.setMargins(0, 0, dp(9), 0); badge.setLayoutParams(blp);

        LinearLayout titleCol = new LinearLayout(this); titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView title = new TextView(this); title.setText("Anti Brsr 3.0"); title.setSingleLine(true);
        title.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); title.setTextSize(15f); title.setTypeface(UiTheme3D.FONT_TITLE);
        TextView subT = new TextView(this); subT.setText("v3.3 Pro Clean • " + (DevConfigStore.isFullStealthMask(this) ? "🛡️ Stealth ON" : "🟢 X-Safe"));
        subT.setTextColor(Color.parseColor("#38BDF8")); subT.setTextSize(9.8f); subT.setSingleLine(true);
        titleCol.addView(title); titleCol.addView(subT);

        Button bAi = new Button(this); bAi.setTag("TOP_TRASH_BTN"); bAi.setText("🗑️ " + trash.length()); bAi.setTextColor(Color.WHITE); bAi.setTextSize(11.5f); bAi.setAllCaps(false); bAi.setTypeface(UiTheme3D.FONT_TITLE);
        bAi.setMinHeight(0); bAi.setMinimumHeight(0); bAi.setPadding(dp(11), dp(8), dp(11), dp(8)); bAi.setBackground(UiTheme3D.make3DButton(this, "#475569", "#1E293B", "#94A3B8", 11));
        bAi.setOnClickListener(v -> { feedback(v); MainBulkAndTrashHelper.showDeepTrashHub(this); });

        Button bSel = new Button(this); bSel.setText(selectMode ? "✕" : "☑️ বাল্ক"); bSel.setTextColor(Color.WHITE); bSel.setTextSize(11f); bSel.setAllCaps(false); bSel.setTypeface(null, Typeface.BOLD);
        bSel.setMinHeight(0); bSel.setMinimumHeight(0); bSel.setPadding(dp(10), dp(7), dp(10), dp(7));
        bSel.setBackground(selectMode ? UiTheme3D.make3DButton(this, "#FF2E93", "#BE123C", "#FECDD3", 12) : UiTheme3D.make3DButton(this, "#0EA5E9", "#0369A1", "#BAE6FD", 12)); bSel.setTypeface(UiTheme3D.FONT_TITLE);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); slp.setMargins(dp(6), 0, 0, 0); bSel.setLayoutParams(slp);
        bSel.setOnClickListener(v -> { feedback(v); selectMode = !selectMode; if (!selectMode) selectedIds.clear(); buildRootShell(); renderActiveTab(); });

        topBar.addView(badge); topBar.addView(titleCol); topBar.addView(bAi); topBar.addView(bSel);

        bulkBar = new LinearLayout(this); bulkBar.setOrientation(LinearLayout.HORIZONTAL); bulkBar.setGravity(Gravity.CENTER_VERTICAL);
        bulkBar.setBackgroundColor(Color.parseColor("#1E293B")); bulkBar.setPadding(dp(10), dp(8), dp(10), dp(8));
        bulkBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        Button bSmartSel = miniBtn("☑️ সিলেক্ট", "#0284C7", "#0369A1", v -> MainBulkAndTrashHelper.showSmartSelectionMenu(this));
        Button bNone = miniBtn("✕ ক্লিয়ার", "#475569", "#334155", v -> { selectedIds.clear(); renderActiveTab(); });
        Button bEditBulk = miniBtn("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")", "#F59E0B", "#D97706", v -> MainBulkAndTrashHelper.showCategorizedBulkHub(this));
        bEditBulk.setTextColor(Color.parseColor("#0B0F17")); bEditBulk.setTag("BULK_BTN");
        bulkBar.addView(bSmartSel); bulkBar.addView(bNone); bulkBar.addView(bEditBulk);

        mainScroll = new ScrollView(this); mainScroll.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        mainScroll.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) { if (mainScroll.getScrollY() == 0) { pullStartY = ev.getY(); pulling = true; } else pulling = false; }
            else if (ev.getAction() == MotionEvent.ACTION_UP && pulling) {
                pulling = false;
                if (ev.getY() - pullStartY > dp(85) && mainScroll.getScrollY() == 0) { profiles = ProfileStore.loadProfiles(this); renderActiveTab(); Toast.makeText(this, "↻ রিফ্রেশ হয়েছে ✅", Toast.LENGTH_SHORT).show(); }
            }
            return false;
        });
        contentContainer = new LinearLayout(this); contentContainer.setOrientation(LinearLayout.VERTICAL); contentContainer.setPadding(dp(12), dp(10), dp(12), dp(24));
        mainScroll.addView(contentContainer);

        bottomBar = new LinearLayout(this); bottomBar.setOrientation(LinearLayout.HORIZONTAL); bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setBackgroundColor(Color.parseColor(DevConfigStore.bgBar(this))); bottomBar.setPadding(dp(8), dp(7), dp(8), dp(9));
        if (Build.VERSION.SDK_INT >= 21) bottomBar.setElevation(dp(8));

        bottomBar.addView(navItem("📚\nপ্রোফাইল", 0));
        bottomBar.addView(navItem("🌐\nFree IP", 1));
        Button fabPlus = new Button(this); fabPlus.setText("+"); fabPlus.setTextColor(Color.parseColor("#0B0F17")); fabPlus.setTextSize(24); fabPlus.setTypeface(null, Typeface.BOLD);
        fabPlus.setMinHeight(0); fabPlus.setMinimumHeight(0); fabPlus.setBackground(UiTheme3D.make3DButton(this, "#10B981", "#059669", "#A7F3D0", 25));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(dp(50), dp(50)); flp.setMargins(dp(10), 0, dp(10), 0); fabPlus.setLayoutParams(flp);
        fabPlus.setOnClickListener(v -> { feedback(v); showCreateMenuDialog(); });
        bottomBar.addView(fabPlus);
        bottomBar.addView(navItem("🧰\nPro Hub", 2));

        rootLayout.addView(topBar); rootLayout.addView(bulkBar); rootLayout.addView(mainScroll); rootLayout.addView(bottomBar);
        setContentView(rootLayout);
    }

    public Button miniBtn(String txt, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(this); b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(10.8f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(10), dp(6), dp(10), dp(6)); b.setBackground(btn3DBox(tH, bH, null, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); b.setLayoutParams(lp);
        b.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return b;
    }

    private LinearLayout navItem(String lbl, final int idx) {
        boolean act = (activeTab == idx);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER);
        box.setBackground(act ? btn3DBox("#1E293B", "#161F30", "#38BDF8", 12) : btn3DBox(DevConfigStore.bgBar(this), DevConfigStore.bgBar(this), null, 12));
        box.setPadding(dp(4), dp(7), dp(4), dp(7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp.setMargins(dp(3), 0, dp(3), 0); box.setLayoutParams(lp);
        TextView tv = new TextView(this); tv.setText(lbl); tv.setGravity(Gravity.CENTER); tv.setTextSize(10.5f);
        tv.setTypeface(null, act ? Typeface.BOLD : Typeface.NORMAL); tv.setTextColor(Color.parseColor(act ? "#38BDF8" : DevConfigStore.txtSub(this)));
        box.addView(tv); box.setOnClickListener(v -> { feedback(v); activeTab = idx; buildRootShell(); renderActiveTab(); }); return box;
    }

    private void renderActiveTab() {
        if (isFinishing() || isDestroyed()) return;
        neonGlowDrawables.clear();
        actionCardCounter = 0;
        Button bb = bulkBar.findViewWithTag("BULK_BTN"); if (bb != null) bb.setText("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")");
        Button tb = rootLayout != null ? rootLayout.findViewWithTag("TOP_TRASH_BTN") : null; if (tb != null) tb.setText("🗑️ " + trash.length());
        contentContainer.removeAllViews();
        if (activeTab == 0) renderProfilesTab();
        else if (activeTab == 1) renderFreeIpVpnTab();
        else renderUnifiedProHubTab();
    }

    // 📊 MODERN GOLOGIN-STYLE TOP SUMMARY DASHBOARD (Total / Running / LIVE / DEAD / Token!)
    private LinearLayout buildDashboardSummaryStrip() {
        int tot = profiles.length(), live = 0, dead = 0, tokCnt = 0;
        for (int i = 0; i < tot; i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            String st = o.optString("x_status", "NEW");
            if ("LIVE".equals(st)) live++; else if ("SUSPENDED".equals(st) || "DEAD".equals(st)) dead++;
            if (!o.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(o.optString("cookies_header"))).isEmpty()) tokCnt++;
        }
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, 0, 0, dp(9)); row.setLayoutParams(rlp);

        row.addView(statTile("📚 মোট", String.valueOf(tot), "#38BDF8", v -> { statusFilter = "ALL"; renderActiveTab(); }));
        row.addView(statTile("🟢 চালু", ActiveSessionRegistry.count() + "/" + ActiveSessionRegistry.getMaxOpenLimit(this), "#10B981", v -> showActiveRunningModal()));
        row.addView(statTile("✅ LIVE", String.valueOf(live), "#34D399", v -> { statusFilter = "LIVE"; renderActiveTab(); }));
        row.addView(statTile("🔴 DEAD", String.valueOf(dead), "#F43F5E", v -> { statusFilter = "SUSPENDED"; renderActiveTab(); }));
        row.addView(statTile("🔑 Auth", String.valueOf(tokCnt), "#F59E0B", v -> { statusFilter = "TOKEN"; renderActiveTab(); }));
        return row;
    }

    private LinearLayout statTile(String label, String val, String accent, View.OnClickListener click) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER);
        box.setBackground(UiTheme3D.make3DButton(this, "#1E293B", "#0B1120", accent, 12));
        box.setPadding(dp(4), dp(9), dp(4), dp(9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp.setMargins(dp(2), 0, dp(2), 0); box.setLayoutParams(lp);
        TextView tVal = new TextView(this); tVal.setText(val); tVal.setTextColor(Color.parseColor(accent)); tVal.setTextSize(14.5f); tVal.setTypeface(UiTheme3D.FONT_MONO); tVal.setGravity(Gravity.CENTER);
        TextView tLbl = new TextView(this); tLbl.setText(label); tLbl.setTextColor(Color.parseColor(DevConfigStore.txtSub(this))); tLbl.setTextSize(9.5f); tLbl.setGravity(Gravity.CENTER); tLbl.setSingleLine(true);
        box.addView(tVal); box.addView(tLbl); box.setOnClickListener(v -> { feedback(v); click.onClick(v); });
        return box;
    }

    private void showActiveRunningModal() {
        final List<JSONObject> list = ActiveSessionRegistry.getRunningList();
        if (list.isEmpty()) { Toast.makeText(this, "কোনো প্রোফাইল বর্তমানে চালু নেই!", Toast.LENGTH_SHORT).show(); return; }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) labels[i] = "🟢 " + list.get(i).optString("name") + " • 🕒 " + list.get(i).optString("last_opened", "");
        new AlertDialog.Builder(this).setTitle("🟢 চালু প্রোফাইল (" + list.size() + "/" + ActiveSessionRegistry.getMaxOpenLimit(this) + ")")
            .setItems(labels, (d, w) -> {
                String pid = list.get(w).optString("id");
                for (int i = 0; i < profiles.length(); i++) {
                    if (pid.equals(profiles.optJSONObject(i).optString("id"))) { launchProfile(i); return; }
                }
            })
            .setNeutralButton("⏹️ সব বন্ধ করো", (d, w) -> { ActiveSessionRegistry.stopAll(this); renderActiveTab(); })
            .setNegativeButton("বন্ধ", null).show();
    }

    private LinearLayout buildBarakahHud() {
        LinearLayout hud = new LinearLayout(this); hud.setOrientation(LinearLayout.VERTICAL);
        hud.setBackground(UiTheme3D.make3DNeonCard(this, 1, DevConfigStore.getCardRadius(this), neonGlowDrawables));
        if (Build.VERSION.SDK_INT >= 21) hud.setElevation(dp(6));
        hud.setPadding(dp(13), dp(11), dp(13), dp(11));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); hlp.setMargins(0, 0, 0, dp(10)); hud.setLayoutParams(hlp);

        long earned = BarakahHudEngine.getBdtEarned(this), goal = BarakahHudEngine.getBdtGoal(this);
        int pct = (int) Math.min(100L, (earned * 100L) / Math.max(1L, goal));

        LinearLayout r1 = new LinearLayout(this); r1.setOrientation(LinearLayout.HORIZONTAL); r1.setGravity(Gravity.CENTER_VERTICAL);
        TextView tRank = new TextView(this);
        tRank.setText("🤲 " + BarakahHudEngine.getRankTitle(this) + " • ⚡ " + BarakahHudEngine.getXp(this) + " XP");
        tRank.setTextColor(Color.parseColor("#FFD600")); tRank.setTextSize(12f); tRank.setTypeface(UiTheme3D.FONT_TITLE);
        tRank.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button bRead = new Button(this); bRead.setText("✅ পড়েছি"); bRead.setTextColor(Color.parseColor("#060B16")); bRead.setTextSize(10.5f); bRead.setAllCaps(false); bRead.setTypeface(UiTheme3D.FONT_TITLE);
        bRead.setMinHeight(0); bRead.setMinimumHeight(0); bRead.setPadding(dp(9), dp(6), dp(9), dp(6));
        bRead.setBackground(UiTheme3D.make3DButton(this, "#00E5FF", "#0284C7", "#E0F2FE", 10));

        Button bSale = new Button(this); bSale.setText("+৳ সেল 💰"); bSale.setTextColor(Color.parseColor("#060B16")); bSale.setTextSize(10.5f); bSale.setAllCaps(false); bSale.setTypeface(UiTheme3D.FONT_TITLE);
        bSale.setMinHeight(0); bSale.setMinimumHeight(0); bSale.setPadding(dp(9), dp(6), dp(9), dp(6));
        bSale.setBackground(UiTheme3D.make3DButton(this, "#00FF9D", "#059669", "#D1FAE5", 10));
        LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); slp2.setMargins(dp(5), 0, 0, 0); bSale.setLayoutParams(slp2);
        bSale.setOnClickListener(v -> { feedback(v); showAddSaleDialog(); });

        r1.addView(tRank); r1.addView(bRead); r1.addView(bSale); hud.addView(r1);

        final TextView tBdt = new TextView(this); tBdt.setTag("HUD_QUOTE");
        tBdt.setText("💰 ৳" + earned + " / ৳" + goal + "+ (" + pct + "%) • " + BarakahHudEngine.getCurrentOrIdleRefreshQuote(this));
        tBdt.setTextColor(Color.WHITE); tBdt.setTextSize(11.6f); tBdt.setTypeface(UiTheme3D.FONT_QUOTE); tBdt.setPadding(0, dp(6), 0, dp(6));

        View.OnClickListener nextQuoteClick = v -> {
            feedback(v);
            String nxt = BarakahHudEngine.advanceQuoteOnRead(this, true);
            long e2 = BarakahHudEngine.getBdtEarned(this), g2 = BarakahHudEngine.getBdtGoal(this);
            int p2 = (int) Math.min(100L, (e2 * 100L) / Math.max(1L, g2));
            tBdt.setText("💰 ৳" + e2 + " / ৳" + g2 + "+ (" + p2 + "%) • " + nxt);
            Toast.makeText(this, "🔥 নতুন মোটিভেশন (+10 XP) ⚡", Toast.LENGTH_SHORT).show();
        };
        bRead.setOnClickListener(nextQuoteClick);
        tBdt.setOnClickListener(nextQuoteClick);
        hud.addView(tBdt);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); pb.setProgress(pct);
        pb.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(6))); hud.addView(pb);
        return hud;
    }

    private void showAddSaleDialog() {
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(16), dp(12), dp(16), dp(12));
        final EditText etA = mkEdit("ইনকাম হয়েছে কত টাকা? (যেমন: 5000)", "1000"); etA.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etN = mkEdit("কিসের থেকে ইনকাম? (যেমন: Mega File / X CPA)", "Mega File Sale");
        lay.addView(etA); lay.addView(etN);
        new AlertDialog.Builder(this).setTitle("💰 আলহামদুলিল্লাহ! ইনকাম লগ করো").setView(lay)
            .setPositiveButton("যোগ করো 🔥", (d, w) -> {
                try {
                    long amt = Long.parseLong(etA.getText().toString().trim());
                    BarakahHudEngine.addBdtIncome(this, amt, etN.getText().toString().trim());
                    renderActiveTab();
                    Toast.makeText(this, "🔥 আলহামদুলিল্লাহ! +৳" + amt + " যোগ হয়েছে! 🚀", Toast.LENGTH_LONG).show();
                } catch (Exception ignored) {}
            })
            .setNeutralButton("📜 হিস্ট্রি", (d, w) -> new AlertDialog.Builder(this).setTitle("💰 ইনকাম হিস্ট্রি").setMessage(BarakahHudEngine.getIncomeHistoryText(this)).setPositiveButton("ঠিক আছে", null).show())
            .setNegativeButton("বাতিল", null).show();
    }

    private void renderProfilesTab() {
        contentContainer.addView(buildDashboardSummaryStrip());
        // Barakah Motivation HUD cleanly moved into Pro Hub so Home stays 100% uncluttered!

        if (DevConfigStore.isSafeMode(this)) {
            LinearLayout sm = new LinearLayout(this); sm.setBackground(btn3DBox("#78350F", "#451A03", "#F59E0B", 11)); sm.setPadding(dp(11), dp(8), dp(11), dp(8));
            LinearLayout.LayoutParams smlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); smlp.setMargins(0, 0, 0, dp(8)); sm.setLayoutParams(smlp);
            TextView tv = new TextView(this); tv.setText("🛟 Safe Mode চালু আছে (Custom JS বন্ধ) — নরমাল করতে ট্যাপ করো"); tv.setTextColor(Color.parseColor("#FEF08A")); tv.setTextSize(11f); tv.setTypeface(null, Typeface.BOLD);
            sm.addView(tv); sm.setOnClickListener(v -> { sp.edit().putBoolean("dev_safe_mode", false).apply(); renderActiveTab(); Toast.makeText(this, "Normal Mode চালু হয়েছে ✅", Toast.LENGTH_SHORT).show(); });
            contentContainer.addView(sm);
        }

        // Clean Search + Compact View + Quick Bolt
        LinearLayout sRow = new LinearLayout(this); sRow.setOrientation(LinearLayout.HORIZONTAL); sRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); srlp.setMargins(0, 0, 0, dp(9)); sRow.setLayoutParams(srlp);

        EditText etS = new EditText(this); etS.setHint("সার্চ করো (@user, নাম, ট্যাগ, নোট)..."); etS.setText(searchQ);
        etS.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); etS.setHintTextColor(Color.parseColor(DevConfigStore.txtSub(this))); etS.setTextSize(12.5f); etS.setSingleLine(true);
        etS.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), DevConfigStore.borderSubtle(this), 12)); etS.setPadding(dp(12), dp(10), dp(12), dp(10));
        etS.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        etS.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { searchQ = s.toString().trim().toLowerCase(); renderCards(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        Button bView = new Button(this); bView.setText(DevConfigStore.isCompactCards(this) ? "⊞" : "☰"); bView.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); bView.setTextSize(15); bView.setMinHeight(0); bView.setMinimumHeight(0);
        bView.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), DevConfigStore.borderSubtle(this), 12));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(dp(42), dp(42)); vlp.setMargins(dp(6), 0, 0, 0); bView.setLayoutParams(vlp);
        bView.setOnClickListener(v -> { feedback(v); sp.edit().putBoolean("dev_compact_cards", !DevConfigStore.isCompactCards(this)).apply(); renderActiveTab(); });

        Button bBolt = new Button(this); bBolt.setText("⚡"); bBolt.setTextColor(Color.parseColor("#0B0F17")); bBolt.setTextSize(16); bBolt.setMinHeight(0); bBolt.setMinimumHeight(0);
        bBolt.setBackground(btn3DBox("#F59E0B", "#D97706", null, 12));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(42), dp(42)); blp.setMargins(dp(6), 0, 0, 0); bBolt.setLayoutParams(blp);
        bBolt.setOnClickListener(v -> { feedback(v); showQuickPowerMenu(); });
        sRow.addView(etS); sRow.addView(bView); sRow.addView(bBolt); contentContainer.addView(sRow);

        // Folders strip
        HorizontalScrollView fScr = new HorizontalScrollView(this); fScr.setHorizontalScrollBarEnabled(false);
        LinearLayout fStrip = new LinearLayout(this); fStrip.setOrientation(LinearLayout.HORIZONTAL); fStrip.setPadding(0, 0, 0, dp(8));
        for (final String f : folders) {
            boolean act = f.equals(currentFolder);
            Button pb = new Button(this); pb.setText(f); pb.setTextColor(act ? Color.parseColor("#0B0F17") : Color.parseColor(DevConfigStore.txtPrimary(this))); pb.setTextSize(11f); pb.setAllCaps(false); pb.setTypeface(null, Typeface.BOLD);
            pb.setMinHeight(0); pb.setMinimumHeight(0); pb.setPadding(dp(12), dp(6), dp(12), dp(6));
            pb.setBackground(act ? btn3DBox("#38BDF8", "#0284C7", null, 18) : btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), DevConfigStore.borderSubtle(this), 18));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); pb.setLayoutParams(lp);
            pb.setOnClickListener(v -> { feedback(v); currentFolder = f; renderActiveTab(); }); fStrip.addView(pb);
        }
        Button addF = new Button(this); addF.setText("+ ফোল্ডার"); addF.setTextColor(Color.parseColor("#38BDF8")); addF.setTextSize(11f); addF.setAllCaps(false);
        addF.setMinHeight(0); addF.setMinimumHeight(0); addF.setPadding(dp(10), dp(6), dp(10), dp(6)); addF.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), "#38BDF8", 18));
        addF.setOnClickListener(v -> { feedback(v); showAddFolderDialog(); }); fStrip.addView(addF);
        fScr.addView(fStrip); contentContainer.addView(fScr);

        LinearLayout host = new LinearLayout(this); host.setTag("CARDS_HOST"); host.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(host);
        renderCards();
    }

    private void renderCards() {
        LinearLayout host = contentContainer.findViewWithTag("CARDS_HOST"); if (host == null) return; host.removeAllViews();
        int rad = DevConfigStore.getCardRadius(this), pad = DevConfigStore.getCardPadding(this);
        float fs = DevConfigStore.getFontScale(this);
        boolean compact = DevConfigStore.isCompactCards(this);

        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && o.optBoolean("pinned", false)) order.add(i); }
        for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && !o.optBoolean("pinned", false)) order.add(i); }

        for (int idx : order) {
            final JSONObject p = profiles.optJSONObject(idx); if (p == null) continue;
            final String pid = p.optString("id");
            if (!"All Profiles".equals(currentFolder) && !currentFolder.equals(p.optString("folder", "Twitter All Account"))) continue;
            final String name = p.optString("name", "TWITTER " + (idx + 1)), u = p.optString("x_user", ""), tag = p.optString("tag", ""), px = p.optString("proxy", ""), nt = p.optString("note", "");
            final String tok = p.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(p.optString("cookies_header")));
            String st = p.optString("x_status", "NEW");

            if ("LIVE".equals(statusFilter) && !"LIVE".equals(st)) continue;
            if ("SUSPENDED".equals(statusFilter) && !"SUSPENDED".equals(st) && !"DEAD".equals(st)) continue;
            if ("NEW".equals(statusFilter) && !"NEW".equals(st)) continue;
            if ("TOKEN".equals(statusFilter) && tok.isEmpty()) continue;

            if (!searchQ.isEmpty() && !name.toLowerCase().contains(searchQ) && !u.toLowerCase().contains(searchQ)
                    && !tag.toLowerCase().contains(searchQ) && !px.toLowerCase().contains(searchQ) && !nt.toLowerCase().contains(searchQ)) continue;

            boolean isRunning = ActiveSessionRegistry.isRunning(pid);
            boolean isBanned = "SUSPENDED".equals(st) || "DEAD".equals(st);
            boolean isSel = selectedIds.contains(pid);
            String accentHex = isBanned ? "#FF1744" : (isRunning ? "#00FF9D" : UiTheme3D.NEON_BORDERS[idx % UiTheme3D.NEON_BORDERS.length]);

            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            if (isBanned) {
                card.setBackground(UiTheme3D.makeBannedRedCard(this, rad));
            } else {
                card.setBackground(UiTheme3D.make3DNeonCard(this, isRunning ? 0 : idx, rad, neonGlowDrawables));
            }
            if (Build.VERSION.SDK_INT >= 21) card.setElevation(dp(7));
            int pUse = compact ? Math.max(8, pad - 3) : (pad + 2);
            card.setPadding(dp(pUse), dp(pUse), dp(pUse), dp(pUse));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, 0, 0, dp(compact ? 8 : 11)); card.setLayoutParams(clp);

            LinearLayout topRow = new LinearLayout(this); topRow.setOrientation(LinearLayout.HORIZONTAL); topRow.setGravity(Gravity.CENTER_VERTICAL);
            if (selectMode) {
                CheckBox cb = new CheckBox(this); cb.setChecked(isSel);
                cb.setOnCheckedChangeListener((b, ch) -> { if (ch) selectedIds.add(pid); else selectedIds.remove(pid); Button bb = bulkBar.findViewWithTag("BULK_BTN"); if (bb != null) bb.setText("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")");
        Button tb = rootLayout != null ? rootLayout.findViewWithTag("TOP_TRASH_BTN") : null; if (tb != null) tb.setText("🗑️ " + trash.length()); });
                topRow.addView(cb);
            } else {
                TextView ic = new TextView(this); ic.setText(isBanned ? "🚫" : (isRunning ? "🟢" : (p.optBoolean("pinned", false) ? "📌" : "⚡")));
                ic.setTextSize(compact ? 16 : 18); ic.setGravity(Gravity.CENTER);
                ic.setBackground(isBanned ? UiTheme3D.make3DButton(this, "#FF1744", "#7F1D1D", "#FECACA", 12) : UiTheme3D.make3DButton(this, "#1E293B", "#090D16", accentHex, 12));
                int sz = compact ? 38 : 44;
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(sz), dp(sz)); ilp.setMargins(0, 0, dp(10), 0); ic.setLayoutParams(ilp); topRow.addView(ic);
            }

            LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); mid.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView tvT = new TextView(this); tvT.setText(name + (tag.isEmpty() ? "" : " • " + tag));
            tvT.setTextColor(isBanned ? Color.parseColor("#FFE4E6") : Color.WHITE);
            tvT.setTextSize((compact ? 13.2f : 14.8f) * fs); tvT.setTypeface(UiTheme3D.FONT_TITLE); tvT.setSingleLine(true);

            String lastOp = p.optString("last_opened", "");
            String stBadge = isBanned ? "🔴 BANNED / DEAD" : (isRunning ? "🟢 RUNNING" : ("LIVE".equals(st) ? "🟢 LIVE" : "🟡 NEW"));
            TextView tvM = new TextView(this); tvM.setText(stBadge + (u.isEmpty() ? "" : (" • @" + u)));
            tvM.setTextColor(Color.parseColor(isBanned ? "#FECACA" : (isRunning ? "#00FF9D" : accentHex)));
            tvM.setTextSize((compact ? 10.5f : 11.2f) * fs); tvM.setTypeface(UiTheme3D.FONT_MONO); tvM.setSingleLine(true); tvM.setPadding(0, dp(2), 0, 0);
            mid.addView(tvT); mid.addView(tvM);
            if (!lastOp.isEmpty()) {
                TextView tvTime = new TextView(this);
                tvTime.setText("🕒 " + lastOp);
                tvTime.setTextColor(Color.parseColor(isBanned ? "#FCA5A5" : "#E2E8F0"));
                tvTime.setTextSize(9.8f * fs); tvTime.setTypeface(UiTheme3D.FONT_BODY); tvTime.setSingleLine(true);
                mid.addView(tvTime);
            }
            topRow.addView(mid);

            int bSz = compact ? 38 : 44;
            if (isRunning) {
                Button bResume = new Button(this); bResume.setText("↗"); bResume.setTextColor(Color.parseColor("#060B16")); bResume.setTextSize(15); bResume.setTypeface(UiTheme3D.FONT_TITLE); bResume.setMinHeight(0); bResume.setMinimumHeight(0);
                bResume.setBackground(UiTheme3D.make3DButton(this, "#00E5FF", "#0284C7", "#E0F2FE", 12));
                LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(dp(bSz), dp(bSz)); rlp2.setMargins(dp(4), 0, dp(4), 0); bResume.setLayoutParams(rlp2);
                bResume.setOnClickListener(v -> { feedback(v); launchProfile(idx); });
                topRow.addView(bResume);
            }

            Button bPlay = new Button(this); bPlay.setText(isRunning ? "⏹" : "▶"); bPlay.setTextColor(isRunning || isBanned ? Color.WHITE : Color.parseColor("#060B16")); bPlay.setTextSize(15); bPlay.setTypeface(UiTheme3D.FONT_TITLE); bPlay.setMinHeight(0); bPlay.setMinimumHeight(0);
            bPlay.setBackground(isBanned ? UiTheme3D.make3DButton(this, "#FF1744", "#7F1D1D", "#FECACA", 12) : (isRunning ? UiTheme3D.make3DButton(this, "#FF2E93", "#BE123C", "#FECDD3", 12) : UiTheme3D.make3DButton(this, "#00FF9D", "#059669", "#D1FAE5", 12)));
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(bSz), dp(bSz)); plp.setMargins(dp(4), 0, dp(5), 0); bPlay.setLayoutParams(plp);
            bPlay.setOnClickListener(v -> {
                feedback(v);
                if (isRunning) { int s = ActiveSessionRegistry.markStoppedAndGetSlot(this, pid); if (s > 0) { Intent stp = new Intent(this, ActiveSessionRegistry.getActivityClassForSlot(s)); stp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP); stp.putExtra("force_stop", true); try { startActivity(stp); } catch (Exception ignored) {} } renderActiveTab(); Toast.makeText(this, "⏹️ বন্ধ হয়েছে: " + name, Toast.LENGTH_SHORT).show(); }
                else launchProfile(idx);
            });

            Button bMenu = new Button(this); bMenu.setText("⋮"); bMenu.setTextColor(Color.WHITE); bMenu.setTextSize(17); bMenu.setMinHeight(0); bMenu.setMinimumHeight(0);
            bMenu.setBackground(isBanned ? UiTheme3D.make3DButton(this, "#991B1B", "#450A0A", "#FF1744", 12) : UiTheme3D.make3DButton(this, "#334155", "#0F172A", accentHex, 12));
            bMenu.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(bSz)));
            bMenu.setOnClickListener(v -> { feedback(v); showProfileMenu(idx); });
            topRow.addView(bPlay); topRow.addView(bMenu); card.addView(topRow);

            if (!compact && (!px.isEmpty() || !tok.isEmpty())) {
                String pxMeta = p.optString("proxy_meta", "");
                TextView tvSub = new TextView(this);
                tvSub.setText((tok.isEmpty() ? "🔑 No Token" : "🔑 Auth Ready") + (px.isEmpty() ? "  •  📡 Direct IP" : ("  •  🌐 " + (pxMeta.isEmpty() ? px : pxMeta))));
                tvSub.setTextColor(Color.parseColor(isBanned ? "#FECACA" : "#94A3B8"));
                tvSub.setTextSize(10.2f * fs); tvSub.setTypeface(UiTheme3D.FONT_BODY); tvSub.setSingleLine(true); tvSub.setPadding(dp(2), dp(6), 0, 0);
                tvSub.setOnClickListener(v -> { feedback(v); showVault(idx); });
                card.addView(tvSub);
            }

            card.setOnLongClickListener(v -> { selectMode = true; selectedIds.add(pid); buildRootShell(); renderActiveTab(); return true; });
            host.addView(card);
        }
    }


    private TextView chip3D(String lbl, String col, String bg, View.OnClickListener click) {
        TextView tv = new TextView(this); tv.setText(lbl); tv.setTextColor(Color.parseColor(col)); tv.setTextSize(10.6f); tv.setTypeface(UiTheme3D.FONT_MONO); tv.setSingleLine(true);
        tv.setBackground(UiTheme3D.make3DButton(this, bg, "#060B16", col, 9)); tv.setPadding(dp(9), dp(6), dp(9), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); tv.setLayoutParams(lp);
        tv.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return tv;
    }

    private TextView chip(String lbl, String col, View.OnClickListener click) {
        TextView tv = new TextView(this); tv.setText(lbl); tv.setTextColor(Color.parseColor(col)); tv.setTextSize(10.2f); tv.setTypeface(null, Typeface.BOLD); tv.setSingleLine(true);
        tv.setBackground(btn3DBox(DevConfigStore.bgChip(this), DevConfigStore.bgCardBot(this), DevConfigStore.borderSubtle(this), 8)); tv.setPadding(dp(8), dp(5), dp(8), dp(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); tv.setLayoutParams(lp);
        tv.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return tv;
    }

    // ⚙️ TAB 1: GLOBAL ALL-PROFILE AUTO-APPLY SETTINGS & VPN/SIM IP HUB (Zero Broken Free Proxies!)

    // 🌐 TAB 1: AUTO FREE IP / PROXY SCRAPER + FRAUD-SCORE FILTER + TOR + VPNGATE + SIM ROTATOR
    private void renderFreeIpVpnTab() {
        JSONArray savedPx = ProfileStore.loadProxies(this);
        TextView h = new TextView(this);
        h.setText("🌐 Free IP, Proxy Scraper, Tor & VPN ইঞ্জিন (লাইভ পুল: " + savedPx.length() + "টি)");
        h.setTextColor(Color.parseColor("#38BDF8")); h.setTextSize(13f); h.setTypeface(UiTheme3D.FONT_TITLE);
        h.setPadding(dp(2), 0, dp(2), dp(10));
        contentContainer.addView(h);

        contentContainer.addView(actionCard("⚡ অটো স্ক্র্যাপ + লো-ফ্রড ক্লিন IP ফিল্টার (১০+ সোর্স)", "১৬ থ্রেডে ফাস্ট স্ক্যান করে শুধু সচল ও কম ফ্রড-স্কোর IP ফিল্টার করবে", "#10B981", v -> runFreeProxyScraper(true)));
        contentContainer.addView(actionCard("🌍 সব সচল ফ্রি প্রক্সি স্ক্র্যাপ (All Live Fast)", "ফ্রড-স্কোর বাদে সব ফাস্ট সচল HTTP/SOCKS5 প্রক্সি সংগ্রহ করো", "#38BDF8", v -> runFreeProxyScraper(false)));
        contentContainer.addView(actionCard("🎯 ফিল্টার করা ক্লিন IP সব প্রোফাইলে অটো বসাও (" + savedPx.length() + "টি)", "সংগ্রহ করা ক্লিন প্রক্সিগুলো ১ ক্লিকে সব প্রোফাইলে অ্যাসাইন করো", "#F59E0B", v -> {
            if (savedPx.length() == 0) { Toast.makeText(this, "আগে ওপরে ট্যাপ করে ফ্রি প্রক্সি স্ক্র্যাপ করো!", Toast.LENGTH_LONG).show(); return; }
            int c = FreeIpProxyEngine.autoAssignCleanProxiesToProfiles(this, false);
            reloadProfilesAndRefresh();
            Toast.makeText(this, "✅ " + c + "টি প্রোফাইলে ক্লিন ফ্রি IP সেট হয়েছে!", Toast.LENGTH_LONG).show();
        }));
        contentContainer.addView(actionCard("🧅 ইন-বিল্ট Tor SOCKS5 রাউটিং (127.0.0.1:9050)", "Orbot/Tor চালু থাকলে ১ ক্লিকে সব প্রোফাইলে আনলিমিটেড ফ্রি Onion IP বসাও", "#8B5CF6", v -> {
            int c = FreeIpProxyEngine.applyTorToAllProfiles(this);
            reloadProfilesAndRefresh();
            Toast.makeText(this, "🧅 " + c + "টি প্রোফাইলে Tor SOCKS5 সেট হয়েছে (Orbot অন রাখো!)", Toast.LENGTH_LONG).show();
        }));
        contentContainer.addView(actionCard("🛡️ লাইভ ফ্রি VPNGate সার্ভার লিস্ট (University Mirrors)", "জাপান, ইউএস, কোরিয়া, সিঙ্গাপুরের ফ্রি VPNGate হোস্ট ও IP ফেচ করো", "#EC4899", v -> {
            Toast.makeText(this, "🛡️ VPNGate লাইভ সার্ভার ফেচ হচ্ছে...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                final String rep = FreeIpProxyEngine.fetchLiveVpnGateReport();
                handler.post(() -> new AlertDialog.Builder(this).setTitle("🛡️ লাইভ ফ্রি VPNGate সার্ভার").setMessage(rep)
                    .setPositiveButton("📋 কপি লিস্ট", (d, w) -> copyClip("VPNGate", rep))
                    .setNeutralButton("⚙️ VPN সেটিংস", (d, w) -> { try { startActivity(new Intent(Settings.ACTION_VPN_SETTINGS)); } catch (Exception ignored) {} })
                    .setNegativeButton("বন্ধ", null).show());
            }).start();
        }));
        contentContainer.addView(actionCard("✈️ SIM Airplane Mode IP Rotator (১০০% রিয়েল মোবাইল IP)", "ফ্রেশ Grameenphone/Robi মোবাইল IP নিতে ফ্লাইট মোড ON/OFF দাও", "#06B6D4", v -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} }));
        contentContainer.addView(actionCard("📡 বর্তমান IP ও ফ্রড-রিস্ক চেক করো", "তোর ফোনের বর্তমান IP, ISP, লোকেশন ও আগের IP বদলালো কি না চেক", "#10B981", v -> runIpCheck("")));
        contentContainer.addView(actionCard("🧹 সব প্রোফাইল Direct VPN/SIM মোডে রিসেট করো", "সব প্রোফাইলের প্রক্সি মুছে ডাইরেক্ট কানেকশন চালু করো", "#64748B", v -> {
            int c = GlobalBulkApplyEngine.clearAllProxiesDirectVpn(this);
            reloadProfilesAndRefresh();
            Toast.makeText(this, "✅ " + c + "টি প্রোফাইল Direct মোডে সেট হয়েছে!", Toast.LENGTH_SHORT).show();
        }));
    }

    private void runFreeProxyScraper(final boolean onlyLowFraud) {
        Toast.makeText(this, "⚡ ১০+ সোর্স থেকে ফ্রি IP স্ক্র্যাপ ও ফ্রড-স্কোর চেক চলছে (১০–১৫ সেকেন্ড)...", Toast.LENGTH_LONG).show();
        new Thread(() -> {
            final List<FreeIpProxyEngine.ProxyCheckResult> list = FreeIpProxyEngine.scrapeAndFilterCleanProxies(this, 64, 3800, onlyLowFraud);
            handler.post(() -> {
                renderActiveTab();
                if (list.isEmpty()) {
                    new AlertDialog.Builder(this).setTitle("⚠️ কোনো ক্লিন ফ্রি প্রক্সি মেলেনি")
                        .setMessage("পাবলিক ফ্রি প্রক্সিগুলো এখন স্লো বা হাই-ফ্রড দেখাচ্ছে।\n👉 টিপস: 'All Live Fast' ট্রাই করো অথবা ✈️ SIM Airplane Mode / VPNGate ব্যবহার করো!")
                        .setPositiveButton("ঠিক আছে", null).show();
                    return;
                }
                StringBuilder sb = new StringBuilder("✅ মোট " + list.size() + "টি সচল ফ্রি IP পাওয়া গেছে (ফ্রড-স্কোর অনুযায়ী সাজানো):\n\n");
                for (int i = 0; i < Math.min(list.size(), 15); i++) {
                    FreeIpProxyEngine.ProxyCheckResult r = list.get(i);
                    String icon = r.fraudScore <= 30 ? "🟢" : (r.fraudScore <= 60 ? "🟡" : "🔴");
                    sb.append(i + 1).append(". ").append(icon).append(" ").append(r.proxy)
                      .append("\n   🌍 ").append(r.country).append(" • Score: ").append(r.fraudScore)
                      .append("/100 • ").append(r.latencyMs).append("ms (").append(r.tier).append(")\n");
                }
                new AlertDialog.Builder(this).setTitle("⚡ স্ক্র্যাপ ও ফ্রড-ফিল্টার রিপোর্ট").setMessage(sb.toString())
                    .setPositiveButton("🎯 সব প্রোফাইলে বসাও", (d, w) -> {
                        int c = FreeIpProxyEngine.autoAssignCleanProxiesToProfiles(this, false);
                        reloadProfilesAndRefresh();
                        Toast.makeText(this, "✅ " + c + "টি প্রোফাইলে ক্লিন IP বসেছে!", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    // 🧰 TAB 2: SINGLE ORGANIZED PRO HUB ("চিপার বাটন" — ALL OPTIONAL & DEEP TOOLS IN ONE CLEAN PLACE!)
    private void renderUnifiedProHubTab() {
        contentContainer.addView(buildBarakahHud());

        TextView hSec1 = new TextView(this);
        hSec1.setText("⚙️ গ্লোবাল প্রোফাইল ও বাল্ক কন্ট্রোল");
        hSec1.setTextColor(Color.parseColor("#38BDF8")); hSec1.setTextSize(12.5f); hSec1.setTypeface(UiTheme3D.FONT_TITLE);
        hSec1.setPadding(dp(2), dp(4), dp(2), dp(7));
        contentContainer.addView(hSec1);

        contentContainer.addView(gridRow(
            gridCard("⚙️", "অল-প্রোফাইল", "জুম/URL/স্টিলথ/100M UA", "#38BDF8", "#12263A", v -> showGlobalSettingsModal()),
            gridCard("📥", "স্মার্ট ইমপোর্ট", "user.pass.token অটো-চেক", "#10B981", "#0F2922", v -> showBulkImport())
        ));
        contentContainer.addView(gridRow(
            gridCard("🔍", "লাইভ/CSV চেক", "প্রি-লগইন চেক ও এক্সপোর্ট", "#F59E0B", "#2B1E0F", v -> showCheckAndExportMenu()),
            gridCard("🗑️", "ডিপ ট্র্যাশ (" + trash.length() + ")", "রিস্টোর ও এক্সপোর্ট হাব", "#EF4444", "#2D121D", v -> MainBulkAndTrashHelper.showDeepTrashHub(this))
        ));

        TextView hSec2 = new TextView(this);
        hSec2.setText("🛠️ ডেভেলপার, AI ও স্টিলথ স্টুডিও");
        hSec2.setTextColor(Color.parseColor("#A855F7")); hSec2.setTextSize(12.5f); hSec2.setTypeface(UiTheme3D.FONT_TITLE);
        hSec2.setPadding(dp(2), dp(8), dp(2), dp(7));
        contentContainer.addView(hSec2);
        renderDevStealthTab();

        TextView hSec3 = new TextView(this);
        hSec3.setText("🧰 সুপারকিট ইউটিলিটি ও আপলোডার");
        hSec3.setTextColor(Color.parseColor("#10B981")); hSec3.setTextSize(12.5f); hSec3.setTypeface(UiTheme3D.FONT_TITLE);
        hSec3.setPadding(dp(2), dp(8), dp(2), dp(7));
        contentContainer.addView(hSec3);
        renderSuperKitTab();
    }

    private void showGlobalSettingsModal() {
        String[] opts = {
            "🔎 সব প্রোফাইলের ডিফল্ট জুম (" + DevConfigStore.getDefaultZoomPct(this) + "%)",
            "🔗 সব প্রোফাইলের স্টার্ট URL বদলাও",
            "🛡️ গ্লোবাল স্টিলথ মোড (X-Safe / Full Mask)",
            "🎭 সব প্রোফাইলে 100M+ ফ্রেশ Chrome 134–139 UA বসাও",
            "🔄 সর্বোচ্চ খোলা স্লট লিমিট (" + ActiveSessionRegistry.getMaxOpenLimit(this) + "টি)",
            "📱 সব প্রোফাইল মোবাইল UA / 🖥️ ডেস্কটপ UA"
        };
        new AlertDialog.Builder(this).setTitle("⚙️ গ্লোবাল অল-প্রোফাইল অটো-সেটিংস").setItems(opts, (d, w) -> {
            if (w == 0) {
                final EditText et = mkEdit("জুম % (ডিফল্ট 85)", String.valueOf(DevConfigStore.getDefaultZoomPct(this))); et.setInputType(InputType.TYPE_CLASS_NUMBER);
                new AlertDialog.Builder(this).setTitle("🔎 গ্লোবাল জুম").setView(et).setPositiveButton("অ্যাপ্লাই ✅", (d2, w2) -> {
                    try { int c = GlobalBulkApplyEngine.applyZoomToAll(this, Integer.parseInt(et.getText().toString().trim())); reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইল আপডেট!", Toast.LENGTH_SHORT).show(); } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                final EditText et = mkEdit("https://x.com/home", DevConfigStore.getDefaultStartUrl(this));
                new AlertDialog.Builder(this).setTitle("🔗 গ্লোবাল স্টার্ট URL").setView(et).setPositiveButton("অ্যাপ্লাই ✅", (d2, w2) -> {
                    int c = GlobalBulkApplyEngine.applyStartUrlToAll(this, et.getText().toString().trim()); reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইল আপডেট!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 2) {
                new AlertDialog.Builder(this).setTitle("🛡️ গ্লোবাল স্টিলথ").setItems(new String[]{"🎭 Full 12-Vector Mask", "🟢 X-Safe Native Mode"}, (d2, w2) -> {
                    int c = GlobalBulkApplyEngine.applyStealthModeToAll(this, w2 == 0); rebuildShellAndRefresh(); Toast.makeText(this, "✅ " + c + "টি আপডেট!", Toast.LENGTH_SHORT).show();
                }).show();
            } else if (w == 3) {
                int c = GlobalBulkApplyEngine.rotateRealFingerprintsForAll(this); reloadProfilesAndRefresh(); Toast.makeText(this, "🎭 " + c + "টি প্রোফাইলে ফ্রেশ Chrome 134–139 UA সেট ✅", Toast.LENGTH_LONG).show();
            } else if (w == 4) {
                final EditText et = mkEdit("১ থেকে ১০টি", String.valueOf(ActiveSessionRegistry.getMaxOpenLimit(this))); et.setInputType(InputType.TYPE_CLASS_NUMBER);
                new AlertDialog.Builder(this).setTitle("🔄 ম্যাক্স স্লট লিমিট").setView(et).setPositiveButton("সেভ ✅", (d2, w2) -> {
                    try { ActiveSessionRegistry.setMaxOpenLimit(this, Integer.parseInt(et.getText().toString().trim())); renderActiveTab(); } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else {
                new AlertDialog.Builder(this).setTitle("📱/🖥️ UA মোড").setItems(new String[]{"📱 সব প্রোফাইল মোবাইল UA", "🖥️ সব প্রোফাইল ডেস্কটপ UA"}, (d2, w2) -> {
                    int c = GlobalBulkApplyEngine.applyDesktopModeToAll(this, w2 == 1); reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি আপডেট!", Toast.LENGTH_SHORT).show();
                }).show();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void renderGlobalSettingsTab() {
        TextView h1 = new TextView(this);
        h1.setText("⚡ গ্লোবাল অল-প্রোফাইল অটো-সেটিংস (১ ক্লিকে সব প্রোফাইলে অ্যাপ্লাই!)");
        h1.setTextColor(Color.parseColor("#38BDF8")); h1.setTextSize(12.2f); h1.setTypeface(null, Typeface.BOLD);
        h1.setPadding(dp(2), 0, dp(2), dp(8));
        contentContainer.addView(h1);

        contentContainer.addView(actionCard("🔎 সব প্রোফাইলের ডিফল্ট জুম সেট করো (বর্তমান: " + DevConfigStore.getDefaultZoomPct(this) + "%)", "একবার সেট করলে সব প্রোফাইলে ও নতুন প্রোফাইলে অটো অ্যাপ্লাই হবে (50–130%)", "#38BDF8", v -> {
            final EditText et = mkEdit("জুম % (ডিফল্ট 85)", String.valueOf(DevConfigStore.getDefaultZoomPct(this))); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("🔎 গ্লোবাল জুম (সব প্রোফাইলে)").setView(et).setPositiveButton("সব প্রোফাইলে বসাও ✅", (d, w) -> {
                try { int c = GlobalBulkApplyEngine.applyZoomToAll(this, Integer.parseInt(et.getText().toString().trim())); reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইলে জুম আপডেট হয়েছে!", Toast.LENGTH_LONG).show(); } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        }));

        contentContainer.addView(actionCard("🔗 সব প্রোফাইলের স্টার্ট URL বদলাও (" + DevConfigStore.getDefaultStartUrl(this) + ")", "এক ক্লিকে সব প্রোফাইল X Home / Ads / Signup-এ সেট করো", "#10B981", v -> {
            final EditText et = mkEdit("https://x.com/home", DevConfigStore.getDefaultStartUrl(this));
            new AlertDialog.Builder(this).setTitle("🔗 গ্লোবাল স্টার্ট URL").setView(et).setPositiveButton("সব প্রোফাইলে বসাও ✅", (d, w) -> {
                int c = GlobalBulkApplyEngine.applyStartUrlToAll(this, et.getText().toString().trim()); reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইলে URL সেট হয়েছে!", Toast.LENGTH_LONG).show();
            }).setNegativeButton("বাতিল", null).show();
        }));

        contentContainer.addView(actionCard("🛡️ গ্লোবাল স্টিলথ মোড (" + (DevConfigStore.isFullStealthMask(this) ? "Full GPU/FP Mask ON" : "X-Safe Mode") + ")", "১ ক্লিকে সব প্রোফাইলে Native-Cloaked Full Stealth বা X-Safe চালু করো", "#8B5CF6", v -> {
            new AlertDialog.Builder(this).setTitle("🛡️ গ্লোবাল স্টিলথ (সব প্রোফাইল)").setItems(new String[]{
                "🎭 Full 12-Vector GPU & FP Masking (PixelScan Ready)",
                "🟢 X-Safe Mode (টুইটার Arkose সাইনআপ সেফটি)"
            }, (d, w) -> {
                int c = GlobalBulkApplyEngine.applyStealthModeToAll(this, w == 0);
                rebuildShellAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইলে স্টিলথ সেট হয়েছে!", Toast.LENGTH_LONG).show();
            }).show();
        }));

        contentContainer.addView(actionCard("🎭 সব প্রোফাইলে ফ্রেশ রিয়েল ডিভাইস ও Chrome UA বসাও", "কোনো ফেক UA ছাড়াই ১৯০+ আসল অ্যান্ড্রয়েড ডিভাইস ও GPU রোটেশন", "#F59E0B", v -> {
            int c = GlobalBulkApplyEngine.rotateRealFingerprintsForAll(this);
            reloadProfilesAndRefresh(); Toast.makeText(this, "🎭 " + c + "টি প্রোফাইলে নতুন রিয়েল ডিভাইস ফিঙ্গারপ্রিন্ট সেট ✅", Toast.LENGTH_LONG).show();
        }));

        contentContainer.addView(actionCard("🔄 সর্বোচ্চ খোলা প্রোফাইল লিমিট (" + ActiveSessionRegistry.getMaxOpenLimit(this) + "টি)", "একসাথে কতগুলো প্রোফাইল চালু রাখবে সেট করো (১ থেকে ২০টি)", "#0EA5E9", v -> {
            final EditText et = mkEdit("সর্বোচ্চ লিমিট (যেমন: 10)", String.valueOf(ActiveSessionRegistry.getMaxOpenLimit(this))); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("🔄 ম্যাক্স মাল্টি-প্রোফাইল লিমিট").setView(et).setPositiveButton("সেভ ✅", (d, w) -> {
                try { ActiveSessionRegistry.setMaxOpenLimit(this, Integer.parseInt(et.getText().toString().trim())); renderActiveTab(); Toast.makeText(this, "✅ লিমিট সেভ হয়েছে!", Toast.LENGTH_SHORT).show(); } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        }));

        contentContainer.addView(actionCard("🎛️ সব প্রোফাইলে ফ্লোটিং ডক / ডেস্কটপ মোড কন্ট্রোল", "এক ক্লিকে সব প্রোফাইলে ডক ON/OFF বা মোবাইল/ডেস্কটপ UA সেট করো", "#EC4899", v -> {
            new AlertDialog.Builder(this).setTitle("🎛️ গ্লোবাল কন্ট্রোল").setItems(new String[]{
                "🟢 সব প্রোফাইলে ফ্লোটিং ডক ON", "⚫ সব প্রোফাইলে ফ্লোটিং ডক OFF",
                "📱 সব প্রোফাইলে মোবাইল UA", "🖥️ সব প্রোফাইলে ডেস্কটপ UA",
                "🧹 সব প্রোফাইলের পুরনো প্রক্সি মুছে Direct VPN করো"
            }, (d, w) -> {
                int c = (w == 0) ? GlobalBulkApplyEngine.applyDockToAll(this, true)
                      : (w == 1) ? GlobalBulkApplyEngine.applyDockToAll(this, false)
                      : (w == 2) ? GlobalBulkApplyEngine.applyDesktopModeToAll(this, false)
                      : (w == 3) ? GlobalBulkApplyEngine.applyDesktopModeToAll(this, true)
                      : GlobalBulkApplyEngine.clearAllProxiesDirectVpn(this);
                reloadProfilesAndRefresh(); Toast.makeText(this, "✅ " + c + "টি প্রোফাইল আপডেট হয়েছে!", Toast.LENGTH_LONG).show();
            }).show();
        }));

        TextView h2 = new TextView(this);
        h2.setText("📡 VPN ও SIM IP রোটেশন কন্ট্রোল (কোনো ভুয়া ফ্রি প্রক্সি নেই!)");
        h2.setTextColor(Color.parseColor("#10B981")); h2.setTextSize(12.2f); h2.setTypeface(null, Typeface.BOLD);
        h2.setPadding(dp(2), dp(10), dp(2), dp(8));
        contentContainer.addView(h2);

        contentContainer.addView(actionCard("📡 লাইভ VPN / SIM IP Diff চেকার", "বর্তমান IP, ISP, দেশ ও আগের IP বদলালো কি না ইনস্ট্যান্ট যাচাই করো", "#10B981", v -> runIpCheck("")));
        contentContainer.addView(actionCard("✈️ Airplane Mode শর্টকাট (নতুন SIM IP)", "দ্রুত ফ্লাইট মোড ON/OFF দিয়ে ফ্রেশ বাংলাদেশি মোবাইল ডাটা IP নাও", "#F59E0B", v -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} }));
        contentContainer.addView(actionCard("📜 শেষ ৩০টি VPN / SIM IP হিস্ট্রি লগ", "কোন সময়ে কোন IP ব্যবহার করেছো তার সম্পূর্ণ রেকর্ড", "#38BDF8", v -> new AlertDialog.Builder(this).setTitle("📡 IP হিস্ট্রি").setMessage(IdentityGenerator.getIpHistoryText(this)).setPositiveButton("ঠিক আছে", null).show()));
    }

    private void runIpCheck(final String px) {
        Toast.makeText(this, "📡 লাইভ IP ও স্পিড চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final JSONObject r = IdentityGenerator.fetchIpDetails(px);
            handler.post(() -> {
                if (!r.optBoolean("ok")) { new AlertDialog.Builder(this).setTitle("🔴 কানেক্ট হয়নি").setMessage(r.optString("err")).setPositiveButton("ঠিক আছে", null).show(); return; }
                String ip = r.optString("ip"), prev = sp.getString("last_ip", ""), diff = "";
                IdentityGenerator.logIpHistory(this, ip, r.optString("isp"), r.optString("city"));
                if (px.isEmpty()) {
                    diff = prev.isEmpty() ? "\n🆕 প্রথম IP সেভ হয়েছে!" : (prev.equals(ip) ? "\n⚠️ IP বদলায়নি! VPN রিকানেক্ট বা Airplane Mode ON/OFF দাও!" : "\n✅ নতুন ফ্রেশ IP পেয়েছো (" + prev + " → " + ip + ")");
                    sp.edit().putString("last_ip", ip).apply();
                }
                new AlertDialog.Builder(this).setTitle("📡 লাইভ IP রিপোর্ট").setMessage("🟢 " + r.optLong("ms") + "ms\nIP: " + ip + "\nলোকেশন: " + r.optString("city") + ", " + r.optString("country") + "\nISP: " + r.optString("isp") + "\nTimezone: " + r.optString("tz") + diff)
                    .setPositiveButton("📋 কপি IP", (d, w) -> copyClip("IP", ip)).setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    private void launchProfile(int idx) {
        try {
            JSONObject p = profiles.getJSONObject(idx);
            int slot = ActiveSessionRegistry.allocateOrGetSlot(this, p);
            if (slot < 1) {
                Toast.makeText(this, "⚠️ সর্বোচ্চ " + ActiveSessionRegistry.getMaxOpenLimit(this) + "টি আলাদা অ্যাপ চালু আছে—আগে একটি ⏹ বন্ধ করো!", Toast.LENGTH_LONG).show();
                return;
            }
            Class<?> slotCls = ActiveSessionRegistry.getActivityClassForSlot(slot);
            Intent in = new Intent(this, slotCls);
            in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            in.putExtra("profile_idx", idx);
            in.putExtra("profile_json", p.toString());
            startActivity(in);
        } catch (Exception e) { ProfileStore.logBug(this, "OPEN_ERR", e.toString()); }
    }

    private void openRawJsonEditor(final int idx) {
        try {
            final JSONObject p = profiles.getJSONObject(idx); final EditText et = new EditText(this); et.setText(p.toString(2)); et.setTextSize(11f); et.setMinLines(10);
            new AlertDialog.Builder(this).setTitle("💻 Raw JSON: " + p.optString("name")).setView(et)
                .setPositiveButton("সেভ JSON ✅", (d, w) -> {
                    try { profiles.put(idx, new JSONObject(et.getText().toString().trim())); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); Toast.makeText(this, "💻 Raw JSON সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show(); }
                    catch (Exception e) { Toast.makeText(this, "Invalid JSON: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
                }).setNegativeButton("বাতিল", null).show();
        } catch (Exception ignored) {}
    }

    private LinearLayout gridRow(View c1, View c2) {
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(9)); r.setLayoutParams(lp);
        r.addView(c1); r.addView(c2); return r;
    }

    private LinearLayout gridCard(String icon, String title, String sub, String accent, String topBg, View.OnClickListener click) {
        int palIdx = actionCardCounter++;
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(UiTheme3D.make3DNeonCard(this, palIdx, 16, neonGlowDrawables));
        if (Build.VERSION.SDK_INT >= 21) c.setElevation(dp(6));
        c.setPadding(dp(13), dp(13), dp(13), dp(13));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(4), 0, dp(4), 0); c.setLayoutParams(lp);
        TextView tIc = new TextView(this); tIc.setText(icon); tIc.setTextSize(24f);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE);
        t1.setTextSize(13f); t1.setTypeface(UiTheme3D.FONT_TITLE); t1.setPadding(0, dp(6), 0, dp(2));
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#E2E8F0")); t2.setTextSize(10.2f); t2.setTypeface(UiTheme3D.FONT_BODY);
        c.addView(tIc); c.addView(t1); c.addView(t2);
        c.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return c;
    }

    // 🛠️ TAB 2: MODERN 2-COLUMN DEVELOPER STUDIO GRID
    private void renderDevStealthTab() {
        contentContainer.addView(gridRow(
            gridCard("🤖", "AI Studio (১২+)", "আলাদা :ai_studio লগইন", "#38BDF8", "#12263A", v -> startActivity(new Intent(this, AiWebActivity.class))),
            gridCard("🎨", "থিম ও জুম", "৬ থিম, 85% জুম, ডান্স", "#F59E0B", "#2B1E0F", v -> MainDevAndSuperKitHelper.showVisualDevStudio(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("🛡️", "স্টিলথ রুম", "Clean / 12-Vector", "#A855F7", "#221638", v -> MainDevAndSuperKitHelper.showMasterStealthDialog(this)),
            gridCard("🧠", "অফলাইন AI", LocalAiEngine.getTemplateCount(this) + "+ স্পিনট্যাক্স", "#10B981", "#0F2922", v -> MainDevAndSuperKitHelper.showOfflineAiPlayground(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("🔖", "Bookmarklets", "এডিট / রিঅর্ডার / অ্যাড", "#EC4899", "#2E1529", v -> MainDevAndSuperKitHelper.showBookmarkletsManager(this)),
            gridCard("📜", "Global Scripts", "অটো-JS ও ScriptPacks", "#06B6D4", "#0E2833", v -> MainDevAndSuperKitHelper.showGlobalScriptsManager(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("🔑", "AI API Keys", "Gemini/OpenAI/Groq", "#8B5CF6", "#1F1638", v -> MainDevAndSuperKitHelper.showAiApiSettings(this)),
            gridCard("💻", "Master JSON", "সরাসরি কনফিগ এডিট", "#F43F5E", "#2D121D", v -> MainDevAndSuperKitHelper.showGlobalConfigJsonEditor(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("🤲", "বারাকাহ HUD", "টার্গেট ও কাস্টম কোটস", "#10B981", "#0F2922", v -> MainDevAndSuperKitHelper.showQuotesAndGoalEditor(this)),
            gridCard("📂", "Hot-Patch", "পাথ ও hotpatch_v3.js", "#38BDF8", "#12263A", v -> MainDevAndSuperKitHelper.showHotPatchAndPathsDialog(this))
        ));
        contentContainer.addView(actionCard("☁️ Firebase ক্লাউড সিঙ্ক ও ফুল ZIP ব্যাকআপ", "ক্লাউড আপলোড/রিস্টোর ও লোকাল ZIP ব্যাকআপ", "#6366F1", v -> MainDevAndSuperKitHelper.showCloudBackupMenu(this)));
    }

    // 🧰 TAB 3: MODERN 2-COLUMN SUPERKIT GRID
    private void renderSuperKitTab() {
        contentContainer.addView(gridRow(
            gridCard("📧", "Temp Mail", "অটো-OTP ইনবক্স চেক", "#10B981", "#0F2922", v -> MainDevAndSuperKitHelper.showTempMailTool(this)),
            gridCard("🔗", "Shortener", "৫-API সিঙ্গেল ও বাল্ক", "#F59E0B", "#2B1E0F", v -> MainDevAndSuperKitHelper.showLinkShortenerTool(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("🔎", "Redirect চেক", "৮-হপ অফার ট্রেসার", "#06B6D4", "#0E2833", v -> MainDevAndSuperKitHelper.showRedirectTesterTool(this)),
            gridCard("☁️", "Temp Upload", "হোস্ট সিলেক্ট / সব সাইট", "#38BDF8", "#12263A", v -> showTempUploadHostSelector())
        ));
        contentContainer.addView(gridRow(
            gridCard("🧮", "অফলাইন কিট", "UTM/Base64/BDT/Clock", "#A855F7", "#221638", v -> MainDevAndSuperKitHelper.showOfflineUtilitiesMenu(this)),
            gridCard("🏥", "App Hospital", "১৫-পয়েন্ট অটো-হিল", "#F43F5E", "#2D121D", v -> MainDevAndSuperKitHelper.showAppHospitalDialog(this))
        ));
        contentContainer.addView(gridRow(
            gridCard("📥", "বাল্ক ইমপোর্ট", "১০০০+ টোকেন/আইডি", "#8B5CF6", "#1F1638", v -> showBulkImport()),
            gridCard("🔍", "লাইভ/CSV", "একুরেট চেক ও এক্সপোর্ট", "#10B981", "#0F2922", v -> showCheckAndExportMenu())
        ));
        contentContainer.addView(actionCard("🗑️ ডিপ ট্র্যাশ হাব (" + trash.length() + "টি • ১০ সাব-টুল)", "সিঙ্গেল/অল রিস্টোর, ফ্রেশ UA রিস্টোর, টোকেন/CSV/JSON এক্সপোর্ট ও ক্লিনআপ", "#64748B", v -> MainBulkAndTrashHelper.showDeepTrashHub(this)));
    }

    private LinearLayout actionCard(String title, String sub, String glowHex, View.OnClickListener click) {
        int palIdx = actionCardCounter++;
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(UiTheme3D.make3DNeonCard(this, palIdx, DevConfigStore.getCardRadius(this), neonGlowDrawables));
        if (Build.VERSION.SDK_INT >= 21) c.setElevation(dp(6)); c.setPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, 0, dp(10)); c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(13.6f * DevConfigStore.getFontScale(this)); t1.setTypeface(UiTheme3D.FONT_TITLE);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#E2E8F0")); t2.setTextSize(11.2f * DevConfigStore.getFontScale(this)); t2.setTypeface(UiTheme3D.FONT_BODY); t2.setPadding(0, dp(4), 0, 0);
        c.addView(t1); c.addView(t2); c.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return c;
    }

    private void showCheckAndExportMenu() {
        new AlertDialog.Builder(this).setTitle("🔍 চেক, অডিট ও এক্সপোর্ট").setItems(new String[]{
            "🔍 একুরেট X লাইভ/ডেড চেক (সব প্রোফাইল)",
            "🕵️ ডুপ্লিকেট ইউজারনেম ও টোকেন চেক",
            "📄 সব প্রোফাইল Google Sheets CSV এক্সপোর্ট"
        }, (d, w) -> {
            if (w == 0) run4ApiXChecker(null);
            else if (w == 1) new AlertDialog.Builder(this).setTitle("🕵️ ডুপ্লিকেট অডিট").setMessage(ProfileStore.scanDuplicatesReport(this)).setPositiveButton("ঠিক আছে", null).show();
            else {
                try { List<JSONObject> l = new ArrayList<>(); for (int i = 0; i < profiles.length(); i++) l.add(profiles.getJSONObject(i)); File f = ProfileStore.exportProfilesCsv(this, l); Toast.makeText(this, "📄 CSV: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show(); }
                catch (Exception e) { Toast.makeText(this, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            }
        }).show();
    }

    private void showProfileMenu(final int idx) {
        final JSONObject p = profiles.optJSONObject(idx); if (p == null) return;
        String[] opts = {
            "▶ ওপেন করো (Launch)", "📋 কুকি ও অ্যাকাউন্ট ভল্ট", "💻 Raw JSON ইনস্পেক্টর",
            "🎭 GoLogin ডিভাইস প্রিসেট বাছাই", "📌 পিন / আনপিন", "⬆️ ওপরে নাও", "⬇️ নিচে নাও",
            "📋 প্রোফাইল ক্লোন করো", "🎲 ফ্রেশ রিয়েল Chrome UA", "🔍 একুরেট লাইভ/ডেড চেক",
            "🛠️ এডিট প্রোফাইল", "🔥 Ban Comeback (+150 XP)", "🗑️ ট্র্যাশে পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle(p.optString("name")).setItems(opts, (d, w) -> {
            if (w == 0) launchProfile(idx);
            else if (w == 1) showVault(idx);
            else if (w == 2) openRawJsonEditor(idx);
            else if (w == 3) showDevicePresetPicker(idx);
            else if (w == 4) { try { p.put("pinned", !p.optBoolean("pinned", false)); profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); } catch (Exception ignored) {} }
            else if (w == 5 && idx > 0) swapProfiles(idx, idx - 1);
            else if (w == 6 && idx < profiles.length() - 1) swapProfiles(idx, idx + 1);
            else if (w == 7) { try { JSONObject cl = new JSONObject(p.toString()); cl.put("id", "B30_" + System.currentTimeMillis() + "_" + new Random().nextInt(99999)); cl.put("name", p.optString("name") + " (Copy)"); profiles.put(cl); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); } catch (Exception ignored) {} }
            else if (w == 8) { try { p.put("ua", FingerprintDatabase.pickRandomMobileUA(this)); profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); Toast.makeText(this, "🎭 ফ্রেশ UA সেট হয়েছে ✅", Toast.LENGTH_SHORT).show(); } catch (Exception ignored) {} }
            else if (w == 9) run4ApiXChecker(Collections.singleton(p.optString("id")));
            else if (w == 10) showEditor(idx);
            else if (w == 11) { Toast.makeText(this, BarakahHudEngine.triggerBanComeback(this), Toast.LENGTH_LONG).show(); renderActiveTab(); }
            else if (w == 12) { ActiveSessionRegistry.markStopped(this, p.optString("id")); trash.put(p); profiles.remove(idx); ProfileStore.saveTrash(this, trash); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); }
        }).show();
    }

    private void showDevicePresetPicker(final int idx) {
        final String[] names = FingerprintDatabase.getDevicePresetNames(this);
        new AlertDialog.Builder(this).setTitle("🎭 GoLogin ডিভাইস প্রিসেট বাছাই").setItems(names, (d, w) -> {
            try {
                JSONObject p = profiles.getJSONObject(idx);
                int preset = w - 1;
                p.put("fp_preset", preset);
                if (preset >= 0) {
                    JSONObject dev = FingerprintDatabase.pickDeviceForProfile(this, p.optString("id"), preset);
                    p.put("ua", dev.optString("ua", FingerprintDatabase.pickRandomMobileUA(this)));
                }
                profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab();
                Toast.makeText(this, "🎭 ডিভাইস সেট: " + names[w], Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {}
        }).show();
    }

    private void swapProfiles(int a, int b) { try { JSONObject tmp = profiles.getJSONObject(a); profiles.put(a, profiles.getJSONObject(b)); profiles.put(b, tmp); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); } catch (Exception ignored) {} }

    private void showVault(final int idx) {
        try {
            final JSONObject p = profiles.getJSONObject(idx);
            String tok = p.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(p.optString("cookies_header")));
            final String fmt = tok.isEmpty() ? "" : ("auth_token=" + tok + ";");
            ScrollView sv = new ScrollView(this);
            LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
            final EditText eSmart = mkEdit("⚡ কুইক পেস্ট: user.pass.authtoken বা শুধু authtoken", "");
            final EditText eUser = mkEdit("👤 @Username (খালি রাখলে অটো ফেচ হবে!)", p.optString("x_user", ""));
            final EditText eEmail = mkEdit("📧 Email", p.optString("x_email", ""));
            final EditText ePass = mkEdit("🔐 Password", p.optString("x_pass", ""));
            final EditText eDob = mkEdit("📅 DOB", p.optString("dob", ""));
            final EditText et = mkEdit("🔑 শুধু authtoken পেস্ট করলেও চলবে!", fmt.isEmpty() ? p.optString("cookies_header") : fmt); et.setMinLines(3);
            lay.addView(eSmart); lay.addView(eUser); lay.addView(eEmail); lay.addView(ePass); lay.addView(eDob); lay.addView(et);
            sv.addView(lay);
            new AlertDialog.Builder(this).setTitle("✏️ স্মার্ট ভল্ট: " + p.optString("name")).setView(sv)
                .setPositiveButton("সেভ ও ইনস্ট্যান্ট চেক 🔍", (d, w) -> {
                    try {
                        String smartRaw = eSmart.getText().toString().trim();
                        if (!smartRaw.isEmpty()) {
                            CredentialSmartParser.applyToProfile(p, CredentialSmartParser.parseLine(smartRaw));
                        } else {
                            p.put("x_user", eUser.getText().toString().trim().replace("@", ""));
                            p.put("x_email", eEmail.getText().toString().trim());
                            p.put("x_pass", ePass.getText().toString().trim());
                            p.put("dob", eDob.getText().toString().trim());
                            String rawTok = et.getText().toString().trim();
                            if (!rawTok.isEmpty()) CredentialSmartParser.applyToProfile(p, CredentialSmartParser.parseLine(rawTok));
                        }
                        CookieVaultEngine.clearProfileVaultFile(this, p.optString("id"));
                        profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab();
                        // INSTANT PRE-LOGIN CHECK (Prevents opening suspended ID & burning fresh IP!)
                        run4ApiXChecker(Collections.singleton(p.optString("id")));
                    } catch (Exception ignored) {}
                })
                .setNeutralButton("📋 কপি Token", (d, w) -> copyClip("auth_token", fmt))
                .setNegativeButton("বন্ধ", null).show();
        } catch (Exception ignored) {}
    }

    private void showEditor(final int idx) {
        try {
            final JSONObject p = profiles.getJSONObject(idx);
            ScrollView sv = new ScrollView(this); LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
            final EditText eN = mkEdit("নাম", p.optString("name")), eF = mkEdit("ফোল্ডার", p.optString("folder")), eT = mkEdit("ট্যাগ", p.optString("tag"));
            final EditText eP = mkEdit("অপশনাল প্রাইভেট প্রক্সি (খালি = Direct VPN)", p.optString("proxy")), eU = mkEdit("স্টার্ট URL", p.optString("start_url", "https://x.com/"));
            final EditText eZ = mkEdit("কাস্টম জুম % (ডিফল্ট 85)", String.valueOf(p.optInt("zoom_pct", DevConfigStore.getDefaultZoomPct(this)))); eZ.setInputType(InputType.TYPE_CLASS_NUMBER);
            final EditText eNt = mkEdit("নোট / 2FA ব্যাকআপ", p.optString("note"));
            lay.addView(eN); lay.addView(eF); lay.addView(eT); lay.addView(eP); lay.addView(eU); lay.addView(eZ); lay.addView(eNt); sv.addView(lay);
            new AlertDialog.Builder(this).setTitle("🛠️ এডিট প্রোফাইল").setView(sv).setPositiveButton("সেভ করো ✅", (d, w) -> {
                try {
                    p.put("name", eN.getText().toString().trim()); p.put("folder", eF.getText().toString().trim()); p.put("tag", eT.getText().toString().trim());
                    p.put("proxy", eP.getText().toString().trim()); p.put("start_url", eU.getText().toString().trim()); p.put("note", eNt.getText().toString().trim());
                    try { p.put("zoom_pct", Math.max(50, Math.min(130, Integer.parseInt(eZ.getText().toString().trim())))); } catch (Exception ignored) {}
                    ensureFolderExists(p.optString("folder"));
                    profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab();
                } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        } catch (Exception ignored) {}
    }

    private void showBulkImport() {
        final EditText et = new EditText(this); et.setHint("যে কোনো ফরম্যাট (প্রতি লাইনে ১টি):\n• username.password.authtoken\n• শুধু authtoken\n• user:pass:email:token"); et.setMinLines(6);
        new AlertDialog.Builder(this).setTitle("📥 স্মার্ট বাল্ক ইমপোর্ট (অটো-চেকসহ)").setView(et).setPositiveButton("ইমপোর্ট ও চেক 🔍", (d, w) -> {
            int added = 0, next = ProfileStore.getNextSerial(profiles, trash, "Twitter All Account");
            Set<String> newIds = new HashSet<>();
            for (String raw : et.getText().toString().trim().split("\n")) {
                String s = raw.trim(); if (s.isEmpty()) continue;
                try {
                    JSONObject o = ProfileStore.buildPresetProfile(this, next + added, "STANDARD", "Twitter All Account", "");
                    CredentialSmartParser.applyToProfile(o, CredentialSmartParser.parseLine(s));
                    profiles.put(o); newIds.add(o.optString("id")); added++;
                } catch (Exception ignored) {}
            }
            ProfileStore.saveProfiles(this, profiles); activeTab = 0; renderActiveTab();
            Toast.makeText(this, "✅ " + added + "টি ইমপোর্ট হয়েছে — ইনস্ট্যান্ট লাইভ/ডেড চেক শুরু!", Toast.LENGTH_LONG).show();
            if (!newIds.isEmpty()) run4ApiXChecker(newIds);
        }).setNegativeButton("বাতিল", null).show();
    }

    private void showQuickPowerMenu() {
        new AlertDialog.Builder(this).setTitle("⚡ কুইক পাওয়ার মেনু").setItems(new String[]{
            "⚡ প্রিসেট দিয়ে বাল্ক প্রোফাইল তৈরি",
            "⚙️ গ্লোবাল অল-প্রোফাইল অটো-সেটিংস",
            "☑️ ৩০+ সিলেক্টেড বাল্ক হাব",
            "🤖 আইসোলেটেড AI Studio (১২+ AI)",
            "🔍 একুরেট X লাইভ/ডেড চেক",
            "🏥 ১৫-পয়েন্ট App Hospital"
        }, (d, w) -> {
            if (w == 0) showBulkCreateDialog(10);
            else if (w == 1) { activeTab = 1; buildRootShell(); renderActiveTab(); }
            else if (w == 2) { selectMode = true; buildRootShell(); renderActiveTab(); }
            else if (w == 3) startActivity(new Intent(this, AiWebActivity.class));
            else if (w == 4) run4ApiXChecker(null);
            else MainDevAndSuperKitHelper.showAppHospitalDialog(this);
        }).show();
    }

    private void showCreateMenuDialog() {
        new AlertDialog.Builder(this).setTitle("➕ নতুন তৈরি করো").setItems(new String[]{
            "⚡ বাল্ক প্রোফাইল (কুইক প্রিসেট টেমপ্লেটসহ)",
            "➕ ১টি সিঙ্গেল প্রোফাইল",
            "📥 বাল্ক টোকেন / অ্যাকাউন্ট ইমপোর্ট"
        }, (d, w) -> {
            if (w == 0) showBulkCreateDialog(10);
            else if (w == 1) showBulkCreateDialog(1);
            else showBulkImport();
        }).show();
    }

    private void bulkCreateWithPreset(int count, String presetKey, String folder, String pText) {
        try {
            int next = ProfileStore.getNextSerial(profiles, trash, folder);
            String[] pl = pText.trim().isEmpty() ? new String[0] : pText.trim().split("\n");
            for (int i = 0; i < count; i++) {
                String px = pl.length > 0 ? pl[i % pl.length].trim() : "";
                profiles.put(ProfileStore.buildPresetProfile(this, next + i, presetKey, folder, px));
            }
            ProfileStore.saveProfiles(this, profiles);
        } catch (Exception ignored) {}
    }

    private void showBulkCreateDialog(int def) {
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(12), dp(14), dp(12));
        final EditText etC = mkEdit("কতগুলো বানাবে? (কোনো লিমিট নেই)", String.valueOf(def)); etC.setInputType(InputType.TYPE_CLASS_NUMBER);

        final Spinner spPre = new Spinner(this);
        final String[] preKeys = {"STANDARD", "X_CARD", "X_WARM", "MEDIA_HUNT", "TEMP_SIGNUP", "FB_TRAFFIC"};
        spPre.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{
            "⚡ স্ট্যান্ডার্ড X প্রোফাইল", "🎬 X Video Card Poster (ads.x.com)", "👀 X Growth Warmup (x.com/home)",
            "📥 Media Hunter (x.com/explore)", "📧 Temp Mail Signup (signup flow)", "📘 Facebook Traffic (m.facebook.com)"
        }));

        final Spinner spF = new Spinner(this); final List<String> opts = new ArrayList<>();
        for (String f : folders) if (!"All Profiles".equals(f)) opts.add(f);
        if (opts.isEmpty()) opts.add("Twitter All Account");
        spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opts));

        lay.addView(etC); lay.addView(spPre); lay.addView(spF);

        new AlertDialog.Builder(this).setTitle("⚡ কুইক প্রিসেট প্রোফাইল তৈরি").setView(lay).setPositiveButton("তৈরি করো 🚀", (d, w) -> {
            int c = def; try { c = Math.max(1, Integer.parseInt(etC.getText().toString().trim())); } catch (Exception ignored) {}
            bulkCreateWithPreset(c, preKeys[spPre.getSelectedItemPosition()], opts.get(spF.getSelectedItemPosition()), "");
            activeTab = 0; renderActiveTab();
            Toast.makeText(this, "⚡ " + c + "টি প্রোফাইল তৈরি হয়েছে ✅", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("বাতিল", null).show();
    }

    public void run4ApiXChecker(final Set<String> onlyIds) {
        Toast.makeText(this, "🔍 একুরেট JSON API দিয়ে X অ্যাকাউন্ট চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int chk = 0, lv = 0, dd = 0;
            for (int i = 0; i < profiles.length(); i++) {
                try {
                    JSONObject p = profiles.getJSONObject(i);
                    if (onlyIds != null && !onlyIds.contains(p.optString("id"))) continue;
                    String u = p.optString("x_user", "").trim();
                    String tok = p.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(p.optString("cookies_header"))).trim();
                    if (u.isEmpty() && tok.isEmpty()) continue;
                    chk++;
                    IdentityGenerator.CheckResult cr = IdentityGenerator.checkByAuthTokenOrUser(tok, u);
                    p.put("x_status", cr.status);
                    if (!cr.username.isEmpty()) p.put("x_user", cr.username);
                    if ("LIVE".equals(cr.status)) lv++; else if ("SUSPENDED".equals(cr.status) || "DEAD".equals(cr.status)) dd++;
                    profiles.put(i, p);
                } catch (Exception ignored) {}
            }
            ProfileStore.saveProfiles(this, profiles);
            final int fc = chk, fl = lv, fd = dd;
            handler.post(() -> { renderActiveTab(); Toast.makeText(this, "চেক: " + fc + " | ✅ LIVE: " + fl + " | 🔴 DEAD: " + fd, Toast.LENGTH_LONG).show(); });
        }).start();
    }

    private void showAddFolderDialog() {
        final EditText et = mkEdit("নতুন ফোল্ডারের নাম", "");
        new AlertDialog.Builder(this).setTitle("📁 নতুন ফোল্ডার").setView(et).setPositiveButton("যোগ করো", (d, w) -> {
            String n = et.getText().toString().trim();
            if (!n.isEmpty() && !folders.contains(n)) { folders.add(n); saveFolders(); currentFolder = n; renderActiveTab(); }
        }).setNegativeButton("বাতিল", null).show();
    }

    public void requestBatteryIgnore() {
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                    Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    i.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                }
            } catch (Exception ignored) {}
        }
    }


    private void showTempUploadHostSelector() {
        final String[] keys = {"ALL", "LITTERBOX", "CATBOX", "0X0", "TMPFILES"};
        String[] labels = {
            "⚡ সব ৪টি সাইটে একসাথে আপলোড (Multi-Mirror!)",
            "📦 Litterbox.catbox.moe (24h Fast)",
            "🐱 Catbox.moe (Permanent)",
            "🌐 0x0.st (Direct Fast)",
            "☁️ TmpFiles.org (Direct Link)"
        };
        new AlertDialog.Builder(this).setTitle("☁️ কোন সাইটে আপলোড করবে সিলেক্ট করো")
            .setItems(labels, (d, w) -> {
                pendingUploadHost = keys[w];
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(i, REQ_TEMP_UPLOAD);
            }).setNegativeButton("বাতিল", null).show();
    }

    private EditText mkEdit(String h, String v) { EditText e = new EditText(this); e.setHint(h); e.setText(v); e.setTextSize(12.5f); return e; }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_RESTORE_ZIP && res == RESULT_OK && data != null && data.getData() != null) {
            try { ProfileStore.restoreFullZip(this, getContentResolver().openInputStream(data.getData())); reloadProfilesAndRefresh(); Toast.makeText(this, "🗜️ ZIP রিস্টোর সফল ✅", Toast.LENGTH_SHORT).show(); }
            catch (Exception e) { Toast.makeText(this, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
        } else if (req == REQ_TEMP_UPLOAD && res == RESULT_OK && data != null && data.getData() != null) {
            final Uri u = data.getData(); String fn = "upload_" + System.currentTimeMillis() + ".bin";
            try { Cursor c = getContentResolver().query(u, null, null, null, null); if (c != null) { if (c.moveToFirst()) { int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0 && c.getString(i) != null) fn = c.getString(i); } c.close(); } } catch (Exception ignored) {}
            final String fName = fn; Toast.makeText(this, "☁️ আপলোড হচ্ছে: " + fName + "...", Toast.LENGTH_LONG).show();
            new Thread(() -> {
                final String url = AllInOneTools.uploadTempFileToHost(this, u, fName, pendingUploadHost);
                handler.post(() -> { if (url.startsWith("http")) copyClip("Direct File Link", url); new AlertDialog.Builder(this).setTitle("☁️ টেম্প আপলোড লিংক").setMessage(url).setPositiveButton("ঠিক আছে", null).show(); });
            }).start();
        }
    }
}

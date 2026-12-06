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
    private JSONArray profiles = new JSONArray(), proxies = new JSONArray(), trash = new JSONArray();
    private List<String> folders = new ArrayList<>();
    private Set<String> selectedIds = new HashSet<>();

    private String currentFolder = "All Profiles", searchQ = "", statusFilter = "ALL";
    private boolean selectMode = false;
    private int activeTab = 0, quoteIdx = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private static final int REQ_RESTORE_ZIP = 401, REQ_TEMP_UPLOAD = 402;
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
                v.animate().scaleX(0.92f).scaleY(0.92f).rotation(-1.2f).setDuration(60).withEndAction(() ->
                    v.animate().scaleX(1.03f).scaleY(1.03f).rotation(1.2f).setDuration(70).withEndAction(() ->
                        v.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(65).start()
                    ).start()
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
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ Color.parseColor(tH), Color.parseColor(bH) });
        g.setCornerRadius(dp(rad));
        if (strk != null) g.setStroke(dp(1), Color.parseColor(strk));
        if (Build.VERSION.SDK_INT >= 21) return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#55FFFFFF")), g, null);
        return g;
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
        proxies = ProfileStore.loadProxies(this);
        trash = ProfileStore.loadTrash(this);
        if (profiles.length() == 0) bulkCreateWithPreset(3, "STANDARD", "Twitter All Account", "");
        renderActiveTab();
    }

    private void askEssentialPerms() {
        if (Build.VERSION.SDK_INT >= 23) {
            List<String> req = new ArrayList<>(); req.add("android.permission.CAMERA"); req.add("android.permission.RECORD_AUDIO");
            if (Build.VERSION.SDK_INT >= 33) { req.add("android.permission.READ_MEDIA_IMAGES"); req.add("android.permission.READ_MEDIA_VIDEO"); }
            else { req.add("android.permission.WRITE_EXTERNAL_STORAGE"); req.add("android.permission.READ_EXTERNAL_STORAGE"); }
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

        LinearLayout topBar = new LinearLayout(this); topBar.setOrientation(LinearLayout.HORIZONTAL); topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor(DevConfigStore.bgBar(this))); topBar.setPadding(dp(11), dp(9), dp(11), dp(9));
        if (Build.VERSION.SDK_INT >= 21) topBar.setElevation(dp(6));

        TextView badge = new TextView(this); badge.setText("⚡"); badge.setTextSize(18); badge.setGravity(Gravity.CENTER);
        badge.setBackground(btn3DBox("#00E676", "#059669", "#FACC15", 13));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(36), dp(36)); blp.setMargins(0, 0, dp(8), 0); badge.setLayoutParams(blp);

        TextView title = new TextView(this); title.setText("ANTI BRSR 3.0"); title.setSingleLine(true);
        title.setTextColor(Color.parseColor("#FACC15")); title.setTextSize(13.0f * DevConfigStore.getFontScale(this)); title.setTypeface(null, Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button bAi = new Button(this); bAi.setText("🤖 AI"); bAi.setTextColor(Color.WHITE); bAi.setTextSize(10.8f); bAi.setAllCaps(false); bAi.setTypeface(null, Typeface.BOLD);
        bAi.setMinHeight(0); bAi.setMinimumHeight(0); bAi.setPadding(dp(9), dp(7), dp(9), dp(7)); bAi.setBackground(btn3DBox("#0284C7", "#0369A1", "#38BDF8", 14));
        bAi.setOnClickListener(v -> { feedback(v); startActivity(new Intent(this, AiWebActivity.class)); });

        Button bSel = new Button(this); bSel.setText(selectMode ? "✕" : "☑️ বাল্ক"); bSel.setTextColor(Color.WHITE); bSel.setTextSize(10.8f); bSel.setAllCaps(false); bSel.setTypeface(null, Typeface.BOLD);
        bSel.setMinHeight(0); bSel.setMinimumHeight(0); bSel.setPadding(dp(9), dp(7), dp(9), dp(7));
        bSel.setBackground(selectMode ? btn3DBox("#F43F5E", "#BE123C", null, 14) : btn3DBox("#14532D", "#0A2B18", "#00E676", 14));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); slp.setMargins(dp(5), 0, 0, 0); bSel.setLayoutParams(slp);
        bSel.setOnClickListener(v -> { feedback(v); selectMode = !selectMode; if (!selectMode) selectedIds.clear(); buildRootShell(); renderActiveTab(); });

        Button bHosp = new Button(this); bHosp.setText("🏥"); bHosp.setTextSize(13.0f); bHosp.setMinHeight(0); bHosp.setMinimumHeight(0); bHosp.setPadding(dp(8), dp(6), dp(8), dp(6));
        bHosp.setBackground(btn3DBox("#E11D48", "#9F1239", "#FDA4AF", 14));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); hlp.setMargins(dp(5), 0, 0, 0); bHosp.setLayoutParams(hlp);
        bHosp.setOnClickListener(v -> { feedback(v); MainDevAndSuperKitHelper.showAppHospitalDialog(this); });

        topBar.addView(badge); topBar.addView(title); topBar.addView(bAi); topBar.addView(bSel); topBar.addView(bHosp);

        bulkBar = new LinearLayout(this); bulkBar.setOrientation(LinearLayout.HORIZONTAL); bulkBar.setGravity(Gravity.CENTER_VERTICAL);
        bulkBar.setBackgroundColor(Color.parseColor("#14532D")); bulkBar.setPadding(dp(10), dp(8), dp(10), dp(8));
        bulkBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        Button bSmartSel = miniBtn("☑️ সিলেক্ট", "#0284C7", "#0369A1", v -> MainBulkAndTrashHelper.showSmartSelectionMenu(this));
        Button bNone = miniBtn("✕ ক্লিয়ার", "#475569", "#334155", v -> { selectedIds.clear(); renderActiveTab(); });
        Button bEditBulk = miniBtn("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")", "#FACC15", "#CA8A04", v -> MainBulkAndTrashHelper.showCategorizedBulkHub(this));
        bEditBulk.setTextColor(Color.BLACK); bEditBulk.setTag("BULK_BTN");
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
        contentContainer = new LinearLayout(this); contentContainer.setOrientation(LinearLayout.VERTICAL); contentContainer.setPadding(dp(11), dp(9), dp(11), dp(22));
        mainScroll.addView(contentContainer);

        bottomBar = new LinearLayout(this); bottomBar.setOrientation(LinearLayout.HORIZONTAL); bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setBackgroundColor(Color.parseColor(DevConfigStore.bgBar(this))); bottomBar.setPadding(dp(7), dp(7), dp(7), dp(9));
        if (Build.VERSION.SDK_INT >= 21) bottomBar.setElevation(dp(8));

        bottomBar.addView(navItem("📚\nপ্রোফাইল", 0));
        bottomBar.addView(navItem("🌐\nVPN/IP", 1));
        Button fabPlus = new Button(this); fabPlus.setText("+"); fabPlus.setTextColor(Color.BLACK); fabPlus.setTextSize(24); fabPlus.setTypeface(null, Typeface.BOLD);
        fabPlus.setMinHeight(0); fabPlus.setMinimumHeight(0); fabPlus.setBackground(btn3DBox("#34FA92", "#00C853", "#FACC15", 26));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(dp(50), dp(50)); flp.setMargins(dp(5), 0, dp(5), 0); fabPlus.setLayoutParams(flp);
        fabPlus.setOnClickListener(v -> { feedback(v); showCreateMenuDialog(); });
        bottomBar.addView(fabPlus);
        bottomBar.addView(navItem("🛠️\nডেভ", 2));
        bottomBar.addView(navItem("🧰\nসুপারকিট", 3));

        rootLayout.addView(topBar); rootLayout.addView(bulkBar); rootLayout.addView(mainScroll); rootLayout.addView(bottomBar);
        setContentView(rootLayout);
    }

    public Button miniBtn(String txt, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(this); b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(10.8f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(9), dp(6), dp(9), dp(6)); b.setBackground(btn3DBox(tH, bH, null, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); b.setLayoutParams(lp);
        b.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return b;
    }

    private LinearLayout navItem(String lbl, final int idx) {
        boolean act = (activeTab == idx);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER);
        box.setBackground(act ? btn3DBox("#14532D", "#0A2B18", "#FACC15", 13) : btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgBar(this), "#14532D", 13));
        box.setPadding(dp(4), dp(7), dp(4), dp(7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp.setMargins(dp(3), 0, dp(3), 0); box.setLayoutParams(lp);
        TextView tv = new TextView(this); tv.setText(lbl); tv.setGravity(Gravity.CENTER); tv.setTextSize(10.3f);
        tv.setTypeface(null, act ? Typeface.BOLD : Typeface.NORMAL); tv.setTextColor(Color.parseColor(act ? "#FACC15" : DevConfigStore.txtPrimary(this)));
        box.addView(tv); box.setOnClickListener(v -> { feedback(v); activeTab = idx; buildRootShell(); renderActiveTab(); }); return box;
    }

    private void renderActiveTab() {
        if (isFinishing() || isDestroyed()) return;
        Button bb = bulkBar.findViewWithTag("BULK_BTN"); if (bb != null) bb.setText("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")");
        contentContainer.removeAllViews();
        if (activeTab == 0) renderProfilesTab();
        else if (activeTab == 1) renderProxiesVpnTab();
        else if (activeTab == 2) renderDevStealthTab();
        else renderSuperKitTab();
    }

    private LinearLayout buildBarakahHud() {
        LinearLayout hud = new LinearLayout(this); hud.setOrientation(LinearLayout.VERTICAL);
        hud.setBackground(btn3DBox("#064E3B", "#051F1A", "#FACC15", DevConfigStore.getCardRadius(this)));
        if (Build.VERSION.SDK_INT >= 21) hud.setElevation(dp(8));
        hud.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); hlp.setMargins(0, 0, 0, dp(9)); hud.setLayoutParams(hlp);

        long earned = BarakahHudEngine.getBdtEarned(this), goal = BarakahHudEngine.getBdtGoal(this);
        int pct = (int) Math.min(100L, (earned * 100L) / Math.max(1L, goal));

        LinearLayout r1 = new LinearLayout(this); r1.setOrientation(LinearLayout.HORIZONTAL); r1.setGravity(Gravity.CENTER_VERTICAL);
        TextView tRank = new TextView(this);
        tRank.setText("🤲 " + BarakahHudEngine.getRankTitle(this) + " • ⚡ " + BarakahHudEngine.getXp(this) + " XP");
        tRank.setTextColor(Color.parseColor("#FACC15")); tRank.setTextSize(11.5f * DevConfigStore.getFontScale(this)); tRank.setTypeface(null, Typeface.BOLD);
        tRank.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button bSale = miniBtn("+৳ সেল 💰", "#34FA92", "#00C853", v -> showAddSaleDialog()); bSale.setTextColor(Color.BLACK);
        r1.addView(tRank); r1.addView(bSale); hud.addView(r1);

        TextView tQuote = new TextView(this);
        tQuote.setText(BarakahHudEngine.getQuote(this, quoteIdx));
        tQuote.setTextColor(Color.parseColor("#A7F3D0")); tQuote.setTextSize(10.6f); tQuote.setPadding(0, dp(4), 0, dp(3));
        tQuote.setOnClickListener(v -> { quoteIdx++; renderActiveTab(); }); hud.addView(tQuote);

        TextView tBdt = new TextView(this);
        tBdt.setText("💰 ৳" + earned + " / ৳" + goal + "+ (" + pct + "%) • 🔥 " + BarakahHudEngine.getCombo(this) + "x • 🔄 Comebacks: " + BarakahHudEngine.getComebacks(this));
        tBdt.setTextColor(Color.WHITE); tBdt.setTextSize(10.5f); tBdt.setPadding(0, dp(2), 0, dp(5)); hud.addView(tBdt);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); pb.setProgress(pct);
        pb.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8))); hud.addView(pb);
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
        if (DevConfigStore.isHudVisible(this)) contentContainer.addView(buildBarakahHud());

        if (DevConfigStore.isSafeMode(this)) {
            LinearLayout sm = new LinearLayout(this); sm.setBackground(btn3DBox("#78350F", "#451A03", "#FACC15", 11)); sm.setPadding(dp(11), dp(8), dp(11), dp(8));
            LinearLayout.LayoutParams smlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); smlp.setMargins(0, 0, 0, dp(8)); sm.setLayoutParams(smlp);
            TextView tv = new TextView(this); tv.setText("🛟 Safe Mode চালু আছে (Custom JS বন্ধ) — নরমাল করতে ট্যাপ করো"); tv.setTextColor(Color.parseColor("#FEF08A")); tv.setTextSize(11f); tv.setTypeface(null, Typeface.BOLD);
            sm.addView(tv); sm.setOnClickListener(v -> { sp.edit().putBoolean("dev_safe_mode", false).apply(); renderActiveTab(); Toast.makeText(this, "Normal Mode চালু হয়েছে ✅", Toast.LENGTH_SHORT).show(); });
            contentContainer.addView(sm);
        }

        if (!AppPaths.hasAllFilesAccess()) {
            LinearLayout perm = new LinearLayout(this); perm.setBackground(btn3DBox("#4C0519", "#240C15", "#F43F5E", 11)); perm.setPadding(dp(11), dp(8), dp(11), dp(8));
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); plp.setMargins(0, 0, 0, dp(8)); perm.setLayoutParams(plp);
            TextView tv = new TextView(this); tv.setText("📂 ব্যাকআপ ও hotpatch_v3.js সেভ করতে ট্যাপ করে All Files Access দাও!"); tv.setTextColor(Color.parseColor("#FDA4AF")); tv.setTextSize(11.2f); tv.setTypeface(null, Typeface.BOLD);
            perm.addView(tv); perm.setOnClickListener(v -> requestAllFilesPermission()); contentContainer.addView(perm);
        }

        // GoLogin-Style Active Running Profiles Bar (Max 10 concurrent, Zero duplicates!)
        int runCnt = ActiveSessionRegistry.count(), maxRun = ActiveSessionRegistry.getMaxOpenLimit(this);
        if (runCnt > 0) {
            LinearLayout rb = new LinearLayout(this); rb.setOrientation(LinearLayout.HORIZONTAL); rb.setGravity(Gravity.CENTER_VERTICAL);
            rb.setBackground(btn3DBox("#065F46", "#064E3B", "#00E676", 11)); rb.setPadding(dp(10), dp(7), dp(8), dp(7));
            LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rblp.setMargins(0, 0, 0, dp(8)); rb.setLayoutParams(rblp);
            TextView tvR = new TextView(this);
            tvR.setText("🟢 চালু প্রোফাইল: " + runCnt + " / " + maxRun + " (মাল্টি-প্রোফাইল অ্যাক্টিভ)");
            tvR.setTextColor(Color.parseColor("#A7F3D0")); tvR.setTextSize(11f); tvR.setTypeface(null, Typeface.BOLD);
            tvR.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button bStopAll = miniBtn("⏹️ সব বন্ধ", "#E11D48", "#9F1239", v -> { ActiveSessionRegistry.stopAll(this); renderActiveTab(); Toast.makeText(this, "⏹️ সব প্রোফাইল বন্ধ করা হয়েছে ✅", Toast.LENGTH_SHORT).show(); });
            rb.addView(tvR); rb.addView(bStopAll); contentContainer.addView(rb);
        }

        // Search + Compact Toggle + Power Bolt
        LinearLayout sRow = new LinearLayout(this); sRow.setOrientation(LinearLayout.HORIZONTAL); sRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); srlp.setMargins(0, 0, 0, dp(8)); sRow.setLayoutParams(srlp);

        EditText etS = new EditText(this); etS.setHint("সার্চ করো (@user, নাম, ট্যাগ, প্রক্সি)..."); etS.setText(searchQ);
        etS.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); etS.setHintTextColor(Color.parseColor("#94A3B8")); etS.setTextSize(12f); etS.setSingleLine(true);
        etS.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgBar(this), "#14532D", 12)); etS.setPadding(dp(11), dp(9), dp(11), dp(9));
        etS.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        etS.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { searchQ = s.toString().trim().toLowerCase(); renderCards(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        Button bView = new Button(this); bView.setText(DevConfigStore.isCompactCards(this) ? "⊞" : "☰"); bView.setTextColor(Color.WHITE); bView.setTextSize(15); bView.setMinHeight(0); bView.setMinimumHeight(0);
        bView.setBackground(btn3DBox("#14532D", "#0A2B18", "#00E676", 12));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(dp(40), dp(40)); vlp.setMargins(dp(5), 0, 0, 0); bView.setLayoutParams(vlp);
        bView.setOnClickListener(v -> { feedback(v); sp.edit().putBoolean("dev_compact_cards", !DevConfigStore.isCompactCards(this)).apply(); renderActiveTab(); });

        Button bBolt = new Button(this); bBolt.setText("⚡"); bBolt.setTextColor(Color.BLACK); bBolt.setTextSize(16); bBolt.setMinHeight(0); bBolt.setMinimumHeight(0);
        bBolt.setBackground(btn3DBox("#FACC15", "#CA8A04", null, 12));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(40), dp(40)); blp.setMargins(dp(5), 0, 0, 0); bBolt.setLayoutParams(blp);
        bBolt.setOnClickListener(v -> { feedback(v); showQuickPowerMenu(); });
        sRow.addView(etS); sRow.addView(bView); sRow.addView(bBolt); contentContainer.addView(sRow);

        // Folders strip
        HorizontalScrollView fScr = new HorizontalScrollView(this); fScr.setHorizontalScrollBarEnabled(false);
        LinearLayout fStrip = new LinearLayout(this); fStrip.setOrientation(LinearLayout.HORIZONTAL); fStrip.setPadding(0, 0, 0, dp(6));
        for (final String f : folders) {
            boolean act = f.equals(currentFolder);
            Button pb = new Button(this); pb.setText(f); pb.setTextColor(act ? Color.BLACK : Color.parseColor(DevConfigStore.txtPrimary(this))); pb.setTextSize(11f); pb.setAllCaps(false); pb.setTypeface(null, Typeface.BOLD);
            pb.setMinHeight(0); pb.setMinimumHeight(0); pb.setPadding(dp(12), dp(6), dp(12), dp(6));
            pb.setBackground(act ? btn3DBox("#34FA92", "#00C853", null, 20) : btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgBar(this), "#14532D", 20));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(6), 0); pb.setLayoutParams(lp);
            pb.setOnClickListener(v -> { feedback(v); currentFolder = f; renderActiveTab(); }); fStrip.addView(pb);
        }
        Button addF = new Button(this); addF.setText("+ ফোল্ডার"); addF.setTextColor(Color.parseColor("#FACC15")); addF.setTextSize(11f); addF.setAllCaps(false);
        addF.setMinHeight(0); addF.setMinimumHeight(0); addF.setPadding(dp(10), dp(6), dp(10), dp(6)); addF.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgBar(this), "#FACC15", 20));
        addF.setOnClickListener(v -> { feedback(v); showAddFolderDialog(); }); fStrip.addView(addF);
        fScr.addView(fStrip); contentContainer.addView(fScr);

        // Status Quick Filter Strip (All / LIVE / DEAD / NEW / Token)
        HorizontalScrollView stScr = new HorizontalScrollView(this); stScr.setHorizontalScrollBarEnabled(false);
        LinearLayout stStrip = new LinearLayout(this); stStrip.setOrientation(LinearLayout.HORIZONTAL); stStrip.setPadding(0, 0, 0, dp(9));
        String[][] filters = {{"ALL", "📋 সব (" + profiles.length() + ")"}, {"LIVE", "🟢 LIVE"}, {"SUSPENDED", "🔴 DEAD"}, {"NEW", "🟡 NEW"}, {"TOKEN", "🔑 Token আছে"}};
        for (final String[] fl : filters) {
            boolean act = fl[0].equals(statusFilter);
            Button fb = new Button(this); fb.setText(fl[1]); fb.setTextColor(act ? Color.BLACK : Color.parseColor(DevConfigStore.txtSub(this))); fb.setTextSize(10f); fb.setAllCaps(false); fb.setTypeface(null, Typeface.BOLD);
            fb.setMinHeight(0); fb.setMinimumHeight(0); fb.setPadding(dp(9), dp(4), dp(9), dp(4));
            fb.setBackground(act ? btn3DBox("#FACC15", "#CA8A04", null, 14) : btn3DBox(DevConfigStore.bgBar(this), DevConfigStore.bgMain(this), "#14532D", 14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(5), 0); fb.setLayoutParams(lp);
            fb.setOnClickListener(v -> { feedback(v); statusFilter = fl[0]; renderActiveTab(); }); stStrip.addView(fb);
        }
        stScr.addView(stStrip); contentContainer.addView(stScr);

        LinearLayout host = new LinearLayout(this); host.setTag("CARDS_HOST"); host.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(host);
        renderCards();
    }

    private void renderCards() {
        LinearLayout host = contentContainer.findViewWithTag("CARDS_HOST"); if (host == null) return; host.removeAllViews();
        String[] neons = {"#00E676", "#FACC15", "#00E5FF", "#EC4899", "#A855F7", "#38BDF8"};
        int rad = DevConfigStore.getCardRadius(this), pad = DevConfigStore.getCardPadding(this);
        float fs = DevConfigStore.getFontScale(this);
        boolean neon = DevConfigStore.isNeonGlow(this), compact = DevConfigStore.isCompactCards(this);

        // Pin-to-top ordering without altering storage order
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && o.optBoolean("pinned", false)) order.add(i); }
        for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && !o.optBoolean("pinned", false)) order.add(i); }

        for (int idx : order) {
            final JSONObject p = profiles.optJSONObject(idx); if (p == null) continue;
            final String pid = p.optString("id");
            if (!"All Profiles".equals(currentFolder) && !currentFolder.equals(p.optString("folder", "Twitter All Account"))) continue;
            final String name = p.optString("name", "X-30-#" + (idx + 1)), u = p.optString("x_user", ""), tag = p.optString("tag", ""), px = p.optString("proxy", ""), nt = p.optString("note", "");
            final String tok = p.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(p.optString("cookies_header")));
            String st = p.optString("x_status", "NEW");

            if ("LIVE".equals(statusFilter) && !"LIVE".equals(st)) continue;
            if ("SUSPENDED".equals(statusFilter) && !"SUSPENDED".equals(st)) continue;
            if ("NEW".equals(statusFilter) && !"NEW".equals(st)) continue;
            if ("TOKEN".equals(statusFilter) && tok.isEmpty()) continue;

            if (!searchQ.isEmpty() && !name.toLowerCase().contains(searchQ) && !u.toLowerCase().contains(searchQ)
                    && !tag.toLowerCase().contains(searchQ) && !px.toLowerCase().contains(searchQ) && !nt.toLowerCase().contains(searchQ)) continue;

            boolean isSel = selectedIds.contains(pid);
            String borderHex = isSel ? "#FFFFFF" : (neon ? neons[idx % neons.length] : "#14532D");

            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), borderHex, rad));
            if (Build.VERSION.SDK_INT >= 21) card.setElevation(dp(4));
            int pUse = compact ? Math.max(6, pad - 4) : pad;
            card.setPadding(dp(pUse), dp(pUse), dp(pUse), dp(pUse));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, 0, 0, dp(compact ? 6 : 9)); card.setLayoutParams(clp);

            LinearLayout topRow = new LinearLayout(this); topRow.setOrientation(LinearLayout.HORIZONTAL); topRow.setGravity(Gravity.CENTER_VERTICAL);
            if (selectMode) {
                CheckBox cb = new CheckBox(this); cb.setChecked(isSel);
                cb.setOnCheckedChangeListener((b, ch) -> { if (ch) selectedIds.add(pid); else selectedIds.remove(pid); Button bb = bulkBar.findViewWithTag("BULK_BTN"); if (bb != null) bb.setText("⚡ ৩০+ বাল্ক হাব (" + selectedIds.size() + ")"); });
                topRow.addView(cb);
            } else {
                TextView ic = new TextView(this); ic.setText("SUSPENDED".equals(st) ? "🔄" : (p.optBoolean("pinned", false) ? "📌" : "⚡"));
                ic.setTextSize(compact ? 15 : 18); ic.setGravity(Gravity.CENTER); ic.setBackground(btn3DBox("#14532D", "#0A2B18", borderHex, 12));
                int sz = compact ? 34 : 40;
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(sz), dp(sz)); ilp.setMargins(0, 0, dp(9), 0); ic.setLayoutParams(ilp); topRow.addView(ic);
            }

            LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); mid.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView tvT = new TextView(this); tvT.setText(name + (tag.isEmpty() ? "" : " [" + tag + "]")); tvT.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); tvT.setTextSize((compact ? 12.2f : 13.3f) * fs); tvT.setTypeface(null, Typeface.BOLD); tvT.setSingleLine(true);
            boolean isRunning = ActiveSessionRegistry.isRunning(pid);
            String lastOp = p.optString("last_opened", "");
            String stIcon = (isRunning ? "🟢 চলছে • " : "") + ("LIVE".equals(st) ? "LIVE" : ("SUSPENDED".equals(st) ? "🔴 DEAD" : st));
            TextView tvM = new TextView(this); tvM.setText(stIcon + (u.isEmpty() ? "" : (" • @" + u)) + (lastOp.isEmpty() ? "" : (" • 🕒 " + lastOp)));
            tvM.setTextColor(Color.parseColor(isRunning ? "#00E676" : DevConfigStore.txtSub(this))); tvM.setTextSize((compact ? 9.6f : 10.3f) * fs); tvM.setSingleLine(true);
            mid.addView(tvT); mid.addView(tvM); topRow.addView(mid);

            int bSz = compact ? 34 : 40;
            Button bPlay = new Button(this); bPlay.setText(isRunning ? "⏹" : "▶"); bPlay.setTextColor(isRunning ? Color.WHITE : Color.BLACK); bPlay.setTextSize(13); bPlay.setMinHeight(0); bPlay.setMinimumHeight(0);
            bPlay.setBackground(isRunning ? btn3DBox("#F43F5E", "#BE123C", "#FDA4AF", 19) : btn3DBox("#34FA92", "#00C853", "#FACC15", 19));
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(bSz), dp(bSz)); plp.setMargins(dp(5), 0, dp(4), 0); bPlay.setLayoutParams(plp);
            bPlay.setOnClickListener(v -> {
                feedback(v);
                if (isRunning) { ActiveSessionRegistry.markStopped(this, pid); renderActiveTab(); Toast.makeText(this, "⏹️ বন্ধ হয়েছে: " + name, Toast.LENGTH_SHORT).show(); }
                else launchProfile(idx);
            });
            if (isRunning) {
                Button bResume = new Button(this); bResume.setText("↗"); bResume.setTextColor(Color.BLACK); bResume.setTextSize(13); bResume.setMinHeight(0); bResume.setMinimumHeight(0);
                bResume.setBackground(btn3DBox("#38BDF8", "#0284C7", null, 19));
                LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(dp(bSz), dp(bSz)); rlp2.setMargins(dp(3), 0, dp(2), 0); bResume.setLayoutParams(rlp2);
                bResume.setOnClickListener(v -> { feedback(v); launchProfile(idx); });
                topRow.addView(bResume);
            }

            Button bMenu = new Button(this); bMenu.setText("⋮"); bMenu.setTextColor(Color.WHITE); bMenu.setTextSize(16); bMenu.setMinHeight(0); bMenu.setMinimumHeight(0);
            bMenu.setBackground(btn3DBox("#14532D", "#0A2B18", "#00E676", 10)); bMenu.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(bSz)));
            bMenu.setOnClickListener(v -> { feedback(v); showProfileMenu(idx); });
            topRow.addView(bPlay); topRow.addView(bMenu); card.addView(topRow);

            if (!compact) {
                LinearLayout chips = new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL); chips.setPadding(0, dp(7), 0, 0);
                chips.addView(chip(u.isEmpty() ? "@No-User" : ("@" + u + " 📋"), u.isEmpty() ? "#94A3B8" : "#38BDF8", v -> copyClip("Username", u)));
                chips.addView(chip(tok.isEmpty() ? "🔑 No Auth" : ("🔑 " + (tok.length() > 8 ? tok.substring(0, 8) + ".. 📋" : tok + " 📋")), tok.isEmpty() ? "#94A3B8" : "#FACC15", v -> copyClip("auth_token", tok.isEmpty() ? "" : ("auth_token=" + tok + ";"))));
                chips.addView(chip("📋 ভল্ট", "#00E676", v -> showVault(idx)));
                chips.addView(chip("💻 JSON", "#EC4899", v -> openRawJsonEditor(idx)));
                card.addView(chips);
            }

            card.setOnLongClickListener(v -> { selectMode = true; selectedIds.add(pid); buildRootShell(); renderActiveTab(); return true; });
            host.addView(card);
        }
    }

    private TextView chip(String lbl, String col, View.OnClickListener click) {
        TextView tv = new TextView(this); tv.setText(lbl); tv.setTextColor(Color.parseColor(col)); tv.setTextSize(9.8f); tv.setTypeface(null, Typeface.BOLD); tv.setSingleLine(true);
        tv.setBackground(btn3DBox("#14532D", "#0A2B18", "#1E6B45", 8)); tv.setPadding(dp(7), dp(5), dp(7), dp(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, dp(5), 0); tv.setLayoutParams(lp);
        tv.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return tv;
    }

    private void launchProfile(int idx) {
        try {
            JSONObject p = profiles.getJSONObject(idx);
            if (!ActiveSessionRegistry.markOpened(this, p)) {
                Toast.makeText(this, "⚠️ সর্বোচ্চ " + ActiveSessionRegistry.getMaxOpenLimit(this) + "টি প্রোফাইল চালু আছে—আগে একটি ⏹ বন্ধ করো!", Toast.LENGTH_LONG).show();
                return;
            }
            Intent in = new Intent(this, BrowserActivity.class);
            in.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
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

    // 🌐 TAB 1: VPN / PROXY & SIM IP DIFF HUB
    private void renderProxiesVpnTab() {
        HorizontalScrollView hsv = new HorizontalScrollView(this); hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout btns = new LinearLayout(this); btns.setOrientation(LinearLayout.HORIZONTAL);
        Button bFetch = miniBtn("⚡ ১৮০+ ফ্রি প্রক্সি", "#34FA92", "#00C853", v -> {
            Toast.makeText(this, "🌐 ৫-সোর্স লাইভ ফ্রি প্রক্সি খোঁজা হচ্ছে...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                List<String> fresh = AllInOneTools.fetchFreeProxiesLive();
                for (String s : fresh) proxies.put(s);
                ProfileStore.saveProxies(this, proxies);
                handler.post(() -> { renderActiveTab(); Toast.makeText(this, "🌐 " + fresh.size() + "টি ফ্রি প্রক্সি লোড হয়েছে ✅", Toast.LENGTH_LONG).show(); });
            }).start();
        }); bFetch.setTextColor(Color.BLACK);
        Button bAdd = miniBtn("+ ম্যানুয়াল", "#8B5CF6", "#5B21B6", v -> {
            final EditText et = new EditText(this); et.setHint("ip:port বা socks5://ip:port (প্রতি লাইনে ১টি)"); et.setMinLines(4);
            new AlertDialog.Builder(this).setTitle("প্রক্সি যোগ করো").setView(et).setPositiveButton("সেভ", (d, w) -> {
                for (String l : et.getText().toString().split("\n")) if (!l.trim().isEmpty()) proxies.put(l.trim());
                ProfileStore.saveProxies(this, proxies); renderActiveTab();
            }).show();
        });
        Button bIp = miniBtn("📡 SIM IP চেক", "#0284C7", "#0369A1", v -> runIpCheck(""));
        Button bHist = miniBtn("📜 IP লগ", "#0D9488", "#115E59", v -> new AlertDialog.Builder(this).setTitle("📡 IP হিস্ট্রি").setMessage(IdentityGenerator.getIpHistoryText(this)).setPositiveButton("ঠিক আছে", null).show());
        Button bAir = miniBtn("✈️ ফ্লাইট", "#F59E0B", "#B45309", v -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} });
        Button bClr = miniBtn("🧹 সাফ", "#E11D48", "#9F1239", v -> { proxies = new JSONArray(); ProfileStore.saveProxies(this, proxies); renderActiveTab(); });
        btns.addView(bFetch); btns.addView(bAdd); btns.addView(bIp); btns.addView(bHist); btns.addView(bAir); btns.addView(bClr);
        hsv.addView(btns); contentContainer.addView(hsv);

        for (int i = 0; i < Math.min(proxies.length(), 80); i++) {
            final int pi = i; final String px = proxies.optString(i);
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), "#14532D", 12)); row.setPadding(dp(10), dp(8), dp(8), dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, dp(7), 0, 0); row.setLayoutParams(lp);
            TextView t = new TextView(this); t.setText((i + 1) + ". " + px); t.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); t.setTextSize(11.3f); t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(t); row.addView(miniBtn("Ping", "#10B981", "#059669", v -> runIpCheck(px)));
            row.addView(miniBtn("🗑️", "#F43F5E", "#BE123C", v -> { proxies.remove(pi); ProfileStore.saveProxies(this, proxies); renderActiveTab(); }));
            contentContainer.addView(row);
        }
    }

    private void runIpCheck(final String px) {
        Toast.makeText(this, "📡 IP ও পিং চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final JSONObject r = IdentityGenerator.fetchIpDetails(px);
            handler.post(() -> {
                if (!r.optBoolean("ok")) { new AlertDialog.Builder(this).setTitle("🔴 কানেক্ট হয়নি").setMessage(r.optString("err")).setPositiveButton("ঠিক আছে", null).show(); return; }
                String ip = r.optString("ip"), prev = sp.getString("last_ip", ""), diff = "";
                IdentityGenerator.logIpHistory(this, ip, r.optString("isp"), r.optString("city"));
                if (px.isEmpty()) {
                    diff = prev.isEmpty() ? "\n🆕 প্রথম IP সেভ হয়েছে!" : (prev.equals(ip) ? "\n⚠️ IP বদলায়নি! Airplane Mode ON/OFF দাও!" : "\n✅ নতুন ফ্রেশ IP পেয়েছো (" + prev + " → " + ip + ")");
                    sp.edit().putString("last_ip", ip).apply();
                }
                new AlertDialog.Builder(this).setTitle("📡 IP ও স্পিড রিপোর্ট").setMessage("🟢 " + r.optLong("ms") + "ms\nIP: " + ip + "\nলোকেশন: " + r.optString("city") + ", " + r.optString("country") + "\nISP: " + r.optString("isp") + "\nTimezone: " + r.optString("tz") + diff)
                    .setPositiveButton("📋 কপি IP", (d, w) -> copyClip("IP", ip)).setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    // 🛠️ TAB 2: FULL DEVELOPER STUDIO (11 Organized Neon Cards)
    private void renderDevStealthTab() {
        contentContainer.addView(actionCard("🤖 আইসোলেটেড AI Studio (১২+ AI • সেশন মুছবে না!)", "Gemini, ChatGPT, Claude, Grok, DeepSeek — আলাদা :ai_studio প্রসেসে পার্মানেন্ট লগইন", "#00E5FF", v -> startActivity(new Intent(this, AiWebActivity.class))));
        contentContainer.addView(actionCard("🎨 ভিজ্যুয়াল কাস্টমাইজার ও ডিফল্ট 85% জুম", "৬টি থিম, জুম 50–130% (ডিফল্ট 85%), স্পিড SAFE/FAST/TURBO, কমপ্যাক্ট কার্ড ও ডান্স", "#F59E0B", v -> MainDevAndSuperKitHelper.showVisualDevStudio(this)));
        contentContainer.addView(actionCard("🛡️ GoLogin ১২-ভেক্টর স্টিলথ কন্ট্রোল রুম", "ডিফল্ট X-Safe (0-Mask) / ফুল ১২-ভেক্টর মাস্কিং • " + FingerprintDatabase.getTotalVectorCount(this) + "টি অফলাইন ভেক্টর", "#9333EA", v -> MainDevAndSuperKitHelper.showMasterStealthDialog(this)));
        contentContainer.addView(actionCard("🧠 লোকাল অফলাইন AI প্লেগ্রাউন্ড (" + LocalAiEngine.getTemplateCount(this) + "+)", "০ ইন্টারনেটেই স্পিনট্যাক্স ভাইরাল হুক, CPA ক্যাপশন, মেগা টিজার ও অফলাইন আইডি!", "#00E676", v -> MainDevAndSuperKitHelper.showOfflineAiPlayground(this)));
        contentContainer.addView(actionCard("💻 মাস্টার Raw JSON কনফিগ এডিটর", "পুরো অ্যাপের সব কনফিগারেশন সরাসরি Raw JSON এডিট/ব্যাকআপ করো", "#EC4899", v -> MainDevAndSuperKitHelper.showGlobalConfigJsonEditor(this)));
        contentContainer.addView(actionCard("📜 গ্লোবাল অটো-স্ক্রিপ্টস ও 📦 ScriptPacks লোডার", "আনলিমিটেড স্ক্রিপ্ট, ⬆ রিঅর্ডার, ON/OFF + এক্সটার্নাল .js/.json প্যাক ইমপোর্ট", "#0284C7", v -> MainDevAndSuperKitHelper.showGlobalScriptsManager(this)));
        contentContainer.addView(actionCard("🔖 Bookmarklets ভল্ট ম্যানেজার (রিঅর্ডার সহ)", "নিজের যেকোনো Bookmarklet অ্যাড, এডিট, ডিলিট ও রিঅর্ডার করো", "#14B8A6", v -> MainDevAndSuperKitHelper.showBookmarkletsManager(this)));
        contentContainer.addView(actionCard("🔑 Online AI API Keys ও শেয়ার্ড চ্যাট হিস্ট্রি", "Gemini / OpenAI / Groq / OpenRouter — একবার বসালে সব প্রোফাইলে চলবে", "#A855F7", v -> MainDevAndSuperKitHelper.showAiApiSettings(this)));
        contentContainer.addView(actionCard("🤲 বারাকাহ ৳১০ লাখ+ টার্গেট ও কাস্টম কোটস", "নিজের ইসলামিক মোটিভেশন কোটস, আনলিমিটেড টার্গেট ও ইনকাম লগ এডিট করো", "#10B981", v -> MainDevAndSuperKitHelper.showQuotesAndGoalEditor(this)));
        contentContainer.addView(actionCard("📂 ফোল্ডার পাথ ও লাইভ hotpatch_v3.js এডিটর", AppPaths.getWorkspaceDir(this).getAbsolutePath(), "#38BDF8", v -> MainDevAndSuperKitHelper.showHotPatchAndPathsDialog(this)));
        contentContainer.addView(actionCard("☁️ Firebase ক্লাউড সিঙ্ক ও ফুল ZIP ব্যাকআপ", "ক্লাউড আপলোড/রিস্টোর ও লোকাল ZIP ব্যাকআপ", "#6366F1", v -> MainDevAndSuperKitHelper.showCloudBackupMenu(this)));
    }

    // 🧰 TAB 3: SUPERKIT + DEEP TRASH HUB + 15-POINT APP HOSPITAL
    private void renderSuperKitTab() {
        contentContainer.addView(actionCard("📧 ইন-অ্যাপ Temp Mail ও অটো-OTP ইনবক্স", "ইনস্ট্যান্ট ডিসপোজেবল মেইল + ৬–৮ ডিজিট OTP কোড অটো কপি!", "#00E676", v -> MainDevAndSuperKitHelper.showTempMailTool(this)));
        contentContainer.addView(actionCard("🔗 ৫-API লিংক শর্টনার (সিঙ্গেল + বাল্ক)", "is.gd → v.gd → TinyURL → clck.ru → da.gd — ১ ক্লিকে ২৫টি লিংক শর্ট!", "#FACC15", v -> MainDevAndSuperKitHelper.showLinkShortenerTool(this)));
        contentContainer.addView(actionCard("🔎 ৮-হপ রিডাইরেক্ট চেইন ও অফার টেস্টার", "অফার লিংক কয়টা হোপ ঘুরে কোথায় যাচ্ছে স্পিডসহ লাইভ দেখো", "#0D9488", v -> MainDevAndSuperKitHelper.showRedirectTesterTool(this)));
        contentContainer.addView(actionCard("☁️ ৩-API টেম্প ছবি/ভিডিও/ফাইল আপলোডার", "Litterbox 24h → Catbox → 0x0.st — গ্যালারি থেকে ডাইরেক্ট লিংক বের করো", "#00E5FF", v -> { Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*"); startActivityForResult(i, REQ_TEMP_UPLOAD); }));
        contentContainer.addView(actionCard("🧮 অফলাইন ইউটিলিটি টুলবক্স (৬ টুলস)", "UTM বিল্ডার, URL ক্লিনার, Base64, SHA-256, USD→BDT ও ওয়ার্ল্ড ক্লক", "#F59E0B", v -> MainDevAndSuperKitHelper.showOfflineUtilitiesMenu(this)));
        contentContainer.addView(actionCard("🏥 ১৫-পয়েন্ট App Hospital ও সিকিউরিটি অডিট", "অটো-হিল, ডায়াগনস্টিক বান্ডেল, অরফান কুকি ক্লিন, ক্র্যাশ লগ ও ব্যাটারি গার্ড", "#F43F5E", v -> MainDevAndSuperKitHelper.showAppHospitalDialog(this)));
        contentContainer.addView(actionCard("📥 আনলিমিটেড বাল্ক অ্যাকাউন্ট/টোকেন ইমপোর্ট", "একসাথে ১০০০+ auth_token বা user:pass:email:token ইমপোর্ট করো", "#A855F7", v -> showBulkImport()));
        contentContainer.addView(actionCard("🔍 ৪-API X লাইভ চেকার + 📄 CSV এক্সপোর্ট", "সব প্রোফাইলের LIVE/DEAD চেক, ডুপ্লিকেট অডিট ও Google Sheets CSV", "#10B981", v -> showCheckAndExportMenu()));
        contentContainer.addView(actionCard("🗑️ ডিপ ট্র্যাশ হাব (" + trash.length() + "টি • ১০ সাব-টুল)", "সিঙ্গেল/অল রিস্টোর, ফ্রেশ UA রিস্টোর, টোকেন/CSV/JSON এক্সপোর্ট ও ক্লিনআপ", "#64748B", v -> MainBulkAndTrashHelper.showDeepTrashHub(this)));
    }

    private LinearLayout actionCard(String title, String sub, String glowHex, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(btn3DBox(DevConfigStore.bgCardTop(this), DevConfigStore.bgCardBot(this), DevConfigStore.isNeonGlow(this) ? glowHex : "#14532D", DevConfigStore.getCardRadius(this)));
        if (Build.VERSION.SDK_INT >= 21) c.setElevation(dp(4)); c.setPadding(dp(13), dp(11), dp(13), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, 0, dp(8)); c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.parseColor(DevConfigStore.txtPrimary(this))); t1.setTextSize(13f * DevConfigStore.getFontScale(this)); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor(DevConfigStore.txtSub(this))); t2.setTextSize(10.8f * DevConfigStore.getFontScale(this));
        c.addView(t1); c.addView(t2); c.setOnClickListener(v -> { feedback(v); click.onClick(v); }); return c;
    }

    private void showCheckAndExportMenu() {
        new AlertDialog.Builder(this).setTitle("🔍 চেক, অডিট ও এক্সপোর্ট").setItems(new String[]{
            "🔍 ৪-API X লাইভ চেক (সব প্রোফাইল)",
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
            "📋 প্রোফাইল ক্লোন করো", "🎲 ফ্রেশ Chrome UA", "🔍 লাইভ স্ট্যাটাস চেক (৪-API)",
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
            else if (w == 12) { trash.put(p); profiles.remove(idx); ProfileStore.saveTrash(this, trash); ProfileStore.saveProfiles(this, profiles); renderActiveTab(); }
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
            LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
            TextView cred = new TextView(this);
            cred.setText("👤 @" + p.optString("x_user", "—") + " | 📧 " + p.optString("x_email", "—") + "\n🔐 Pass: " + p.optString("x_pass", "—") + " | 📅 " + p.optString("dob", "—"));
            cred.setTextSize(11.5f); cred.setPadding(0, 0, 0, dp(6));
            final EditText et = mkEdit("auth_token=...;", fmt.isEmpty() ? p.optString("cookies_header") : fmt); et.setMinLines(4);
            lay.addView(cred); lay.addView(et);
            new AlertDialog.Builder(this).setTitle("📋 ভল্ট: " + p.optString("name")).setView(lay)
                .setPositiveButton("সেভ", (d, w) -> {
                    try {
                        String v = et.getText().toString().trim(); p.put("cookies_header", v);
                        String t = ProfileStore.extractAuthTokenFromHeader(v);
                        if (t.isEmpty()) t = SecurityGuardEngine.sanitizeAuthToken(v);
                        if (!t.isEmpty()) p.put("auth_token", t);
                        profiles.put(idx, p); ProfileStore.saveProfiles(this, profiles); renderActiveTab();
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
            final EditText eP = mkEdit("প্রক্সি (ip:port বা socks5://...)", p.optString("proxy")), eU = mkEdit("স্টার্ট URL", p.optString("start_url", "https://x.com/"));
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
        final EditText et = new EditText(this); et.setHint("auth_token অথবা user:pass:email:token (প্রতি লাইনে ১টি)"); et.setMinLines(6);
        new AlertDialog.Builder(this).setTitle("📥 আনলিমিটেড বাল্ক ইমপোর্ট").setView(et).setPositiveButton("ইমপোর্ট করো", (d, w) -> {
            int added = 0, next = ProfileStore.getNextSerial(profiles, trash, "Twitter All Account");
            for (String raw : et.getText().toString().trim().split("\n")) {
                String s = raw.trim(); if (s.isEmpty()) continue;
                try {
                    JSONObject o = ProfileStore.buildPresetProfile(this, next + added, "STANDARD", "Twitter All Account", "");
                    if (s.contains(":")) {
                        String[] p = s.split(":"); o.put("x_user", p[0]);
                        if (p.length > 1) o.put("x_pass", p[1]);
                        if (p.length > 2) o.put("x_email", p[2]);
                        if (p.length > 3) { String tk = SecurityGuardEngine.sanitizeAuthToken(p[3]); if (!tk.isEmpty()) { o.put("auth_token", tk); o.put("cookies_header", "auth_token=" + tk + ";"); } }
                    } else {
                        String t = s.replace("auth_token=", "").replace(";", "").trim();
                        o.put("auth_token", t); o.put("cookies_header", "auth_token=" + t + ";");
                    }
                    profiles.put(o); added++;
                } catch (Exception ignored) {}
            }
            ProfileStore.saveProfiles(this, profiles); activeTab = 0; renderActiveTab();
            Toast.makeText(this, "✅ " + added + "টি অ্যাকাউন্ট ইমপোর্ট হয়েছে!", Toast.LENGTH_LONG).show();
        }).setNegativeButton("বাতিল", null).show();
    }

    private void showQuickPowerMenu() {
        new AlertDialog.Builder(this).setTitle("⚡ কুইক পাওয়ার মেনু").setItems(new String[]{
            "⚡ প্রিসেট দিয়ে বাল্ক প্রোফাইল তৈরি",
            "☑️ ৩০+ ক্যাটাগরাইজড বাল্ক হাব",
            "🤖 আইসোলেটেড AI Studio (১২+ AI)",
            "🧠 অফলাইন AI হুক/ক্যাপশন প্লেগ্রাউন্ড",
            "🔍 ৪-API X লাইভ চেক (সব প্রোফাইল)",
            "🏥 ১৫-পয়েন্ট App Hospital"
        }, (d, w) -> {
            if (w == 0) showBulkCreateDialog(10);
            else if (w == 1) { selectMode = true; buildRootShell(); renderActiveTab(); }
            else if (w == 2) startActivity(new Intent(this, AiWebActivity.class));
            else if (w == 3) MainDevAndSuperKitHelper.showOfflineAiPlayground(this);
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

        final EditText etP = mkEdit("অপশনাল: প্রক্সি (প্রতি লাইনে ১টি)", ""); etP.setMinLines(3);
        lay.addView(etC); lay.addView(spPre); lay.addView(spF); lay.addView(etP);

        new AlertDialog.Builder(this).setTitle("⚡ কুইক প্রিসেট প্রোফাইল তৈরি").setView(lay).setPositiveButton("তৈরি করো 🚀", (d, w) -> {
            int c = def; try { c = Math.max(1, Integer.parseInt(etC.getText().toString().trim())); } catch (Exception ignored) {}
            bulkCreateWithPreset(c, preKeys[spPre.getSelectedItemPosition()], opts.get(spF.getSelectedItemPosition()), etP.getText().toString());
            activeTab = 0; renderActiveTab();
            Toast.makeText(this, "⚡ " + c + "টি প্রোফাইল তৈরি হয়েছে ✅", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("বাতিল", null).show();
    }

    public void run4ApiXChecker(final Set<String> onlyIds) {
        Toast.makeText(this, "🔍 ৪-API দিয়ে X অ্যাকাউন্ট চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int chk = 0, lv = 0, dd = 0;
            for (int i = 0; i < profiles.length(); i++) {
                try {
                    JSONObject p = profiles.getJSONObject(i);
                    if (onlyIds != null && !onlyIds.contains(p.optString("id"))) continue;
                    String u = p.optString("x_user", "").trim(); if (u.isEmpty()) continue;
                    chk++; String st = IdentityGenerator.checkXStatus4Api(u); p.put("x_status", st);
                    if ("LIVE".equals(st)) lv++; else if ("SUSPENDED".equals(st)) dd++;
                    profiles.put(i, p);
                } catch (Exception ignored) {}
            }
            ProfileStore.saveProfiles(this, profiles);
            final int fc = chk, fl = lv, fd = dd;
            handler.post(() -> { renderActiveTab(); Toast.makeText(this, "চেক: " + fc + " | 🟢 LIVE: " + fl + " | 🔴 DEAD: " + fd, Toast.LENGTH_LONG).show(); });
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
                final String url = AllInOneTools.uploadTempFile(this, u, fName);
                handler.post(() -> { if (url.startsWith("http")) copyClip("Direct File Link", url); new AlertDialog.Builder(this).setTitle("☁️ টেম্প আপলোড লিংক").setMessage(url).setPositiveButton("ঠিক আছে", null).show(); });
            }).start();
        }
    }
}

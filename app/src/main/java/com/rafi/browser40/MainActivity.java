package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private FrameLayout rootMainFrame;
    private LinearLayout rootMain, topBarMain, bottomBarMain;
    private View viewProfiles, viewMotivation, viewControlHub, bulkActionBar, djCornerFrameMain;
    private LinearLayout folderStrip, motivationContainer, controlHubContainer;
    private TextView tvAppTitle, tvEngineBadge, tvTrashCount, tvBulkLabel, tvStatTotal, tvStatRunning, tvStatLive, tvStatBanned;
    private Button btnBulkHub;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvProfiles;
    private LinearLayoutManager layoutManager;
    private ProfileAdapter adapter;
    private Parcelable savedRvState = null;
    private ValueAnimator djAnimator;

    private JSONArray profiles = new JSONArray(), trash = new JSONArray();
    private List<String> folders = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();

    private String currentFolder = "All", searchQuery = "", statusFilter = "ALL";
    private boolean selectMode = false;
    private int activeTab = 0;
    private int displayHz = 60;
    private EditText activeImportInput = null;
    private static final int REQ_IMPORT_FILE = 812;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable morphWatcher = new Runnable() {
        @Override public void run() {
            if (ThemeMorphEngine.checkAndAutoMorphIfDue(MainActivity.this)) {
                HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_MORPH);
                applyThemeAndFont();
                refreshAll();
                if (activeTab == 2) renderControlHubTab();
                Toast.makeText(MainActivity.this, "🎭 ৩০ মিনিট পূর্ণ — নতুন ৩ডি থিম ও ফন্ট অটো-চেঞ্জ হয়েছে!", Toast.LENGTH_SHORT).show();
            }
            handler.postDelayed(this, 30000L);
        }
    };

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        HapticEngine.play(this, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this);
        setContentView(R.layout.activity_main);

        rootMainFrame = findViewById(R.id.rootMainFrame);
        rootMain = findViewById(R.id.rootMain);
        topBarMain = findViewById(R.id.topBarMain);
        bottomBarMain = findViewById(R.id.bottomBarMain);
        djCornerFrameMain = findViewById(R.id.djCornerFrameMain);

        viewProfiles = findViewById(R.id.viewProfiles);
        viewMotivation = findViewById(R.id.viewMotivation);
        viewControlHub = findViewById(R.id.viewControlHub);
        bulkActionBar = findViewById(R.id.bulkActionBar);
        folderStrip = findViewById(R.id.folderStrip);
        motivationContainer = findViewById(R.id.motivationContainer);
        controlHubContainer = findViewById(R.id.controlHubContainer);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvEngineBadge = findViewById(R.id.tvEngineBadge);
        tvTrashCount = findViewById(R.id.tvTrashCount);
        tvBulkLabel = findViewById(R.id.tvBulkLabel);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatRunning = findViewById(R.id.tvStatRunning);
        tvStatLive = findViewById(R.id.tvStatLive);
        tvStatBanned = findViewById(R.id.tvStatBanned);
        btnBulkHub = findViewById(R.id.btnBulkHub);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        rvProfiles = findViewById(R.id.rvProfiles);

        swipeRefresh.setColorSchemeColors(Color.parseColor("#00E5FF"), Color.parseColor("#10B981"));
        swipeRefresh.setProgressBackgroundColorSchemeColor(Color.parseColor("#111B30"));
        swipeRefresh.setOnRefreshListener(() -> {
            HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            savedRvState = layoutManager.onSaveInstanceState();
            reloadData();
            refreshAll();
            swipeRefresh.setRefreshing(false);
            Toast.makeText(this, "↻ প্রোফাইল লিস্ট রিফ্রেশ হয়েছে ✓", Toast.LENGTH_SHORT).show();
        });

        layoutManager = new LinearLayoutManager(this);
        rvProfiles.setLayoutManager(layoutManager);
        rvProfiles.setHasFixedSize(true);
        rvProfiles.setItemViewCacheSize(30);
        adapter = new ProfileAdapter(this, new ProfileAdapter.Listener() {
            @Override public void onLaunch(JSONObject p) { launchSingleProfile(p); }
            @Override public void onStop(JSONObject p) { stopSingleProfileSilently(p); }
            @Override public void onVault(JSONObject p) {
                CookieEditorDialog.show(MainActivity.this, p, false, () -> {
                    reloadData();
                    refreshAll();
                });
            }
            @Override public void onMore(JSONObject p) { showProfileOptions(p); }
            @Override public void onToggleSelect(String pid, boolean ch) {
                if (ch) selectedIds.add(pid); else selectedIds.remove(pid);
                btnBulkHub.setText("⚡ বাল্ক (" + selectedIds.size() + ")");
            }
            @Override public void onLongPress(String pid) {
                selectMode = true; selectedIds.add(pid); refreshAll();
            }
        });
        rvProfiles.setAdapter(adapter);

        findViewById(R.id.btnTopHistory).setOnClickListener(v -> { bounce(v); showGlobalDedupHistoryDialog(); });
        findViewById(R.id.btnTopTrash).setOnClickListener(v -> { bounce(v); showTrashManagerDialog(); });
        findViewById(R.id.btnTopBulk).setOnClickListener(v -> {
            bounce(v); selectMode = !selectMode;
            if (!selectMode) selectedIds.clear();
            refreshAll();
        });
        findViewById(R.id.btnSelectAll).setOnClickListener(v -> {
            bounce(v);
            for (JSONObject o : getFilteredProfiles()) selectedIds.add(o.optString("id"));
            refreshAll();
        });
        findViewById(R.id.btnBulkImport).setOnClickListener(v -> { bounce(v); showBulkImportDialog(); });
        findViewById(R.id.btnBulkOrganize).setOnClickListener(v -> { bounce(v); showFolderOrganizeStudio(true); });
        findViewById(R.id.btnBulkLaunch10).setOnClickListener(v -> { bounce(v); launchBatchAtomic(true); });
        btnBulkHub.setOnClickListener(v -> { bounce(v); showBulkActionHub(); });

        findViewById(R.id.statTotal).setOnClickListener(v -> { statusFilter = "ALL"; refreshAll(); });
        findViewById(R.id.statRunning).setOnClickListener(v -> showActiveSlotsDialog());
        findViewById(R.id.statLive).setOnClickListener(v -> { statusFilter = "LIVE"; refreshAll(); });
        findViewById(R.id.statBanned).setOnClickListener(v -> { statusFilter = "SUSPENDED"; refreshAll(); });

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { searchQuery = s.toString().trim().toLowerCase(); bindRecycler(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        findViewById(R.id.btnFolderOrganize).setOnClickListener(v -> { bounce(v); showFolderOrganizeStudio(false); });
        findViewById(R.id.btnFolderManager).setOnClickListener(v -> { bounce(v); showBulkFolderManager(); });
        findViewById(R.id.btnQuickRun10).setOnClickListener(v -> { bounce(v); launchBatchAtomic(false); });

        findViewById(R.id.navProfiles).setOnClickListener(v -> { bounce(v); switchTab(0); });
        findViewById(R.id.navMotivation).setOnClickListener(v -> { bounce(v); switchTab(1); });
        findViewById(R.id.fabCreate).setOnClickListener(v -> { bounce(v); showCreateOrImportDialog(); });
        findViewById(R.id.navControlHub).setOnClickListener(v -> { bounce(v); switchTab(2); });

        askNonIntrusivePermissions();
    }

    private void applyThemeAndFont() {
        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(this);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(this));
        rootMainFrame.setBackgroundColor(th.bgMain);
        rootMain.setBackgroundColor(th.bgMain);
        topBarMain.setBackgroundColor(th.bgBar);
        bottomBarMain.setBackgroundColor(th.bgBar);
        tvAppTitle.setTextColor(th.txtPrimary);
        tvEngineBadge.setTextColor(th.accent1);
        ThemeMorphEngine.applyFontRecursive(rootMain, tf);

        if (djAnimator != null) { djAnimator.cancel(); djAnimator = null; }
        djAnimator = ThemeMorphEngine.attachOptionalDjCornerGlow(djCornerFrameMain, ConfigStore.isDjLightingEnabled(this));
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(morphWatcher);
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this);
        ThemeMorphEngine.checkAndAutoMorphIfDue(this);
        applyThemeAndFont();
        handler.removeCallbacks(morphWatcher);
        handler.postDelayed(morphWatcher, 30000L);

        reloadData();
        if (profiles.length() == 0) {
            for (int i = 1; i <= 3; i++) profiles.put(ProfileDatabase.createNewProfile(this, i, "X Main"));
            ProfileDatabase.saveProfiles(this, profiles);
        }

        String[] ret = ConfigStore.consumeLastReturnedProfile(this);
        final String returnedPid = ret[0];
        final String returnedAction = ret[1];
        if (!returnedPid.isEmpty()) {
            currentFolder = "All";
            statusFilter = "ALL";
            searchQuery = "";
            if (activeTab != 0) switchTab(0);
            adapter.setHighlightPid(returnedPid, returnedAction);
        }
        refreshAll();

        if (!returnedPid.isEmpty()) {
            rvProfiles.post(() -> {
                int pos = adapter.indexOfPid(returnedPid);
                if (pos >= 0) {
                    layoutManager.scrollToPositionWithOffset(pos, dp(68));
                    rvProfiles.postDelayed(() -> adapter.notifyItemChanged(pos), 70);
                }
            });
        } else if (savedRvState != null) {
            rvProfiles.post(() -> layoutManager.onRestoreInstanceState(savedRvState));
        }

        if (activeTab == 1) renderMotivationTab();
        else if (activeTab == 2) renderControlHubTab();
    }

    private void askNonIntrusivePermissions() {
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
            if (!need.isEmpty()) requestPermissions(need.toArray(new String[0]), 201);
        }
    }

    private void reloadData() {
        profiles = ProfileDatabase.loadProfiles(this);
        trash = ProfileDatabase.loadTrash(this);
        folders = ProfileDatabase.loadFolders(this);
    }

    private void switchTab(int idx) {
        activeTab = idx;
        viewProfiles.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        viewMotivation.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        viewControlHub.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);

        findViewById(R.id.navProfiles).setBackgroundResource(idx == 0 ? R.drawable.bg_btn_surface : 0);
        findViewById(R.id.navMotivation).setBackgroundResource(idx == 1 ? R.drawable.bg_btn_surface : 0);
        findViewById(R.id.navControlHub).setBackgroundResource(idx == 2 ? R.drawable.bg_btn_surface : 0);

        if (idx == 1) renderMotivationTab();
        else if (idx == 2) renderControlHubTab();
        else refreshAll();
    }

    private void refreshAll() {
        int pts = DailyPointsEngine.getTodayPoints(this), tgt = DailyPointsEngine.getDailyTarget(this);
        tvEngineBadge.setText(displayHz + "Hz • " + DailyPointsEngine.getRankBadge(this) + " • " + pts + "/" + tgt);
        tvTrashCount.setText(String.valueOf(trash.length()));
        tvBulkLabel.setText(selectMode ? "✕" : "Bulk");
        bulkActionBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        btnBulkHub.setText("⚡ বাল্ক (" + selectedIds.size() + ")");

        int tot = profiles.length(), live = 0, dead = 0;
        for (int i = 0; i < tot; i++) {
            String st = profiles.optJSONObject(i).optString("x_status", "NEW");
            if ("LIVE".equals(st)) live++; else if ("SUSPENDED".equals(st) || "DEAD".equals(st)) dead++;
        }
        tvStatTotal.setText(String.valueOf(tot));
        tvStatRunning.setText(SlotManager.count(this) + "/10");
        tvStatLive.setText(String.valueOf(live));
        tvStatBanned.setText(String.valueOf(dead));

        renderFolderStrip();
        bindRecycler();
    }

    private void renderFolderStrip() {
        folderStrip.removeAllViews();
        for (final String f : folders) {
            boolean act = f.equals(currentFolder);
            Button b = new Button(this);
            b.setText(f); b.setAllCaps(false); b.setTextSize(11f);
            b.setTextColor(act ? Color.parseColor("#060B16") : Color.WHITE);
            b.setBackgroundResource(act ? R.drawable.bg_btn_cyan : R.drawable.bg_btn_surface);
            b.setPadding(dp(11), dp(3), dp(11), dp(3));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(32));
            lp.setMargins(0, 0, dp(5), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> { bounce(v); currentFolder = f; refreshAll(); });
            folderStrip.addView(b);
        }
    }

    private List<JSONObject> getFilteredProfiles() {
        List<JSONObject> pinned = new ArrayList<>(), rest = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            if (!"All".equals(currentFolder) && !currentFolder.equals(o.optString("folder", "X Main"))) continue;
            String st = o.optString("x_status", "NEW");
            if ("LIVE".equals(statusFilter) && !"LIVE".equals(st)) continue;
            if ("SUSPENDED".equals(statusFilter) && !"SUSPENDED".equals(st) && !"DEAD".equals(st)) continue;
            if (!searchQuery.isEmpty()) {
                String hay = (o.optString("name") + " " + o.optString("x_user") + " " + o.optString("auth_token") + " " + o.optString("note")).toLowerCase();
                if (!hay.contains(searchQuery)) continue;
            }
            if (o.optBoolean("pinned", false)) pinned.add(o); else rest.add(o);
        }
        pinned.addAll(rest);
        return pinned;
    }

    private void bindRecycler() {
        adapter.submitData(getFilteredProfiles(), selectMode, selectedIds);
    }

    private void showFolderOrganizeStudio(final boolean onlySelected) {
        final Set<String> scopeIds = (onlySelected && !selectedIds.isEmpty()) ? new HashSet<>(selectedIds) : null;
        final String scopeTitle = (scopeIds != null)
            ? ("🗂️ Bulk Organize (" + scopeIds.size() + " Selected in " + currentFolder + ")")
            : ("🗂️ Folder Organize: [" + currentFolder + "]");

        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        cards.add(new NeonCardDialogHelper.CardOption(
            "🟢 Sort: LIVE → READY → DEAD",
            "এই ফোল্ডারের লাইভ আইডিগুলো সবার উপরে এবং ডেড আইডিগুলো নিচে সাজাও",
            "SORT", "#0C3D31", "#071E19", "#10B981",
            () -> applyOrganize("SORT_STATUS", scopeIds, null)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🔢 Re-Index Serials (#1, #2, #3...)",
            "এই ফোল্ডারের সব প্রোফাইলের সিরিয়াল নাম্বার ১ থেকে সুন্দর করে সাজাও",
            "INDEX", "#0E3554", "#081A2E", "#00E5FF",
            () -> applyOrganize("RENUMBER", scopeIds, null)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "📌 Auto-Pin All LIVE Accounts",
            "এই ফোল্ডারের সব LIVE প্রোফাইল টপে পিন করো",
            "PIN", "#422E0B", "#1F1607", "#F59E0B",
            () -> applyOrganize("PIN_LIVE", scopeIds, null)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🏷️ Batch Rename Prefix (#1, #2...)",
            "এই ফোল্ডারের প্রোফাইলগুলোর নাম এক ক্লিকে সিরিয়াল অনুযায়ী রিনেম করো",
            "RENAME", "#2E1954", "#160C2B", "#A855F7",
            () -> {
                final EditText et = mkIn(this, "নতুন নামের প্রিফিক্স (যেমন: " + currentFolder + ")", currentFolder);
                new AlertDialog.Builder(this).setTitle("🏷️ Batch Rename [" + currentFolder + "]").setView(et)
                    .setPositiveButton("রিনেম করো ✓", (d, w) -> applyOrganize("RENAME_PREFIX", scopeIds, et.getText().toString().trim()))
                    .setNegativeButton("বাতিল", null).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🧹 Remove Duplicate Tokens / Users",
            "এই ফোল্ডারে একই টোকেন বা ইউজারনেম ডুপ্লিকেট থাকলে Trash-এ সরাও",
            "DEDUP", "#142B59", "#0A1630", "#3B82F6",
            () -> applyOrganize("DEDUP", scopeIds, null)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🗑️ Move All DEAD / BANNED to Trash",
            "এই ফোল্ডারের সব সাসপেন্ডেড/ডেড আইডি এক ক্লিকে Trash-এ পাঠাও",
            "CLEAN", "#471435", "#220A1A", "#F43F5E",
            () -> applyOrganize("TRASH_DEAD", scopeIds, null)
        ));

        NeonCardDialogHelper.showCardMenu(
            this,
            scopeTitle,
            "শুধুমাত্র [" + currentFolder + "] ফোল্ডারের ভেতরে অর্গানাইজ হবে (অন্য ফোল্ডার নিরাপদ থাকবে)",
            cards,
            null,
            null
        );
    }

    private void applyOrganize(String mode, Set<String> scopeIds, String prefix) {
        String msg = ProfileDatabase.organizeScoped(this, currentFolder, scopeIds, mode, prefix);
        reloadData();
        refreshAll();
        HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void launchSingleProfile(JSONObject p) {
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
        if (ConfigStore.isUseCromiteCustomTabs(this) && CromiteBridge.isCromiteBrowserInstalled(this)) {
            CromiteBridge.openInCromiteCustomTab(this, p.optString("start_url", "https://x.com/home"));
            return;
        }
        int slot = SlotManager.allocateSlot(this, p);
        if (slot < 1) {
            Toast.makeText(this, "⚠️ সর্বোচ্চ ১০টি স্লট চালু আছে — আগে Active থেকে বন্ধ করো!", Toast.LENGTH_LONG).show();
            return;
        }
        DailyPointsEngine.award(this, 10, "Open Profile");
        Intent in = new Intent(this, SlotManager.getSlotClass(slot));
        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        in.putExtra("profile_json", p.toString());
        startActivity(in);
    }

    private void stopSingleProfileSilently(JSONObject p) {
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
        String pid = p.optString("id");
        String name = p.optString("name", "Profile");
        int slot = SlotManager.stopAndGetSlot(this, pid);
        if (slot > 0) {
            Intent br = new Intent(BrowserActivity.ACTION_STOP_SLOT);
            br.setPackage(getPackageName());
            br.putExtra("pid", pid);
            br.putExtra("slot", slot);
            sendBroadcast(br);
            if (Build.VERSION.SDK_INT >= 21) {
                try {
                    ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                    if (am != null) {
                        String targetCls = SlotManager.getSlotClass(slot).getName();
                        for (ActivityManager.AppTask t : am.getAppTasks()) {
                            ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                            if (info != null && info.baseIntent != null && info.baseIntent.getComponent() != null
                                    && targetCls.equals(info.baseIntent.getComponent().getClassName())) {
                                t.finishAndRemoveTask();
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
        if (savedRvState != null) rvProfiles.post(() -> layoutManager.onRestoreInstanceState(savedRvState));
        Toast.makeText(this, "⏹ ব্যাকগ্রাউন্ডে বন্ধ হয়েছে: " + name, Toast.LENGTH_SHORT).show();
    }

    private void stopAllSlotsSilently() {
        SlotManager.stopAll(this);
        Intent br = new Intent(BrowserActivity.ACTION_STOP_SLOT);
        br.setPackage(getPackageName());
        br.putExtra("stop_all", true);
        sendBroadcast(br);
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                if (am != null) {
                    for (ActivityManager.AppTask t : am.getAppTasks()) {
                        ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                        if (info != null && info.baseIntent != null && info.baseIntent.getComponent() != null
                                && info.baseIntent.getComponent().getClassName().contains("BrowserSlot")) {
                            t.finishAndRemoveTask();
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
    }

    private void launchBatchAtomic(boolean onlySelected) {
        int freeSlots = 10 - SlotManager.count(this);
        if (freeSlots <= 0) {
            Toast.makeText(this, "⚠️ সর্বোচ্চ ১০টি Active স্লট পূর্ণ আছে!", Toast.LENGTH_LONG).show();
            return;
        }
        List<JSONObject> targets = new ArrayList<>();
        for (JSONObject o : getFilteredProfiles()) {
            if (onlySelected && !selectedIds.contains(o.optString("id"))) continue;
            if (!SlotManager.isRunning(this, o.optString("id"))) targets.add(o);
            if (targets.size() >= freeSlots) break;
        }
        if (targets.isEmpty()) {
            Toast.makeText(this, "⚠️ রান করার মতো নতুন প্রোফাইল নেই!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<Intent> batch = new ArrayList<>();
        for (JSONObject p : targets) {
            int slot = SlotManager.allocateSlot(this, p);
            if (slot > 0) {
                Intent in = new Intent(this, SlotManager.getSlotClass(slot));
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                in.putExtra("profile_json", p.toString());
                batch.add(in);
            }
        }
        if (!batch.isEmpty()) {
            DailyPointsEngine.award(this, batch.size() * 10, "Batch Launch x" + batch.size());
            HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
            startActivities(batch.toArray(new Intent[0]));
            Toast.makeText(this, "🚀 " + batch.size() + "টি আলাদা প্রোফাইল স্লট চালু হয়েছে ✓", Toast.LENGTH_LONG).show();
        }
    }

    private void showActiveSlotsDialog() {
        final List<String> pids = SlotManager.getRunningPids(this);
        if (pids.isEmpty()) { Toast.makeText(this, "কোনো স্লট চালু নেই!", Toast.LENGTH_SHORT).show(); return; }
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            final JSONObject o = profiles.optJSONObject(i);
            if (o != null && pids.contains(o.optString("id"))) {
                cards.add(new NeonCardDialogHelper.CardOption(
                    "🟢 " + o.optString("name"),
                    "শেষ ওপেন: " + o.optString("last_opened") + " • ফোল্ডার: " + o.optString("folder"),
                    "OPEN", "#0C3D31", "#071E19", "#00FF9D",
                    () -> launchSingleProfile(o)
                ));
            }
        }
        NeonCardDialogHelper.showCardMenu(this, "🟢 অ্যাক্টিভ স্লট (" + cards.size() + "/10)", "ট্যাপ করলে সরাসরি ওই স্লটে ঢুকবে", cards, "⏹ সব বন্ধ", this::stopAllSlotsSilently);
    }

    private void nuclearWipeProfile(JSONObject p) {
        String pid = p.optString("id");
        stopSingleProfileSilently(p);
        CookieVault.clearVault(this, pid);
        try {
            JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
            JSONObject clr = new JSONObject()
                .put("auth_token", "").put("cookies_header", "").put("x_user", "")
                .put("x_status", "NEW").put("saved_tabs", new JSONArray())
                .put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome"));
            ProfileDatabase.updateProfileFields(this, pid, clr);
            reloadData(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
            Toast.makeText(this, "🧹 Nuclear Wipe সম্পন্ন — ব্যান স্ট্যাটাস রিসেট ও নতুন সিড সেট ✓", Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {}
    }

    private void showBulkImportDialog() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView h = new TextView(this);
        h.setText("📥 Bulk Import (Unlimited আইডি / টোকেন / কুকি / JSON)");
        h.setTextColor(Color.parseColor("#F59E0B")); h.setTextSize(14f); h.setTypeface(null, Typeface.BOLD);
        h.setPadding(0, 0, 0, dp(6));
        lay.addView(h);

        TextView sub = new TextView(this);
        sub.setText("প্রতি লাইনে ১টি করে দাও: user:pass:token অথবা auth_token=... অথবা name=val; কুকি অথবা JSON Array");
        sub.setTextColor(Color.parseColor("#94A3B8")); sub.setTextSize(11f);
        sub.setPadding(0, 0, 0, dp(8));
        lay.addView(sub);

        final Spinner spF = new Spinner(this);
        List<String> fOpts = new ArrayList<>();
        for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
        if (fOpts.isEmpty()) fOpts.add("X Main");
        spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fOpts));
        if (!"All".equals(currentFolder) && fOpts.contains(currentFolder)) spF.setSelection(fOpts.indexOf(currentFolder));
        lay.addView(spF);

        final EditText etBulk = new EditText(this);
        etBulk.setHint("user1:pass1:token1\nuser2:pass2:token2\nauth_token=xxxx;\n...");
        etBulk.setTextColor(Color.WHITE); etBulk.setHintTextColor(Color.parseColor("#64748B"));
        etBulk.setBackgroundResource(R.drawable.bg_input_dark);
        etBulk.setPadding(dp(10), dp(10), dp(10), dp(10));
        etBulk.setMinLines(6); etBulk.setTextSize(11.5f);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        elp.setMargins(0, dp(8), 0, dp(8)); etBulk.setLayoutParams(elp);
        lay.addView(etBulk);
        activeImportInput = etBulk;

        final CheckBox cbAutoCheck = new CheckBox(this);
        cbAutoCheck.setText("⚡ ইমপোর্টের পর অটো @Username ও Live স্ট্যাটাস বের করো");
        cbAutoCheck.setChecked(true); cbAutoCheck.setTextColor(Color.WHITE); cbAutoCheck.setTextSize(11.5f);
        lay.addView(cbAutoCheck);

        Button bPickFile = new Button(this);
        bPickFile.setText("📂 ফাইল থেকে লোড করো (.txt / .json)");
        bPickFile.setTextColor(Color.WHITE); bPickFile.setAllCaps(false);
        bPickFile.setBackgroundResource(R.drawable.bg_btn_surface);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(38));
        flp.setMargins(0, dp(6), 0, dp(6)); bPickFile.setLayoutParams(flp);
        bPickFile.setOnClickListener(v -> {
            Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            in.addCategory(Intent.CATEGORY_OPENABLE);
            in.setType("*/*");
            startActivityForResult(Intent.createChooser(in, "TXT বা JSON ফাইল সিলেক্ট করো"), REQ_IMPORT_FILE);
        });
        lay.addView(bPickFile);

        Button bGo = new Button(this);
        bGo.setText("🚀 সবগুলো ইমপোর্ট করো ✓");
        bGo.setTextColor(Color.parseColor("#060B16")); bGo.setAllCaps(false); bGo.setTypeface(null, Typeface.BOLD);
        bGo.setBackgroundResource(R.drawable.bg_btn_primary);
        bGo.setOnClickListener(v -> {
            String raw = etBulk.getText().toString().trim();
            if (raw.isEmpty()) { Toast.makeText(this, "আগে ডাটা পেস্ট করো বা ফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
            String folder = spF.getSelectedItem() != null ? spF.getSelectedItem().toString() : "X Main";
            int added = ProfileDatabase.bulkImportRawText(this, raw, folder);
            activeImportInput = null;
            dlg.dismiss();
            reloadData(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
            Toast.makeText(this, "✅ " + added + "টি প্রোফাইল ইমপোর্ট হয়েছে ✓", Toast.LENGTH_LONG).show();
            if (added > 0 && cbAutoCheck.isChecked()) {
                List<String> newIds = new ArrayList<>();
                for (int i = Math.max(0, profiles.length() - added); i < profiles.length(); i++) {
                    newIds.add(profiles.optJSONObject(i).optString("id"));
                }
                runSafeLiveChecker(newIds);
            }
        });
        lay.addView(bGo);

        sv.addView(lay);
        dlg.show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_IMPORT_FILE && res == RESULT_OK && data != null && data.getData() != null && activeImportInput != null) {
            try {
                InputStream is = getContentResolver().openInputStream(data.getData());
                if (is != null) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                    StringBuilder sb = new StringBuilder(); String l;
                    while ((l = br.readLine()) != null) sb.append(l).append("\n");
                    br.close(); is.close();
                    activeImportInput.setText(sb.toString().trim());
                    Toast.makeText(this, "📂 ফাইল লোড হয়েছে!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "❌ ফাইল পড়া যায়নি: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showBulkFolderManager() {
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        cards.add(new NeonCardDialogHelper.CardOption(
            "➕ বাল্ক ফোল্ডার তৈরি (একাধিক)",
            "একসাথে অনেকগুলো নতুন ফোল্ডার তৈরি করো",
            "ADD", "#0C3D31", "#071E19", "#10B981",
            () -> {
                final EditText et = new EditText(this); et.setHint("প্রতি লাইনে একটি ফোল্ডার:\nX VIP\nX USA\nX Ads 2"); et.setMinLines(4);
                new AlertDialog.Builder(this).setTitle("➕ বাল্ক ফোল্ডার তৈরি").setView(et).setPositiveButton("তৈরি করো ✓", (d2, w2) -> {
                    int add = 0;
                    for (String line : et.getText().toString().split("\n")) {
                        String n = line.trim();
                        if (!n.isEmpty() && !folders.contains(n)) { folders.add(n); add++; }
                    }
                    ProfileDatabase.saveFolders(this, folders); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "✓ " + add + "টি ফোল্ডার যোগ হয়েছে!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "✏️ ফোল্ডার রিনেম করো",
            "যেকোনো কাস্টম ফোল্ডারের নাম বদলাও",
            "EDIT", "#0E3554", "#081A2E", "#00E5FF",
            () -> {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) editable.add(f);
                if (editable.isEmpty()) return;
                new AlertDialog.Builder(this).setTitle("কোন ফোল্ডার রিনেম করবে?").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    final String oldN = editable.get(idx);
                    final EditText et = new EditText(this); et.setText(oldN);
                    new AlertDialog.Builder(this).setTitle("✏️ রিনেম: " + oldN).setView(et).setPositiveButton("সেভ ✓", (d3, w3) -> {
                        String nw = et.getText().toString().trim();
                        if (nw.isEmpty() || folders.contains(nw)) return;
                        folders.set(folders.indexOf(oldN), nw);
                        for (int i = 0; i < profiles.length(); i++) {
                            try { JSONObject o = profiles.getJSONObject(i); if (oldN.equals(o.optString("folder"))) { o.put("folder", nw); profiles.put(i, o); } } catch (Exception ignored) {}
                        }
                        ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                        if (oldN.equals(currentFolder)) currentFolder = nw;
                        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                        refreshAll();
                    }).setNegativeButton("বাতিল", null).show();
                }).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🗑️ ফোল্ডার ডিলিট করো",
            "কাস্টম ফোল্ডার ডিলিট করো (প্রোফাইল X Main-এ চলে যাবে)",
            "DEL", "#471435", "#220A1A", "#F43F5E",
            () -> {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f) && !"X Main".equals(f)) editable.add(f);
                if (editable.isEmpty()) { Toast.makeText(this, "ডিলিট করার মতো কাস্টম ফোল্ডার নেই!", Toast.LENGTH_SHORT).show(); return; }
                new AlertDialog.Builder(this).setTitle("🗑️ ফোল্ডার ডিলিট").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    String del = editable.get(idx);
                    folders.remove(del);
                    for (int i = 0; i < profiles.length(); i++) {
                        try { JSONObject o = profiles.getJSONObject(i); if (del.equals(o.optString("folder"))) { o.put("folder", "X Main"); profiles.put(i, o); } } catch (Exception ignored) {}
                    }
                    ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                    if (del.equals(currentFolder)) currentFolder = "All";
                    HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                    refreshAll();
                }).show();
            }
        ));
        NeonCardDialogHelper.showCardMenu(this, "📁 বাল্ক ফোল্ডার ম্যানেজার", "কাস্টম ফোল্ডার তৈরি, রিনেম ও ম্যানেজ", cards, null, null);
    }

    private void showCreateOrImportDialog() {
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView h = new TextView(this); h.setText("➕ নতুন X প্রোফাইল তৈরি / ইমপোর্ট (Unlimited)"); h.setTextColor(Color.parseColor("#00E5FF")); h.setTextSize(14f); h.setTypeface(null, Typeface.BOLD); h.setPadding(0, 0, 0, dp(8));
        lay.addView(h);

        final EditText etCount = mkIn(this, "কয়টি তৈরি করবে? (যেমন: 1, 10, 50, 200)", "1"); etCount.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etName = mkIn(this, "প্রোফাইল নাম (ঐচ্ছিক)", "");
        final EditText etSmart = mkIn(this, "ক্রেডেনশিয়াল/টোকেন পেস্ট (user:pass:token / auth_token / JSON)", "");
        etSmart.setMinLines(2);

        final Spinner spF = new Spinner(this);
        List<String> fOpts = new ArrayList<>();
        for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
        spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fOpts));
        if (!"All".equals(currentFolder) && fOpts.contains(currentFolder)) spF.setSelection(fOpts.indexOf(currentFolder));

        final CheckBox cbAutoCheck = new CheckBox(this);
        cbAutoCheck.setText("⚡ সেভের পর অটো @Username ও Live স্ট্যাটাস চেক করো"); cbAutoCheck.setChecked(ConfigStore.isAutoUserCheckEnabled(this)); cbAutoCheck.setTextColor(Color.WHITE);

        Button bCreate = new Button(this); bCreate.setText("🚀 তৈরি করো ✓"); bCreate.setTextColor(Color.parseColor("#060B16")); bCreate.setAllCaps(false); bCreate.setTypeface(null, Typeface.BOLD); bCreate.setBackgroundResource(R.drawable.bg_btn_primary);
        bCreate.setOnClickListener(v -> {
            int cnt = Math.max(1, Math.min(500, parseIntSafe(etCount.getText().toString(), 1)));
            String baseName = etName.getText().toString().trim();
            String smart = etSmart.getText().toString().trim();
            String folder = spF.getSelectedItem() != null ? spF.getSelectedItem().toString() : "X Main";

            if (smart.contains("\n") && cnt == 1) {
                int added = ProfileDatabase.bulkImportRawText(this, smart, folder);
                dlg.dismiss(); reloadData(); refreshAll();
                HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                Toast.makeText(this, "✓ " + added + "টি প্রোফাইল ইমপোর্ট হয়েছে!", Toast.LENGTH_SHORT).show();
                return;
            }

            int serial = ProfileDatabase.getNextSerial(profiles, trash);
            List<String> newIds = new ArrayList<>();
            for (int i = 0; i < cnt; i++) {
                JSONObject p = ProfileDatabase.createNewProfile(this, serial + i, folder);
                try {
                    if (!baseName.isEmpty()) p.put("name", cnt == 1 ? baseName : (baseName + " " + (i + 1)));
                    if (i == 0 && !smart.isEmpty()) CredentialParser.applyToProfile(p, CredentialParser.parseLine(smart));
                } catch (Exception ignored) {}
                profiles.put(p);
                newIds.add(p.optString("id"));
            }
            ProfileDatabase.saveProfiles(this, profiles);
            dlg.dismiss(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            Toast.makeText(this, "✓ " + cnt + "টি প্রোফাইল তৈরি হয়েছে!", Toast.LENGTH_SHORT).show();
            if (!smart.isEmpty() && cbAutoCheck.isChecked()) runSafeLiveChecker(newIds);
        });

        lay.addView(etCount); lay.addView(etName); lay.addView(etSmart); lay.addView(spF); lay.addView(cbAutoCheck); lay.addView(bCreate);
        sv.addView(lay); dlg.show();
    }

    private EditText mkIn(MainActivity c, String hint, String val) {
        EditText e = new EditText(c); e.setHint(hint); e.setText(val); e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(10), dp(8), dp(10), dp(8)); e.setTextSize(12f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, 0, dp(7)); e.setLayoutParams(lp);
        return e;
    }

    private int parseIntSafe(String s, int def) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; } }

    private void showProfileOptions(final JSONObject p) {
        final String pid = p.optString("id");
        final boolean pinned = p.optBoolean("pinned", false);
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        cards.add(new NeonCardDialogHelper.CardOption(
            pinned ? "📌 আনপিন করো" : "📌 টপে পিন করো",
            "লিস্টের সবার উপরে পিন বা আনপিন করো",
            "PIN", "#422E0B", "#1F1607", "#F59E0B",
            () -> {
                try { p.put("pinned", !pinned); ProfileDatabase.updateProfileField(this, pid, "pinned", String.valueOf(!pinned)); reloadData(); refreshAll(); HapticEngine.play(this, HapticEngine.PATTERN_TAP); } catch (Exception ignored) {}
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "⚡ Instant @User & Live Check",
            "auth_token থেকে @username বের করে LIVE/DEAD যাচাই করো",
            "LIVE", "#0C3D31", "#071E19", "#10B981",
            () -> runSafeLiveChecker(Collections.singletonList(pid))
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🍪 Full Cookie & Vault Editor",
            "টোকেন, কুকি, ইউজারনেম এডিট ও মাল্টি-সিলেক্ট কপি",
            "VAULT", "#0E3554", "#081A2E", "#00E5FF",
            () -> CookieEditorDialog.show(this, p, false, () -> { reloadData(); refreshAll(); })
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "✏️ নাম / স্টার্ট URL / জুম এডিট",
            "প্রোফাইলের নাম, ডিফল্ট লিংক এবং ভিউপোর্ট জুম বদলাও",
            "EDIT", "#142B59", "#0A1630", "#3B82F6",
            () -> {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                final EditText eN = mkIn(this, "নাম", p.optString("name"));
                final EditText eU = mkIn(this, "Start URL", p.optString("start_url", "https://x.com/home"));
                final EditText eZ = mkIn(this, "Zoom % (60-135)", String.valueOf(p.optInt("zoom_pct", ConfigStore.getDefaultZoom(this))));
                lay.addView(eN); lay.addView(eU); lay.addView(eZ);
                new AlertDialog.Builder(this).setTitle("✏️ এডিট প্রোফাইল").setView(lay).setPositiveButton("সেভ ✓", (d2, w2) -> {
                    try {
                        ProfileDatabase.updateProfileFields(this, pid, new JSONObject()
                            .put("name", eN.getText().toString().trim())
                            .put("start_url", eU.getText().toString().trim())
                            .put("zoom_pct", Math.max(60, Math.min(135, parseIntSafe(eZ.getText().toString(), 93)))));
                        reloadData(); refreshAll();
                        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "📁 ফোল্ডার পরিবর্তন করো",
            "বর্তমান ফোল্ডার: " + p.optString("folder", "X Main"),
            "MOVE", "#2E1954", "#160C2B", "#A855F7",
            () -> {
                final List<String> fOpts = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
                new AlertDialog.Builder(this).setTitle("📁 ফোল্ডার বেছে নাও").setItems(fOpts.toArray(new String[0]), (d2, idx) -> {
                    ProfileDatabase.updateProfileField(this, pid, "folder", fOpts.get(idx)); reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                }).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🎭 নতুন ডিভাইস ও UA রোটেট করো",
            "নতুন হার্ডওয়্যার সিড ও Chrome UA জেনারেট করো",
            "SEED", "#152138", "#0C1322", "#38BDF8",
            () -> {
                JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
                try {
                    ProfileDatabase.updateProfileFields(this, pid, new JSONObject().put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome")));
                    reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "🎭 নতুন UA: " + fp.optString("device_name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🧹 Nuclear Wipe (ব্যান রিসেট + সব ক্লিয়ার)",
            "কুকি ও ব্যান স্ট্যাটাস মুছে ফ্রেশ প্রোফাইল বানাও",
            "WIPE", "#471435", "#220A1A", "#EC4899",
            () -> nuclearWipeProfile(p)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🗑️ Trash-এ পাঠাও",
            "প্রোফাইলটি নিরাপদে Trash-এ সরাও",
            "TRASH", "#450A0A", "#1F0505", "#EF4444",
            () -> moveIdsToTrash(Collections.singleton(pid))
        ));

        NeonCardDialogHelper.showCardMenu(this, "⚙️ " + p.optString("name"), p.optString("device_name") + " • " + p.optString("folder"), cards, null, null);
    }

    private void showBulkActionHub() {
        if (selectedIds.isEmpty()) { Toast.makeText(this, "আগে প্রোফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        cards.add(new NeonCardDialogHelper.CardOption(
            "🚀 সিলেক্টেড রান (সর্বোচ্চ ১০ স্লট)",
            "সিলেক্ট করা প্রোফাইলগুলো আলাদা প্রসেসে ওপেন করো",
            "RUN", "#0C3D31", "#071E19", "#10B981",
            () -> launchBatchAtomic(true)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🗂️ Bulk Organize (সিলেক্টেড প্রোফাইল)",
            "সিলেক্ট করা প্রোফাইলগুলো সর্ট, রিনেম, পিন বা ডিডুপ করো",
            "ORGANIZE", "#2E1954", "#160C2B", "#A855F7",
            () -> showFolderOrganizeStudio(true)
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "⚡ Live স্ট্যাটাস ও @Username চেক",
            "সব সিলেক্টেড টোকেন থেকে @username বের করে LIVE/DEAD দেখো",
            "CHECK", "#0E3554", "#081A2E", "#00E5FF",
            () -> runSafeLiveChecker(new ArrayList<>(selectedIds))
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "📁 অন্য ফোল্ডারে মুভ করো",
            "সিলেক্ট করা প্রোফাইলগুলো পছন্দের ফোল্ডারে পাঠাও",
            "MOVE", "#422E0B", "#1F1607", "#F59E0B",
            () -> {
                final List<String> fOpts = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
                new AlertDialog.Builder(this).setTitle("কোন ফোল্ডারে নিবে?").setItems(fOpts.toArray(new String[0]), (d2, idx) -> {
                    String dst = fOpts.get(idx);
                    for (String id : selectedIds) ProfileDatabase.updateProfileField(this, id, "folder", dst);
                    reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                }).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🎭 সবার UA ও ডিভাইস রোটেট করো",
            "প্রতিটি সিলেক্টেড প্রোফাইলে ইউনিক হার্ডওয়্যার সিড দাও",
            "ROTATE", "#142B59", "#0A1630", "#3B82F6",
            () -> {
                for (String id : selectedIds) {
                    JSONObject fp = FingerprintMatrixEngine.buildIdentity(id);
                    try { ProfileDatabase.updateProfileFields(this, id, new JSONObject().put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome"))); } catch (Exception ignored) {}
                }
                reloadData(); refreshAll();
                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "📤 মাল্টি-ফরম্যাট এক্সপোর্ট",
            "user:pass:token, Token, Cookie Header বা JSON কপি",
            "EXPORT", "#152138", "#0C1322", "#38BDF8",
            () -> showMultiFormatExportDialog(getSelectedObjects())
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "📊 CSV ফাইলে এক্সপোর্ট",
            "Download/Browser_4.0_Exports ফোল্ডারে CSV সেভ করো",
            "CSV", "#0C3D31", "#071E19", "#34D399",
            () -> {
                try {
                    File f = ProfileDatabase.exportCsvToDownloads(this, getSelectedObjects());
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "📊 সেভ হয়েছে: " + f.getName(), Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🗑️ সিলেক্টেড Trash-এ পাঠাও",
            "সিলেক্ট করা সব প্রোফাইল Trash-এ সরাও",
            "TRASH", "#450A0A", "#1F0505", "#EF4444",
            () -> moveIdsToTrash(new HashSet<>(selectedIds))
        ));

        NeonCardDialogHelper.showCardMenu(this, "⚡ বাল্ক কমান্ড হাব (" + selectedIds.size() + "টি সিলেক্টেড)", "সবগুলো অপশন ৩ডি কার্ডে সাজানো", cards, null, null);
    }

    private List<JSONObject> getSelectedObjects() {
        List<JSONObject> out = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i);
            if (o != null && selectedIds.contains(o.optString("id"))) out.add(o);
        }
        return out;
    }

    private void showMultiFormatExportDialog(final List<JSONObject> list) {
        if (list.isEmpty()) return;
        String[][] fmts = {
            {"user:pass:authtoken", "কম্বো ফরম্যাট কপি", "UPT", "#0E3554", "#081A2E", "#00E5FF"},
            {"auth_token=xxx;", "হেডার টোকেন কপি", "TOKEN", "#0C3D31", "#071E19", "#10B981"},
            {"Raw Token Only", "শুধু টোকেন স্ট্রিং কপি", "RAW_TOKEN", "#422E0B", "#1F1607", "#F59E0B"},
            {"Full Cookie Header", "সম্পূর্ণ কুকি হেডার কপি", "COOKIE_HEADER", "#2E1954", "#160C2B", "#A855F7"},
            {"Full JSON Backup", "সম্পূর্ণ JSON ব্যাকআপ কপি", "JSON", "#142B59", "#0A1630", "#3B82F6"}
        };
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (final String[] f : fmts) {
            cards.add(new NeonCardDialogHelper.CardOption(f[0], f[1], "COPY", f[3], f[4], f[5], () -> copyClip(f[0], ProfileDatabase.exportMultiFormat(list, f[2]))));
        }
        NeonCardDialogHelper.showCardMenu(this, "📤 এক্সপোর্ট ফরম্যাট (" + list.size() + " প্রোফাইল)", "যেকোনো কার্ডে ট্যাপ করলেই কপি হবে", cards, null, null);
    }

    private void runSafeLiveChecker(final List<String> targetIds) {
        if (targetIds.isEmpty()) return;
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "⚡ Token থেকে @username ও Live চেক চলছে (" + targetIds.size() + "টি)...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int liveC = 0, deadC = 0;
            for (String id : targetIds) {
                JSONObject p = null;
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i);
                    if (o != null && id.equals(o.optString("id"))) { p = o; break; }
                }
                if (p == null) continue;
                AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(p.optString("auth_token"), p.optString("x_user"));
                try {
                    JSONObject upd = new JSONObject().put("x_status", res.status);
                    if (!res.username.isEmpty()) {
                        upd.put("x_user", res.username);
                        if (p.optString("name", "").startsWith("X-PRO")) upd.put("name", "@" + res.username);
                    }
                    ProfileDatabase.updateProfileFields(getApplicationContext(), id, upd);
                    if ("LIVE".equals(res.status)) liveC++; else if ("SUSPENDED".equals(res.status)) deadC++;
                } catch (Exception ignored) {}
                try { Thread.sleep(250); } catch (InterruptedException ignored) {}
            }
            final int fl = liveC, fd = deadC;
            handler.post(() -> {
                reloadData(); refreshAll();
                if (fd > 0) HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_SUSPENDED);
                else if (fl > 0) HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_EDIT_SAVE);
                Toast.makeText(MainActivity.this, "⚡ চেক সম্পন্ন: " + fl + " Live • " + fd + " Suspended", Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private void moveIdsToTrash(Set<String> ids) {
        JSONArray keep = new JSONArray();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            if (ids.contains(o.optString("id"))) {
                SlotManager.stopAndGetSlot(this, o.optString("id"));
                trash.put(o);
            } else keep.put(o);
        }
        profiles = keep;
        ProfileDatabase.saveProfiles(this, profiles);
        ProfileDatabase.saveTrash(this, trash);
        selectedIds.clear(); selectMode = false;
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
        Toast.makeText(this, "🗑️ Trash-এ পাঠানো হয়েছে", Toast.LENGTH_SHORT).show();
    }

    private void showTrashManagerDialog() {
        if (trash.length() == 0) { Toast.makeText(this, "Trash একদম খালি!", Toast.LENGTH_SHORT).show(); return; }
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (int i = 0; i < trash.length(); i++) {
            final int idx = i;
            final JSONObject item = trash.optJSONObject(i);
            String u = item.optString("x_user", "");
            cards.add(new NeonCardDialogHelper.CardOption(
                "♻️ " + item.optString("name") + (u.isEmpty() ? "" : (" (@" + u + ")")),
                "ফোল্ডার: " + item.optString("folder", "X Main") + " • ট্যাপ করলে প্রোফাইলে রিস্টোর হবে",
                "RESTORE", "#471435", "#220A1A", "#FB7185",
                () -> {
                    JSONArray nextT = new JSONArray();
                    for (int j = 0; j < trash.length(); j++) if (j != idx) nextT.put(trash.optJSONObject(j));
                    trash = nextT;
                    if (item != null) profiles.put(item);
                    ProfileDatabase.saveProfiles(this, profiles);
                    ProfileDatabase.saveTrash(this, trash);
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    refreshAll();
                    Toast.makeText(this, "♻️ রিস্টোর হয়েছে ✓", Toast.LENGTH_SHORT).show();
                }
            ));
        }
        NeonCardDialogHelper.showCardMenu(
            this,
            "🗑️ Trash Vault (" + trash.length() + "টি প্রোফাইল)",
            "যেকোনো কার্ডে ট্যাপ করলে রিস্টোর হবে",
            cards,
            "🔥 সব স্থায়ী ডিলিট",
            () -> {
                trash = new JSONArray();
                ProfileDatabase.saveTrash(this, trash);
                refreshAll();
                Toast.makeText(this, "🔥 Trash খালি করা হয়েছে", Toast.LENGTH_SHORT).show();
            }
        );
    }

    private void showGlobalDedupHistoryDialog() {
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
                h.optString("url") + " • [" + h.optString("profile") + " • " + h.optString("time") + "]",
                h.optInt("visits", 1) + "x",
                "#0E3554", "#081A2E", "#00E5FF",
                () -> copyClip("History URL", h.optString("url"))
            ));
        }
        NeonCardDialogHelper.showCardMenu(this, "🕒 Chrome/GoLogin History (" + hist.length() + " Unique)", "ট্যাপ করলে লিংক কপি হবে", cards, "🗑️ ক্লিয়ার", () -> {
            HistoryManager.clearHistory(this);
            Toast.makeText(this, "🗑️ হিস্ট্রি ক্লিয়ার হয়েছে!", Toast.LENGTH_SHORT).show();
        });
    }

    private void showBookmarkletVaultManager() {
        final JSONArray bms = ProfileDatabase.loadBookmarklets(this);
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        for (int i = 0; i < bms.length(); i++) {
            final int idx = i;
            final JSONObject item = bms.optJSONObject(i);
            cards.add(new NeonCardDialogHelper.CardOption(
                "🔖 " + item.optString("name"),
                "এডিট, কপি বা ডিলিট করতে ট্যাপ করো",
                "MANAGE", "#142B59", "#0A1630", "#3B82F6",
                () -> {
                    List<NeonCardDialogHelper.CardOption> subCards = new ArrayList<>();
                    subCards.add(new NeonCardDialogHelper.CardOption("✏️ এডিট করো", "নাম বা JavaScript কোড পরিবর্তন করো", "EDIT", "#0E3554", "#081A2E", "#00E5FF", () -> {
                        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                        final EditText eN = mkIn(this, "নাম", item.optString("name"));
                        final EditText eC = mkIn(this, "কোড", item.optString("code")); eC.setMinLines(4);
                        lay.addView(eN); lay.addView(eC);
                        new AlertDialog.Builder(this).setTitle("✏️ এডিট Script").setView(lay).setPositiveButton("সেভ ✓", (d3, w3) -> {
                            try {
                                item.put("name", eN.getText().toString().trim()); item.put("code", eC.getText().toString().trim());
                                bms.put(idx, item); ProfileDatabase.saveBookmarklets(this, bms);
                                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                            } catch (Exception ignored) {}
                        }).setNegativeButton("বাতিল", null).show();
                    }));
                    subCards.add(new NeonCardDialogHelper.CardOption("📋 কোড কপি করো", "ক্লিপবোর্ডে স্ক্রিপ্ট কপি করো", "COPY", "#422E0B", "#1F1607", "#F59E0B", () -> copyClip(item.optString("name"), item.optString("code"))));
                    subCards.add(new NeonCardDialogHelper.CardOption("🗑️ ডিলিট করো", "ভল্ট থেকে স্থায়ীভাবে মুছে ফেলো", "DEL", "#450A0A", "#1F0505", "#EF4444", () -> {
                        bms.remove(idx); ProfileDatabase.saveBookmarklets(this, bms);
                        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                        Toast.makeText(this, "🗑️ ডিলিট হয়েছে!", Toast.LENGTH_SHORT).show();
                    }));
                    NeonCardDialogHelper.showCardMenu(this, "🔖 " + item.optString("name"), "অ্যাকশন বেছে নাও", subCards, null, null);
                }
            ));
        }
        NeonCardDialogHelper.showCardMenu(this, "🔖 Bookmarklet Vault (" + bms.length() + "টি)", "নিরাপদ ম্যানেজমেন্ট হাব", cards, "➕ নতুন যোগ", () -> {
            LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
            final EditText eN = mkIn(this, "স্ক্রিপ্টের নাম", "");
            final EditText eC = mkIn(this, "JavaScript / javascript:(...) কোড", ""); eC.setMinLines(4);
            lay.addView(eN); lay.addView(eC);
            new AlertDialog.Builder(this).setTitle("➕ নতুন Custom Script").setView(lay).setPositiveButton("সেভ ✓", (d2, w2) -> {
                try {
                    bms.put(new JSONObject().put("name", eN.getText().toString().trim()).put("code", eC.getText().toString().trim()));
                    ProfileDatabase.saveBookmarklets(this, bms);
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "✓ সেভ হয়েছে!", Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        });
    }

    private void renderMotivationTab() {
        motivationContainer.removeAllViews();
        int pts = DailyPointsEngine.getTodayPoints(this), tgt = DailyPointsEngine.getDailyTarget(this);

        LinearLayout pCard = new LinearLayout(this); pCard.setOrientation(LinearLayout.VERTICAL);
        pCard.setBackgroundResource(R.drawable.bg_card_cyan); pCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.setMargins(0, 0, 0, dp(10)); pCard.setLayoutParams(plp);

        TextView tRank = new TextView(this);
        tRank.setText("🏆 " + DailyPointsEngine.getRankBadge(this) + " • স্ট্রিক: " + DailyPointsEngine.getStreakDays(this) + " দিন • আজকের পয়েন্ট: " + pts + "/" + tgt);
        tRank.setTextColor(Color.WHITE); tRank.setTextSize(12.5f); tRank.setTypeface(null, Typeface.BOLD);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(tgt); pb.setProgress(Math.min(tgt, pts));
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8));
        pblp.setMargins(0, dp(6), 0, dp(6)); pb.setLayoutParams(pblp);

        TextView tLife = new TextView(this);
        tLife.setText("⭐ লাইফটাইম পয়েন্ট: " + DailyPointsEngine.getLifetimePoints(this) + " pts");
        tLife.setTextColor(Color.parseColor("#FDE68A")); tLife.setTextSize(11f);
        pCard.addView(tRank); pCard.addView(pb); pCard.addView(tLife);
        motivationContainer.addView(pCard);

        LinearLayout qCard = new LinearLayout(this); qCard.setOrientation(LinearLayout.VERTICAL);
        qCard.setBackgroundResource(R.drawable.bg_card_gold); qCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        qlp.setMargins(0, 0, 0, dp(10)); qCard.setLayoutParams(qlp);

        TextView tQH = new TextView(this); tQH.setText("🔥 ১০,৮০০+ ফায়ার মোটিভেশন ভল্ট"); tQH.setTextColor(Color.parseColor("#FDE68A")); tQH.setTextSize(12f); tQH.setTypeface(null, Typeface.BOLD);
        final TextView tQuote = new TextView(this); tQuote.setText(MotivationEngine.getCurrentOrIdleQuote(this));
        tQuote.setTextColor(Color.WHITE); tQuote.setTextSize(14f); tQuote.setPadding(0, dp(8), 0, dp(10));

        Button bNext = new Button(this); bNext.setText("⚡ নতুন ফায়ার ডোজ (+১০ পয়েন্ট) 🔥"); bNext.setTextColor(Color.parseColor("#060B16")); bNext.setAllCaps(false); bNext.setTypeface(null, Typeface.BOLD);
        bNext.setBackgroundResource(R.drawable.bg_btn_primary);
        bNext.setOnClickListener(v -> {
            HapticEngine.play(this, v, HapticEngine.PATTERN_FUNNY);
            tQuote.setText(MotivationEngine.advanceQuoteOnRead(this, true));
            refreshAll();
        });
        qCard.addView(tQH); qCard.addView(tQuote); qCard.addView(bNext);
        motivationContainer.addView(qCard);

        long earned = MotivationEngine.getBdtEarned(this), goal = MotivationEngine.getBdtGoal(this);
        LinearLayout bCard = new LinearLayout(this); bCard.setOrientation(LinearLayout.VERTICAL);
        bCard.setBackgroundResource(R.drawable.bg_card_emerald); bCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView tB = new TextView(this); tB.setText("💰 ইনকাম ট্র্যাকার: ৳" + earned + " / ৳" + goal);
        tB.setTextColor(Color.WHITE); tB.setTextSize(13f); tB.setTypeface(null, Typeface.BOLD);
        Button bAddBdt = new Button(this); bAddBdt.setText("➕ নতুন ইনকাম যোগ করো (+৫০ পয়েন্ট)"); bAddBdt.setTextColor(Color.parseColor("#060B16")); bAddBdt.setAllCaps(false); bAddBdt.setTypeface(null, Typeface.BOLD);
        bAddBdt.setBackgroundResource(R.drawable.bg_btn_cyan);
        bAddBdt.setOnClickListener(v -> {
            final EditText et = mkIn(this, "কত টাকা ইনকাম হইছে? (BDT)", "1000"); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("💰 ইনকাম লগ করো").setView(et).setPositiveButton("যোগ করো ✓", (d, w) -> {
                MotivationEngine.addBdt(this, parseIntSafe(et.getText().toString(), 0));
                HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                renderMotivationTab(); refreshAll();
            }).setNegativeButton("বাতিল", null).show();
        });
        bCard.addView(tB); bCard.addView(bAddBdt);
        motivationContainer.addView(bCard);
    }

    private void renderControlHubTab() {
        controlHubContainer.removeAllViews();
        ThemeMorphEngine.ThemeSpec curTheme = ThemeMorphEngine.getActiveTheme(this);
        String curFont = ThemeMorphEngine.FONT_NAMES[ConfigStore.getFontIndex(this) % ThemeMorphEngine.FONT_NAMES.length];

        TextView title = new TextView(this);
        title.setText("⚙️ Global Settings & 18,432+ 3D Chameleon Hub");
        title.setTextColor(curTheme.accent1); title.setTextSize(14.5f); title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(10));
        controlHubContainer.addView(title);

        addSettingCard("🎭 Chameleon 30-Min Engine (" + ThemeMorphEngine.getTotalPresetCount() + "+ Presets)",
            "সক্রিয়: " + curTheme.name + "\nফন্ট: " + curFont + " • " + ThemeMorphEngine.getRemainingMorphMinutesText(this),
            R.drawable.bg_card_highlight,
            "🎲 Morph Now!",
            v -> {
                ThemeMorphEngine.ThemeSpec next = ThemeMorphEngine.morphNow(this);
                HapticEngine.play(this, v, HapticEngine.PATTERN_MORPH);
                applyThemeAndFont();
                refreshAll();
                renderControlHubTab();
                Toast.makeText(this, "🎭 নতুন থিম: " + next.name, Toast.LENGTH_SHORT).show();
            });

        addSettingCard("🎨 থিম বেস, ফন্ট ও ৩০-মিনিট অটো-চেঞ্জ",
            "২৪টি 3D/Hacker/Light বেস প্যালেট × ১২ অ্যাকসেন্ট × ৮ জিওমেট্রি × ৮ ফন্ট = ১৮,৪৩২+ প্রিসেট",
            R.drawable.bg_card_purple,
            "কাস্টমাইজ",
            v -> showThemeAndFontDialog());

        boolean dj = ConfigStore.isDjLightingEnabled(this);
        addSettingCard("🎛️ Full-Screen 3D DJ Corner & Card Lighting",
            dj ? "ON — সব কোণায় ও কার্ডে নিওন DJ লাইট জ্বলছে-নিভছে ✨" : "OFF — বন্ধ আছে",
            R.drawable.bg_card_pink,
            dj ? "ON ✓" : "OFF",
            v -> { ConfigStore.setDjLightingEnabled(this, !dj); applyThemeAndFont(); renderControlHubTab(); });

        addSettingCard("🗂️ Folder-Scoped Organize [" + currentFolder + "]",
            "বর্তমান ফোল্ডারে সর্ট, সিরিয়াল, পিন, ডুপ্লিকেট ক্লিন ও রিনেম করো",
            R.drawable.bg_card_cyan,
            "Organize",
            v -> showFolderOrganizeStudio(false));

        addSettingCard("🔖 Bookmarklet Vault (Safe Edit/Delete)",
            "প্রোফাইলের ভেতর থেকে ডিলিট বন্ধ রাখা হয়েছে — এখান থেকে নিরাপদে ম্যানেজ করো",
            R.drawable.bg_card_blue,
            "ম্যানেজ",
            v -> showBookmarkletVaultManager());

        addSettingCard("📥 Bulk Import (Unlimited আইডি / টোকেন / JSON)",
            "একসাথে শত শত আইডি ইমপোর্ট + অটো @username ও Live চেক",
            R.drawable.bg_card_gold,
            "Import",
            v -> showBulkImportDialog());

        addSettingCard("📤 Multi-Format Bulk Export",
            "user:pass:token, Cookie Header, Raw Token বা JSON কপি",
            R.drawable.bg_card_emerald,
            "Export",
            v -> {
                List<JSONObject> all = new ArrayList<>();
                for (int i = 0; i < profiles.length(); i++) all.add(profiles.optJSONObject(i));
                showMultiFormatExportDialog(all);
            });

        addSettingCard("🕒 Deduplicated History (" + HistoryManager.loadHistory(this).length() + " Unique)",
            "একই লিংক হাজার বার ডুপ্লিকেট না হয়ে ভিজিট কাউন্টসহ অর্গানাইজড থাকে",
            R.drawable.bg_card_cyan,
            "দেখো",
            v -> showGlobalDedupHistoryDialog());

        boolean mv = ConfigStore.isMultiViewEnabled(this);
        addSettingCard("🪟 Dual Multi-View (২ স্ক্রিনে X)",
            mv ? "চালু আছে — প্রতি প্রোফাইলে ২টি X ভিউ একসাথে খুলবে" : "বন্ধ আছে — চালু করলে উপরে X ও নিচে X Ads চলবে",
            R.drawable.bg_card_cyan,
            mv ? "ON ✓" : "OFF",
            v -> { ConfigStore.setMultiViewEnabled(this, !mv); renderControlHubTab(); });

        boolean fm = ConfigStore.isFullMasking(this);
        addSettingCard("🛡️ Stealth Level (Clean Native vs 12-Vector)",
            fm ? "12-Vector Full Spoof চালু" : "Clean Native Mode চালু (ব্যান-সেফ রিকমেন্ডেড)",
            R.drawable.bg_card_emerald,
            fm ? "12-Vector" : "Clean",
            v -> { ConfigStore.setFullMasking(this, !fm); renderControlHubTab(); });

        int zm = ConfigStore.getDefaultZoom(this);
        addSettingCard("🔍 Default Viewport Zoom & Start URL",
            "Zoom: " + zm + "% • URL: " + ConfigStore.getDefaultStartUrl(this),
            R.drawable.bg_card_gold,
            "এডিট",
            v -> {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                final EditText eZ = mkIn(this, "Default Zoom % (60-135)", String.valueOf(zm)); eZ.setInputType(InputType.TYPE_CLASS_NUMBER);
                final EditText eU = mkIn(this, "Default Start URL", ConfigStore.getDefaultStartUrl(this));
                lay.addView(eZ); lay.addView(eU);
                new AlertDialog.Builder(this).setTitle("🔍 Zoom ও Start URL").setView(lay).setPositiveButton("সেভ ✓", (d, w) -> {
                    ConfigStore.setDefaultZoom(this, parseIntSafe(eZ.getText().toString(), 93));
                    ConfigStore.setDefaultStartUrl(this, eU.getText().toString().trim());
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    renderControlHubTab();
                }).setNegativeButton("বাতিল", null).show();
            });

        boolean hap = ConfigStore.isHapticEnabled(this);
        addSettingCard("📳 Multi-Pattern Haptic Vibration",
            hap ? "ON — এডিট, ডিলিট, ফানি ও ব্যান অ্যালার্টে আলাদা ভাইব্রেশন" : "OFF — ভাইব্রেশন বন্ধ",
            R.drawable.bg_card_purple,
            hap ? "ON ✓" : "OFF",
            v -> {
                ConfigStore.setHapticEnabled(this, !hap);
                if (!hap) HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                renderControlHubTab();
            });

        addSettingCard("☁️ Firebase Cloud Backup & Restore [Optional]",
            FirebaseBackupManager.getDbUrl(this).isEmpty() ? "ঐচ্ছিক — কনফিগার না করলে কোনো প্রভাব ফেলবে না" : "কানেক্টেড: " + FirebaseBackupManager.getDbUrl(this),
            R.drawable.bg_card_blue,
            "কনফিগার",
            v -> showFirebaseBackupDialog());

        addSettingCard("✈️ SIM Airplane Mode IP রোটেশন",
            "এক ক্লিকে Airplane Mode ON/OFF করে ফ্রেশ মোবাইল IP নাও",
            R.drawable.bg_card_emerald,
            "Settings",
            v -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} });
    }

    private void showThemeAndFontDialog() {
        List<NeonCardDialogHelper.CardOption> cards = new ArrayList<>();
        cards.add(new NeonCardDialogHelper.CardOption(
            "🔄 ৩০ মিনিট পর পর Auto-Morph: " + (ConfigStore.isAutoMorph30Min(this) ? "ON ✓" : "OFF"),
            "প্রতি আধা ঘণ্টায় ১৮,৪৩২+ প্রিসেট থেকে অটো নতুন লুক",
            "TOGGLE", "#0E3554", "#081A2E", "#00E5FF",
            () -> { ConfigStore.setAutoMorph30Min(this, !ConfigStore.isAutoMorph30Min(this)); renderControlHubTab(); }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🎲 এখনই র‍্যান্ডম Morph করো!",
            "তাৎক্ষণিক নতুন 3D থিম, কালার, জিওমেট্রি ও ফন্ট অ্যাপ্লাই করো",
            "MORPH", "#2E1954", "#160C2B", "#A855F7",
            () -> { ThemeMorphEngine.morphNow(this); HapticEngine.play(this, HapticEngine.PATTERN_MORPH); applyThemeAndFont(); refreshAll(); renderControlHubTab(); }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🎨 ২৪টি বেস 3D / Hacker / Light প্যালেট বাছাই",
            "পছন্দের ডার্ক হ্যাকার বা ক্লিন লাইট থিম বেছে নাও",
            "24 PALETTES", "#0C3D31", "#071E19", "#10B981",
            () -> {
                String[] tNames = new String[ThemeMorphEngine.BASE_PALETTES.length];
                for (int i = 0; i < ThemeMorphEngine.BASE_PALETTES.length; i++) tNames[i] = (i + 1) + ". " + ThemeMorphEngine.BASE_PALETTES[i][0];
                new AlertDialog.Builder(this).setTitle("🎨 বেস প্যালেট সিলেক্ট করো").setItems(tNames, (d2, idx) -> {
                    ConfigStore.setThemeSeed(this, idx);
                    ConfigStore.setLastMorphMs(this, System.currentTimeMillis());
                    HapticEngine.play(this, HapticEngine.PATTERN_MORPH);
                    applyThemeAndFont(); refreshAll(); renderControlHubTab();
                }).show();
            }
        ));
        cards.add(new NeonCardDialogHelper.CardOption(
            "🔤 ৮টি প্রিমিয়াম ফন্ট স্টাইল বাছাই",
            "সম্পূর্ণ অ্যাপের ফন্ট পরিবর্তন করো",
            "8 FONTS", "#422E0B", "#1F1607", "#F59E0B",
            () -> {
                new AlertDialog.Builder(this).setTitle("🔤 ফন্ট সিলেক্ট করো").setItems(ThemeMorphEngine.FONT_NAMES, (d2, idx) -> {
                    ConfigStore.setFontIndex(this, idx);
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    applyThemeAndFont(); refreshAll(); renderControlHubTab();
                }).show();
            }
        ));
        NeonCardDialogHelper.showCardMenu(this, "🎭 18,432+ Chameleon Theme Studio", "প্রতি ৩০ মিনিটে অটো-মরফিং ইঞ্জিন", cards, null, null);
    }

    private void showFirebaseBackupDialog() {
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(12), dp(14), dp(12));
        final EditText eUrl = mkIn(this, "Firebase Realtime DB URL (https://xxx.firebaseio.com)", FirebaseBackupManager.getDbUrl(this));
        final EditText eSec = mkIn(this, "Database Secret / Auth Token (ঐচ্ছিক)", FirebaseBackupManager.getAuthSecret(this));
        lay.addView(eUrl); lay.addView(eSec);

        new AlertDialog.Builder(this).setTitle("☁️ Optional Firebase Backup & Restore").setView(lay)
            .setPositiveButton("⬆️ Backup Now", (d, w) -> {
                FirebaseBackupManager.setDbUrl(this, eUrl.getText().toString());
                FirebaseBackupManager.setAuthSecret(this, eSec.getText().toString());
                Toast.makeText(this, "☁️ ব্যাকআপ আপলোড হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String res = FirebaseBackupManager.backupNow(getApplicationContext());
                    handler.post(() -> {
                        HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(MainActivity.this, res, Toast.LENGTH_LONG).show();
                        renderControlHubTab();
                    });
                }).start();
            })
            .setNeutralButton("⬇️ Restore Now", (d, w) -> {
                FirebaseBackupManager.setDbUrl(this, eUrl.getText().toString());
                FirebaseBackupManager.setAuthSecret(this, eSec.getText().toString());
                Toast.makeText(this, "☁️ রিস্টোর হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String res = FirebaseBackupManager.restoreNow(getApplicationContext());
                    handler.post(() -> {
                        reloadData(); refreshAll(); renderControlHubTab();
                        HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_FUNNY);
                        Toast.makeText(MainActivity.this, res, Toast.LENGTH_LONG).show();
                    });
                }).start();
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    private void addSettingCard(String title, String sub, int bgRes, String btnTxt, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(android.view.Gravity.CENTER_VERTICAL);
        c.setBackgroundResource(bgRes); c.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8)); c.setLayoutParams(lp);

        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(12.2f); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(10.2f); t2.setPadding(0, dp(2), 0, 0);
        col.addView(t1); col.addView(t2);

        Button b = new Button(this); b.setText(btnTxt); b.setTextColor(Color.parseColor("#060B16")); b.setAllCaps(false); b.setTextSize(11f); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_cyan);
        b.setOnClickListener(v -> { bounce(v); click.onClick(v); });

        c.addView(col); c.addView(b);
        controlHubContainer.addView(c);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(morphWatcher);
        if (djAnimator != null) djAnimator.cancel();
        super.onDestroy();
    }
}

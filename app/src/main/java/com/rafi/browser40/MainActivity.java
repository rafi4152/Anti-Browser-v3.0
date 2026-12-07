package com.rafi.browser40;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private View viewProfiles, viewMotivation, viewControlHub, bulkActionBar;
    private LinearLayout folderStrip, motivationContainer, controlHubContainer;
    private TextView tvEngineBadge, tvTrashCount, tvBulkLabel, tvStatTotal, tvStatRunning, tvStatLive, tvStatBanned;
    private Button btnBulkHub;
    private RecyclerView rvProfiles;
    private ProfileAdapter adapter;

    private JSONArray profiles = new JSONArray(), trash = new JSONArray();
    private List<String> folders = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();

    private String currentFolder = "All", searchQuery = "", statusFilter = "ALL";
    private boolean selectMode = false;
    private int activeTab = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(60).withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(85).start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✅", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewProfiles = findViewById(R.id.viewProfiles);
        viewMotivation = findViewById(R.id.viewMotivation);
        viewControlHub = findViewById(R.id.viewControlHub);
        bulkActionBar = findViewById(R.id.bulkActionBar);
        folderStrip = findViewById(R.id.folderStrip);
        motivationContainer = findViewById(R.id.motivationContainer);
        controlHubContainer = findViewById(R.id.controlHubContainer);

        tvEngineBadge = findViewById(R.id.tvEngineBadge);
        tvTrashCount = findViewById(R.id.tvTrashCount);
        tvBulkLabel = findViewById(R.id.tvBulkLabel);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatRunning = findViewById(R.id.tvStatRunning);
        tvStatLive = findViewById(R.id.tvStatLive);
        tvStatBanned = findViewById(R.id.tvStatBanned);
        btnBulkHub = findViewById(R.id.btnBulkHub);
        rvProfiles = findViewById(R.id.rvProfiles);

        rvProfiles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProfileAdapter(this, new ProfileAdapter.Listener() {
            @Override public void onLaunch(JSONObject p) { launchSingleProfile(p); }
            @Override public void onStop(JSONObject p) { stopSingleProfile(p); }
            @Override public void onMore(JSONObject p) { showProfileOptions(p); }
            @Override public void onToggleSelect(String pid, boolean ch) {
                if (ch) selectedIds.add(pid); else selectedIds.remove(pid);
                btnBulkHub.setText("⚡ বাল্ক অ্যাকশন (" + selectedIds.size() + ")");
            }
            @Override public void onLongPress(String pid) {
                selectMode = true; selectedIds.add(pid); refreshAll();
            }
        });
        rvProfiles.setAdapter(adapter);

        // Top & Bulk Controls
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
        findViewById(R.id.btnBulkLaunch10).setOnClickListener(v -> { bounce(v); launchBatchUpTo10(true); });
        btnBulkHub.setOnClickListener(v -> { bounce(v); showBulkActionHub(); });

        // Stats filter taps
        findViewById(R.id.statTotal).setOnClickListener(v -> { statusFilter = "ALL"; refreshAll(); });
        findViewById(R.id.statRunning).setOnClickListener(v -> showActiveSlotsDialog());
        findViewById(R.id.statLive).setOnClickListener(v -> { statusFilter = "LIVE"; refreshAll(); });
        findViewById(R.id.statBanned).setOnClickListener(v -> { statusFilter = "SUSPENDED"; refreshAll(); });

        // Search + Bulk Folders + Quick Launch 10
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { searchQuery = s.toString().trim().toLowerCase(); bindRecycler(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        findViewById(R.id.btnFolderManager).setOnClickListener(v -> { bounce(v); showBulkFolderManager(); });
        findViewById(R.id.btnQuickRun10).setOnClickListener(v -> { bounce(v); launchBatchUpTo10(false); });

        // Bottom Navigation
        findViewById(R.id.navProfiles).setOnClickListener(v -> { bounce(v); switchTab(0); });
        findViewById(R.id.navMotivation).setOnClickListener(v -> { bounce(v); switchTab(1); });
        findViewById(R.id.fabCreate).setOnClickListener(v -> { bounce(v); showCreateOrImportDialog(); });
        findViewById(R.id.navControlHub).setOnClickListener(v -> { bounce(v); switchTab(2); });

        askNonIntrusivePermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadData();
        if (profiles.length() == 0) {
            for (int i = 1; i <= 3; i++) profiles.put(ProfileDatabase.createNewProfile(this, i, "X Main"));
            ProfileDatabase.saveProfiles(this, profiles);
        }
        refreshAll();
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
        boolean crom = CromiteBridge.isCromiteBrowserInstalled(this) || CromiteBridge.isCromiteWebViewInstalled(this);
        String mv = ConfigStore.isMultiViewEnabled(this) ? "DualView ON" : "SingleView";
        tvEngineBadge.setText((crom ? "🛡️ Cromite Ready • " : "⚡ Hardened Chromium • ") + mv);
        tvTrashCount.setText(String.valueOf(trash.length()));
        tvBulkLabel.setText(selectMode ? "✕" : "Bulk");
        bulkActionBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        btnBulkHub.setText("⚡ বাল্ক অ্যাকশন (" + selectedIds.size() + ")");

        int tot = profiles.length(), live = 0, dead = 0;
        for (int i = 0; i < tot; i++) {
            String st = profiles.optJSONObject(i).optString("x_status", "NEW");
            if ("LIVE".equals(st)) live++; else if ("SUSPENDED".equals(st) || "DEAD".equals(st)) dead++;
        }
        tvStatTotal.setText(String.valueOf(tot));
        tvStatRunning.setText(SlotManager.count() + "/10");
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
            b.setText(f); b.setAllCaps(false); b.setTextSize(11.5f);
            b.setTextColor(act ? Color.parseColor("#060B16") : Color.WHITE);
            b.setBackgroundResource(act ? R.drawable.bg_btn_cyan : R.drawable.bg_btn_surface);
            b.setPadding(dp(12), dp(4), dp(12), dp(4));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34));
            lp.setMargins(0, 0, dp(6), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> { bounce(v); currentFolder = f; refreshAll(); });
            folderStrip.addView(b);
        }
    }

    private List<JSONObject> getFilteredProfiles() {
        List<JSONObject> out = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            if (!"All".equals(currentFolder) && !currentFolder.equals(o.optString("folder", "X Main"))) continue;
            String st = o.optString("x_status", "NEW");
            if ("LIVE".equals(statusFilter) && !"LIVE".equals(st)) continue;
            if ("SUSPENDED".equals(statusFilter) && !"SUSPENDED".equals(st) && !"DEAD".equals(st)) continue;
            if (!searchQuery.isEmpty()) {
                String hay = (o.optString("name") + " " + o.optString("x_user") + " " + o.optString("note")).toLowerCase();
                if (!hay.contains(searchQuery)) continue;
            }
            out.add(o);
        }
        return out;
    }

    private void bindRecycler() {
        adapter.submitData(getFilteredProfiles(), selectMode, selectedIds);
    }

    private void launchSingleProfile(JSONObject p) {
        if (ConfigStore.isUseCromiteCustomTabs(this) && CromiteBridge.isCromiteBrowserInstalled(this)) {
            CromiteBridge.openInCromiteCustomTab(this, p.optString("start_url", "https://x.com/home"));
            return;
        }
        int slot = SlotManager.allocateSlot(this, p);
        if (slot < 1) {
            Toast.makeText(this, "⚠️ সর্বোচ্চ ১০টি স্লট চালু আছে — আগে একটা ⏹ বন্ধ করো!", Toast.LENGTH_LONG).show();
            return;
        }
        Intent in = new Intent(this, SlotManager.getSlotClass(slot));
        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        in.putExtra("profile_json", p.toString());
        startActivity(in);
    }

    private void stopSingleProfile(JSONObject p) {
        int s = SlotManager.stopAndGetSlot(p.optString("id"));
        if (s > 0) {
            Intent stp = new Intent(this, SlotManager.getSlotClass(s));
            stp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            stp.putExtra("force_stop", true);
            try { startActivity(stp); } catch (Exception ignored) {}
        }
        refreshAll();
        Toast.makeText(this, "⏹️ বন্ধ হয়েছে: " + p.optString("name"), Toast.LENGTH_SHORT).show();
    }

    // 1-CLICK BATCH LAUNCH (UP TO 10 ISOLATED SLOTS SEQUENTIALLY!)
    private void launchBatchUpTo10(boolean onlySelected) {
        List<JSONObject> targets = new ArrayList<>();
        for (JSONObject o : getFilteredProfiles()) {
            if (onlySelected && !selectedIds.contains(o.optString("id"))) continue;
            if (!SlotManager.isRunning(o.optString("id"))) targets.add(o);
            if (targets.size() >= (10 - SlotManager.count())) break;
        }
        if (targets.isEmpty()) {
            Toast.makeText(this, "⚠️ রান করার মতো ফাঁকা স্লট বা প্রোফাইল নেই!", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "🚀 " + targets.size() + "টি প্রোফাইল আলাদা স্লটে চালু হচ্ছে...", Toast.LENGTH_LONG).show();
        for (int i = 0; i < targets.size(); i++) {
            final JSONObject prof = targets.get(i);
            handler.postDelayed(() -> launchSingleProfile(prof), i * 450L);
        }
    }

    private void showActiveSlotsDialog() {
        final List<JSONObject> run = SlotManager.getRunningList();
        if (run.isEmpty()) { Toast.makeText(this, "কোনো স্লট চালু নেই!", Toast.LENGTH_SHORT).show(); return; }
        String[] labels = new String[run.size()];
        for (int i = 0; i < run.size(); i++) labels[i] = "🟢 " + run.get(i).optString("name") + " (" + run.get(i).optString("last_opened") + ")";
        new AlertDialog.Builder(this).setTitle("🟢 অ্যাক্টিভ স্লট (" + run.size() + "/10)")
            .setItems(labels, (d, w) -> launchSingleProfile(run.get(w)))
            .setNeutralButton("⏹️ সব বন্ধ করো", (d, w) -> { SlotManager.stopAll(); refreshAll(); })
            .setNegativeButton("বন্ধ", null).show();
    }

    // COMPLETE BULK FOLDER MANAGER
    private void showBulkFolderManager() {
        String[] opts = { "➕ বাল্ক ফোল্ডার তৈরি (একাধিক একসাথে)", "✏️ ফোল্ডার রিনেম করো", "🗑️ খালি ফোল্ডার ডিলিট করো" };
        new AlertDialog.Builder(this).setTitle("📁 বাল্ক ফোল্ডার ম্যানেজার").setItems(opts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(this); et.setHint("প্রতি লাইনে ১টি ফোল্ডারের নাম:\nX VIP\nX USA\nX Ads 2"); et.setMinLines(4);
                new AlertDialog.Builder(this).setTitle("➕ বাল্ক ফোল্ডার তৈরি").setView(et).setPositiveButton("তৈরি করো ✅", (d2, w2) -> {
                    int add = 0;
                    for (String line : et.getText().toString().split("\n")) {
                        String n = line.trim();
                        if (!n.isEmpty() && !folders.contains(n)) { folders.add(n); add++; }
                    }
                    ProfileDatabase.saveFolders(this, folders); refreshAll();
                    Toast.makeText(this, "✅ " + add + "টি ফোল্ডার যোগ হয়েছে!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) editable.add(f);
                if (editable.isEmpty()) return;
                new AlertDialog.Builder(this).setTitle("কোন ফোল্ডার রিনেম করবে?").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    final String oldN = editable.get(idx);
                    final EditText et = new EditText(this); et.setText(oldN);
                    new AlertDialog.Builder(this).setTitle("✏️ রিনেম: " + oldN).setView(et).setPositiveButton("সেভ ✅", (d3, w3) -> {
                        String nw = et.getText().toString().trim();
                        if (nw.isEmpty() || folders.contains(nw)) return;
                        folders.set(folders.indexOf(oldN), nw);
                        for (int i = 0; i < profiles.length(); i++) {
                            try { JSONObject o = profiles.getJSONObject(i); if (oldN.equals(o.optString("folder"))) { o.put("folder", nw); profiles.put(i, o); } } catch (Exception ignored) {}
                        }
                        ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                        if (oldN.equals(currentFolder)) currentFolder = nw;
                        refreshAll();
                    }).setNegativeButton("বাতিল", null).show();
                }).show();
            } else {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f) && !"X Main".equals(f)) editable.add(f);
                if (editable.isEmpty()) { Toast.makeText(this, "ডিলিট করার মতো ফোল্ডার নেই", Toast.LENGTH_SHORT).show(); return; }
                new AlertDialog.Builder(this).setTitle("🗑️ ফোল্ডার ডিলিট").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    String rem = editable.get(idx);
                    folders.remove(rem);
                    for (int i = 0; i < profiles.length(); i++) {
                        try { JSONObject o = profiles.getJSONObject(i); if (rem.equals(o.optString("folder"))) { o.put("folder", "X Main"); profiles.put(i, o); } } catch (Exception ignored) {}
                    }
                    ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                    if (rem.equals(currentFolder)) currentFolder = "All";
                    refreshAll();
                }).show();
            }
        }).show();
    }

    // COMPLETE BULK ACTION HUB
    private void showBulkActionHub() {
        if (selectedIds.isEmpty()) { Toast.makeText(this, "আগে অন্তত ১টি প্রোফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
        String[] acts = {
            "🚀 সিলেক্টেডগুলো ব্যাচ রান করো (Max 10)",
            "📁 অন্য ফোল্ডারে মুভ করো",
            "🔍 প্রি-লগইন X লাইভ/ডেড চেক",
            "🎭 নতুন 100M+ রিয়েল Chrome UA বসাও",
            "📋 কপি (user:pass:authtoken ফরম্যাট)",
            "📄 Google Sheets CSV এক্সপোর্ট",
            "🗑️ সিলেক্টেডগুলো ট্র্যাশে পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle("⚡ বাল্ক হাব (" + selectedIds.size() + "টি সিলেক্টেড)").setItems(acts, (d, w) -> {
            if (w == 0) launchBatchUpTo10(true);
            else if (w == 1) {
                final List<String> opts = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) opts.add(f);
                new AlertDialog.Builder(this).setTitle("📁 ফোল্ডার বেছে নাও").setItems(opts.toArray(new String[0]), (d2, fi) -> {
                    String dest = opts.get(fi);
                    for (int i = 0; i < profiles.length(); i++) {
                        try { JSONObject o = profiles.getJSONObject(i); if (selectedIds.contains(o.optString("id"))) { o.put("folder", dest); profiles.put(i, o); } } catch (Exception ignored) {}
                    }
                    ProfileDatabase.saveProfiles(this, profiles); refreshAll();
                    Toast.makeText(this, "✅ " + dest + "-এ মুভ হয়েছে!", Toast.LENGTH_SHORT).show();
                }).show();
            } else if (w == 2) runPreLoginChecker(new HashSet<>(selectedIds));
            else if (w == 3) {
                for (int i = 0; i < profiles.length(); i++) {
                    try {
                        JSONObject o = profiles.getJSONObject(i);
                        if (selectedIds.contains(o.optString("id"))) {
                            JSONObject fp = FingerprintMatrixEngine.buildIdentity(o.optString("id"));
                            o.put("ua", fp.optString("ua")); o.put("device_name", fp.optString("device_name")); o.put("chrome", fp.optString("chrome"));
                            profiles.put(i, o);
                        }
                    } catch (Exception ignored) {}
                }
                ProfileDatabase.saveProfiles(this, profiles); refreshAll();
                Toast.makeText(this, "🎭 নতুন 100% রিয়েল UA ও হার্ডওয়্যার সিড সেট ✅", Toast.LENGTH_SHORT).show();
            } else if (w == 4) {
                List<JSONObject> l = new ArrayList<>();
                for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && selectedIds.contains(o.optString("id"))) l.add(o); }
                copyClip("user:pass:authtoken", ProfileDatabase.exportColonFormat(l));
            } else if (w == 5) {
                try {
                    List<JSONObject> l = new ArrayList<>();
                    for (int i = 0; i < profiles.length(); i++) { JSONObject o = profiles.optJSONObject(i); if (o != null && selectedIds.contains(o.optString("id"))) l.add(o); }
                    File out = ProfileDatabase.exportCsvToDownloads(this, l);
                    Toast.makeText(this, "📄 CSV সেভ হয়েছে: " + out.getName(), Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(this, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            } else if (w == 6) {
                JSONArray kept = new JSONArray();
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
                    if (selectedIds.contains(o.optString("id"))) { SlotManager.stopAndGetSlot(o.optString("id")); trash.put(o); }
                    else kept.put(o);
                }
                profiles = kept; selectedIds.clear(); selectMode = false;
                ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "🗑️ ট্র্যাশে পাঠানো হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        }).show();
    }

    private void showCreateOrImportDialog() {
        String[] opts = { "⚡ বাল্ক প্রোফাইল তৈরি (1–500)", "📥 স্মার্ট ইমপোর্ট (user:pass:authtoken)" };
        new AlertDialog.Builder(this).setTitle("➕ নতুন প্রোফাইল / ইমপোর্ট").setItems(opts, (d, w) -> {
            if (w == 0) {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(16), dp(12), dp(16), dp(12));
                final EditText etC = new EditText(this); etC.setHint("কতগুলো বানাবে? (যেমন: 10)"); etC.setText("10"); etC.setInputType(InputType.TYPE_CLASS_NUMBER);
                final Spinner spF = new Spinner(this);
                final List<String> fl = new ArrayList<>(); for (String f : folders) if (!"All".equals(f)) fl.add(f);
                if (fl.isEmpty()) fl.add("X Main");
                spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fl));
                lay.addView(etC); lay.addView(spF);
                new AlertDialog.Builder(this).setTitle("⚡ বাল্ক প্রোফাইল তৈরি").setView(lay).setPositiveButton("তৈরি করো 🚀", (d2, w2) -> {
                    int cnt = 10; try { cnt = Math.max(1, Math.min(500, Integer.parseInt(etC.getText().toString().trim()))); } catch (Exception ignored) {}
                    int next = ProfileDatabase.getNextSerial(profiles, trash);
                    String fold = fl.get(spF.getSelectedItemPosition());
                    for (int i = 0; i < cnt; i++) profiles.put(ProfileDatabase.createNewProfile(this, next + i, fold));
                    ProfileDatabase.saveProfiles(this, profiles); switchTab(0);
                    Toast.makeText(this, "✅ " + cnt + "টি নতুন X-PRO প্রোফাইল তৈরি হয়েছে!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else {
                final EditText et = new EditText(this);
                et.setHint("প্রতি লাইনে ১টি:\nuser:pass:authtoken\nঅথবা শুধু authtoken");
                et.setMinLines(6);
                new AlertDialog.Builder(this).setTitle("📥 স্মার্ট বাল্ক ইমপোর্ট (user:pass:authtoken)").setView(et)
                    .setPositiveButton("ইমপোর্ট ও লাইভ চেক 🔍", (d2, w2) -> {
                        int added = 0, next = ProfileDatabase.getNextSerial(profiles, trash);
                        Set<String> newIds = new HashSet<>();
                        for (String line : et.getText().toString().split("\n")) {
                            String s = line.trim(); if (s.isEmpty()) continue;
                            JSONObject o = ProfileDatabase.createNewProfile(this, next + added, "All".equals(currentFolder) ? "X Main" : currentFolder);
                            CredentialParser.applyToProfile(o, CredentialParser.parseLine(s));
                            profiles.put(o); newIds.add(o.optString("id")); added++;
                        }
                        ProfileDatabase.saveProfiles(this, profiles); switchTab(0);
                        Toast.makeText(this, "✅ " + added + "টি ইমপোর্ট হয়েছে — প্রি-লগইন চেক চলছে!", Toast.LENGTH_LONG).show();
                        if (!newIds.isEmpty()) runPreLoginChecker(newIds);
                    }).setNegativeButton("বাতিল", null).show();
            }
        }).show();
    }

    private void showProfileOptions(final JSONObject p) {
        final String pid = p.optString("id");
        String[] opts = { "▶ ওপেন করো", "🔑 ভল্ট (user:pass:authtoken)", "🔍 লাইভ/ডেড চেক", "🎭 নতুন রিয়েল UA ও সিড", "🛡️ সেলফ-অডিট", "🗑️ ট্র্যাশে পাঠাও" };
        new AlertDialog.Builder(this).setTitle(p.optString("name")).setItems(opts, (d, w) -> {
            if (w == 0) launchSingleProfile(p);
            else if (w == 1) {
                final EditText et = new EditText(this);
                et.setHint("user:pass:authtoken");
                et.setText(p.optString("x_user") + ":" + p.optString("x_pass") + ":" + p.optString("auth_token"));
                new AlertDialog.Builder(this).setTitle("🔑 স্মার্ট ভল্ট: " + p.optString("name")).setView(et)
                    .setPositiveButton("সেভ ও চেক ✅", (d2, w2) -> {
                        CredentialParser.applyToProfile(p, CredentialParser.parseLine(et.getText().toString().trim()));
                        CookieVault.clearVault(this, pid);
                        ProfileDatabase.updateProfileFields(this, pid, p);
                        reloadData(); refreshAll();
                        runPreLoginChecker(Collections.singleton(pid));
                    })
                    .setNeutralButton("📋 কপি", (d2, w2) -> copyClip("Account", et.getText().toString().trim()))
                    .setNegativeButton("বন্ধ", null).show();
            } else if (w == 2) runPreLoginChecker(Collections.singleton(pid));
            else if (w == 3) {
                try {
                    JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
                    p.put("ua", fp.optString("ua")); p.put("device_name", fp.optString("device_name")); p.put("chrome", fp.optString("chrome"));
                    ProfileDatabase.updateProfileFields(this, pid, p); reloadData(); refreshAll();
                    Toast.makeText(this, "🎭 নতুন রিয়েল ডিভাইস সেট: " + fp.optString("device_name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            } else if (w == 4) {
                new AlertDialog.Builder(this).setTitle("🛡️ Fingerprint Audit").setMessage(FingerprintMatrixEngine.getSelfAuditSummary(p)).setPositiveButton("ঠিক আছে", null).show();
            } else if (w == 5) {
                SlotManager.stopAndGetSlot(pid);
                JSONArray kept = new JSONArray();
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i);
                    if (o != null && pid.equals(o.optString("id"))) trash.put(o);
                    else if (o != null) kept.put(o);
                }
                profiles = kept; ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash); refreshAll();
            }
        }).show();
    }

    private void showTrashManagerDialog() {
        if (trash.length() == 0) { Toast.makeText(this, "🗑️ ট্র্যাশ বক্স খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] opts = { "♻️ সব প্রোফাইল রিস্টোর করো (" + trash.length() + "টি)", "📋 ট্র্যাশের সব user:pass:authtoken কপি", "🔥 ট্র্যাশ সম্পূর্ণ খালি করো" };
        new AlertDialog.Builder(this).setTitle("🗑️ ট্র্যাশ বক্স (" + trash.length() + "টি)").setItems(opts, (d, w) -> {
            if (w == 0) {
                for (int i = 0; i < trash.length(); i++) profiles.put(trash.opt(i));
                trash = new JSONArray();
                ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "♻️ সব প্রোফাইল রিস্টোর হয়েছে ✅", Toast.LENGTH_SHORT).show();
            } else if (w == 1) {
                List<JSONObject> l = new ArrayList<>();
                for (int i = 0; i < trash.length(); i++) l.add(trash.optJSONObject(i));
                copyClip("Trash Accounts", ProfileDatabase.exportColonFormat(l));
            } else {
                trash = new JSONArray(); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "🔥 ট্র্যাশ খালি করা হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void runPreLoginChecker(final Set<String> targetIds) {
        Toast.makeText(this, "🔍 প্রি-লগইন X লাইভ/ডেড চেক চলছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int checked = 0, live = 0, dead = 0;
            for (int i = 0; i < profiles.length(); i++) {
                try {
                    JSONObject p = profiles.getJSONObject(i);
                    if (targetIds != null && !targetIds.contains(p.optString("id"))) continue;
                    String tok = p.optString("auth_token", "").trim();
                    String u = p.optString("x_user", "").trim();
                    if (tok.isEmpty() && u.isEmpty()) continue;
                    checked++;
                    AccountCheckerEngine.Result r = AccountCheckerEngine.checkTokenOrUser(tok, u);
                    p.put("x_status", r.status);
                    if (!r.username.isEmpty()) p.put("x_user", r.username);
                    if ("LIVE".equals(r.status)) live++; else if ("SUSPENDED".equals(r.status)) dead++;
                    profiles.put(i, p);
                } catch (Exception ignored) {}
            }
            ProfileDatabase.saveProfiles(this, profiles);
            final int fc = checked, fl = live, fd = dead;
            handler.post(() -> { reloadData(); refreshAll(); Toast.makeText(this, "চেক: " + fc + " | 🟢 LIVE: " + fl + " | 🔴 DEAD: " + fd, Toast.LENGTH_LONG).show(); });
        }).start();
    }

    // =========================================================================
    // TAB 1: 3,120+ BENGALI MOTIVATION VAULT (Manual "✅ পড়েছি" + 15-Min Auto)
    // =========================================================================
    private void renderMotivationTab() {
        motivationContainer.removeAllViews();

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card_obsidian);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView tHead = new TextView(this);
        tHead.setText("🔥 বারাকাহ ও ফায়ার ভল্ট (" + MotivationEngine.getTotalCount(this) + "+ ইউনিক মোটিভেশন)");
        tHead.setTextColor(Color.parseColor("#00E5FF")); tHead.setTextSize(14.5f);
        card.addView(tHead);

        final TextView tQuote = new TextView(this);
        tQuote.setText(MotivationEngine.getCurrentOrIdleQuote(this));
        tQuote.setTextColor(Color.WHITE); tQuote.setTextSize(15.5f);
        tQuote.setPadding(0, dp(14), 0, dp(16));
        card.addView(tQuote);

        Button bRead = new Button(this);
        bRead.setText("✅ পড়েছি — পরের মোটিভেশন দাও (+15 XP)");
        bRead.setTextColor(Color.parseColor("#060B16")); bRead.setAllCaps(false); bRead.setTextSize(13f);
        bRead.setBackgroundResource(R.drawable.bg_btn_primary);
        bRead.setOnClickListener(v -> {
            bounce(v);
            tQuote.setText(MotivationEngine.advanceQuoteOnRead(this, true));
            Toast.makeText(this, "🔥 নতুন মোটিভেশন লোড হয়েছে (+15 XP)!", Toast.LENGTH_SHORT).show();
        });
        card.addView(bRead);

        long earned = MotivationEngine.getBdtEarned(this), goal = MotivationEngine.getBdtGoal(this);
        int pct = (int) Math.min(100L, (earned * 100L) / Math.max(1L, goal));

        TextView tBdt = new TextView(this);
        tBdt.setText("\n💰 ইনকাম ট্র্যাকার: ৳" + earned + " / ৳" + goal + " (" + pct + "%) • ⚡ " + MotivationEngine.getXp(this) + " XP");
        tBdt.setTextColor(Color.parseColor("#F59E0B")); tBdt.setTextSize(12.5f);
        card.addView(tBdt);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100); pb.setProgress(pct);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8));
        plp.setMargins(0, dp(6), 0, dp(12)); pb.setLayoutParams(plp);
        card.addView(pb);

        Button bAddSale = new Button(this);
        bAddSale.setText("+৳ আজকের ইনকাম লগ করো 💰");
        bAddSale.setTextColor(Color.parseColor("#060B16")); bAddSale.setAllCaps(false);
        bAddSale.setBackgroundResource(R.drawable.bg_btn_cyan);
        bAddSale.setOnClickListener(v -> {
            bounce(v);
            final EditText et = new EditText(this); et.setHint("কত টাকা ইনকাম হলো? (BDT)"); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("💰 আলহামদুলিল্লাহ! সেল লগ করো").setView(et).setPositiveButton("যোগ করো", (d, w) -> {
                try { MotivationEngine.addBdt(this, Long.parseLong(et.getText().toString().trim())); renderMotivationTab(); } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        });
        card.addView(bAddSale);

        motivationContainer.addView(card);
    }

    // =========================================================================
    // TAB 2: CONTROL HUB (Cromite Bridge, Dual Multi-View, Stealth, Bulk Global, SIM IP)
    // =========================================================================
    private void renderControlHubTab() {
        controlHubContainer.removeAllViews();

        // 1. Dual Multi-View Global Toggle
        boolean mvOn = ConfigStore.isMultiViewEnabled(this);
        controlHubContainer.addView(hubCard(
            "🖥️ Dual Multi-View মোড: " + (mvOn ? "ON (১ স্ক্রিনে ২টা প্রোফাইল)" : "OFF (ডিফল্ট সিঙ্গেল ভিউ)"),
            "অন করলে সব প্রোফাইলে একসাথে ২টা স্ক্রিনে আলাদা আলাদা কাজ করা যাবে",
            mvOn ? R.drawable.bg_card_running : R.drawable.bg_card_obsidian,
            v -> {
                ConfigStore.setMultiViewEnabled(this, !mvOn);
                renderControlHubTab();
                Toast.makeText(this, !mvOn ? "🖥️ Dual Multi-View সব প্রোফাইলে ON হয়েছে ✅" : "📱 Single View মোড চালু হয়েছে", Toast.LENGTH_SHORT).show();
            }
        ));

        // 2. Cromite C++ Engine Bridge
        boolean cromInst = CromiteBridge.isCromiteBrowserInstalled(this) || CromiteBridge.isCromiteWebViewInstalled(this);
        controlHubContainer.addView(hubCard(
            "🛡️ Cromite C++ ইঞ্জিন ব্রিজ (" + (cromInst ? "🟢 ইনস্টলড" : "⚠️ ডাউনলোড বাকি") + ")",
            CromiteBridge.getActiveWebViewEngineInfo(this) + " • ট্যাপ করে Cromite কন্ট্রোল করো",
            R.drawable.bg_card_obsidian,
            v -> showCromiteDialog()
        ));

        // 3. GoLogin-Level Stealth & Clean Native Mode
        boolean fullMask = ConfigStore.isFullMasking(this);
        controlHubContainer.addView(hubCard(
            "🎭 GoLogin স্টিলথ মোড: " + (fullMask ? "Full 12-Vector Mask" : "🟢 Clean Native (No Masking Detected)"),
            "ডিফল্টে Clean Native থাকে যাতে X-এর Arkose ক্যাপচা ও PixelScan ফ্ল্যাগ না খায়",
            R.drawable.bg_card_obsidian,
            v -> {
                ConfigStore.setFullMasking(this, !fullMask);
                renderControlHubTab();
                Toast.makeText(this, !fullMask ? "🎭 Full 12-Vector Mask ON" : "🟢 Clean Native Mode ON (X-Safe!)", Toast.LENGTH_SHORT).show();
            }
        ));

        // 4. Bulk Global Apply (Zoom, Start URL, Rotate All 100M+ UAs)
        controlHubContainer.addView(hubCard(
            "⚙️ গ্লোবাল বাল্ক সেটিংস (জুম " + ConfigStore.getDefaultZoom(this) + "% • 100M+ UA)",
            "১ ক্লিকে সব প্রোফাইলের জুম, স্টার্ট URL, এবং ফ্রেশ রিয়েল Chrome 134–139 UA বদলাও",
            R.drawable.bg_card_obsidian,
            v -> showGlobalBulkSettingsDialog()
        ));

        // 5. Real SIM Airplane Mode IP Rotator + Live Carrier Check
        controlHubContainer.addView(hubCard(
            "📡 লাইভ IP ও SIM ক্যারিয়ার চেকার (Airplane Mode Rotator)",
            "আসল Grameenphone/Robi মোবাইল IP চেক ও রোটেশন (কোনো ডেড ফ্রি প্রক্সি নেই!)",
            R.drawable.bg_card_obsidian,
            v -> showRealIpDialog()
        ));

        // 6. Optional Polish Settings (Subtle Bounce & Glow)
        controlHubContainer.addView(hubCard(
            "✨ UI বাউন্স অ্যানিমেশন (" + (ConfigStore.isBounceAnim(this) ? "ON" : "OFF") + ") ও ডাউনলোড ফোল্ডার",
            "ডাউনলোড ফোল্ডার: ⚡Browser-4.0-Downloads⚡ • MT Manager এডিটেবল assets/",
            R.drawable.bg_card_obsidian,
            v -> {
                ConfigStore.setBounceAnim(this, !ConfigStore.isBounceAnim(this));
                renderControlHubTab();
                Toast.makeText(this, "✨ বাউন্স অ্যানিমেশন আপডেট হয়েছে ✅", Toast.LENGTH_SHORT).show();
            }
        ));
    }

    private LinearLayout hubCard(String title, String sub, int bgRes, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(bgRes);
        c.setPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(13.8f);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#94A3B8")); t2.setTextSize(11.2f); t2.setPadding(0, dp(4), 0, 0);
        c.addView(t1); c.addView(t2);
        c.setOnClickListener(v -> { bounce(v); click.onClick(v); });
        return c;
    }

    private void showCromiteDialog() {
        boolean useCt = ConfigStore.isUseCromiteCustomTabs(this);
        String[] opts = {
            "📥 অফিশিয়াল Cromite APK / SystemWebView ডাউনলোড (GitHub)",
            (useCt ? "✅ Cromite Custom Tabs ব্রিজ: ON (বন্ধ করো)" : "⚡ Cromite Custom Tabs ব্রিজ: OFF (চালু করো)"),
            "🔍 বর্তমান অ্যাক্টিভ ইঞ্জিন চেক"
        };
        new AlertDialog.Builder(this).setTitle("🛡️ Cromite C++ ইঞ্জিন কন্ট্রোল").setItems(opts, (d, w) -> {
            if (w == 0) CromiteBridge.openOfficialCromiteDownload(this);
            else if (w == 1) {
                ConfigStore.setUseCromiteCustomTabs(this, !useCt);
                renderControlHubTab();
                Toast.makeText(this, !useCt ? "🛡️ Cromite Bridge ON" : "⚡ Built-in Hardened Chromium ON", Toast.LENGTH_SHORT).show();
            } else {
                new AlertDialog.Builder(this).setTitle("🔍 Engine Status")
                    .setMessage(CromiteBridge.getActiveWebViewEngineInfo(this)
                        + "\n• Cromite Browser Installed: " + (CromiteBridge.isCromiteBrowserInstalled(this) ? "✅ YES" : "❌ NO")
                        + "\n• Cromite SystemWebView Installed: " + (CromiteBridge.isCromiteWebViewInstalled(this) ? "✅ YES" : "❌ NO"))
                    .setPositiveButton("ঠিক আছে", null).show();
            }
        }).show();
    }

    private void showGlobalBulkSettingsDialog() {
        String[] opts = {
            "🔎 সব প্রোফাইলের জুম বদলাও (বর্তমান: " + ConfigStore.getDefaultZoom(this) + "%)",
            "🔗 সব প্রোফাইলের স্টার্ট URL বদলাও",
            "🎭 সব প্রোফাইলে ফ্রেশ 100M+ রিয়েল Chrome 134–139 UA বসাও",
            "🔍 সব প্রোফাইলের X লাইভ/ডেড একসাথে চেক করো"
        };
        new AlertDialog.Builder(this).setTitle("⚙️ গ্লোবাল বাল্ক সেটিংস").setItems(opts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(this); et.setText(String.valueOf(ConfigStore.getDefaultZoom(this))); et.setInputType(InputType.TYPE_CLASS_NUMBER);
                new AlertDialog.Builder(this).setTitle("🔎 জুম % (50–130)").setView(et).setPositiveButton("সব প্রোফাইলে বসাও", (d2, w2) -> {
                    try {
                        int z = Math.max(50, Math.min(130, Integer.parseInt(et.getText().toString().trim())));
                        ConfigStore.setDefaultZoom(this, z);
                        for (int i = 0; i < profiles.length(); i++) profiles.getJSONObject(i).put("zoom_pct", z);
                        ProfileDatabase.saveProfiles(this, profiles); renderControlHubTab();
                        Toast.makeText(this, "✅ সব প্রোফাইলে " + z + "% জুম সেট হয়েছে!", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                final EditText et = new EditText(this); et.setText(ConfigStore.getDefaultStartUrl(this));
                new AlertDialog.Builder(this).setTitle("🔗 গ্লোবাল স্টার্ট URL").setView(et).setPositiveButton("বসাও", (d2, w2) -> {
                    String u = et.getText().toString().trim();
                    ConfigStore.setDefaultStartUrl(this, u);
                    for (int i = 0; i < profiles.length(); i++) { try { profiles.getJSONObject(i).put("start_url", u); } catch (Exception ignored) {} }
                    ProfileDatabase.saveProfiles(this, profiles); Toast.makeText(this, "✅ স্টার্ট URL আপডেট!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 2) {
                for (int i = 0; i < profiles.length(); i++) {
                    try {
                        JSONObject o = profiles.getJSONObject(i);
                        JSONObject fp = FingerprintMatrixEngine.buildIdentity(o.optString("id"));
                        o.put("ua", fp.optString("ua")); o.put("device_name", fp.optString("device_name")); o.put("chrome", fp.optString("chrome"));
                        profiles.put(i, o);
                    } catch (Exception ignored) {}
                }
                ProfileDatabase.saveProfiles(this, profiles); Toast.makeText(this, "🎭 সব প্রোফাইলে ফ্রেশ রিয়েল Chrome 134–139 UA সেট ✅", Toast.LENGTH_LONG).show();
            } else runPreLoginChecker(null);
        }).show();
    }

    private void showRealIpDialog() {
        String[] opts = { "📡 বর্তমান IP ও ক্যারিয়ার চেক করো", "✈️ Airplane Mode (নতুন SIM IP নাও)" };
        new AlertDialog.Builder(this).setTitle("📡 রিয়েল IP কন্ট্রোল").setItems(opts, (d, w) -> {
            if (w == 0) {
                Toast.makeText(this, "📡 লাইভ IP চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String rep = AccountCheckerEngine.fetchLiveIpSummary();
                    handler.post(() -> new AlertDialog.Builder(this).setTitle("📡 Live IP Report").setMessage(rep).setPositiveButton("ঠিক আছে", null).show());
                }).start();
            } else {
                try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {}
            }
        }).show();
    }
}

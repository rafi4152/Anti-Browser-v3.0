package com.rafi.browser40;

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
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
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
    private int displayHz = 60;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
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
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this); // Force 90/120Hz Smoothness!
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
        rvProfiles.setItemViewCacheSize(24);
        adapter = new ProfileAdapter(this, new ProfileAdapter.Listener() {
            @Override public void onLaunch(JSONObject p) { launchSingleProfile(p); }
            @Override public void onStop(JSONObject p) { stopSingleProfile(p); }
            @Override public void onVault(JSONObject p) { showRichVaultDialog(p); }
            @Override public void onMore(JSONObject p) { showProfileOptions(p); }
            @Override public void onToggleSelect(String pid, boolean ch) {
                if (ch) selectedIds.add(pid); else selectedIds.remove(pid);
                btnBulkHub.setText("⚡ বাল্ক এডিট (" + selectedIds.size() + ")");
            }
            @Override public void onLongPress(String pid) {
                selectMode = true; selectedIds.add(pid); refreshAll();
            }
        });
        rvProfiles.setAdapter(adapter);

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
        findViewById(R.id.btnFolderManager).setOnClickListener(v -> { bounce(v); showBulkFolderManager(); });
        findViewById(R.id.btnQuickRun10).setOnClickListener(v -> { bounce(v); launchBatchAtomic(false); });

        findViewById(R.id.navProfiles).setOnClickListener(v -> { bounce(v); switchTab(0); });
        findViewById(R.id.navMotivation).setOnClickListener(v -> { bounce(v); switchTab(1); });
        findViewById(R.id.fabCreate).setOnClickListener(v -> { bounce(v); showCreateOrImportDialog(); });
        findViewById(R.id.navControlHub).setOnClickListener(v -> { bounce(v); switchTab(2); });

        askNonIntrusivePermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this);
        reloadData();
        if (profiles.length() == 0) {
            for (int i = 1; i <= 3; i++) profiles.put(ProfileDatabase.createNewProfile(this, i, "X Main"));
            ProfileDatabase.saveProfiles(this, profiles);
        }
        refreshAll();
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
        tvEngineBadge.setText(displayHz + "Hz • " + DailyPointsEngine.getRankBadge(this) + " • " + pts + "/" + tgt + " pts");
        tvTrashCount.setText(String.valueOf(trash.length()));
        tvBulkLabel.setText(selectMode ? "✕" : "Bulk");
        bulkActionBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        btnBulkHub.setText("⚡ বাল্ক এডিট (" + selectedIds.size() + ")");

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
        DailyPointsEngine.award(this, 10, "Open Profile");
        Intent in = new Intent(this, SlotManager.getSlotClass(slot));
        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        in.putExtra("profile_json", p.toString());
        startActivity(in);
    }

    private void stopSingleProfile(JSONObject p) {
        int s = SlotManager.stopAndGetSlot(this, p.optString("id"));
        if (s > 0) {
            Intent stp = new Intent(this, SlotManager.getSlotClass(s));
            stp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            stp.putExtra("force_stop", true);
            try { startActivity(stp); } catch (Exception ignored) {}
        }
        refreshAll();
        Toast.makeText(this, "⏹️ বন্ধ হয়েছে: " + p.optString("name"), Toast.LENGTH_SHORT).show();
    }

    // FIXED! ATOMIC MULTI-SLOT LAUNCHER (Uses OS startActivities() — ZERO Duplicate Profile #1 & ZERO Background Crash!)
    private void launchBatchAtomic(boolean onlySelected) {
        int freeSlots = 10 - SlotManager.count(this);
        if (freeSlots <= 0) {
            Toast.makeText(this, "⚠️ ১০টি স্লটই চালু আছে — আগে Active থেকে বন্ধ করো!", Toast.LENGTH_LONG).show();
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
            startActivities(batch.toArray(new Intent[0]));
            Toast.makeText(this, "🚀 " + batch.size() + "টি আলাদা প্রোফাইল স্লটে চালু হয়েছে ✅", Toast.LENGTH_LONG).show();
        }
    }

    private void showActiveSlotsDialog() {
        final List<String> pids = SlotManager.getRunningPids(this);
        if (pids.isEmpty()) { Toast.makeText(this, "কোনো স্লট চালু নেই!", Toast.LENGTH_SHORT).show(); return; }
        final List<JSONObject> found = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i);
            if (o != null && pids.contains(o.optString("id"))) found.add(o);
        }
        String[] labels = new String[found.size()];
        for (int i = 0; i < found.size(); i++) labels[i] = "🟢 " + found.get(i).optString("name") + " (" + found.get(i).optString("last_opened") + ")";
        new AlertDialog.Builder(this).setTitle("🟢 অ্যাক্টিভ স্লট (" + found.size() + "/10)")
            .setItems(labels, (d, w) -> launchSingleProfile(found.get(w)))
            .setNeutralButton("⏹️ সব বন্ধ করো", (d, w) -> { SlotManager.stopAll(this); refreshAll(); })
            .setNegativeButton("বন্ধ", null).show();
    }

    // RICH HOME VAULT MODAL (Individual Copy Buttons: User, Pass, Token, U:P:T + Nuclear Wipe!)
    private void showRichVaultDialog(final JSONObject p) {
        final String pid = p.optString("id");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#0B1222"));
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(12), dp(14), dp(12));

        final EditText eSmart = mkDarkEdit("⚡ যেকোনো ফরম্যাট পেস্ট (user:pass:token / auth_token=...)", "");
        final EditText eU = mkDarkEdit("👤 Username", p.optString("x_user", ""));
        final EditText eP = mkDarkEdit("🔐 Password", p.optString("x_pass", ""));
        final EditText eEm = mkDarkEdit("📧 Email", p.optString("x_email", ""));
        final EditText eT = mkDarkEdit("🔑 auth_token", p.optString("auth_token", ""));
        final EditText eNt = mkDarkEdit("📝 নোট / 2FA কোড", p.optString("note", ""));

        LinearLayout copyRow = new LinearLayout(this); copyRow.setOrientation(LinearLayout.HORIZONTAL); copyRow.setPadding(0, dp(4), 0, dp(8));
        copyRow.addView(miniCopyBtn("📋 User", v -> copyClip("Username", eU.getText().toString().trim())));
        copyRow.addView(miniCopyBtn("📋 Pass", v -> copyClip("Password", eP.getText().toString().trim())));
        copyRow.addView(miniCopyBtn("📋 Token", v -> copyClip("auth_token", eT.getText().toString().trim())));
        copyRow.addView(miniCopyBtn("📋 U:P:T", v -> copyClip("Account", eU.getText().toString().trim() + ":" + eP.getText().toString().trim() + ":" + eT.getText().toString().trim())));

        lay.addView(copyRow); lay.addView(eSmart); lay.addView(eU); lay.addView(eP); lay.addView(eEm); lay.addView(eT); lay.addView(eNt);
        sv.addView(lay);

        new AlertDialog.Builder(this).setTitle("🔑 ভল্ট: " + p.optString("name")).setView(sv)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                try {
                    String sm = eSmart.getText().toString().trim();
                    if (!sm.isEmpty()) {
                        CredentialParser.applyToProfile(p, CredentialParser.parseLine(sm));
                    } else {
                        p.put("x_user", eU.getText().toString().trim().replace("@", ""));
                        p.put("x_pass", eP.getText().toString().trim());
                        p.put("x_email", eEm.getText().toString().trim());
                        String t = eT.getText().toString().trim();
                        if (!t.isEmpty()) CredentialParser.applyToProfile(p, CredentialParser.parseLine(t));
                        else { p.put("auth_token", ""); p.put("cookies_header", ""); }
                    }
                    p.put("note", eNt.getText().toString().trim());
                    CookieVault.clearVault(this, pid);
                    ProfileDatabase.updateProfileFields(this, pid, p);
                    reloadData(); refreshAll();
                    Toast.makeText(this, "✅ ভল্ট সেভ হয়েছে (সেফ মোড: অটো API কল পাঠানো হয়নি!)", Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            })
            .setNeutralButton("💣 Face Captcha Wipe", (d, w) -> nuclearWipeProfile(p))
            .setNegativeButton("বন্ধ", null).show();
    }

    private EditText mkDarkEdit(String hint, String val) {
        EditText e = new EditText(this); e.setHint(hint); e.setText(val);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setTextSize(12f); e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(7)); e.setLayoutParams(lp); return e;
    }

    private Button miniCopyBtn(String txt, View.OnClickListener click) {
        Button b = new Button(this); b.setText(txt); b.setTextColor(Color.parseColor("#060B16")); b.setTextSize(10f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_cyan); b.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(32), 1f); lp.setMargins(dp(2), 0, dp(2), 0); b.setLayoutParams(lp);
        b.setOnClickListener(v -> { bounce(v); click.onClick(v); }); return b;
    }

    private void nuclearWipeProfile(JSONObject p) {
        String pid = p.optString("id");
        stopSingleProfile(p);
        CookieVault.clearVault(this, pid);
        try {
            JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
            JSONObject clr = new JSONObject()
                .put("auth_token", "").put("cookies_header", "").put("x_user", "").put("x_status", "NEW").put("saved_tabs", new JSONArray())
                .put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome"));
            ProfileDatabase.updateProfileFields(this, pid, clr);
            reloadData(); refreshAll();
            Toast.makeText(this, "💣 Nuclear Wipe সম্পন্ন — ফ্রেশ ডিভাইস সিড সেট ✅", Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {}
    }

    // COMPLETE BULK FOLDER MANAGER
    private void showBulkFolderManager() {
        String[] opts = { "➕ বাল্ক ফোল্ডার তৈরি (একাধিক একসাথে)", "✏️ ফোল্ডার রিনেম করো", "🗑️ ফোল্ডার ডিলিট করো" };
        new AlertDialog.Builder(this).setTitle("📁 বাল্ক ফোল্ডার ম্যানেজার").setItems(opts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(this); et.setHint("প্রতি লাইনে ১টি ফোল্ডার:\nX VIP\nX USA\nX Ads 2"); et.setMinLines(4);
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

    // COMPLETE BULK EDITING & MULTI-FORMAT EXPORT HUB
    private void showBulkActionHub() {
        if (selectedIds.isEmpty()) { Toast.makeText(this, "আগে অন্তত ১টি প্রোফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
        String[] acts = {
            "🚀 সিলেক্টেডগুলো ব্যাচ রান করো (Atomic Multi-Slot)",
            "📁 অন্য ফোল্ডারে বাল্ক মুভ করো",
            "✏️ বাল্ক এডিট (Start URL / জুম / নোট)",
            "🟢 সেফ পাবলিক @Username চেক (০% টোকেন রিস্ক!)",
            "🛡️ স্ট্যাগার্ড টোকেন চেক (IP সতর্কতাসহ • ৩.৫s ডিলে)",
            "🎭 নতুন 100M+ রিয়েল Chrome 134–139 UA বসাও",
            "💣 সিলেক্টেড সব Nuclear Wipe (Face Captcha Reset)",
            "📤 মাল্টি-ফরম্যাট এক্সপোর্ট (U:P:T / Token / JSON / CSV)",
            "🗑️ সিলেক্টেডগুলো ট্র্যাশে পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle("⚡ বাল্ক এডিট হাব (" + selectedIds.size() + "টি সিলেক্টেড)").setItems(acts, (d, w) -> {
            if (w == 0) launchBatchAtomic(true);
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
            } else if (w == 2) showBulkEditFieldsDialog();
            else if (w == 3) runSafePublicUsernameChecker(new HashSet<>(selectedIds));
            else if (w == 4) confirmAndRunStaggeredTokenCheck(new HashSet<>(selectedIds));
            else if (w == 5) {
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
            } else if (w == 6) {
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i);
                    if (o != null && selectedIds.contains(o.optString("id"))) nuclearWipeProfile(o);
                }
            } else if (w == 7) showMultiFormatExportDialog(true);
            else if (w == 8) {
                JSONArray kept = new JSONArray();
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
                    if (selectedIds.contains(o.optString("id"))) { SlotManager.stopAndGetSlot(this, o.optString("id")); trash.put(o); }
                    else kept.put(o);
                }
                profiles = kept; selectedIds.clear(); selectMode = false;
                ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "🗑️ ট্র্যাশে পাঠানো হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        }).show();
    }

    private void showBulkEditFieldsDialog() {
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
        final EditText eUrl = new EditText(this); eUrl.setHint("নতুন Start URL (খালি রাখলে বদলাবে না)");
        final EditText eZoom = new EditText(this); eZoom.setHint("নতুন Zoom % (50–130, খালি = অপরিবর্তিত)"); eZoom.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText eNote = new EditText(this); eNote.setHint("কমন নোট / ট্যাগ যোগ করো");
        lay.addView(eUrl); lay.addView(eZoom); lay.addView(eNote);
        new AlertDialog.Builder(this).setTitle("✏️ বাল্ক এডিট (" + selectedIds.size() + "টি)").setView(lay).setPositiveButton("সবগুলোতে সেভ ✅", (d, w) -> {
            String u = eUrl.getText().toString().trim(), z = eZoom.getText().toString().trim(), nt = eNote.getText().toString().trim();
            for (int i = 0; i < profiles.length(); i++) {
                try {
                    JSONObject o = profiles.getJSONObject(i);
                    if (!selectedIds.contains(o.optString("id"))) continue;
                    if (!u.isEmpty()) o.put("start_url", u);
                    if (!z.isEmpty()) o.put("zoom_pct", Math.max(50, Math.min(130, Integer.parseInt(z))));
                    if (!nt.isEmpty()) o.put("note", nt);
                    profiles.put(i, o);
                } catch (Exception ignored) {}
            }
            ProfileDatabase.saveProfiles(this, profiles); refreshAll();
            Toast.makeText(this, "✅ বাল্ক এডিট সম্পন্ন!", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("বাতিল", null).show();
    }

    private void showMultiFormatExportDialog(final boolean onlySelected) {
        final List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i);
            if (o != null && (!onlySelected || selectedIds.contains(o.optString("id")))) list.add(o);
        }
        String[] fmts = { "📋 কপি user:pass:authtoken", "🔑 কপি auth_token=...;", "📄 কপি শুধু Raw Token", "{} কপি Full JSON", "📊 Google Sheets CSV সেভ" };
        new AlertDialog.Builder(this).setTitle("📤 মাল্টি-ফরম্যাট এক্সপোর্ট (" + list.size() + "টি)").setItems(fmts, (d, w) -> {
            if (w == 0) copyClip("user:pass:authtoken", ProfileDatabase.exportMultiFormat(list, "COLON"));
            else if (w == 1) copyClip("auth_token=;", ProfileDatabase.exportMultiFormat(list, "TOKEN"));
            else if (w == 2) copyClip("Raw Tokens", ProfileDatabase.exportMultiFormat(list, "RAW_TOKEN"));
            else if (w == 3) copyClip("JSON Export", ProfileDatabase.exportMultiFormat(list, "JSON"));
            else {
                try { File f = ProfileDatabase.exportCsvToDownloads(this, list); Toast.makeText(this, "📊 CSV সেভ হয়েছে: " + f.getName(), Toast.LENGTH_LONG).show(); }
                catch (Exception e) { Toast.makeText(this, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            }
        }).show();
    }

    // UNIVERSAL MULTI-FORMAT IMPORT (SAFE: Does NOT auto-blast 50 tokens on 1 IP!)
    private void showCreateOrImportDialog() {
        String[] opts = { "⚡ বাল্ক প্রোফাইল তৈরি (1–500)", "📥 মাল্টি-ফরম্যাট স্মার্ট ইমপোর্ট (যেকোনো ফরম্যাট)", "📤 সব প্রোফাইল মাল্টি-ফরম্যাট এক্সপোর্ট" };
        new AlertDialog.Builder(this).setTitle("➕ প্রোফাইল / ইমপোর্ট / এক্সপোর্ট").setItems(opts, (d, w) -> {
            if (w == 0) {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(16), dp(12), dp(16), dp(12));
                final EditText etC = new EditText(this); etC.setHint("কতগুলো বানাবে? (1–500)"); etC.setText("10"); etC.setInputType(InputType.TYPE_CLASS_NUMBER);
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
                    Toast.makeText(this, "✅ " + cnt + "টি প্রোফাইল তৈরি হয়েছে!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                final EditText et = new EditText(this);
                et.setHint("যেকোনো ফরম্যাট (প্রতি লাইনে ১টি):\n• user:pass:authtoken\n• auth_token=xxxxx;\n• শুধু raw authtoken\n• user:pass:email:token");
                et.setMinLines(6);
                new AlertDialog.Builder(this).setTitle("📥 সেফ মাল্টি-ফরম্যাট ইমপোর্ট (অ্যান্টি-ব্যান)").setView(et)
                    .setPositiveButton("সেফলি ইমপোর্ট করো ✅", (d2, w2) -> {
                        int added = 0, next = ProfileDatabase.getNextSerial(profiles, trash);
                        Set<String> withUserIds = new HashSet<>();
                        for (String line : et.getText().toString().split("\n")) {
                            String s = line.trim(); if (s.isEmpty()) continue;
                            JSONObject o = ProfileDatabase.createNewProfile(this, next + added, "All".equals(currentFolder) ? "X Main" : currentFolder);
                            CredentialParser.applyToProfile(o, CredentialParser.parseLine(s));
                            profiles.put(o);
                            if (!o.optString("x_user").isEmpty()) withUserIds.add(o.optString("id"));
                            added++;
                        }
                        ProfileDatabase.saveProfiles(this, profiles); switchTab(0);
                        // SAFE ANTI-BAN RULE: Never fire 50 auth_token API requests on 1 IP! Only run 0-risk public @username check if usernames exist!
                        if (!withUserIds.isEmpty()) {
                            Toast.makeText(this, "✅ " + added + "টি ইমপোর্ট হয়েছে! @username পাবলিক চেক চলছে (০% টোকেন রিস্ক)...", Toast.LENGTH_LONG).show();
                            runSafePublicUsernameChecker(withUserIds);
                        } else {
                            Toast.makeText(this, "✅ " + added + "টি টোকেন সেফলি ইমপোর্ট হয়েছে! (ব্যান বাঁচাতে একই IP থেকে অটো API কল পাঠানো হয়নি 🛡️)", Toast.LENGTH_LONG).show();
                        }
                    }).setNegativeButton("বাতিল", null).show();
            } else {
                showMultiFormatExportDialog(false);
            }
        }).show();
    }

    // 0% RISK PUBLIC USERNAME CHECKER (Never sends auth_token to X!)
    private void runSafePublicUsernameChecker(final Set<String> targetIds) {
        new Thread(() -> {
            int chk = 0, lv = 0, dd = 0;
            for (int i = 0; i < profiles.length(); i++) {
                try {
                    JSONObject p = profiles.getJSONObject(i);
                    if (targetIds != null && !targetIds.contains(p.optString("id"))) continue;
                    String u = p.optString("x_user", "").trim();
                    if (u.isEmpty()) continue;
                    chk++;
                    String st = AccountCheckerEngine.checkPublicUserSafe(u);
                    p.put("x_status", st);
                    if ("LIVE".equals(st)) lv++; else if ("SUSPENDED".equals(st)) dd++;
                    profiles.put(i, p);
                } catch (Exception ignored) {}
            }
            ProfileDatabase.saveProfiles(this, profiles);
            final int fc = chk, fl = lv, fd = dd;
            handler.post(() -> { reloadData(); refreshAll(); Toast.makeText(this, "🟢 পাবলিক চেক: " + fc + " | LIVE: " + fl + " | 🔴 DEAD: " + fd, Toast.LENGTH_LONG).show(); });
        }).start();
    }

    // MANUAL STAGGERED TOKEN CHECK WITH SAME-IP BAN WARNING!
    private void confirmAndRunStaggeredTokenCheck(final Set<String> targetIds) {
        new AlertDialog.Builder(this)
            .setTitle("🛡️ সেফ টোকেন চেক (IP ব্যান সতর্কতা)")
            .setMessage("একই IP দিয়ে একসাথে ৫০টা টোকেন চেক করলে X অ্যাকাউন্ট ফ্ল্যাগ করতে পারে!\n\n✅ সেফ রুল: সর্বোচ্চ ৩–৫টা সিলেক্ট করে চেক করো (প্রতি টোকেনে ৩.৫ সেকেন্ড হিউম্যান ডিলে থাকবে), তারপর Airplane Mode ON/OFF দিয়ে IP বদলাও।")
            .setPositiveButton("সেফলি চেক করো (৩.৫s ডিলে)", (d, w) -> {
                Toast.makeText(this, "🛡️ স্ট্যাগার্ড টোকেন ও @username চেক চলছে...", Toast.LENGTH_LONG).show();
                new Thread(() -> {
                    int chk = 0, lv = 0, dd = 0;
                    for (int i = 0; i < profiles.length(); i++) {
                        try {
                            JSONObject p = profiles.getJSONObject(i);
                            if (targetIds != null && !targetIds.contains(p.optString("id"))) continue;
                            String tok = p.optString("auth_token", "").trim();
                            String u = p.optString("x_user", "").trim();
                            if (tok.isEmpty() && u.isEmpty()) continue;
                            if (chk > 0) Thread.sleep(3500);
                            chk++;
                            AccountCheckerEngine.Result r = AccountCheckerEngine.checkSingleTokenSafe(tok, u);
                            p.put("x_status", r.status);
                            if (!r.username.isEmpty()) p.put("x_user", r.username);
                            if ("LIVE".equals(r.status)) lv++; else if ("SUSPENDED".equals(r.status)) dd++;
                            profiles.put(i, p);
                        } catch (Exception ignored) {}
                    }
                    ProfileDatabase.saveProfiles(this, profiles);
                    final int fc = chk, fl = lv, fd = dd;
                    handler.post(() -> { reloadData(); refreshAll(); Toast.makeText(this, "চেক: " + fc + " | 🟢 LIVE: " + fl + " | 🔴 DEAD: " + fd, Toast.LENGTH_LONG).show(); });
                }).start();
            })
            .setNegativeButton("বাতিল", null).show();
    }

    private void showProfileOptions(final JSONObject p) {
        final String pid = p.optString("id");
        String[] opts = {
            "▶ ওপেন করো", "🔑 স্মার্ট ভল্ট (User/Pass/Token কপি)", "📌 পিন / আনপিন করো",
            "🟢 সেফ @Username চেক (০% রিস্ক)", "🛡️ টোকেন দিয়ে @Username + Live চেক",
            "🎭 নতুন রিয়েল Chrome 134–139 UA", "📋 প্রোফাইল ক্লোন করো",
            "💣 1-Click Face Captcha Nuclear Wipe", "🗑️ ট্র্যাশে পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle(p.optString("name")).setItems(opts, (d, w) -> {
            if (w == 0) launchSingleProfile(p);
            else if (w == 1) showRichVaultDialog(p);
            else if (w == 2) {
                try { p.put("pinned", !p.optBoolean("pinned", false)); ProfileDatabase.updateProfileFields(this, pid, p); reloadData(); refreshAll(); } catch (Exception ignored) {}
            } else if (w == 3) runSafePublicUsernameChecker(Collections.singleton(pid));
            else if (w == 4) confirmAndRunStaggeredTokenCheck(Collections.singleton(pid));
            else if (w == 5) {
                try {
                    JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
                    p.put("ua", fp.optString("ua")); p.put("device_name", fp.optString("device_name")); p.put("chrome", fp.optString("chrome"));
                    ProfileDatabase.updateProfileFields(this, pid, p); reloadData(); refreshAll();
                    Toast.makeText(this, "🎭 নতুন ডিভাইস: " + fp.optString("device_name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            } else if (w == 6) {
                try {
                    JSONObject cl = new JSONObject(p.toString());
                    int nx = ProfileDatabase.getNextSerial(profiles, trash);
                    cl.put("id", "B40_" + System.currentTimeMillis() + "_" + nx);
                    cl.put("serial", nx); cl.put("name", p.optString("name") + " (Copy)"); cl.put("created_at", ProfileDatabase.bdTime());
                    profiles.put(cl); ProfileDatabase.saveProfiles(this, profiles); refreshAll();
                } catch (Exception ignored) {}
            } else if (w == 7) nuclearWipeProfile(p);
            else if (w == 8) {
                SlotManager.stopAndGetSlot(this, pid);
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
        String[] opts = { "♻️ সব প্রোফাইল রিস্টোর করো (" + trash.length() + "টি)", "📋 ট্র্যাশের সব U:P:T কপি", "🔥 ট্র্যাশ সম্পূর্ণ খালি করো" };
        new AlertDialog.Builder(this).setTitle("🗑️ ট্র্যাশ বক্স (" + trash.length() + "টি)").setItems(opts, (d, w) -> {
            if (w == 0) {
                for (int i = 0; i < trash.length(); i++) profiles.put(trash.opt(i));
                trash = new JSONArray();
                ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "♻️ সব প্রোফাইল রিস্টোর হয়েছে ✅", Toast.LENGTH_SHORT).show();
            } else if (w == 1) {
                List<JSONObject> l = new ArrayList<>();
                for (int i = 0; i < trash.length(); i++) l.add(trash.optJSONObject(i));
                copyClip("Trash Accounts", ProfileDatabase.exportMultiFormat(l, "COLON"));
            } else {
                trash = new JSONArray(); ProfileDatabase.saveTrash(this, trash); refreshAll();
                Toast.makeText(this, "🔥 ট্র্যাশ খালি করা হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    // =========================================================================
    // TAB 1: 10,800+ BENGALI MOTIVATION GLOWING CARDS + DAILY GAMIFIED POINTS!
    // =========================================================================
    private void renderMotivationTab() {
        motivationContainer.removeAllViews();

        // CARD 1: GAMIFIED DAILY POINTS & TARGET TRACKER (Anti-Laziness Engine!)
        int todayPts = DailyPointsEngine.getTodayPoints(this), dailyTarget = DailyPointsEngine.getDailyTarget(this);
        int ptPct = Math.min(100, (todayPts * 100) / Math.max(1, dailyTarget));

        LinearLayout ptCard = new LinearLayout(this); ptCard.setOrientation(LinearLayout.VERTICAL);
        ptCard.setBackgroundResource(R.drawable.bg_card_highlight); ptCard.setPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams ptlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ptlp.setMargins(0, 0, 0, dp(12)); ptCard.setLayoutParams(ptlp);

        TextView tRank = new TextView(this);
        tRank.setText("🏆 " + DailyPointsEngine.getRankBadge(this) + "  •  🔥 " + DailyPointsEngine.getStreakDays(this) + "d Streak");
        tRank.setTextColor(Color.parseColor("#00E5FF")); tRank.setTextSize(15f); tRank.setTypeface(null, Typeface.BOLD);

        TextView tPts = new TextView(this);
        tPts.setText("⚡ আজকের পয়েন্ট: " + todayPts + " / " + dailyTarget + " pts (" + ptPct + "%) • মোট: " + DailyPointsEngine.getLifetimePoints(this) + " pts");
        tPts.setTextColor(Color.WHITE); tPts.setTextSize(12.2f); tPts.setPadding(0, dp(5), 0, dp(6));

        ProgressBar pbPts = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pbPts.setMax(100); pbPts.setProgress(ptPct);
        pbPts.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8)));

        Button bSetTgt = new Button(this); bSetTgt.setText("🎯 ডেইলি পয়েন্ট টার্গেট বদলাও"); bSetTgt.setAllCaps(false); bSetTgt.setTextSize(11.5f);
        bSetTgt.setTextColor(Color.parseColor("#060B16")); bSetTgt.setBackgroundResource(R.drawable.bg_btn_gold);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(36)); stlp.setMargins(0, dp(8), 0, 0); bSetTgt.setLayoutParams(stlp);
        bSetTgt.setOnClickListener(v -> {
            bounce(v);
            final EditText et = new EditText(this); et.setText(String.valueOf(dailyTarget)); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("🎯 ডেইলি পয়েন্ট টার্গেট (যেমন: 500)").setView(et).setPositiveButton("সেভ ✅", (d, w) -> {
                try { DailyPointsEngine.setDailyTarget(this, Integer.parseInt(et.getText().toString().trim())); renderMotivationTab(); } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        });
        ptCard.addView(tRank); ptCard.addView(tPts); ptCard.addView(pbPts); ptCard.addView(bSetTgt);
        motivationContainer.addView(ptCard);

        // CARD 2: 10,800+ BENGALI MOTIVATION GLOWING CARD!
        LinearLayout mCard = new LinearLayout(this); mCard.setOrientation(LinearLayout.VERTICAL);
        mCard.setBackgroundResource(R.drawable.bg_card_purple); mCard.setPadding(dp(16), dp(15), dp(16), dp(15));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, 0, 0, dp(12)); mCard.setLayoutParams(mlp);

        TextView tHead = new TextView(this);
        tHead.setText("🔥 ফায়ার ও বারাকাহ ভল্ট (" + MotivationEngine.getTotalCount(this) + "+ ইউনিক মোটিভেশন)");
        tHead.setTextColor(Color.parseColor("#F59E0B")); tHead.setTextSize(13.5f); tHead.setTypeface(null, Typeface.BOLD);

        final TextView tQuote = new TextView(this);
        tQuote.setText(MotivationEngine.getCurrentOrIdleQuote(this));
        tQuote.setTextColor(Color.WHITE); tQuote.setTextSize(15.5f); tQuote.setPadding(0, dp(12), 0, dp(14));

        Button bRead = new Button(this);
        bRead.setText("✅ পড়েছি — পরের আগুন দাও (+10 pts)");
        bRead.setTextColor(Color.parseColor("#060B16")); bRead.setAllCaps(false); bRead.setTextSize(13f); bRead.setTypeface(null, Typeface.BOLD);
        bRead.setBackgroundResource(R.drawable.bg_btn_primary);
        bRead.setOnClickListener(v -> {
            bounce(v);
            tQuote.setText(MotivationEngine.advanceQuoteOnRead(this, true));
            renderMotivationTab();
        });
        mCard.addView(tHead); mCard.addView(tQuote); mCard.addView(bRead);
        motivationContainer.addView(mCard);

        // CARD 3: BDT INCOME & PC FUND TRACKER CARD!
        long earned = MotivationEngine.getBdtEarned(this), goal = MotivationEngine.getBdtGoal(this);
        int pct = (int) Math.min(100L, (earned * 100L) / Math.max(1L, goal));
        LinearLayout iCard = new LinearLayout(this); iCard.setOrientation(LinearLayout.VERTICAL);
        iCard.setBackgroundResource(R.drawable.bg_card_emerald); iCard.setPadding(dp(15), dp(14), dp(15), dp(14));

        TextView tBdt = new TextView(this);
        tBdt.setText("💰 ইনকাম ও পিসি ফান্ড: ৳" + earned + " / ৳" + goal + " (" + pct + "%)");
        tBdt.setTextColor(Color.parseColor("#6EE7B7")); tBdt.setTextSize(13.5f); tBdt.setTypeface(null, Typeface.BOLD);
        ProgressBar pbBdt = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pbBdt.setMax(100); pbBdt.setProgress(pct);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8)); blp.setMargins(0, dp(8), 0, dp(10)); pbBdt.setLayoutParams(blp);

        Button bSale = new Button(this); bSale.setText("+৳ আজকের ইনকাম লগ করো (+50 pts) 💰");
        bSale.setTextColor(Color.parseColor("#060B16")); bSale.setAllCaps(false); bSale.setTypeface(null, Typeface.BOLD);
        bSale.setBackgroundResource(R.drawable.bg_btn_cyan);
        bSale.setOnClickListener(v -> {
            bounce(v);
            final EditText et = new EditText(this); et.setHint("কত টাকা ইনকাম হলো? (BDT)"); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("💰 আলহামদুলিল্লাহ! সেল লগ করো").setView(et).setPositiveButton("যোগ করো", (d, w) -> {
                try { MotivationEngine.addBdt(this, Long.parseLong(et.getText().toString().trim())); renderMotivationTab(); } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null).show();
        });
        iCard.addView(tBdt); iCard.addView(pbBdt); iCard.addView(bSale);
        motivationContainer.addView(iCard);
    }

    // =========================================================================
    // TAB 2: CONTROL HUB (10 Colorful X Site Cards + Dual-View + Cromite + Stealth + Bulk Global + SIM IP)
    // =========================================================================
    private void renderControlHubTab() {
        controlHubContainer.removeAllViews();

        // SECTION 1: 10 IMPORTANT SITES IN COLORFUL GLOWING 2-COLUMN CARDS!
        TextView hSites = new TextView(this);
        hSites.setText("🌟 ১০টি গুরুত্বপূর্ণ X ও সিকিউরিটি সাইট (১ ট্যাপে চালু)");
        hSites.setTextColor(Color.parseColor("#00E5FF")); hSites.setTextSize(13.5f); hSites.setTypeface(null, Typeface.BOLD);
        hSites.setPadding(0, 0, 0, dp(8));
        controlHubContainer.addView(hSites);

        JSONArray sites = ProfileDatabase.loadTop10Sites(this);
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
                    bounce(v);
                    if (profiles.length() > 0) {
                        try {
                            JSONObject p = new JSONObject(profiles.getJSONObject(0).toString());
                            p.put("start_url", s.optString("url"));
                            launchSingleProfile(p);
                        } catch (Exception ignored) {}
                    }
                });
                row.addView(c);
            }
            controlHubContainer.addView(row);
        }

        TextView hSys = new TextView(this);
        hSys.setText("⚙️ ইঞ্জিন, সিকিউরিটি ও বাল্ক কন্ট্রোল");
        hSys.setTextColor(Color.parseColor("#F59E0B")); hSys.setTextSize(13.5f); hSys.setTypeface(null, Typeface.BOLD);
        hSys.setPadding(0, dp(8), 0, dp(8));
        controlHubContainer.addView(hSys);

        boolean mvOn = ConfigStore.isMultiViewEnabled(this);
        controlHubContainer.addView(hubCard(
            "🖥️ Dual Multi-View মোড: " + (mvOn ? "ON (১ স্ক্রিনে ২টা ভিউ)" : "OFF (ডিফল্ট সিঙ্গেল ভিউ)"),
            "অন করলে সব প্রোফাইলে ওপরের ও নিচের ২টি আলাদা ভিউ চলবে",
            mvOn ? R.drawable.bg_card_running : R.drawable.bg_card_cyan,
            v -> { ConfigStore.setMultiViewEnabled(this, !mvOn); renderControlHubTab(); }
        ));

        boolean fullMask = ConfigStore.isFullMasking(this);
        controlHubContainer.addView(hubCard(
            "🛡️ GoLogin স্টিলথ: " + (fullMask ? "Full 12-Vector Mask" : "🟢 Clean Native (No Masking Detected)"),
            "ডিফল্টে Clean Native থাকে যাতে X-এর Arkose ক্যাপচা ও PixelScan ফ্ল্যাগ না খায়",
            R.drawable.bg_card_emerald,
            v -> { ConfigStore.setFullMasking(this, !fullMask); renderControlHubTab(); }
        ));

        boolean cromInst = CromiteBridge.isCromiteBrowserInstalled(this) || CromiteBridge.isCromiteWebViewInstalled(this);
        controlHubContainer.addView(hubCard(
            "🚀 Cromite C++ ইঞ্জিন ব্রিজ (" + (cromInst ? "🟢 ইনস্টলড" : "অপশনাল ডাউনলোড") + ")",
            CromiteBridge.getActiveWebViewEngineInfo(this),
            R.drawable.bg_card_purple,
            v -> showCromiteDialog()
        ));

        controlHubContainer.addView(hubCard(
            "⚙️ গ্লোবাল বাল্ক সেটিংস (জুম " + ConfigStore.getDefaultZoom(this) + "% • 100M+ UA)",
            "১ ক্লিকে সব প্রোফাইলের জুম, Start URL এবং 100% রিয়েল Chrome 134–139 UA বদলাও",
            R.drawable.bg_card_gold,
            v -> showGlobalBulkSettingsDialog()
        ));

        controlHubContainer.addView(hubCard(
            "📡 লাইভ SIM IP চেকার ও Airplane Mode Rotator",
            "আসল Grameenphone/Robi মোবাইল IP ও শেষ ৩০টি IP-র হিস্ট্রি চেক করো",
            R.drawable.bg_card_pink,
            v -> showRealIpDialog()
        ));
    }

    private int resolveColorCard(String col) {
        if ("emerald".equals(col)) return R.drawable.bg_card_emerald;
        if ("gold".equals(col)) return R.drawable.bg_card_gold;
        if ("purple".equals(col)) return R.drawable.bg_card_purple;
        if ("pink".equals(col)) return R.drawable.bg_card_pink;
        if ("blue".equals(col)) return R.drawable.bg_card_blue;
        return R.drawable.bg_card_cyan;
    }

    private LinearLayout hubCard(String title, String sub, int bgRes, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(bgRes); c.setPadding(dp(14), dp(13), dp(14), dp(13));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(9)); c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(13.4f); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(10.8f); t2.setPadding(0, dp(3), 0, 0);
        c.addView(t1); c.addView(t2);
        c.setOnClickListener(v -> { bounce(v); click.onClick(v); }); return c;
    }

    private void showCromiteDialog() {
        boolean useCt = ConfigStore.isUseCromiteCustomTabs(this);
        String[] opts = {
            "📥 অফিশিয়াল Cromite APK ডাউনলোড (GitHub)",
            (useCt ? "✅ Cromite Custom Tabs ব্রিজ: ON (বন্ধ করো)" : "⚡ Cromite Custom Tabs ব্রিজ: OFF (চালু করো)"),
            "🔍 বর্তমান অ্যাক্টিভ ইঞ্জিন ও ডিসপ্লে Hz চেক"
        };
        new AlertDialog.Builder(this).setTitle("🚀 Cromite C++ ইঞ্জিন").setItems(opts, (d, w) -> {
            if (w == 0) CromiteBridge.openOfficialCromiteDownload(this);
            else if (w == 1) { ConfigStore.setUseCromiteCustomTabs(this, !useCt); renderControlHubTab(); }
            else {
                new AlertDialog.Builder(this).setTitle("🔍 Engine & Display Status")
                    .setMessage(CromiteBridge.getActiveWebViewEngineInfo(this)
                        + "\n• Forced Display Smoothness: " + displayHz + " Hz"
                        + "\n• Cromite Installed: " + (CromiteBridge.isCromiteBrowserInstalled(this) ? "✅ YES" : "❌ NO"))
                    .setPositiveButton("ঠিক আছে", null).show();
            }
        }).show();
    }

    private void showGlobalBulkSettingsDialog() {
        String[] opts = {
            "🔎 সব প্রোফাইলের জুম বদলাও (বর্তমান: " + ConfigStore.getDefaultZoom(this) + "%)",
            "🔗 সব প্রোফাইলের স্টার্ট URL বদলাও",
            "🎭 সব প্রোফাইলে ফ্রেশ 100M+ রিয়েল Chrome 134–139 UA বসাও",
            "🟢 সব প্রোফাইলে সেফ পাবলিক @Username চেক (০% রিস্ক)"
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
            } else runSafePublicUsernameChecker(null);
        }).show();
    }

    private void showRealIpDialog() {
        String[] opts = { "📡 বর্তমান IP, ক্যারিয়ার ও ডুপ্লিকেট চেক", "✈️ Airplane Mode (নতুন SIM IP নাও)" };
        new AlertDialog.Builder(this).setTitle("📡 রিয়েল IP কন্ট্রোল").setItems(opts, (d, w) -> {
            if (w == 0) {
                Toast.makeText(this, "📡 লাইভ IP চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String rep = AccountCheckerEngine.fetchLiveIpAndLog(this);
                    handler.post(() -> new AlertDialog.Builder(this).setTitle("📡 Live IP Report").setMessage(rep).setPositiveButton("ঠিক আছে", null).show());
                }).start();
            } else {
                try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {}
            }
        }).show();
    }
}

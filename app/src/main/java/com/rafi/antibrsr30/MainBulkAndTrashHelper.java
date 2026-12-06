package com.rafi.antibrsr30;

import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainBulkAndTrashHelper {

    public static void showSmartSelectionMenu(final MainActivity act) {
        String[] opts = {
            "✅ ফোল্ডারের সব সিলেক্ট করো (Select All)",
            "❌ সব সিলেকশন বাদ দাও (Deselect All)",
            "🔄 ইনভার্ট সিলেকশন (উল্টা সিলেক্ট)",
            "🔢 রেঞ্জ সিলেক্ট (যেমন ১ থেকে ৫০)",
            "🟢 শুধু LIVE প্রোফাইল সিলেক্ট করো",
            "🔴 শুধু SUSPENDED প্রোফাইল সিলেক্ট করো",
            "🔑 শুধু যেগুলোতে auth_token নেই"
        };
        new AlertDialog.Builder(act).setTitle("☑️ স্মার্ট সিলেকশন").setItems(opts, (d, w) -> {
            JSONArray all = act.getProfilesRef();
            Set<String> sel = act.getSelectedIdsRef();
            String curFolder = act.getCurrentFolder();
            if (w == 0) {
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i);
                    if (o != null && ("All Profiles".equals(curFolder) || curFolder.equals(o.optString("folder")))) sel.add(o.optString("id"));
                }
                act.refreshUi();
            } else if (w == 1) {
                sel.clear(); act.refreshUi();
            } else if (w == 2) {
                Set<String> next = new HashSet<>();
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i);
                    if (o != null && ("All Profiles".equals(curFolder) || curFolder.equals(o.optString("folder")))) {
                        String id = o.optString("id");
                        if (!sel.contains(id)) next.add(id);
                    }
                }
                sel.clear(); sel.addAll(next); act.refreshUi();
            } else if (w == 3) {
                LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(36, 20, 36, 10);
                final EditText e1 = new EditText(act); e1.setHint("শুরু (যেমন: 1)"); e1.setInputType(InputType.TYPE_CLASS_NUMBER); e1.setText("1");
                final EditText e2 = new EditText(act); e2.setHint("শেষ (যেমন: 50)"); e2.setInputType(InputType.TYPE_CLASS_NUMBER); e2.setText("50");
                lay.addView(e1); lay.addView(e2);
                new AlertDialog.Builder(act).setTitle("🔢 রেঞ্জ সিলেক্ট").setView(lay).setPositiveButton("সিলেক্ট", (d2, w2) -> {
                    try {
                        int from = Math.max(1, Integer.parseInt(e1.getText().toString().trim()));
                        int to = Math.max(from, Integer.parseInt(e2.getText().toString().trim()));
                        sel.clear();
                        int pos = 0;
                        for (int i = 0; i < all.length(); i++) {
                            JSONObject o = all.optJSONObject(i);
                            if (o != null && ("All Profiles".equals(curFolder) || curFolder.equals(o.optString("folder")))) {
                                pos++;
                                if (pos >= from && pos <= to) sel.add(o.optString("id"));
                            }
                        }
                        act.refreshUi();
                    } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 4 || w == 5 || w == 6) {
                sel.clear();
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i); if (o == null) continue;
                    String st = o.optString("x_status", "NEW");
                    String tk = o.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(o.optString("cookies_header")));
                    if ((w == 4 && "LIVE".equals(st)) || (w == 5 && "SUSPENDED".equals(st)) || (w == 6 && tk.isEmpty())) sel.add(o.optString("id"));
                }
                act.refreshUi();
                Toast.makeText(act, "সিলেক্ট হয়েছে: " + sel.size() + "টি ✅", Toast.LENGTH_SHORT).show();
            }
        }).show();
    }

    // ⚡ CATEGORIZED 30+ BULK HUB (Smart Batch Chunked + Auto Undo Guard!)
    public static void showCategorizedBulkHub(final MainActivity act) {
        final Set<String> sel = act.getSelectedIdsRef();
        if (sel.isEmpty()) { Toast.makeText(act, "আগে অন্তত ১টি প্রোফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
        String[] cats = {
            "🌐 ১. প্রক্সি, UA ও ডিভাইস ফিঙ্গারপ্রিন্ট (৭ টুলস)",
            "🍪 ২. কুকি, auth_token ও লাইভ চেক (৫ টুলস)",
            "📁 ৩. ফোল্ডার, রিনেম, ট্যাগ ও স্ট্যাটাস (৯ টুলস)",
            "🤖 ৪. অফলাইন আইডি, ক্লোন ও এক্সপোর্ট (৫ টুলস)",
            "🗑️ ৫. ট্র্যাশ, ওয়াইপ ও ↩️ আনডু (৪ টুলস)"
        };
        new AlertDialog.Builder(act).setTitle("⚡ বাল্ক কন্ট্রোল হাব (" + sel.size() + "টি সিলেক্টেড)").setItems(cats, (d, c) -> {
            if (c == 0) showNetworkBulkGroup(act, sel);
            else if (c == 1) showCookieBulkGroup(act, sel);
            else if (c == 2) showOrganizeBulkGroup(act, sel);
            else if (c == 3) showAiExportBulkGroup(act, sel);
            else showTrashUndoBulkGroup(act, sel);
        }).show();
    }

    private static void showBatchReport(MainActivity act, SmartBatchEngine.BatchResult r) {
        act.reloadProfilesAndRefresh();
        new AlertDialog.Builder(act).setTitle("⚡ ব্যাচ রিপোর্ট ✅").setMessage(r.logSummary).setPositiveButton("ঠিক আছে", null).show();
    }

    private static void showNetworkBulkGroup(final MainActivity act, final Set<String> sel) {
        String[] acts = {
            "🌐 বাল্ক প্রক্সি বসাও (প্রতি লাইনে ১টি)",
            "🔄 সেভ করা প্রক্সি থেকে রাউন্ড-রবিন বসাও",
            "🧹 সব সিলেক্টেড প্রক্সি ক্লিয়ার (Direct IP)",
            "🎲 ফ্রেশ Chrome Mobile UA রোটেশন",
            "🎭 GoLogin ডিভাইস ফিঙ্গারপ্রিন্ট রোটেশন",
            "🔗 স্টার্ট URL পরিবর্তন করো",
            "🖥️ ডেস্কটপ / মোবাইল মোড টগল"
        };
        new AlertDialog.Builder(act).setTitle("🌐 নেটওয়ার্ক ও ফিঙ্গারপ্রিন্ট বাল্ক").setItems(acts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(act); et.setHint("ip:port (প্রতি লাইনে ১টি)"); et.setMinLines(4);
                new AlertDialog.Builder(act).setTitle("🌐 বাল্ক প্রক্সি").setView(et).setPositiveButton("বসাও", (d2, w2) -> {
                    final String[] lines = et.getText().toString().trim().split("\n");
                    showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Bulk Assign Proxies", (p, i) -> {
                        if (i >= lines.length) return false;
                        p.put("proxy", lines[i].trim());
                        return true;
                    }));
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                JSONArray pxArr = ProfileStore.loadProxies(act);
                List<String> pool = new ArrayList<>();
                for (int i = 0; i < pxArr.length(); i++) pool.add(pxArr.optString(i));
                showBatchReport(act, SmartBatchEngine.bulkRotateRoundRobinProxies(act, sel, pool));
            } else if (w == 2) {
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Clear Proxies", (p, i) -> { p.put("proxy", ""); return true; }));
            } else if (w == 3) {
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Rotate Chrome UAs", (p, i) -> { p.put("ua", FingerprintDatabase.pickRandomMobileUA(act)); return true; }));
            } else if (w == 4) {
                showBatchReport(act, SmartBatchEngine.bulkRotateDeviceFingerprints(act, sel));
            } else if (w == 5) {
                promptChunkedField(act, sel, "start_url", "🔗 নতুন স্টার্ট URL লেখো (যেমন https://ads.x.com/)");
            } else {
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Toggle Desktop Mode", (p, i) -> { p.put("desktop", !p.optBoolean("desktop", false)); return true; }));
            }
        }).show();
    }

    private static void showCookieBulkGroup(final MainActivity act, final Set<String> sel) {
        String[] acts = {
            "🍪 বাল্ক auth_token বসাও (প্রতি লাইনে ১টি)",
            "📋 সিলেক্ট করা সব auth_token কপি করো",
            "📋 সব ফুল ক্রেডেনশিয়াল কপি (user:pass:mail:token)",
            "🔍 ৪-API X লাইভ স্ট্যাটাস চেক (সিলেক্টেড)",
            "🧹 সিলেক্ট করা সব টোকেন ও কুকি মুছো"
        };
        new AlertDialog.Builder(act).setTitle("🍪 কুকি ও অথেনটিকেশন বাল্ক").setItems(acts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(act); et.setHint("auth_token=...; (প্রতি লাইনে ১টি)"); et.setMinLines(5);
                new AlertDialog.Builder(act).setTitle("🍪 বাল্ক auth_token").setView(et).setPositiveButton("বসাও", (d2, w2) -> {
                    final String[] lines = et.getText().toString().trim().split("\n");
                    showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Bulk Assign Tokens", (p, i) -> {
                        if (i >= lines.length) return false;
                        String t = lines[i].trim().replace("auth_token=", "").replace(";", "").trim();
                        if (t.isEmpty()) return false;
                        p.put("auth_token", t);
                        p.put("cookies_header", "auth_token=" + t + ";");
                        return true;
                    }));
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1 || w == 2) {
                JSONArray all = act.getProfilesRef();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i);
                    if (o == null || !sel.contains(o.optString("id"))) continue;
                    String t = o.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(o.optString("cookies_header")));
                    if (w == 1) { if (!t.isEmpty()) sb.append("auth_token=").append(t).append(";\n"); }
                    else sb.append(o.optString("x_user")).append(":").append(o.optString("x_pass")).append(":").append(o.optString("x_email")).append(":").append(t).append("\n");
                }
                act.copyClip(w == 1 ? "Bulk auth_tokens" : "Bulk Credentials", sb.toString().trim());
            } else if (w == 3) {
                act.run4ApiXChecker(new HashSet<>(sel));
            } else {
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Wipe Tokens", (p, i) -> {
                    p.put("auth_token", ""); p.put("cookies_header", ""); p.put("cookies_json", "[]"); return true;
                }));
            }
        }).show();
    }

    private static void showOrganizeBulkGroup(final MainActivity act, final Set<String> sel) {
        String[] acts = {
            "📁 অন্য ফোল্ডারে মুভ করো",
            "🏷️ বাল্ক ট্যাগ সেট করো",
            "📝 বাল্ক নোট বসাও",
            "✏️ সিরিয়াল প্রিফিক্স রিনেম (যেমন VIP-1, VIP-2)",
            "📌 পিন / আনপিন টগল করো",
            "🎛️ ফ্লোটিং ডক ON/OFF টগল করো",
            "🟢 স্ট্যাটাস LIVE মার্ক করো",
            "🔴 স্ট্যাটাস SUSPENDED মার্ক করো",
            "🟡 স্ট্যাটাস NEW রিসেট করো"
        };
        new AlertDialog.Builder(act).setTitle("📁 অর্গানাইজ ও স্ট্যাটাস বাল্ক").setItems(acts, (d, w) -> {
            if (w == 0) promptChunkedField(act, sel, "folder", "📁 ফোল্ডারের নাম লেখো");
            else if (w == 1) promptChunkedField(act, sel, "tag", "🏷️ ট্যাগ লেখো (যেমন VIP / Ads)");
            else if (w == 2) promptChunkedField(act, sel, "note", "📝 নোট লেখো");
            else if (w == 3) {
                final EditText et = new EditText(act); et.setHint("প্রিফিক্স (যেমন: VIP-)"); et.setText("VIP-");
                new AlertDialog.Builder(act).setTitle("✏️ বাল্ক রিনেম").setView(et).setPositiveButton("বদলাও", (d2, w2) -> {
                    final String pref = et.getText().toString().trim();
                    showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Bulk Prefix Rename", (p, i) -> { p.put("name", pref + (i + 1)); return true; }));
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 4) showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Toggle Pin", (p, i) -> { p.put("pinned", !p.optBoolean("pinned", false)); return true; }));
            else if (w == 5) showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Toggle Dock", (p, i) -> { p.put("dock_on", !p.optBoolean("dock_on", true)); return true; }));
            else {
                final String st = w == 6 ? "LIVE" : (w == 7 ? "SUSPENDED" : "NEW");
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Mark " + st, (p, i) -> { p.put("x_status", st); return true; }));
            }
        }).show();
    }

    private static void showAiExportBulkGroup(final MainActivity act, final Set<String> sel) {
        String[] acts = {
            "🎲 অফলাইন পাসওয়ার্ড/DOB/নাম জেনারেট করো",
            "📋 সিলেক্টেড প্রোফাইলগুলো ক্লোন করো",
            "📄 Google Sheets CSV এক্সপোর্ট করো",
            "📦 JSON বান্ডেল হিসেবে কপি করো",
            "🛡️ স্টিলথ ওভাররাইড টগল (Full Mask / X-Safe)"
        };
        new AlertDialog.Builder(act).setTitle("🤖 আইডি, ক্লোন ও এক্সপোর্ট").setItems(acts, (d, w) -> {
            if (w == 0) {
                showBatchReport(act, SmartBatchEngine.bulkAssignOfflineIdentities(act, sel));
            } else if (w == 1) {
                ProfileStore.saveUndoSnapshot(act);
                JSONArray all = ProfileStore.loadProfiles(act);
                int origLen = all.length(), cloned = 0; Random r = new Random();
                for (int i = 0; i < origLen; i++) {
                    JSONObject o = all.optJSONObject(i);
                    if (o != null && sel.contains(o.optString("id"))) {
                        try {
                            JSONObject cp = new JSONObject(o.toString());
                            cp.put("id", "B30_" + System.currentTimeMillis() + "_" + r.nextInt(99999));
                            cp.put("name", o.optString("name") + " (Copy)");
                            all.put(cp); cloned++;
                        } catch (Exception ignored) {}
                    }
                }
                ProfileStore.saveProfiles(act, all);
                act.reloadProfilesAndRefresh();
                Toast.makeText(act, "📋 " + cloned + "টি প্রোফাইল ক্লোন হয়েছে ✅", Toast.LENGTH_LONG).show();
            } else if (w == 2) {
                try {
                    JSONArray all = act.getProfilesRef();
                    List<JSONObject> picked = new ArrayList<>();
                    for (int i = 0; i < all.length(); i++) { JSONObject o = all.optJSONObject(i); if (o != null && sel.contains(o.optString("id"))) picked.add(o); }
                    File f = ProfileStore.exportProfilesCsv(act, picked);
                    Toast.makeText(act, "📄 CSV সেভ হয়েছে:\n" + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(act, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            } else if (w == 3) {
                try {
                    JSONArray all = act.getProfilesRef(), out = new JSONArray();
                    for (int i = 0; i < all.length(); i++) { JSONObject o = all.optJSONObject(i); if (o != null && sel.contains(o.optString("id"))) out.put(o); }
                    act.copyClip("Selected JSON Bundle", out.toString(2));
                } catch (Exception ignored) {}
            } else {
                showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Toggle Per-Profile Stealth", (p, i) -> { p.put("stealth_override", !p.optBoolean("stealth_override", false)); return true; }));
            }
        }).show();
    }

    private static void showTrashUndoBulkGroup(final MainActivity act, final Set<String> sel) {
        String[] acts = {
            "🗑️ সিলেক্টেড প্রোফাইল ট্র্যাশে পাঠাও",
            "↩️ শেষ বাল্ক অ্যাকশন ফিরিয়ে আনো (Undo)",
            "🔎 ডুপ্লিকেট ইউজার/টোকেন অডিট দেখো",
            "🎯 কাস্টম ব্যাচ চাঙ্ক সাইজ সেট করো"
        };
        new AlertDialog.Builder(act).setTitle("🗑️ ট্র্যাশ ও সেফটি").setItems(acts, (d, w) -> {
            if (w == 0) {
                ProfileStore.saveUndoSnapshot(act);
                JSONArray all = ProfileStore.loadProfiles(act), keep = new JSONArray(), trash = ProfileStore.loadTrash(act);
                int moved = 0;
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i); if (o == null) continue;
                    if (sel.contains(o.optString("id"))) { trash.put(o); moved++; }
                    else keep.put(o);
                }
                sel.clear();
                ProfileStore.saveProfiles(act, keep);
                ProfileStore.saveTrash(act, trash);
                act.reloadProfilesAndRefresh();
                Toast.makeText(act, "🗑️ " + moved + "টি প্রোফাইল ট্র্যাশে পাঠানো হয়েছে (Undo সম্ভব!)", Toast.LENGTH_LONG).show();
            } else if (w == 1) {
                boolean ok = ProfileStore.restoreUndoSnapshot(act);
                act.reloadProfilesAndRefresh();
                Toast.makeText(act, ok ? "↩️ আগের অবস্থায় ফিরে এসেছে ✅" : "কোনো Undo স্ন্যাপশট নেই!", Toast.LENGTH_LONG).show();
            } else if (w == 2) {
                new AlertDialog.Builder(act).setTitle("🕵️ ডুপ্লিকেট অডিট").setMessage(ProfileStore.scanDuplicatesReport(act)).setPositiveButton("ঠিক আছে", null).show();
            } else {
                final EditText et = new EditText(act); et.setInputType(InputType.TYPE_CLASS_NUMBER); et.setText(String.valueOf(DevConfigStore.getBatchChunkSize(act)));
                new AlertDialog.Builder(act).setTitle("ব্যাচ চাঙ্ক সাইজ (10–500)").setView(et).setPositiveButton("সেভ", (d2, w2) -> {
                    try { int sz = Math.max(10, Math.min(500, Integer.parseInt(et.getText().toString().trim()))); act.getSp().edit().putInt("bulk_chunk_size", sz).apply(); Toast.makeText(act, "Chunk Size: " + sz + " ✅", Toast.LENGTH_SHORT).show(); } catch (Exception ignored) {}
                }).show();
            }
        }).show();
    }

    private static void promptChunkedField(final MainActivity act, final Set<String> sel, final String key, String title) {
        final EditText et = new EditText(act); et.setHint(title);
        new AlertDialog.Builder(act).setTitle(title).setView(et).setPositiveButton("বসাও", (d, w) -> {
            final String val = et.getText().toString().trim();
            if ("folder".equals(key) && !val.isEmpty()) act.ensureFolderExists(val);
            showBatchReport(act, SmartBatchEngine.runChunkedUpdate(act, sel, "Set " + key, (p, i) -> { p.put(key, val); return true; }));
        }).setNegativeButton("বাতিল", null).show();
    }

    // 🗑️ DEEP TRASH HUB (10 Deep Sub-Tools inside Trash!)
    public static void showDeepTrashHub(final MainActivity act) {
        final JSONArray trash = ProfileStore.loadTrash(act);
        if (trash.length() == 0) { Toast.makeText(act, "🗑️ ট্র্যাশ বিন একদম খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] acts = {
            "♻️ ১. সিঙ্গেল প্রোফাইল বেছে রিস্টোর করো",
            "♻️ ২. সব প্রোফাইল একসাথে রিস্টোর (" + trash.length() + "টি)",
            "🎭 ৩. সব রিস্টোর + নতুন ফ্রেশ Chrome UA দাও",
            "🟢 ৪. শুধু LIVE প্রোফাইলগুলো রিস্টোর করো",
            "🔑 ৫. ট্র্যাশের সব auth_token কপি করো",
            "📋 ৬. ট্র্যাশের সব ক্রেডেনশিয়াল কপি করো",
            "📄 ৭. ট্র্যাশ প্রোফাইল CSV এক্সপোর্ট করো",
            "💻 ৮. ট্র্যাশের Raw JSON দেখো ও কপি করো",
            "🧹 ৯. শুধু Dead/Suspended মুছে ফেলো",
            "🗑️ ১০. পুরো ট্র্যাশ চিরতরে খালি করো"
        };
        new AlertDialog.Builder(act).setTitle("🗑️ ডিপ ট্র্যাশ হাব (" + trash.length() + "টি • ১০ সাব-টুল)").setItems(acts, (d, w) -> {
            JSONArray profiles = ProfileStore.loadProfiles(act);
            if (w == 0) {
                String[] it = new String[trash.length()];
                for (int i = 0; i < trash.length(); i++) it[i] = "♻️ " + trash.optJSONObject(i).optString("name") + " (" + trash.optJSONObject(i).optString("x_status") + ")";
                new AlertDialog.Builder(act).setTitle("কোনটি রিস্টোর করবে?").setItems(it, (d2, w2) -> {
                    profiles.put(trash.optJSONObject(w2)); trash.remove(w2);
                    ProfileStore.saveProfiles(act, profiles); ProfileStore.saveTrash(act, trash);
                    act.reloadProfilesAndRefresh(); Toast.makeText(act, "♻️ রিস্টোর হয়েছে ✅", Toast.LENGTH_SHORT).show();
                }).show();
            } else if (w == 1 || w == 2) {
                int c = trash.length();
                for (int i = 0; i < trash.length(); i++) {
                    JSONObject o = trash.optJSONObject(i); if (o == null) continue;
                    if (w == 2) { try { o.put("ua", FingerprintDatabase.pickRandomMobileUA(act)); } catch (Exception ignored) {} }
                    profiles.put(o);
                }
                ProfileStore.saveProfiles(act, profiles); ProfileStore.saveTrash(act, new JSONArray());
                act.reloadProfilesAndRefresh();
                Toast.makeText(act, "♻️ " + c + "টি রিস্টোর সফল" + (w == 2 ? " + ফ্রেশ UA ✅" : " ✅"), Toast.LENGTH_LONG).show();
            } else if (w == 3) {
                JSONArray remain = new JSONArray(); int rCnt = 0;
                for (int i = 0; i < trash.length(); i++) {
                    JSONObject o = trash.optJSONObject(i); if (o == null) continue;
                    if ("LIVE".equals(o.optString("x_status"))) { profiles.put(o); rCnt++; } else remain.put(o);
                }
                ProfileStore.saveProfiles(act, profiles); ProfileStore.saveTrash(act, remain);
                act.reloadProfilesAndRefresh(); Toast.makeText(act, "🟢 " + rCnt + "টি LIVE রিস্টোর হয়েছে ✅", Toast.LENGTH_LONG).show();
            } else if (w == 4 || w == 5) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < trash.length(); i++) {
                    JSONObject o = trash.optJSONObject(i); if (o == null) continue;
                    String t = o.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(o.optString("cookies_header")));
                    if (w == 4) { if (!t.isEmpty()) sb.append("auth_token=").append(t).append(";\n"); }
                    else sb.append(o.optString("x_user")).append(":").append(o.optString("x_pass")).append(":").append(o.optString("x_email")).append(":").append(t).append("\n");
                }
                act.copyClip(w == 4 ? "Trash Tokens" : "Trash Credentials", sb.toString().trim());
            } else if (w == 6) {
                try {
                    List<JSONObject> l = new ArrayList<>();
                    for (int i = 0; i < trash.length(); i++) l.add(trash.getJSONObject(i));
                    File f = ProfileStore.exportProfilesCsv(act, l);
                    Toast.makeText(act, "📄 Trash CSV: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
                } catch (Exception ignored) {}
            } else if (w == 7) {
                try {
                    final EditText et = new EditText(act); et.setText(trash.toString(2)); et.setTextSize(10.5f); et.setMinLines(8);
                    new AlertDialog.Builder(act).setTitle("💻 ট্র্যাশ Raw JSON").setView(et)
                        .setPositiveButton("📋 কপি", (d2, w2) -> act.copyClip("Trash JSON", et.getText().toString()))
                        .setNegativeButton("বন্ধ", null).show();
                } catch (Exception ignored) {}
            } else if (w == 8) {
                JSONArray keep = new JSONArray(); int purged = 0;
                for (int i = 0; i < trash.length(); i++) {
                    JSONObject o = trash.optJSONObject(i); if (o == null) continue;
                    if ("SUSPENDED".equals(o.optString("x_status"))) purged++; else keep.put(o);
                }
                ProfileStore.saveTrash(act, keep); act.reloadProfilesAndRefresh();
                Toast.makeText(act, "🧹 " + purged + "টি Dead প্রোফাইল স্থায়ীভাবে মোছা হয়েছে", Toast.LENGTH_SHORT).show();
            } else {
                ProfileStore.saveTrash(act, new JSONArray()); act.reloadProfilesAndRefresh();
                Toast.makeText(act, "🗑️ পুরো ট্র্যাশ খালি করা হয়েছে ✅", Toast.LENGTH_SHORT).show();
            }
        }).show();
    }
}

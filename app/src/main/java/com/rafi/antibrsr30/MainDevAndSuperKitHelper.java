package com.rafi.antibrsr30;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainDevAndSuperKitHelper {

    private static int dp(MainActivity act, int v) { return Math.round(v * act.getResources().getDisplayMetrics().density); }
    private static EditText mkEdit(MainActivity act, String h, String v) { EditText e = new EditText(act); e.setHint(h); e.setText(v); e.setTextSize(12.5f); return e; }

    // 🎨 VISUAL DEV CUSTOMIZER (Includes Default 85% Zoom, Compact Cards, Safe Mode, Automation Speed!)
    public static void showVisualDevStudio(final MainActivity act) {
        final SharedPreferences sp = act.getSp();
        ScrollView sv = new ScrollView(act);
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));

        TextView tTheme = new TextView(act); tTheme.setText("🎨 থিম বেছে নাও:"); tTheme.setTextSize(12f);
        final Spinner spT = new Spinner(act);
        spT.setAdapter(new ArrayAdapter<>(act, android.R.layout.simple_spinner_dropdown_item, new String[]{
            "🌌 Obsidian Slate (মডার্ন ডিফল্ট)", "🖤 Pure AMOLED Pitch Black", "🌿 Emerald Dark",
            "🔥 Warm Carbon Dark", "💜 Deep Violet Dark", "☀️ Clean Daylight"
        }));
        spT.setSelection(DevConfigStore.getThemeIdx(act));

        TextView tSpd = new TextView(act); tSpd.setText("⚡ ডিফল্ট অটোমেশন স্পিড:"); tSpd.setTextSize(12f); tSpd.setPadding(0, dp(act, 6), 0, 0);
        final Spinner spSpd = new Spinner(act);
        final String[] spds = {"SAFE", "FAST", "TURBO"};
        spSpd.setAdapter(new ArrayAdapter<>(act, android.R.layout.simple_spinner_dropdown_item, new String[]{
            "🐢 SAFE (হিউম্যান ডিলে)", "⚡ FAST (দ্রুত কাজ)", "🔥 TURBO (ব্যানের আগেই র‍্যাপিড!)"
        }));
        String curSpd = DevConfigStore.getAutoSpeedMode(act);
        spSpd.setSelection("TURBO".equals(curSpd) ? 2 : ("SAFE".equals(curSpd) ? 0 : 1));

        final EditText etZoom = mkEdit(act, "🔎 ডিফল্ট ব্রাউজার জুম % (ডিফল্ট 85, রেঞ্জ 50–130)", String.valueOf(DevConfigStore.getDefaultZoomPct(act)));
        etZoom.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etRad = mkEdit(act, "কার্ড রেডিয়াস (4–28)", String.valueOf(DevConfigStore.getCardRadius(act))); etRad.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etPad = mkEdit(act, "কার্ড প্যাডিং (6–20)", String.valueOf(DevConfigStore.getCardPadding(act))); etPad.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etVib = mkEdit(act, "ভাইব্রেশন ms (0=OFF, 18=ডিফল্ট)", String.valueOf(DevConfigStore.getVibrateMs(act))); etVib.setInputType(InputType.TYPE_CLASS_NUMBER);

        final CheckBox cComp = new CheckBox(act); cComp.setText("📱 কমপ্যাক্ট প্রোফাইল কার্ড (এক স্ক্রিনে বেশি আইডি)"); cComp.setChecked(DevConfigStore.isCompactCards(act));
        final CheckBox cNeon = new CheckBox(act); cNeon.setText("✨ ৬ রঙের নিওন গ্লো বর্ডার"); cNeon.setChecked(DevConfigStore.isNeonGlow(act));
        final CheckBox cDance = new CheckBox(act); cDance.setText("🕺 বাউন্সি ডান্স ক্লিক অ্যানিমেশন"); cDance.setChecked(DevConfigStore.isDanceAnim(act));
        final CheckBox cSnd = new CheckBox(act); cSnd.setText("🔊 ক্লিক সাউন্ড এফেক্ট"); cSnd.setChecked(DevConfigStore.isSoundOn(act));
        final CheckBox cHud = new CheckBox(act); cHud.setText("🤲 হোমপেজে বারাকাহ ৳১০ লাখ+ HUD দেখাও"); cHud.setChecked(DevConfigStore.isHudVisible(act));
        final CheckBox cSc = new CheckBox(act); cSc.setText("🌐 ব্রাউজারে ওপরে গ্লোবাল শর্টকাট বার দেখাও"); cSc.setChecked(DevConfigStore.isShortcutsVisible(act));
        final CheckBox cSn = new CheckBox(act); cSn.setText("💾 বের হওয়ার সময় অটো কুকি স্ন্যাপশট"); cSn.setChecked(DevConfigStore.isAutoSnapshot(act));
        final CheckBox cCk = new CheckBox(act); cCk.setText("🍪 Full Cookies Mode (OFF = শুধু auth_token=xxxx;)"); cCk.setChecked(DevConfigStore.isFullCookiesMode(act));
        final CheckBox cPoc = new CheckBox(act); cPoc.setText("🛡️ Pause-on-Challenge (ক্যাপচা/লক দেখলে অটো পজ)"); cPoc.setChecked(DevConfigStore.isPauseOnChallenge(act));
        final CheckBox cSafe = new CheckBox(act); cSafe.setText("🛟 Safe Mode (ভাঙা hotpatch/Global JS বাইপাস)"); cSafe.setChecked(DevConfigStore.isSafeMode(act));

        lay.addView(tTheme); lay.addView(spT); lay.addView(tSpd); lay.addView(spSpd);
        lay.addView(etZoom); lay.addView(etRad); lay.addView(etPad); lay.addView(etVib);
        lay.addView(cComp); lay.addView(cNeon); lay.addView(cDance); lay.addView(cSnd);
        lay.addView(cHud); lay.addView(cSc); lay.addView(cSn); lay.addView(cCk); lay.addView(cPoc); lay.addView(cSafe);
        sv.addView(lay);

        new AlertDialog.Builder(act).setTitle("🎨 ভিজ্যুয়াল ও জুম (85%) কাস্টমাইজার").setView(sv)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                SharedPreferences.Editor e = sp.edit();
                e.putInt("dev_theme", spT.getSelectedItemPosition());
                e.putString("auto_speed_mode", spds[spSpd.getSelectedItemPosition()]);
                try { e.putInt("dev_zoom_pct", Math.max(50, Math.min(130, Integer.parseInt(etZoom.getText().toString().trim())))); } catch (Exception ignored) {}
                try { e.putInt("dev_radius", Math.max(4, Math.min(28, Integer.parseInt(etRad.getText().toString().trim())))); } catch (Exception ignored) {}
                try { e.putInt("dev_pad", Math.max(6, Math.min(20, Integer.parseInt(etPad.getText().toString().trim())))); } catch (Exception ignored) {}
                try { e.putInt("dev_vib_ms", Math.max(0, Math.min(60, Integer.parseInt(etVib.getText().toString().trim())))); } catch (Exception ignored) {}
                e.putBoolean("dev_compact_cards", cComp.isChecked()).putBoolean("dev_neon", cNeon.isChecked())
                 .putBoolean("dev_dance", cDance.isChecked()).putBoolean("ui_sound", cSnd.isChecked())
                 .putBoolean("dev_show_hud", cHud.isChecked()).putBoolean("dev_show_sc", cSc.isChecked())
                 .putBoolean("dev_auto_snap", cSn.isChecked()).putBoolean("full_cookies_mode", cCk.isChecked())
                 .putBoolean("auto_pause_challenge", cPoc.isChecked()).putBoolean("dev_safe_mode", cSafe.isChecked()).apply();
                act.rebuildShellAndRefresh();
                Toast.makeText(act, "🎨 সব কাস্টম সেটিং সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton("♻️ Factory Reset", (d, w) -> { DevConfigStore.resetAllToFactory(act); act.rebuildShellAndRefresh(); Toast.makeText(act, "♻️ ডিফল্ট সেটিংয়ে ফিরেছে (Zoom 85%)", Toast.LENGTH_SHORT).show(); })
            .setNegativeButton("বাতিল", null).show();
    }

    // 🛡️ GOLOGIN-STYLE 12-VECTOR STEALTH CONTROL ROOM
    public static void showMasterStealthDialog(final MainActivity act) {
        final SharedPreferences sp = act.getSp();
        ScrollView sv = new ScrollView(act); sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));

        TextView head = new TextView(act);
        head.setText("🛡️ অফলাইন ডাটাবেস: " + FingerprintDatabase.getTotalVectorCount(act) + "টি রিয়েল ডিভাইস ও GPU/UA ভেক্টর লোডেড ✅\nNative toString() ক্লোকিং সক্রিয় — চাইলে ১ ট্যাপে Full Mask ↔ X-Safe বদলাও!");
        head.setTextColor(Color.parseColor("#A7F3D0")); head.setTextSize(11f); head.setPadding(0, 0, 0, dp(act, 8));
        lay.addView(head);

        final CheckBox cbM = mkChk(act, "🎭 মাস্টার ফুল হার্ডওয়্যার মাস্কিং (OFF = X-Safe মোড)", DevConfigStore.isFullStealthMask(act));
        final CheckBox cbW = mkChk(act, "🛡️ WebRTC আসল IP লিক ব্লক", sp.getBoolean("stealth_webrtc_off", true));
        final CheckBox cbC = mkChk(act, "🎨 Canvas 2D নয়েজ মাস্কিং", sp.getBoolean("stealth_canvas_mask", true));
        final CheckBox cbG = mkChk(act, "🎮 WebGL / WebGL2 GPU মাস্কিং", sp.getBoolean("stealth_webgl_mask", true));
        final CheckBox cbAu = mkChk(act, "🔊 AudioContext ফিঙ্গারপ্রিন্ট মাস্কিং", sp.getBoolean("stealth_audio_mask", true));
        final CheckBox cbSc = mkChk(act, "📐 Screen Width/Height ও DPR ম্যাচিং", sp.getBoolean("stealth_screen_mask", true));
        final CheckBox cbMd = mkChk(act, "🎥 MediaDevices (Camera/Mic) মাস্কিং", sp.getBoolean("stealth_media_mask", true));
        final CheckBox cbSn = mkChk(act, "🧭 Gyro/Accel সেন্সর লিক ব্লক", sp.getBoolean("stealth_sensor_mask", true));
        final CheckBox cbGe = mkChk(act, "📍 Geolocation GPS ব্লক", sp.getBoolean("stealth_geo_block", true));
        final CheckBox cbBt = mkChk(act, "🔋 Battery API মাস্কিং", sp.getBoolean("stealth_battery_mask", true));
        final CheckBox cbTz = mkChk(act, "🌍 Timezone স্পুফ (US UTC-5)", sp.getBoolean("stealth_tz_mask", false));
        final CheckBox cbLg = mkChk(act, "🗣️ Language স্পুফ (en-US)", sp.getBoolean("stealth_lang_mask", false));
        final CheckBox cbA = mkChk(act, "🚫 AdBlocker (X-এর জন্য ডিফল্ট OFF)", sp.getBoolean("global_adblock", false));
        final CheckBox cbD = mkChk(act, "🌙 সব ওয়েবসাইটে Force Dark Mode", sp.getBoolean("global_force_dark", false));

        lay.addView(cbM); lay.addView(cbW); lay.addView(cbC); lay.addView(cbG); lay.addView(cbAu);
        lay.addView(cbSc); lay.addView(cbMd); lay.addView(cbSn); lay.addView(cbGe); lay.addView(cbBt);
        lay.addView(cbTz); lay.addView(cbLg); lay.addView(cbA); lay.addView(cbD);
        sv.addView(lay);

        new AlertDialog.Builder(act).setTitle("🛡️ GoLogin ১২-ভেক্টর স্টিলথ কন্ট্রোল রুম").setView(sv)
            .setPositiveButton("সব সেভ করো ✅", (d, w) -> {
                sp.edit().putBoolean("stealth_full_mask", cbM.isChecked()).putBoolean("stealth_webrtc_off", cbW.isChecked())
                 .putBoolean("stealth_canvas_mask", cbC.isChecked()).putBoolean("stealth_webgl_mask", cbG.isChecked())
                 .putBoolean("stealth_audio_mask", cbAu.isChecked()).putBoolean("stealth_screen_mask", cbSc.isChecked())
                 .putBoolean("stealth_media_mask", cbMd.isChecked()).putBoolean("stealth_sensor_mask", cbSn.isChecked())
                 .putBoolean("stealth_geo_block", cbGe.isChecked()).putBoolean("stealth_battery_mask", cbBt.isChecked())
                 .putBoolean("stealth_tz_mask", cbTz.isChecked()).putBoolean("stealth_lang_mask", cbLg.isChecked())
                 .putBoolean("global_adblock", cbA.isChecked()).putBoolean("global_force_dark", cbD.isChecked()).apply();
                Toast.makeText(act, "🛡️ ১২-ভেক্টর স্টিলথ আপডেট হয়েছে ✅", Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton("🟢 ১-ট্যাপ X-Safe", (d, w) -> {
                sp.edit().putBoolean("stealth_full_mask", false).putBoolean("stealth_webrtc_off", true).putBoolean("global_adblock", false).apply();
                Toast.makeText(act, "🟢 X-Safe মোড চালু হয়েছে ✅", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বাতিল", null).show();
    }

    private static CheckBox mkChk(MainActivity act, String txt, boolean chk) {
        CheckBox c = new CheckBox(act); c.setText(txt); c.setTextColor(Color.WHITE); c.setTextSize(12f); c.setChecked(chk); return c;
    }

    // 🤖 OFFLINE AI PLAYGROUND (Zero Internet Required!)
    public static void showOfflineAiPlayground(final MainActivity act) {
        ScrollView sv = new ScrollView(act);
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));

        TextView tv = new TextView(act);
        tv.setText("🧠 লোকাল অফলাইন AI ইঞ্জিন (" + LocalAiEngine.getTemplateCount(act) + "+ স্পিনট্যাক্স এন্ট্রি লোডেড • ০ ইন্টারনেট লাগে!)");
        tv.setTextSize(11.5f); tv.setPadding(0, 0, 0, dp(act, 6));

        final Spinner spCat = new Spinner(act);
        final String[] cats = {"viral_hooks", "cpa_captions", "mega_file_teasers", "replies", "bios", "ctas", "hashtags"};
        spCat.setAdapter(new ArrayAdapter<>(act, android.R.layout.simple_spinner_dropdown_item, new String[]{
            "🔥 Viral X Hooks", "💰 CPA Offer Captions", "📦 Mega File Teasers",
            "💬 High-CTR Replies", "👤 Niche Profile Bios", "👇 Call-to-Action (CTA)", "#️⃣ Viral Hashtags"
        }));
        final EditText etTopic = mkEdit(act, "টপিক লেখো (যেমন: 2026 Mega Pack / Viral Clip)", "");
        final EditText etOut = mkEdit(act, "এখানে ইউনিক কপি তৈরি হবে...", ""); etOut.setMinLines(4);

        LinearLayout row = new LinearLayout(act); row.setOrientation(LinearLayout.HORIZONTAL);
        Button bGen = new Button(act); bGen.setText("✨ জেনারেট"); bGen.setAllCaps(false);
        bGen.setOnClickListener(v -> etOut.setText(LocalAiEngine.generateByCategory(act, cats[spCat.getSelectedItemPosition()], etTopic.getText().toString())));
        Button bId = new Button(act); bId.setText("🎲 অফলাইন ID"); bId.setAllCaps(false);
        bId.setOnClickListener(v -> {
            JSONObject id = LocalAiEngine.generateOfflineIdentity(act);
            etOut.setText("Name: " + id.optString("name") + "\nUser: @" + id.optString("user") + "\nDOB: " + id.optString("dob") + "\nPass: " + id.optString("pass") + "\nBio: " + id.optString("bio"));
        });
        row.addView(bGen); row.addView(bId);
        lay.addView(tv); lay.addView(spCat); lay.addView(etTopic); lay.addView(row); lay.addView(etOut);
        sv.addView(lay);

        new AlertDialog.Builder(act).setTitle("🧠 অফলাইন AI মার্কেটিং প্লেগ্রাউন্ড").setView(sv)
            .setPositiveButton("📋 কপি রেজাল্ট", (d, w) -> act.copyClip("Offline AI", etOut.getText().toString()))
            .setNegativeButton("বন্ধ", null).show();
    }

    // 💻 MASTER RAW JSON CONFIG EDITOR
    public static void showGlobalConfigJsonEditor(final MainActivity act) {
        final EditText et = new EditText(act);
        try { et.setText(DevConfigStore.exportAllConfigJson(act).toString(2)); } catch (Exception ignored) {}
        et.setTextSize(11f); et.setMinLines(10);
        new AlertDialog.Builder(act).setTitle("💻 মাস্টার Raw JSON কনফিগ").setView(et)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                try {
                    DevConfigStore.importAllConfigJson(act, et.getText().toString().trim());
                    act.rebuildShellAndRefresh();
                    Toast.makeText(act, "💻 মাস্টার কনফিগ আপডেট হয়েছে ✅", Toast.LENGTH_SHORT).show();
                } catch (Exception e) { Toast.makeText(act, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
            })
            .setNeutralButton("📋 কপি", (d, w) -> act.copyClip("Master Config JSON", et.getText().toString()))
            .setNegativeButton("বাতিল", null).show();
    }

    // 📜 GLOBAL AUTO-SCRIPTS MANAGER + EXTERNAL SCRIPT PACK LOADER
    public static void showGlobalScriptsManager(final MainActivity act) {
        final JSONArray scripts = ProfileStore.loadGlobalScripts(act);
        ScrollView sv = new ScrollView(act); sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 12), dp(act, 12), dp(act, 12), dp(act, 12));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        LinearLayout topBtns = new LinearLayout(act); topBtns.setOrientation(LinearLayout.HORIZONTAL);
        Button bAdd = act.miniBtn("➕ নতুন স্ক্রিপ্ট (" + scripts.length() + ")", "#34FA92", "#00C853", v -> { dlg.dismiss(); editScript(act, -1); });
        bAdd.setTextColor(Color.BLACK);
        Button bPack = act.miniBtn("📦 Load Packs", "#0284C7", "#0369A1", v -> {
            int n = ScriptPackManager.importExternalScriptPacks(act);
            dlg.dismiss(); showGlobalScriptsManager(act);
            Toast.makeText(act, n > 0 ? ("📦 " + n + "টি স্ক্রিপ্ট লোড হয়েছে ✅") : ("ScriptPacks ফোল্ডারে .js/.json রাখো!"), Toast.LENGTH_LONG).show();
        });
        topBtns.addView(bAdd); topBtns.addView(bPack); lay.addView(topBtns);

        for (int i = 0; i < scripts.length(); i++) {
            final int si = i; JSONObject s = scripts.optJSONObject(i); if (s == null) continue;
            boolean on = s.optBoolean("enabled", true);
            LinearLayout card = new LinearLayout(act); card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(act.btn3DBox(on ? "#1E293B" : "#1E293B", on ? "#111827" : "#0F172A", on ? "#FACC15" : "#475569", 12));
            card.setPadding(dp(act, 10), dp(act, 9), dp(act, 8), dp(act, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(act, 7), 0, 0); card.setLayoutParams(lp);
            TextView tv = new TextView(act); tv.setText((on ? "🟢 " : "⚫ ") + s.optString("name", "Script"));
            tv.setTextColor(Color.WHITE); tv.setTextSize(11.8f); tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setOnClickListener(v -> { dlg.dismiss(); editScript(act, si); });
            if (si > 0) card.addView(act.miniBtn("⬆", "#0284C7", "#0369A1", v -> {
                try { JSONObject tmp = scripts.getJSONObject(si); scripts.put(si, scripts.getJSONObject(si - 1)); scripts.put(si - 1, tmp); ProfileStore.saveGlobalScripts(act, scripts); dlg.dismiss(); showGlobalScriptsManager(act); } catch (Exception ignored) {}
            }));
            Button bt = act.miniBtn(on ? "ON" : "OFF", on ? "#00E676" : "#475569", on ? "#059669" : "#334155", v -> {
                try { s.put("enabled", !on); scripts.put(si, s); ProfileStore.saveGlobalScripts(act, scripts); dlg.dismiss(); showGlobalScriptsManager(act); } catch (Exception ignored) {}
            });
            bt.setTextColor(on ? Color.BLACK : Color.WHITE);
            card.addView(tv); card.addView(bt); lay.addView(card);
        }
        sv.addView(lay); dlg.show();
    }

    private static void editScript(final MainActivity act, final int idx) {
        final JSONArray scripts = ProfileStore.loadGlobalScripts(act);
        JSONObject cur = idx >= 0 ? scripts.optJSONObject(idx) : null;
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        final EditText etN = mkEdit(act, "স্ক্রিপ্টের নাম", cur != null ? cur.optString("name") : "");
        final EditText etC = mkEdit(act, "JS কোড...", cur != null ? cur.optString("code") : ""); etC.setMinLines(5);
        lay.addView(etN); lay.addView(etC);
        AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("📜 গ্লোবাল স্ক্রিপ্ট").setView(lay)
            .setPositiveButton("সেভ", (d, w) -> {
                try {
                    boolean keepOn = (cur != null) && cur.optBoolean("enabled", false);
                    JSONObject o = new JSONObject().put("name", etN.getText().toString().trim()).put("code", etC.getText().toString().trim()).put("enabled", keepOn);
                    if (idx >= 0) scripts.put(idx, o); else scripts.put(o);
                    ProfileStore.saveGlobalScripts(act, scripts); showGlobalScriptsManager(act);
                } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null);
        if (idx >= 0) b.setNeutralButton("ডিলিট", (d, w) -> { scripts.remove(idx); ProfileStore.saveGlobalScripts(act, scripts); showGlobalScriptsManager(act); });
        b.show();
    }

    // 🔖 BOOKMARKLETS MANAGER
    public static void showBookmarkletsManager(final MainActivity act) {
        final JSONArray bms = ProfileStore.loadBookmarklets(act);
        ScrollView sv = new ScrollView(act); sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 12), dp(act, 12), dp(act, 12), dp(act, 12));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();
        Button bAdd = act.miniBtn("➕ নতুন Bookmarklet (" + bms.length() + ")", "#34FA92", "#00C853", v -> { dlg.dismiss(); editBookmarklet(act, -1); });
        bAdd.setTextColor(Color.BLACK); lay.addView(bAdd);
        for (int i = 0; i < bms.length(); i++) {
            final int bi = i; JSONObject bm = bms.optJSONObject(i); if (bm == null) continue;
            LinearLayout card = new LinearLayout(act); card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(act.btn3DBox("#1E293B", "#111827", "#00E676", 12)); card.setPadding(dp(act, 10), dp(act, 9), dp(act, 8), dp(act, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(act, 7), 0, 0); card.setLayoutParams(lp);
            TextView tv = new TextView(act); tv.setText("🔖 " + bm.optString("name")); tv.setTextColor(Color.WHITE); tv.setTextSize(12f);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setOnClickListener(v -> { dlg.dismiss(); editBookmarklet(act, bi); });
            if (bi > 0) card.addView(act.miniBtn("⬆", "#0284C7", "#0369A1", v -> {
                try { JSONObject tmp = bms.getJSONObject(bi); bms.put(bi, bms.getJSONObject(bi - 1)); bms.put(bi - 1, tmp); ProfileStore.saveBookmarklets(act, bms); dlg.dismiss(); showBookmarkletsManager(act); } catch (Exception ignored) {}
            }));
            card.addView(tv); lay.addView(card);
        }
        sv.addView(lay); dlg.show();
    }

    private static void editBookmarklet(final MainActivity act, final int idx) {
        final JSONArray bms = ProfileStore.loadBookmarklets(act);
        JSONObject cur = idx >= 0 ? bms.optJSONObject(idx) : null;
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        final EditText etN = mkEdit(act, "Bookmarklet নাম", cur != null ? cur.optString("name") : "");
        final EditText etC = mkEdit(act, "javascript:...", cur != null ? cur.optString("code") : ""); etC.setMinLines(5);
        lay.addView(etN); lay.addView(etC);
        AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("🔖 Bookmarklet").setView(lay)
            .setPositiveButton("সেভ", (d, w) -> {
                try {
                    JSONObject o = new JSONObject().put("name", etN.getText().toString().trim()).put("code", etC.getText().toString().trim());
                    if (idx >= 0) bms.put(idx, o); else bms.put(o);
                    ProfileStore.saveBookmarklets(act, bms); showBookmarkletsManager(act);
                } catch (Exception ignored) {}
            }).setNegativeButton("বাতিল", null);
        if (idx >= 0) b.setNeutralButton("ডিলিট", (d, w) -> { bms.remove(idx); ProfileStore.saveBookmarklets(act, bms); showBookmarkletsManager(act); });
        b.show();
    }

    // 🔑 ONLINE AI API KEYS + SHARED CHAT HISTORY
    public static void showAiApiSettings(final MainActivity act) {
        final SharedPreferences sp = act.getSp();
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        final Spinner spP = new Spinner(act); final String[] pv = {"gemini", "openai", "groq", "openrouter", "custom"};
        spP.setAdapter(new ArrayAdapter<>(act, android.R.layout.simple_spinner_dropdown_item, new String[]{"✨ Gemini API", "🤖 OpenAI API", "⚡ Groq API", "🔀 OpenRouter API", "🌐 Custom URL"}));
        final EditText etK = mkEdit(act, "API Key", sp.getString("ai_key", ""));
        final EditText etM = mkEdit(act, "Model (e.g. gemini-2.0-flash)", sp.getString("ai_model", "gemini-2.0-flash"));
        final EditText etU = mkEdit(act, "Custom URL (অপশনাল)", sp.getString("ai_url", ""));
        lay.addView(spP); lay.addView(etK); lay.addView(etM); lay.addView(etU);
        new AlertDialog.Builder(act).setTitle("🔑 Online AI API সেটআপ").setView(lay)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                sp.edit().putString("ai_provider", pv[spP.getSelectedItemPosition()])
                 .putString("ai_key", etK.getText().toString().trim())
                 .putString("ai_model", etM.getText().toString().trim())
                 .putString("ai_url", etU.getText().toString().trim()).apply();
                Toast.makeText(act, "🤖 Online AI সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton("📜 চ্যাট হিস্ট্রি", (d, w) -> {
                JSONArray h = ProfileStore.loadAiChatHistory(act);
                if (h.length() == 0) { Toast.makeText(act, "AI হিস্ট্রি খালি!", Toast.LENGTH_SHORT).show(); return; }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(h.length(), 10); i++) {
                    JSONObject o = h.optJSONObject(i);
                    sb.append("• Q: ").append(o.optString("q")).append("\n  A: ").append(o.optString("a")).append("\n---\n");
                }
                new AlertDialog.Builder(act).setTitle("📜 শেয়ার্ড AI চ্যাট হিস্ট্রি").setMessage(sb.toString()).setPositiveButton("ঠিক আছে", null).show();
            })
            .setNegativeButton("বাতিল", null).show();
    }

    // 🏥 15-POINT APP HOSPITAL + DIAGNOSTIC BUNDLE + SECURITY AUDIT
    public static void showAppHospitalDialog(final MainActivity act) {
        String logs = AppPaths.readFileSafe(AppPaths.getBugReportFile(act));
        if (logs.trim().isEmpty()) logs = "✅ কোনো ক্র্যাশ বা বাগ নেই — অ্যাপ ১০০% সুস্থ আছে!";
        new AlertDialog.Builder(act).setTitle("🏥 ইনবিল্ট App Hospital (১৫-পয়েন্ট হিল)")
            .setMessage(logs.length() > 900 ? logs.substring(logs.length() - 900) : logs)
            .setPositiveButton("🩺 ১৫-পয়েন্ট অটো-হিল", (d, w) -> {
                String rep = AppHospitalEngine.runFull15PointHeal(act);
                act.reloadProfilesAndRefresh();
                new AlertDialog.Builder(act).setTitle("🏥 হিল সম্পন্ন ✅").setMessage(rep).setPositiveButton("ঠিক আছে", null).show();
                act.requestBatteryIgnore();
            })
            .setNeutralButton("🔬 ডায়াগনস্টিক ও সিকিউরিটি", (d, w) -> {
                String msg = AppHospitalEngine.buildDiagnosticBundle(act) + "\n" + SecurityGuardEngine.getSecurityChecklistText(act);
                new AlertDialog.Builder(act).setTitle("🔬 সিস্টেম ডায়াগনস্টিক").setMessage(msg)
                    .setPositiveButton("📋 কপি", (d2, w2) -> act.copyClip("Diagnostic", msg))
                    .setNegativeButton("বন্ধ", null).show();
            })
            .setNegativeButton("🧹 লগ সাফ", (d, w) -> {
                AppPaths.writeFileSafe(AppPaths.getBugReportFile(act), "");
                Toast.makeText(act, "🧹 ক্র্যাশ লগ পরিষ্কার হয়েছে ✅", Toast.LENGTH_SHORT).show();
            }).show();
    }

    // 🧰 SUPERKIT TOOLS
    public static void showTempMailTool(final MainActivity act) {
        Toast.makeText(act, "📧 নতুন Temp Mail তৈরি হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final String mail = AllInOneTools.generateTempMail().optString("email", "");
            act.runOnUiThread(() -> {
                act.copyClip("Temp Mail", mail);
                new AlertDialog.Builder(act).setTitle("📧 ইন-অ্যাপ Temp Mail").setMessage("ইমেইল (অটো কপি হয়েছে):\n" + mail)
                    .setPositiveButton("📥 OTP ইনবক্স চেক", (d, w) -> checkTempMailMain(act, mail))
                    .setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    private static void checkTempMailMain(final MainActivity act, final String mail) {
        Toast.makeText(act, "📬 ইনবক্স চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final JSONObject res = AllInOneTools.checkTempMailInboxRich(mail);
            final String txt = res.optString("text", ""), otp = res.optString("otp", "");
            act.runOnUiThread(() -> {
                AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("📬 ইনবক্স: " + mail).setMessage(txt)
                    .setPositiveButton("↻ Refresh", (d, w) -> checkTempMailMain(act, mail))
                    .setNegativeButton("বন্ধ", null);
                if (!otp.isEmpty()) b.setNeutralButton("🔑 কপি OTP (" + otp + ")", (d, w) -> act.copyClip("OTP Code", otp));
                b.show();
            });
        }).start();
    }

    public static void showLinkShortenerTool(final MainActivity act) {
        final EditText et = mkEdit(act, "লম্বা অফার লিংক পেস্ট করো (বাল্ক করতে প্রতি লাইনে ১টি)", ""); et.setMinLines(3);
        new AlertDialog.Builder(act).setTitle("🔗 ৫-API লিংক শর্টনার (সিঙ্গেল/বাল্ক)").setView(et)
            .setPositiveButton("শর্ট করো ⚡", (d, w) -> {
                final String raw = et.getText().toString().trim(); if (raw.isEmpty()) return;
                Toast.makeText(act, "🔗 শর্ট হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String out = raw.contains("\n") ? AllInOneTools.shortenBulkUrls(raw) : AllInOneTools.shortenUrlMulti(raw);
                    act.runOnUiThread(() -> {
                        if (out.contains("http")) act.copyClip("Short Links", out);
                        new AlertDialog.Builder(act).setTitle("🔗 শর্ট লিংক রেডি!").setMessage(out).setPositiveButton("ঠিক আছে", null).show();
                    });
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void showRedirectTesterTool(final MainActivity act) {
        final EditText et = mkEdit(act, "শর্ট বা অফার লিংক পেস্ট করো...", "");
        new AlertDialog.Builder(act).setTitle("🔎 ৮-হপ রিডাইরেক্ট চেকার").setView(et)
            .setPositiveButton("ট্রেস করো", (d, w) -> {
                final String u = et.getText().toString().trim(); if (u.isEmpty()) return;
                Toast.makeText(act, "🔎 ট্রেস হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String r = AllInOneTools.traceRedirectChain(u);
                    act.runOnUiThread(() -> new AlertDialog.Builder(act).setTitle("🔎 রিডাইরেক্ট রিপোর্ট").setMessage(r)
                        .setPositiveButton("📋 কপি", (d2, w2) -> act.copyClip("Redirect", r)).setNegativeButton("বন্ধ", null).show());
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void showOfflineUtilitiesMenu(final MainActivity act) {
        String[] opts = {
            "🏷️ UTM লিংক বিল্ডার",
            "🧹 URL ক্লিনার (utm/fbclid রিমুভ)",
            "🔐 Base64 এনকোড / ডিকোড",
            "🔒 SHA-256 হ্যাশ জেনারেটর",
            "💵 USD → BDT ক্যালকুলেটর (১$ = ৳১২২)",
            "🌍 ওয়ার্ল্ড ক্লক (ঢাকা + US + UK + AU)"
        };
        new AlertDialog.Builder(act).setTitle("🧮 অফলাইন ইউটিলিটি টুলবক্স").setItems(opts, (d, w) -> {
            if (w == 0) {
                LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 10), dp(act, 14), dp(act, 10));
                final EditText eU = mkEdit(act, "Base URL", "https://"), eS = mkEdit(act, "utm_source", "x"), eM = mkEdit(act, "utm_medium", "card"), eC = mkEdit(act, "utm_campaign", "dec26");
                lay.addView(eU); lay.addView(eS); lay.addView(eM); lay.addView(eC);
                new AlertDialog.Builder(act).setTitle("🏷️ UTM বিল্ডার").setView(lay).setPositiveButton("কপি", (d2, w2) -> act.copyClip("UTM", AllInOneTools.buildUtmUrl(eU.getText().toString(), eS.getText().toString(), eM.getText().toString(), eC.getText().toString()))).show();
            } else if (w == 1) {
                final EditText et = mkEdit(act, "URL পেস্ট করো...", "");
                new AlertDialog.Builder(act).setTitle("🧹 URL ক্লিনার").setView(et).setPositiveButton("ক্লিন ও কপি", (d2, w2) -> act.copyClip("Clean URL", AllInOneTools.cleanTrackingParams(et.getText().toString()))).show();
            } else if (w == 2) {
                final EditText et = mkEdit(act, "টেক্সট বা Base64...", "");
                new AlertDialog.Builder(act).setTitle("🔐 Base64").setView(et)
                    .setPositiveButton("Encode", (d2, w2) -> act.copyClip("Base64", AllInOneTools.base64Encode(et.getText().toString())))
                    .setNeutralButton("Decode", (d2, w2) -> { String r = AllInOneTools.base64Decode(et.getText().toString()); act.copyClip("Decoded", r); Toast.makeText(act, r, Toast.LENGTH_LONG).show(); }).show();
            } else if (w == 3) {
                final EditText et = mkEdit(act, "টেক্সট লেখো...", "");
                new AlertDialog.Builder(act).setTitle("🔒 SHA-256").setView(et).setPositiveButton("Hash ও কপি", (d2, w2) -> act.copyClip("SHA-256", AllInOneTools.sha256Hex(et.getText().toString()))).show();
            } else if (w == 4) {
                final EditText et = mkEdit(act, "ডলার ($) সংখ্যা লেখো...", "100"); et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                new AlertDialog.Builder(act).setTitle("💵 USD → BDT").setView(et).setPositiveButton("হিসাব", (d2, w2) -> {
                    try { double u = Double.parseDouble(et.getText().toString().trim()); new AlertDialog.Builder(act).setTitle("💰 ফলাফল").setMessage("$" + u + " ≈ ৳" + Math.round(u * 122.0) + " টাকা").setPositiveButton("ঠিক আছে", null).show(); } catch (Exception ignored) {}
                }).show();
            } else {
                new AlertDialog.Builder(act).setTitle("🌍 ওয়ার্ল্ড ক্লক").setMessage(AllInOneTools.getWorldClockSummary()).setPositiveButton("ঠিক আছে", null).show();
            }
        }).show();
    }

    public static void showQuotesAndGoalEditor(final MainActivity act) {
        ScrollView sv = new ScrollView(act);
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        final EditText etG = mkEdit(act, "আনলিমিটেড টাকার টার্গেট (ডিফল্ট 1000000)", String.valueOf(BarakahHudEngine.getBdtGoal(act))); etG.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etQ = mkEdit(act, "নিজের মোটিভেশনাল কোটস (প্রতি লাইনে ১টি)", BarakahHudEngine.getQuotesMultiline(act)); etQ.setMinLines(5);
        lay.addView(etG); lay.addView(etQ); sv.addView(lay);
        new AlertDialog.Builder(act).setTitle("🤲 বারাকাহ টার্গেট ও কোটস").setView(sv)
            .setPositiveButton("সেভ করো ✅", (d, w) -> {
                try { BarakahHudEngine.setBdtGoal(act, Long.parseLong(etG.getText().toString().trim())); } catch (Exception ignored) {}
                BarakahHudEngine.saveCustomQuotes(act, etQ.getText().toString());
                act.refreshUi();
            })
            .setNeutralButton("📜 ইনকাম হিস্ট্রি", (d, w) -> new AlertDialog.Builder(act).setTitle("💰 ইনকাম লগ").setMessage(BarakahHudEngine.getIncomeHistoryText(act)).setPositiveButton("ঠিক আছে", null).show())
            .setNegativeButton("বাতিল", null).show();
    }

    public static void showHotPatchAndPathsDialog(final MainActivity act) {
        final SharedPreferences sp = act.getSp();
        ScrollView sv = new ScrollView(act);
        LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        final EditText etW = mkEdit(act, "ওয়ার্কস্পেস ফোল্ডার", sp.getString("path_workspace", AppPaths.DEFAULT_FOLDER));
        final EditText etD = mkEdit(act, "ডাউনলোড সাবফোল্ডার", sp.getString("path_download_sub", "AntiBSR_Downloads"));
        final EditText etHp = mkEdit(act, "লাইভ hotpatch_v3.js কোড", AppPaths.readHotPatchCode(act)); etHp.setMinLines(6);
        Button bP = new Button(act); bP.setText("📂 All Files Access পারমিশন দাও"); bP.setOnClickListener(v -> act.requestAllFilesPermission());
        lay.addView(bP); lay.addView(etW); lay.addView(etD); lay.addView(etHp); sv.addView(lay);
        new AlertDialog.Builder(act).setTitle("📂 ফোল্ডার পাথ ও লাইভ Hot-Patch").setView(sv)
            .setPositiveButton("সব সেভ করো ✅", (d, w) -> {
                sp.edit().putString("path_workspace", etW.getText().toString().trim()).putString("path_download_sub", etD.getText().toString().trim()).apply();
                AppPaths.writeFileSafe(AppPaths.getHotPatchFile(act), etHp.getText().toString());
                act.refreshUi(); Toast.makeText(act, "⚡ hotpatch_v3.js সেভ হয়েছে ✅", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void showCloudBackupMenu(final MainActivity act) {
        final SharedPreferences sp = act.getSp();
        String[] opts = {"☁️ Firebase URL/Secret সেট করো", "☁️ সব প্রোফাইল Firebase-এ আপলোড", "📥 Firebase থেকে রিস্টোর", "🗜️ ফুল ZIP ব্যাকআপ তৈরি করো", "📥 ZIP ব্যাকআপ রিস্টোর করো"};
        new AlertDialog.Builder(act).setTitle("☁️ ক্লাউড ও ZIP ব্যাকআপ").setItems(opts, (d, w) -> {
            if (w == 0) {
                LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 10), dp(act, 14), dp(act, 10));
                final EditText e1 = mkEdit(act, "Firebase DB URL", sp.getString("fb_url", "")), e2 = mkEdit(act, "Secret (অপশনাল)", sp.getString("fb_secret", ""));
                lay.addView(e1); lay.addView(e2);
                new AlertDialog.Builder(act).setTitle("Firebase সেটআপ").setView(lay).setPositiveButton("সেভ", (d2, w2) -> sp.edit().putString("fb_url", e1.getText().toString().trim()).putString("fb_secret", e2.getText().toString().trim()).apply()).show();
            } else if (w == 1 || w == 2) {
                final boolean up = (w == 1);
                Toast.makeText(act, up ? "☁️ আপলোড হচ্ছে..." : "📥 ডাউনলোড হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    try {
                        final String r = ProfileStore.syncToFirebase(act, up);
                        act.runOnUiThread(() -> { if (!up) act.reloadProfilesAndRefresh(); Toast.makeText(act, r, Toast.LENGTH_LONG).show(); });
                    } catch (Exception e) { act.runOnUiThread(() -> Toast.makeText(act, "Err: " + e.getMessage(), Toast.LENGTH_LONG).show()); }
                }).start();
            } else if (w == 3) {
                try { File f = ProfileStore.createFullZipBackup(act); Toast.makeText(act, "🗜️ ZIP সেভ হয়েছে:\n" + f.getAbsolutePath(), Toast.LENGTH_LONG).show(); }
                catch (Exception e) { Toast.makeText(act, "Err: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            } else {
                act.launchZipRestorePicker();
            }
        }).show();
    }
}

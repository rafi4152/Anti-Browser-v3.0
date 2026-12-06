package com.rafi.antibrsr30;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class BrowserDialogsHelper {

    private static int dp(BrowserActivity act, int v) {
        return Math.round(v * act.getResources().getDisplayMetrics().density);
    }

    // ⚙️ IN-BROWSER CUSTOM SCRIPTS ON/OFF MANAGER + MANUAL BOOKMARKLETS RUNNER
    public static void showInBrowserScriptsToggle(final BrowserActivity act) {
        final JSONArray scripts = ProfileStore.loadGlobalScripts(act);
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#060B16"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText("⚙️ কাস্টম অটো-স্ক্রিপ্ট ON/OFF (ম্যানুয়াল কন্ট্রোল)");
        head.setTextColor(Color.parseColor("#00FF9D"));
        head.setTextSize(14f);
        head.setTypeface(UiTheme3D.FONT_TITLE);
        head.setPadding(0, 0, 0, dp(act, 8));
        lay.addView(head);

        if (scripts.length() == 0) {
            TextView emp = new TextView(act);
            emp.setText("কোনো কাস্টম স্ক্রিপ্ট নেই। Dev ট্যাব থেকে অ্যাড করো!");
            emp.setTextColor(Color.WHITE);
            lay.addView(emp);
        }

        for (int i = 0; i < scripts.length(); i++) {
            final int si = i;
            final JSONObject sc = scripts.optJSONObject(i);
            if (sc == null) continue;
            final boolean isOn = sc.optBoolean("enabled", false);

            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(UiTheme3D.make3DNeonCard(act, isOn ? 0 : (i % 6), 14, null));
            row.setPadding(dp(act, 12), dp(act, 10), dp(act, 10), dp(act, 10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 8));
            row.setLayoutParams(lp);

            TextView tv = new TextView(act);
            tv.setText((isOn ? "🟢 " : "⚫ ") + sc.optString("name", "Script"));
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(12f);
            tv.setTypeface(UiTheme3D.FONT_BODY, Typeface.BOLD);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            Button bRun = new Button(act);
            bRun.setText("▶");
            bRun.setTextColor(Color.parseColor("#060B16"));
            bRun.setTextSize(11.5f);
            bRun.setMinHeight(0); bRun.setMinimumHeight(0);
            bRun.setPadding(dp(act, 9), dp(act, 6), dp(act, 9), dp(act, 6));
            bRun.setBackground(UiTheme3D.make3DButton(act, "#00E5FF", "#0284C7", "#E0F2FE", 9));
            bRun.setOnClickListener(v -> {
                act.feedback(v);
                dlg.dismiss();
                act.evalActiveJs("try{" + sc.optString("code") + "}catch(e){alert('Err:'+e);}");
                Toast.makeText(act, "▶ রান হয়েছে: " + sc.optString("name"), Toast.LENGTH_SHORT).show();
            });

            Button bTog = new Button(act);
            bTog.setText(isOn ? "ON" : "OFF");
            bTog.setTextColor(isOn ? Color.parseColor("#060B16") : Color.WHITE);
            bTog.setTextSize(11f);
            bTog.setTypeface(UiTheme3D.FONT_MONO);
            bTog.setMinHeight(0); bTog.setMinimumHeight(0);
            bTog.setPadding(dp(act, 10), dp(act, 6), dp(act, 10), dp(act, 6));
            bTog.setBackground(isOn ? UiTheme3D.make3DButton(act, "#00FF9D", "#059669", "#D1FAE5", 9) : UiTheme3D.make3DButton(act, "#475569", "#1E293B", "#94A3B8", 9));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(dp(act, 6), 0, 0, 0);
            bTog.setLayoutParams(tlp);
            bTog.setOnClickListener(v -> {
                act.feedback(v);
                try {
                    sc.put("enabled", !isOn);
                    scripts.put(si, sc);
                    ProfileStore.saveGlobalScripts(act, scripts);
                    dlg.dismiss();
                    showInBrowserScriptsToggle(act);
                    Toast.makeText(act, (!isOn ? "🟢 অটো-রান ON: " : "⚫ অটো-রান OFF: ") + sc.optString("name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            });

            row.addView(tv); row.addView(bRun); row.addView(bTog);
            lay.addView(row);
        }

        Button bClose = new Button(act);
        bClose.setText("✕ বন্ধ করো");
        bClose.setTextColor(Color.WHITE);
        bClose.setAllCaps(false);
        bClose.setTypeface(UiTheme3D.FONT_TITLE);
        bClose.setBackground(UiTheme3D.make3DButton(act, "#EF4444", "#991B1B", "#FCA5A5", 12));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    // 📜 50 WORKING AUTOMATION SCRIPTS (90% Vivid 3D Neon Cards + Top Custom Script ON/OFF & Bookmarklet Bar!)
    public static void show50ScriptsDialog(final BrowserActivity act) {
        JSONArray cats;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(act.getAssets().open("scripts_50_pack.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            cats = new JSONArray(sb.toString());
        } catch (Exception e) {
            Toast.makeText(act, "50 Scripts লোড এরর: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#060B16"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText("📜 ৫০টি ওয়ার্কিং স্ক্রিপ্ট ও কাস্টম কন্ট্রোল");
        head.setTextColor(Color.parseColor("#00E5FF"));
        head.setTextSize(14.5f);
        head.setTypeface(UiTheme3D.FONT_TITLE);
        head.setPadding(0, 0, 0, dp(act, 10));
        lay.addView(head);

        // TOP QUICK BAR: Manual Bookmarklets + Custom Scripts ON/OFF Toggle!
        lay.addView(row2(act,
            cardBtn(act, "🔖 Bookmarklet", "#FF2E93", "#9D174D", v -> { dlg.dismiss(); openBookmarklets(act); }),
            cardBtn(act, "⚙️ স্ক্রিপ্ট ON/OFF", "#00E5FF", "#0369A1", v -> { dlg.dismiss(); showInBrowserScriptsToggle(act); })
        ));

        for (int i = 0; i < cats.length(); i++) {
            final JSONObject cat = cats.optJSONObject(i);
            if (cat == null) continue;
            final String title = cat.optString("category", "Category");
            final int palIdx = i % UiTheme3D.NEON_BORDERS.length;
            final JSONArray list = cat.optJSONArray("scripts");

            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(UiTheme3D.make3DNeonCard(act, palIdx, 16, null));
            if (Build.VERSION.SDK_INT >= 21) card.setElevation(dp(act, 6));
            card.setPadding(dp(act, 14), dp(act, 13), dp(act, 14), dp(act, 13));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 10));
            card.setLayoutParams(lp);

            TextView t1 = new TextView(act);
            t1.setText(title);
            t1.setTextColor(Color.WHITE);
            t1.setTextSize(13.2f);
            t1.setTypeface(UiTheme3D.FONT_TITLE);

            TextView t2 = new TextView(act);
            t2.setText("👉 ট্যাপ করো ১০টি ওয়ার্কিং স্ক্রিপ্ট দেখতে ⚡");
            t2.setTextColor(Color.parseColor(UiTheme3D.NEON_BORDERS[palIdx]));
            t2.setTextSize(11f);
            t2.setTypeface(UiTheme3D.FONT_BODY, Typeface.BOLD);
            t2.setPadding(0, dp(act, 4), 0, 0);

            card.addView(t1);
            card.addView(t2);
            card.setOnClickListener(v -> {
                act.feedback(v);
                dlg.dismiss();
                showCategory10Cards(act, title, palIdx, list);
            });
            lay.addView(card);
        }

        Button bClose = new Button(act);
        bClose.setText("✕ বন্ধ করো");
        bClose.setTextColor(Color.WHITE);
        bClose.setTextSize(12.5f);
        bClose.setTypeface(UiTheme3D.FONT_TITLE);
        bClose.setAllCaps(false);
        bClose.setBackground(UiTheme3D.make3DButton(act, "#EF4444", "#991B1B", "#FCA5A5", 13));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private static void showCategory10Cards(final BrowserActivity act, String catTitle, int palIdx, final JSONArray list) {
        if (list == null || list.length() == 0) return;
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#060B16"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 12), dp(act, 12), dp(act, 12), dp(act, 12));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText(catTitle);
        head.setTextColor(Color.parseColor(UiTheme3D.NEON_BORDERS[palIdx % UiTheme3D.NEON_BORDERS.length]));
        head.setTextSize(13.8f);
        head.setTypeface(UiTheme3D.FONT_TITLE);
        head.setPadding(0, 0, 0, dp(act, 10));
        lay.addView(head);

        for (int i = 0; i < list.length(); i++) {
            final JSONObject sc = list.optJSONObject(i);
            if (sc == null) continue;
            Button b = new Button(act);
            b.setText("▶  " + sc.optString("name"));
            b.setTextColor(Color.WHITE);
            b.setTextSize(12f);
            b.setTypeface(UiTheme3D.FONT_BODY, Typeface.BOLD);
            b.setAllCaps(false);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setMinHeight(0); b.setMinimumHeight(0);
            b.setPadding(dp(act, 13), dp(act, 12), dp(act, 13), dp(act, 12));
            b.setBackground(UiTheme3D.make3DNeonCard(act, (palIdx + i) % UiTheme3D.NEON_BORDERS.length, 14, null));
            if (Build.VERSION.SDK_INT >= 21) b.setElevation(dp(act, 5));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 8));
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                act.feedback(v);
                dlg.dismiss();
                act.evalActiveJs("try{" + sc.optString("code") + "}catch(e){alert('Script Err: '+e);}");
            });
            lay.addView(b);
        }

        Button bBack = new Button(act);
        bBack.setText("◀ সব ক্যাটাগরিতে ফিরে যাও");
        bBack.setTextColor(Color.parseColor("#060B16"));
        bBack.setTextSize(12.5f);
        bBack.setAllCaps(false);
        bBack.setTypeface(UiTheme3D.FONT_TITLE);
        bBack.setBackground(UiTheme3D.make3DButton(act, "#00E5FF", "#0284C7", "#E0F2FE", 13));
        bBack.setOnClickListener(v -> { dlg.dismiss(); show50ScriptsDialog(act); });
        lay.addView(bBack);

        sv.addView(lay);
        dlg.show();
    }

    // ⋮ 90% VIVID 3D PRO MENU
    public static void showPro3DMenu(final BrowserActivity act, final WebView wv) {
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#060B16"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        // 1. TOP PRIORITY: Reload + Profile Data Clear
        lay.addView(row2(act,
            cardBtn(act, "↻ রিলোড পেজ", "#FF2E93", "#BE123C", v -> { wv.reload(); dlg.dismiss(); }),
            cardBtn(act, "🧹 ডাটা ক্লিয়ার", "#EF4444", "#991B1B", v -> { act.deepWipeActiveProfile(); dlg.dismiss(); })
        ));

        // 2. TOP PRIORITY: 50 Scripts + Manual Bookmarklets
        lay.addView(row2(act,
            cardBtn(act, "📜 ৫০ স্ক্রিপ্ট", "#00E676", "#047857", v -> { dlg.dismiss(); show50ScriptsDialog(act); }),
            cardBtn(act, "🔖 Bookmarklet", "#EC4899", "#9D174D", v -> { dlg.dismiss(); openBookmarklets(act); })
        ));

        // 3. CUSTOM SCRIPT ON/OFF + 🎯 X ADS AUTO-SETUP
        lay.addView(row2(act,
            cardBtn(act, "⚙️ স্ক্রিপ্ট ON/OFF", "#00E5FF", "#0369A1", v -> { dlg.dismiss(); showInBrowserScriptsToggle(act); }),
            cardBtn(act, "🎯 X Ads Auto", "#FFD600", "#B45309", v -> { dlg.dismiss(); act.launchAdsAutoSetup(); })
        ));

        // 4. COMPACT VIVID ZOOM BAR
        LinearLayout zBox = new LinearLayout(act);
        zBox.setOrientation(LinearLayout.VERTICAL);
        zBox.setBackground(UiTheme3D.make3DNeonCard(act, 1, 14, null));
        zBox.setPadding(dp(act, 11), dp(act, 9), dp(act, 11), dp(act, 10));
        LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        zlp.setMargins(0, 0, 0, dp(act, 9));
        zBox.setLayoutParams(zlp);

        final TextView tvZ = new TextView(act);
        tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "% (ডিফল্ট 85%)");
        tvZ.setTextColor(Color.parseColor("#00E5FF"));
        tvZ.setTextSize(12f);
        tvZ.setTypeface(UiTheme3D.FONT_MONO);
        tvZ.setPadding(0, 0, 0, dp(act, 6));

        LinearLayout zBtns = new LinearLayout(act);
        zBtns.setOrientation(LinearLayout.HORIZONTAL);
        zBtns.addView(zoomPill(act, "−5%", "#334155", "#1E293B", v -> { act.adjustLiveZoom(-5); tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "%"); }));
        zBtns.addView(zoomPill(act, "85%", "#10B981", "#047857", v -> { act.setLiveZoom(85); tvZ.setText("🔎 জুম লেভেল: 85%"); }));
        zBtns.addView(zoomPill(act, "100%", "#6366F1", "#3730A3", v -> { act.setLiveZoom(100); tvZ.setText("🔎 জুম লেভেল: 100%"); }));
        zBtns.addView(zoomPill(act, "+5%", "#0EA5E9", "#0369A1", v -> { act.adjustLiveZoom(5); tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "%"); }));
        zBox.addView(tvZ); zBox.addView(zBtns);
        lay.addView(zBox);

        // 5. CORE 3D TOOLS GRID
        lay.addView(row2(act,
            cardBtn(act, "🧰 Mail/Short পপআপ", "#14B8A6", "#0F766E", v -> { dlg.dismiss(); act.toggleFloatingToolsPopup(); }),
            cardBtn(act, "🎭 ফ্রেশ রিয়েল UA", "#A855F7", "#6B21A8", v -> { act.rotateActiveUa(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🎬 Card Studio", "#8B5CF6", "#5B21B6", v -> { act.launchCardStudio(); dlg.dismiss(); }),
            cardBtn(act, "📥 Exact MP4 (3)", "#0284C7", "#075985", v -> { dlg.dismiss(); act.evalActiveJs("if(window.__b30Sniff)window.__b30Sniff.openCurrentTweetMediaSheet();"); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🔄 খোলা (" + ActiveSessionRegistry.count() + "/" + ActiveSessionRegistry.getMaxOpenLimit(act) + ")", "#06B6D4", "#0E7490", v -> { dlg.dismiss(); act.showActiveProfilesSwitcher(); }),
            cardBtn(act, "🔎 Redirect চেক", "#0D9488", "#115E59", v -> { dlg.dismiss(); openQuickRedirectTest(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🤖 AI Studio", "#6366F1", "#4338CA", v -> { dlg.dismiss(); act.startActivity(new Intent(act, AiWebActivity.class)); }),
            cardBtn(act, "⚡ Auto Speed", "#F97316", "#C2410C", v -> { dlg.dismiss(); showAutoSpeedDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, act.isForceDark() ? "☀️ ডে মোড" : "🌙 নাইট মোড", "#4F46E5", "#312E81", v -> { act.toggleForceDark(); dlg.dismiss(); }),
            cardBtn(act, act.isDesktopMode() ? "📱 মোবাইল UA" : "🖥️ ডেস্কটপ UA", "#64748B", "#334155", v -> { act.toggleDesktopMode(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "▶ ফরোয়ার্ড", "#0891B2", "#155E75", v -> { if (wv.canGoForward()) wv.goForward(); dlg.dismiss(); }),
            cardBtn(act, "🕒 হিস্ট্রি", "#475569", "#1E293B", v -> { dlg.dismiss(); showHistory(act); })
        ));

        // 6. SAFELY AT THE VERY BOTTOM: NEXT ID & BAN COMEBACK
        lay.addView(row2(act,
            cardBtn(act, "⚡ NEXT ID (পরের)", "#10B981", "#065F46", v -> { dlg.dismiss(); act.turboNextProfile(false); }),
            cardBtn(act, "🔥 BAN COMEBACK", "#F59E0B", "#9A3412", v -> { dlg.dismiss(); act.turboNextProfile(true); })
        ));

        Button bClose = new Button(act);
        bClose.setText("✕ মেনু বন্ধ করো");
        bClose.setTextColor(Color.WHITE);
        bClose.setTextSize(12.2f);
        bClose.setTypeface(UiTheme3D.FONT_TITLE);
        bClose.setAllCaps(false);
        bClose.setMinHeight(0); bClose.setMinimumHeight(0);
        bClose.setPadding(dp(act, 8), dp(act, 11), dp(act, 8), dp(act, 11));
        bClose.setBackground(UiTheme3D.make3DButton(act, "#EF4444", "#991B1B", "#FCA5A5", 13));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private static Button zoomPill(BrowserActivity act, String txt, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(11f); b.setAllCaps(false); b.setTypeface(UiTheme3D.FONT_MONO);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 6), dp(act, 8), dp(act, 6), dp(act, 8));
        b.setBackground(UiTheme3D.make3DButton(act, tH, bH, "#88FFFFFF", 9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(act, 2), 0, dp(act, 2), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> { act.feedback(v); click.onClick(v); });
        return b;
    }

    private static LinearLayout row2(BrowserActivity act, View l, View r) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(act, 9));
        row.setLayoutParams(lp);
        row.addView(l); row.addView(r);
        return row;
    }

    private static Button cardBtn(BrowserActivity act, String lbl, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(lbl); b.setTextColor(Color.WHITE); b.setTextSize(11.6f); b.setTypeface(UiTheme3D.FONT_TITLE); b.setAllCaps(false);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 8), dp(act, 12), dp(act, 8), dp(act, 12));
        b.setBackground(UiTheme3D.make3DButton(act, tH, bH, "#88FFFFFF", 13));
        if (Build.VERSION.SDK_INT >= 21) b.setElevation(dp(act, 5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(act, 3), 0, dp(act, 3), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> { act.feedback(v); click.onClick(v); });
        return b;
    }

    public static void showAutoSpeedDialog(final BrowserActivity act) {
        String cur = DevConfigStore.getAutoSpeedMode(act);
        boolean poc = DevConfigStore.isPauseOnChallenge(act);
        String[] opts = {
            "🐢 SAFE Mode (২.৫–৫ সেকেন্ড হিউম্যান ডিলে)",
            "⚡ FAST Mode (০.৮–১.৮ সেকেন্ড দ্রুত কাজ)",
            "🔥 TURBO Mode (০.২৫–০.৬ সেকেন্ড — ব্যানের আগেই ফাস্ট!)",
            (poc ? "🛡️ Pause-on-Challenge: ON" : "⚠️ Pause-on-Challenge: OFF")
        };
        new AlertDialog.Builder(act).setTitle("⚡ অটোমেশন স্পিড (" + cur + ")").setItems(opts, (d, w) -> {
            if (w == 0) act.setAutoSpeedMode("SAFE");
            else if (w == 1) act.setAutoSpeedMode("FAST");
            else if (w == 2) act.setAutoSpeedMode("TURBO");
            else act.togglePauseOnChallenge();
        }).setNegativeButton("বন্ধ", null).show();
    }

    public static void openCookieVaultDialog(final BrowserActivity act, final JSONObject profile) {
        String pid = profile.optString("id");
        JSONObject live = CookieVaultEngine.readLiveXCookies();
        String hdr = live.optString("header", profile.optString("cookies_header", ""));
        String jsn = live.optString("json", profile.optString("cookies_json", "[]"));
        String netscape = live.optString("netscape", "");
        String tok = live.optString("authToken", profile.optString("auth_token", ProfileStore.extractAuthTokenFromHeader(hdr)));
        if (!tok.isEmpty()) {
            CookieVaultEngine.snapshotProfileCookies(act, pid);
            try { profile.put("auth_token", tok); } catch (Exception ignored) {}
        }
        final String fmtTok = tok.isEmpty() ? "" : ("auth_token=" + tok + ";");
        final boolean fullMode = DevConfigStore.isFullCookiesMode(act);

        ScrollView sv = new ScrollView(act);
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 10), dp(act, 14), dp(act, 10));

        final EditText et = new EditText(act);
        et.setHint("user.pass.authtoken অথবা শুধু authtoken পেস্ট করো");
        et.setText((!fullMode && !fmtTok.isEmpty()) ? fmtTok : (hdr.isEmpty() ? jsn : hdr));
        et.setMinLines(4);
        et.setTextSize(11.5f);

        LinearLayout br = new LinearLayout(act);
        br.setOrientation(LinearLayout.HORIZONTAL);
        Button b1 = new Button(act); b1.setText("🔑 Token;"); b1.setAllCaps(false); b1.setOnClickListener(v -> { et.setText(fmtTok); act.copyClip("auth_token", fmtTok); });
        Button b2 = new Button(act); b2.setText("📋 Full"); b2.setAllCaps(false); b2.setOnClickListener(v -> { et.setText(hdr); act.copyClip("Full Cookies", hdr); });
        Button b3 = new Button(act); b3.setText("{} JSON"); b3.setAllCaps(false); b3.setOnClickListener(v -> { et.setText(jsn); act.copyClip("Cookies JSON", jsn); });
        Button b4 = new Button(act); b4.setText("📄 Net"); b4.setAllCaps(false); b4.setOnClickListener(v -> { et.setText(netscape); act.copyClip("Netscape Cookies", netscape); });
        br.addView(b1); br.addView(b2); br.addView(b3); br.addView(b4);
        lay.addView(br); lay.addView(et); sv.addView(lay);

        new AlertDialog.Builder(act).setTitle("🍪 কুকি ভল্ট (" + live.optInt("count", 0) + ")")
            .setView(sv)
            .setPositiveButton("ইমপোর্ট ও X লগইন 🚀", (d, w) -> {
                final String rawIn = et.getText().toString().trim();
                if (rawIn.isEmpty()) { Toast.makeText(act, "⚠️ কুকি বা টোকেন খালি!", Toast.LENGTH_SHORT).show(); return; }
                CookieVaultEngine.restoreProfileCookiesAsync(act, pid, rawIn, () -> act.runOnUiThread(() -> {
                    CookieVaultEngine.snapshotProfileCookies(act, pid);
                    act.loadActiveUrl("https://x.com/home");
                    Toast.makeText(act, "🍪 লগইন সফল ✅ (@username অটো ফেচ হবে!)", Toast.LENGTH_SHORT).show();
                }));
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    public static void openQuickTempMail(final BrowserActivity act) { act.toggleFloatingToolsPopup(); }
    public static void openQuickShortener(final BrowserActivity act) { act.toggleFloatingToolsPopup(); }

    public static void openQuickRedirectTest(final BrowserActivity act) {
        final EditText et = new EditText(act); et.setHint("শর্ট বা অফার লিংক পেস্ট করো...");
        new AlertDialog.Builder(act).setTitle("🔎 ৮-হপ রিডাইরেক্ট চেকার").setView(et)
            .setPositiveButton("ট্রেস করো 🔍", (d, w) -> {
                final String u = et.getText().toString().trim(); if (u.isEmpty()) return;
                new Thread(() -> {
                    final String res = AllInOneTools.traceRedirectChain(u);
                    act.runOnUiThread(() -> new AlertDialog.Builder(act).setTitle("🔎 রিডাইরেক্ট রিপোর্ট").setMessage(res).setPositiveButton("📋 কপি", (d2, w2) -> act.copyClip("Redirect", res)).setNegativeButton("বন্ধ", null).show());
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void showQuickSuperKitDialog(final BrowserActivity act) {
        String[] opts = {"🏷️ UTM লিংক বিল্ডার", "🧹 ক্লিন URL", "🔐 Base64 টুল", "💵 USD → BDT", "🌍 ওয়ার্ল্ড ক্লক"};
        new AlertDialog.Builder(act).setTitle("🧰 ইন-ব্রাউজার সুপারকিট").setItems(opts, (d, w) -> {
            if (w == 0) act.copyClip("UTM URL", AllInOneTools.buildUtmUrl(act.getActiveUrl(), "x", "card", "dec26"));
            else if (w == 1) act.copyClip("Clean URL", AllInOneTools.cleanTrackingParams(act.getActiveUrl()));
            else if (w == 2) {
                final EditText et = new EditText(act); et.setHint("টেক্সট বা Base64...");
                new AlertDialog.Builder(act).setTitle("🔐 Base64").setView(et)
                    .setPositiveButton("Encode", (d2, w2) -> act.copyClip("Base64", AllInOneTools.base64Encode(et.getText().toString())))
                    .setNeutralButton("Decode", (d2, w2) -> Toast.makeText(act, AllInOneTools.base64Decode(et.getText().toString()), Toast.LENGTH_LONG).show()).show();
            } else if (w == 3) {
                final EditText et = new EditText(act); et.setHint("ডলার ($) লেখো...");
                new AlertDialog.Builder(act).setTitle("💵 USD → BDT").setView(et).setPositiveButton("হিসাব", (d2, w2) -> {
                    try { double u = Double.parseDouble(et.getText().toString().trim()); Toast.makeText(act, "$" + u + " ≈ ৳" + Math.round(u * 122.0), Toast.LENGTH_LONG).show(); } catch (Exception ignored) {}
                }).show();
            } else new AlertDialog.Builder(act).setTitle("🌍 ওয়ার্ল্ড ক্লক").setMessage(AllInOneTools.getWorldClockSummary()).setPositiveButton("ঠিক আছে", null).show();
        }).show();
    }

    public static void openBookmarklets(final BrowserActivity act) {
        final JSONArray bms = ProfileStore.loadBookmarklets(act);
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#060B16"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText("🔖 ম্যানুয়াল Bookmarklets ভল্ট (ক্লিক না করলে অটো চলবে না!)");
        head.setTextColor(Color.parseColor("#FF2E93"));
        head.setTextSize(13f);
        head.setTypeface(UiTheme3D.FONT_TITLE);
        head.setPadding(0, 0, 0, dp(act, 10));
        lay.addView(head);

        for (int i = 0; i < bms.length(); i++) {
            final JSONObject bm = bms.optJSONObject(i);
            if (bm == null) continue;
            Button b = new Button(act);
            b.setText("▶  " + bm.optString("name"));
            b.setTextColor(Color.WHITE);
            b.setTextSize(12f);
            b.setTypeface(UiTheme3D.FONT_BODY, Typeface.BOLD);
            b.setAllCaps(false);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setMinHeight(0); b.setMinimumHeight(0);
            b.setPadding(dp(act, 13), dp(act, 11), dp(act, 13), dp(act, 11));
            b.setBackground(UiTheme3D.make3DNeonCard(act, i % 6, 13, null));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 8));
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                act.feedback(v);
                dlg.dismiss();
                String c = bm.optString("code").trim();
                if (c.startsWith("javascript:")) c = c.substring(11);
                act.evalActiveJs(c);
            });
            lay.addView(b);
        }
        Button bClose = new Button(act);
        bClose.setText("✕ বন্ধ করো"); bClose.setTextColor(Color.WHITE); bClose.setAllCaps(false); bClose.setTypeface(UiTheme3D.FONT_TITLE);
        bClose.setBackground(UiTheme3D.make3DButton(act, "#EF4444", "#991B1B", "#FCA5A5", 12));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);
        sv.addView(lay);
        dlg.show();
    }

    public static void showHistory(final BrowserActivity act) {
        final JSONArray h = ProfileStore.loadHistory(act);
        if (h.length() == 0) { Toast.makeText(act, "হিস্ট্রি খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] l = new String[h.length()];
        for (int i = 0; i < h.length(); i++) l[i] = h.optJSONObject(i).optString("time") + " • " + h.optJSONObject(i).optString("title");
        new AlertDialog.Builder(act).setTitle("🕒 হিস্ট্রি").setItems(l, (d, w) -> act.loadActiveUrl(h.optJSONObject(w).optString("url"))).show();
    }
}

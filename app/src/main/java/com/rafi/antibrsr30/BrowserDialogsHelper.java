package com.rafi.antibrsr30;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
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

    private static Drawable box3D(BrowserActivity act, String tH, String bH, String strk, int rad) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ Color.parseColor(tH), Color.parseColor(bH) });
        g.setCornerRadius(dp(act, rad));
        if (strk != null) g.setStroke(dp(act, 1), Color.parseColor(strk));
        if (Build.VERSION.SDK_INT >= 21) return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#44FFFFFF")), g, null);
        return g;
    }

    // 📜 50 WORKING AUTOMATION SCRIPTS (5 Categories x 10 Cards!)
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
        sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText("📜 ৫০টি ওয়ার্কিং স্ক্রিপ্ট (৫ ক্যাটাগরি × ১০ কার্ড)");
        head.setTextColor(Color.parseColor("#F8FAFC"));
        head.setTextSize(13.5f);
        head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(act, 10));
        lay.addView(head);

        for (int i = 0; i < cats.length(); i++) {
            final JSONObject cat = cats.optJSONObject(i);
            if (cat == null) continue;
            final String title = cat.optString("category", "Category");
            final String col = cat.optString("color", "#10B981");
            final JSONArray list = cat.optJSONArray("scripts");

            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(box3D(act, "#161F30", "#111827", col, 14));
            card.setPadding(dp(act, 13), dp(act, 12), dp(act, 13), dp(act, 12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 9));
            card.setLayoutParams(lp);

            TextView t1 = new TextView(act);
            t1.setText(title);
            t1.setTextColor(Color.WHITE);
            t1.setTextSize(12.6f);
            t1.setTypeface(null, Typeface.BOLD);

            TextView t2 = new TextView(act);
            t2.setText("👉 ট্যাপ করো ১০টি ওয়ার্কিং স্ক্রিপ্ট দেখতে");
            t2.setTextColor(Color.parseColor(col));
            t2.setTextSize(10.8f);
            t2.setPadding(0, dp(act, 3), 0, 0);

            card.addView(t1);
            card.addView(t2);
            card.setOnClickListener(v -> {
                act.feedback(v);
                dlg.dismiss();
                showCategory10Cards(act, title, col, list);
            });
            lay.addView(card);
        }

        Button bClose = new Button(act);
        bClose.setText("✕ বন্ধ করো");
        bClose.setTextColor(Color.WHITE);
        bClose.setAllCaps(false);
        bClose.setBackground(box3D(act, "#334155", "#1E293B", "#475569", 12));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private static void showCategory10Cards(final BrowserActivity act, String catTitle, String col, final JSONArray list) {
        if (list == null || list.length() == 0) return;
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 12), dp(act, 12), dp(act, 12), dp(act, 12));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        TextView head = new TextView(act);
        head.setText(catTitle);
        head.setTextColor(Color.parseColor(col));
        head.setTextSize(13f);
        head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(act, 9));
        lay.addView(head);

        for (int i = 0; i < list.length(); i++) {
            final JSONObject sc = list.optJSONObject(i);
            if (sc == null) continue;
            Button b = new Button(act);
            b.setText("▶  " + sc.optString("name"));
            b.setTextColor(Color.WHITE);
            b.setTextSize(11.6f);
            b.setAllCaps(false);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(act, 12), dp(act, 11), dp(act, 12), dp(act, 11));
            b.setBackground(box3D(act, "#161F30", "#111827", col, 12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(act, 7));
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
        bBack.setTextColor(Color.parseColor("#0B0F17"));
        bBack.setAllCaps(false);
        bBack.setTypeface(null, Typeface.BOLD);
        bBack.setBackground(box3D(act, "#38BDF8", "#0284C7", null, 12));
        bBack.setOnClickListener(v -> { dlg.dismiss(); show50ScriptsDialog(act); });
        lay.addView(bBack);

        sv.addView(lay);
        dlg.show();
    }

    // ⋮ MODERN CLEAN 3-DOT MENU (Reload/Data Clear/50 Scripts TOP • Compact Zoom • NEXT Safely at BOTTOM!)
    public static void showPro3DMenu(final BrowserActivity act, final WebView wv) {
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#0B0F17"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        // 1. TOP PRIORITY: Reload + Profile Data Clear
        lay.addView(row2(act,
            cardBtn(act, "↻ রিলোড পেজ", "#F43F5E", "#BE123C", v -> { wv.reload(); dlg.dismiss(); }),
            cardBtn(act, "🧹 ডাটা ক্লিয়ার", "#E11D48", "#9F1239", v -> { act.deepWipeActiveProfile(); dlg.dismiss(); })
        ));

        // 2. TOP PRIORITY: 50 Scripts + Bookmarklets
        lay.addView(row2(act,
            cardBtn(act, "📜 ৫০ স্ক্রিপ্ট", "#10B981", "#047857", v -> { dlg.dismiss(); show50ScriptsDialog(act); }),
            cardBtn(act, "🔖 Bookmarklet", "#EC4899", "#9D174D", v -> { dlg.dismiss(); openBookmarklets(act); })
        ));

        // 2.5 PINNED AT #4: 🎯 X Ads Auto-Setup & 🧰 Floating Mail/Shortener Popup
        lay.addView(row2(act,
            cardBtn(act, "🎯 X Ads Auto-Setup", "#F59E0B", "#B45309", v -> { dlg.dismiss(); act.launchAdsAutoSetup(); }),
            cardBtn(act, "🧰 Mail/Short পপআপ", "#0EA5E9", "#0369A1", v -> { dlg.dismiss(); act.toggleFloatingToolsPopup(); })
        ));

        // 3. COMPACT ZOOM BAR
        LinearLayout zBox = new LinearLayout(act);
        zBox.setOrientation(LinearLayout.VERTICAL);
        zBox.setBackground(box3D(act, "#161F30", "#111827", "#38BDF8", 13));
        zBox.setPadding(dp(act, 11), dp(act, 8), dp(act, 11), dp(act, 9));
        LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        zlp.setMargins(0, 0, 0, dp(act, 9));
        zBox.setLayoutParams(zlp);

        final TextView tvZ = new TextView(act);
        tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "% (ডিফল্ট 85%)");
        tvZ.setTextColor(Color.parseColor("#38BDF8"));
        tvZ.setTextSize(11.5f);
        tvZ.setTypeface(null, Typeface.BOLD);
        tvZ.setPadding(0, 0, 0, dp(act, 6));

        LinearLayout zBtns = new LinearLayout(act);
        zBtns.setOrientation(LinearLayout.HORIZONTAL);
        zBtns.addView(zoomPill(act, "−5%", "#1E293B", v -> { act.adjustLiveZoom(-5); tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "%"); }));
        zBtns.addView(zoomPill(act, "85%", "#10B981", v -> { act.setLiveZoom(85); tvZ.setText("🔎 জুম লেভেল: 85%"); }));
        zBtns.addView(zoomPill(act, "100%", "#334155", v -> { act.setLiveZoom(100); tvZ.setText("🔎 জুম লেভেল: 100%"); }));
        zBtns.addView(zoomPill(act, "+5%", "#0284C7", v -> { act.adjustLiveZoom(5); tvZ.setText("🔎 জুম লেভেল: " + act.getLiveZoomPct() + "%"); }));
        zBox.addView(tvZ); zBox.addView(zBtns);
        lay.addView(zBox);

        // 4. CORE TOOLS GRID
        lay.addView(row2(act,
            cardBtn(act, "🔄 খোলা (" + ActiveSessionRegistry.count() + "/" + ActiveSessionRegistry.getMaxOpenLimit(act) + ")", "#0EA5E9", "#0369A1", v -> { dlg.dismiss(); act.showActiveProfilesSwitcher(); }),
            cardBtn(act, "🎭 ফ্রেশ রিয়েল UA", "#8B5CF6", "#5B21B6", v -> { act.rotateActiveUa(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🎬 Card Studio", "#7C3AED", "#5B21B6", v -> { act.launchCardStudio(); dlg.dismiss(); }),
            cardBtn(act, "📥 Exact MP4 (3)", "#0284C7", "#075985", v -> { dlg.dismiss(); act.evalActiveJs("if(window.__b30Sniff)window.__b30Sniff.openCurrentTweetMediaSheet();"); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "📧 Temp Mail", "#059669", "#047857", v -> { dlg.dismiss(); openQuickTempMail(act); }),
            cardBtn(act, "🔗 Shortener", "#D97706", "#B45309", v -> { dlg.dismiss(); openQuickShortener(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🔎 Redirect চেক", "#0D9488", "#115E59", v -> { dlg.dismiss(); openQuickRedirectTest(act); }),
            cardBtn(act, "⚡ Auto Speed", "#EA580C", "#9A3412", v -> { dlg.dismiss(); showAutoSpeedDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🤖 AI Studio", "#6366F1", "#4338CA", v -> { dlg.dismiss(); act.startActivity(new Intent(act, AiWebActivity.class)); }),
            cardBtn(act, "🧰 Quick Kit", "#B45309", "#78350F", v -> { dlg.dismiss(); showQuickSuperKitDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, act.isForceDark() ? "☀️ ডে মোড" : "🌙 নাইট মোড", "#4F46E5", "#3730A3", v -> { act.toggleForceDark(); dlg.dismiss(); }),
            cardBtn(act, act.isDesktopMode() ? "📱 মোবাইল UA" : "🖥️ ডেস্কটপ UA", "#475569", "#1E293B", v -> { act.toggleDesktopMode(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "▶ ফরোয়ার্ড", "#0891B2", "#155E75", v -> { if (wv.canGoForward()) wv.goForward(); dlg.dismiss(); }),
            cardBtn(act, "🕒 হিস্ট্রি", "#334155", "#1E293B", v -> { dlg.dismiss(); showHistory(act); })
        ));

        // 5. SAFELY AT THE VERY BOTTOM: NEXT ID & BAN COMEBACK
        lay.addView(row2(act,
            cardBtn(act, "⚡ NEXT ID (পরের)", "#059669", "#065F46", v -> { dlg.dismiss(); act.turboNextProfile(false); }),
            cardBtn(act, "🔥 BAN COMEBACK", "#D97706", "#9A3412", v -> { dlg.dismiss(); act.turboNextProfile(true); })
        ));

        Button bClose = new Button(act);
        bClose.setText("✕ মেনু বন্ধ করো");
        bClose.setTextColor(Color.WHITE);
        bClose.setTextSize(11.8f);
        bClose.setAllCaps(false);
        bClose.setMinHeight(0); bClose.setMinimumHeight(0);
        bClose.setPadding(dp(act, 8), dp(act, 10), dp(act, 8), dp(act, 10));
        bClose.setBackground(box3D(act, "#334155", "#1E293B", "#475569", 12));
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private static Button zoomPill(BrowserActivity act, String txt, String hex, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(10.8f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 6), dp(act, 8), dp(act, 6), dp(act, 8));
        b.setBackground(box3D(act, hex, hex, "#33FFFFFF", 9));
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
        lp.setMargins(0, 0, 0, dp(act, 8));
        row.setLayoutParams(lp);
        row.addView(l); row.addView(r);
        return row;
    }

    private static Button cardBtn(BrowserActivity act, String lbl, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(lbl); b.setTextColor(Color.WHITE); b.setTextSize(11.3f); b.setTypeface(null, Typeface.BOLD); b.setAllCaps(false);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 8), dp(act, 11), dp(act, 8), dp(act, 11));
        b.setBackground(box3D(act, tH, bH, "#33FFFFFF", 12));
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
        et.setHint("auth_token=...; অথবা JSON/Netscape কুকি পেস্ট করো");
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

    public static void openQuickTempMail(final BrowserActivity act) {
        Toast.makeText(act, "📧 নতুন Temp Mail তৈরি হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final String mail = AllInOneTools.generateTempMail().optString("email", "");
            act.runOnUiThread(() -> {
                act.copyClip("Temp Mail", mail);
                new AlertDialog.Builder(act).setTitle("📧 ইন-অ্যাপ Temp Mail").setMessage("ইমেইল (অটো কপি হয়েছে):\n" + mail)
                    .setPositiveButton("📥 OTP ইনবক্স চেক", (d, w) -> checkTempMailLoop(act, mail))
                    .setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    private static void checkTempMailLoop(final BrowserActivity act, final String mail) {
        new Thread(() -> {
            final JSONObject res = AllInOneTools.checkTempMailInboxRich(mail);
            final String txt = res.optString("text", ""), otp = res.optString("otp", "");
            act.runOnUiThread(() -> {
                AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("📬 ইনবক্স: " + mail).setMessage(txt)
                    .setPositiveButton("↻ Refresh", (d, w) -> checkTempMailLoop(act, mail))
                    .setNegativeButton("বন্ধ", null);
                if (!otp.isEmpty()) b.setNeutralButton("🔑 Copy OTP (" + otp + ")", (d, w) -> act.copyClip("OTP Code", otp));
                b.show();
            });
        }).start();
    }

    public static void openQuickShortener(final BrowserActivity act) {
        final EditText et = new EditText(act); et.setHint("লম্বা অফার লিংক পেস্ট করো...");
        new AlertDialog.Builder(act).setTitle("🔗 ৫-API লিংক শর্টনার").setView(et)
            .setPositiveButton("শর্ট করো ⚡", (d, w) -> {
                final String u = et.getText().toString().trim(); if (u.isEmpty()) return;
                new Thread(() -> {
                    final String s = AllInOneTools.shortenUrlMulti(u);
                    act.runOnUiThread(() -> { if (s.startsWith("http")) act.copyClip("Short Link", s); new AlertDialog.Builder(act).setTitle("🔗 শর্ট লিংক").setMessage(s).setPositiveButton("ঠিক আছে", null).show(); });
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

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
        String[] n = new String[bms.length()];
        for (int i = 0; i < bms.length(); i++) n[i] = "▶ " + bms.optJSONObject(i).optString("name");
        new AlertDialog.Builder(act).setTitle("🔖 Bookmarklets ভল্ট").setItems(n, (d, w) -> {
            String c = bms.optJSONObject(w).optString("code").trim();
            if (c.startsWith("javascript:")) c = c.substring(11);
            act.evalActiveJs(c);
        }).show();
    }

    public static void showHistory(final BrowserActivity act) {
        final JSONArray h = ProfileStore.loadHistory(act);
        if (h.length() == 0) { Toast.makeText(act, "হিস্ট্রি খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] l = new String[h.length()];
        for (int i = 0; i < h.length(); i++) l[i] = h.optJSONObject(i).optString("time") + " • " + h.optJSONObject(i).optString("title");
        new AlertDialog.Builder(act).setTitle("🕒 হিস্ট্রি").setItems(l, (d, w) -> act.loadActiveUrl(h.optJSONObject(w).optString("url"))).show();
    }
}

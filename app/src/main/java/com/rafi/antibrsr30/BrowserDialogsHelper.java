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
import java.util.ArrayList;
import java.util.List;

public class BrowserDialogsHelper {

    private static int dp(BrowserActivity act, int v) {
        return Math.round(v * act.getResources().getDisplayMetrics().density);
    }

    private static Drawable box3D(BrowserActivity act, String tH, String bH, String strk, int rad) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ Color.parseColor(tH), Color.parseColor(bH) });
        g.setCornerRadius(dp(act, rad));
        if (strk != null) g.setStroke(dp(act, 1), Color.parseColor(strk));
        if (Build.VERSION.SDK_INT >= 21) return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#55FFFFFF")), g, null);
        return g;
    }

    public static void showPro3DMenu(final BrowserActivity act, final WebView wv) {
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(Color.parseColor("#05130E"));
        LinearLayout lay = new LinearLayout(act);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(act, 12), dp(act, 12), dp(act, 12), dp(act, 12));
        final AlertDialog dlg = new AlertDialog.Builder(act).setView(sv).create();

        // Big Red REFRESH button
        Button bRef = new Button(act);
        bRef.setText("↻  রিলোড পেজ (REFRESH)");
        bRef.setTextColor(Color.WHITE);
        bRef.setTextSize(13f);
        bRef.setTypeface(null, Typeface.BOLD);
        bRef.setBackground(box3D(act, "#F43F5E", "#BE123C", "#FDA4AF", 13));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(act, 44));
        rlp.setMargins(0, 0, 0, dp(act, 8));
        bRef.setLayoutParams(rlp);
        bRef.setOnClickListener(v -> { act.feedback(v); wv.reload(); dlg.dismiss(); });
        lay.addView(bRef);

        // Big Gold BAN COMEBACK button
        Button bCb = new Button(act);
        bCb.setText("🔥 BAN COMEBACK (+300% পাওয়ার → NEXT ID)");
        bCb.setTextColor(Color.BLACK);
        bCb.setTextSize(11.8f);
        bCb.setTypeface(null, Typeface.BOLD);
        bCb.setBackground(box3D(act, "#FACC15", "#EA580C", "#FEF08A", 13));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(act, 42));
        blp.setMargins(0, 0, 0, dp(act, 9));
        bCb.setLayoutParams(blp);
        bCb.setOnClickListener(v -> { act.feedback(v); dlg.dismiss(); act.turboNextProfile(true); });
        lay.addView(bCb);

        // Live Zoom Bar (Default 85%, instantly customizable 50%-130%)
        LinearLayout zRow = new LinearLayout(act);
        zRow.setOrientation(LinearLayout.HORIZONTAL);
        zRow.setGravity(Gravity.CENTER_VERTICAL);
        zRow.setBackground(box3D(act, "#0E2C21", "#081C15", "#00E676", 12));
        zRow.setPadding(dp(act, 8), dp(act, 6), dp(act, 8), dp(act, 6));
        LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        zlp.setMargins(0, 0, 0, dp(act, 8));
        zRow.setLayoutParams(zlp);

        final TextView tvZ = new TextView(act);
        tvZ.setText("🔎 জুম: " + act.getLiveZoomPct() + "% (ডিফল্ট 85%)");
        tvZ.setTextColor(Color.parseColor("#FACC15"));
        tvZ.setTextSize(11.5f);
        tvZ.setTypeface(null, Typeface.BOLD);
        tvZ.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button bZm = smallPill(act, "−5%", "#1E293B", v -> { act.adjustLiveZoom(-5); tvZ.setText("🔎 জুম: " + act.getLiveZoomPct() + "%"); });
        Button bZr = smallPill(act, "85%", "#059669", v -> { act.setLiveZoom(85); tvZ.setText("🔎 জুম: 85%"); });
        Button bZp = smallPill(act, "+5%", "#0284C7", v -> { act.adjustLiveZoom(5); tvZ.setText("🔎 জুম: " + act.getLiveZoomPct() + "%"); });
        zRow.addView(tvZ); zRow.addView(bZm); zRow.addView(bZr); zRow.addView(bZp);
        lay.addView(zRow);

        // 3D Colorful Grid Cards
        lay.addView(row2(act,
            cardBtn(act, "▶ ফরোয়ার্ড", "#0EA5E9", "#0369A1", v -> { if (wv.canGoForward()) wv.goForward(); dlg.dismiss(); }),
            cardBtn(act, "🎭 ফ্রেশ UA", "#8B5CF6", "#5B21B6", v -> { act.rotateActiveUa(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🎬 Card Studio", "#A855F7", "#6B21A8", v -> { act.launchCardStudio(); dlg.dismiss(); }),
            cardBtn(act, "⚡ Auto Speed", "#EA580C", "#9A3412", v -> { dlg.dismiss(); showAutoSpeedDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "📧 Temp Mail", "#10B981", "#047857", v -> { dlg.dismiss(); openQuickTempMail(act); }),
            cardBtn(act, "🔗 Shortener", "#F59E0B", "#B45309", v -> { dlg.dismiss(); openQuickShortener(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🔎 Redirect চেক", "#0D9488", "#115E59", v -> { dlg.dismiss(); openQuickRedirectTest(act); }),
            cardBtn(act, "📥 Media Pack", "#0284C7", "#075985", v -> { dlg.dismiss(); showMediaPackDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🤖 AI Studio", "#7C3AED", "#4C1D95", v -> { dlg.dismiss(); act.startActivity(new Intent(act, AiWebActivity.class)); }),
            cardBtn(act, "🧰 Quick Kit", "#D97706", "#92400E", v -> { dlg.dismiss(); showQuickSuperKitDialog(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🔖 Bookmarklet", "#EC4899", "#9D174D", v -> { dlg.dismiss(); openBookmarklets(act); }),
            cardBtn(act, "🕒 হিস্ট্রি", "#06B6D4", "#0E7490", v -> { dlg.dismiss(); showHistory(act); })
        ));
        lay.addView(row2(act,
            cardBtn(act, act.isForceDark() ? "☀️ ডে মোড" : "🌙 নাইট মোড", "#6366F1", "#3730A3", v -> { act.toggleForceDark(); dlg.dismiss(); }),
            cardBtn(act, act.isDesktopMode() ? "📱 মোবাইল UA" : "🖥️ ডেস্কটপ UA", "#475569", "#1E293B", v -> { act.toggleDesktopMode(); dlg.dismiss(); })
        ));
        lay.addView(row2(act,
            cardBtn(act, "🧹 Deep Wipe", "#DC2626", "#991B1B", v -> { act.deepWipeActiveProfile(); dlg.dismiss(); }),
            cardBtn(act, "✕ বন্ধ করো", "#334155", "#1E293B", v -> dlg.dismiss())
        ));

        sv.addView(lay);
        dlg.show();
    }

    private static Button smallPill(BrowserActivity act, String txt, String hex, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(10f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 8), dp(act, 5), dp(act, 8), dp(act, 5));
        b.setBackground(box3D(act, hex, hex, "#44FFFFFF", 9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(act, 3), 0, 0, 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> { act.feedback(v); click.onClick(v); });
        return b;
    }

    private static LinearLayout row2(BrowserActivity act, View l, View r) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(act, 7));
        row.setLayoutParams(lp);
        row.addView(l); row.addView(r);
        return row;
    }

    private static Button cardBtn(BrowserActivity act, String lbl, String tH, String bH, View.OnClickListener click) {
        Button b = new Button(act);
        b.setText(lbl); b.setTextColor(Color.WHITE); b.setTextSize(11.3f); b.setTypeface(null, Typeface.BOLD); b.setAllCaps(false);
        b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(dp(act, 8), dp(act, 11), dp(act, 8), dp(act, 11));
        b.setBackground(box3D(act, tH, bH, "#44FFFFFF", 12));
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
            "🔥 TURBO Mode (০.২৫–০.৬ সেকেন্ড — আইডি ব্যানের আগেই ফাস্ট অ্যাকশন!)",
            (poc ? "🛡️ Pause-on-Challenge: ON (ক্যাপচা দেখলে থামবে)" : "⚠️ Pause-on-Challenge: OFF (থামবে না)")
        };
        new AlertDialog.Builder(act).setTitle("⚡ অটোমেশন স্পিড (বর্তমান: " + cur + ")").setItems(opts, (d, w) -> {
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
        String ct0 = live.optString("ct0", "");
        String twid = live.optString("twid", "");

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

        TextView info = new TextView(act);
        info.setText("🔑 auth_token: " + (tok.isEmpty() ? "নেই" : (tok.length() > 14 ? tok.substring(0, 14) + ".." : tok))
                + "\n🛡️ ct0: " + (ct0.isEmpty() ? "—" : (ct0.length() > 12 ? ct0.substring(0, 12) + ".." : ct0))
                + " | twid: " + (twid.isEmpty() ? "—" : twid));
        info.setTextSize(11f);
        info.setPadding(0, 0, 0, dp(act, 6));
        lay.addView(info);

        final EditText et = new EditText(act);
        et.setHint("এখানে auth_token=...; অথবা JSON বা Netscape কুকি পেস্ট করো");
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

        new AlertDialog.Builder(act).setTitle("🍪 ইনস্ট্যান্ট কুকি ভল্ট ৩.০ (" + live.optInt("count", 0) + ")")
            .setView(sv)
            .setPositiveButton("ইমপোর্ট ও X লগইন 🚀", (d, w) -> {
                int c = CookieVaultEngine.importCookiesToLiveManager(et.getText().toString().trim());
                CookieVaultEngine.snapshotProfileCookies(act, pid);
                if (c > 0) act.loadActiveUrl("https://x.com/home");
                Toast.makeText(act, c > 0 ? ("🍪 " + c + "টি কুকি ইমপোর্ট সফল ✅") : "⚠️ সঠিক ফরম্যাট দাও!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    public static void openQuickTempMail(final BrowserActivity act) {
        Toast.makeText(act, "📧 নতুন Temp Mail তৈরি হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final String mail = AllInOneTools.generateTempMail().optString("email", "");
            act.runOnUiThread(() -> {
                act.copyClip("Temp Mail", mail);
                new AlertDialog.Builder(act).setTitle("📧 ইন-অ্যাপ Temp Mail")
                    .setMessage("ইমেইল (অটো কপি হয়েছে):\n" + mail + "\n\nসাইনআপে পেস্ট করার পর নিচে ট্যাপ করে OTP চেক করো!")
                    .setPositiveButton("📥 OTP ইনবক্স চেক", (d, w) -> checkTempMailLoop(act, mail))
                    .setNegativeButton("বন্ধ", null).show();
            });
        }).start();
    }

    private static void checkTempMailLoop(final BrowserActivity act, final String mail) {
        Toast.makeText(act, "📬 ইনবক্স চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final JSONObject res = AllInOneTools.checkTempMailInboxRich(mail);
            final String txt = res.optString("text", "");
            final String otp = res.optString("otp", "");
            act.runOnUiThread(() -> {
                AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("📬 ইনবক্স: " + mail).setMessage(txt)
                    .setPositiveButton("↻ আবার Refresh", (d, w) -> checkTempMailLoop(act, mail))
                    .setNegativeButton("বন্ধ", null);
                if (!otp.isEmpty()) b.setNeutralButton("🔑 Copy OTP (" + otp + ")", (d, w) -> act.copyClip("OTP Code", otp));
                b.show();
            });
        }).start();
    }

    public static void openQuickShortener(final BrowserActivity act) {
        final EditText et = new EditText(act);
        et.setHint("লম্বা অফার বা CPA লিংক পেস্ট করো...");
        new AlertDialog.Builder(act).setTitle("🔗 ৫-API লিংক শর্টনার").setView(et)
            .setPositiveButton("শর্ট করো ⚡", (d, w) -> {
                final String u = et.getText().toString().trim();
                if (u.isEmpty()) return;
                Toast.makeText(act, "🔗 শর্ট হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String s = AllInOneTools.shortenUrlMulti(u);
                    act.runOnUiThread(() -> {
                        if (s.startsWith("http")) act.copyClip("Short Link", s);
                        new AlertDialog.Builder(act).setTitle("🔗 শর্ট লিংক রেডি!").setMessage(s).setPositiveButton("ঠিক আছে", null).show();
                    });
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void openQuickRedirectTest(final BrowserActivity act) {
        final EditText et = new EditText(act);
        et.setHint("শর্ট বা অফার লিংক পেস্ট করো...");
        new AlertDialog.Builder(act).setTitle("🔎 ৮-হপ রিডাইরেক্ট চেকার").setView(et)
            .setPositiveButton("ট্রেস করো 🔍", (d, w) -> {
                final String u = et.getText().toString().trim();
                if (u.isEmpty()) return;
                Toast.makeText(act, "🔎 রিডাইরেক্ট ট্রেস হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String res = AllInOneTools.traceRedirectChain(u);
                    act.runOnUiThread(() -> new AlertDialog.Builder(act).setTitle("🔎 রিডাইরেক্ট রিপোর্ট").setMessage(res)
                        .setPositiveButton("📋 কপি", (d2, w2) -> act.copyClip("Redirect Report", res))
                        .setNegativeButton("বন্ধ", null).show());
                }).start();
            }).setNegativeButton("বাতিল", null).show();
    }

    public static void showMediaPackDialog(final BrowserActivity act) {
        final List<String> sniffed = act.getSniffedMediaSnapshot();
        String[] opts = {
            "🎬 স্নিফড প্লেয়েবল MP4 (" + sniffed.size() + "টি) — লাইন লিস্ট কপি",
            "📦 স্নিফড MP4 — JSON প্যাক হিসেবে কপি",
            "🔍 যেকোনো Tweet লিংক থেকে ৩-API MP4 বের করো",
            "📥 সাম্প্রতিক ডাউনলোড হিস্ট্রি দেখো"
        };
        new AlertDialog.Builder(act).setTitle("📥 ইউনিভার্সাল মিডিয়া ও ডাউনলোড প্যাক").setItems(opts, (d, w) -> {
            if (w == 0) act.copyClip("MP4 Lines", MediaDownloadEngine.formatMediaPack(sniffed, false));
            else if (w == 1) act.copyClip("MP4 JSON", MediaDownloadEngine.formatMediaPack(sniffed, true));
            else if (w == 2) {
                final EditText et = new EditText(act);
                et.setHint("https://x.com/.../status/...");
                et.setText(act.getActiveUrl());
                new AlertDialog.Builder(act).setTitle("🎬 ৩-API Tweet MP4 গ্র্যাবার").setView(et)
                    .setPositiveButton("স্ক্যান করো", (d2, w2) -> {
                        final String link = et.getText().toString().trim();
                        Toast.makeText(act, "🔍 ৩-API স্ক্যান হচ্ছে...", Toast.LENGTH_SHORT).show();
                        new Thread(() -> {
                            final List<String> mp4s = MediaDownloadEngine.extractTweetMp4Native(link);
                            act.runOnUiThread(() -> {
                                if (mp4s.isEmpty()) { Toast.makeText(act, "কোনো প্লেয়েবল MP4 পাওয়া যায়নি!", Toast.LENGTH_LONG).show(); return; }
                                String[] items = new String[mp4s.size()];
                                for (int i = 0; i < mp4s.size(); i++) items[i] = "🎬 MP4 #" + (i + 1) + " (ট্যাপ = ডাউনলোড)";
                                new AlertDialog.Builder(act).setTitle("✅ " + mp4s.size() + "টি MP4 পাওয়া গেছে!")
                                    .setItems(items, (d3, i3) -> act.triggerDownload(mp4s.get(i3), "video/mp4"))
                                    .setNeutralButton("📋 সব কপি", (d3, i3) -> act.copyClip("Tweet MP4s", MediaDownloadEngine.formatMediaPack(mp4s, false)))
                                    .show();
                            });
                        }).start();
                    }).setNegativeButton("বাতিল", null).show();
            } else {
                JSONArray h = MediaDownloadEngine.loadDownloadHistory(act);
                if (h.length() == 0) { Toast.makeText(act, "ডাউনলোড হিস্ট্রি এখনো খালি!", Toast.LENGTH_SHORT).show(); return; }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(h.length(), 15); i++) {
                    JSONObject o = h.optJSONObject(i);
                    sb.append(i + 1).append(". ").append(o.optString("name")).append(" (").append(o.optString("time")).append(")\n");
                }
                new AlertDialog.Builder(act).setTitle("📥 ডাউনলোড হিস্ট্রি").setMessage(sb.toString()).setPositiveButton("ঠিক আছে", null).show();
            }
        }).show();
    }

    public static void showQuickSuperKitDialog(final BrowserActivity act) {
        String[] opts = {
            "🏷️ UTM লিংক বিল্ডার (অফার ট্র্যাকিং)",
            "🧹 ক্লিন URL (utm/fbclid/s=20 রিমুভ)",
            "🔐 Base64 এনকোড / ডিকোড",
            "💵 BDT ↔ USD ক্যালকুলেটর (১ USD = ৳১২২)",
            "🌍 ওয়ার্ল্ড ক্লক (ঢাকা + US + UK)",
            "🔬 ডায়াগনস্টিক রিপোর্ট দেখো"
        };
        new AlertDialog.Builder(act).setTitle("🧰 ইন-ব্রাউজার সুপারকিট").setItems(opts, (d, w) -> {
            if (w == 0) {
                LinearLayout lay = new LinearLayout(act); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(act, 14), dp(act, 10), dp(act, 14), dp(act, 10));
                final EditText eU = new EditText(act); eU.setHint("Base URL"); eU.setText(act.getActiveUrl());
                final EditText eS = new EditText(act); eS.setHint("utm_source (e.g. x)"); eS.setText("x");
                final EditText eM = new EditText(act); eM.setHint("utm_medium (e.g. card)"); eM.setText("card");
                final EditText eC = new EditText(act); eC.setHint("utm_campaign (e.g. dec26)"); eC.setText("dec26");
                lay.addView(eU); lay.addView(eS); lay.addView(eM); lay.addView(eC);
                new AlertDialog.Builder(act).setTitle("🏷️ UTM লিংক বিল্ডার").setView(lay)
                    .setPositiveButton("তৈরি ও কপি", (d2, w2) -> act.copyClip("UTM URL", AllInOneTools.buildUtmUrl(eU.getText().toString(), eS.getText().toString(), eM.getText().toString(), eC.getText().toString())))
                    .setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                String clean = AllInOneTools.cleanTrackingParams(act.getActiveUrl());
                act.copyClip("Clean URL", clean);
            } else if (w == 2) {
                final EditText et = new EditText(act); et.setHint("টেক্সট বা Base64 লেখো...");
                new AlertDialog.Builder(act).setTitle("🔐 Base64 টুল").setView(et)
                    .setPositiveButton("Encode", (d2, w2) -> act.copyClip("Base64", AllInOneTools.base64Encode(et.getText().toString())))
                    .setNeutralButton("Decode", (d2, w2) -> {
                        String dec = AllInOneTools.base64Decode(et.getText().toString());
                        act.copyClip("Decoded", dec);
                        Toast.makeText(act, dec, Toast.LENGTH_LONG).show();
                    }).setNegativeButton("বন্ধ", null).show();
            } else if (w == 3) {
                final EditText et = new EditText(act); et.setHint("ডলার ($) সংখ্যা লেখো (যেমন: 100)");
                new AlertDialog.Builder(act).setTitle("💵 USD → BDT ক্যালকুলেটর").setView(et)
                    .setPositiveButton("হিসাব করো", (d2, w2) -> {
                        try {
                            double usd = Double.parseDouble(et.getText().toString().trim());
                            long bdt = Math.round(usd * 122.0);
                            new AlertDialog.Builder(act).setTitle("💰 হিসাব").setMessage("$" + usd + " ≈ ৳" + bdt + " টাকা (১$ = ৳১২২)").setPositiveButton("ঠিক আছে", null).show();
                        } catch (Exception ignored) {}
                    }).show();
            } else if (w == 4) {
                new AlertDialog.Builder(act).setTitle("🌍 ওয়ার্ল্ড ক্লক").setMessage(AllInOneTools.getWorldClockSummary()).setPositiveButton("ঠিক আছে", null).show();
            } else {
                new AlertDialog.Builder(act).setTitle("🔬 ডায়াগনস্টিক").setMessage(AppHospitalEngine.buildDiagnosticBundle(act)).setPositiveButton("ঠিক আছে", null).show();
            }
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
        if (h.length() == 0) { Toast.makeText(act, "হিস্ট্রি এখনো খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] l = new String[h.length()];
        for (int i = 0; i < h.length(); i++) l[i] = h.optJSONObject(i).optString("time") + " • " + h.optJSONObject(i).optString("title");
        new AlertDialog.Builder(act).setTitle("🕒 ব্রাউজিং হিস্ট্রি").setItems(l, (d, w) -> act.loadActiveUrl(h.optJSONObject(w).optString("url"))).show();
    }
}

package com.rafi.browser40;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.LinkedHashMap;

public class CookieEditorDialog {

    private static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    private static void copyClip(Context c, String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(c, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(c, HapticEngine.PATTERN_TAP);
        Toast.makeText(c, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    public static void show(final Context ctx, final JSONObject profile, final boolean inBrowserLive, final Runnable onSavedAndReload) {
        if (profile == null) return;
        final String pid = profile.optString("id", "");
        JSONObject live = inBrowserLive ? CookieVault.readLiveCookies() : new JSONObject();

        final String curUser = profile.optString("x_user", "");
        final String curPass = profile.optString("x_pass", "");
        final String curEmail = profile.optString("x_email", "");
        final String curNote = profile.optString("note", "");

        String hdr = inBrowserLive ? live.optString("header", "") : "";
        if (hdr.isEmpty()) hdr = profile.optString("cookies_header", "");
        final String curTok = !live.optString("authToken").isEmpty() ? live.optString("authToken") : profile.optString("auth_token", "");
        if (hdr.isEmpty() && !curTok.isEmpty()) hdr = "auth_token=" + curTok + ";";

        final LinkedHashMap<String, String> cookieMap = new LinkedHashMap<>();
        if (!hdr.isEmpty()) {
            for (String part : hdr.split("[;\\n]+")) {
                int eq = part.indexOf('=');
                if (eq > 0) {
                    String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                    if (!k.isEmpty() && !v.isEmpty()) cookieMap.put(k, v);
                }
            }
        }
        if (!curTok.isEmpty() && !cookieMap.containsKey("auth_token")) cookieMap.put("auth_token", curTok);

        ScrollView sv = new ScrollView(ctx);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(ctx);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        final AlertDialog dlg = new AlertDialog.Builder(ctx).setView(sv).create();

        TextView head = new TextView(ctx);
        head.setText("🍪 Cookie & Vault Editor • " + profile.optString("name"));
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(head);

        LinearLayout selBox = new LinearLayout(ctx); selBox.setOrientation(LinearLayout.VERTICAL);
        selBox.setBackgroundResource(R.drawable.bg_card_cyan); selBox.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sblp.setMargins(0, 0, 0, dp(ctx, 8)); selBox.setLayoutParams(sblp);

        TextView tSelH = new TextView(ctx);
        tSelH.setText("☑️ মাল্টি-সিলেক্ট কপি (যা যা কপি করবে টিক দাও):");
        tSelH.setTextColor(Color.WHITE); tSelH.setTextSize(11.5f); tSelH.setTypeface(null, Typeface.BOLD);
        selBox.addView(tSelH);

        LinearLayout chkRow1 = new LinearLayout(ctx); chkRow1.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbU = mkChk(ctx, "User", true);
        final CheckBox cbP = mkChk(ctx, "Pass", true);
        final CheckBox cbT = mkChk(ctx, "auth_token", true);
        chkRow1.addView(cbU); chkRow1.addView(cbP); chkRow1.addView(cbT);

        LinearLayout chkRow2 = new LinearLayout(ctx); chkRow2.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbCt = mkChk(ctx, "ct0", false);
        final CheckBox cbFull = mkChk(ctx, "Full Cookies", false);
        final CheckBox cbJson = mkChk(ctx, "JSON", false);
        chkRow2.addView(cbCt); chkRow2.addView(cbFull); chkRow2.addView(cbJson);

        selBox.addView(chkRow1); selBox.addView(chkRow2);

        final EditText eSmart = mkInput(ctx, "⚡ কুইক পেস্ট (user:pass:token / Full Cookie Header / JSON)", "");
        final EditText eU = mkInput(ctx, "👤 Username (খালি রাখলে token থেকে অটো বের হবে)", curUser);
        final EditText eP = mkInput(ctx, "🔑 Password", curPass);
        final EditText eEm = mkInput(ctx, "📧 Email", curEmail);
        final EditText eT = mkInput(ctx, "🎟 auth_token", curTok);
        final EditText eCt0 = mkInput(ctx, "🛡️ ct0 (CSRF Token)", cookieMap.containsKey("ct0") ? cookieMap.get("ct0") : "");
        final EditText eRawCookies = mkInput(ctx, "🍪 Full Cookie Header (name=val; name2=val2;)", hdr);
        eRawCookies.setMinLines(3);
        final EditText eNt = mkInput(ctx, "📝 নোট / 2FA ব্যাকআপ", curNote);

        Button bCopySel = new Button(ctx);
        bCopySel.setText("📋 সিলেক্ট করা ডাটা কপি করো (Multi-Select Copy)");
        bCopySel.setTextColor(Color.parseColor("#060B16")); bCopySel.setAllCaps(false); bCopySel.setTextSize(11.5f); bCopySel.setTypeface(null, Typeface.BOLD);
        bCopySel.setBackgroundResource(R.drawable.bg_btn_primary);
        bCopySel.setOnClickListener(v -> {
            String u = eU.getText().toString().trim(), pw = eP.getText().toString().trim();
            String tk = eT.getText().toString().trim(), c0 = eCt0.getText().toString().trim();
            String fc = eRawCookies.getText().toString().trim();
            if (cbJson.isChecked()) {
                try {
                    JSONObject j = new JSONObject().put("user", u).put("pass", pw).put("auth_token", tk).put("ct0", c0).put("cookies", fc);
                    copyClip(ctx, "Selected JSON", j.toString(2));
                } catch (Exception ignored) {}
                return;
            }
            if (cbU.isChecked() && cbP.isChecked() && cbT.isChecked() && !cbFull.isChecked() && !cbCt.isChecked()) {
                copyClip(ctx, "user:pass:authtoken", u + ":" + pw + ":" + tk);
                return;
            }
            StringBuilder sb = new StringBuilder();
            if (cbU.isChecked() && !u.isEmpty()) sb.append("user: ").append(u).append("\n");
            if (cbP.isChecked() && !pw.isEmpty()) sb.append("pass: ").append(pw).append("\n");
            if (cbT.isChecked() && !tk.isEmpty()) sb.append("auth_token=").append(tk).append(";\n");
            if (cbCt.isChecked() && !c0.isEmpty()) sb.append("ct0=").append(c0).append(";\n");
            if (cbFull.isChecked() && !fc.isEmpty()) sb.append(fc).append("\n");
            copyClip(ctx, "Selected Items", sb.toString().trim());
        });
        selBox.addView(bCopySel);
        lay.addView(selBox);

        LinearLayout qRow = new LinearLayout(ctx); qRow.setOrientation(LinearLayout.HORIZONTAL); qRow.setPadding(0, 0, 0, dp(ctx, 8));
        qRow.addView(miniBtn(ctx, "📋 User", v -> copyClip(ctx, "Username", eU.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Pass", v -> copyClip(ctx, "Password", eP.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Token", v -> copyClip(ctx, "auth_token", eT.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "⚡ Check Live", v -> {
            final String uCheck = eU.getText().toString().trim();
            final String tCheck = eT.getText().toString().trim();
            HapticEngine.play(ctx, HapticEngine.PATTERN_TAP);
            Toast.makeText(ctx, "🔍 Token থেকে @username ও লাইভ স্ট্যাটাস চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(tCheck, uCheck);
                try {
                    JSONObject upd = new JSONObject().put("x_status", res.status);
                    if (!res.username.isEmpty()) {
                        upd.put("x_user", res.username);
                        profile.put("x_user", res.username);
                        if (profile.optString("name", "").startsWith("X-PRO")) {
                            upd.put("name", "@" + res.username);
                            profile.put("name", "@" + res.username);
                        }
                    }
                    profile.put("x_status", res.status);
                    ProfileDatabase.updateProfileFields(ctx, pid, upd);
                } catch (Exception ignored) {}
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (!res.username.isEmpty()) eU.setText(res.username);
                    if ("LIVE".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(ctx, "✅ LIVE! @" + res.username + " একদম ফ্রেশ!", Toast.LENGTH_LONG).show();
                    } else if ("SUSPENDED".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_SUSPENDED);
                        Toast.makeText(ctx, "🚫 SUSPENDED / DEAD!" + (res.username.isEmpty() ? "" : (" (@" + res.username + ")")), Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ctx, "⚠️ চেক সম্পন্ন: " + res.status, Toast.LENGTH_SHORT).show();
                    }
                    if (onSavedAndReload != null) onSavedAndReload.run();
                });
            }).start();
        }));
        lay.addView(qRow);

        lay.addView(eSmart); lay.addView(eU); lay.addView(eP); lay.addView(eEm); lay.addView(eT); lay.addView(eCt0); lay.addView(eRawCookies); lay.addView(eNt);

        TextView tKeys = new TextView(ctx);
        tKeys.setText("🔍 সংরক্ষিত কুকি কী (" + cookieMap.size() + "টি): " + (cookieMap.isEmpty() ? "খালি" : String.join(", ", cookieMap.keySet())));
        tKeys.setTextColor(Color.parseColor("#94A3B8")); tKeys.setTextSize(10.5f); tKeys.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(tKeys);

        LinearLayout actRow = new LinearLayout(ctx); actRow.setOrientation(LinearLayout.HORIZONTAL);
        Button bSave = new Button(ctx);
        bSave.setText(inBrowserLive ? "💾 সেভ ও X রিলোড! 🚀" : "💾 সেভ ও অটো-চেক ✓");
        bSave.setTextColor(Color.parseColor("#060B16")); bSave.setAllCaps(false); bSave.setTextSize(12f); bSave.setTypeface(null, Typeface.BOLD);
        bSave.setBackgroundResource(R.drawable.bg_btn_primary);
        bSave.setLayoutParams(new LinearLayout.LayoutParams(0, dp(ctx, 40), 1f));
        bSave.setOnClickListener(v -> {
            try {
                String sm = eSmart.getText().toString().trim();
                if (!sm.isEmpty()) {
                    CredentialParser.applyToProfile(profile, CredentialParser.parseLine(sm));
                } else {
                    profile.put("x_user", eU.getText().toString().trim().replace("@", ""));
                    profile.put("x_pass", eP.getText().toString().trim());
                    profile.put("x_email", eEm.getText().toString().trim());
                    String tk = eT.getText().toString().trim();
                    String c0 = eCt0.getText().toString().trim();
                    String rawC = eRawCookies.getText().toString().trim();
                    if (!tk.isEmpty()) {
                        profile.put("auth_token", tk);
                        if (!rawC.contains("auth_token=")) {
                            rawC = "auth_token=" + tk + ";" + (c0.isEmpty() ? "" : (" ct0=" + c0 + ";")) + (rawC.isEmpty() ? "" : (" " + rawC));
                        }
                    }
                    profile.put("cookies_header", rawC.trim());
                }
                profile.put("note", eNt.getText().toString().trim());
                if ("SUSPENDED".equals(profile.optString("x_status"))) {
                    profile.put("x_status", "NEW");
                }
                CookieVault.clearVault(ctx, pid);
                ProfileDatabase.updateProfileFields(ctx, pid, profile);
                HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                dlg.dismiss();

                // Automatically resolve @username + LIVE/DEAD status from auth_token immediately!
                final String tokNow = profile.optString("auth_token", "").trim();
                final String usrNow = profile.optString("x_user", "").trim();
                if (!tokNow.isEmpty() || !usrNow.isEmpty()) {
                    new Thread(() -> {
                        AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(tokNow, usrNow);
                        try {
                            JSONObject upd = new JSONObject().put("x_status", res.status);
                            if (!res.username.isEmpty()) {
                                upd.put("x_user", res.username);
                                profile.put("x_user", res.username);
                                if (profile.optString("name", "").startsWith("X-PRO")) {
                                    upd.put("name", "@" + res.username);
                                    profile.put("name", "@" + res.username);
                                }
                            }
                            profile.put("x_status", res.status);
                            ProfileDatabase.updateProfileFields(ctx, pid, upd);
                        } catch (Exception ignored) {}
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (onSavedAndReload != null) onSavedAndReload.run();
                            if (!res.username.isEmpty()) {
                                Toast.makeText(ctx, "✅ @" + res.username + " (" + res.status + ") ডিটেক্ট হয়েছে ✓", Toast.LENGTH_LONG).show();
                            }
                        });
                    }).start();
                } else if (onSavedAndReload != null) {
                    onSavedAndReload.run();
                }
            } catch (Exception ignored) {}
        });

        Button bX = new Button(ctx); bX.setText("✕"); bX.setTextColor(Color.WHITE); bX.setBackgroundResource(R.drawable.bg_btn_danger);
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(dp(ctx, 44), dp(ctx, 40)); xlp.setMargins(dp(ctx, 6), 0, 0, 0); bX.setLayoutParams(xlp);
        bX.setOnClickListener(v -> dlg.dismiss());

        actRow.addView(bSave); actRow.addView(bX);
        lay.addView(actRow);

        sv.addView(lay);
        dlg.show();
    }

    private static CheckBox mkChk(Context c, String txt, boolean checked) {
        CheckBox cb = new CheckBox(c); cb.setText(txt); cb.setChecked(checked);
        cb.setTextColor(Color.WHITE); cb.setTextSize(11f);
        cb.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return cb;
    }

    private static EditText mkInput(Context c, String hint, String val) {
        EditText e = new EditText(c); e.setHint(hint); e.setText(val);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setTextSize(11.8f); e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 7)); e.setLayoutParams(lp); return e;
    }

    private static Button miniBtn(Context c, String txt, View.OnClickListener click) {
        Button b = new Button(c); b.setText(txt); b.setTextColor(Color.parseColor("#060B16")); b.setTextSize(10f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_gold); b.setPadding(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(c, 32), 1f); lp.setMargins(dp(c, 2), 0, dp(c, 2), 0); b.setLayoutParams(lp);
        b.setOnClickListener(click); return b;
    }
}

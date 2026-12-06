package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class BarakahHudEngine {
    private static final String[] RANKS = { "🌱 মুজাহিদ", "⚡ হ্যাসলার", "🎯 স্নাইপার", "💎 কমান্ডার", "👑 সুলতান", "🏆 চ্যাম্পিয়ন" };
    private static final long AUTO_REFRESH_MS = 15L * 60L * 1000L; // 15 minutes idle auto-refresh!
    private static JSONArray CACHED_QUOTES = null;
    private static final String[] FALLBACK_QUOTES = {
        "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — অলসতা ঝেড়ে ফেল, আজই গেম বদলাবে! 🚀",
        "🔥 যে আত্মীয়রা টাকার অভাবে অপমান করেছিল, তাদের জবাব ব্যাংক ব্যালেন্স দিয়ে দিবি! 👑💰",
        "💻 ৩ লাখ জমিয়ে নিজের পিসি কিনে হালাল বিজনেসে রাজত্ব গড়বি ইনশাআল্লাহ! 🏆⚡"
    };
    private static final String[] COMEBACK_QUOTES = {
        "🤲 বিছমিল্লাহ! ১টা আইডি ব্যান হইছে তো কী হইছে? +300% স্পিডে NEXT ID রেডি — ভাঙার টাইম নাই! 💪🔥",
        "⚡ আলহামদুলিল্লাহ! ব্যান মানেই তুই ময়দানে আছোস—+150 XP কামব্যাক বোনাস নিয়া পরের আইডিতে কুপা! 🚀",
        "🏆 নতুন IP + নতুন Chrome UA + নতুন সেশন রেডি—এবার আগের চেয়ে ৩ গুণ জোরে লড়! 💰",
        "🔥 তাওয়াক্কুল আলাল্লাহ! একটায় আটকালে ১০টা দিয়া নামবি—জয় তোরই ইনশাআল্লাহ! ⚡"
    };

    private static SharedPreferences sp(Context c) { return c.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE); }
    public static long getXp(Context c) { return sp(c).getLong("bh_xp", 0L); }
    public static int getCombo(Context c) { return sp(c).getInt("bh_combo", 0); }
    public static long getBdtEarned(Context c) { return sp(c).getLong("bh_bdt", 0L); }
    public static long getBdtGoal(Context c) { return sp(c).getLong("bh_bdt_goal", 1000000L); }
    public static int getComebacks(Context c) { return sp(c).getInt("bh_comebacks", 0); }
    public static int getActionsCount(Context c) { return sp(c).getInt("bh_actions", 0); }
    public static int getLevel(Context c) { return (int) (getXp(c) / 250L) + 1; }
    public static String getRankTitle(Context c) { int l = getLevel(c); return RANKS[Math.min(RANKS.length - 1, (l - 1) / 3)] + " (Lv." + l + ")"; }

    private static JSONArray loadAssetQuotes(Context c) {
        if (CACHED_QUOTES != null && CACHED_QUOTES.length() > 0) return CACHED_QUOTES;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("motivation_quotes_v3.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            CACHED_QUOTES = new JSONArray(sb.toString());
            return CACHED_QUOTES;
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    public static int getQuoteCount(Context c) {
        JSONArray a = loadAssetQuotes(c);
        return a.length() > 0 ? a.length() : FALLBACK_QUOTES.length;
    }

    // SMART QUOTE ENGINE: Stays fixed until user clicks "পড়েছি ✅" OR 15 mins idle! Each quote capped at max 3 views!
    public static String getCurrentOrIdleRefreshQuote(Context c) {
        SharedPreferences p = sp(c);
        int idx = p.getInt("bh_cur_q_idx", -1);
        long lastTs = p.getLong("bh_cur_q_ts", 0L);
        long now = System.currentTimeMillis();
        if (idx < 0 || (now - lastTs) >= AUTO_REFRESH_MS) {
            return advanceQuoteOnRead(c, false);
        }
        return getQuote(c, idx);
    }

    public static String advanceQuoteOnRead(Context c, boolean awardXp) {
        SharedPreferences p = sp(c);
        int total = Math.max(1, getQuoteCount(c));
        Random rng = new Random();
        int chosen = rng.nextInt(total);
        try {
            JSONObject seen = new JSONObject(p.getString("bh_q_seen", "{}"));
            // Pick a fresh quote that has been seen < 3 times!
            for (int tries = 0; tries < 40; tries++) {
                int cand = rng.nextInt(total);
                if (seen.optInt(String.valueOf(cand), 0) < 3) {
                    chosen = cand;
                    break;
                }
            }
            if (seen.length() > Math.max(50, total - 20)) {
                seen = new JSONObject(); // Reset cycle only after user read almost all 1,100+ quotes!
            }
            seen.put(String.valueOf(chosen), seen.optInt(String.valueOf(chosen), 0) + 1);
            p.edit()
             .putInt("bh_cur_q_idx", chosen)
             .putLong("bh_cur_q_ts", System.currentTimeMillis())
             .putString("bh_q_seen", seen.toString())
             .apply();
        } catch (Exception ignored) {
            p.edit().putInt("bh_cur_q_idx", chosen).putLong("bh_cur_q_ts", System.currentTimeMillis()).apply();
        }
        if (awardXp) awardAction(c, 10, "Motivation Read");
        return getQuote(c, chosen);
    }

    public static String getQuote(Context c, int idx) {
        try {
            String raw = sp(c).getString("bh_custom_quotes", "");
            if (!raw.isEmpty()) {
                JSONArray a = new JSONArray(raw);
                if (a.length() > 0) return a.getString(Math.abs(idx) % a.length());
            }
            JSONArray db = loadAssetQuotes(c);
            if (db.length() > 0) return db.getString(Math.abs(idx) % db.length());
        } catch (Exception ignored) {}
        return FALLBACK_QUOTES[Math.abs(idx) % FALLBACK_QUOTES.length];
    }

    public static String getRandomQuote(Context c) {
        return getQuote(c, new Random().nextInt(Math.max(1, getQuoteCount(c))));
    }

    public static String getQuotesMultiline(Context c) {
        try {
            String raw = sp(c).getString("bh_custom_quotes", "");
            if (!raw.isEmpty()) {
                JSONArray a = new JSONArray(raw); StringBuilder sb = new StringBuilder();
                for (int i = 0; i < a.length(); i++) { if (i > 0) sb.append("\n"); sb.append(a.getString(i)); }
                return sb.toString();
            }
            JSONArray db = loadAssetQuotes(c);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(db.length(), 40); i++) { if (i > 0) sb.append("\n"); sb.append(db.getString(i)); }
            return sb.toString();
        } catch (Exception ignored) {}
        return FALLBACK_QUOTES[0];
    }

    public static void saveCustomQuotes(Context c, String multiLine) {
        JSONArray a = new JSONArray();
        for (String line : multiLine.split("\n")) if (!line.trim().isEmpty()) a.put(line.trim());
        sp(c).edit().putString("bh_custom_quotes", a.toString()).apply();
    }

    public static String awardAction(Context c, int baseXp, String actionName) {
        SharedPreferences p = sp(c);
        int combo = p.getInt("bh_combo", 0) + 1;
        int mult = Math.min(5, 1 + (combo / 3));
        long gained = (long) baseXp * mult;
        p.edit().putLong("bh_xp", p.getLong("bh_xp", 0L) + gained).putInt("bh_combo", combo).putInt("bh_actions", p.getInt("bh_actions", 0) + 1).apply();
        return "⚡ " + actionName + " | +" + gained + " XP (" + mult + "x COMBO 🔥)";
    }

    public static String triggerBanComeback(Context c) {
        SharedPreferences p = sp(c);
        int cb = p.getInt("bh_comebacks", 0) + 1;
        p.edit().putInt("bh_comebacks", cb).putLong("bh_xp", p.getLong("bh_xp", 0L) + 150L).apply();
        return COMEBACK_QUOTES[cb % COMEBACK_QUOTES.length];
    }

    public static void addBdtIncome(Context c, long amount, String note) {
        SharedPreferences p = sp(c);
        p.edit().putLong("bh_bdt", p.getLong("bh_bdt", 0L) + amount).putLong("bh_xp", p.getLong("bh_xp", 0L) + Math.max(50L, amount / 20L)).apply();
        try {
            JSONArray hist = new JSONArray(p.getString("bh_income_log", "[]"));
            JSONArray next = new JSONArray();
            next.put(new JSONObject().put("amt", amount).put("note", note == null ? "Sale" : note).put("time", ProfileStore.bdTime()));
            for (int i = 0; i < Math.min(hist.length(), 49); i++) next.put(hist.get(i));
            p.edit().putString("bh_income_log", next.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static void addBdtIncome(Context c, long amount) { addBdtIncome(c, amount, "Sale"); }

    public static String getIncomeHistoryText(Context c) {
        try {
            JSONArray a = new JSONArray(sp(c).getString("bh_income_log", "[]"));
            if (a.length() == 0) return "এখনো কোনো ইনকাম লগ করা হয়নি — প্রথম সেল লগ কর ভাই! 🚀";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                sb.append("💰 ৳").append(o.optLong("amt")).append(" • ").append(o.optString("note")).append(" (").append(o.optString("time")).append(")\n");
            }
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    public static void setBdtGoal(Context c, long goal) { sp(c).edit().putLong("bh_bdt_goal", Math.max(10000L, goal)).apply(); }
}

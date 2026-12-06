package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class BarakahHudEngine {
    private static final String[] RANKS = { "🌱 মুজাহিদ", "⚡ হ্যাসলার", "🎯 স্নাইপার", "💎 কমান্ডার", "👑 সুলতান", "🏆 চ্যাম্পিয়ন" };
    private static final String[] DEFAULT_QUOTES = {
        "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — অলসতা ঝেড়ে ফেল, লক্ষ্য ৳১০,০০,০০০+! 🚀",
        "🔥 রিজিকের মালিক আল্লাহ! তুই মেহনত কর, নিজের পিসি কিনে হালাল বিজনেসে ইতিহাস গড়বি ইনশাআল্লাহ! 💪",
        "⚡ অপমানের জবাব মুখে না—কাজ, ধৈর্য আর ব্যাংক ব্যালেন্স দিয়ে দিবি! একটা ভাইরাল হিটই যথেষ্ট! 💰",
        "🏆 দুর্বলরা অজুহাত খোঁজে, আর তুই ২টা অ্যান্ড্রয়েড ফোন দিয়েই রাজত্ব গড়বি ইনশাআল্লাহ! 🎯",
        "🚀 তাওয়াক্কুল আলাল্লাহ! পারফেকশন বাদ দে—ফাস্ট অ্যাকশন, ফাস্ট ইনকাম! ⚡"
    };
    private static final String[] COMEBACK_QUOTES = {
        "🤲 বিছমিল্লাহ! ১টা আইডি ব্যান হইছে তো কী হইছে? +300% স্পিডে NEXT ID রেডি — ভাঙার টাইম নাই! 💪🔥",
        "⚡ আলহামদুলিল্লাহ! ব্যান মানেই তুই ময়দানে আছোস—+150 XP কামব্যাক বোনাস নিয়া পরের আইডিতে কুপা! 🚀",
        "🏆 নতুন IP + নতুন Chrome UA + নতুন সেশন রেডি—এবার আগের চেয়ে ৩ গুণ জোরে লড়! 💰",
        "🔥 তাওয়াক্কুল আলাল্লাহ! একটায় আটকালে ১০টা দিয়া নামবি—আগামীকালের জয় তোরই ইনশাআল্লাহ! ⚡"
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

    public static String getQuote(Context c, int idx) {
        try {
            String raw = sp(c).getString("bh_custom_quotes", "");
            if (!raw.isEmpty()) { JSONArray a = new JSONArray(raw); if (a.length() > 0) return a.getString(Math.abs(idx) % a.length()); }
        } catch (Exception ignored) {}
        return DEFAULT_QUOTES[Math.abs(idx) % DEFAULT_QUOTES.length];
    }

    public static String getQuotesMultiline(Context c) {
        try {
            String raw = sp(c).getString("bh_custom_quotes", "");
            if (!raw.isEmpty()) {
                JSONArray a = new JSONArray(raw); StringBuilder sb = new StringBuilder();
                for (int i = 0; i < a.length(); i++) { if (i > 0) sb.append("\n"); sb.append(a.getString(i)); }
                return sb.toString();
            }
        } catch (Exception ignored) {}
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < DEFAULT_QUOTES.length; i++) { if (i > 0) sb.append("\n"); sb.append(DEFAULT_QUOTES[i]); }
        return sb.toString();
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

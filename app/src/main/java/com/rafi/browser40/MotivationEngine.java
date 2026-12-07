package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class MotivationEngine {
    private static final long IDLE_REFRESH_MS = 15L * 60L * 1000L; // 15 min idle auto-refresh
    private static JSONArray CACHED = null;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static JSONArray loadQuotes(Context c) {
        if (CACHED != null && CACHED.length() > 0) return CACHED;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("motivation_quotes_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            CACHED = new JSONArray(sb.toString());
            return CACHED;
        } catch (Exception e) { return new JSONArray(); }
    }

    public static int getTotalCount(Context c) { return Math.max(1, loadQuotes(c).length()); }
    public static long getXp(Context c) { return sp(c).getLong("m_xp", 0L); }
    public static long getBdtEarned(Context c) { return sp(c).getLong("m_bdt", 0L); }
    public static long getBdtGoal(Context c) { return sp(c).getLong("m_goal", 100000L); }
    public static void addBdt(Context c, long amt) { sp(c).edit().putLong("m_bdt", getBdtEarned(c) + amt).putLong("m_xp", getXp(c) + 50L).apply(); }
    public static void setGoal(Context c, long g) { sp(c).edit().putLong("m_goal", Math.max(10000L, g)).apply(); }

    public static String getCurrentOrIdleQuote(Context c) {
        SharedPreferences p = sp(c);
        int idx = p.getInt("m_cur_idx", -1);
        long ts = p.getLong("m_cur_ts", 0L);
        if (idx < 0 || (System.currentTimeMillis() - ts) >= IDLE_REFRESH_MS) {
            return advanceQuoteOnRead(c, false);
        }
        return getByIndex(c, idx);
    }

    public static String advanceQuoteOnRead(Context c, boolean giveXp) {
        SharedPreferences p = sp(c);
        int total = getTotalCount(c);
        Random r = new Random();
        int chosen = r.nextInt(total);
        try {
            JSONObject seen = new JSONObject(p.getString("m_seen_map", "{}"));
            for (int tries = 0; tries < 50; tries++) {
                int cand = r.nextInt(total);
                if (seen.optInt(String.valueOf(cand), 0) < 3) { chosen = cand; break; }
            }
            if (seen.length() > Math.max(100, total - 30)) seen = new JSONObject();
            seen.put(String.valueOf(chosen), seen.optInt(String.valueOf(chosen), 0) + 1);
            SharedPreferences.Editor ed = p.edit()
                .putInt("m_cur_idx", chosen)
                .putLong("m_cur_ts", System.currentTimeMillis())
                .putString("m_seen_map", seen.toString());
            if (giveXp) ed.putLong("m_xp", p.getLong("m_xp", 0L) + 15L);
            ed.apply();
        } catch (Exception ignored) {
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).apply();
        }
        return getByIndex(c, chosen);
    }

    private static String getByIndex(Context c, int idx) {
        JSONArray a = loadQuotes(c);
        if (a.length() > 0) return a.optString(Math.abs(idx) % a.length(), "🤲 বিছমিল্লাহ! কাজে নামো! 🚀");
        return "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — আজই গেম বদলাবে! 🚀";
    }
}

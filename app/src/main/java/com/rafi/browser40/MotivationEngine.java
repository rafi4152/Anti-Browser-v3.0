package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class MotivationEngine {
    private static final long IDLE_REFRESH_MS = 15L * 60L * 1000L;
    private static JSONObject SEEDS = null;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static JSONObject loadSeeds(Context c) {
        if (SEEDS != null) return SEEDS;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("motivation_seeds_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            SEEDS = new JSONObject(sb.toString());
            return SEEDS;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static int getTotalCount(Context c) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            return o.length() * m.length() * e.length(); // 36 * 30 * 10 = 10,800 unique quotes!
        }
        return 10000;
    }

    public static String getByIndex(Context c, int idx) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            int safe = Math.abs(idx);
            int oi = (safe / (m.length() * e.length())) % o.length();
            int mi = (safe / e.length()) % m.length();
            int ei = safe % e.length();
            return o.optString(oi) + " " + m.optString(mi) + " " + e.optString(ei);
        }
        return "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — আজই গেম বদলাবে! 🚀🔥";
    }

    public static long getBdtEarned(Context c) { return sp(c).getLong("m_bdt", 0L); }
    public static long getBdtGoal(Context c) { return sp(c).getLong("m_goal", 100000L); }
    public static void addBdt(Context c, long amt) {
        sp(c).edit().putLong("m_bdt", getBdtEarned(c) + amt).apply();
        DailyPointsEngine.award(c, 50, "Sale Logged");
    }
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

    public static String advanceQuoteOnRead(Context c, boolean givePoints) {
        SharedPreferences p = sp(c);
        int total = Math.max(1, getTotalCount(c));
        Random r = new Random();
        int chosen = r.nextInt(total);
        try {
            JSONObject seen = new JSONObject(p.getString("m_seen_map", "{}"));
            for (int tries = 0; tries < 50; tries++) {
                int cand = r.nextInt(total);
                if (seen.optInt(String.valueOf(cand), 0) < 3) { chosen = cand; break; }
            }
            if (seen.length() > 4000) seen = new JSONObject();
            seen.put(String.valueOf(chosen), seen.optInt(String.valueOf(chosen), 0) + 1);
            p.edit()
                .putInt("m_cur_idx", chosen)
                .putLong("m_cur_ts", System.currentTimeMillis())
                .putString("m_seen_map", seen.toString())
                .apply();
        } catch (Exception ignored) {
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).apply();
        }
        if (givePoints) DailyPointsEngine.award(c, 10, "Motivation Read");
        return getByIndex(c, chosen);
    }
}

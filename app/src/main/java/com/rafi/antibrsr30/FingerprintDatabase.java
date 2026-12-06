package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class FingerprintDatabase {
    private static JSONObject cachedDb = null;

    // 100% Genuine Latest 2025-2026 Stable Chrome Mobile & Desktop Releases (Zero outdated Chrome!)
    private static final String[] LATEST_CHROME_BUILDS = {
        "134.0.6998.135", "134.0.6998.166", "135.0.7049.79", "135.0.7049.111",
        "136.0.7103.60",  "136.0.7103.125", "137.0.7151.40", "137.0.7151.89",
        "138.0.7204.35",  "138.0.7204.63"
    };
    private static final String[] REAL_ANDROID_VERS = { "13", "14", "15" };

    public static JSONObject loadDb(Context ctx) {
        if (cachedDb != null) return cachedDb;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(ctx.getAssets().open("offline_fingerprints_db.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            cachedDb = new JSONObject(sb.toString());
            return cachedDb;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static JSONObject pickDeviceForProfile(Context ctx, String profileId, int presetIndex) {
        JSONObject db = loadDb(ctx);
        JSONArray devs = db.optJSONArray("devices");
        if (devs == null || devs.length() == 0) {
            JSONObject fb = new JSONObject();
            try {
                fb.put("name", "Samsung Galaxy S24");
                fb.put("vendor", "Qualcomm");
                fb.put("renderer", "Adreno (TM) 750");
                fb.put("cores", 8);
                fb.put("ram", 8);
                fb.put("w", 412);
                fb.put("h", 915);
                fb.put("dpr", 2.625);
                fb.put("ua", pickRandomMobileUA(ctx));
            } catch (Exception ignored) {}
            return fb;
        }
        int idx = presetIndex >= 0 ? (presetIndex % devs.length()) : (Math.abs((profileId == null ? "b30" : profileId).hashCode()) % devs.length());
        JSONObject d = devs.optJSONObject(idx);
        return d != null ? d : devs.optJSONObject(0);
    }

    // Generates 100% Authentic Latest Chrome Mobile UA (Android 13-15 + Chrome 134-138 + Real Device or Modern Reduced "K" Token)
    public static String pickRandomMobileUA(Context ctx) {
        Random r = new Random();
        String chrome = LATEST_CHROME_BUILDS[r.nextInt(LATEST_CHROME_BUILDS.length)];
        String andVer = REAL_ANDROID_VERS[r.nextInt(REAL_ANDROID_VERS.length)];
        // 60% Modern Chrome Reduced UA ("Android 10; K" / "Android 14; K" — standard on Chrome 134-138!), 40% Real Flagship Model from DB
        if (r.nextInt(10) < 6) {
            return "Mozilla/5.0 (Linux; Android " + andVer + "; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Mobile Safari/537.36";
        }
        JSONArray devs = loadDb(ctx).optJSONArray("devices");
        if (devs != null && devs.length() > 0) {
            JSONObject d = devs.optJSONObject(r.nextInt(devs.length()));
            String model = d != null ? d.optString("model", "K").trim() : "K";
            if (!model.isEmpty()) {
                return "Mozilla/5.0 (Linux; Android " + andVer + "; " + model + ") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Mobile Safari/537.36";
            }
        }
        return "Mozilla/5.0 (Linux; Android " + andVer + "; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Mobile Safari/537.36";
    }

    public static String pickRandomDesktopUA(Context ctx) {
        Random r = new Random();
        String chrome = LATEST_CHROME_BUILDS[r.nextInt(LATEST_CHROME_BUILDS.length)];
        return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Safari/537.36";
    }

    public static int getTotalVectorCount(Context ctx) {
        JSONArray devs = loadDb(ctx).optJSONArray("devices");
        int d = devs != null ? devs.length() : 150;
        return d * LATEST_CHROME_BUILDS.length * REAL_ANDROID_VERS.length;
    }

    public static String[] getDevicePresetNames(Context ctx) {
        JSONArray devs = loadDb(ctx).optJSONArray("devices");
        int len = devs != null ? devs.length() : 0;
        String[] out = new String[len + 1];
        out[0] = "🎲 Auto Deterministic (প্রোফাইল অনুযায়ী অটো)";
        for (int i = 0; i < len; i++) {
            JSONObject o = devs.optJSONObject(i);
            out[i + 1] = "📱 " + o.optString("name", "Device " + i) + " (" + o.optString("renderer", "GPU") + ")";
        }
        return out;
    }
}

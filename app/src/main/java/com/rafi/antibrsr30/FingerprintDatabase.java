package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class FingerprintDatabase {
    private static JSONObject cachedDb = null;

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
                fb.put("ua", ProfileStore.generateRandomChromeUA());
            } catch (Exception ignored) {}
            return fb;
        }
        int idx = presetIndex >= 0 ? (presetIndex % devs.length()) : (Math.abs((profileId == null ? "b30" : profileId).hashCode()) % devs.length());
        JSONObject d = devs.optJSONObject(idx);
        return d != null ? d : devs.optJSONObject(0);
    }

    public static String pickRandomMobileUA(Context ctx) {
        JSONObject db = loadDb(ctx);
        JSONArray uas = db.optJSONArray("mobile_uas");
        if (uas != null && uas.length() > 0) {
            return uas.optString(new Random().nextInt(uas.length()), ProfileStore.generateRandomChromeUA());
        }
        return ProfileStore.generateRandomChromeUA();
    }

    public static String pickRandomDesktopUA(Context ctx) {
        JSONObject db = loadDb(ctx);
        JSONArray uas = db.optJSONArray("desktop_uas");
        if (uas != null && uas.length() > 0) {
            return uas.optString(new Random().nextInt(uas.length()), "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/136.0.0.0 Safari/537.36");
        }
        return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/136.0.0.0 Safari/537.36";
    }

    public static String[] getDevicePresetNames(Context ctx) {
        JSONObject db = loadDb(ctx);
        JSONArray devs = db.optJSONArray("devices");
        if (devs == null || devs.length() == 0) return new String[]{"Auto (Seed-Locked)"};
        String[] out = new String[devs.length() + 1];
        out[0] = "🎲 Auto Seed-Locked Device";
        for (int i = 0; i < devs.length(); i++) {
            JSONObject d = devs.optJSONObject(i);
            out[i + 1] = d != null ? (d.optString("name") + " (" + d.optString("renderer") + ")") : ("Device #" + i);
        }
        return out;
    }

    public static int getTotalVectorCount(Context ctx) {
        JSONObject db = loadDb(ctx);
        int devs = db.optJSONArray("devices") != null ? db.optJSONArray("devices").length() : 0;
        int muas = db.optJSONArray("mobile_uas") != null ? db.optJSONArray("mobile_uas").length() : 0;
        int duas = db.optJSONArray("desktop_uas") != null ? db.optJSONArray("desktop_uas").length() : 0;
        int tzs = db.optJSONArray("timezones") != null ? db.optJSONArray("timezones").length() : 0;
        return devs + muas + duas + tzs;
    }
}

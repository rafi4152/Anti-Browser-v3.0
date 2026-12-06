package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Random;

public class GlobalBulkApplyEngine {

    public interface AllProfileMutator {
        void mutate(JSONObject profile, int index) throws Exception;
    }

    public static int applyToAllProfiles(Context ctx, String opLabel, AllProfileMutator mutator) {
        ProfileStore.saveUndoSnapshot(ctx);
        JSONArray all = ProfileStore.loadProfiles(ctx);
        int count = 0;
        for (int i = 0; i < all.length(); i++) {
            try {
                JSONObject p = all.getJSONObject(i);
                mutator.mutate(p, i);
                all.put(i, p);
                count++;
            } catch (Exception ignored) {}
        }
        ProfileStore.saveProfiles(ctx, all);
        ProfileStore.logBug(ctx, "GLOBAL_APPLY", opLabel + " -> " + count + " profiles");
        return count;
    }

    public static int applyZoomToAll(Context ctx, int zoomPct) {
        int z = Math.max(50, Math.min(130, zoomPct));
        ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).edit().putInt("dev_zoom_pct", z).apply();
        return applyToAllProfiles(ctx, "Global Zoom " + z + "%", (p, i) -> p.put("zoom_pct", z));
    }

    public static int applyStartUrlToAll(Context ctx, String url) {
        String u = (url == null || url.trim().isEmpty()) ? "https://x.com/" : url.trim();
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
        final String clean = u;
        ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).edit().putString("dev_default_start_url", clean).apply();
        return applyToAllProfiles(ctx, "Global Start URL", (p, i) -> p.put("start_url", clean));
    }

    public static int applyStealthModeToAll(Context ctx, boolean fullMask) {
        ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).edit().putBoolean("stealth_full_mask", fullMask).apply();
        return applyToAllProfiles(ctx, "Global Stealth " + (fullMask ? "FULL" : "X-SAFE"), (p, i) -> p.put("stealth_override", fullMask));
    }

    public static int applyDockToAll(Context ctx, boolean dockOn) {
        return applyToAllProfiles(ctx, "Global Dock " + dockOn, (p, i) -> p.put("dock_on", dockOn));
    }

    public static int applyDesktopModeToAll(Context ctx, boolean desktop) {
        return applyToAllProfiles(ctx, "Global Desktop " + desktop, (p, i) -> p.put("desktop", desktop));
    }

    public static int rotateRealFingerprintsForAll(Context ctx) {
        final Random r = new Random();
        return applyToAllProfiles(ctx, "Global Real Device FP Rotate", (p, i) -> {
            int preset = r.nextInt(150);
            JSONObject dev = FingerprintDatabase.pickDeviceForProfile(ctx, p.optString("id"), preset);
            p.put("fp_preset", preset);
            p.put("ua", dev.optString("ua", FingerprintDatabase.pickRandomMobileUA(ctx)));
        });
    }

    public static int clearAllProxiesDirectVpn(Context ctx) {
        return applyToAllProfiles(ctx, "Global Direct VPN Mode", (p, i) -> p.put("proxy", ""));
    }
}

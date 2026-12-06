package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ActiveSessionRegistry {
    private static final LinkedHashMap<String, JSONObject> RUNNING = new LinkedHashMap<>();

    public static int getMaxOpenLimit(Context ctx) {
        return Math.max(1, Math.min(20, ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).getInt("max_open_profiles", 10)));
    }

    public static void setMaxOpenLimit(Context ctx, int limit) {
        ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).edit().putInt("max_open_profiles", Math.max(1, Math.min(20, limit))).apply();
    }

    public static synchronized boolean isRunning(String pid) {
        return pid != null && RUNNING.containsKey(pid);
    }

    public static synchronized int count() {
        return RUNNING.size();
    }

    public static synchronized boolean markOpened(Context ctx, JSONObject profile) {
        if (profile == null) return false;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return false;
        int max = getMaxOpenLimit(ctx);
        if (!RUNNING.containsKey(pid) && RUNNING.size() >= max) {
            return false;
        }
        String now = ProfileStore.bdTime();
        try {
            profile.put("last_opened", now);
            ProfileStore.updateProfileById(ctx, pid, "last_opened", now, null);
        } catch (Exception ignored) {}
        RUNNING.put(pid, profile);
        return true;
    }

    public static synchronized void markStopped(Context ctx, String pid) {
        if (pid == null) return;
        if (DevConfigStore.isAutoSnapshot(ctx)) {
            CookieVaultEngine.snapshotProfileCookies(ctx, pid);
        }
        RUNNING.remove(pid);
    }

    public static synchronized void stopAll(Context ctx) {
        for (String pid : new ArrayList<>(RUNNING.keySet())) {
            if (DevConfigStore.isAutoSnapshot(ctx)) CookieVaultEngine.snapshotProfileCookies(ctx, pid);
        }
        RUNNING.clear();
    }

    public static synchronized List<JSONObject> getRunningList() {
        return new ArrayList<>(RUNNING.values());
    }
}

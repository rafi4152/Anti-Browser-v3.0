package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ActiveSessionRegistry {
    private static final LinkedHashMap<String, JSONObject> RUNNING = new LinkedHashMap<>();
    private static final Map<String, Integer> PID_TO_SLOT = new HashMap<>();
    private static final Map<Integer, String> SLOT_TO_PID = new HashMap<>();

    public static int getMaxOpenLimit(Context ctx) {
        return Math.max(1, Math.min(10, ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).getInt("max_open_profiles", 10)));
    }

    public static void setMaxOpenLimit(Context ctx, int limit) {
        ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).edit().putInt("max_open_profiles", Math.max(1, Math.min(10, limit))).apply();
    }

    public static synchronized boolean isRunning(String pid) {
        return pid != null && RUNNING.containsKey(pid);
    }

    public static synchronized int count() {
        return RUNNING.size();
    }

    public static synchronized int getSlotForProfile(String pid) {
        Integer s = PID_TO_SLOT.get(pid);
        return s != null ? s : -1;
    }

    public static Class<?> getActivityClassForSlot(int slot) {
        switch (slot) {
            case 1: return BrowserSlot1Activity.class;
            case 2: return BrowserSlot2Activity.class;
            case 3: return BrowserSlot3Activity.class;
            case 4: return BrowserSlot4Activity.class;
            case 5: return BrowserSlot5Activity.class;
            case 6: return BrowserSlot6Activity.class;
            case 7: return BrowserSlot7Activity.class;
            case 8: return BrowserSlot8Activity.class;
            case 9: return BrowserSlot9Activity.class;
            case 10: return BrowserSlot10Activity.class;
            default: return BrowserSlot1Activity.class;
        }
    }

    public static synchronized int allocateOrGetSlot(Context ctx, JSONObject profile) {
        if (profile == null) return -1;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return -1;

        if (PID_TO_SLOT.containsKey(pid)) {
            int existing = PID_TO_SLOT.get(pid);
            RUNNING.put(pid, profile);
            return existing;
        }

        int max = getMaxOpenLimit(ctx);
        if (RUNNING.size() >= max) return -1;

        int chosen = -1;
        for (int s = 1; s <= max; s++) {
            if (!SLOT_TO_PID.containsKey(s)) { chosen = s; break; }
        }
        if (chosen < 0) return -1;

        String now = ProfileStore.bdTime();
        try {
            profile.put("last_opened", now);
            ProfileStore.updateProfileById(ctx, pid, "last_opened", now, null);
        } catch (Exception ignored) {}

        PID_TO_SLOT.put(pid, chosen);
        SLOT_TO_PID.put(chosen, pid);
        RUNNING.put(pid, profile);
        return chosen;
    }

    public static synchronized boolean markOpened(Context ctx, JSONObject profile) {
        return allocateOrGetSlot(ctx, profile) > 0;
    }

    public static synchronized int markStoppedAndGetSlot(Context ctx, String pid) {
        if (pid == null) return -1;
        RUNNING.remove(pid);
        Integer s = PID_TO_SLOT.remove(pid);
        if (s != null) { SLOT_TO_PID.remove(s); return s; }
        return -1;
    }

    public static synchronized void markStopped(Context ctx, String pid) {
        markStoppedAndGetSlot(ctx, pid);
    }

    public static synchronized void stopAll(Context ctx) {
        RUNNING.clear();
        PID_TO_SLOT.clear();
        SLOT_TO_PID.clear();
    }

    public static synchronized List<JSONObject> getRunningList() {
        return new ArrayList<>(RUNNING.values());
    }
}

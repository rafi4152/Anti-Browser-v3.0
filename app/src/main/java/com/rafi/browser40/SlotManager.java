package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SlotManager {
    private static final LinkedHashMap<String, JSONObject> RUNNING = new LinkedHashMap<>();
    private static final Map<String, Integer> PID_SLOT = new HashMap<>();
    private static final Map<Integer, String> SLOT_PID = new HashMap<>();

    public static synchronized boolean isRunning(String pid) { return pid != null && RUNNING.containsKey(pid); }
    public static synchronized int count() { return RUNNING.size(); }

    public static Class<?> getSlotClass(int slot) {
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

    public static synchronized int allocateSlot(Context c, JSONObject profile) {
        if (profile == null) return -1;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return -1;
        if (PID_SLOT.containsKey(pid)) {
            RUNNING.put(pid, profile);
            return PID_SLOT.get(pid);
        }
        if (RUNNING.size() >= 10) return -1;
        int chosen = -1;
        for (int s = 1; s <= 10; s++) {
            if (!SLOT_PID.containsKey(s)) { chosen = s; break; }
        }
        if (chosen < 1) return -1;
        String now = ProfileDatabase.bdTime();
        try {
            profile.put("last_opened", now);
            ProfileDatabase.updateProfileField(c, pid, "last_opened", now);
        } catch (Exception ignored) {}
        PID_SLOT.put(pid, chosen);
        SLOT_PID.put(chosen, pid);
        RUNNING.put(pid, profile);
        return chosen;
    }

    public static synchronized int stopAndGetSlot(String pid) {
        if (pid == null) return -1;
        RUNNING.remove(pid);
        Integer s = PID_SLOT.remove(pid);
        if (s != null) { SLOT_PID.remove(s); return s; }
        return -1;
    }

    public static synchronized void stopAll() {
        RUNNING.clear(); PID_SLOT.clear(); SLOT_PID.clear();
    }

    public static synchronized List<JSONObject> getRunningList() {
        return new ArrayList<>(RUNNING.values());
    }
}

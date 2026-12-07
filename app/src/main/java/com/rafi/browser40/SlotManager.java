package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SlotManager {

    private static File stateFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "slots_state.json");
    }

    private static synchronized JSONObject loadMap(Context c) {
        try {
            File f = stateFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) { return new JSONObject(); }
    }

    private static synchronized void saveMap(Context c, JSONObject obj) {
        try {
            File f = stateFile(c);
            File tmp = new File(f.getParentFile(), "slots_state.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(obj.toString().getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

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

    public static synchronized boolean isRunning(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return false;
        return loadMap(c).has(pid);
    }

    public static synchronized int count(Context c) { return loadMap(c).length(); }

    public static synchronized int allocateSlot(Context c, JSONObject profile) {
        if (profile == null) return -1;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        if (map.has(pid)) return map.optInt(pid, 1);

        boolean[] used = new boolean[11];
        Iterator<String> it = map.keys();
        while (it.hasNext()) {
            int s = map.optInt(it.next(), -1);
            if (s >= 1 && s <= 10) used[s] = true;
        }
        int freeSlot = -1;
        for (int s = 1; s <= 10; s++) {
            if (!used[s]) { freeSlot = s; break; }
        }
        if (freeSlot < 1) return -1;

        try {
            map.put(pid, freeSlot);
            saveMap(c, map);
            String now = ProfileDatabase.bdTime();
            profile.put("last_opened", now);
            ProfileDatabase.updateProfileField(c, pid, "last_opened", now);
        } catch (Exception ignored) {}
        return freeSlot;
    }

    public static synchronized int stopAndGetSlot(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        int s = map.optInt(pid, -1);
        if (s > 0) { map.remove(pid); saveMap(c, map); }
        return s;
    }

    public static synchronized void stopAll(Context c) { saveMap(c, new JSONObject()); }

    public static synchronized List<String> getRunningPids(Context c) {
        List<String> out = new ArrayList<>();
        JSONObject map = loadMap(c);
        Iterator<String> it = map.keys();
        while (it.hasNext()) out.add(it.next());
        return out;
    }
}

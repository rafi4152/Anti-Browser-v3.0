package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class ConfigStore {
    private static synchronized File cfgFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "config_v2.json");
    }

    private static synchronized JSONObject load(Context c) {
        try {
            File f = cfgFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static synchronized void save(Context c, JSONObject o) {
        try {
            File f = cfgFile(c);
            File tmp = new File(f.getParentFile(), "config_v2.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(o.toString(2).getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    public static boolean getBool(Context c, String k, boolean def) { return load(c).optBoolean(k, def); }
    public static void setBool(Context c, String k, boolean v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static int getInt(Context c, String k, int def) { return load(c).optInt(k, def); }
    public static void setInt(Context c, String k, int v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static long getLong(Context c, String k, long def) { return load(c).optLong(k, def); }
    public static void setLong(Context c, String k, long v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static double getDouble(Context c, String k, double def) { return load(c).optDouble(k, def); }
    public static void setDouble(Context c, String k, double v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static String getStr(Context c, String k, String def) { return load(c).optString(k, def); }
    public static void setStr(Context c, String k, String v) {
        try { JSONObject o = load(c); o.put(k, v == null ? "" : v); save(c, o); } catch (Exception ignored) {}
    }

    public static boolean isMultiViewEnabled(Context c) { return getBool(c, "global_multiview", false); }
    public static void setMultiViewEnabled(Context c, boolean on) { setBool(c, "global_multiview", on); }

    public static boolean isFullMasking(Context c) { return getBool(c, "stealth_full_mask", false); }
    public static void setFullMasking(Context c, boolean on) { setBool(c, "stealth_full_mask", on); }

    public static boolean isWebRtcBlock(Context c) { return getBool(c, "stealth_webrtc_block", true); }
    public static void setWebRtcBlock(Context c, boolean on) { setBool(c, "stealth_webrtc_block", on); }

    public static boolean isAutoUserCheckEnabled(Context c) { return getBool(c, "auto_user_check", true); }
    public static void setAutoUserCheckEnabled(Context c, boolean on) { setBool(c, "auto_user_check", on); }

    // +8% larger crisp default viewport (93% instead of 85%)
    public static int getDefaultZoom(Context c) { return getInt(c, "global_zoom", 93); }
    public static void setDefaultZoom(Context c, int z) { setInt(c, "global_zoom", Math.max(60, Math.min(135, z))); }

    public static String getDefaultStartUrl(Context c) { return getStr(c, "global_start_url", "https://x.com/home"); }
    public static void setDefaultStartUrl(Context c, String u) { setStr(c, "global_start_url", (u == null || u.trim().isEmpty()) ? "https://x.com/home" : u.trim()); }

    public static float getOrbOpacity(Context c) { return (float) getDouble(c, "orb_opacity", 0.55); }
    public static void setOrbOpacity(Context c, float a) { setDouble(c, "orb_opacity", Math.max(0.25, Math.min(1.0, a))); }

    public static float getOrbXRatio(Context c) { return (float) getDouble(c, "orb_x_ratio", 0.98); }
    public static float getOrbYRatio(Context c) { return (float) getDouble(c, "orb_y_ratio", 0.26); }
    public static void saveOrbPosRatio(Context c, float xr, float yr) {
        try {
            JSONObject o = load(c);
            o.put("orb_x_ratio", Math.max(0.0, Math.min(1.0, xr)));
            o.put("orb_y_ratio", Math.max(0.08, Math.min(0.88, yr)));
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static float getDimmerAlpha(Context c) { return (float) getDouble(c, "screen_dimmer", 0.0); }
    public static void setDimmerAlpha(Context c, float a) { setDouble(c, "screen_dimmer", Math.max(0.0, Math.min(0.75, a))); }

    public static boolean isBounceAnim(Context c) { return getBool(c, "ui_bounce", true); }
    public static void setBounceAnim(Context c, boolean on) { setBool(c, "ui_bounce", on); }

    public static boolean isUseCromiteCustomTabs(Context c) { return getBool(c, "use_cromite_tabs", false); }
    public static void setUseCromiteCustomTabs(Context c, boolean on) { setBool(c, "use_cromite_tabs", on); }

    // Optional DJ / RGB Corner Lighting (default false so zero battery/FPS overhead unless toggled ON)
    public static boolean isDjLightingEnabled(Context c) { return getBool(c, "opt_dj_lighting", false); }
    public static void setDjLightingEnabled(Context c, boolean on) { setBool(c, "opt_dj_lighting", on); }

    // Multi-pattern Haptic Vibration (default ON)
    public static boolean isHapticEnabled(Context c) { return getBool(c, "haptic_enabled", true); }
    public static void setHapticEnabled(Context c, boolean on) { setBool(c, "haptic_enabled", on); }

    // 30-Minute Auto-Morphing Chameleon Theme & Font Engine (default ON!)
    public static boolean isAutoMorph30Min(Context c) { return getBool(c, "auto_morph_30m", true); }
    public static void setAutoMorph30Min(Context c, boolean on) { setBool(c, "auto_morph_30m", on); }

    public static int getThemeIndex(Context c) { return getInt(c, "theme_idx", 0); }
    public static void setThemeIndex(Context c, int idx) { setInt(c, "theme_idx", Math.max(0, idx % 10)); }

    public static int getFontIndex(Context c) { return getInt(c, "font_idx", 0); }
    public static void setFontIndex(Context c, int idx) { setInt(c, "font_idx", Math.max(0, idx % 6)); }

    public static long getLastMorphMs(Context c) { return getLong(c, "last_morph_ms", 0L); }
    public static void setLastMorphMs(Context c, long ms) { setLong(c, "last_morph_ms", ms); }

    // Exact Return Scroll + Highlight state (cross-process atomic!)
    public static void setLastReturnedProfile(Context c, String pid, String action) {
        try {
            JSONObject o = load(c);
            o.put("last_returned_pid", pid == null ? "" : pid);
            o.put("last_returned_action", action == null ? "MINIMIZED" : action);
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static String[] consumeLastReturnedProfile(Context c) {
        try {
            JSONObject o = load(c);
            String pid = o.optString("last_returned_pid", "");
            String act = o.optString("last_returned_action", "MINIMIZED");
            if (!pid.isEmpty()) {
                o.remove("last_returned_pid");
                o.remove("last_returned_action");
                save(c, o);
            }
            return new String[]{pid, act};
        } catch (Exception e) {
            return new String[]{"", ""};
        }
    }
}

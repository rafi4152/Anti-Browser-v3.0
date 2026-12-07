package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;

public class ConfigStore {
    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    public static boolean isMultiViewEnabled(Context c) { return sp(c).getBoolean("global_multiview", false); }
    public static void setMultiViewEnabled(Context c, boolean on) { sp(c).edit().putBoolean("global_multiview", on).apply(); }

    public static boolean isFullMasking(Context c) { return sp(c).getBoolean("stealth_full_mask", false); }
    public static void setFullMasking(Context c, boolean on) { sp(c).edit().putBoolean("stealth_full_mask", on).apply(); }

    public static boolean isWebRtcBlock(Context c) { return sp(c).getBoolean("stealth_webrtc_block", true); }
    public static void setWebRtcBlock(Context c, boolean on) { sp(c).edit().putBoolean("stealth_webrtc_block", on).apply(); }

    public static boolean isAutoUserCheckEnabled(Context c) { return sp(c).getBoolean("auto_user_check", true); }
    public static void setAutoUserCheckEnabled(Context c, boolean on) { sp(c).edit().putBoolean("auto_user_check", on).apply(); }

    public static int getDefaultZoom(Context c) { return sp(c).getInt("global_zoom", 85); }
    public static void setDefaultZoom(Context c, int z) { sp(c).edit().putInt("global_zoom", Math.max(50, Math.min(130, z))).apply(); }

    public static String getDefaultStartUrl(Context c) { return sp(c).getString("global_start_url", "https://x.com/home"); }
    public static void setDefaultStartUrl(Context c, String u) { sp(c).edit().putString("global_start_url", u == null || u.trim().isEmpty() ? "https://x.com/home" : u.trim()).apply(); }

    public static float getOrbOpacity(Context c) { return sp(c).getFloat("orb_opacity", 0.55f); }
    public static void setOrbOpacity(Context c, float a) { sp(c).edit().putFloat("orb_opacity", Math.max(0.25f, Math.min(1.0f, a))).apply(); }

    public static float getOrbXRatio(Context c) { return sp(c).getFloat("orb_x_ratio", 0.98f); }
    public static float getOrbYRatio(Context c) { return sp(c).getFloat("orb_y_ratio", 0.26f); }
    public static void saveOrbPosRatio(Context c, float xr, float yr) {
        sp(c).edit().putFloat("orb_x_ratio", Math.max(0f, Math.min(1f, xr))).putFloat("orb_y_ratio", Math.max(0.08f, Math.min(0.88f, yr))).apply();
    }

    public static float getDimmerAlpha(Context c) { return sp(c).getFloat("screen_dimmer", 0.0f); }
    public static void setDimmerAlpha(Context c, float a) { sp(c).edit().putFloat("screen_dimmer", Math.max(0.0f, Math.min(0.75f, a))).apply(); }

    public static boolean isBounceAnim(Context c) { return sp(c).getBoolean("ui_bounce", true); }
    public static void setBounceAnim(Context c, boolean on) { sp(c).edit().putBoolean("ui_bounce", on).apply(); }

    public static boolean isUseCromiteCustomTabs(Context c) { return sp(c).getBoolean("use_cromite_tabs", false); }
    public static void setUseCromiteCustomTabs(Context c, boolean on) { sp(c).edit().putBoolean("use_cromite_tabs", on).apply(); }

    public static void setLastReturnedPid(Context c, String pid) { sp(c).edit().putString("last_returned_pid", pid == null ? "" : pid).apply(); }
    public static String consumeLastReturnedPid(Context c) {
        String pid = sp(c).getString("last_returned_pid", "");
        if (!pid.isEmpty()) sp(c).edit().remove("last_returned_pid").apply();
        return pid;
    }
}

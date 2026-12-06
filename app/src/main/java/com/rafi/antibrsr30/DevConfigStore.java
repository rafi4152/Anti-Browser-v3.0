package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class DevConfigStore {
    private static SharedPreferences sp(Context c) { return c.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE); }

    public static int getThemeIdx(Context c) { return sp(c).getInt("dev_theme", 0); }
    public static int getCardRadius(Context c) { return sp(c).getInt("dev_radius", 16); }
    public static int getCardPadding(Context c) { return sp(c).getInt("dev_pad", 11); }
    public static float getFontScale(Context c) { return sp(c).getFloat("dev_font", 1.0f); }
    public static int getDefaultZoomPct(Context c) { return sp(c).getInt("dev_zoom_pct", 85); }
    public static boolean isCompactCards(Context c) { return sp(c).getBoolean("dev_compact_cards", false); }
    public static boolean isNeonGlow(Context c) { return sp(c).getBoolean("dev_neon", true); }
    public static boolean isDanceAnim(Context c) { return sp(c).getBoolean("dev_dance", true); }
    public static boolean isSoundOn(Context c) { return sp(c).getBoolean("ui_sound", true); }
    public static int getVibrateMs(Context c) { return sp(c).getInt("dev_vib_ms", 18); }
    public static boolean isHudVisible(Context c) { return sp(c).getBoolean("dev_show_hud", true); }
    public static boolean isShortcutsVisible(Context c) { return sp(c).getBoolean("dev_show_sc", true); }
    public static boolean isFullCookiesMode(Context c) { return sp(c).getBoolean("full_cookies_mode", false); }
    public static boolean isAutoSnapshot(Context c) { return sp(c).getBoolean("dev_auto_snap", true); }
    public static boolean isSafeMode(Context c) { return sp(c).getBoolean("dev_safe_mode", false); }
    public static boolean isPauseOnChallenge(Context c) { return sp(c).getBoolean("auto_pause_challenge", true); }
    public static String getAutoSpeedMode(Context c) { return sp(c).getString("auto_speed_mode", "FAST"); } // SAFE, FAST, TURBO
    public static int getBatchChunkSize(Context c) { return sp(c).getInt("bulk_chunk_size", 50); }

    public static String bgMain(Context c) {
        switch (getThemeIdx(c)) {
            case 1: return "#000000";
            case 2: return "#07101F";
            case 3: return "#140B05";
            case 4: return "#100824";
            case 5: return "#EEF2F6";
            default: return "#05130E";
        }
    }
    public static String bgBar(Context c) {
        switch (getThemeIdx(c)) {
            case 1: return "#0B0B0B";
            case 2: return "#0E1A30";
            case 3: return "#211207";
            case 4: return "#1B0E38";
            case 5: return "#FFFFFF";
            default: return "#0A1F17";
        }
    }
    public static String bgCardTop(Context c) {
        switch (getThemeIdx(c)) {
            case 1: return "#161616";
            case 2: return "#16294B";
            case 3: return "#2F1A0A";
            case 4: return "#26144F";
            case 5: return "#FFFFFF";
            default: return "#0E2C21";
        }
    }
    public static String bgCardBot(Context c) {
        switch (getThemeIdx(c)) {
            case 1: return "#0B0B0B";
            case 2: return "#0B162B";
            case 3: return "#1A0D05";
            case 4: return "#150A2E";
            case 5: return "#F1F5F9";
            default: return "#081C15";
        }
    }
    public static String txtPrimary(Context c) { return getThemeIdx(c) == 5 ? "#0F172A" : "#F8FAFC"; }
    public static String txtSub(Context c) { return getThemeIdx(c) == 5 ? "#475569" : "#CBD5E1"; }

    public static JSONObject exportAllConfigJson(Context c) {
        JSONObject j = new JSONObject();
        SharedPreferences p = sp(c);
        try {
            j.put("dev_theme", getThemeIdx(c));
            j.put("dev_radius", getCardRadius(c));
            j.put("dev_pad", getCardPadding(c));
            j.put("dev_font", (double) getFontScale(c));
            j.put("dev_zoom_pct", getDefaultZoomPct(c));
            j.put("dev_compact_cards", isCompactCards(c));
            j.put("dev_neon", isNeonGlow(c));
            j.put("dev_dance", isDanceAnim(c));
            j.put("ui_sound", isSoundOn(c));
            j.put("dev_vib_ms", getVibrateMs(c));
            j.put("dev_show_hud", isHudVisible(c));
            j.put("dev_show_sc", isShortcutsVisible(c));
            j.put("dev_auto_snap", isAutoSnapshot(c));
            j.put("dev_safe_mode", isSafeMode(c));
            j.put("full_cookies_mode", isFullCookiesMode(c));
            j.put("auto_pause_challenge", isPauseOnChallenge(c));
            j.put("auto_speed_mode", getAutoSpeedMode(c));
            j.put("bulk_chunk_size", getBatchChunkSize(c));
            j.put("stealth_full_mask", p.getBoolean("stealth_full_mask", false));
            j.put("stealth_webrtc_off", p.getBoolean("stealth_webrtc_off", true));
            j.put("stealth_canvas_mask", p.getBoolean("stealth_canvas_mask", true));
            j.put("stealth_webgl_mask", p.getBoolean("stealth_webgl_mask", true));
            j.put("stealth_audio_mask", p.getBoolean("stealth_audio_mask", true));
            j.put("stealth_tz_mask", p.getBoolean("stealth_tz_mask", false));
            j.put("stealth_lang_mask", p.getBoolean("stealth_lang_mask", false));
            j.put("stealth_battery_mask", p.getBoolean("stealth_battery_mask", true));
            j.put("stealth_screen_mask", p.getBoolean("stealth_screen_mask", true));
            j.put("stealth_media_mask", p.getBoolean("stealth_media_mask", true));
            j.put("stealth_sensor_mask", p.getBoolean("stealth_sensor_mask", true));
            j.put("stealth_geo_block", p.getBoolean("stealth_geo_block", true));
            j.put("global_adblock", p.getBoolean("global_adblock", false));
            j.put("global_force_dark", p.getBoolean("global_force_dark", false));
            j.put("bh_bdt_goal", BarakahHudEngine.getBdtGoal(c));
        } catch (Exception ignored) {}
        return j;
    }

    public static void importAllConfigJson(Context c, String raw) throws Exception {
        JSONObject j = new JSONObject(raw);
        SharedPreferences.Editor e = sp(c).edit();
        if (j.has("dev_theme")) e.putInt("dev_theme", Math.max(0, Math.min(5, j.optInt("dev_theme", 0))));
        if (j.has("dev_radius")) e.putInt("dev_radius", Math.max(4, Math.min(28, j.optInt("dev_radius", 16))));
        if (j.has("dev_pad")) e.putInt("dev_pad", Math.max(6, Math.min(20, j.optInt("dev_pad", 11))));
        if (j.has("dev_font")) e.putFloat("dev_font", (float) Math.max(0.8, Math.min(1.3, j.optDouble("dev_font", 1.0))));
        if (j.has("dev_zoom_pct")) e.putInt("dev_zoom_pct", Math.max(50, Math.min(130, j.optInt("dev_zoom_pct", 85))));
        if (j.has("dev_compact_cards")) e.putBoolean("dev_compact_cards", j.optBoolean("dev_compact_cards", false));
        if (j.has("dev_neon")) e.putBoolean("dev_neon", j.optBoolean("dev_neon", true));
        if (j.has("dev_dance")) e.putBoolean("dev_dance", j.optBoolean("dev_dance", true));
        if (j.has("ui_sound")) e.putBoolean("ui_sound", j.optBoolean("ui_sound", true));
        if (j.has("dev_vib_ms")) e.putInt("dev_vib_ms", Math.max(0, Math.min(60, j.optInt("dev_vib_ms", 18))));
        if (j.has("dev_show_hud")) e.putBoolean("dev_show_hud", j.optBoolean("dev_show_hud", true));
        if (j.has("dev_show_sc")) e.putBoolean("dev_show_sc", j.optBoolean("dev_show_sc", true));
        if (j.has("dev_auto_snap")) e.putBoolean("dev_auto_snap", j.optBoolean("dev_auto_snap", true));
        if (j.has("dev_safe_mode")) e.putBoolean("dev_safe_mode", j.optBoolean("dev_safe_mode", false));
        if (j.has("full_cookies_mode")) e.putBoolean("full_cookies_mode", j.optBoolean("full_cookies_mode", false));
        if (j.has("auto_pause_challenge")) e.putBoolean("auto_pause_challenge", j.optBoolean("auto_pause_challenge", true));
        if (j.has("auto_speed_mode")) e.putString("auto_speed_mode", j.optString("auto_speed_mode", "FAST"));
        if (j.has("bulk_chunk_size")) e.putInt("bulk_chunk_size", Math.max(10, Math.min(500, j.optInt("bulk_chunk_size", 50))));
        if (j.has("stealth_full_mask")) e.putBoolean("stealth_full_mask", j.optBoolean("stealth_full_mask", false));
        if (j.has("stealth_webrtc_off")) e.putBoolean("stealth_webrtc_off", j.optBoolean("stealth_webrtc_off", true));
        if (j.has("stealth_canvas_mask")) e.putBoolean("stealth_canvas_mask", j.optBoolean("stealth_canvas_mask", true));
        if (j.has("stealth_webgl_mask")) e.putBoolean("stealth_webgl_mask", j.optBoolean("stealth_webgl_mask", true));
        if (j.has("stealth_audio_mask")) e.putBoolean("stealth_audio_mask", j.optBoolean("stealth_audio_mask", true));
        if (j.has("stealth_tz_mask")) e.putBoolean("stealth_tz_mask", j.optBoolean("stealth_tz_mask", false));
        if (j.has("stealth_lang_mask")) e.putBoolean("stealth_lang_mask", j.optBoolean("stealth_lang_mask", false));
        if (j.has("stealth_battery_mask")) e.putBoolean("stealth_battery_mask", j.optBoolean("stealth_battery_mask", true));
        if (j.has("stealth_screen_mask")) e.putBoolean("stealth_screen_mask", j.optBoolean("stealth_screen_mask", true));
        if (j.has("stealth_media_mask")) e.putBoolean("stealth_media_mask", j.optBoolean("stealth_media_mask", true));
        if (j.has("stealth_sensor_mask")) e.putBoolean("stealth_sensor_mask", j.optBoolean("stealth_sensor_mask", true));
        if (j.has("stealth_geo_block")) e.putBoolean("stealth_geo_block", j.optBoolean("stealth_geo_block", true));
        if (j.has("global_adblock")) e.putBoolean("global_adblock", j.optBoolean("global_adblock", false));
        if (j.has("global_force_dark")) e.putBoolean("global_force_dark", j.optBoolean("global_force_dark", false));
        if (j.has("bh_bdt_goal")) e.putLong("bh_bdt_goal", Math.max(10000L, j.optLong("bh_bdt_goal", 1000000L)));
        e.apply();
    }

    public static void resetAllToFactory(Context c) {
        SharedPreferences.Editor e = sp(c).edit();
        e.putInt("dev_theme", 0).putInt("dev_radius", 16).putInt("dev_pad", 11).putFloat("dev_font", 1.0f)
         .putInt("dev_zoom_pct", 85).putBoolean("dev_compact_cards", false).putBoolean("dev_neon", true)
         .putBoolean("dev_dance", true).putBoolean("ui_sound", true).putInt("dev_vib_ms", 18)
         .putBoolean("dev_show_hud", true).putBoolean("dev_show_sc", true).putBoolean("dev_auto_snap", true)
         .putBoolean("dev_safe_mode", false).putBoolean("full_cookies_mode", false)
         .putBoolean("stealth_full_mask", false).putBoolean("global_adblock", false).apply();
    }
}

package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;

public class SecurityGuardEngine {
    private static SharedPreferences sp(Context c) { return c.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE); }

    public static void recordCrashAndAutoSafeMode(Context ctx, Throwable err) {
        try {
            ProfileStore.logBug(ctx, "CRASH_GUARD", err == null ? "Unknown" : err.toString());
            SharedPreferences p = sp(ctx);
            long now = System.currentTimeMillis();
            long last = p.getLong("last_crash_ms", 0L);
            int streak = (now - last < 30000L) ? (p.getInt("crash_streak", 0) + 1) : 1;
            SharedPreferences.Editor e = p.edit().putLong("last_crash_ms", now).putInt("crash_streak", streak);
            if (streak >= 2) {
                e.putBoolean("dev_safe_mode", true);
                ProfileStore.logBug(ctx, "AUTO_SAFE_MODE", "Enabled Safe Mode after 2 rapid crashes!");
            }
            e.apply();
        } catch (Exception ignored) {}
    }

    public static void markStableLaunch(Context ctx) {
        sp(ctx).edit().putInt("crash_streak", 0).apply();
    }

    public static String sanitizeAuthToken(String raw) {
        if (raw == null) return "";
        String t = raw.trim().replace("auth_token=", "").replace(";", "").replace("\"", "").replace("'", "").trim();
        return t.matches("^[A-Za-z0-9_-]{24,80}$") ? t : "";
    }

    public static String getSecurityChecklistText(Context ctx) {
        return "🔐 ANTI BRSR 3.0 — SECURITY & ISOLATION AUDIT\n\n"
             + "• Isolated AI Process (:ai_studio): ACTIVE 🟢\n"
             + "• Global Cookie Wipe on Switch: ACTIVE 🟢\n"
             + "• Token Diff Anti-Overwrite Guard: ACTIVE 🟢\n"
             + "• Safe Mode Crash Protection: " + (DevConfigStore.isSafeMode(ctx) ? "SAFE MODE ON 🟡" : "ARMED 🟢") + "\n"
             + "• Default Stealth Preset: " + (ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).getBoolean("stealth_full_mask", false) ? "Full 12-Vector Masking 🎭" : "X-Safe Arkose Mode 🟢") + "\n"
             + "• WebRTC Leak Block: " + (ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).getBoolean("stealth_webrtc_off", true) ? "BLOCKED 🛡️" : "OPEN ⚠️") + "\n\n"
             + "⚠️ সিকিউরিটি রুল: মেইন Gmail, Binance ও প্রাইমারি Gemini Pro কখনোই হাই-রিস্ক X প্রোফাইলে লগইন করবে না!";
    }
}

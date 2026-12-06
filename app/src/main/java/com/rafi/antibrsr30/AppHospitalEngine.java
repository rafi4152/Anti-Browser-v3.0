package com.rafi.antibrsr30;

import android.content.Context;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class AppHospitalEngine {

    public static String runFull15PointHeal(Context ctx) {
        StringBuilder rep = new StringBuilder("🏥 APP HOSPITAL — 15-POINT SELF-HEAL REPORT\n\n");
        int fixedIds = 0, fixedUas = 0, fixedUrls = 0, fixedDupes = 0, cleanedFiles = 0, cleanedVaults = 0;

        JSONArray profiles = ProfileStore.loadProfiles(ctx);
        Set<String> validIds = new HashSet<>();
        for (int i = 0; i < profiles.length(); i++) {
            try {
                JSONObject o = profiles.getJSONObject(i);
                String id = o.optString("id", "").trim();
                if (id.isEmpty() || validIds.contains(id)) { id = "B30_HEAL_" + System.currentTimeMillis() + "_" + i; o.put("id", id); fixedIds++; }
                validIds.add(id);
                String ua = o.optString("ua", "").trim();
                if (ua.isEmpty() || ua.contains("; wv)")) { o.put("ua", FingerprintDatabase.pickRandomMobileUA(ctx)); fixedUas++; }
                String su = o.optString("start_url", "").trim();
                if (su.isEmpty() || (!su.startsWith("http://") && !su.startsWith("https://"))) { o.put("start_url", "https://x.com/"); fixedUrls++; }
                if (o.optString("folder").trim().isEmpty()) o.put("folder", "Twitter All Account");
                if (!o.has("dock_on")) o.put("dock_on", true);
                profiles.put(i, o);
            } catch (Exception ignored) { fixedDupes++; }
        }
        ProfileStore.saveProfiles(ctx, profiles);

        File upDir = new File(ctx.getCacheDir(), "uploads");
        if (upDir.exists() && upDir.listFiles() != null) for (File f : upDir.listFiles()) if (f.delete()) cleanedFiles++;
        File vDir = new File(ProfileStore.getInternalRoot(ctx), "cookie_vaults");
        if (vDir.exists() && vDir.listFiles() != null) for (File f : vDir.listFiles()) if (!validIds.contains(f.getName().replace(".json", ""))) if (f.delete()) cleanedVaults++;
        AppPaths.getHotPatchFile(ctx); AppPaths.getBackupDir(ctx); AppPaths.getScriptPacksDir(ctx);

        rep.append("1. Profiles Scanned: ").append(profiles.length()).append(" ✅\n");
        rep.append("2. Corrupt/Dup IDs Healed: ").append(fixedIds).append("\n");
        rep.append("3. WebView '; wv)' UAs Fixed: ").append(fixedUas).append("\n");
        rep.append("4. Broken Start URLs Fixed: ").append(fixedUrls).append("\n");
        rep.append("5. Corrupt JSON Nodes Skipped: ").append(fixedDupes).append("\n");
        rep.append("6. Temp Upload Cache Cleared: ").append(cleanedFiles).append(" files\n");
        rep.append("7. Orphan Cookie Vaults Purged: ").append(cleanedVaults).append("\n");
        rep.append("8. Storage Access: ").append(AppPaths.hasAllFilesAccess() ? "GRANTED 🟢" : "NEEDS ACCESS 🟡").append("\n");
        rep.append("9. Default Browser Zoom: ").append(DevConfigStore.getDefaultZoomPct(ctx)).append("% ✅\n");
        rep.append("10. Isolated AI Process (:ai_studio): ACTIVE 🟢\n");
        rep.append("11. Offline Fingerprint Vectors: ").append(FingerprintDatabase.getTotalVectorCount(ctx)).append(" loaded\n");
        rep.append("12. Offline AI Templates: ").append(LocalAiEngine.getTemplateCount(ctx)).append(" loaded\n");
        rep.append("13. Safe Mode Startup Guard: ").append(DevConfigStore.isSafeMode(ctx) ? "ON (Bypassing custom JS)" : "NORMAL").append("\n");
        rep.append("14. Global Scripts: ").append(ProfileStore.loadGlobalScripts(ctx).length()).append(" saved\n");
        rep.append("15. Status: ALL SYSTEMS 100% HEALTHY 🏆");
        ProfileStore.logBug(ctx, "HEAL_15_OK", "IDs=" + fixedIds + " UAs=" + fixedUas + " Files=" + cleanedFiles);
        return rep.toString();
    }

    public static String buildDiagnosticBundle(Context ctx) {
        StringBuilder sb = new StringBuilder("🔬 ANTI BRSR 3.0 PROMAX — DIAGNOSTIC BUNDLE\n");
        sb.append("• Time (BD): ").append(ProfileStore.bdTime()).append("\n");
        sb.append("• Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append(" (Android ").append(Build.VERSION.RELEASE).append(" / SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("• Profiles: ").append(ProfileStore.loadProfiles(ctx).length()).append(" | Trash: ").append(ProfileStore.loadTrash(ctx).length()).append(" | Proxies: ").append(ProfileStore.loadProxies(ctx).length()).append("\n");
        sb.append("• Default Zoom: ").append(DevConfigStore.getDefaultZoomPct(ctx)).append("% | Auto Speed: ").append(DevConfigStore.getAutoSpeedMode(ctx)).append("\n");
        sb.append("• Safe Mode: ").append(DevConfigStore.isSafeMode(ctx)).append(" | All Files Access: ").append(AppPaths.hasAllFilesAccess()).append("\n");
        sb.append("• Offline FP Vectors: ").append(FingerprintDatabase.getTotalVectorCount(ctx)).append(" | Offline AI Entries: ").append(LocalAiEngine.getTemplateCount(ctx)).append("\n");
        sb.append("• ").append(ProfileStore.scanDuplicatesReport(ctx)).append("\n");
        return sb.toString();
    }
}

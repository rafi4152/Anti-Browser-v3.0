package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class AppPaths {
    public static final String DEFAULT_FOLDER = "/storage/emulated/0/\uD83D\uDFE2My-Anti-Browser\uD83D\uDFE2";

    public static boolean hasAllFilesAccess() {
        return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
    }

    public static File getWorkspaceDir(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
        String custom = sp.getString("path_workspace", DEFAULT_FOLDER).trim();
        File target = new File(custom.isEmpty() ? DEFAULT_FOLDER : custom);
        if (ensureWritable(target)) return target;
        File fb = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "AntiBrsr_3.0");
        if (ensureWritable(fb)) return fb;
        File internal = new File(ctx.getExternalFilesDir(null), "AntiBrsr_3.0");
        internal.mkdirs();
        return internal;
    }

    public static File getBackupDir(Context ctx) {
        File d = new File(getWorkspaceDir(ctx), "Backups_3.0");
        d.mkdirs();
        return d;
    }

    public static File getScriptPacksDir(Context ctx) {
        File d = new File(getWorkspaceDir(ctx), "ScriptPacks");
        d.mkdirs();
        return d;
    }

    public static String getDownloadSubDir(Context ctx) {
        return ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE).getString("path_download_sub", "AntiBSR_Downloads");
    }

    public static File getHotPatchFile(Context ctx) {
        File f = new File(getWorkspaceDir(ctx), "hotpatch_v3.js");
        if (!f.exists()) {
            writeFileSafe(f, "// ⚡ Anti Brsr 3.0 ProMax — Instant Hot-Patch (hotpatch_v3.js)\ntry {\n  // Custom instant JS runs on every page load\n} catch(e) {}\n");
        }
        return f;
    }

    public static File getBugReportFile(Context ctx) {
        File f = new File(getWorkspaceDir(ctx), "app_hospital_v3.txt");
        if (f.getParentFile() != null) f.getParentFile().mkdirs();
        return f;
    }

    public static String readFileSafe(File f) {
        try {
            if (f == null || !f.exists() || f.length() > 500000) return "";
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l).append("\n");
            br.close();
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    public static void writeFileSafe(File f, String content) {
        try {
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            FileOutputStream fos = new FileOutputStream(f);
            fos.write((content == null ? "" : content).getBytes("UTF-8"));
            fos.close();
        } catch (Exception ignored) {}
    }

    public static String readHotPatchCode(Context ctx) {
        if (DevConfigStore.isSafeMode(ctx)) return "";
        return readFileSafe(getHotPatchFile(ctx));
    }

    private static boolean ensureWritable(File dir) {
        try {
            if (!dir.exists()) dir.mkdirs();
            if (!dir.exists() || !dir.isDirectory()) return false;
            File t = new File(dir, ".wt");
            FileOutputStream f = new FileOutputStream(t);
            f.write(1);
            f.close();
            t.delete();
            return true;
        } catch (Exception e) { return false; }
    }
}

package com.rafi.browser40;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.os.Build;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

public class CleanDownloader {
    private static final String CH_ID = "browser40_dl_ch";
    public static final String MAIN_DIR = "/storage/emulated/0/\u26A1Browser-4.0-Downloads\u26A1";

    private static File resolveDir() {
        try {
            File f = new File(MAIN_DIR);
            if (!f.exists()) f.mkdirs();
            if (f.exists() && f.canWrite()) return f;
        } catch (Exception ignored) {}
        File fb = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "\u26A1Browser-4.0-Downloads\u26A1");
        if (!fb.exists()) fb.mkdirs();
        return fb;
    }

    private static void notifyUser(Context c, int id, String title, String msg, boolean ongoing) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CH_ID, "Browser 4.0 Downloads", NotificationManager.IMPORTANCE_HIGH));
            Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(c, CH_ID) : new Notification.Builder(c);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
             .setContentTitle(title).setContentText(msg).setOngoing(ongoing).setAutoCancel(!ongoing);
            nm.notify(id, b.build());
        } catch (Throwable ignored) {}
    }

    public static String startCleanDownload(final Context c, final String urlStr, final String mime, final String ua) {
        if (urlStr == null || !urlStr.startsWith("http")) return "⚠️ ভুল ডাউনলোড লিংক!";
        String low = urlStr.toLowerCase();
        final boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
        final boolean isImg = !isMp4 && (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com"));
        String fn = URLUtil.guessFileName(urlStr, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
        if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "Clean_MP4_" + System.currentTimeMillis() + ".mp4";
        if (isImg && !fn.toLowerCase().endsWith(".jpg") && !fn.toLowerCase().endsWith(".png")) fn = "Clean_HD_" + System.currentTimeMillis() + ".jpg";
        final String safeName = fn.replaceAll("[^a-zA-Z0-9._-]", "_");
        final int nid = (int) (System.currentTimeMillis() % 100000);

        notifyUser(c, nid, "📥 ডাউনলোড হচ্ছে (Browser 4.0)", safeName, true);
        DailyPointsEngine.award(c, 10, "Clean Media Download");

        new Thread(() -> {
            try {
                File dir = resolveDir();
                File out = new File(dir, safeName);
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(15000); conn.setReadTimeout(35000);
                String ck = CookieManager.getInstance().getCookie(urlStr);
                if (ck != null && !ck.isEmpty()) conn.setRequestProperty("Cookie", ck);
                if (ua != null && !ua.isEmpty()) conn.setRequestProperty("User-Agent", ua);

                InputStream is = new BufferedInputStream(conn.getInputStream(), 65536);
                if (isImg) {
                    Bitmap bmp = BitmapFactory.decodeStream(is); is.close();
                    if (bmp != null) {
                        FileOutputStream fos = new FileOutputStream(out);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                        fos.flush(); fos.close(); bmp.recycle();
                    } else { notifyUser(c, nid, "❌ ডাউনলোড ব্যর্থ", safeName, false); return; }
                } else {
                    FileOutputStream fos = new FileOutputStream(out);
                    byte[] buf = new byte[65536]; int n;
                    while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                    is.close();
                    if (isMp4) {
                        byte[] atom = new byte[16];
                        atom[3] = 16; atom[4] = 'f'; atom[5] = 'r'; atom[6] = 'e'; atom[7] = 'e';
                        byte[] rnd = new byte[8]; new Random().nextBytes(rnd);
                        System.arraycopy(rnd, 0, atom, 8, 8);
                        fos.write(atom);
                    }
                    fos.flush(); fos.close();
                }
                MediaScannerConnection.scanFile(c, new String[]{ out.getAbsolutePath() }, null, null);
                notifyUser(c, nid, "✅ ক্লিন ডাউনলোড সম্পন্ন", dir.getName() + "/" + safeName, false);
            } catch (Exception e) {
                notifyUser(c, nid, "❌ ডাউনলোড এরর", e.getMessage() == null ? "Failed" : e.getMessage(), false);
            }
        }).start();
        return "📥 ⚡Browser-4.0-Downloads⚡ ফোল্ডারে সেভ হচ্ছে: " + safeName;
    }
}

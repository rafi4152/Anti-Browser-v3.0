package com.rafi.antibrsr30;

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
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MediaDownloadEngine {

    private static final String CH_ID = "antibrsr30_dl_ch";
    public static final String MAIN_DL_FOLDER = "/storage/emulated/0/\u26A1Anti-Brsr-3.0-Downloads\u26A1";

    public static boolean isPlayableDirectMedia(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        String low = rawUrl.toLowerCase();
        if (low.contains(".m4s") || low.contains(".m3u8") || low.contains(".ts") || low.contains(".mpd")
                || low.contains("init.mp4") || low.contains("mp4a") || low.contains("byterange") || low.contains("segment")) {
            return false;
        }
        if (low.contains(".mp4") || low.contains(".webm") || low.contains(".mov")) {
            if (low.contains("video.twimg.com")) {
                return low.contains("/vid/") || low.contains("tweet_video") || low.contains("amplify_video") || low.contains("ext_tw_video");
            }
            return true;
        }
        return false;
    }

    public static List<String> extractTweetMp4Native(String tweetUrlOrId) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (tweetUrlOrId == null || tweetUrlOrId.trim().isEmpty()) return new ArrayList<>();
        String tid = "";
        Matcher mId = Pattern.compile("(\\d{15,22})").matcher(tweetUrlOrId);
        if (mId.find()) tid = mId.group(1);
        if (tid.isEmpty()) return new ArrayList<>();
        try {
            JSONObject j = new JSONObject(AllInOneTools.httpGet("https://api.fxtwitter.com/status/" + tid, 6000));
            JSONObject tw = j.optJSONObject("tweet");
            JSONObject med = tw != null ? tw.optJSONObject("media") : null;
            JSONArray vids = med != null ? med.optJSONArray("videos") : null;
            if (vids != null) {
                for (int i = 0; i < vids.length(); i++) {
                    JSONObject v = vids.optJSONObject(i);
                    String u = v != null ? v.optString("url", "") : "";
                    if (isPlayableDirectMedia(u)) out.add(u);
                }
            }
        } catch (Exception ignored) {}
        return new ArrayList<>(out);
    }

    private static File resolveDownloadDir(Context ctx) {
        try {
            File mainDir = new File(MAIN_DL_FOLDER);
            if (!mainDir.exists()) mainDir.mkdirs();
            if (mainDir.exists() && mainDir.canWrite()) return mainDir;
        } catch (Exception ignored) {}
        File fb = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "\u26A1Anti-Brsr-3.0-Downloads\u26A1");
        if (!fb.exists()) fb.mkdirs();
        return fb;
    }

    private static void postNotif(Context ctx, int id, String title, String msg, boolean ongoing) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CH_ID, "Anti Brsr 3.0 Downloads", NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(ctx, CH_ID) : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
             .setContentTitle(title)
             .setContentText(msg)
             .setOngoing(ongoing)
             .setAutoCancel(!ongoing);
            nm.notify(id, b.build());
        } catch (Throwable ignored) {}
    }

    // INSTANT DOWNLOAD + STATUS-BAR NOTIFICATION + MAIN STORAGE 3.0 FOLDER + EXIF/HASH CLEAN!
    public static String enqueueDownload(final Context ctx, final String urlStr, final String mime, final String ua) {
        if (urlStr == null || !urlStr.startsWith("http")) return "⚠️ ভুল লিংক!";
        String low = urlStr.toLowerCase();
        final boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
        final boolean isImg = !isMp4 && (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com"));
        String fn = URLUtil.guessFileName(urlStr, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
        if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "Clean_MP4_" + System.currentTimeMillis() + ".mp4";
        if (isImg && !fn.toLowerCase().endsWith(".jpg") && !fn.toLowerCase().endsWith(".png")) fn = "Clean_HD_" + System.currentTimeMillis() + ".jpg";
        final String safeName = fn.replaceAll("[^a-zA-Z0-9._-]", "_");
        final int notifId = (int) (System.currentTimeMillis() % 100000);

        postNotif(ctx, notifId, "📥 ডাউনলোড হচ্ছে (Anti Brsr 3.0)", safeName, true);

        new Thread(() -> {
            try {
                File outDir = resolveDownloadDir(ctx);
                File outFile = new File(outDir, safeName);

                HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(35000);
                String ck = CookieManager.getInstance().getCookie(urlStr);
                if (ck != null && !ck.isEmpty()) c.setRequestProperty("Cookie", ck);
                if (ua != null && !ua.isEmpty()) c.setRequestProperty("User-Agent", ua);

                InputStream is = new BufferedInputStream(c.getInputStream(), 16384);
                if (isImg) {
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    is.close();
                    if (bmp != null) {
                        FileOutputStream fos = new FileOutputStream(outFile);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                        fos.flush(); fos.close();
                        bmp.recycle();
                    } else {
                        postNotif(ctx, notifId, "❌ ডাউনলোড ব্যর্থ", safeName, false);
                        return;
                    }
                } else {
                    FileOutputStream fos = new FileOutputStream(outFile);
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                    is.close();
                    if (isMp4) {
                        byte[] freeAtom = new byte[16];
                        freeAtom[0] = 0; freeAtom[1] = 0; freeAtom[2] = 0; freeAtom[3] = 16;
                        freeAtom[4] = 'f'; freeAtom[5] = 'r'; freeAtom[6] = 'e'; freeAtom[7] = 'e';
                        byte[] rnd = new byte[8];
                        new Random().nextBytes(rnd);
                        System.arraycopy(rnd, 0, freeAtom, 8, 8);
                        fos.write(freeAtom);
                    }
                    fos.flush(); fos.close();
                }

                MediaScannerConnection.scanFile(ctx, new String[]{ outFile.getAbsolutePath() }, null, null);
                logDownloadHistory(ctx, safeName + " (Clean)", urlStr);
                postNotif(ctx, notifId, "✅ ডাউনলোড সম্পন্ন (ক্লিন)", outDir.getName() + "/" + safeName, false);
            } catch (Exception e) {
                ProfileStore.logBug(ctx, "DL_CLEAN_ERR", e.toString());
                postNotif(ctx, notifId, "❌ ডাউনলোড এরর", e.getMessage() == null ? "Failed" : e.getMessage(), false);
            }
        }).start();

        return "📥 ⚡Anti-Brsr-3.0-Downloads⚡ ফোল্ডারে সেভ হচ্ছে: " + safeName;
    }

    public static void logDownloadHistory(Context ctx, String fileName, String url) {
        try {
            File f = new File(ProfileStore.getInternalRoot(ctx), "downloads_history.json");
            JSONArray old = ProfileStore.loadArray(f), next = new JSONArray();
            next.put(new JSONObject().put("name", fileName).put("url", url).put("time", ProfileStore.bdTimeShort()));
            for (int i = 0; i < Math.min(old.length(), 79); i++) next.put(old.get(i));
            ProfileStore.saveArray(f, next);
        } catch (Exception ignored) {}
    }

    public static JSONArray loadDownloadHistory(Context ctx) {
        return ProfileStore.loadArray(new File(ProfileStore.getInternalRoot(ctx), "downloads_history.json"));
    }

    public static String formatMediaPack(List<String> urls, boolean asJson) {
        if (urls == null || urls.isEmpty()) return "";
        if (asJson) {
            JSONArray a = new JSONArray();
            for (String u : urls) a.put(u);
            try { return a.toString(2); } catch (Exception e) { return a.toString(); }
        }
        StringBuilder sb = new StringBuilder();
        for (String u : urls) sb.append(u).append("\n");
        return sb.toString().trim();
    }
}

package com.rafi.antibrsr30;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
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

    // INSTANT DOWNLOAD + METADATA/EXIF STRIP (Images) + ZERO-LAG UNIQUE HASH FREE-ATOM (MP4s)!
    public static String enqueueDownload(final Context ctx, final String urlStr, final String mime, final String ua) {
        if (urlStr == null || !urlStr.startsWith("http")) return "⚠️ ভুল লিংক!";
        String low = urlStr.toLowerCase();
        final boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
        final boolean isImg = !isMp4 && (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com"));
        String fn = URLUtil.guessFileName(urlStr, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
        if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "Clean_MP4_" + System.currentTimeMillis() + ".mp4";
        if (isImg && !fn.toLowerCase().endsWith(".jpg") && !fn.toLowerCase().endsWith(".png")) fn = "Clean_HD_" + System.currentTimeMillis() + ".jpg";
        final String safeName = fn.replaceAll("[^a-zA-Z0-9._-]", "_");

        new Thread(() -> {
            try {
                File dlRoot = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File outDir = new File(dlRoot, AppPaths.getDownloadSubDir(ctx));
                if (!outDir.exists()) outDir.mkdirs();
                File outFile = new File(outDir, safeName);

                HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(35000);
                String ck = CookieManager.getInstance().getCookie(urlStr);
                if (ck != null && !ck.isEmpty()) c.setRequestProperty("Cookie", ck);
                if (ua != null && !ua.isEmpty()) c.setRequestProperty("User-Agent", ua);

                InputStream is = new BufferedInputStream(c.getInputStream(), 65536);
                if (isImg) {
                    // INSTANT EXIF/METADATA WIPE: Decode pixels cleanly & re-encode fresh JPEG (0 EXIF, brand-new hash!)
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    is.close();
                    if (bmp != null) {
                        FileOutputStream fos = new FileOutputStream(outFile);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                        fos.flush(); fos.close();
                        bmp.recycle();
                    } else {
                        return;
                    }
                } else {
                    // STREAM DIRECTLY TO DISK + APPEND 16-BYTE RANDOMIZED MP4 'free' ATOM (<2ms even for 15-min video!)
                    FileOutputStream fos = new FileOutputStream(outFile);
                    byte[] buf = new byte[65536];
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
            } catch (Exception e) {
                ProfileStore.logBug(ctx, "DL_CLEAN_ERR", e.toString());
            }
        }).start();

        return isImg ? ("🧼 EXIF/মেটাডেটা ক্লিন করে ডাউনলোড শুরু: " + safeName)
                     : ("⚡ ইনস্ট্যান্ট হ্যাশ-ক্লিন ডাউনলোড শুরু: " + safeName);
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

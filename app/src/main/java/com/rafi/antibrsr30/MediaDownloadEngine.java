package com.rafi.antibrsr30;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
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

    // 3-API Native Java Tweet MP4 Extractor (FxTwitter -> VxTwitter -> Syndication)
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

        if (out.isEmpty()) {
            try {
                JSONObject j = new JSONObject(AllInOneTools.httpGet("https://api.vxtwitter.com/Twitter/status/" + tid, 6000));
                JSONArray arr = j.optJSONArray("media_extended");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject item = arr.optJSONObject(i);
                        String u = item != null ? item.optString("url", "") : "";
                        if (isPlayableDirectMedia(u)) out.add(u);
                    }
                }
            } catch (Exception ignored) {}
        }

        if (out.isEmpty()) {
            try {
                String txt = AllInOneTools.httpGet("https://cdn.syndication.twimg.com/tweet-result?id=" + tid + "&lang=en", 6000);
                Matcher mp = Pattern.compile("https?:\\\\?/\\\\?/video\\.twimg\\.com[^\"'\\s\\\\]+\\.mp4[^\"'\\s\\\\]*", Pattern.CASE_INSENSITIVE).matcher(txt);
                while (mp.find()) {
                    String clean = mp.group().replace("\\/", "/");
                    if (isPlayableDirectMedia(clean)) out.add(clean);
                }
            } catch (Exception ignored) {}
        }
        return new ArrayList<>(out);
    }

    public static String enqueueDownload(Context ctx, String url, String mime, String ua) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            String low = url.toLowerCase();
            boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
            boolean isImg = low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com");
            String fn = URLUtil.guessFileName(url, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
            if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "AntiBrsr30_" + System.currentTimeMillis() + ".mp4";
            if (isImg && fn.endsWith(".bin")) fn = "AntiBrsr30_HD_" + System.currentTimeMillis() + ".jpg";
            fn = fn.replaceAll("[^a-zA-Z0-9._-]", "_");

            req.setTitle(fn);
            if (isMp4) req.setMimeType("video/mp4");
            String ck = CookieManager.getInstance().getCookie(url);
            if (ck != null && !ck.isEmpty()) req.addRequestHeader("Cookie", ck);
            if (ua != null && !ua.isEmpty()) req.addRequestHeader("User-Agent", ua);
            req.allowScanningByMediaScanner();
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, AppPaths.getDownloadSubDir(ctx) + "/" + fn);
            DownloadManager dm = (DownloadManager) ctx.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(req);
                logDownloadHistory(ctx, fn, url);
                return "📥 ডাউনলোড শুরু হয়েছে: " + fn;
            }
            return "⚠️ DownloadManager পাওয়া যায়নি";
        } catch (Exception e) {
            return "DL Err: " + e.getMessage();
        }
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

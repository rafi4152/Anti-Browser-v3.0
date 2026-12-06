package com.rafi.antibrsr30;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AllInOneTools {

    // 5-API MULTI-FALLBACK LINK SHORTENER (is.gd -> v.gd -> TinyURL -> clck.ru -> da.gd)
    public static String shortenUrlMulti(String longUrl) {
        String u = longUrl == null ? "" : longUrl.trim();
        if (u.isEmpty()) return "ERROR: খালি লিংক!";
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
        try {
            String enc = URLEncoder.encode(u, "UTF-8");
            String[] eps = {
                "https://is.gd/create.php?format=simple&url=" + enc,
                "https://v.gd/create.php?format=simple&url=" + enc,
                "https://tinyurl.com/api-create.php?url=" + enc,
                "https://clck.ru/--?url=" + enc,
                "https://da.gd/s?url=" + enc
            };
            for (String ep : eps) {
                try {
                    String res = httpGet(ep, 6500).trim();
                    if (res.startsWith("http://") || res.startsWith("https://")) return res;
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        return "ERROR: ৫টি Shortener API-ই ব্যস্ত, একটু পর আবার চেষ্টা করো!";
    }

    public static String shortenBulkUrls(String multiLineUrls) {
        if (multiLineUrls == null || multiLineUrls.trim().isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int cnt = 0;
        for (String line : multiLineUrls.split("\n")) {
            String s = line.trim();
            if (s.isEmpty()) continue;
            if (++cnt > 25) break;
            sb.append(shortenUrlMulti(s)).append("\n");
        }
        return sb.toString().trim();
    }

    // 8-HOP REDIRECT CHAIN & OFFER LANDING TESTER
    public static String traceRedirectChain(String urlStr) {
        String cur = urlStr == null ? "" : urlStr.trim();
        if (cur.isEmpty()) return "ERROR: URL খালি!";
        if (!cur.startsWith("http")) cur = "https://" + cur;
        StringBuilder sb = new StringBuilder("🔎 REDIRECT TRACE REPORT\n🔗 Start: " + cur + "\n\n");
        long t0 = System.currentTimeMillis();
        try {
            for (int hop = 1; hop <= 8; hop++) {
                long h0 = System.currentTimeMillis();
                HttpURLConnection c = (HttpURLConnection) new URL(cur).openConnection();
                c.setInstanceFollowRedirects(false);
                c.setRequestProperty("User-Agent", ProfileStore.generateRandomChromeUA());
                c.setConnectTimeout(6500);
                c.setReadTimeout(6500);
                int code = c.getResponseCode();
                long ms = System.currentTimeMillis() - h0;
                String loc = c.getHeaderField("Location");
                String server = c.getHeaderField("Server");
                sb.append("Hop #").append(hop).append(" [HTTP ").append(code).append(" • ").append(ms).append("ms]");
                if (server != null && !server.isEmpty()) sb.append(" (").append(server).append(")");
                if (loc != null && !loc.isEmpty()) {
                    if (!loc.startsWith("http")) loc = new URL(new URL(cur), loc).toString();
                    sb.append("\n  ↳ ").append(loc).append("\n");
                    cur = loc;
                } else {
                    sb.append("\n✅ FINAL DESTINATION REACHED!\n");
                    break;
                }
            }
            sb.append("\n⏱️ Total Time: ").append(System.currentTimeMillis() - t0).append("ms");
        } catch (Exception e) {
            sb.append("\n⚠️ Trace Err: ").append(e.getMessage());
        }
        return sb.toString();
    }

    // 5-SOURCE LIVE FREE PROXY / VPN FETCHER (Up to 180 elite HTTP + SOCKS5 proxies)
    public static List<String> fetchFreeProxiesLive() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        String[] urls = {
            "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=http&timeout=5000&country=all&ssl=yes&anonymity=elite",
            "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=socks5&timeout=5000&country=all",
            "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt",
            "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt",
            "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt"
        };
        for (int i = 0; i < urls.length; i++) {
            try {
                String prefix = (i == 1 || i == 3) ? "socks5://" : "";
                String body = httpGet(urls[i], 7000);
                int taken = 0;
                for (String line : body.split("\n")) {
                    String s = line.trim();
                    if (s.contains(":") && s.length() >= 7 && !s.contains("<") && !s.contains(" ")) {
                        set.add(prefix + s);
                        taken++;
                        if (taken >= 40 || set.size() >= 180) break;
                    }
                }
                if (set.size() >= 180) break;
            } catch (Exception ignored) {}
        }
        return new ArrayList<>(set);
    }

    // TEMP MAIL + MULTI-DOMAIN + AUTO-OTP + VERIFICATION LINK EXTRACTOR
    public static JSONObject generateTempMail() {
        JSONObject out = new JSONObject();
        try {
            JSONArray arr = new JSONArray(httpGet("https://www.1secmail.com/api/v1/?action=genRandomMailbox&count=1", 6000));
            if (arr.length() > 0) {
                out.put("ok", true);
                out.put("email", arr.getString(0));
                return out;
            }
        } catch (Exception ignored) {}
        try {
            String[] d = {"1secmail.com", "1secmail.org", "1secmail.net", "wwjmp.com", "esiix.com", "xojxe.com"};
            String rand = "xr" + (100000 + new Random().nextInt(899999)) + "@" + d[new Random().nextInt(d.length)];
            out.put("ok", true);
            out.put("email", rand);
        } catch (Exception ignored) {}
        return out;
    }

    public static JSONObject checkTempMailInboxRich(String email) {
        JSONObject res = new JSONObject();
        try {
            if (email == null || !email.contains("@")) {
                res.put("text", "⚠️ সঠিক Temp Mail দাও!");
                res.put("otp", "");
                res.put("link", "");
                return res;
            }
            String[] p = email.trim().split("@");
            JSONArray arr = new JSONArray(httpGet("https://www.1secmail.com/api/v1/?action=getMessages&login=" + p[0] + "&domain=" + p[1], 7500));
            if (arr.length() == 0) {
                res.put("text", "📭 ইনবক্স এখনো খালি — ৫ সেকেন্ড পর আবার Refresh দাও!");
                res.put("otp", "");
                res.put("link", "");
                return res;
            }
            StringBuilder sb = new StringBuilder();
            String firstOtp = "", firstLink = "";
            for (int i = 0; i < Math.min(arr.length(), 6); i++) {
                JSONObject m = arr.getJSONObject(i);
                sb.append("📩 From: ").append(m.optString("from")).append("\n📌 Sub: ").append(m.optString("subject")).append("\n");
                try {
                    JSONObject dj = new JSONObject(httpGet("https://www.1secmail.com/api/v1/?action=readMessage&login=" + p[0] + "&domain=" + p[1] + "&id=" + m.optInt("id"), 6500));
                    String rawBody = dj.optString("textBody", dj.optString("body", ""));
                    String cleanBody = rawBody.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
                    Matcher otp = Pattern.compile("\\b\\d{4,8}\\b").matcher(cleanBody);
                    if (otp.find()) {
                        if (firstOtp.isEmpty()) firstOtp = otp.group();
                        sb.append("🔑 OTP CODE: ").append(otp.group()).append("\n");
                    }
                    Matcher lnk = Pattern.compile("https?://[^\\s\"'<>]+").matcher(rawBody);
                    if (lnk.find()) {
                        if (firstLink.isEmpty()) firstLink = lnk.group();
                        sb.append("🔗 Link: ").append(lnk.group()).append("\n");
                    }
                    if (cleanBody.length() > 260) cleanBody = cleanBody.substring(0, 260) + "...";
                    sb.append(cleanBody).append("\n--------------------\n");
                } catch (Exception ignored) {}
            }
            res.put("text", sb.toString());
            res.put("otp", firstOtp);
            res.put("link", firstLink);
        } catch (Exception e) {
            try { res.put("text", "Inbox Err: " + e.getMessage()); res.put("otp", ""); res.put("link", ""); } catch (Exception ignored) {}
        }
        return res;
    }

    public static String checkTempMailInbox(String email) {
        return checkTempMailInboxRich(email).optString("text", "");
    }

    // 3-API MULTI-FALLBACK TEMP IMAGE / VIDEO / FILE UPLOADER (Litterbox 24h -> Catbox -> 0x0.st)
    // SELECTABLE HOST OR ALL-HOSTS MULTI-MIRROR UPLOADER (Litterbox, Catbox, 0x0.st, TmpFiles.org)
    public static String uploadTempFileToHost(Context ctx, Uri fileUri, String fileName, String hostMode) {
        String mode = (hostMode == null || hostMode.isEmpty()) ? "AUTO" : hostMode.toUpperCase();
        if ("ALL".equals(mode)) {
            StringBuilder sb = new StringBuilder("☁️ সব সাইটে আপলোড রেজাল্ট:\n\n");
            String[] hosts = {"LITTERBOX", "CATBOX", "0X0", "TMPFILES"};
            int ok = 0;
            for (String h : hosts) {
                String res = uploadSingleHost(ctx, fileUri, fileName, h);
                if (res.startsWith("http")) ok++;
                sb.append("• ").append(h).append(":\n").append(res).append("\n\n");
            }
            return ok > 0 ? sb.toString().trim() : "ERROR: কোনো সার্ভারেই আপলোড হয়নি (নেট/ফাইল সাইজ চেক করো)";
        }
        if ("LITTERBOX".equals(mode) || "CATBOX".equals(mode) || "0X0".equals(mode) || "TMPFILES".equals(mode)) {
            return uploadSingleHost(ctx, fileUri, fileName, mode);
        }
        for (String h : new String[]{"LITTERBOX", "CATBOX", "0X0", "TMPFILES"}) {
            String r = uploadSingleHost(ctx, fileUri, fileName, h);
            if (r.startsWith("http")) return r;
        }
        return "ERROR: ৪টি আপলোড সার্ভারই ব্যর্থ হয়েছে!";
    }

    private static String uploadSingleHost(Context ctx, Uri fileUri, String fileName, String host) {
        try {
            String ep = "https://litterbox.catbox.moe/resources/internals/api.php";
            String field = "fileToUpload";
            if ("CATBOX".equals(host)) { ep = "https://catbox.moe/user/api.php"; field = "fileToUpload"; }
            else if ("0X0".equals(host)) { ep = "https://0x0.st"; field = "file"; }
            else if ("TMPFILES".equals(host)) { ep = "https://tmpfiles.org/api/v1/upload"; field = "file"; }

            String b = "----AntiBrsr33B" + System.currentTimeMillis();
            HttpURLConnection conn = (HttpURLConnection) new URL(ep).openConnection();
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(45000);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("User-Agent", "curl/8.6");
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + b);
            DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
            if ("LITTERBOX".equals(host) || "CATBOX".equals(host)) {
                dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"reqtype\"\r\n\r\nfileupload\r\n");
                if ("LITTERBOX".equals(host)) dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"time\"\r\n\r\n24h\r\n");
            }
            dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"" + field + "\"; filename=\"" + fileName + "\"\r\nContent-Type: application/octet-stream\r\n\r\n");
            InputStream is = ctx.getContentResolver().openInputStream(fileUri);
            if (is == null) return "ERROR: ফাইল পড়া যাচ্ছে না!";
            byte[] buf = new byte[16384];
            int n;
            while ((n = is.read(buf)) > 0) dos.write(buf, 0, n);
            is.close();
            dos.writeBytes("\r\n--" + b + "--\r\n");
            dos.flush(); dos.close();
            if (conn.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String ln;
                while ((ln = br.readLine()) != null) sb.append(ln);
                br.close();
                String body = sb.toString().trim();
                if ("TMPFILES".equals(host) && body.startsWith("{")) {
                    JSONObject j = new JSONObject(body);
                    JSONObject d = j.optJSONObject("data");
                    String u = d != null ? d.optString("url", "") : "";
                    if (u.startsWith("http")) return u.replace("tmpfiles.org/", "tmpfiles.org/dl/");
                }
                if (body.startsWith("http")) return body;
            }
            return "ERROR (" + host + " HTTP " + conn.getResponseCode() + ")";
        } catch (Exception e) {
            return "ERROR (" + host + "): " + e.getMessage();
        }
    }

    public static String uploadTempFile(Context ctx, Uri fileUri, String fileName) {
        String[] endpoints = {
            "https://litterbox.catbox.moe/resources/internals/api.php",
            "https://catbox.moe/user/api.php",
            "https://0x0.st"
        };
        for (int i = 0; i < endpoints.length; i++) {
            try {
                String b = "----AntiBrsr30B" + System.currentTimeMillis();
                HttpURLConnection conn = (HttpURLConnection) new URL(endpoints[i]).openConnection();
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(40000);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("User-Agent", "curl/8.4");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + b);
                DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
                if (i < 2) {
                    dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"reqtype\"\r\n\r\nfileupload\r\n");
                    if (i == 0) dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"time\"\r\n\r\n24h\r\n");
                }
                String fieldName = (i == 2) ? "file" : "fileToUpload";
                dos.writeBytes("--" + b + "\r\nContent-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + fileName + "\"\r\nContent-Type: application/octet-stream\r\n\r\n");
                InputStream is = ctx.getContentResolver().openInputStream(fileUri);
                if (is == null) return "ERROR: ফাইল পড়া যাচ্ছে না!";
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) dos.write(buf, 0, n);
                is.close();
                dos.writeBytes("\r\n--" + b + "--\r\n");
                dos.flush();
                dos.close();
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    String url = br.readLine();
                    br.close();
                    if (url != null && url.trim().startsWith("http")) return url.trim();
                }
            } catch (Exception ignored) {}
        }
        return "ERROR: ৩টি আপলোড সার্ভারই ব্যর্থ হয়েছে (ফাইল সাইজ/নেট চেক করো)";
    }

    // OFFLINE SUPERKIT UTILITIES: UTM Builder, URL Cleaner, Base64, Hash, World Clock, BDT/USD
    public static String buildUtmUrl(String baseUrl, String source, String medium, String campaign) {
        String u = baseUrl == null ? "" : baseUrl.trim();
        if (u.isEmpty()) return "";
        if (!u.startsWith("http")) u = "https://" + u;
        String sep = u.contains("?") ? "&" : "?";
        StringBuilder sb = new StringBuilder(u);
        try {
            if (source != null && !source.trim().isEmpty()) { sb.append(sep).append("utm_source=").append(URLEncoder.encode(source.trim(), "UTF-8")); sep = "&"; }
            if (medium != null && !medium.trim().isEmpty()) { sb.append(sep).append("utm_medium=").append(URLEncoder.encode(medium.trim(), "UTF-8")); sep = "&"; }
            if (campaign != null && !campaign.trim().isEmpty()) { sb.append(sep).append("utm_campaign=").append(URLEncoder.encode(campaign.trim(), "UTF-8")); }
        } catch (Exception ignored) {}
        return sb.toString();
    }

    public static String cleanTrackingParams(String url) {
        if (url == null) return "";
        String s = url.trim();
        int q = s.indexOf('?');
        if (q < 0) return s;
        String base = s.substring(0, q);
        String query = s.substring(q + 1);
        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            String low = pair.toLowerCase();
            if (low.startsWith("utm_") || low.startsWith("fbclid=") || low.startsWith("gclid=") || low.startsWith("s=") || low.startsWith("t=") || low.startsWith("ref_")) continue;
            if (kept.length() > 0) kept.append("&");
            kept.append(pair);
        }
        return kept.length() > 0 ? (base + "?" + kept.toString()) : base;
    }

    public static String base64Encode(String txt) {
        try { return Base64.encodeToString((txt == null ? "" : txt).getBytes("UTF-8"), Base64.NO_WRAP); } catch (Exception e) { return ""; }
    }

    public static String base64Decode(String b64) {
        try { return new String(Base64.decode((b64 == null ? "" : b64).trim(), Base64.DEFAULT), "UTF-8"); } catch (Exception e) { return "Invalid Base64"; }
    }

    public static String sha256Hex(String txt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest((txt == null ? "" : txt).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    public static String getWorldClockSummary() {
        Date now = new Date();
        return "🌍 WORLD CLOCK (লাইভ টাইম)\n"
             + "• 🇧🇩 Dhaka (BD): " + fmtTz(now, "Asia/Dhaka") + "\n"
             + "• 🇺🇸 New York (EST): " + fmtTz(now, "America/New_York") + "\n"
             + "• 🇺🇸 Los Angeles (PST): " + fmtTz(now, "America/Los_Angeles") + "\n"
             + "• 🇬🇧 London (GMT): " + fmtTz(now, "Europe/London") + "\n"
             + "• 🇦🇺 Sydney (AEDT): " + fmtTz(now, "Australia/Sydney");
    }

    private static String fmtTz(Date d, String tz) {
        SimpleDateFormat s = new SimpleDateFormat("hh:mm a, dd MMM", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone(tz));
        return s.format(d);
    }

    public static String httpGet(String urlStr, int timeout) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setRequestProperty("User-Agent", "Mozilla/5.0");
        c.setConnectTimeout(timeout);
        c.setReadTimeout(timeout);
        BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String l;
        while ((l = br.readLine()) != null) sb.append(l).append("\n");
        br.close();
        return sb.toString();
    }
}

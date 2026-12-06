package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;

public class IdentityGenerator {

    // FIXED v3.1: Reads ACTUAL JSON body! Never falsely marks non-existent or suspended accounts as LIVE!
    public static String checkXStatus4Api(String username) {
        String u = (username == null ? "" : username.trim().replace("@", ""));
        if (u.isEmpty() || !u.matches("^[A-Za-z0-9_]{1,15}$")) return "DEAD";

        // 1. Primary: FxTwitter JSON inspection
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.fxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; AntiBrsrCheck/3.1)");
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            int code = c.getResponseCode();
            if (code == 404 || code == 403 || code == 410) return "SUSPENDED";
            if (code == 200) {
                String body = readStream(c.getInputStream());
                JSONObject j = new JSONObject(body);
                int apiCode = j.optInt("code", 0);
                JSONObject user = j.optJSONObject("user");
                String sn = user != null ? user.optString("screen_name", "") : "";
                if (apiCode == 200 && sn.equalsIgnoreCase(u)) return "LIVE";
                String msg = j.optString("message", "").toUpperCase();
                if (apiCode == 404 || msg.contains("NOT_FOUND") || msg.contains("SUSPEND") || msg.contains("UNAVAILABLE")) return "SUSPENDED";
            }
        } catch (Exception ignored) {}

        // 2. Fallback: VxTwitter JSON inspection
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.vxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; AntiBrsrCheck/3.1)");
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            int code = c.getResponseCode();
            if (code == 404 || code == 403) return "SUSPENDED";
            if (code == 200) {
                String body = readStream(c.getInputStream());
                if (body.trim().startsWith("{")) {
                    JSONObject j = new JSONObject(body);
                    if (j.has("error") || j.optString("message").toLowerCase().contains("not found")) return "SUSPENDED";
                    String sn = j.optString("screen_name", "");
                    if (sn.equalsIgnoreCase(u)) return "LIVE";
                }
            }
        } catch (Exception ignored) {}

        // 3. Final Check: Official oEmbed (returns 404 for dead/suspended/non-existent, 200 with author_name only for real!)
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://publish.twitter.com/oembed?url=https://twitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            c.setConnectTimeout(5500);
            c.setReadTimeout(5500);
            int code = c.getResponseCode();
            if (code == 404 || code == 403) return "SUSPENDED";
            if (code == 200) {
                String body = readStream(c.getInputStream());
                JSONObject j = new JSONObject(body);
                if (!j.optString("author_name", "").trim().isEmpty() && j.optString("html", "").contains(u)) return "LIVE";
                return "SUSPENDED";
            }
        } catch (Exception ignored) {}

        return "CHECK";
    }

    private static String readStream(java.io.InputStream is) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String l;
        while ((l = br.readLine()) != null) sb.append(l);
        br.close();
        return sb.toString();
    }

    public static JSONObject fetchIpDetails(String proxyStr) {
        JSONObject out = new JSONObject();
        long t0 = System.currentTimeMillis();
        try {
            HttpURLConnection c;
            String s = proxyStr == null ? "" : proxyStr.trim();
            String url = "http://ip-api.com/json/?fields=status,country,countryCode,city,query,isp,timezone,mobile,proxy";
            if (s.isEmpty()) {
                c = (HttpURLConnection) new URL(url).openConnection();
            } else {
                Proxy.Type pt = s.startsWith("socks") ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
                String clean = s.replaceFirst("^(socks5|socks4|https|http)://", "");
                if (clean.contains("@")) clean = clean.substring(clean.indexOf("@") + 1);
                String[] parts = clean.split(":");
                c = (HttpURLConnection) new URL(url).openConnection(new Proxy(pt, new InetSocketAddress(parts[0], Integer.parseInt(parts[1]))));
            }
            c.setConnectTimeout(6500);
            c.setReadTimeout(6500);
            if (c.getResponseCode() == 200) {
                JSONObject j = new JSONObject(readStream(c.getInputStream()));
                out.put("ok", true);
                out.put("ms", System.currentTimeMillis() - t0);
                out.put("ip", j.optString("query"));
                out.put("country", j.optString("country"));
                out.put("cc", j.optString("countryCode"));
                out.put("city", j.optString("city"));
                out.put("isp", j.optString("isp"));
                out.put("tz", j.optString("timezone"));
                out.put("mobile", j.optBoolean("mobile", false));
                out.put("isProxy", j.optBoolean("proxy", false));
                return out;
            }
            out.put("ok", false);
            out.put("err", "HTTP " + c.getResponseCode());
        } catch (Exception e) {
            try { out.put("ok", false); out.put("err", e.getMessage()); } catch (Exception ignored) {}
        }
        return out;
    }

    public static void logIpHistory(Context ctx, String ip, String isp, String city) {
        if (ip == null || ip.trim().isEmpty()) return;
        try {
            SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString("ip_history_30", "[]"));
            JSONArray next = new JSONArray();
            next.put(new JSONObject().put("ip", ip).put("isp", isp).put("city", city).put("t", ProfileStore.bdTimeShort()));
            for (int i = 0; i < Math.min(arr.length(), 29); i++) next.put(arr.get(i));
            sp.edit().putString("ip_history_30", next.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static String getIpHistoryText(Context ctx) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString("ip_history_30", "[]"));
            if (arr.length() == 0) return "এখনো কোনো IP চেক করা হয়নি!";
            StringBuilder sb = new StringBuilder("📡 LAST " + arr.length() + " VPN / SIM IPs:\n\n");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                sb.append(i + 1).append(". ").append(o.optString("ip")).append(" • ").append(o.optString("city")).append(" (").append(o.optString("t")).append(")\n");
            }
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}

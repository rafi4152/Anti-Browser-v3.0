package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.util.List;
import java.util.Map;

public class IdentityGenerator {

    private static final String X_BEARER = "Bearer AAAAAAAAAAAAAAAAAAAAANRILgAAAAAAnNwIzUejRCOuH5E6I8xnZz4puTs%3D1Zv7ttfk8LF81IUq16cHjhLTvJu4FA33AGWWjCpTnA";

    public static class CheckResult {
        public String status = "CHECK"; // LIVE, SUSPENDED, DEAD, CHECK
        public String username = "";
        public String detail = "";
    }

    // INSTANT PRE-LOGIN CHECK: Works with ONLY auth_token (fetches @username + LIVE/SUSPENDED before opening browser!)
    public static CheckResult checkByAuthTokenOrUser(String authToken, String username) {
        CheckResult res = new CheckResult();
        String tok = authToken == null ? "" : authToken.replace("auth_token=", "").replace(";", "").trim();
        String u = username == null ? "" : username.trim().replace("@", "");

        if (!tok.isEmpty()) {
            try {
                // Step 1: Grab ct0 CSRF cookie using auth_token (lightweight API call, no browser/WebView needed!)
                String ct0 = "";
                HttpURLConnection c1 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                c1.setRequestProperty("User-Agent", ProfileStore.generateRandomChromeUA());
                c1.setRequestProperty("Authorization", X_BEARER);
                c1.setRequestProperty("Cookie", "auth_token=" + tok);
                c1.setConnectTimeout(6500);
                c1.setReadTimeout(6500);
                c1.getResponseCode();
                Map<String, List<String>> hdrs = c1.getHeaderFields();
                if (hdrs != null) {
                    for (Map.Entry<String, List<String>> en : hdrs.entrySet()) {
                        if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie")) {
                            for (String sc : en.getValue()) {
                                if (sc.startsWith("ct0=")) {
                                    ct0 = sc.substring(4).split(";")[0].trim();
                                    break;
                                }
                            }
                        }
                    }
                }

                // Step 2: Authenticated settings.json check with auth_token + ct0
                if (!ct0.isEmpty()) {
                    HttpURLConnection c2 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                    c2.setRequestProperty("User-Agent", ProfileStore.generateRandomChromeUA());
                    c2.setRequestProperty("Authorization", X_BEARER);
                    c2.setRequestProperty("x-csrf-token", ct0);
                    c2.setRequestProperty("x-twitter-active-user", "yes");
                    c2.setRequestProperty("x-twitter-auth-type", "OAuth2Session");
                    c2.setRequestProperty("Cookie", "auth_token=" + tok + "; ct0=" + ct0);
                    c2.setConnectTimeout(6500);
                    c2.setReadTimeout(6500);
                    int code = c2.getResponseCode();
                    String body = readStreamSafe(code >= 400 ? c2.getErrorStream() : c2.getInputStream());
                    if (code == 200 && body.contains("screen_name")) {
                        JSONObject j = new JSONObject(body);
                        String sn = j.optString("screen_name", "").trim();
                        if (!sn.isEmpty()) {
                            res.username = sn;
                            u = sn;
                            // Cross-verify public status (in case account is read-only suspended!)
                            String pub = checkXStatus4Api(sn);
                            res.status = "SUSPENDED".equals(pub) ? "SUSPENDED" : "LIVE";
                            res.detail = "Token Verified @" + sn + " (" + res.status + ")";
                            return res;
                        }
                    } else if (body.contains("\"code\":64") || body.toLowerCase().contains("suspended")) {
                        res.status = "SUSPENDED";
                        res.detail = "Suspended (Code 64)";
                        return res;
                    } else if (body.contains("\"code\":326") || body.toLowerCase().contains("locked")) {
                        res.status = "SUSPENDED";
                        res.detail = "Locked (Code 326)";
                        return res;
                    } else if (code == 401 || code == 403 || body.contains("\"code\":32")) {
                        res.status = "SUSPENDED";
                        res.detail = "Invalid/Dead Token (HTTP " + code + ")";
                        return res;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!u.isEmpty()) {
            res.username = u;
            res.status = checkXStatus4Api(u);
            res.detail = "Public Check @" + u + " -> " + res.status;
            return res;
        }
        return res;
    }

    public static String checkXStatus4Api(String username) {
        String u = (username == null ? "" : username.trim().replace("@", ""));
        if (u.isEmpty() || !u.matches("^[A-Za-z0-9_]{1,15}$")) return "SUSPENDED";

        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.fxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; AntiBrsrCheck/3.3)");
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            int code = c.getResponseCode();
            if (code == 404 || code == 403 || code == 410) return "SUSPENDED";
            if (code == 200) {
                JSONObject j = new JSONObject(readStreamSafe(c.getInputStream()));
                int apiCode = j.optInt("code", 0);
                JSONObject user = j.optJSONObject("user");
                String sn = user != null ? user.optString("screen_name", "") : "";
                if (apiCode == 200 && sn.equalsIgnoreCase(u)) return "LIVE";
                String msg = j.optString("message", "").toUpperCase();
                if (apiCode == 404 || msg.contains("NOT_FOUND") || msg.contains("SUSPEND") || msg.contains("UNAVAILABLE")) return "SUSPENDED";
            }
        } catch (Exception ignored) {}

        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.vxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; AntiBrsrCheck/3.3)");
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            int code = c.getResponseCode();
            if (code == 404 || code == 403) return "SUSPENDED";
            if (code == 200) {
                String body = readStreamSafe(c.getInputStream());
                if (body.trim().startsWith("{")) {
                    JSONObject j = new JSONObject(body);
                    if (j.has("error") || j.optString("message").toLowerCase().contains("not found")) return "SUSPENDED";
                    if (j.optString("screen_name", "").equalsIgnoreCase(u)) return "LIVE";
                }
            }
        } catch (Exception ignored) {}

        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://publish.twitter.com/oembed?url=https://twitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            c.setConnectTimeout(5500);
            c.setReadTimeout(5500);
            int code = c.getResponseCode();
            if (code == 404 || code == 403) return "SUSPENDED";
            if (code == 200) {
                JSONObject j = new JSONObject(readStreamSafe(c.getInputStream()));
                if (!j.optString("author_name", "").trim().isEmpty() && j.optString("html", "").contains(u)) return "LIVE";
                return "SUSPENDED";
            }
        } catch (Exception ignored) {}

        return "CHECK";
    }

    private static String readStreamSafe(InputStream is) {
        if (is == null) return "";
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return sb.toString();
        } catch (Exception e) { return ""; }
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
                JSONObject j = new JSONObject(readStreamSafe(c.getInputStream()));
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

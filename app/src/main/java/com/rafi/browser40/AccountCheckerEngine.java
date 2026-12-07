package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AccountCheckerEngine {
    private static final String X_BEARER = "Bearer AAAAAAAAAAAAAAAAAAAAANRILgAAAAAAnNwIzUejRCOuH5E6I8xnZz4puTs%3D1Zv7ttfk8LF81IUq16cHjhLTvJu4FA33AGWWjCpTnA";
    private static final Pattern SCREEN_NAME_PAT = Pattern.compile("\"screen_name\"\s*:\s*\"([A-Za-z0-9_]{1,15})\"");

    public static class Result {
        public String status = "CHECK";
        public String username = "";
    }

    public static String checkPublicUserSafe(String username) {
        String u = username == null ? "" : username.trim().replace("@", "");
        if (u.isEmpty() || !u.matches("^[A-Za-z0-9_]{1,15}$")) return "CHECK";
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.fxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; Browser40Check/4.0)");
            c.setConnectTimeout(6000); c.setReadTimeout(6000);
            int code = c.getResponseCode();
            if (code == 404 || code == 403 || code == 410) return "SUSPENDED";
            if (code == 200) {
                JSONObject j = new JSONObject(readSafe(c.getInputStream()));
                JSONObject usr = j.optJSONObject("user");
                if (j.optInt("code", 0) == 200 && usr != null && usr.optString("screen_name", "").equalsIgnoreCase(u)) return "LIVE";
                return "SUSPENDED";
            }
        } catch (Exception ignored) {}
        return "CHECK";
    }

    private static String extractScreenNameFromText(String body) {
        if (body == null || body.isEmpty()) return "";
        Matcher m = SCREEN_NAME_PAT.matcher(body);
        while (m.find()) {
            String cand = m.group(1);
            if (cand != null && !cand.equalsIgnoreCase("x") && !cand.equalsIgnoreCase("twitter") && !cand.equalsIgnoreCase("home")) {
                return cand;
            }
        }
        return "";
    }

    public static Result checkSingleTokenSafe(String authToken, String username) {
        Result res = new Result();
        String tok = authToken == null ? "" : authToken.replace("auth_token=", "").replace(";", "").trim();
        String u = username == null ? "" : username.trim().replace("@", "");
        String ua = FingerprintMatrixEngine.generateValidatedMobileUA();

        if (!tok.isEmpty()) {
            try {
                String ct0 = "";
                // Step 1: Request x.com/home with auth_token to get ct0 cookie AND embedded screen_name!
                HttpURLConnection cHome = (HttpURLConnection) new URL("https://x.com/home").openConnection();
                cHome.setInstanceFollowRedirects(true);
                cHome.setRequestProperty("User-Agent", ua);
                cHome.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
                cHome.setRequestProperty("Cookie", "auth_token=" + tok);
                cHome.setConnectTimeout(7000); cHome.setReadTimeout(7000);
                int hCode = cHome.getResponseCode();
                Map<String, List<String>> hdrs = cHome.getHeaderFields();
                if (hdrs != null) {
                    for (Map.Entry<String, List<String>> en : hdrs.entrySet()) {
                        if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie")) {
                            for (String sc : en.getValue()) {
                                if (sc.startsWith("ct0=")) { ct0 = sc.substring(4).split(";")[0].trim(); break; }
                            }
                        }
                    }
                }
                String homeHtml = readSafe(hCode >= 400 ? cHome.getErrorStream() : cHome.getInputStream());
                String htmlUser = extractScreenNameFromText(homeHtml);
                if (!htmlUser.isEmpty()) {
                    res.username = htmlUser;
                    String pub = checkPublicUserSafe(htmlUser);
                    res.status = "SUSPENDED".equals(pub) ? "SUSPENDED" : "LIVE";
                    if (homeHtml.toLowerCase().contains("account has been locked") || homeHtml.toLowerCase().contains("your account is suspended")) {
                        res.status = "SUSPENDED";
                    }
                    return res;
                }

                // Step 2: If ct0 not yet obtained, hit settings.json to grab Set-Cookie: ct0
                if (ct0.isEmpty()) {
                    HttpURLConnection c1 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                    c1.setRequestProperty("User-Agent", ua);
                    c1.setRequestProperty("Authorization", X_BEARER);
                    c1.setRequestProperty("Cookie", "auth_token=" + tok);
                    c1.setConnectTimeout(6000); c1.setReadTimeout(6000);
                    c1.getResponseCode();
                    Map<String, List<String>> h1 = c1.getHeaderFields();
                    if (h1 != null) {
                        for (Map.Entry<String, List<String>> en : h1.entrySet()) {
                            if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie")) {
                                for (String sc : en.getValue()) {
                                    if (sc.startsWith("ct0=")) { ct0 = sc.substring(4).split(";")[0].trim(); break; }
                                }
                            }
                        }
                    }
                }

                // Step 3: Authenticated settings.json check with ct0
                if (!ct0.isEmpty()) {
                    String[] endpoints = {
                        "https://x.com/i/api/1.1/account/settings.json",
                        "https://api.x.com/1.1/account/settings.json"
                    };
                    for (String ep : endpoints) {
                        HttpURLConnection c2 = (HttpURLConnection) new URL(ep).openConnection();
                        c2.setRequestProperty("User-Agent", ua);
                        c2.setRequestProperty("Authorization", X_BEARER);
                        c2.setRequestProperty("x-csrf-token", ct0);
                        c2.setRequestProperty("x-twitter-active-user", "yes");
                        c2.setRequestProperty("x-twitter-auth-type", "OAuth2Session");
                        c2.setRequestProperty("Cookie", "auth_token=" + tok + "; ct0=" + ct0);
                        c2.setConnectTimeout(6000); c2.setReadTimeout(6000);
                        int code = c2.getResponseCode();
                        String body = readSafe(code >= 400 ? c2.getErrorStream() : c2.getInputStream());
                        if (code == 200 && body.contains("screen_name")) {
                            String sn = new JSONObject(body).optString("screen_name", "").trim();
                            if (!sn.isEmpty()) {
                                res.username = sn;
                                res.status = "SUSPENDED".equals(checkPublicUserSafe(sn)) ? "SUSPENDED" : "LIVE";
                                return res;
                            }
                        } else if (code == 401 || code == 403 || body.contains("\"code\":64") || body.contains("\"code\":326") || body.toLowerCase().contains("suspended")) {
                            res.status = "SUSPENDED";
                            return res;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!u.isEmpty()) {
            res.username = u;
            res.status = checkPublicUserSafe(u);
        }
        return res;
    }

    public static String fetchLiveIpAndLog(Context ctx) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("http://ip-api.com/json/?fields=status,country,city,query,isp,mobile,proxy").openConnection();
            c.setConnectTimeout(6000); c.setReadTimeout(6000);
            JSONObject j = new JSONObject(readSafe(c.getInputStream()));
            if ("success".equalsIgnoreCase(j.optString("status"))) {
                String ip = j.optString("query");
                SharedPreferences sp = ctx.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
                String prev = sp.getString("last_ip", "");
                String warn = prev.isEmpty() ? "🆕 প্রথম IP রেকর্ড হয়েছে" : (prev.equals(ip) ? "⚠️ সতর্কতা: আগের একই IP (" + ip + ") — Airplane Mode ON/OFF দাও!" : "✅ ফ্রেশ নতুন IP (" + prev + " → " + ip + ")");
                sp.edit().putString("last_ip", ip).apply();
                try {
                    JSONArray arr = new JSONArray(sp.getString("ip_hist_30", "[]"));
                    JSONArray next = new JSONArray();
                    next.put(ProfileDatabase.bdTime() + " • " + ip + " (" + j.optString("city") + ")");
                    for (int i = 0; i < Math.min(arr.length(), 29); i++) next.put(arr.get(i));
                    sp.edit().putString("ip_hist_30", next.toString()).apply();
                } catch (Exception ignored) {}
                return "📡 Live IP: " + ip
                    + "\n🌍 Location: " + j.optString("city") + ", " + j.optString("country")
                    + "\n📶 ISP: " + j.optString("isp")
                    + "\n📱 Mobile Carrier: " + (j.optBoolean("mobile") ? "✅ YES (Best for X!)" : "Wi-Fi/Broadband")
                    + "\n🛡️ Flagged Proxy: " + (j.optBoolean("proxy") ? "⚠️ YES" : "✅ NO (Clean)")
                    + "\n\n" + warn;
            }
        } catch (Exception e) { return "⚠️ IP চেক এরর: " + e.getMessage(); }
        return "⚠️ IP লোড হয়নি";
    }

    private static String readSafe(InputStream is) {
        if (is == null) return "";
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}

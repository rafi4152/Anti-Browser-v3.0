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

    public static String checkXStatus4Api(String username) {
        String u = (username == null ? "" : username.trim().replace("@", ""));
        if (u.isEmpty()) return "NEW";
        String[] eps = {
            "https://cdn.syndication.twimg.com/timeline/profile?screen_name=" + u,
            "https://publish.twitter.com/oembed?url=https://twitter.com/" + u,
            "https://api.fxtwitter.com/" + u,
            "https://api.vxtwitter.com/" + u
        };
        for (String ep : eps) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(ep).openConnection();
                c.setRequestProperty("User-Agent", "Mozilla/5.0");
                c.setConnectTimeout(4500);
                c.setReadTimeout(4500);
                int code = c.getResponseCode();
                if (code == 200) return "LIVE";
                if (code == 404 || code == 403) return "SUSPENDED";
            } catch (Exception ignored) {}
        }
        return "CHECK";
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
                BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String l;
                while ((l = br.readLine()) != null) sb.append(l);
                br.close();
                JSONObject j = new JSONObject(sb.toString());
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
            StringBuilder sb = new StringBuilder("📡 LAST " + arr.length() + " SIM/PROXY IPs:\n\n");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                sb.append(i + 1).append(". ").append(o.optString("ip")).append(" • ").append(o.optString("city")).append(" (").append(o.optString("t")).append(")\n");
            }
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}

package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class FreeIpProxyEngine {

    public static final String TOR_SOCKS5 = "socks5://127.0.0.1:9050";

    public static class ProxyCheckResult {
        public String proxy = "";
        public String ip = "";
        public String country = "";
        public String cc = "";
        public String isp = "";
        public long latencyMs = 9999;
        public int fraudScore = 100; // 0 = Cleanest, 100 = Worst
        public String tier = "FLAGGED"; // ULTRA_CLEAN, RESIDENTIAL, DATACENTER, FLAGGED
        public boolean mobile = false;
        public boolean alive = false;

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("proxy", proxy); o.put("ip", ip); o.put("country", country); o.put("cc", cc);
                o.put("isp", isp); o.put("ms", latencyMs); o.put("score", fraudScore);
                o.put("tier", tier); o.put("mobile", mobile); o.put("alive", alive);
            } catch (Exception ignored) {}
            return o;
        }
    }

    // Scrapes 10+ live public HTTP & SOCKS5 proxy feeds (Zero Cost!)
    public static List<String> scrapeRawProxyPool(int maxCount) {
        LinkedHashSet<String> pool = new LinkedHashSet<>();
        String[][] sources = {
            {"", "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=http&timeout=4500&country=all&ssl=yes&anonymity=elite"},
            {"socks5://", "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=socks5&timeout=4500&country=all"},
            {"", "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt"},
            {"socks5://", "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt"},
            {"", "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt"},
            {"socks5://", "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt"},
            {"socks5://", "https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt"},
            {"", "https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt"},
            {"", "https://raw.githubusercontent.com/ShiftyTR/Proxy-List/master/https.txt"},
            {"socks5://", "https://raw.githubusercontent.com/ShiftyTR/Proxy-List/master/socks5.txt"}
        };
        for (String[] src : sources) {
            if (pool.size() >= maxCount) break;
            try {
                String body = AllInOneTools.httpGet(src[1], 5500);
                int taken = 0;
                for (String line : body.split("\n")) {
                    String s = line.trim();
                    if (s.matches("^\\d{1,3}(\\.\\d{1,3}){3}:\\d{2,5}$")) {
                        pool.add(src[0] + s);
                        taken++;
                        if (taken >= 30 || pool.size() >= maxCount) break;
                    }
                }
            } catch (Exception ignored) {}
        }
        List<String> list = new ArrayList<>(pool);
        Collections.shuffle(list);
        return list;
    }

    // Parallel 16-thread Validator + Fraud-Score / ASN / Mobile ISP Filter!
    public static List<ProxyCheckResult> scrapeAndFilterCleanProxies(final Context ctx, int scanLimit, final int maxLatencyMs, final boolean onlyLowFraud) {
        List<String> raw = scrapeRawProxyPool(Math.max(40, scanLimit));
        if (raw.size() > scanLimit) raw = raw.subList(0, scanLimit);

        ExecutorService ex = Executors.newFixedThreadPool(16);
        List<Future<ProxyCheckResult>> futs = new ArrayList<>();
        for (final String px : raw) {
            futs.add(ex.submit(() -> checkSingleProxyWithFraudScore(px, maxLatencyMs)));
        }

        List<ProxyCheckResult> aliveList = new ArrayList<>();
        for (Future<ProxyCheckResult> f : futs) {
            try {
                ProxyCheckResult r = f.get(7, TimeUnit.SECONDS);
                if (r != null && r.alive) {
                    if (!onlyLowFraud || r.fraudScore <= 55) {
                        aliveList.add(r);
                    }
                }
            } catch (Exception ignored) {}
        }
        ex.shutdownNow();

        // Sort: Lowest Fraud Score first, then Fastest Latency!
        Collections.sort(aliveList, new Comparator<ProxyCheckResult>() {
            @Override public int compare(ProxyCheckResult a, ProxyCheckResult b) {
                if (a.fraudScore != b.fraudScore) return Integer.compare(a.fraudScore, b.fraudScore);
                return Long.compare(a.latencyMs, b.latencyMs);
            }
        });

        // Save validated list to ProfileStore proxies.json
        try {
            JSONArray saved = new JSONArray();
            for (ProxyCheckResult r : aliveList) saved.put(r.toJson());
            ProfileStore.saveProxies(ctx, saved);
        } catch (Exception ignored) {}

        return aliveList;
    }

    public static ProxyCheckResult checkSingleProxyWithFraudScore(String proxyStr, int maxMs) {
        ProxyCheckResult res = new ProxyCheckResult();
        res.proxy = proxyStr;
        long t0 = System.currentTimeMillis();
        try {
            boolean isSocks = proxyStr.startsWith("socks");
            String clean = proxyStr.replaceFirst("^(socks5|socks4|https|http)://", "");
            if (clean.contains("@")) clean = clean.substring(clean.indexOf("@") + 1);
            String[] hp = clean.split(":");
            if (hp.length < 2) return res;

            Proxy prx = new Proxy(isSocks ? Proxy.Type.SOCKS : Proxy.Type.HTTP, new InetSocketAddress(hp[0], Integer.parseInt(hp[1])));
            URL u = new URL("http://ip-api.com/json/?fields=status,country,countryCode,city,query,isp,mobile,proxy,hosting");
            HttpURLConnection c = (HttpURLConnection) u.openConnection(prx);
            c.setConnectTimeout(Math.max(2500, maxMs));
            c.setReadTimeout(Math.max(3000, maxMs));
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (c.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String ln;
                while ((ln = br.readLine()) != null) sb.append(ln);
                br.close();
                JSONObject j = new JSONObject(sb.toString());
                if ("success".equalsIgnoreCase(j.optString("status"))) {
                    res.alive = true;
                    res.latencyMs = System.currentTimeMillis() - t0;
                    res.ip = j.optString("query", hp[0]);
                    res.country = j.optString("country", "Unknown");
                    res.cc = j.optString("countryCode", "??");
                    res.isp = j.optString("isp", "");
                    res.mobile = j.optBoolean("mobile", false);
                    boolean isFlaggedProxy = j.optBoolean("proxy", false);
                    boolean isHosting = j.optBoolean("hosting", false);

                    // Compute realistic Fraud / Risk Score (0-100)
                    int score = 15;
                    if (res.mobile) score -= 8;
                    if (isHosting) score += 45;
                    if (isFlaggedProxy) score += 35;
                    if (res.latencyMs > 1800) score += 10;
                    res.fraudScore = Math.max(5, Math.min(99, score));

                    if (res.mobile && !isFlaggedProxy && !isHosting) res.tier = "ULTRA_CLEAN";
                    else if (!isFlaggedProxy && !isHosting) res.tier = "RESIDENTIAL";
                    else if (isHosting && !isFlaggedProxy) res.tier = "DATACENTER";
                    else res.tier = "FLAGGED";
                }
            }
        } catch (Exception ignored) {}
        return res;
    }

    // Fetch live free VPNGate (University of Tsukuba) public servers!
    public static String fetchLiveVpnGateReport() {
        try {
            String csv = AllInOneTools.httpGet("https://www.vpngate.net/api/iphone/", 8000);
            StringBuilder sb = new StringBuilder("🛡️ LIVE FREE VPNGATE SERVERS (Top 12):\n\n");
            int cnt = 0;
            for (String line : csv.split("\n")) {
                if (line.startsWith("*") || line.startsWith("#") || !line.contains(",")) continue;
                String[] cols = line.split(",");
                if (cols.length >= 7) {
                    String host = cols[0], ip = cols[1], ping = cols[3], country = cols[5];
                    sb.append(++cnt).append(". 🌍 ").append(country).append(" • IP: ").append(ip)
                      .append(" (").append(ping).append("ms)\n   Host: ").append(host).append(".opengw.net\n");
                    if (cnt >= 12) break;
                }
            }
            if (cnt == 0) return "⚠️ VPNGate API বর্তমানে রেসপন্স করছে না—অটো প্রক্সি স্ক্র্যাপার ব্যবহার করো!";
            sb.append("\n👉 Android Settings → VPN → L2TP/IPSec (User/Pass/Secret: vpn) অথবা OpenVPN অ্যাপে এই সার্ভারগুলো ফ্রি কানেক্ট করতে পারবে!");
            return sb.toString();
        } catch (Exception e) {
            return "⚠️ VPNGate ফেচ এরর: " + e.getMessage();
        }
    }

    // Auto-assign validated clean proxies round-robin to profiles
    public static int autoAssignCleanProxiesToProfiles(Context ctx, boolean onlyEmpty) {
        JSONArray proxies = ProfileStore.loadProxies(ctx);
        if (proxies.length() == 0) return 0;
        JSONArray profs = ProfileStore.loadProfiles(ctx);
        int assigned = 0;
        for (int i = 0; i < profs.length(); i++) {
            try {
                JSONObject p = profs.getJSONObject(i);
                if (onlyEmpty && !p.optString("proxy", "").trim().isEmpty()) continue;
                JSONObject pxObj = proxies.getJSONObject(assigned % proxies.length());
                String pxStr = pxObj.optString("proxy", "").trim();
                if (!pxStr.isEmpty()) {
                    p.put("proxy", pxStr);
                    p.put("proxy_meta", pxObj.optString("cc", "") + " • Score " + pxObj.optInt("score", 50));
                    profs.put(i, p);
                    assigned++;
                }
            } catch (Exception ignored) {}
        }
        ProfileStore.saveProfiles(ctx, profs);
        return assigned;
    }

    public static int applyTorToAllProfiles(Context ctx) {
        JSONArray profs = ProfileStore.loadProfiles(ctx);
        for (int i = 0; i < profs.length(); i++) {
            try {
                JSONObject p = profs.getJSONObject(i);
                p.put("proxy", TOR_SOCKS5);
                p.put("proxy_meta", "🧅 TOR SOCKS5");
                profs.put(i, p);
            } catch (Exception ignored) {}
        }
        ProfileStore.saveProfiles(ctx, profs);
        return profs.length();
    }
}

package com.rafi.antibrsr30;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class CookieVaultEngine {
    private static final String[] X_URLS = {"https://x.com", "https://mobile.x.com", "https://ads.x.com", "https://twitter.com"};

    private static File getVaultFile(Context ctx, String pid) {
        File dir = new File(ProfileStore.getInternalRoot(ctx), "cookie_vaults");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, (pid == null ? "def" : pid).replaceAll("[^a-zA-Z0-9_-]", "_") + ".json");
    }

    public static JSONObject readLiveXCookies() {
        JSONObject out = new JSONObject();
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.flush();
            Map<String, String> map = new LinkedHashMap<>();
            for (String u : X_URLS) {
                String raw = cm.getCookie(u);
                if (raw == null || raw.trim().isEmpty()) continue;
                for (String part : raw.split(";")) {
                    String p = part.trim();
                    int eq = p.indexOf('=');
                    if (eq > 0) {
                        String k = p.substring(0, eq).trim();
                        String v = p.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) map.put(k, v);
                    }
                }
            }
            StringBuilder hdr = new StringBuilder();
            StringBuilder netscape = new StringBuilder("# Netscape HTTP Cookie File\n");
            JSONArray ja = new JSONArray();
            String tok = "", ct0 = "", twid = "";
            long exp = (System.currentTimeMillis() / 1000L) + 31536000L;
            for (Map.Entry<String, String> en : map.entrySet()) {
                String k = en.getKey(), v = en.getValue();
                if (hdr.length() > 0) hdr.append("; ");
                hdr.append(k).append("=").append(v);
                if ("auth_token".equals(k)) tok = v;
                if ("ct0".equals(k)) ct0 = v;
                if ("twid".equals(k)) twid = v;
                netscape.append(".x.com\tTRUE\t/\tTRUE\t").append(exp).append("\t").append(k).append("\t").append(v).append("\n");
                ja.put(new JSONObject().put("domain", ".x.com").put("name", k).put("value", v).put("path", "/").put("secure", true).put("httpOnly", "auth_token".equals(k)));
            }
            out.put("count", map.size());
            out.put("authToken", tok);
            out.put("ct0", ct0);
            out.put("twid", twid);
            out.put("header", hdr.toString());
            out.put("netscape", netscape.toString());
            out.put("json", ja.toString(2));
        } catch (Exception ignored) {}
        return out;
    }

    public static void snapshotProfileCookies(Context ctx, String pid) {
        if (pid == null || pid.isEmpty()) return;
        try {
            JSONObject live = readLiveXCookies();
            String liveTok = live.optString("authToken", "").trim();
            if (live.optInt("count", 0) == 0) return;

            File vf = getVaultFile(ctx, pid);
            String oldTok = "";
            if (vf.exists()) {
                try {
                    JSONObject prev = new JSONObject(AppPaths.readFileSafe(vf));
                    oldTok = prev.optString("authToken", "").trim();
                } catch (Exception ignored) {}
            }
            if (liveTok.isEmpty() && !oldTok.isEmpty()) return;

            FileOutputStream fos = new FileOutputStream(vf);
            fos.write(live.toString().getBytes("UTF-8"));
            fos.close();

            if (!liveTok.isEmpty()) {
                JSONObject upd = new JSONObject()
                    .put("auth_token", liveTok)
                    .put("cookies_header", live.optString("header"))
                    .put("cookies_json", live.optString("json"))
                    .put("last_tok_sync", ProfileStore.bdTime());
                ProfileStore.updateProfileFields(ctx, pid, upd);
            }
        } catch (Exception ignored) {}
    }

    public static void clearProfileVaultFile(Context ctx, String pid) {
        try { File vf = getVaultFile(ctx, pid); if (vf.exists()) vf.delete(); } catch (Exception ignored) {}
    }

    public static void wipeGlobalWebViewState() {
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null);
            cm.removeSessionCookies(null);
            cm.flush();
            WebStorage.getInstance().deleteAllData();
        } catch (Exception ignored) {}
    }

    // FIXED v3.2: Async wipe -> Clean Max-Age import -> Flush -> 120ms Chromium commit delay -> Callback!
    public static void restoreProfileCookiesAsync(final Context ctx, final String pid, final String fallbackHeader, final Runnable onReady) {
        try {
            final CookieManager cm = CookieManager.getInstance();
            WebStorage.getInstance().deleteAllData();
            cm.removeAllCookies(removed -> cm.removeSessionCookies(rem2 -> {
                cm.flush();
                String data = "";
                if (fallbackHeader != null && !fallbackHeader.trim().isEmpty()) {
                    data = fallbackHeader.trim();
                }
                if (data.isEmpty()) {
                    try {
                        File f = getVaultFile(ctx, pid);
                        if (f.exists()) {
                            JSONObject s = new JSONObject(AppPaths.readFileSafe(f));
                            String savedHdr = s.optString("header", "").trim();
                            if (!savedHdr.isEmpty()) data = savedHdr;
                        }
                    } catch (Exception ignored) {}
                }
                if (!data.isEmpty()) {
                    importCookiesToLiveManager(data);
                }
                cm.flush();
                if (onReady != null) {
                    new Handler(Looper.getMainLooper()).postDelayed(onReady, 120);
                }
            }));
        } catch (Exception e) {
            if (onReady != null) onReady.run();
        }
    }

    public static int restoreProfileCookies(Context ctx, String pid, String fallbackHeader) {
        wipeGlobalWebViewState();
        String data = fallbackHeader;
        try {
            File f = getVaultFile(ctx, pid);
            if (f.exists()) {
                JSONObject s = new JSONObject(AppPaths.readFileSafe(f));
                if (!s.optString("header").isEmpty()) data = s.optString("header");
            }
        } catch (Exception ignored) {}
        return importCookiesToLiveManager(data);
    }

    public static int importCookiesToLiveManager(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) return 0;
        CredentialSmartParser.ParsedAccount parsed = CredentialSmartParser.parseLine(rawInput);
        String raw = !parsed.cookiesHeader.isEmpty() ? parsed.cookiesHeader.trim() : rawInput.trim();
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        int cnt = 0;
        try {
            if (raw.startsWith("[")) {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject c = arr.optJSONObject(i);
                    if (c == null) continue;
                    String k = c.optString("name").trim(), v = c.optString("value").trim();
                    if (!k.isEmpty() && !v.isEmpty()) {
                        setBoth(cm, k, v, c.optString("domain", ".x.com"), "auth_token".equals(k) || c.optBoolean("httpOnly", false));
                        cnt++;
                    }
                }
            } else if (raw.contains("\t") && raw.contains("\n")) {
                for (String line : raw.split("\n")) {
                    String l = line.trim();
                    if (l.isEmpty() || l.startsWith("#")) continue;
                    String[] cols = l.split("\t");
                    if (cols.length >= 7) {
                        String dom = cols[0].trim(), k = cols[5].trim(), v = cols[6].trim();
                        if (!k.isEmpty() && !v.isEmpty()) { setBoth(cm, k, v, dom, "auth_token".equals(k)); cnt++; }
                    }
                }
            } else if (!raw.contains("=") && raw.length() >= 24) {
                setBoth(cm, "auth_token", raw.replace(";", "").replace("\"", "").trim(), ".x.com", true);
                cnt++;
            } else {
                for (String part : raw.split("[;\n]+")) {
                    String p = part.trim();
                    int eq = p.indexOf('=');
                    if (eq > 0) {
                        String k = p.substring(0, eq).trim(), v = p.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) { setBoth(cm, k, v, ".x.com", "auth_token".equals(k)); cnt++; }
                    }
                }
            }
            cm.flush();
        } catch (Exception ignored) {}
        return cnt;
    }

    private static void setBoth(CookieManager cm, String k, String v, String dom, boolean http) {
        String cleanVal = v.replace(";", "").trim();
        String baseAttr = "; Path=/; Max-Age=31536000; Secure" + (http ? "; HttpOnly" : "");
        cm.setCookie("https://x.com", k + "=" + cleanVal + "; Domain=.x.com" + baseAttr);
        cm.setCookie("https://mobile.x.com", k + "=" + cleanVal + "; Domain=.x.com" + baseAttr);
        cm.setCookie("https://ads.x.com", k + "=" + cleanVal + "; Domain=.x.com" + baseAttr);
        if ("auth_token".equals(k) || "ct0".equals(k)) {
            cm.setCookie("https://twitter.com", k + "=" + cleanVal + "; Domain=.twitter.com" + baseAttr);
        }
    }
}

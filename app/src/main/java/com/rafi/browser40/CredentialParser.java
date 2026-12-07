package com.rafi.browser40;

import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CredentialParser {

    public static class Parsed {
        public String user = "";
        public String pass = "";
        public String email = "";
        public String authToken = "";
        public String cookieHeader = "";
    }

    private static final Pattern AUTH_KV = Pattern.compile("auth_token=([A-Za-z0-9_-]{24,80})");
    private static final Pattern HEX_TOK = Pattern.compile("\\b([a-fA-F0-9]{32,48})\\b");

    public static Parsed parseLine(String raw) {
        Parsed out = new Parsed();
        if (raw == null || raw.trim().isEmpty()) return out;
        String s = raw.trim();

        // 1. JSON cookie array
        if (s.startsWith("[")) {
            out.cookieHeader = s;
            Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"auth_token\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) out.authToken = m.group(1).trim();
            return out;
        }

        // 2. Netscape cookie line
        if (s.contains("\t") && s.split("\t").length >= 7) {
            String[] cols = s.split("\t");
            if ("auth_token".equals(cols[5].trim())) {
                out.authToken = cols[6].trim();
                out.cookieHeader = "auth_token=" + out.authToken + ";";
                return out;
            }
        }

        // 3. Header with auth_token=xxxx
        Matcher mkv = AUTH_KV.matcher(s);
        if (mkv.find()) {
            out.authToken = mkv.group(1).trim();
            out.cookieHeader = s.endsWith(";") ? s : (s + ";");
            return out;
        }

        // 4. Colon / Pipe / Semicolon / Space delimited: user:pass:token | user:pass:email:token
        if (s.contains(":") || s.contains("|") || s.contains("\t")) {
            String[] parts = s.split("[:|\\t]+");
            if (parts.length == 3) {
                out.user = parts[0].trim().replace("@", "");
                out.pass = parts[1].trim();
                out.authToken = parts[2].trim().replace("auth_token=", "").replace(";", "");
            } else {
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    if (p.isEmpty()) continue;
                    if (p.contains("@") && p.contains(".") && out.email.isEmpty()) out.email = p;
                    else if ((p.matches("^[a-fA-F0-9]{32,48}$") || p.startsWith("auth_token=")) && out.authToken.isEmpty()) {
                        out.authToken = p.replace("auth_token=", "").replace(";", "").trim();
                    } else if (i == 0 && out.user.isEmpty()) out.user = p.replace("@", "");
                    else if (out.pass.isEmpty()) out.pass = p;
                    else if (out.authToken.isEmpty() && p.matches("^[A-Za-z0-9_-]{28,64}$")) out.authToken = p;
                }
            }
            if (!out.authToken.isEmpty()) out.cookieHeader = "auth_token=" + out.authToken + ";";
            return out;
        }

        // 5. Standalone raw auth_token
        String stripped = s.replace(";", "").replace("\"", "").trim();
        if (stripped.matches("^[A-Za-z0-9_-]{28,64}$")) {
            out.authToken = stripped;
            out.cookieHeader = "auth_token=" + stripped + ";";
            return out;
        }

        // 6. Fallback hex extraction from messy paste
        Matcher mh = HEX_TOK.matcher(s);
        if (mh.find()) {
            out.authToken = mh.group(1);
            out.cookieHeader = "auth_token=" + out.authToken + ";";
        }
        return out;
    }

    public static void applyToProfile(JSONObject profile, Parsed p) {
        if (profile == null || p == null) return;
        try {
            if (!p.user.isEmpty()) profile.put("x_user", p.user);
            if (!p.pass.isEmpty()) profile.put("x_pass", p.pass);
            if (!p.email.isEmpty()) profile.put("x_email", p.email);
            if (!p.authToken.isEmpty()) {
                profile.put("auth_token", p.authToken);
                profile.put("cookies_header", p.cookieHeader.isEmpty() ? ("auth_token=" + p.authToken + ";") : p.cookieHeader);
            } else if (!p.cookieHeader.isEmpty()) {
                profile.put("cookies_header", p.cookieHeader);
            }
        } catch (Exception ignored) {}
    }
}

package com.rafi.antibrsr30;

import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CredentialSmartParser {

    public static class ParsedAccount {
        public String username = "";
        public String password = "";
        public String email = "";
        public String authToken = "";
        public String cookiesHeader = "";
    }

    private static final Pattern HEX_TOK = Pattern.compile("\\b([a-fA-F0-9]{32,48})\\b");
    private static final Pattern AUTH_KV = Pattern.compile("auth_token=([A-Za-z0-9_-]{24,80})");

    public static ParsedAccount parseLine(String rawInput) {
        ParsedAccount out = new ParsedAccount();
        if (rawInput == null || rawInput.trim().isEmpty()) return out;
        String s = rawInput.trim();

        // 1. JSON array or Netscape cookies -> pass directly as cookiesHeader
        if (s.startsWith("[") || (s.contains("\t") && s.contains("\n"))) {
            out.cookiesHeader = s;
            Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"auth_token\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) out.authToken = m.group(1).trim();
            return out;
        }

        // 2. Standard cookie header containing auth_token=xxxx
        Matcher mkv = AUTH_KV.matcher(s);
        if (mkv.find()) {
            out.authToken = mkv.group(1).trim();
            out.cookiesHeader = s.endsWith(";") ? s : (s + ";");
            return out;
        }

        // 3. Raw standalone auth_token (no spaces, no delimiters, 28-64 alphanumeric/hex)
        String stripped = s.replace(";", "").replace("\"", "").trim();
        if (stripped.matches("^[a-fA-F0-9]{32,48}$") || (!stripped.contains(".") && !stripped.contains(":") && !stripped.contains("|") && !stripped.contains(" ") && stripped.matches("^[A-Za-z0-9_-]{28,64}$"))) {
            out.authToken = stripped;
            out.cookiesHeader = "auth_token=" + stripped + ";";
            return out;
        }

        // 4. Colon / Pipe / Tab / Space separated: user:pass:token or user:pass:email:token
        if (s.contains(":") || s.contains("|") || s.contains("\t")) {
            String[] parts = s.split("[:|\\t]+");
            assignParts(out, parts);
            if (!out.authToken.isEmpty()) out.cookiesHeader = "auth_token=" + out.authToken + ";";
            return out;
        }

        // 5. Dot-separated format: username.password.authtoken (handles dots inside password safely by pulling token from the end!)
        if (s.contains(".")) {
            int lastDot = s.lastIndexOf('.');
            String tail = s.substring(lastDot + 1).trim();
            if (tail.matches("^[A-Za-z0-9_-]{28,64}$")) {
                out.authToken = tail;
                out.cookiesHeader = "auth_token=" + tail + ";";
                String head = s.substring(0, lastDot).trim();
                int firstDot = head.indexOf('.');
                if (firstDot > 0) {
                    out.username = head.substring(0, firstDot).replace("@", "").trim();
                    out.password = head.substring(firstDot + 1).trim();
                } else if (!head.isEmpty()) {
                    out.username = head.replace("@", "").trim();
                }
                return out;
            }
        }

        // 6. Fallback: extract any 32-48 hex token from messy text
        Matcher mh = HEX_TOK.matcher(s);
        if (mh.find()) {
            out.authToken = mh.group(1);
            out.cookiesHeader = "auth_token=" + out.authToken + ";";
        }
        return out;
    }

    private static void assignParts(ParsedAccount out, String[] parts) {
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.isEmpty()) continue;
            if (p.contains("@") && p.contains(".") && out.email.isEmpty()) {
                out.email = p;
            } else if ((p.matches("^[a-fA-F0-9]{32,48}$") || p.startsWith("auth_token=")) && out.authToken.isEmpty()) {
                out.authToken = p.replace("auth_token=", "").replace(";", "").trim();
            } else if (out.username.isEmpty() && i == 0) {
                out.username = p.replace("@", "");
            } else if (out.password.isEmpty()) {
                out.password = p;
            } else if (out.authToken.isEmpty() && p.matches("^[A-Za-z0-9_-]{28,64}$")) {
                out.authToken = p;
            }
        }
    }

    public static void applyToProfile(JSONObject profile, ParsedAccount acc) {
        if (profile == null || acc == null) return;
        try {
            if (!acc.username.isEmpty()) profile.put("x_user", acc.username);
            if (!acc.password.isEmpty()) profile.put("x_pass", acc.password);
            if (!acc.email.isEmpty()) profile.put("x_email", acc.email);
            if (!acc.authToken.isEmpty()) {
                profile.put("auth_token", acc.authToken);
                profile.put("cookies_header", acc.cookiesHeader.isEmpty() ? ("auth_token=" + acc.authToken + ";") : acc.cookiesHeader);
            } else if (!acc.cookiesHeader.isEmpty()) {
                profile.put("cookies_header", acc.cookiesHeader);
            }
        } catch (Exception ignored) {}
    }
}

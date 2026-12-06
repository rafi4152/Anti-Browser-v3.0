package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LocalAiEngine {
    private static JSONObject cachedAiDb = null;
    private static final Random RND = new Random();

    public static JSONObject loadAiDb(Context ctx) {
        if (cachedAiDb != null) return cachedAiDb;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(ctx.getAssets().open("offline_ai_templates_db.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            cachedAiDb = new JSONObject(sb.toString());
            return cachedAiDb;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    // Full Recursive Spintax Parser: "{Watch|See|Check} {this|the clip} {🔥|⚡}"
    public static String parseSpintax(String text) {
        if (text == null || !text.contains("{")) return text == null ? "" : text;
        Pattern p = Pattern.compile("\\{([^{}]+)\\}");
        String cur = text;
        for (int guard = 0; guard < 12; guard++) {
            Matcher m = p.matcher(cur);
            if (!m.find()) break;
            StringBuffer sb = new StringBuffer();
            do {
                String[] opts = m.group(1).split("\\|");
                String pick = opts[RND.nextInt(opts.length)];
                m.appendReplacement(sb, Matcher.quoteReplacement(pick));
            } while (m.find());
            m.appendTail(sb);
            cur = sb.toString();
        }
        return cur;
    }

    public static String generateByCategory(Context ctx, String category, String topic) {
        JSONObject db = loadAiDb(ctx);
        JSONArray arr = db.optJSONArray(category);
        if (arr == null || arr.length() == 0) arr = db.optJSONArray("viral_hooks");
        String picked = (arr != null && arr.length() > 0) ? arr.optString(RND.nextInt(arr.length())) : "{Wait till the end|Watch the last 3 seconds} {🔥|⚡}👇";
        String spun = parseSpintax(picked);
        if (topic != null && !topic.trim().isEmpty()) {
            if (spun.contains("[TOPIC]")) spun = spun.replace("[TOPIC]", topic.trim());
            else spun = topic.trim() + " — " + spun;
        } else {
            spun = spun.replace("[TOPIC]", "this clip");
        }
        return spun;
    }

    public static JSONObject generateOfflineIdentity(Context ctx) {
        JSONObject db = loadAiDb(ctx);
        JSONArray fns = db.optJSONArray("first_names");
        JSONArray lns = db.optJSONArray("last_names");
        String f = (fns != null && fns.length() > 0) ? fns.optString(RND.nextInt(fns.length())) : "Liam";
        String l = (lns != null && lns.length() > 0) ? lns.optString(RND.nextInt(lns.length())) : "Carter";
        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
        String user = (f + l + (100 + RND.nextInt(8999))).toLowerCase().replaceAll("[^a-z0-9]", "");
        if (user.length() > 14) user = user.substring(0, 14);
        String dob = months[RND.nextInt(12)] + " " + (1 + RND.nextInt(28)) + ", " + (1990 + RND.nextInt(13));
        String pass = f.substring(0, Math.min(2, f.length())) + "#" + (100000 + RND.nextInt(899999)) + l.substring(0, Math.min(2, l.length())).toLowerCase() + "!";
        JSONObject out = new JSONObject();
        try {
            out.put("name", f + " " + l);
            out.put("user", user);
            out.put("dob", dob);
            out.put("pass", pass);
            out.put("bio", generateByCategory(ctx, "bios", ""));
        } catch (Exception ignored) {}
        return out;
    }

    public static int getTemplateCount(Context ctx) {
        JSONObject db = loadAiDb(ctx);
        String[] keys = {"viral_hooks", "cpa_captions", "mega_file_teasers", "replies", "bios", "ctas", "first_names", "last_names", "hashtags"};
        int total = 0;
        for (String k : keys) {
            JSONArray a = db.optJSONArray(k);
            if (a != null) total += a.length();
        }
        return total;
    }
}

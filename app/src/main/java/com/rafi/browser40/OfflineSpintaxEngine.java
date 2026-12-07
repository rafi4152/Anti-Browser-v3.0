package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OfflineSpintaxEngine {
    private static JSONObject CACHED = null;
    private static final Pattern SPIN_PAT = Pattern.compile("\\{([^{}]+)\\}");

    private static JSONObject loadDb(Context c) {
        if (CACHED != null) return CACHED;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("offline_spintax_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            CACHED = new JSONObject(sb.toString());
            return CACHED;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static String spin(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        Random r = new Random();
        String cur = raw;
        for (int pass = 0; pass < 5; pass++) {
            Matcher m = SPIN_PAT.matcher(cur);
            if (!m.find()) break;
            StringBuffer sb = new StringBuffer();
            m.reset();
            while (m.find()) {
                String[] parts = m.group(1).split("\\|");
                String pick = parts[r.nextInt(parts.length)];
                m.appendReplacement(sb, Matcher.quoteReplacement(pick));
            }
            m.appendTail(sb);
            cur = sb.toString();
        }
        return cur;
    }

    public static String genViralHook(Context c) {
        JSONArray a = loadDb(c).optJSONArray("hooks");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Wait till the end|Watch this closely} {🔥|⚡} 👇");
    }

    public static String genViralReply(Context c) {
        JSONArray a = loadDb(c).optJSONArray("replies");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Full link right here|Check the full clip here} {👇|🔥}");
    }

    public static String genOfflineIdentitySummary(Context c) {
        Random r = new Random();
        JSONObject db = loadDb(c);
        JSONArray fn = db.optJSONArray("first_names");
        JSONArray ln = db.optJSONArray("last_names");
        String f = (fn != null && fn.length() > 0) ? fn.optString(r.nextInt(fn.length())) : "Liam";
        String l = (ln != null && ln.length() > 0) ? ln.optString(r.nextInt(ln.length())) : "Carter";
        String user = (f + l).toLowerCase() + (100 + r.nextInt(8999));
        String pass = f.substring(0, 2) + "#" + (100000 + r.nextInt(899999)) + l.substring(0, 2).toLowerCase() + "!";
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        String dob = months[r.nextInt(12)] + " " + (1 + r.nextInt(27)) + ", " + (1994 + r.nextInt(10));
        return "👤 Name: " + f + " " + l + "\n🔗 User: @" + user + "\n🔐 Pass: " + pass + "\n📅 DOB: " + dob;
    }
}

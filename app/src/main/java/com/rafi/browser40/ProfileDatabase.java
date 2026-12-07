package com.rafi.browser40;

import android.content.Context;
import android.os.Environment;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

public class ProfileDatabase {

    public static File getDbRoot(Context c) {
        File d = new File(c.getFilesDir(), "browser40_db");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String bdTime() {
        SimpleDateFormat s = new SimpleDateFormat("hh:mm a, dd MMM", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return s.format(new Date());
    }

    public static JSONArray loadArray(File f) {
        try {
            if (!f.exists()) return new JSONArray();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) { return new JSONArray(); }
    }

    public static void saveArray(File f, JSONArray a) {
        try {
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(a.toString(2).getBytes("UTF-8"));
            fos.close();
        } catch (Exception ignored) {}
    }

    public static JSONArray loadProfiles(Context c) { return loadArray(new File(getDbRoot(c), "profiles.json")); }
    public static void saveProfiles(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "profiles.json"), a); }

    public static JSONArray loadTrash(Context c) { return loadArray(new File(getDbRoot(c), "trash.json")); }
    public static void saveTrash(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "trash.json"), a); }

    public static List<String> loadFolders(Context c) {
        List<String> out = new ArrayList<>();
        JSONArray a = loadArray(new File(getDbRoot(c), "folders.json"));
        if (a.length() == 0) {
            out.add("All"); out.add("X Main"); out.add("X Warmup"); out.add("X Ads");
            saveFolders(c, out);
            return out;
        }
        for (int i = 0; i < a.length(); i++) {
            String s = a.optString(i, "").trim();
            if (!s.isEmpty() && !out.contains(s)) out.add(s);
        }
        if (!out.contains("All")) out.add(0, "All");
        return out;
    }

    public static void saveFolders(Context c, List<String> list) {
        JSONArray a = new JSONArray();
        for (String s : list) if (s != null && !s.trim().isEmpty()) a.put(s.trim());
        saveArray(new File(getDbRoot(c), "folders.json"), a);
    }

    public static JSONArray loadTop10Sites(Context c) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("x_config_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            JSONArray a = new JSONObject(sb.toString()).optJSONArray("top_10_sites");
            if (a != null && a.length() > 0) return a;
        } catch (Exception ignored) {}
        return new JSONArray();
    }

    public static JSONArray loadBookmarklets(Context c) {
        File f = new File(getDbRoot(c), "bookmarklets.json");
        JSONArray a = loadArray(f);
        if (a.length() == 0) {
            try {
                a.put(new JSONObject().put("name", "🎬 X Video Card Post (Highlighted)").put("code", "if(window.__b40Card)window.__b40Card.open();"));
                a.put(new JSONObject().put("name", "🔑 1-Tap auth_token Login").put("code", "(()=>{let t=prompt('auth_token দাও:');if(!t)return;t=t.replace(/auth_token=/i,'').replace(/;/g,'').trim();document.cookie='auth_token='+t+'; domain=.x.com; path=/; max-age=31536000; Secure';location.href='https://x.com/home';})();"));
                a.put(new JSONObject().put("name", "🔍 Page Card URI X-Ray").put("code", "(()=>{let m=[...new Set((document.body.innerHTML.match(/card:\\/\\/\\d{15,22}/g)||[]))];alert(m.length?m.join('\\n'):'0 cards found');})();"));
                a.put(new JSONObject().put("name", "🧹 Hide X Signup / App Banners").put("code", "document.querySelectorAll('[data-testid=\"BottomBar\"],[data-testid=\"sheetDialog\"]').forEach(e=>e.style.display='none');"));
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }

    public static void saveBookmarklets(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "bookmarklets.json"), a); }

    public static JSONObject createNewProfile(Context c, int serial, String folder) {
        String id = "B40_" + System.currentTimeMillis() + "_" + serial + "_" + new Random().nextInt(99999);
        JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(id);
        JSONObject p = new JSONObject();
        try {
            p.put("id", id);
            p.put("serial", serial);
            p.put("name", "X-PRO " + serial);
            p.put("folder", (folder == null || folder.isEmpty() || "All".equals(folder)) ? "X Main" : folder);
            p.put("x_user", ""); p.put("x_pass", ""); p.put("x_email", "");
            p.put("auth_token", ""); p.put("cookies_header", "");
            p.put("x_status", "NEW");
            p.put("start_url", ConfigStore.getDefaultStartUrl(c));
            p.put("zoom_pct", ConfigStore.getDefaultZoom(c));
            p.put("ua", fp.optString("ua"));
            p.put("device_name", fp.optString("device_name"));
            p.put("chrome", fp.optString("chrome"));
            p.put("note", "");
            p.put("created_at", bdTime());
            p.put("last_opened", "");
        } catch (Exception ignored) {}
        return p;
    }

    public static int getNextSerial(JSONArray profiles, JSONArray trash) {
        int max = 0;
        for (int i = 0; i < profiles.length(); i++) max = Math.max(max, profiles.optJSONObject(i).optInt("serial", 0));
        for (int i = 0; i < trash.length(); i++) max = Math.max(max, trash.optJSONObject(i).optInt("serial", 0));
        return max + 1;
    }

    public static void updateProfileFields(Context c, String id, JSONObject fields) {
        if (id == null || id.isEmpty() || fields == null) return;
        try {
            JSONArray a = loadProfiles(c);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (id.equals(o.optString("id"))) {
                    Iterator<String> it = fields.keys();
                    while (it.hasNext()) { String k = it.next(); o.put(k, fields.get(k)); }
                    a.put(i, o);
                    saveProfiles(c, a);
                    return;
                }
            }
        } catch (Exception ignored) {}
    }

    public static void updateProfileField(Context c, String id, String key, String val) {
        try { updateProfileFields(c, id, new JSONObject().put(key, val)); } catch (Exception ignored) {}
    }

    public static String exportMultiFormat(List<JSONObject> list, String fmt) {
        if ("JSON".equals(fmt)) {
            JSONArray a = new JSONArray();
            for (JSONObject o : list) a.put(o);
            try { return a.toString(2); } catch (Exception e) { return a.toString(); }
        }
        StringBuilder sb = new StringBuilder();
        for (JSONObject o : list) {
            String u = o.optString("x_user", ""), pw = o.optString("x_pass", ""), tok = o.optString("auth_token", "");
            String hdr = o.optString("cookies_header", "");
            if ("TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else if ("RAW_TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append(tok).append("\n");
            } else if ("COOKIE_HEADER".equals(fmt)) {
                if (!hdr.isEmpty()) sb.append(hdr).append("\n");
                else if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else {
                if (!tok.isEmpty() || !u.isEmpty()) sb.append(u).append(":").append(pw).append(":").append(tok).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public static File exportCsvToDownloads(Context c, List<JSONObject> list) throws Exception {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Browser40_Exports");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "Browser40_Profiles_" + System.currentTimeMillis() + ".csv");
        StringBuilder sb = new StringBuilder("Name,Folder,Status,Username,Password,Email,AuthToken,CookiesHeader,Created,LastRun,Device\n");
        for (JSONObject o : list) {
            sb.append(esc(o.optString("name"))).append(",").append(esc(o.optString("folder"))).append(",")
              .append(esc(o.optString("x_status"))).append(",").append(esc(o.optString("x_user"))).append(",")
              .append(esc(o.optString("x_pass"))).append(",").append(esc(o.optString("x_email"))).append(",")
              .append(esc(o.optString("auth_token"))).append(",").append(esc(o.optString("cookies_header"))).append(",")
              .append(esc(o.optString("created_at"))).append(",").append(esc(o.optString("last_opened"))).append(",")
              .append(esc(o.optString("device_name"))).append("\n");
        }
        FileOutputStream fos = new FileOutputStream(out);
        fos.write(sb.toString().getBytes("UTF-8"));
        fos.close();
        return out;
    }

    private static String esc(String s) { return s == null ? "\"\"" : "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""; }
}

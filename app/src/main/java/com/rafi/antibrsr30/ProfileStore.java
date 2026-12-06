package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ProfileStore {
    public static final String BUILTIN_X_VIDEO_CARD_JS = "(()=>{if(window._x2)return _x2.style.display='';let R=/card:\\/\\/\\d{15,22}/,D=document,q=s=>D.querySelector(s),ls=localStorage,v=[];try{v=JSON.parse(ls._xv2||'[]')}catch(e){}let c=v[0]||'',a=0,pn=0,lg=[],dr=0,mv=0,ox,oy,st=(m,e)=>{_s2.textContent=m;_s2.style.color=e?'#f55':'#0f8';lg.unshift(m)},add=u=>{if(R.test(u)){c=u;v=[...new Set([u,...v])].slice(0,10);ls._xv2=JSON.stringify(v);_i2.value=u;_v2.innerHTML=v.map(x=>'<option>'+x+'</option>').join('');st('OK:'+u)}},fb=()=>{let f='';D.querySelectorAll('article,div').forEach(e=>{if(!f)for(let k in e)if(k[2]=='r')try{let m=JSON.stringify(e[k]).match(R);if(m)f=m[0]}catch(x){}});return f||(D.body.innerHTML.match(R)||[])[0]||''},oJ=JSON.stringify;JSON.stringify=function(x){if(a&&c&&x?.variables&&'tweet_text'in x.variables){x.variables.card_uri=c;a=0;st('HOOK:'+c)}return oJ.apply(this,arguments)};let oF=fetch;fetch=function(u,o){return oF.call(this,u,o).then(r=>{r.clone().text().then(t=>{let m=t.match(R);if(m)add(m[0]);if(t.includes('create_tweet')){let ok=t.includes('\"card\":');st(ok?'SUCCESS!':'No Preview',!ok);if(ok&&pn){pn=0;setTimeout(()=>{q('[data-testid=caret]')?.click();setTimeout(()=>[...D.querySelectorAll('[role=menuitem]')].find(e=>/Pin/i.test(e.textContent))?.click(),400)},1400)}}}).catch(()=>{});return r})};D.body.insertAdjacentHTML('beforeend','<div id=_x2 style=\"position:fixed;top:50px;left:8px;z-index:999999;touch-action:none\"><style>#_x2 *{box-sizing:border-box;font:12px sans-serif}#_p2{width:190px;background:#0d1117;color:#fff;border:1px solid #30363d;padding:6px;border-radius:9px;margin-top:4px}#_p2 input,#_p2 textarea,#_p2 select{width:100%;background:#161b22;color:#fff;border:1px solid #333;border-radius:4px;padding:4px;margin-top:3px}#_p2 textarea{height:44px;resize:none}#_p2 button{border:0;border-radius:4px;color:#fff;padding:4px;font-weight:700}.t2{padding:5px 9px;border-radius:14px;font-weight:700}.f2{display:flex;gap:3px}</style><b id=_h2 class=t2 style=\"background:linear-gradient(135deg,#00e676,#facc15);color:#000\">🎬XCard</b> <b id=_c2 class=t2 style=\"background:#222;color:#f55\">✕</b><div id=_p2><div class=f2><button id=_r2 style=\"flex:1;background:#1f6feb\">↻Reload</button><button id=_g2 style=\"background:#333\">?</button><button id=_xr2 style=\"background:#333;color:#1d9bf0\">XRay</button><button id=_l2b style=\"background:#333;color:#f2cc60\">Log</button></div><div id=_d2 style=\"display:none;font-size:11px;color:#ccc;margin-top:3px\">1.Link দিয়ে Get/XRay দিন<br>2.AUTO POST চাপুন</div><div class=f2 style=\"margin-top:3px\"><input id=_u2 placeholder=\"Ads Link\" style=\"margin:0\"><button id=_f2 style=\"background:#238636\">Get</button></div><select id=_v2></select><input id=_i2 value=\"'+c+'\" placeholder=\"card://\" style=\"color:#0f8\"><textarea id=_t2 maxlength=180 placeholder=\"Caption (supports {a|b})\"></textarea><div style=\"display:flex;justify-content:space-between;align-items:center;margin:3px 0;color:#888\"><span id=_n2>0/180</span><label><input type=checkbox id=_k2 style=\"width:auto;margin:0\">Pin</label></div><button id=_o2 style=\"width:100%;background:#00ba7c\">AUTO POST</button><div id=_s2 style=\"color:#f2cc60;word-break:break-all;margin-top:3px\"></div></div></div>');_v2.innerHTML=v.length?v.map(x=>'<option>'+x).join(''):'<option>Vault(0)';_h2.onpointerdown=e=>{dr=1;mv=0;ox=e.clientX-_x2.offsetLeft;oy=e.clientY-_x2.offsetTop};D.onpointermove=e=>{if(dr){mv=1;_x2.style.left=Math.min(innerWidth-70,Math.max(4,e.clientX-ox))+'px';_x2.style.top=Math.min(innerHeight-40,Math.max(4,e.clientY-oy))+'px'}};D.onpointerup=()=>dr=0;_h2.onclick=()=>{if(!mv)_p2.style.display=_p2.style.display=='none'?'':'none'};_c2.onclick=()=>_x2.style.display='none';_r2.onclick=()=>location.reload();_g2.onclick=()=>_d2.style.display=_d2.style.display=='none'?'':'none';_v2.onchange=e=>{if(e.target.value[0]=='c')c=_i2.value=e.target.value};_i2.oninput=e=>c=e.target.value.trim();_t2.oninput=e=>_n2.textContent=e.target.value.length+'/180';_xr2.onclick=()=>{let m=fb();m?(add(m),st('XRay:'+m)):st('0 cards',1)};_l2b.onclick=()=>{navigator.clipboard?.writeText('V3:\\n'+lg.join('\\n'));st('Copied!')};_f2.onclick=async()=>{let u=_u2.value.trim()||location.href,m=u.match(R);if(m)return add(m[0]);let id=(u.match(/status\\/(\\d{15,22})/)||[])[1];if(!id)return st('Bad Link',1);st('API...');try{let r=await oF('https://cdn.syndication.twimg.com/tweet-result?id='+id+'&lang=en'),cm=(await r.text()).match(R);if(cm)return add(cm[0])}catch(e){}st('Open link & XRay',1)};_o2.onclick=()=>{let t=_t2.value.replace(/\\{([^{}]+)\\}/g,(_,g)=>{let p=g.split('|');return p[Math.floor(Math.random()*p.length)]});if(!R.test(c))return st('No card://',1);a=1;pn=_k2.checked?1:0;_p2.style.display='none';if(t.length>0&&t.length<178)t+='\\u200B\\u200C';let n=0,iv=setInterval(()=>{let x=q('[data-testid=\"tweetTextarea_0\"],[role=textbox]');if(x){clearInterval(iv);x.focus();if(t)D.execCommand('insertText',false,t);setTimeout(()=>q('[data-testid*=\"tweetButton\"]')?.click(),450)}else{if(n==0||n==5)q('[data-testid*=Tweet_Button],a[href=\"/compose/post\"]')?.click();if(++n>12)clearInterval(iv)}},250)};let dm=fb();if(dm&&!c)add(dm)})();";
    private static final String[] CHROME_VERS = {"131.0.6778.200","132.0.6834.163","133.0.6943.137","134.0.6998.135","135.0.7049.111","136.0.7103.60","137.0.7151.40"};
    private static final String[] AND_VERS = {"12","13","14","15"};

    public static File getInternalRoot(Context ctx) { File dir = new File(ctx.getFilesDir(), "antibrsr_v30_secure_db"); if (!dir.exists()) dir.mkdirs(); return dir; }
    public static String bdTime() { SimpleDateFormat s = new SimpleDateFormat("hh:mm a, dd MMM", Locale.US); s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka")); return s.format(new Date()); }
    public static String bdTimeShort() { SimpleDateFormat s = new SimpleDateFormat("hh:mm a", Locale.US); s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka")); return s.format(new Date()); }
    public static String generateRandomChromeUA() { Random r = new Random(); return "Mozilla/5.0 (Linux; Android " + AND_VERS[r.nextInt(AND_VERS.length)] + "; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + CHROME_VERS[r.nextInt(CHROME_VERS.length)] + " Mobile Safari/537.36"; }
    public static void logBug(Context ctx, String tag, String msg) { try { FileOutputStream f = new FileOutputStream(AppPaths.getBugReportFile(ctx), true); f.write(("[" + bdTime() + "] [" + tag + "] " + msg + "\n").getBytes("UTF-8")); f.close(); } catch (Exception ignored) {} }

    public static JSONArray loadArray(File f) {
        try { if (!f.exists()) return new JSONArray(); BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8")); StringBuilder sb = new StringBuilder(); String l; while ((l = br.readLine()) != null) sb.append(l); br.close(); return new JSONArray(sb.toString()); } catch (Exception e) { return new JSONArray(); }
    }
    public static void saveArray(File f, JSONArray arr) { try { FileOutputStream fos = new FileOutputStream(f); fos.write(arr.toString(2).getBytes("UTF-8")); fos.close(); } catch (Exception ignored) {} }

    public static JSONArray loadProfiles(Context c) { return loadArray(new File(getInternalRoot(c), "profiles.json")); }
    public static void saveProfiles(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "profiles.json"), a); }
    public static void saveUndoSnapshot(Context c) { saveArray(new File(getInternalRoot(c), "profiles_undo.json"), loadProfiles(c)); }
    public static boolean restoreUndoSnapshot(Context c) {
        File uf = new File(getInternalRoot(c), "profiles_undo.json");
        if (!uf.exists()) return false;
        JSONArray a = loadArray(uf);
        if (a.length() == 0) return false;
        saveProfiles(c, a);
        return true;
    }

    public static JSONArray loadProxies(Context c) { return loadArray(new File(getInternalRoot(c), "proxies.json")); }
    public static void saveProxies(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "proxies.json"), a); }
    public static JSONArray loadGlobalScripts(Context c) { return loadArray(new File(getInternalRoot(c), "global_scripts.json")); }
    public static void saveGlobalScripts(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "global_scripts.json"), a); }
    public static JSONArray loadTrash(Context c) { return loadArray(new File(getInternalRoot(c), "trash.json")); }
    public static void saveTrash(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "trash.json"), a); }
    public static JSONArray loadHistory(Context c) { return loadArray(new File(getInternalRoot(c), "history.json")); }
    public static JSONArray loadAiChatHistory(Context c) { return loadArray(new File(getInternalRoot(c), "ai_chat_history.json")); }
    public static void saveAiChatHistory(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "ai_chat_history.json"), a); }

    public static JSONObject buildPresetProfile(Context c, int serial, String presetKey, String folder, String proxy) {
        JSONObject o = new JSONObject();
        Random r = new Random();
        try {
            o.put("id", "B30_" + System.currentTimeMillis() + "_" + serial + "_" + r.nextInt(99999));
            o.put("serial", serial);
            o.put("created_at", bdTime());
            o.put("ua", FingerprintDatabase.pickRandomMobileUA(c));
            o.put("proxy", proxy == null ? "" : proxy.trim());
            o.put("dock_on", true);
            o.put("x_user", ""); o.put("x_email", ""); o.put("x_pass", ""); o.put("dob", "");
            o.put("auth_token", ""); o.put("note", ""); o.put("cookies_header", ""); o.put("cookies_json", "[]");
            o.put("x_status", "NEW"); o.put("fp_preset", -1);

            if ("X_CARD".equals(presetKey)) {
                o.put("name", "TWITTER " + serial + " (Card)");
                o.put("folder", folder.isEmpty() ? "Twitter All Account" : folder);
                o.put("tag", "CardPoster");
                o.put("start_url", "https://ads.x.com/");
            } else if ("X_WARM".equals(presetKey)) {
                o.put("name", "TWITTER " + serial + " (Warm)");
                o.put("folder", folder.isEmpty() ? "Twitter All Account" : folder);
                o.put("tag", "Warmup");
                o.put("start_url", "https://x.com/home");
            } else if ("MEDIA_HUNT".equals(presetKey)) {
                o.put("name", "Media-#" + serial);
                o.put("folder", folder.isEmpty() ? "VIP Hustle" : folder);
                o.put("tag", "MediaHunter");
                o.put("start_url", "https://x.com/explore");
            } else if ("TEMP_SIGNUP".equals(presetKey)) {
                o.put("name", "FreshID-#" + serial);
                o.put("folder", folder.isEmpty() ? "Twitter All Account" : folder);
                o.put("tag", "Signup");
                o.put("start_url", "https://x.com/i/flow/signup");
            } else if ("FB_TRAFFIC".equals(presetKey)) {
                o.put("name", "FB-#" + serial);
                o.put("folder", folder.isEmpty() ? "Facebook Profiles" : folder);
                o.put("tag", "FB");
                o.put("start_url", "https://m.facebook.com/");
            } else {
                o.put("name", (folder.toLowerCase().contains("face") ? "FACEBOOK " : "TWITTER ") + serial);
                o.put("folder", folder.isEmpty() ? "Twitter All Account" : folder);
                o.put("tag", "");
                o.put("start_url", folder.toLowerCase().contains("face") ? "https://m.facebook.com/" : DevConfigStore.getDefaultStartUrl(c));
            }
        } catch (Exception ignored) {}
        return o;
    }

    public static String scanDuplicatesReport(Context c) {
        JSONArray a = loadProfiles(c);
        Map<String, Integer> users = new HashMap<>(), toks = new HashMap<>();
        int dupU = 0, dupT = 0;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i); if (o == null) continue;
            String u = o.optString("x_user", "").trim().toLowerCase();
            String t = o.optString("auth_token", extractAuthTokenFromHeader(o.optString("cookies_header"))).trim();
            if (!u.isEmpty()) { int v = users.containsKey(u) ? users.get(u) + 1 : 1; users.put(u, v); if (v == 2) dupU++; }
            if (!t.isEmpty()) { int v = toks.containsKey(t) ? toks.get(t) + 1 : 1; toks.put(t, v); if (v == 2) dupT++; }
        }
        return "🕵️ Duplicate Audit (" + a.length() + " Profiles)\n• Duplicate @Usernames: " + dupU + "\n• Duplicate auth_tokens: " + dupT;
    }

    public static void addHistory(Context c, String title, String url) {
        if (url == null || !url.startsWith("http")) return;
        try { JSONArray arr = loadHistory(c), next = new JSONArray(); next.put(new JSONObject().put("title", title == null || title.isEmpty() ? url : title).put("url", url).put("time", bdTimeShort())); for (int i = 0; i < Math.min(arr.length(), 99); i++) next.put(arr.get(i)); saveArray(new File(getInternalRoot(c), "history.json"), next); } catch (Exception ignored) {}
    }

    public static JSONArray loadBookmarks(Context c) {
        File f = new File(getInternalRoot(c), "bookmarks.json"); JSONArray a = loadArray(f);
        if (a.length() < 15) {
            a = new JSONArray();
            try {
                String[][] proBms = {
                    {"📢Ads", "https://ads.x.com/"}, {"𝕏Home", "https://x.com/home"},
                    {"👤Prof", "https://x.com/i/profile"}, {"🔎Exp", "https://x.com/explore"},
                    {"🔔Notif", "https://x.com/notifications"}, {"💬DM", "https://x.com/messages"},
                    {"⚙️XSet", "https://x.com/settings/account"}, {"📝Sign", "https://x.com/i/flow/signup"},
                    {"🦆DuckAI", "https://duck.ai/"}, {"🔍Pixel", "https://pixelscan.net/"},
                    {"🛡️BScan", "https://www.browserscan.net/"}, {"🌐Iphey", "https://iphey.com/"},
                    {"🧪Creep", "https://abrahamjuliot.github.io/creepjs/"}, {"🛰️Scam", "https://scamalytics.com/ip"},
                    {"🌍Whoer", "https://whoer.net/"}, {"📧MailTM", "https://mail.tm/en/"},
                    {"📬TMail", "https://temp-mail.org/en/"}, {"📩Guerr", "https://www.guerrillamail.com/"},
                    {"✉️YOP", "https://yopmail.com/"}, {"📱SMSS", "https://receive-smss.com/"},
                    {"📲SMS24", "https://sms24.me/en"}, {"🔗Tiny", "https://tinyurl.com/"},
                    {"✂️is.gd", "https://is.gd/"}, {"☁️Catbox", "https://catbox.moe/"},
                    {"📦Litter", "https://litterbox.catbox.moe/"}, {"⚡CF", "https://dash.cloudflare.com/"},
                    {"🐙GitHub", "https://github.com/rafi4152"}, {"✨Gemini", "https://gemini.google.com/"}
                };
                for (String[] bm : proBms) {
                    a.put(new JSONObject().put("title", bm[0]).put("url", bm[1]));
                }
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }
    public static void saveBookmarks(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "bookmarks.json"), a); }

    public static JSONArray loadTempSites(Context c) {
        File f = new File(getInternalRoot(c), "temp_sites.json");
        JSONArray a = loadArray(f);
        if (a.length() == 0) {
            try {
                String[][] defs = {
                    {"📧 Mail.tm", "https://mail.tm/en/"}, {"📧 Temp-Mail", "https://temp-mail.org/en/"},
                    {"📧 Guerrilla", "https://www.guerrillamail.com/"}, {"📧 YOPmail", "https://yopmail.com/"},
                    {"📧 10MinMail", "https://10minutemail.com/"}, {"📧 EmailDeck", "https://www.emailondeck.com/"},
                    {"📧 Mohmal", "https://www.mohmal.com/en"}, {"📧 TempMailo", "https://tempmailo.com/"},
                    {"📱 Recv-SMSS", "https://receive-smss.com/"}, {"📱 SMS24.me", "https://sms24.me/en"},
                    {"📱 Quackr.io", "https://quackr.io/temporary-numbers"}, {"📱 AnonymSMS", "https://anonymsms.com/"}
                };
                for (String[] d : defs) a.put(new JSONObject().put("name", d[0]).put("url", d[1]));
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }
    public static void saveTempSites(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "temp_sites.json"), a); }


    public static JSONArray loadBookmarklets(Context c) {
        File f = new File(getInternalRoot(c), "bookmarklets.json"); JSONArray a = loadArray(f);
        if (a.length() == 0) {
            try {
                a.put(new JSONObject().put("name", "🎬 X Video Card (V3 Spintax)").put("code", BUILTIN_X_VIDEO_CARD_JS));
                a.put(new JSONObject().put("name", "🎯 X Ads Auto-Setup & 3-Post Warmup").put("code", "if(window.__b32AdsAuto)window.__b32AdsAuto.open();else alert('Ads Automator loading...');"));
                a.put(new JSONObject().put("name", "🔑 1-Tap auth_token Login").put("code", "(()=>{let t=prompt('Paste auth_token:');if(!t)return;t=t.replace(/auth_token=/i,'').replace(/;/g,'').trim();document.cookie='auth_token='+t+'; domain=.x.com; path=/; max-age=31536000; Secure';location.href='https://x.com/home';})();"));
                a.put(new JSONObject().put("name", "📜 Scroll Bottom Smooth").put("code", "window.scrollTo({top:document.body.scrollHeight,behavior:'smooth'});"));
                a.put(new JSONObject().put("name", "🔍 Card URI X-Ray").put("code", "(()=>{let m=(document.body.innerHTML.match(/card:\\/\\/\\d{15,22}/g)||[]);alert(m.length?[...new Set(m)].join('\\n'):'0 cards found');})();"));
                a.put(new JSONObject().put("name", "🔎 Zoom 85% Reset").put("code", "document.documentElement.style.zoom='0.85';"));
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }
    public static void saveBookmarklets(Context c, JSONArray a) { saveArray(new File(getInternalRoot(c), "bookmarklets.json"), a); }

    public static void updateProfileFields(Context c, String id, JSONObject u) {
        if (id == null || id.isEmpty() || u == null) return;
        try { JSONArray a = loadProfiles(c); for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); if (id.equals(o.optString("id"))) { Iterator<String> it = u.keys(); while (it.hasNext()) { String k = it.next(); o.put(k, u.get(k)); } a.put(i, o); saveProfiles(c, a); return; } } } catch (Exception ignored) {}
    }

    public static void updateProfileById(Context c, String id, String k, String v, String st) {
        try { JSONObject u = new JSONObject().put(k, v); if (st != null) u.put("x_status", st); updateProfileFields(c, id, u); } catch (Exception ignored) {}
    }

    public static String extractAuthTokenFromHeader(String hdr) {
        if (hdr == null) return ""; for (String p : hdr.split(";")) { String t = p.trim(); if (t.startsWith("auth_token=")) return t.substring(11).trim(); } return "";
    }

    public static int getNextSerial(JSONArray p, JSONArray t, String folder) {
        int m = 0;
        for (int i = 0; i < p.length(); i++) { JSONObject o = p.optJSONObject(i); if (o != null && folder.equals(o.optString("folder", "Twitter All Account"))) m = Math.max(m, o.optInt("serial", 0)); }
        for (int i = 0; i < t.length(); i++) { JSONObject o = t.optJSONObject(i); if (o != null && folder.equals(o.optString("folder", "Twitter All Account"))) m = Math.max(m, o.optInt("serial", 0)); }
        return m + 1;
    }

    public static File exportProfilesCsv(Context c, List<JSONObject> list) throws Exception {
        File out = new File(AppPaths.getBackupDir(c), "AntiBrsr_3.0_Sheets_" + System.currentTimeMillis() + ".csv");
        StringBuilder sb = new StringBuilder("Name,Folder,Tag,Status,Username,Password,Email,DOB,AuthToken,Proxy,Notes\n");
        for (JSONObject o : list) {
            String tok = o.optString("auth_token", extractAuthTokenFromHeader(o.optString("cookies_header")));
            sb.append(esc(o.optString("name"))).append(",").append(esc(o.optString("folder"))).append(",").append(esc(o.optString("tag"))).append(",")
              .append(esc(o.optString("x_status"))).append(",").append(esc(o.optString("x_user"))).append(",").append(esc(o.optString("x_pass"))).append(",")
              .append(esc(o.optString("x_email"))).append(",").append(esc(o.optString("dob"))).append(",")
              .append(esc(tok.isEmpty() ? "" : ("auth_token=" + tok + ";"))).append(",").append(esc(o.optString("proxy"))).append(",").append(esc(o.optString("note"))).append("\n");
        }
        FileOutputStream f = new FileOutputStream(out); f.write(sb.toString().getBytes("UTF-8")); f.close(); return out;
    }
    private static String esc(String s) { return s == null ? "\"\"" : "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""; }

    public static String syncToFirebase(Context c, boolean up) throws Exception {
        SharedPreferences sp = c.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
        String url = sp.getString("fb_url", "").trim(), sec = sp.getString("fb_secret", "").trim();
        if (url.isEmpty()) throw new Exception("আগে Dev → Cloud থেকে Firebase URL সেট করো!");
        if (url.endsWith("/")) url = url.substring(0, url.length() - 1);
        String ep = url + "/antibrsr_v30/rafi/profiles.json" + (sec.isEmpty() ? "" : "?auth=" + sec);
        HttpURLConnection conn = (HttpURLConnection) new URL(ep).openConnection(); conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
        if (up) {
            conn.setRequestMethod("PUT"); conn.setDoOutput(true); conn.setRequestProperty("Content-Type", "application/json");
            byte[] d = loadProfiles(c).toString().getBytes("UTF-8"); OutputStream os = conn.getOutputStream(); os.write(d); os.close();
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) return "☁️ Firebase ব্যাকআপ সফল ✅ (" + d.length + " bytes)";
            throw new Exception("HTTP " + conn.getResponseCode());
        } else {
            conn.setRequestMethod("GET"); if (conn.getResponseCode() != 200) throw new Exception("Download Err");
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8")); StringBuilder sb = new StringBuilder(); String l; while ((l = br.readLine()) != null) sb.append(l); br.close();
            JSONArray a = new JSONArray(sb.toString().trim()); saveProfiles(c, a); return "☁️ Firebase থেকে " + a.length() + "টি প্রোফাইল রিস্টোর হয়েছে ✅";
        }
    }

    public static File createFullZipBackup(Context c) throws Exception {
        File src = getInternalRoot(c), out = new File(AppPaths.getBackupDir(c), "AntiBrsr_3.0_Backup_" + System.currentTimeMillis() + ".zip");
        ZipOutputStream z = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(out))); zipRec(src, src, z); z.close(); return out;
    }
    private static void zipRec(File r, File cur, ZipOutputStream z) throws Exception {
        File[] list = cur.listFiles(); if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) zipRec(r, f, z);
            else { z.putNextEntry(new ZipEntry(r.toURI().relativize(f.toURI()).getPath())); FileInputStream fi = new FileInputStream(f); byte[] b = new byte[4096]; int n; while ((n = fi.read(b)) > 0) z.write(b, 0, n); fi.close(); z.closeEntry(); }
        }
    }
    public static void restoreFullZip(Context c, InputStream is) throws Exception {
        File dest = getInternalRoot(c); ZipInputStream zi = new ZipInputStream(is); ZipEntry ze; byte[] b = new byte[4096];
        while ((ze = zi.getNextEntry()) != null) { File out = new File(dest, ze.getName()); if (ze.isDirectory()) out.mkdirs(); else { out.getParentFile().mkdirs(); FileOutputStream fo = new FileOutputStream(out); int n; while ((n = zi.read(b)) > 0) fo.write(b, 0, n); fo.close(); } zi.closeEntry(); }
        zi.close();
    }
}

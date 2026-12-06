package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;

public class ScriptPackManager {

    public static void seedDefaultProScriptsIfEmpty(Context ctx) {
        JSONArray existing = ProfileStore.loadGlobalScripts(ctx);
        if (existing.length() > 0) return;
        JSONArray arr = new JSONArray();
        try {
            arr.put(mk("🔎 Default 85% Zoom Enforcer", "if(document.documentElement)document.documentElement.style.zoom='0.85';", false));
            arr.put(mk("🧹 Hide X Annoying Signup/App Banner", "setInterval(()=>{document.querySelectorAll('[data-testid=\"BottomBar\"],[data-testid=\"sheetDialog\"]').forEach(e=>{if(/Get the app|Sign up/i.test(e.innerText))e.style.display='none';});},2500);", false));
            arr.put(mk("⚡ Auto-Expand 'Show more' Tweets", "setInterval(()=>{document.querySelectorAll('[data-testid=\"tweet-text-show-more-link\"]').forEach(b=>b.click());},3000);", false));
            arr.put(mk("🛡️ Anti-Idle Tab Keep-Alive", "setInterval(()=>{try{window.dispatchEvent(new Event('mousemove'));}catch(e){}},45000);", false));
            arr.put(mk("🎬 Auto-Mute Feed Videos (Data Saver)", "setInterval(()=>{document.querySelectorAll('video').forEach(v=>{v.muted=true;});},2000);", false));
            arr.put(mk("🔍 Highlight All card:// Links in Feed", "setInterval(()=>{document.querySelectorAll('a[href*=\"card\"]').forEach(a=>a.style.outline='2px solid #00E676');},3000);", false));
            arr.put(mk("🚫 Block Cookie Consent Popups", "setInterval(()=>{document.querySelectorAll('button').forEach(b=>{if(/Accept all cookies|Refuse non-essential/i.test(b.innerText))b.click();});},3000);", false));
            arr.put(mk("📋 Quick Double-Tap Copy Tweet Text", "document.addEventListener('dblclick',e=>{let t=e.target.closest('[data-testid=\"tweetText\"]');if(t&&window.BrsrBridge)window.BrsrBridge.copyText('Tweet',t.innerText);});", false));
            arr.put(mk("🌙 Soft Eye-Comfort Dimmer (15%)", "if(!document.getElementById('_b30_dim')){let d=document.createElement('div');d.id='_b30_dim';d.style.cssText='position:fixed;inset:0;background:rgba(0,0,0,0.15);pointer-events:none;z-index:2147483640;';document.body.appendChild(d);}", false));
            arr.put(mk("⚡ Fast Image Lazy-Load Booster", "document.querySelectorAll('img').forEach(i=>i.loading='eager');", false));
            ProfileStore.saveGlobalScripts(ctx, arr);
        } catch (Exception ignored) {}
    }

    private static JSONObject mk(String name, String code, boolean enabled) throws Exception {
        return new JSONObject().put("name", name).put("code", code).put("enabled", enabled);
    }

    public static int importExternalScriptPacks(Context ctx) {
        File dir = AppPaths.getScriptPacksDir(ctx);
        File[] list = dir.listFiles();
        if (list == null || list.length == 0) return 0;
        JSONArray current = ProfileStore.loadGlobalScripts(ctx);
        int imported = 0;
        for (File f : list) {
            if (!f.isFile()) continue;
            String nm = f.getName().toLowerCase();
            String raw = AppPaths.readFileSafe(f).trim();
            if (raw.isEmpty()) continue;
            try {
                if (nm.endsWith(".js")) {
                    current.put(mk("📦 " + f.getName(), raw, true));
                    imported++;
                } else if (nm.endsWith(".json")) {
                    JSONArray pack = new JSONArray(raw);
                    for (int i = 0; i < pack.length(); i++) {
                        JSONObject item = pack.optJSONObject(i);
                        if (item != null && !item.optString("code").trim().isEmpty()) {
                            current.put(mk(item.optString("name", "Pack #" + (i + 1)), item.optString("code"), item.optBoolean("enabled", true)));
                            imported++;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        if (imported > 0) ProfileStore.saveGlobalScripts(ctx, current);
        return imported;
    }
}

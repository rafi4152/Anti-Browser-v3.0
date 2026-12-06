package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class StealthInjector {
    public static String buildStealthJs(Context ctx, JSONObject profile) {
        SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
        boolean fullMask = sp.getBoolean("stealth_full_mask", false);
        if (profile != null && profile.has("stealth_override")) {
            fullMask = profile.optBoolean("stealth_override", fullMask);
        }
        boolean blockWebrtc = sp.getBoolean("stealth_webrtc_off", true);
        boolean canvasMask = sp.getBoolean("stealth_canvas_mask", true);
        boolean webglMask = sp.getBoolean("stealth_webgl_mask", true);
        boolean audioMask = sp.getBoolean("stealth_audio_mask", true);
        boolean tzMask = sp.getBoolean("stealth_tz_mask", false);
        boolean langMask = sp.getBoolean("stealth_lang_mask", false);
        boolean batMask = sp.getBoolean("stealth_battery_mask", true);
        boolean scrMask = sp.getBoolean("stealth_screen_mask", true);
        boolean medMask = sp.getBoolean("stealth_media_mask", true);
        boolean senMask = sp.getBoolean("stealth_sensor_mask", true);
        boolean geoBlock = sp.getBoolean("stealth_geo_block", true);

        String pid = profile != null ? profile.optString("id", "b30") : "b30";
        int presetIdx = profile != null ? profile.optInt("fp_preset", -1) : -1;
        JSONObject dev = FingerprintDatabase.pickDeviceForProfile(ctx, pid, presetIdx);
        int seed = Math.abs(pid.hashCode());

        StringBuilder sb = new StringBuilder();
        sb.append("(function(){try{");
        sb.append("Object.defineProperty(navigator,'webdriver',{get:()=>false,configurable:true});");
        if (blockWebrtc) {
            sb.append("if(window.RTCPeerConnection){window.RTCPeerConnection=function(){throw new Error('Blocked');};}");
            sb.append("if(window.webkitRTCPeerConnection){window.webkitRTCPeerConnection=function(){throw new Error('Blocked');};}");
        }
        if (geoBlock) {
            sb.append("if(navigator.geolocation){navigator.geolocation.getCurrentPosition=function(s,e){if(e)e({code:1,message:'Denied'});};}");
        }
        if (fullMask) {
            int cores = dev.optInt("cores", 8);
            int ram = dev.optInt("ram", 8);
            String vendor = dev.optString("vendor", "Qualcomm").replace("'", "");
            String renderer = dev.optString("renderer", "Adreno (TM) 740").replace("'", "");
            int sw = dev.optInt("w", 412);
            int sh = dev.optInt("h", 915);
            double dpr = dev.optDouble("dpr", 2.625);

            sb.append("Object.defineProperty(navigator,'hardwareConcurrency',{get:()=>").append(cores).append(",configurable:true});");
            sb.append("Object.defineProperty(navigator,'deviceMemory',{get:()=>").append(ram).append(",configurable:true});");
            sb.append("Object.defineProperty(navigator,'maxTouchPoints',{get:()=>5,configurable:true});");
            sb.append("Object.defineProperty(navigator,'vendor',{get:()=>'Google Inc.',configurable:true});");

            if (batMask) {
                sb.append("if(navigator.getBattery){navigator.getBattery=()=>Promise.resolve({charging:").append((seed % 2 == 0) ? "true" : "false").append(",chargingTime:0,dischargingTime:Infinity,level:0.").append(62 + (seed % 34)).append("});}");
            }
            if (scrMask) {
                sb.append("try{Object.defineProperty(screen,'width',{get:()=>").append(sw).append(",configurable:true});Object.defineProperty(screen,'height',{get:()=>").append(sh).append(",configurable:true});Object.defineProperty(window,'devicePixelRatio',{get:()=>").append(dpr).append(",configurable:true});}catch(e){}");
            }
            if (canvasMask) {
                sb.append("const _td=HTMLCanvasElement.prototype.toDataURL;HTMLCanvasElement.prototype.toDataURL=function(){try{const c=this.getContext('2d');if(c){c.fillStyle='rgba(255,255,255,0.00").append((seed % 7) + 1).append(")';c.fillRect(0,0,1,1);}}catch(e){}return _td.apply(this,arguments);};");
            }
            if (webglMask) {
                sb.append("const _gp=WebGLRenderingContext.prototype.getParameter;WebGLRenderingContext.prototype.getParameter=function(p){if(p===37445)return '").append(vendor).append("';if(p===37446)return '").append(renderer).append("';return _gp.apply(this,arguments);};");
                sb.append("if(window.WebGL2RenderingContext){const _gp2=WebGL2RenderingContext.prototype.getParameter;WebGL2RenderingContext.prototype.getParameter=function(p){if(p===37445)return '").append(vendor).append("';if(p===37446)return '").append(renderer).append("';return _gp2.apply(this,arguments);};}");
            }
            if (audioMask) {
                sb.append("if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){const _gc=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=function(){const d=_gc.apply(this,arguments);if(d&&d.length>0)d[0]=d[0]+0.000000").append((seed % 9) + 1).append(";return d;};}");
            }
            if (medMask) {
                sb.append("if(navigator.mediaDevices&&navigator.mediaDevices.enumerateDevices){navigator.mediaDevices.enumerateDevices=()=>Promise.resolve([{deviceId:'default',kind:'audioinput',label:'',groupId:'g1'},{deviceId:'default',kind:'videoinput',label:'',groupId:'g2'}]);}");
            }
            if (senMask) {
                sb.append("window.DeviceOrientationEvent=undefined;window.DeviceMotionEvent=undefined;");
            }
            if (langMask) {
                String lang = profile != null && !profile.optString("lang").isEmpty() ? profile.optString("lang") : "en-US";
                sb.append("Object.defineProperty(navigator,'language',{get:()=>'").append(lang).append("',configurable:true});");
                sb.append("Object.defineProperty(navigator,'languages',{get:()=>['").append(lang).append("','en'],configurable:true});");
            }
            if (tzMask) {
                int tzOff = profile != null && profile.has("tz_offset") ? profile.optInt("tz_offset", 300) : 300;
                sb.append("Date.prototype.getTimezoneOffset=function(){return ").append(tzOff).append(";};");
            }
        }
        sb.append("}catch(e){}})();");
        return sb.toString();
    }

    public static String buildZoomCssJs(int zoomPct) {
        int clamped = Math.max(50, Math.min(130, zoomPct));
        if (clamped == 100) return "(function(){try{document.documentElement.style.zoom='1';if(document.body)document.body.style.zoom='1';}catch(e){}})();";
        double ratio = clamped / 100.0;
        return "(function(){try{document.documentElement.style.zoom='" + ratio + "';}catch(e){}})();";
    }
}

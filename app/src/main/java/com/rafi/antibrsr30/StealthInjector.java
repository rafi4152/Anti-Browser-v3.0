package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class StealthInjector {
    public static String buildStealthJs(Context ctx, JSONObject profile) {
        SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
        boolean fullMask = DevConfigStore.isFullStealthMask(ctx);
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
        boolean desktop = profile != null && profile.optBoolean("desktop", false);

        StringBuilder sb = new StringBuilder();
        sb.append("(function(){if(window.__b30St)return;window.__b30St=1;try{");
        // Anti-Detection Native-Code Function.prototype.toString Cloak (Stops PixelScan "Masking Detected" on patched methods!)
        sb.append("const _wm=new WeakMap();const _origToStr=Function.prototype.toString;");
        sb.append("const _cloak=(fn,nm)=>{try{_wm.set(fn,'function '+(nm||fn.name||'')+'() { [native code] }');}catch(e){}return fn;};");
        sb.append("Function.prototype.toString=_cloak(function toString(){if(_wm.has(this))return _wm.get(this);return _origToStr.call(this);},'toString');");
        sb.append("const _def=(obj,prop,getter)=>{try{Object.defineProperty(obj,prop,{get:_cloak(getter,'get '+prop),configurable:true,enumerable:true});}catch(e){}};");

        sb.append("_def(Navigator.prototype,'webdriver',()=>false);");
        if (blockWebrtc) {
            sb.append("if(window.RTCPeerConnection){const _b=_cloak(function RTCPeerConnection(){throw new Error('Blocked');},'RTCPeerConnection');window.RTCPeerConnection=_b;window.webkitRTCPeerConnection=_b;}");
        }
        if (geoBlock) {
            sb.append("if(navigator.geolocation){navigator.geolocation.getCurrentPosition=_cloak(function getCurrentPosition(s,e){if(e)e({code:1,message:'Denied'});},'getCurrentPosition');}");
        }
        if (fullMask) {
            int cores = dev.optInt("cores", 8);
            int ram = dev.optInt("ram", 8);
            String vendor = dev.optString("vendor", "Qualcomm").replace("'", "");
            String renderer = dev.optString("renderer", "Adreno (TM) 750").replace("'", "");
            String model = dev.optString("model", "SM-S928B").replace("'", "");
            String androidVer = dev.optString("android", "14").replace("'", "");
            int sw = dev.optInt("w", 412);
            int sh = dev.optInt("h", 915);
            double dpr = dev.optDouble("dpr", 3.0);

            sb.append("_def(Navigator.prototype,'hardwareConcurrency',()=>").append(cores).append(");");
            sb.append("_def(Navigator.prototype,'deviceMemory',()=>").append(ram).append(");");
            sb.append("_def(Navigator.prototype,'maxTouchPoints',()=>").append(desktop ? 0 : 5).append(");");
            sb.append("_def(Navigator.prototype,'vendor',()=>'Google Inc.');");
            sb.append("_def(Navigator.prototype,'platform',()=>'").append(desktop ? "Win32" : "Linux armv81").append("');");

            // Client Hints (navigator.userAgentData) matched to real Chrome 136!
            sb.append("try{const _uad={brands:[{brand:'Chromium',version:'136'},{brand:'Google Chrome',version:'136'},{brand:'Not.A/Brand',version:'99'}],mobile:").append(desktop ? "false" : "true").append(",platform:'").append(desktop ? "Windows" : "Android").append("',getHighEntropyValues:_cloak(function getHighEntropyValues(h){return Promise.resolve({architecture:'").append(desktop ? "x86" : "arm").append("',bitness:'64',brands:this.brands,mobile:this.mobile,model:'").append(desktop ? "" : model).append("',platform:this.platform,platformVersion:'").append(desktop ? "15.0.0" : (androidVer + ".0.0")).append("',uaFullVersion:'136.0.7103.125'});},'getHighEntropyValues')};_def(Navigator.prototype,'userAgentData',()=>_uad);}catch(e){}");

            if (batMask) {
                sb.append("if(navigator.getBattery){navigator.getBattery=_cloak(function getBattery(){return Promise.resolve({charging:").append((seed % 2 == 0) ? "true" : "false").append(",chargingTime:0,dischargingTime:Infinity,level:0.").append(64 + (seed % 32)).append("});},'getBattery');}");
            }
            if (scrMask) {
                sb.append("_def(Screen.prototype,'width',()=>").append(sw).append(");_def(Screen.prototype,'height',()=>").append(sh).append(");_def(Screen.prototype,'availWidth',()=>").append(sw).append(");_def(Screen.prototype,'availHeight',()=>").append(sh).append(");_def(window,'devicePixelRatio',()=>").append(dpr).append(");");
            }
            if (webglMask) {
                String unmaskedV = "Google Inc. (" + vendor + ")";
                String unmaskedR = "ANGLE (" + vendor + ", " + renderer + ", OpenGL ES 3.2)";
                sb.append("const _patchGL=(proto)=>{if(!proto)return;const _gp=proto.getParameter;proto.getParameter=_cloak(function getParameter(p){if(p===37445)return '").append(unmaskedV).append("';if(p===37446)return '").append(unmaskedR).append("';if(p===7936)return 'WebKit';if(p===7937)return 'WebKit WebGL';return _gp.apply(this,arguments);},'getParameter');};");
                sb.append("_patchGL(window.WebGLRenderingContext&&WebGLRenderingContext.prototype);_patchGL(window.WebGL2RenderingContext&&WebGL2RenderingContext.prototype);");
            }
            if (canvasMask) {
                sb.append("const _td=HTMLCanvasElement.prototype.toDataURL;HTMLCanvasElement.prototype.toDataURL=_cloak(function toDataURL(){try{if(this.width>8&&this.height>8){const c=this.getContext('2d');if(c){c.fillStyle='rgba(255,255,255,0.00").append((seed % 6) + 1).append(")';c.fillRect(0,0,1,1);}}}catch(e){}return _td.apply(this,arguments);},'toDataURL');");
            }
            if (audioMask) {
                sb.append("if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){const _gc=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=_cloak(function getChannelData(){const d=_gc.apply(this,arguments);if(d&&d.length>0)d[0]=d[0]+0.000000").append((seed % 9) + 1).append(";return d;},'getChannelData');}");
            }
            if (medMask) {
                sb.append("if(navigator.mediaDevices&&navigator.mediaDevices.enumerateDevices){navigator.mediaDevices.enumerateDevices=_cloak(function enumerateDevices(){return Promise.resolve([{deviceId:'default',kind:'audioinput',label:'',groupId:'g1'},{deviceId:'default',kind:'videoinput',label:'',groupId:'g2'}]);},'enumerateDevices');}");
            }
            if (senMask) {
                sb.append("window.DeviceOrientationEvent=undefined;window.DeviceMotionEvent=undefined;");
            }
            if (langMask) {
                String lang = profile != null && !profile.optString("lang").isEmpty() ? profile.optString("lang") : "en-US";
                sb.append("_def(Navigator.prototype,'language',()=>'").append(lang).append("');_def(Navigator.prototype,'languages',()=>['").append(lang).append("','en']);");
            }
            if (tzMask) {
                int tzOff = profile != null && profile.has("tz_offset") ? profile.optInt("tz_offset", 300) : 300;
                String tzId = profile != null && !profile.optString("tz_id").isEmpty() ? profile.optString("tz_id") : "America/New_York";
                sb.append("Date.prototype.getTimezoneOffset=_cloak(function getTimezoneOffset(){return ").append(tzOff).append(";},'getTimezoneOffset');");
                sb.append("const _ro=Intl.DateTimeFormat.prototype.resolvedOptions;Intl.DateTimeFormat.prototype.resolvedOptions=_cloak(function resolvedOptions(){const r=_ro.apply(this,arguments);r.timeZone='").append(tzId).append("';return r;},'resolvedOptions');");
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

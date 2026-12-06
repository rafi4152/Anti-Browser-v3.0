package com.rafi.antibrsr30;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class StealthInjector {
    public static String buildStealthJs(Context ctx, JSONObject profile) {
        SharedPreferences sp = ctx.getSharedPreferences("ANTIBRSR_V30", Context.MODE_PRIVATE);
        // Default FALSE (Clean Native Mode): Zero JS prototype tampering -> Passes PixelScan without "Masking Detected"!
        boolean fullMask = DevConfigStore.isFullStealthMask(ctx);
        if (profile != null && profile.has("stealth_override")) {
            fullMask = profile.optBoolean("stealth_override", fullMask);
        }
        boolean blockWebrtc = sp.getBoolean("stealth_webrtc_off", true);

        StringBuilder sb = new StringBuilder();
        sb.append("(function(){if(window.__b32St)return;window.__b32St=1;try{");
        // Only hide webdriver if it is actually true (keeps prototype 100% untouched on real Android WebView!)
        sb.append("if(navigator.webdriver===true){try{Object.defineProperty(Navigator.prototype,'webdriver',{get:()=>false,configurable:true});}catch(e){}}");

        if (blockWebrtc) {
            sb.append("if(window.RTCPeerConnection){window.RTCPeerConnection=function(){throw new DOMException('NotAllowedError');};}");
            sb.append("if(window.webkitRTCPeerConnection){window.webkitRTCPeerConnection=window.RTCPeerConnection;}");
        }

        // Only apply synthetic Canvas/WebGL/Audio spoofing if user explicitly enables Full Masking in Stealth Room
        if (fullMask) {
            String pid = profile != null ? profile.optString("id", "b30") : "b30";
            int presetIdx = profile != null ? profile.optInt("fp_preset", -1) : -1;
            JSONObject dev = FingerprintDatabase.pickDeviceForProfile(ctx, pid, presetIdx);
            int seed = Math.abs(pid.hashCode());
            boolean canvasMask = sp.getBoolean("stealth_canvas_mask", true);
            boolean webglMask = sp.getBoolean("stealth_webgl_mask", true);
            boolean audioMask = sp.getBoolean("stealth_audio_mask", true);
            boolean tzMask = sp.getBoolean("stealth_tz_mask", false);
            boolean langMask = sp.getBoolean("stealth_lang_mask", false);

            if (webglMask) {
                String vendor = dev.optString("vendor", "Qualcomm").replace("'", "");
                String renderer = dev.optString("renderer", "Adreno (TM) 750").replace("'", "");
                String unmaskedV = "Google Inc. (" + vendor + ")";
                String unmaskedR = "ANGLE (" + vendor + ", " + renderer + ", OpenGL ES 3.2)";
                sb.append("const _pGL=(pr)=>{if(!pr)return;const _g=pr.getParameter;pr.getParameter=function(p){if(p===37445)return '").append(unmaskedV).append("';if(p===37446)return '").append(unmaskedR).append("';return _g.apply(this,arguments);};};");
                sb.append("_pGL(window.WebGLRenderingContext&&WebGLRenderingContext.prototype);_pGL(window.WebGL2RenderingContext&&WebGL2RenderingContext.prototype);");
            }
            if (canvasMask) {
                sb.append("const _td=HTMLCanvasElement.prototype.toDataURL;HTMLCanvasElement.prototype.toDataURL=function(){try{if(this.width>16&&this.height>16){const c=this.getContext('2d');if(c){c.fillStyle='rgba(255,255,255,0.00").append((seed % 5) + 1).append(")';c.fillRect(0,0,1,1);}}}catch(e){}return _td.apply(this,arguments);};");
            }
            if (audioMask) {
                sb.append("if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){const _gc=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=function(){const d=_gc.apply(this,arguments);if(d&&d.length>0)d[0]=d[0]+0.000000").append((seed % 7) + 1).append(";return d;};}");
            }
            if (langMask) {
                String lang = profile != null && !profile.optString("lang").isEmpty() ? profile.optString("lang") : "en-US";
                sb.append("Object.defineProperty(Navigator.prototype,'language',{get:()=>'").append(lang).append("',configurable:true});");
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

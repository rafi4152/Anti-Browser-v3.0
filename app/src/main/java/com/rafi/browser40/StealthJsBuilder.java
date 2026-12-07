package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;

public class StealthJsBuilder {
    public static String buildStealth(Context c, JSONObject profile) {
        boolean fullMask = ConfigStore.isFullMasking(c);
        boolean blockWebRtc = ConfigStore.isWebRtcBlock(c);
        StringBuilder sb = new StringBuilder();
        sb.append("(function(){if(window.__b40St)return;window.__b40St=1;try{");
        sb.append("if(navigator.webdriver===true){Object.defineProperty(Navigator.prototype,'webdriver',{get:()=>false,configurable:true});}");
        if (blockWebRtc) {
            sb.append("if(window.RTCPeerConnection){window.RTCPeerConnection=function(){throw new DOMException('NotAllowedError');};}");
            sb.append("if(window.webkitRTCPeerConnection){window.webkitRTCPeerConnection=window.RTCPeerConnection;}");
        }
        if (fullMask && profile != null) {
            JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(profile.optString("id", "b40"));
            String vendor = fp.optString("vendor", "Qualcomm").replace("'", "");
            String renderer = fp.optString("renderer", "Adreno (TM) 750").replace("'", "");
            int cores = fp.optInt("cores", 8);
            int ram = fp.optInt("ram", 8);
            sb.append("Object.defineProperty(navigator,'hardwareConcurrency',{get:()=>").append(cores).append(",configurable:true});");
            sb.append("Object.defineProperty(navigator,'deviceMemory',{get:()=>").append(ram).append(",configurable:true});");
            sb.append("const _gp=WebGLRenderingContext.prototype.getParameter;WebGLRenderingContext.prototype.getParameter=function(p){if(p===37445)return '").append(vendor).append("';if(p===37446)return '").append(renderer).append("';return _gp.call(this,p);};");
        }
        sb.append("}catch(e){}})();");
        return sb.toString();
    }

    public static String buildZoomCss(int pct) {
        double z = Math.max(50, Math.min(130, pct)) / 100.0;
        return "(function(){try{if(document.documentElement)document.documentElement.style.zoom='" + z + "';}catch(e){}})();";
    }
}

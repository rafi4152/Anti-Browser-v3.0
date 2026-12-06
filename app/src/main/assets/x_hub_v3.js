(function() {
  if (window.__antibrsr30Hub) return;
  window.__antibrsr30Hub = true;

  // Passive Real Credentials Capture (Never overwrites with fake data)
  let capT = null;
  function capInput(el) {
    try {
      if (!el || !el.value || !window.BrsrBridge) return;
      const val = String(el.value).trim(); if (!val) return;
      const nm = ((el.name || "") + " " + (el.autocomplete || "") + " " + (el.placeholder || "") + " " + (el.getAttribute("aria-label") || "")).toLowerCase();
      const tp = (el.type || "").toLowerCase();
      let u = "", em = "", pw = "";
      if (tp === "password" || nm.includes("pass")) pw = val;
      else if (tp === "email" || nm.includes("email") || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) em = val;
      else if (nm.includes("username") || nm.includes("screen_name")) u = val;
      if (u || em || pw) {
        clearTimeout(capT);
        capT = setTimeout(() => { try { window.BrsrBridge.onCredsCaptured(u, em, pw); } catch (e) {} }, 400);
      }
    } catch (e) {}
  }
  document.addEventListener("blur", e => capInput(e.target), true);
  document.addEventListener("change", e => capInput(e.target), true);

  // INSTANT SUSPENDED / LOCKED ACCOUNT DETECTOR (Never shows LIVE on a suspended auth_token!)
  let _suspReported = false;
  function checkSuspendedPage() {
    if (_suspReported || !window.BrsrBridge || !/(^|\.)(x|twitter)\.com$/i.test(location.hostname)) return;
    try {
      const href = location.href.toLowerCase();
      const bodyTxt = (document.body && document.body.innerText ? document.body.innerText : "").slice(0, 1800).toLowerCase();
      const isSusp = href.includes("/account/access")
        || bodyTxt.includes("your account is suspended")
        || bodyTxt.includes("account has been suspended")
        || bodyTxt.includes("account is permanently in read-only mode")
        || bodyTxt.includes("account has been locked");
      if (isSusp) {
        _suspReported = true;
        if (window.BrsrBridge.onAccountSuspended) window.BrsrBridge.onAccountSuspended("SUSPENDED");
      }
    } catch (e) {}
  }
  setInterval(checkSuspendedPage, 2000);
  setTimeout(checkSuspendedPage, 1200);

  // LIVE SPA URL BAR SYNC (Fixes X/Twitter URL never changing when clicking posts/profiles!)
  let _lastSentHref = "";
  function _syncHref() {
    try {
      const h = location.href;
      if (h && h !== _lastSentHref && window.BrsrBridge && window.BrsrBridge.onUrlChanged) {
        _lastSentHref = h;
        window.BrsrBridge.onUrlChanged(h);
      }
    } catch (e) {}
  }
  const _origPush = history.pushState;
  history.pushState = function() { const r = _origPush.apply(this, arguments); setTimeout(_syncHref, 60); return r; };
  const _origRep = history.replaceState;
  history.replaceState = function() { const r = _origRep.apply(this, arguments); setTimeout(_syncHref, 60); return r; };
  window.addEventListener("popstate", () => setTimeout(_syncHref, 60));
  setInterval(_syncHref, 650);
  _syncHref();

  // 4-Layer Rock-Solid Token-Login Own X Username Auto-Fetcher
  const _resUserSet = new Set(["home","explore","notifications","messages","i","settings","compose","search","login","signup","tos","privacy","bookmarks","lists","communities","jobs","grok","logout"]);
  let _sentOwnUser = "";
  function _emitOwnUser(u, showToast) {
    const c = String(u || "").replace(/^@/, "").trim();
    if (/^[A-Za-z0-9_]{2,15}$/.test(c) && !_resUserSet.has(c.toLowerCase())) {
      if (c !== _sentOwnUser) {
        _sentOwnUser = c;
        try { if (window.BrsrBridge) window.BrsrBridge.onUserDetected(c); } catch (e) {}
      }
      if (showToast) alert("✅ ইউজারনেম ফেচ ও সেভ হয়েছে: @" + c);
      return true;
    }
    return false;
  }

  const _uOrigFetch = window.fetch;
  window.fetch = function(u, o) {
    return _uOrigFetch.call(this, u, o).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (!_sentOwnUser && (s.includes("account/settings.json") || s.includes("Viewer") || s.includes("verify_credentials"))) {
          r.clone().text().then(t => {
            const m = t.match(/"screen_name"\s*:\s*"([A-Za-z0-9_]{2,15})"/);
            if (m && m[1]) _emitOwnUser(m[1], false);
          }).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  async function detectOwnXUser(manualAlert) {
    if (!/(^|\.)(x|twitter)\.com$/i.test(location.hostname) || !window.BrsrBridge) return;
    try {
      const sc = [...document.scripts].find(s => (s.textContent || "").includes("__INITIAL_STATE__"));
      if (sc) {
        const m = sc.textContent.match(/"screen_name"\s*:\s*"([A-Za-z0-9_]{2,15})"/);
        if (m && m[1] && _emitOwnUser(m[1], manualAlert)) return;
      }
    } catch (e) {}
    try {
      const ct0 = (document.cookie.match(/(?:^|;\s*)ct0=([^;]+)/) || [])[1];
      if (ct0) {
        const r = await _uOrigFetch("https://x.com/i/api/1.1/account/settings.json", {
          credentials: "include",
          headers: { "authorization": "Bearer AAAAAAAAAAAAAAAAAAAAANRILgAAAAAAnNwIzUejRCOuH5E6I8xnZz4puTs%3D1Zv7ttfk8LF81IUq16cHjhLTvJu4FA33AGWWjCpTnA", "x-csrf-token": ct0, "x-twitter-active-user": "yes", "x-twitter-auth-type": "OAuth2Session" }
        });
        if (r.ok) { const j = await r.json(); if (j && j.screen_name && _emitOwnUser(j.screen_name, manualAlert)) return; }
      }
    } catch (e) {}
    const scanDom = () => {
      try {
        const sw = document.querySelector('[data-testid="SideNav_AccountSwitcher_Button"]');
        if (sw && sw.innerText) { const m = sw.innerText.match(/@([A-Za-z0-9_]{2,15})/); if (m && m[1] && _emitOwnUser(m[1], manualAlert)) return true; }
        const pl = document.querySelector('a[data-testid="AppTabBar_Profile_Link"],a[data-testid="DashButton_ProfileIcon_Link"]');
        if (pl && pl.getAttribute("href")) { const seg = pl.getAttribute("href").replace(/^\//, "").split("/")[0]; if (seg && _emitOwnUser(seg, manualAlert)) return true; }
      } catch (e) {}
      return false;
    };
    if (scanDom()) return;
    let tries = 0;
    const tmr = setInterval(() => {
      tries++;
      if (_sentOwnUser || scanDom() || tries >= 20) {
        clearInterval(tmr);
        if (manualAlert && !_sentOwnUser) alert("⚠️ ইউজারনেম এখনো লোড হয়নি—Home পেজ লোড হলে আবার চেষ্টা করো!");
      }
    }, 2000);
  }
  window.__b30ForceUserFetch = detectOwnXUser;
  detectOwnXUser(false);

  function mount() {
    if (!document.body || document.getElementById("_b30_dock")) return;
    let initState = { zoom: 85, speed: "FAST", profileName: "Profile" };
    try { if (window.BrsrBridge) initState = JSON.parse(window.BrsrBridge.getHubState() || "{}"); } catch (e) {}

    const wrap = document.createElement("div");
    wrap.id = "_b30_dock";
    wrap.style.cssText = "position:fixed;right:10px;bottom:86px;z-index:2147483647;font-family:system-ui,sans-serif;touch-action:none;max-width:95vw;";
    wrap.innerHTML = `
      <div style="display:flex;gap:5px;justify-content:flex-end;">
        <div id="_b30_ai_fab" style="background:linear-gradient(135deg,#0284C7,#9333EA);color:#fff;font-weight:900;font-size:11px;padding:7px 10px;border-radius:20px;box-shadow:0 4px 16px rgba(147,51,234,0.65);cursor:pointer;user-select:none;">🤖 AI</div>
        <div id="_b30_fab" style="background:linear-gradient(135deg,#00E676,#FACC15);color:#000;font-weight:900;font-size:11px;padding:7px 12px;border-radius:20px;box-shadow:0 4px 18px rgba(0,230,118,0.65);cursor:move;user-select:none;">⚡ 3.0</div>
      </div>
      <div id="_b30_panel" style="display:none;width:294px;max-width:93vw;background:#111827;color:#F8FAFC;border:1.5px solid #38BDF8;border-radius:14px;padding:9px;margin-top:6px;box-shadow:0 14px 36px rgba(0,0,0,0.95);font-size:11px;touch-action:auto;">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;padding-bottom:4px;border-bottom:1px solid #14532D;">
          <b style="color:#FACC15;font-size:11.5px;">⚡ Anti Brsr 3.0 ProMax হাব</b>
          <span id="_b30_close" style="color:#F43F5E;font-weight:900;padding:2px 6px;cursor:pointer;">✕</span>
        </div>

        <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:3px;margin-bottom:7px;">
          <button id="_bt_id" style="background:#0284C7;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">👤ID</button>
          <button id="_bt_au" style="background:#10B981;color:#000;border:0;border-radius:6px;padding:5px 2px;font-weight:800;font-size:9.5px;">⚡Auto</button>
          <button id="_bt_cd" style="background:#A855F7;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">🎬Card</button>
          <button id="_bt_ai" style="background:#7C3AED;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">🤖AI</button>
          <button id="_bt_vd" style="background:#D97706;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">📥MP4</button>
          <button id="_bt_dv" style="background:#E11D48;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">🛠️Dev</button>
          <button id="_bt_kt" style="background:#0D9488;color:#fff;border:0;border-radius:6px;padding:5px 2px;font-weight:700;font-size:9.5px;">🧰Kit</button>
          <button id="_bt_cl" style="background:#F59E0B;color:#000;border:0;border-radius:6px;padding:5px 2px;font-weight:800;font-size:9.5px;">📋Clip</button>
        </div>

        <!-- TAB 1: OFFLINE IDENTITY -->
        <div id="_bb_id">
          <div style="display:flex;gap:4px;margin-bottom:5px;">
            <button id="_bid_gen" style="flex:1;background:#00E676;color:#000;border:0;border-radius:6px;padding:6px;font-weight:800;">🎲 নতুন অফলাইন ID</button>
            <button id="_bid_fill" style="flex:1;background:#FACC15;color:#000;border:0;border-radius:6px;padding:6px;font-weight:800;">⚡ অটো-ফিল</button>
          </div>
          <textarea id="_bid_out" style="width:100%;height:78px;box-sizing:border-box;background:#05130E;color:#00E676;border:1px solid #14532D;border-radius:6px;padding:5px;font-size:10.5px;"></textarea>
          <div style="display:flex;gap:4px;margin-top:4px;">
            <button id="_bid_cp" style="flex:1;background:#1E293B;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;">📋 কপি ID</button>
            <button id="_bid_sv" style="flex:1;background:#10B981;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;">💾 পাস সেভ</button>
          </div>
        </div>

        <!-- TAB 2: TURBO / BLACK-HAT & SAFE X AUTOMATION -->
        <div id="_bb_au" style="display:none;max-height:215px;overflow:auto;">
          <div style="display:flex;gap:3px;margin-bottom:5px;">
            <button id="_bsp_safe" style="flex:1;background:#14532D;color:#fff;border:0;border-radius:5px;padding:4px;font-size:9.5px;font-weight:700;">🐢 SAFE</button>
            <button id="_bsp_fast" style="flex:1;background:#0284C7;color:#fff;border:0;border-radius:5px;padding:4px;font-size:9.5px;font-weight:800;">⚡ FAST</button>
            <button id="_bsp_turbo" style="flex:1;background:#EA580C;color:#fff;border:0;border-radius:5px;padding:4px;font-size:9.5px;font-weight:900;">🔥 TURBO</button>
            <button id="_ba_stop" style="background:#E11D48;color:#fff;border:0;border-radius:5px;padding:4px 7px;font-size:9.5px;font-weight:900;">🛑 STOP</button>
          </div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:4px;margin-bottom:5px;">
            <button id="_ba_warm" style="background:#0284C7;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;font-size:9.8px;">👀 ফিড ওয়ার্মার</button>
            <button id="_ba_like" style="background:#EC4899;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;font-size:9.8px;">❤️ অটো লাইক</button>
            <button id="_ba_fol" style="background:#10B981;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;font-size:9.8px;">➕ অটো ফলো</button>
            <button id="_ba_bm" style="background:#8B5CF6;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;font-size:9.8px;">🔖 অটো বুকমার্ক</button>
            <button id="_ba_rt" style="background:#0EA5E9;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;font-size:9.8px;">🔁 অটো রিট্যুইট</button>
            <button id="_ba_rep" style="background:#FACC15;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;font-size:9.8px;">💬 কুইক রিপ্লাই</button>
            <button id="_ba_lnk" style="background:#F59E0B;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;font-size:9.8px;">🔗 লিংক স্ক্র্যাপ</button>
            <button id="_ba_hdl" style="background:#14B8A6;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;font-size:9.8px;">👥 হ্যান্ডেল স্ক্র্যাপ</button>
            <button id="_ba_bio" style="background:#6366F1;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:700;font-size:9.8px;">📋 ক্লোন প্রোফাইল</button>
            <button id="_ba_cb" style="background:#E11D48;color:#fff;border:0;border-radius:6px;padding:5px;font-weight:800;font-size:9.8px;">🔥 BAN COMEBACK</button>
          </div>
          <div id="_ba_st" style="color:#FACC15;font-size:10px;text-align:center;">স্পিড: ${initState.speed || "FAST"} | Pause-on-Challenge ON 🛡️</div>
        </div>

        <!-- TAB 3: X VIDEO CARD STUDIO -->
        <div id="_bb_cd" style="display:none;">
          <button id="_bcd_open" style="width:100%;background:linear-gradient(135deg,#A855F7,#EC4899);color:#fff;border:0;border-radius:7px;padding:7px;font-weight:900;margin-bottom:5px;">🎬 X Video Card Studio ওপেন করো</button>
          <div style="display:flex;gap:4px;margin-bottom:5px;">
            <button id="_bcd_xr" style="flex:1;background:#0284C7;color:#fff;border:0;border-radius:6px;padding:6px;font-weight:700;">🔬 Card X-Ray</button>
            <button id="_bcd_dbg" style="flex:1;background:#334155;color:#FACC15;border:0;border-radius:6px;padding:6px;font-weight:700;">🐞 Debug Log</button>
          </div>
          <input id="_bcd_sp" placeholder="Spintax টেস্ট: {Watch|See} {this|now} 🔥" style="width:100%;box-sizing:border-box;background:#05130E;color:#fff;border:1px solid #14532D;border-radius:5px;padding:5px;margin-bottom:4px;">
          <button id="_bcd_spg" style="width:100%;background:#00E676;color:#000;border:0;border-radius:6px;padding:5px;font-weight:800;">🎲 স্পিন ও কপি করো</button>
        </div>

        <!-- TAB 4: ISOLATED AI STUDIO + API + OFFLINE AI -->
        <div id="_bb_ai" style="display:none;">
          <button id="_bai_web" style="width:100%;background:linear-gradient(135deg,#0284C7,#06B6D4);color:#fff;border:0;border-radius:6px;padding:6px;margin-bottom:5px;font-weight:800;font-size:10.5px;">🌐 লগইন করা AI Studio (Gemini/ChatGPT)</button>
          <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:3px;margin-bottom:4px;">
            <button id="_bai_p1" style="background:#14532D;color:#FACC15;border:0;border-radius:5px;padding:4px;font-size:9px;font-weight:700;">🔥 Hook</button>
            <button id="_bai_p2" style="background:#14532D;color:#00E676;border:0;border-radius:5px;padding:4px;font-size:9px;font-weight:700;">💰 CPA</button>
            <button id="_bai_p3" style="background:#14532D;color:#38BDF8;border:0;border-radius:5px;padding:4px;font-size:9px;font-weight:700;">📦 Mega</button>
          </div>
          <input id="_bai_in" placeholder="টপিক বা প্রম্পট লেখো..." style="width:100%;box-sizing:border-box;background:#05130E;color:#fff;border:1px solid #A855F7;border-radius:5px;padding:5px;margin-bottom:4px;font-size:11px;">
          <div style="display:flex;gap:4px;margin-bottom:4px;">
            <button id="_bai_go" style="flex:1;background:linear-gradient(135deg,#9333EA,#EC4899);color:#fff;border:0;border-radius:6px;padding:6px;font-weight:800;">✨ জেনারেট (API/অফলাইন)</button>
            <button id="_bai_hist" style="background:#1E293B;color:#FACC15;border:0;border-radius:6px;padding:6px 8px;font-weight:700;">📜 Hist</button>
          </div>
          <textarea id="_bai_out" style="width:100%;height:62px;box-sizing:border-box;background:#05130E;color:#00E676;border:1px solid #14532D;border-radius:5px;padding:4px;font-size:10.5px;"></textarea>
          <div style="display:flex;gap:4px;margin-top:4px;">
            <button id="_bai_cp" style="flex:1;background:#10B981;color:#000;border:0;border-radius:5px;padding:5px;font-weight:800;">📋 কপি</button>
            <button id="_bai_ins" style="flex:1;background:#FACC15;color:#000;border:0;border-radius:5px;padding:5px;font-weight:800;">✍️ বক্সে বসাও</button>
          </div>
        </div>

        <!-- TAB 5: UNIVERSAL ALL-SITE VIDEO & MEDIA SNIFFER -->
        <div id="_bb_vd" style="display:none;">
          <input id="_bvd_in" placeholder="অপশনাল: Tweet বা ভিডিও লিংক..." style="width:100%;box-sizing:border-box;background:#05130E;color:#fff;border:1px solid #38BDF8;border-radius:5px;padding:4px;margin-bottom:4px;font-size:10.5px;">
          <div style="display:flex;gap:4px;margin-bottom:5px;">
            <button id="_bvd_go" style="flex:1;background:linear-gradient(135deg,#0284C7,#00E676);color:#000;border:0;border-radius:6px;padding:6px;font-weight:900;">🎬 স্ক্যান MP4 (সব সাইট)</button>
            <button id="_bvd_im" style="background:#F59E0B;color:#000;border:0;border-radius:6px;padding:6px 8px;font-weight:800;">🖼️ HD ছবি</button>
          </div>
          <div id="_bvd_box" style="max-height:110px;overflow:auto;font-size:10px;color:#67E8F9;">ভিডিও ওপেন করে স্ক্যান চাপো বা ছবিতে চাপ দিয়ে ধরো!</div>
        </div>

        <!-- TAB 6: LIVE DEV CONSOLE + ZOOM SLIDER -->
        <div id="_bb_dv" style="display:none;">
          <textarea id="_bdv_js" placeholder="Live JS বা CSS কোড লেখো..." style="width:100%;height:54px;box-sizing:border-box;background:#05130E;color:#FACC15;border:1px solid #F43F5E;border-radius:5px;padding:4px;font-size:10.5px;"></textarea>
          <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:4px;margin-top:4px;">
            <button id="_bdv_run" style="background:#00E676;color:#000;border:0;border-radius:5px;padding:5px;font-weight:800;font-size:9.5px;">▶ Run JS</button>
            <button id="_bdv_css" style="background:#A855F7;color:#fff;border:0;border-radius:5px;padding:5px;font-weight:700;font-size:9.5px;">🎨 CSS</button>
            <button id="_bdv_ck" style="background:#F59E0B;color:#000;border:0;border-radius:5px;padding:5px;font-weight:800;font-size:9.5px;">🍪 Cookie</button>
            <button id="_bdv_clr" style="background:#E11D48;color:#fff;border:0;border-radius:5px;padding:5px;font-weight:700;font-size:9.5px;">🧹 ClrLS</button>
            <button id="_bdv_fnd" style="background:#0284C7;color:#fff;border:0;border-radius:5px;padding:5px;font-weight:700;font-size:9.5px;">🔎 Find</button>
            <button id="_bdv_rld" style="background:#0D9488;color:#fff;border:0;border-radius:5px;padding:5px;font-weight:700;font-size:9.5px;">⏱️ AutoR</button>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;margin-top:5px;">
            <span id="_bdv_zlbl" style="font-size:10px;color:#FACC15;">🔎 জুম: ${initState.zoom || 85}%</span>
            <button id="_bdv_z85" style="background:#14532D;color:#00E676;border:0;border-radius:4px;padding:2px 6px;font-size:9.5px;font-weight:700;">Reset 85%</button>
          </div>
          <input id="_bdv_zm" type="range" min="50" max="130" step="5" value="${initState.zoom || 85}" style="width:100%;">
        </div>

        <!-- TAB 7: QUICK SUPERKIT -->
        <div id="_bb_kt" style="display:none;">
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:5px;">
            <button id="_bkt_tm" style="background:#10B981;color:#000;border:0;border-radius:6px;padding:7px;font-weight:800;font-size:10px;">📧 Temp Mail</button>
            <button id="_bkt_sh" style="background:#F59E0B;color:#000;border:0;border-radius:6px;padding:7px;font-weight:800;font-size:10px;">🔗 Shortener</button>
            <button id="_bkt_sk" style="background:#0284C7;color:#fff;border:0;border-radius:6px;padding:7px;font-weight:700;font-size:10px;">🧰 UTM / Calc</button>
            <button id="_bkt_tr" style="background:#6366F1;color:#fff;border:0;border-radius:6px;padding:7px;font-weight:700;font-size:10px;">🌐 বাংলা অনুবাদ</button>
            <button id="_bkt_ss" style="background:#334155;color:#fff;border:0;border-radius:6px;padding:7px;font-weight:700;font-size:10px;">📸 ক্লিন স্ক্রিন</button>
            <button id="_bkt_cu" style="background:#EC4899;color:#fff;border:0;border-radius:6px;padding:7px;font-weight:700;font-size:10px;">📋 পেজ URL কপি</button>
          </div>
        </div>

        <!-- TAB 8: PERSISTENT CLIPBOARD VAULT -->
        <div id="_bb_cl" style="display:none;">
          <div style="display:flex;gap:4px;margin-bottom:4px;">
            <input id="_bcl_in" placeholder="অফার লিংক / ক্যাপশন সেভ করো..." style="flex:1;background:#05130E;color:#fff;border:1px solid #FACC15;border-radius:5px;padding:4px;font-size:10.5px;">
            <button id="_bcl_add" style="background:#00E676;color:#000;border:0;border-radius:5px;padding:4px 8px;font-weight:800;">➕</button>
          </div>
          <div id="_bcl_list" style="max-height:115px;overflow:auto;"></div>
        </div>
      </div>
    `;
    document.body.appendChild(wrap);

    const fab = document.getElementById("_b30_fab"), aiFab = document.getElementById("_b30_ai_fab"), panel = document.getElementById("_b30_panel");
    function clamp(rV, bV) {
      const vw = Math.max(260, window.innerWidth || 360), vh = Math.max(400, window.innerHeight || 700);
      const op = panel.style.display !== "none";
      const cr = Math.max(8, Math.min(op ? Math.max(10, vw - 298) : Math.max(10, vw - 135), isNaN(rV) ? 10 : rV));
      const cb = Math.max(64, Math.min(op ? Math.max(70, vh - 360) : Math.max(70, vh - 110), isNaN(bV) ? 86 : bV));
      wrap.style.right = cr + "px"; wrap.style.bottom = cb + "px";
      return { right: cr, bottom: cb };
    }
    const savedPos = JSON.parse(localStorage.getItem("_b30_pos") || '{"right":10,"bottom":86}');
    clamp(savedPos.right, savedPos.bottom);
    window.addEventListener("resize", () => clamp(parseFloat(wrap.style.right), parseFloat(wrap.style.bottom)));

    let sx = 0, sy = 0, sr = 10, sb = 86, dr = false;
    fab.addEventListener("touchstart", e => { const t = e.touches[0]; sx = t.clientX; sy = t.clientY; sr = parseFloat(wrap.style.right) || 10; sb = parseFloat(wrap.style.bottom) || 86; dr = false; }, { passive: true });
    fab.addEventListener("touchmove", e => { const t = e.touches[0]; const dx = sx - t.clientX, dy = sy - t.clientY; if (Math.abs(dx) > 6 || Math.abs(dy) > 6) { dr = true; clamp(sr + dx, sb + dy); } }, { passive: true });
    fab.addEventListener("touchend", () => { const c = clamp(parseFloat(wrap.style.right), parseFloat(wrap.style.bottom)); if (dr) localStorage.setItem("_b30_pos", JSON.stringify(c)); });
    fab.addEventListener("click", () => { if (!dr) { panel.style.display = panel.style.display === "none" ? "block" : "none"; clamp(parseFloat(wrap.style.right), parseFloat(wrap.style.bottom)); } });
    aiFab.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.openAiStudio(); };
    document.getElementById("_b30_close").onclick = () => { panel.style.display = "none"; clamp(parseFloat(wrap.style.right), parseFloat(wrap.style.bottom)); };

    const allTabs = ["_bb_id","_bb_au","_bb_cd","_bb_ai","_bb_vd","_bb_dv","_bb_kt","_bb_cl"];
    const showTab = (id) => allTabs.forEach(b => { const e = document.getElementById(b); if (e) e.style.display = b === id ? "block" : "none"; });
    document.getElementById("_bt_id").onclick = () => showTab("_bb_id");
    document.getElementById("_bt_au").onclick = () => showTab("_bb_au");
    document.getElementById("_bt_cd").onclick = () => showTab("_bb_cd");
    document.getElementById("_bt_ai").onclick = () => showTab("_bb_ai");
    document.getElementById("_bt_vd").onclick = () => showTab("_bb_vd");
    document.getElementById("_bt_dv").onclick = () => showTab("_bb_dv");
    document.getElementById("_bt_kt").onclick = () => showTab("_bb_kt");
    document.getElementById("_bt_cl").onclick = () => { showTab("_bb_cl"); renderClips(); };

    // TAB 1: Offline Identity from 500+ Names DB
    let curId = null;
    function genId() {
      try { if (window.BrsrBridge) curId = JSON.parse(window.BrsrBridge.genOfflineId()); } catch (e) {}
      if (!curId) curId = { name: "Liam Carter", user: "liamc" + Math.floor(1000 + Math.random()*8999), dob: "May 14, 1997", pass: "Li#847291ca!" };
      document.getElementById("_bid_out").value = `Name: ${curId.name}\nUser: @${curId.user}\nDOB: ${curId.dob}\nPass: ${curId.pass}`;
    }
    document.getElementById("_bid_gen").onclick = genId;
    document.getElementById("_bid_cp").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("Offline ID", document.getElementById("_bid_out").value); };
    document.getElementById("_bid_sv").onclick = () => { if (curId && window.BrsrBridge) { window.BrsrBridge.onCredsCaptured("", "", curId.pass); alert("পাসওয়ার্ড সেভ হয়েছে ✅"); } };
    document.getElementById("_bid_fill").onclick = () => {
      if (!curId) genId();
      const setV = (el, val) => {
        const p = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, "value");
        if (p && p.set) p.set.call(el, val); else el.value = val;
        el.dispatchEvent(new Event("input", { bubbles: true }));
        el.dispatchEvent(new Event("change", { bubbles: true }));
      };
      document.querySelectorAll("input").forEach(el => {
        const k = ((el.name || "") + " " + (el.autocomplete || "") + " " + (el.placeholder || "")).toLowerCase();
        if (el.type === "password" || k.includes("pass")) setV(el, curId.pass);
        else if (k.includes("name") && !k.includes("user")) setV(el, curId.name);
        else if (k.includes("user")) setV(el, curId.user);
      });
    };

    // TAB 2: Wire to x_turbo_automator_v3.js
    const stAuto = (m) => { const e = document.getElementById("_ba_st"); if (e) e.textContent = m; };
    if (window.__b30Auto) window.__b30Auto.onStatus(stAuto);
    document.getElementById("_bsp_safe").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.setSpeedMode("SAFE"); stAuto("🐢 SAFE Mode অ্যাক্টিভ!"); };
    document.getElementById("_bsp_fast").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.setSpeedMode("FAST"); stAuto("⚡ FAST Mode অ্যাক্টিভ!"); };
    document.getElementById("_bsp_turbo").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.setSpeedMode("TURBO"); stAuto("🔥 TURBO Mode অ্যাক্টিভ!"); };
    document.getElementById("_ba_stop").onclick = () => { if (window.__b30Auto) window.__b30Auto.stopAll(); };
    document.getElementById("_ba_warm").onclick = () => { if (window.__b30Auto) window.__b30Auto.toggleWarmer(); };
    document.getElementById("_ba_like").onclick = () => { if (window.__b30Auto) window.__b30Auto.autoLike(""); };
    document.getElementById("_ba_fol").onclick = () => { if (window.__b30Auto) window.__b30Auto.autoFollow(); };
    document.getElementById("_ba_bm").onclick = () => { if (window.__b30Auto) window.__b30Auto.autoBookmark(); };
    document.getElementById("_ba_rt").onclick = () => { if (window.__b30Auto) window.__b30Auto.autoRetweet(); };
    document.getElementById("_ba_rep").onclick = () => { if (window.__b30Auto) window.__b30Auto.quickReplyDrop(""); };
    document.getElementById("_ba_lnk").onclick = () => { if (window.__b30Auto) window.__b30Auto.scrapeTweetLinks(); };
    document.getElementById("_ba_hdl").onclick = () => { if (window.__b30Auto) window.__b30Auto.scrapeHandles(); };
    document.getElementById("_ba_bio").onclick = () => { if (window.__b30Auto) window.__b30Auto.cloneProfileInfo(); };
    document.getElementById("_ba_cb").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.triggerBanComeback(); };

    // TAB 3: X Video Card Studio
    document.getElementById("_bcd_open").onclick = () => { panel.style.display = "none"; if (window.__b30Card) window.__b30Card.open(); };
    document.getElementById("_bcd_xr").onclick = () => {
      const m = window.__b30Card ? window.__b30Card.xray() : "";
      if (m && window.BrsrBridge) window.BrsrBridge.copyText("Card URI", m);
      else alert("পেজে কোনো card:// পাওয়া যায়নি!");
    };
    document.getElementById("_bcd_dbg").onclick = () => { alert(window.__b30Card ? (window.__b30Card.getLogs() || "এখনো কোনো কার্ড লগ নেই!") : "No Card Engine"); };
    document.getElementById("_bcd_spg").onclick = () => {
      const raw = document.getElementById("_bcd_sp").value.trim() || "{Watch|Check} this {now|fast} {🔥|⚡}👇";
      const out = window.BrsrBridge ? window.BrsrBridge.spinText(raw) : raw;
      if (window.BrsrBridge) window.BrsrBridge.copyText("Spun Text", out);
    };

    // TAB 4: AI Studio + API + Offline Niche AI
    document.getElementById("_bai_web").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.openAiStudio(); };
    document.getElementById("_bai_p1").onclick = () => { if (window.BrsrBridge) document.getElementById("_bai_out").value = window.BrsrBridge.genOfflineAi("viral_hooks", document.getElementById("_bai_in").value); };
    document.getElementById("_bai_p2").onclick = () => { if (window.BrsrBridge) document.getElementById("_bai_out").value = window.BrsrBridge.genOfflineAi("cpa_captions", document.getElementById("_bai_in").value); };
    document.getElementById("_bai_p3").onclick = () => { if (window.BrsrBridge) document.getElementById("_bai_out").value = window.BrsrBridge.genOfflineAi("mega_file_teasers", document.getElementById("_bai_in").value); };
    document.getElementById("_bai_hist").onclick = () => {
      try {
        const arr = JSON.parse(window.BrsrBridge ? window.BrsrBridge.getAiHistory() : "[]");
        if (!arr.length) return alert("AI চ্যাট হিস্ট্রি এখনো খালি!");
        document.getElementById("_bai_out").value = arr.slice(0, 6).map(x => "Q: " + x.q + "\nA: " + x.a).join("\n---\n");
      } catch (e) {}
    };
    document.getElementById("_bai_go").onclick = async () => {
      const prompt = document.getElementById("_bai_in").value.trim() || "Write a short viral X hook under 120 chars";
      const out = document.getElementById("_bai_out");
      let cfg = {}; try { if (window.BrsrBridge) cfg = JSON.parse(window.BrsrBridge.getAiConfig() || "{}"); } catch (e) {}
      const key = (cfg.key || "").trim(), prov = (cfg.provider || "gemini").toLowerCase(), model = (cfg.model || "gemini-2.0-flash").trim(), customUrl = (cfg.url || "").trim();
      let ans = "";
      if (key.length > 10) {
        out.value = "🤖 Online AI উত্তর তৈরি হচ্ছে...";
        try {
          if (prov === "gemini") {
            const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(key)}`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ contents: [{ parts: [{ text: prompt }] }] }) });
            const j = await r.json(); ans = j.candidates?.[0]?.content?.parts?.[0]?.text || "";
          } else {
            const ep = customUrl || (prov === "groq" ? "https://api.groq.com/openai/v1/chat/completions" : (prov === "openrouter" ? "https://openrouter.ai/api/v1/chat/completions" : "https://api.openai.com/v1/chat/completions"));
            const r = await fetch(ep, { method: "POST", headers: { "Content-Type": "application/json", "Authorization": "Bearer " + key }, body: JSON.stringify({ model: model || "gpt-4o-mini", messages: [{ role: "user", content: prompt }] }) });
            const j = await r.json(); ans = j.choices?.[0]?.message?.content || "";
          }
        } catch (e) {}
      }
      if (!ans) ans = window.BrsrBridge ? window.BrsrBridge.genOfflineAi("viral_hooks", prompt) : (prompt + " 🔥👇");
      out.value = ans.trim();
      if (window.BrsrBridge) window.BrsrBridge.saveAiTurn(prompt, ans.trim());
    };
    document.getElementById("_bai_cp").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("AI কপি", document.getElementById("_bai_out").value); };
    document.getElementById("_bai_ins").onclick = () => {
      const txt = document.getElementById("_bai_out").value.trim(); if (!txt) return;
      const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"],textarea,input[type="text"]');
      if (tb) { tb.focus(); document.execCommand("insertText", false, txt); panel.style.display = "none"; }
      else if (window.BrsrBridge) window.BrsrBridge.copyText("AI কপি", txt);
    };

    // TAB 5: Universal All-Site Video & HD Image Sniffer
    document.getElementById("_bvd_go").onclick = async () => {
      const box = document.getElementById("_bvd_box");
      box.innerHTML = "<div style='color:#FACC15;'>🔍 সব সাইট + ৩-API MP4 স্ক্যান হচ্ছে...</div>";
      const targetUrl = document.getElementById("_bvd_in").value.trim() || location.href;
      const tid = (targetUrl.match(/status\/(\d{15,22})/) || [])[1] || "";
      const mp4s = [];
      if (tid && window.__b30Sniff) (await window.__b30Sniff.extractTweetMp4(tid)).forEach(u => { if (!mp4s.includes(u)) mp4s.push(u); });
      if (window.__b30Sniff) window.__b30Sniff.scanPageHtml5Media().forEach(u => { if (!mp4s.includes(u)) mp4s.push(u); });
      box.innerHTML = "";
      if (!mp4s.length) { box.innerHTML = "<div style='color:#FDA4AF;'>কোনো প্লেয়েবল MP4 পাওয়া যায়নি—ভিডিওটা ১ সেকেন্ড প্লে করে আবার স্ক্যান দাও!</div>"; return; }
      mp4s.slice(0, 3).forEach((v, i) => {
        const row = document.createElement("div"); row.style.cssText = "display:flex;gap:4px;margin-bottom:5px;background:#05130E;padding:4px;border-radius:6px;";
        const bCp = document.createElement("button"); bCp.textContent = "📋 কপি MP4 #" + (i + 1); bCp.style.cssText = "flex:1;background:#FACC15;color:#000;border:0;border-radius:5px;padding:5px;font-size:10px;font-weight:800;";
        bCp.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("MP4 #" + (i + 1), v); };
        const bDl = document.createElement("button"); bDl.textContent = "📥 নামাও"; bDl.style.cssText = "background:#00E676;color:#000;border:0;border-radius:5px;padding:5px 8px;font-size:10px;font-weight:800;";
        bDl.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.downloadUrl(v); };
        row.appendChild(bCp); row.appendChild(bDl); box.appendChild(row);
      });
    };
    document.getElementById("_bvd_im").onclick = () => {
      const imgs = window.__b30Sniff ? window.__b30Sniff.scanAllHdImages() : [];
      if (imgs.length && window.BrsrBridge) window.BrsrBridge.copyText("HD Images (" + imgs.length + ")", imgs.join("\n"));
      else alert("পেজে কোনো HD ছবি পাওয়া যায়নি!");
    };

    // TAB 6: Live Dev Console + Live 50-130% Zoom Slider
    let autoRel = null;
    document.getElementById("_bdv_run").onclick = () => { try { alert("Result:\n" + String(eval(document.getElementById("_bdv_js").value))); } catch (e) { alert("JS Error:\n" + e); } };
    document.getElementById("_bdv_css").onclick = () => { const s = document.createElement("style"); s.textContent = document.getElementById("_bdv_js").value; document.head.appendChild(s); alert("CSS ইনজেক্ট হয়েছে ✅"); };
    document.getElementById("_bdv_ck").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("Doc Cookies", document.cookie || "(HttpOnly/Empty)"); };
    document.getElementById("_bdv_clr").onclick = () => { try { localStorage.clear(); sessionStorage.clear(); alert("LocalStorage পরিষ্কার হয়েছে ✅"); } catch (e) {} };
    document.getElementById("_bdv_fnd").onclick = () => { const q = prompt("পেজে কী খুঁজবে?"); if (q && window.find) window.find(q); };
    document.getElementById("_bdv_rld").onclick = () => {
      if (autoRel) { clearInterval(autoRel); autoRel = null; alert("অটো রিলোড বন্ধ ✅"); }
      else { const sec = parseInt(prompt("কত সেকেন্ড পরপর রিলোড হবে?", "30") || "0", 10); if (sec >= 5) { autoRel = setInterval(() => location.reload(), sec * 1000); alert("প্রতি " + sec + " সেকেন্ডে অটো রিলোড চালু ⏱️"); } }
    };
    const zmEl = document.getElementById("_bdv_zm"), zLbl = document.getElementById("_bdv_zlbl");
    zmEl.oninput = () => {
      const z = parseInt(zmEl.value, 10) || 85;
      zLbl.textContent = "🔎 জুম: " + z + "%";
      document.documentElement.style.zoom = String(z / 100.0);
      if (window.BrsrBridge) window.BrsrBridge.setZoomPct(z);
    };
    document.getElementById("_bdv_z85").onclick = () => {
      zmEl.value = 85; zLbl.textContent = "🔎 জুম: 85%";
      document.documentElement.style.zoom = "0.85";
      if (window.BrsrBridge) window.BrsrBridge.setZoomPct(85);
    };

    // TAB 7: Quick SuperKit
    document.getElementById("_bkt_tm").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.openTempMailDialog(); };
    document.getElementById("_bkt_sh").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.openShortenerDialog(); };
    document.getElementById("_bkt_sk").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.openSuperKitDialog(); };
    document.getElementById("_bkt_tr").onclick = () => { location.href = "https://translate.google.com/translate?sl=auto&tl=bn&u=" + encodeURIComponent(location.href); };
    document.getElementById("_bkt_ss").onclick = () => { wrap.style.display = "none"; setTimeout(() => { wrap.style.display = ""; }, 5000); };
    document.getElementById("_bkt_cu").onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("Page URL", location.href); };

    // TAB 8: Persistent Clipboard Vault (30 Snippets)
    function renderClips() {
      const box = document.getElementById("_bcl_list"); box.innerHTML = "";
      let arr = []; try { arr = JSON.parse(localStorage.getItem("_b30_clips") || "[]"); } catch (e) {}
      if (!arr.length) { box.innerHTML = "<div style='color:#94A3B8;font-size:10px;'>অফার লিংক বা ক্যাপশন সেভ করে রাখো!</div>"; return; }
      arr.forEach((txt, i) => {
        const row = document.createElement("div"); row.style.cssText = "display:flex;gap:4px;margin-bottom:4px;";
        const b = document.createElement("button"); b.textContent = "📋 " + txt.slice(0, 26); b.style.cssText = "flex:1;background:#14532D;color:#fff;border:0;border-radius:5px;padding:5px;font-size:10px;text-align:left;";
        b.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText("Clip", txt); };
        const d = document.createElement("button"); d.textContent = "✕"; d.style.cssText = "background:#E11D48;color:#fff;border:0;border-radius:5px;padding:5px 7px;font-size:10px;";
        d.onclick = () => { arr.splice(i, 1); localStorage.setItem("_b30_clips", JSON.stringify(arr)); renderClips(); };
        row.appendChild(b); row.appendChild(d); box.appendChild(row);
      });
    }
    document.getElementById("_bcl_add").onclick = () => {
      const v = document.getElementById("_bcl_in").value.trim(); if (!v) return;
      let arr = []; try { arr = JSON.parse(localStorage.getItem("_b30_clips") || "[]"); } catch (e) {}
      arr.unshift(v); localStorage.setItem("_b30_clips", JSON.stringify(arr.slice(0, 30)));
      document.getElementById("_bcl_in").value = ""; renderClips();
    };
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", mount);
  else mount();
})();

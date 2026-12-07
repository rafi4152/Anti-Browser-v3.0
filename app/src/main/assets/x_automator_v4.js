(function() {
  if (window.__b40Auto) return;

  // 1. X HOME SIGN-IN BUTTON LAYOUT-SHIFT STABILIZER (Stops Sign-in button jumping/shrinking right before tap!)
  (function stabilizeXSignIn() {
    try {
      if (!location.hostname.includes("x.com") && !location.hostname.includes("twitter.com")) return;
      if (!document.getElementById("_b40_x_stable")) {
        const st = document.createElement("style");
        st.id = "_b40_x_stable";
        st.textContent = `
          #credential_picker_container, iframe[src*="accounts.google.com/gsi"], [data-testid="BottomBar"] {
            display: none !important;
            height: 0 !important;
            pointer-events: none !important;
          }
          html, body {
            min-height: 100vh !important;
            overflow-anchor: none !important;
          }
          a[data-testid="loginButton"], a[data-testid="signupButton"] {
            min-height: 44px !important;
            transition: none !important;
          }
        `;
        (document.head || document.documentElement).appendChild(st);
      }
    } catch (e) {}
  })();

  let running = false, timer = null, done = 0, target = 25, action = "like", keyword = "";
  const seen = new WeakSet();

  function stop(msg) {
    running = false;
    if (timer) { clearTimeout(timer); timer = null; }
    const st = document.getElementById("_b40_st");
    if (st) st.textContent = msg || "🛑 বন্ধ করা হয়েছে";
  }

  function isLockedOrCaptcha() {
    const u = location.href.toLowerCase();
    if (u.includes("/account/access") || u.includes("arkoselabs") || u.includes("challenge")) return true;
    const t = (document.body?.innerText || "").slice(0, 950).toLowerCase();
    return t.includes("account has been locked") || t.includes("your account is suspended") || t.includes("verify your identity");
  }

  function safeClick(btn) {
    if (!btn || btn.disabled) return false;
    if (btn.tagName === "A" || (btn.closest && btn.closest("a[href^='http']"))) return false;
    try { btn.scrollIntoView({ behavior: "smooth", block: "center" }); btn.click(); return true; }
    catch (e) { return false; }
  }

  function findNext() {
    let sel = '[data-testid="like"]';
    if (action === "follow") sel = '[data-testid$="-follow"]';
    else if (action === "bookmark") sel = '[data-testid="bookmark"]';
    else if (action === "retweet") sel = '[data-testid="retweet"]';
    else if (action === "unlike") sel = '[data-testid="unlike"]';
    else if (action === "unfollow") sel = '[data-testid$="-unfollow"]';
    else if (action === "mix") {
      const pool = ['[data-testid="like"]', '[data-testid="bookmark"]', '[data-testid$="-follow"]'];
      sel = pool[Math.floor(Math.random() * pool.length)];
    }
    for (const btn of document.querySelectorAll(sel)) {
      if (seen.has(btn)) continue;
      const r = btn.getBoundingClientRect();
      if (r.width === 0 || r.height === 0) continue;
      if (keyword) {
        const art = btn.closest ? btn.closest("article") : null;
        if (!art || !art.innerText.toLowerCase().includes(keyword.toLowerCase())) continue;
      }
      return btn;
    }
    return null;
  }

  function humanDelay(n) {
    const base = 1350 + Math.floor(Math.random() * 1650);
    const jitter = Math.floor(Math.random() * 480);
    const pause = (n > 0 && n % 6 === 0) ? (3200 + Math.floor(Math.random() * 2800)) : 0;
    return base + jitter + pause;
  }

  function step() {
    if (!running) return;
    if (isLockedOrCaptcha()) {
      if (window.B40Bridge) window.B40Bridge.onAccountSuspended();
      stop("🛡️ ক্যাপচা/লক ধরা পড়েছে — সেফলি পজ!");
      return;
    }
    if (done >= target) {
      if (window.B40Bridge) window.B40Bridge.awardPoints(25, "Anti-Bot " + action + " x" + done);
      stop("🎉 সম্পন্ন! মোট " + done + "/" + target + " সফল ✅");
      return;
    }
    const st = document.getElementById("_b40_st");
    const btn = findNext();
    if (!btn) {
      window.scrollBy({ top: 360 + Math.floor(Math.random() * 340), behavior: "smooth" });
      if (st) st.textContent = `👀 নতুন পোস্ট লোড হচ্ছে... (${done}/${target})`;
      timer = setTimeout(step, 1550 + Math.floor(Math.random() * 900));
      return;
    }
    seen.add(btn);
    if (safeClick(btn)) {
      if (action === "retweet") setTimeout(() => document.querySelector('[data-testid="retweetConfirm"]')?.click(), 320);
      if (action === "unfollow") setTimeout(() => document.querySelector('[data-testid="confirmationSheetConfirm"]')?.click(), 320);
      done++;
      const d = humanDelay(done);
      if (st) st.textContent = `✅ ${done}/${target} • ⏳ ${(d / 1000).toFixed(1)}s অ্যান্টি-বট ডিলে`;
      timer = setTimeout(step, d);
    } else {
      timer = setTimeout(step, 900);
    }
  }

  function open(mode, title) {
    action = mode || "like";
    let box = document.getElementById("_b40_pop");
    if (!box) {
      box = document.createElement("div"); box.id = "_b40_pop";
      box.style.cssText = "position:fixed;left:50%;top:64px;transform:translateX(-50%);z-index:2147483647;width:288px;background:#0B1222;color:#F8FAFC;border:1.8px solid #00E5FF;border-radius:16px;padding:12px;box-shadow:0 14px 36px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <b id="_b40_ttl" style="color:#00E5FF;font-size:12.5px;">⚡ X Anti-Bot Runner</b>
          <span id="_b40_x" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 7px;">✕</span>
        </div>
        <div style="display:flex;gap:4px;margin-bottom:7px;">
          <button class="_b40_p" data-n="10" style="flex:1;background:#162136;color:#38BDF8;border:1px solid #38BDF8;border-radius:7px;padding:6px 2px;font-weight:800;">10</button>
          <button class="_b40_p" data-n="30" style="flex:1;background:#162136;color:#10B981;border:1px solid #10B981;border-radius:7px;padding:6px 2px;font-weight:800;">30</button>
          <button class="_b40_p" data-n="50" style="flex:1;background:#162136;color:#F59E0B;border:1px solid #F59E0B;border-radius:7px;padding:6px 2px;font-weight:800;">50</button>
          <button class="_b40_p" data-n="70" style="flex:1;background:#162136;color:#A855F7;border:1px solid #A855F7;border-radius:7px;padding:6px 2px;font-weight:800;">70</button>
          <button class="_b40_p" data-n="100" style="flex:1;background:#162136;color:#EC4899;border:1px solid #EC4899;border-radius:7px;padding:6px 2px;font-weight:800;">100</button>
        </div>
        <input id="_b40_cnt" type="number" min="1" max="500" value="25" placeholder="কাস্টম সংখ্যা" style="width:100%;box-sizing:border-box;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:7px;margin-bottom:6px;font-size:12px;font-weight:700;">
        <input id="_b40_kw" placeholder="অপশনাল কিওয়ার্ড (খালি = সব পোস্ট)" style="width:100%;box-sizing:border-box;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;margin-bottom:8px;font-size:11px;">
        <div style="display:flex;gap:6px;">
          <button id="_b40_go" style="flex:1;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:8px;padding:8px;font-weight:900;font-size:12px;">🚀 শুরু করো</button>
          <button id="_b40_stp" style="background:#EF4444;color:#fff;border:0;border-radius:8px;padding:8px 12px;font-weight:900;font-size:12px;">🛑</button>
        </div>
        <div id="_b40_st" style="color:#F59E0B;font-size:10.5px;margin-top:7px;text-align:center;">🛡️ Anti-Link-Click Guard ON</div>
      `;
      document.body.appendChild(box);
      document.getElementById("_b40_x").onclick = () => { stop(); box.style.display = "none"; };
      document.getElementById("_b40_stp").onclick = () => stop("🛑 বন্ধ করা হয়েছে");
      box.querySelectorAll("._b40_p").forEach(b => b.onclick = () => document.getElementById("_b40_cnt").value = b.getAttribute("data-n"));
      document.getElementById("_b40_go").onclick = () => {
        target = Math.max(1, Math.min(500, parseInt(document.getElementById("_b40_cnt").value, 10) || 15));
        keyword = document.getElementById("_b40_kw").value.trim();
        done = 0; running = true;
        document.getElementById("_b40_st").textContent = `⚡ চলছে (0/${target})...`;
        step();
      };
    }
    box.style.display = "";
    document.getElementById("_b40_ttl").textContent = "⚡ " + (title || "X Anti-Bot Runner");
  }

  setTimeout(() => {
    try {
      const a = document.querySelector('a[data-testid="AppTabBar_Profile_Link"]');
      if (a && window.B40Bridge) {
        const u = (a.getAttribute("href") || "").replace("/", "").trim();
        if (u && /^[A-Za-z0-9_]{1,15}$/.test(u)) window.B40Bridge.onUserDetected(u);
      }
      if (isLockedOrCaptcha() && window.B40Bridge) window.B40Bridge.onAccountSuspended();
    } catch (e) {}
  }, 1800);

  window.__b40Auto = { open, stop };
})();

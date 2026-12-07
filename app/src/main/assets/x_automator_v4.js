(function() {
  if (window.__b40Auto) return;

  // 1. X HOME SIGN-IN STABILIZER + FULL-SCREEN TAP-TO-SIGNIN & TAP-TO-CONTINUE LOCKS!
  (function installSmartTapLocks() {
    try {
      if (!location.hostname.includes("x.com") && !location.hostname.includes("twitter.com")) return;
      if (!document.getElementById("_b40_x_stable")) {
        const st = document.createElement("style");
        st.id = "_b40_x_stable";
        st.textContent = `
          #credential_picker_container, iframe[src*="accounts.google.com/gsi"] {
            display: none !important;
            height: 0 !important;
            pointer-events: none !important;
          }
          html, body {
            min-height: 100dvh !important;
            overflow-anchor: none !important;
          }
          a[data-testid="loginButton"], a[data-testid="signupButton"] {
            min-height: 44px !important;
            transition: none !important;
            box-shadow: 0 0 14px rgba(0, 229, 255, 0.75) !important;
            border: 1.5px solid #00E5FF !important;
          }
        `;
        (document.head || document.documentElement).appendChild(st);
      }

      function isOwnUi(t) {
        return t && t.closest && t.closest("#_b40_pop, #_b40c_box, #_b40_dl");
      }

      function findLandingSignInOrSignUpBtn() {
        if (document.querySelector('[data-testid="AppTabBar_Profile_Link"]')) return null;
        // Look for Sign in / Log in or Create account buttons on landing splash (6441.jpg)
        const direct = document.querySelector('a[data-testid="loginButton"], a[href="/login"], a[href*="/i/flow/login"], a[data-testid="signupButton"], a[href="/i/flow/signup"]');
        if (direct) return direct;
        const bodyTxt = (document.body?.innerText || "");
        if (bodyTxt.includes("Already have an account?") || bodyTxt.includes("Get the app")) {
          const btns = [...document.querySelectorAll('a, button, [role="button"]')];
          return btns.find(el => /^(sign in|log in|create account|sign up)$/i.test((el.innerText || "").trim())) || null;
        }
        return null;
      }

      function findOnboardingContinueBtn() {
        if (document.querySelector('[data-testid="AppTabBar_Profile_Link"]')) return null;
        const u = location.href.toLowerCase();
        const hasInput = Boolean(document.querySelector('input[type="text"], input[type="email"], input[type="tel"], input[type="password"], input[autocomplete="username"], input[name="text"]'));
        if (!hasInput && !u.includes("onboarding") && !u.includes("/flow/login") && !u.includes("/flow/signup")) return null;
        const candidates = [...document.querySelectorAll('button, [role="button"], a[role="button"]')];
        return candidates.find(el => {
          const txt = (el.innerText || "").trim();
          if (!txt) return false;
          if (/google|apple|phone|terms|privacy|cookie|forgot/i.test(txt)) return false;
          return /^(continue|next|log in|sign in)$/i.test(txt);
        }) || null;
      }

      let lastLockFire = 0;
      function handleLockedTap(e) {
        const t = e.target;
        if (isOwnUi(t)) return;
        const now = Date.now();
        if (now - lastLockFire < 320) return;

        // Case A: Onboarding / Email Login Screen (6442.jpg) — allow tapping/typing inside <input>/<textarea>, redirect ALL OTHER taps to "Continue"!
        const contBtn = findOnboardingContinueBtn();
        if (contBtn) {
          if (t && (t.tagName === "INPUT" || t.tagName === "TEXTAREA" || (t.closest && t.closest("label, input, textarea")))) {
            return; // User is typing/pasting email or password — allow normally!
          }
          lastLockFire = now;
          e.preventDefault();
          e.stopPropagation();
          e.stopImmediatePropagation();
          contBtn.click();
          return;
        }

        // Case B: Logged-out X Landing Page (6441.jpg) — redirect EVERY tap anywhere on the page directly to Sign in / Sign up!
        const signBtn = findLandingSignInOrSignUpBtn();
        if (signBtn) {
          lastLockFire = now;
          e.preventDefault();
          e.stopPropagation();
          e.stopImmediatePropagation();
          signBtn.click();
          if (signBtn.tagName === "A" && signBtn.href) {
            setTimeout(() => {
              if (findLandingSignInOrSignUpBtn()) location.href = signBtn.href;
            }, 180);
          }
        }
      }

      document.addEventListener("click", handleLockedTap, true);
      document.addEventListener("touchend", handleLockedTap, true);
    } catch (e) {}
  })();

  // 2. LIVE USERNAME & SUSPENSION DETECTOR (Intercepts X API responses + DOM profile link)
  let reportedUser = "";
  function reportUsername(u) {
    if (!u || typeof u !== "string") return;
    const clean = u.replace("@", "").trim();
    if (!/^[A-Za-z0-9_]{1,15}$/.test(clean)) return;
    if (["home", "explore", "notifications", "messages", "i", "settings", "login", "signup", "x", "twitter"].includes(clean.toLowerCase())) return;
    if (reportedUser === clean) return;
    reportedUser = clean;
    if (window.B40Bridge && window.B40Bridge.onUserDetected) {
      window.B40Bridge.onUserDetected(clean);
    }
  }

  function scanDomForUsername() {
    try {
      const profLink = document.querySelector('a[data-testid="AppTabBar_Profile_Link"]');
      if (profLink) {
        const href = (profLink.getAttribute("href") || "").replace(/^\/+/, "").split("/")[0];
        if (href) reportUsername(href);
      }
      const acctBtn = document.querySelector('[data-testid="SideNav_AccountSwitcher_Button"]');
      if (acctBtn) {
        const m = (acctBtn.innerText || "").match(/@([A-Za-z0-9_]{1,15})/);
        if (m) reportUsername(m[1]);
      }
    } catch (e) {}
  }

  // Hook fetch & XHR to catch screen_name from settings.json or Viewer GraphQL immediately
  const _origFetchAuto = window.fetch;
  window.fetch = function(u, o) {
    return _origFetchAuto.apply(this, arguments).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("settings.json") || s.includes("Viewer") || s.includes("UserByScreenName")) {
          r.clone().text().then(txt => {
            const m = txt.match(/"screen_name"\s*:\s*"([A-Za-z0-9_]{1,15})"/);
            if (m) reportUsername(m[1]);
          }).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  setInterval(() => {
    scanDomForUsername();
    if (isLockedOrCaptcha() && window.B40Bridge) window.B40Bridge.onAccountSuspended();
  }, 2000);
  setTimeout(scanDomForUsername, 900);

  let running = false, timer = null, done = 0, target = 50, action = "mix", keyword = "", replyText = "";
  let useHumanCap = false, minMs = 40, maxMs = 280, minimized = false;
  const seen = new WeakSet();

  function stop(msg) {
    running = false;
    if (timer) { clearTimeout(timer); timer = null; }
    const st = document.getElementById("_b40_st");
    if (st) st.textContent = msg || "⏹ বন্ধ করা হয়েছে";
    updateMiniBadge();
  }

  function updateMiniBadge() {
    const mini = document.getElementById("_b40_mini");
    if (mini) mini.textContent = (running ? "⚡ " : "⏸ ") + done + "/" + target;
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
    try {
      btn.scrollIntoView({ behavior: "auto", block: "center" });
      btn.click();
      return true;
    } catch (e) { return false; }
  }

  function spinText(raw) {
    return (raw || "").replace(/\{([^{}]+)\}/g, (_, g) => {
      const p = g.split("|");
      return p[Math.floor(Math.random() * p.length)];
    });
  }

  function findNext() {
    if (action === "scroll") return { __scrollOnly: true };
    let sel = '[data-testid="like"]';
    if (action === "follow") sel = '[data-testid$="-follow"]';
    else if (action === "bookmark") sel = '[data-testid="bookmark"]';
    else if (action === "retweet") sel = '[data-testid="retweet"]';
    else if (action === "reply") sel = '[data-testid="reply"]';
    else if (action === "unlike") sel = '[data-testid="unlike"]';
    else if (action === "unfollow") sel = '[data-testid$="-unfollow"]';
    else if (action === "mix") {
      const pool = ['[data-testid="like"]', '[data-testid="bookmark"]', '[data-testid$="-follow"]', '[data-testid="retweet"]'];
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

  function nextDelayMs() {
    if (!useHumanCap) return 30 + Math.floor(Math.random() * 290);
    const lo = Math.max(20, Math.min(2000, minMs));
    const hi = Math.max(lo, Math.min(2000, maxMs));
    return lo + Math.floor(Math.random() * (hi - lo + 1));
  }

  function step() {
    if (!running) return;
    if (isLockedOrCaptcha()) {
      if (window.B40Bridge) window.B40Bridge.onAccountSuspended();
      stop("⚠️ ক্যাপচা/লক ধরা পড়েছে — স্টপ!");
      return;
    }
    if (done >= target) {
      if (window.B40Bridge) window.B40Bridge.awardPoints(30, "Storm " + action + " x" + done);
      stop("🎉 সম্পন্ন! মোট " + done + "/" + target + " সফল ✓");
      return;
    }
    const st = document.getElementById("_b40_st");
    const btn = findNext();
    if (!btn) {
      window.scrollBy({ top: 520 + Math.floor(Math.random() * 380), behavior: "auto" });
      if (st) st.textContent = `⚡ স্ক্রল করে টার্গেট খুঁজছে... (${done}/${target})`;
      updateMiniBadge();
      timer = setTimeout(step, 280);
      return;
    }
    if (btn.__scrollOnly) {
      window.scrollBy({ top: 480 + Math.floor(Math.random() * 320), behavior: "auto" });
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `👀 Feed Boost ${done}/${target} (${d}ms)`;
      updateMiniBadge();
      timer = setTimeout(step, d);
      return;
    }
    seen.add(btn);
    if (safeClick(btn)) {
      if (action === "retweet" || btn.getAttribute("data-testid") === "retweet") {
        setTimeout(() => document.querySelector('[data-testid="retweetConfirm"]')?.click(), 120);
      }
      if (action === "unfollow") {
        setTimeout(() => document.querySelector('[data-testid="confirmationSheetConfirm"]')?.click(), 120);
      }
      if (action === "reply") {
        setTimeout(() => {
          const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
          if (tb) {
            tb.focus();
            const txt = spinText(replyText || "{🔥 Fire clip!|💯 Worth watching!|⚡ Insane post!}");
            document.execCommand("insertText", false, txt);
            setTimeout(() => document.querySelector('[data-testid*="tweetButton"]')?.click(), 180);
          }
        }, 250);
      }
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `⚡ ${done}/${target} • ${d}ms তুফান স্পিড`;
      updateMiniBadge();
      timer = setTimeout(step, d);
    } else {
      timer = setTimeout(step, 140);
    }
  }

  function makeDraggable(el, handle) {
    let dragging = false, sx = 0, sy = 0, ox = 0, oy = 0, moved = false;
    handle.addEventListener("touchstart", e => {
      const t = e.touches[0];
      const r = el.getBoundingClientRect();
      el.style.transform = "none";
      el.style.left = r.left + "px";
      el.style.top = r.top + "px";
      el.style.right = "auto";
      sx = t.clientX; sy = t.clientY; ox = r.left; oy = r.top;
      dragging = true; moved = false;
    }, { passive: true });
    handle.addEventListener("touchmove", e => {
      if (!dragging) return;
      const t = e.touches[0];
      const dx = t.clientX - sx, dy = t.clientY - sy;
      if (Math.hypot(dx, dy) > 6) moved = true;
      const nx = Math.max(6, Math.min(window.innerWidth - el.offsetWidth - 6, ox + dx));
      const ny = Math.max(46, Math.min(window.innerHeight - el.offsetHeight - 10, oy + dy));
      el.style.left = nx + "px";
      el.style.top = ny + "px";
    }, { passive: true });
    handle.addEventListener("touchend", () => {
      dragging = false;
      if (minimized && !moved) toggleMinimize(false);
    }, { passive: true });
  }

  function toggleMinimize(min) {
    minimized = min;
    const full = document.getElementById("_b40_full_body");
    const mini = document.getElementById("_b40_mini");
    const box = document.getElementById("_b40_pop");
    if (!full || !mini || !box) return;
    if (min) {
      full.style.display = "none";
      mini.style.display = "flex";
      box.style.width = "auto";
      box.style.padding = "7px 12px";
      box.style.borderRadius = "999px";
      box.style.left = "auto";
      box.style.right = "10px";
      updateMiniBadge();
    } else {
      full.style.display = "block";
      mini.style.display = "none";
      box.style.width = "296px";
      box.style.padding = "11px";
      box.style.borderRadius = "16px";
    }
  }

  function open(mode, title) {
    action = mode || "mix";
    let box = document.getElementById("_b40_pop");
    if (!box) {
      box = document.createElement("div");
      box.id = "_b40_pop";
      box.style.cssText = "position:fixed;left:50%;top:62px;transform:translateX(-50%);z-index:2147483647;width:296px;background:rgba(11,18,34,0.96);color:#F8FAFC;border:1.8px solid #00E5FF;border-radius:16px;padding:11px;box-shadow:0 14px 36px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:11.5px;backdrop-filter:blur(8px);";
      box.innerHTML = `
        <div id="_b40_mini" style="display:none;align-items:center;gap:6px;font-weight:900;color:#00FF9D;font-size:12px;cursor:pointer;">⚡ 0/50</div>
        <div id="_b40_full_body">
          <div id="_b40_drag" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;cursor:move;">
            <b id="_b40_ttl" style="color:#00E5FF;font-size:12px;">⚡ X Storm Runner</b>
            <div style="display:flex;gap:6px;align-items:center;">
              <span id="_b40_min_btn" style="background:#1E293B;color:#38BDF8;border-radius:6px;padding:2px 8px;font-weight:900;cursor:pointer;">—</span>
              <span id="_b40_x" style="background:#3F121E;color:#FB7185;border-radius:6px;padding:2px 7px;font-weight:900;cursor:pointer;">✕</span>
            </div>
          </div>
          <div style="display:flex;gap:4px;margin-bottom:6px;">
            <button class="_b40_p" data-n="25" style="flex:1;background:#162136;color:#38BDF8;border:1px solid #38BDF8;border-radius:7px;padding:5px 2px;font-weight:800;">25</button>
            <button class="_b40_p" data-n="50" style="flex:1;background:#162136;color:#10B981;border:1px solid #10B981;border-radius:7px;padding:5px 2px;font-weight:800;">50</button>
            <button class="_b40_p" data-n="100" style="flex:1;background:#162136;color:#F59E0B;border:1px solid #F59E0B;border-radius:7px;padding:5px 2px;font-weight:800;">100</button>
            <button class="_b40_p" data-n="200" style="flex:1;background:#162136;color:#A855F7;border:1px solid #A855F7;border-radius:7px;padding:5px 2px;font-weight:800;">200</button>
            <button class="_b40_p" data-n="500" style="flex:1;background:#162136;color:#EC4899;border:1px solid #EC4899;border-radius:7px;padding:5px 2px;font-weight:800;">500</button>
          </div>
          <div style="display:flex;gap:5px;margin-bottom:6px;">
            <input id="_b40_cnt" type="number" min="1" max="1000" value="50" placeholder="সংখ্যা" style="width:76px;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11.5px;font-weight:700;">
            <input id="_b40_kw" placeholder="কীওয়ার্ড ফিল্টার (ঐচ্ছিক)" style="flex:1;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11px;">
          </div>
          <input id="_b40_rep" placeholder="Auto Reply Spintax ({Nice!|🔥 Fire!})" style="display:none;width:100%;box-sizing:border-box;background:#111A2E;color:#FDE68A;border:1px solid #F59E0B;border-radius:8px;padding:6px;margin-bottom:6px;font-size:11px;">
          <div style="background:#0F172A;border:1px solid #1E293B;border-radius:8px;padding:6px;margin-bottom:6px;">
            <label style="display:flex;align-items:center;justify-content:space-between;font-size:10.5px;color:#CBD5E1;">
              <span><input type="checkbox" id="_b40_cap_on"> Human Delay (≤ 2s, ডিফল্ট OFF = তুফান)</span>
            </label>
            <div id="_b40_cap_row" style="display:none;gap:5px;margin-top:5px;">
              <input id="_b40_min_ms" type="number" min="20" max="2000" value="250" placeholder="Min ms" style="flex:1;background:#111A2E;color:#38BDF8;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
              <input id="_b40_max_ms" type="number" min="50" max="2000" value="1400" placeholder="Max ≤2000ms" style="flex:1;background:#111A2E;color:#10B981;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
            </div>
            <div style="display:flex;align-items:center;gap:6px;margin-top:5px;">
              <span style="font-size:10px;color:#94A3B8;">Opacity:</span>
              <input id="_b40_op" type="range" min="25" max="100" value="96" style="flex:1;height:14px;">
            </div>
          </div>
          <div style="display:flex;gap:6px;">
            <button id="_b40_go" style="flex:1;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:8px;padding:8px;font-weight:900;font-size:12px;">🚀 তুফান শুরু করো</button>
            <button id="_b40_stp" style="background:#EF4444;color:#fff;border:0;border-radius:8px;padding:8px 12px;font-weight:900;font-size:12px;">⏹</button>
          </div>
          <div id="_b40_st" style="color:#00FF9D;font-size:10.5px;margin-top:6px;text-align:center;">⚡ Storm Engine Ready (0ms Delay)</div>
        </div>
      `;
      document.body.appendChild(box);
      makeDraggable(box, document.getElementById("_b40_drag"));
      makeDraggable(box, document.getElementById("_b40_mini"));
      document.getElementById("_b40_min_btn").onclick = () => toggleMinimize(true);
      document.getElementById("_b40_x").onclick = () => { stop(); box.style.display = "none"; };
      document.getElementById("_b40_stp").onclick = () => stop("⏹ বন্ধ করা হয়েছে");
      document.getElementById("_b40_cap_on").onchange = e => {
        useHumanCap = e.target.checked;
        document.getElementById("_b40_cap_row").style.display = useHumanCap ? "flex" : "none";
      };
      document.getElementById("_b40_op").oninput = e => {
        box.style.opacity = (parseInt(e.target.value, 10) / 100).toFixed(2);
      };
      box.querySelectorAll("._b40_p").forEach(b => b.onclick = () => document.getElementById("_b40_cnt").value = b.getAttribute("data-n"));
      document.getElementById("_b40_go").onclick = () => {
        target = Math.max(1, Math.min(1000, parseInt(document.getElementById("_b40_cnt").value, 10) || 50));
        keyword = document.getElementById("_b40_kw").value.trim();
        replyText = document.getElementById("_b40_rep").value.trim();
        useHumanCap = document.getElementById("_b40_cap_on").checked;
        minMs = Math.max(20, Math.min(2000, parseInt(document.getElementById("_b40_min_ms").value, 10) || 250));
        maxMs = Math.max(minMs, Math.min(2000, parseInt(document.getElementById("_b40_max_ms").value, 10) || 1400));
        done = 0; running = true;
        document.getElementById("_b40_st").textContent = `⚡ চলছে (0/${target})...`;
        updateMiniBadge();
        step();
      };
    }
    box.style.display = "";
    toggleMinimize(false);
    document.getElementById("_b40_rep").style.display = (action === "reply") ? "block" : "none";
    document.getElementById("_b40_ttl").textContent = "⚡ " + (title || "X Storm Runner");
  }

  window.__b40Auto = { open, stop };
})();

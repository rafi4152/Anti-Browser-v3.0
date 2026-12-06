(function() {
  if (window.__b33AntiBot) return;

  let running = false;
  let timer = null;
  let doneCount = 0;
  let targetCount = 10;
  let curAction = "like";
  let curKeyword = "";
  const clickedSet = new WeakSet();

  function stopRunner(msg) {
    running = false;
    if (timer) { clearTimeout(timer); timer = null; }
    const st = document.getElementById("_ab33_st");
    if (st) st.textContent = msg || "🛑 বন্ধ করা হয়েছে";
  }

  function isChallengeScreen() {
    const u = location.href.toLowerCase();
    if (u.includes("/account/access") || u.includes("arkoselabs") || u.includes("challenge")) return true;
    const t = (document.body?.innerText || "").slice(0, 1000).toLowerCase();
    return t.includes("verify your identity") || t.includes("account has been locked") || t.includes("suspicious activity");
  }

  // STRICT ANTI-LINK-CLICK GUARD: Never clicks <a> links or tweet text — ONLY exact safe action buttons!
  function safeClickExactButton(btn) {
    if (!btn || btn.disabled) return false;
    if (btn.tagName === "A" || (btn.closest && btn.closest("a[href^='http']"))) return false;
    try {
      btn.scrollIntoView({ behavior: "smooth", block: "center" });
      btn.click();
      return true;
    } catch (e) { return false; }
  }

  function findNextTarget() {
    let sel = '[data-testid="like"]';
    if (curAction === "follow") sel = '[data-testid$="-follow"]';
    else if (curAction === "bookmark") sel = '[data-testid="bookmark"]';
    else if (curAction === "retweet") sel = '[data-testid="retweet"]';
    else if (curAction === "unlike") sel = '[data-testid="unlike"]';
    else if (curAction === "unfollow") sel = '[data-testid$="-unfollow"]';
    else if (curAction === "mix") {
      const pool = ['[data-testid="like"]', '[data-testid="bookmark"]', '[data-testid$="-follow"]'];
      sel = pool[Math.floor(Math.random() * pool.length)];
    }

    const candidates = [...document.querySelectorAll(sel)];
    for (const btn of candidates) {
      if (clickedSet.has(btn)) continue;
      const rect = btn.getBoundingClientRect();
      if (rect.width === 0 || rect.height === 0) continue;
      if (curKeyword) {
        const art = btn.closest ? btn.closest("article") : null;
        if (!art || !art.innerText.toLowerCase().includes(curKeyword.toLowerCase())) continue;
      }
      return btn;
    }
    return null;
  }

  function nextHumanDelayMs(stepNum) {
    // Anti-Bot Humanized Jitter: 1.3s - 2.9s normally, plus a natural 4s-6.5s reading pause every 6 actions!
    const base = 1350 + Math.floor(Math.random() * 1600);
    const jitter = Math.floor(Math.random() * 480);
    const readingBreak = (stepNum > 0 && stepNum % 6 === 0) ? (3200 + Math.floor(Math.random() * 2800)) : 0;
    return base + jitter + readingBreak;
  }

  function runStep() {
    if (!running) return;
    if (isChallengeScreen()) {
      stopRunner("🛡️ ক্যাপচা/লক ধরা পড়েছে — সেফলি পজ হয়েছে!");
      return;
    }
    if (doneCount >= targetCount) {
      if (window.BrsrBridge) window.BrsrBridge.awardXp(30, curAction + " x" + doneCount);
      stopRunner("🎉 সম্পন্ন! মোট " + doneCount + "/" + targetCount + "টি অ্যাকশন সফল ✅");
      return;
    }

    const st = document.getElementById("_ab33_st");
    const btn = findNextTarget();
    if (!btn) {
      // Smooth human scroll down to load fresh posts without clicking any link!
      window.scrollBy({ top: 360 + Math.floor(Math.random() * 340), behavior: "smooth" });
      if (st) st.textContent = `👀 নতুন পোস্ট লোড হচ্ছে... (${doneCount}/${targetCount})`;
      timer = setTimeout(runStep, 1600 + Math.floor(Math.random() * 900));
      return;
    }

    clickedSet.add(btn);
    if (safeClickExactButton(btn)) {
      if (curAction === "retweet") {
        setTimeout(() => { document.querySelector('[data-testid="retweetConfirm"]')?.click(); }, 320);
      } else if (curAction === "unfollow") {
        setTimeout(() => { document.querySelector('[data-testid="confirmationSheetConfirm"]')?.click(); }, 320);
      }
      doneCount++;
      const dMs = nextHumanDelayMs(doneCount);
      if (st) st.textContent = `✅ ${doneCount}/${targetCount} সম্পন্ন • ⏳ ${(dMs / 1000).toFixed(1)}s অ্যান্টি-বট ডিলে`;
      timer = setTimeout(runStep, dMs);
    } else {
      timer = setTimeout(runStep, 900);
    }
  }

  function openPopup(actionType, labelTitle) {
    curAction = actionType || "like";
    let box = document.getElementById("_ab33_pop");
    if (!box) {
      box = document.createElement("div");
      box.id = "_ab33_pop";
      box.style.cssText = "position:fixed;left:50%;top:72px;transform:translateX(-50%);z-index:2147483647;width:288px;background:#0F172A;color:#F8FAFC;border:2px solid #10B981;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <b id="_ab33_ttl" style="color:#38BDF8;font-size:12px;">⚡ Anti-Bot অটো রানার</b>
          <span id="_ab33_x" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:2px 7px;">✕</span>
        </div>
        <div style="color:#94A3B8;font-size:10px;margin-bottom:7px;">কতগুলো একটানা করবে বেছে নাও বা নিজের সংখ্যা লেখো (র‍্যান্ডম হিউম্যান ডিলে + লিংক-ক্লিক প্রোটেকশন অন 🛡️)</div>
        <div style="display:flex;gap:4px;margin-bottom:7px;">
          <button class="_ab33_p" data-n="10" style="flex:1;background:#1E293B;color:#38BDF8;border:1px solid #38BDF8;border-radius:7px;padding:6px 2px;font-weight:800;">10</button>
          <button class="_ab33_p" data-n="30" style="flex:1;background:#1E293B;color:#10B981;border:1px solid #10B981;border-radius:7px;padding:6px 2px;font-weight:800;">30</button>
          <button class="_ab33_p" data-n="50" style="flex:1;background:#1E293B;color:#F59E0B;border:1px solid #F59E0B;border-radius:7px;padding:6px 2px;font-weight:800;">50</button>
          <button class="_ab33_p" data-n="70" style="flex:1;background:#1E293B;color:#A855F7;border:1px solid #A855F7;border-radius:7px;padding:6px 2px;font-weight:800;">70</button>
          <button class="_ab33_p" data-n="100" style="flex:1;background:#1E293B;color:#EC4899;border:1px solid #EC4899;border-radius:7px;padding:6px 2px;font-weight:800;">100</button>
        </div>
        <input id="_ab33_cnt" type="number" min="1" max="500" value="30" placeholder="নিজের সংখ্যা লেখো (যেমন: 25)" style="width:100%;box-sizing:border-box;background:#1E293B;color:#fff;border:1px solid #334155;border-radius:8px;padding:7px;margin-bottom:6px;font-size:12px;font-weight:700;">
        <input id="_ab33_kw" placeholder="অপশনাল: কিওয়ার্ড ফিল্টার (খালি = সব পোস্ট)" style="width:100%;box-sizing:border-box;background:#1E293B;color:#fff;border:1px solid #334155;border-radius:8px;padding:6px;margin-bottom:8px;font-size:11px;">
        <div style="display:flex;gap:6px;">
          <button id="_ab33_go" style="flex:1;background:linear-gradient(135deg,#10B981,#38BDF8);color:#0B0F17;border:0;border-radius:8px;padding:8px;font-weight:900;font-size:12px;">🚀 শুরু করো</button>
          <button id="_ab33_stbtn" style="background:#E11D48;color:#fff;border:0;border-radius:8px;padding:8px 12px;font-weight:900;font-size:12px;">🛑 থামাও</button>
        </div>
        <div id="_ab33_st" style="color:#FACC15;font-size:10.5px;margin-top:7px;text-align:center;">রেডি! সংখ্যা সিলেক্ট করে শুরু করো চাপো।</div>
      `;
      document.body.appendChild(box);
      document.getElementById("_ab33_x").onclick = () => { stopRunner(); box.style.display = "none"; };
      document.getElementById("_ab33_stbtn").onclick = () => stopRunner("🛑 ম্যানুয়ালি থামানো হয়েছে");
      box.querySelectorAll("._ab33_p").forEach(b => {
        b.onclick = () => { document.getElementById("_ab33_cnt").value = b.getAttribute("data-n"); };
      });
      document.getElementById("_ab33_go").onclick = () => {
        targetCount = Math.max(1, Math.min(500, parseInt(document.getElementById("_ab33_cnt").value, 10) || 10));
        curKeyword = document.getElementById("_ab33_kw").value.trim();
        doneCount = 0;
        running = true;
        document.getElementById("_ab33_st").textContent = `⚡ অ্যান্টি-বট রানার চলছে (0/${targetCount})...`;
        runStep();
      };
    }
    box.style.display = "";
    document.getElementById("_ab33_ttl").textContent = "⚡ " + (labelTitle || "Anti-Bot অটো রানার");
  }

  window.__b33AntiBot = { open: openPopup, stop: stopRunner };
})();

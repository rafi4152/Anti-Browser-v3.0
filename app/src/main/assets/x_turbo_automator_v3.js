(function() {
  if (window.__b30Auto) return;

  let runningTimers = [];
  let warmInterval = null;
  let statusCb = () => {};

  function setStatus(msg) {
    try { statusCb(msg); } catch (e) {}
  }

  function getConfig() {
    try {
      if (window.BrsrBridge) return JSON.parse(window.BrsrBridge.getHubState() || "{}");
    } catch (e) {}
    return { speed: "FAST", pauseChallenge: true };
  }

  function getDelayMs() {
    const mode = (getConfig().speed || "FAST").toUpperCase();
    if (mode === "TURBO") return 260 + Math.floor(Math.random() * 360);   // 0.26s - 0.62s (Instant rapid burst!)
    if (mode === "FAST") return 800 + Math.floor(Math.random() * 950);    // 0.8s - 1.75s
    return 2400 + Math.floor(Math.random() * 2300);                       // 2.4s - 4.7s (SAFE human mode)
  }

  function isChallengeOrLockScreen() {
    if (!getConfig().pauseChallenge) return false;
    const url = location.href.toLowerCase();
    if (url.includes("/account/access") || url.includes("/i/flow/login") || url.includes("arkoselabs") || url.includes("challenge")) return true;
    const txt = (document.body?.innerText || "").slice(0, 1200).toLowerCase();
    return txt.includes("verify your identity") || txt.includes("account has been locked") || txt.includes("suspicious activity") || txt.includes("authenticate your account");
  }

  function stopAll(reason) {
    if (warmInterval) { clearInterval(warmInterval); warmInterval = null; }
    runningTimers.forEach(t => clearTimeout(t));
    runningTimers = [];
    setStatus(reason || "🛑 সব অটোমেশন বন্ধ করা হয়েছে!");
  }

  function runBatchClicks(selector, limit, label, filterFn) {
    if (isChallengeOrLockScreen()) { stopAll("🛡️ চ্যালেঞ্জ/লক স্ক্রিন ধরা পড়েছে — অটো পজ!"); return; }
    let btns = [...document.querySelectorAll(selector)];
    if (filterFn) btns = btns.filter(filterFn);
    btns = btns.slice(0, limit);
    if (!btns.length) { setStatus("⚠️ কোনো " + label + " বাটন পাওয়া যায়নি!"); return; }

    const mode = (getConfig().speed || "FAST").toUpperCase();
    setStatus("⚡ [" + mode + "] " + btns.length + "টি " + label + " চলছে...");
    let accDelay = 0;
    btns.forEach((b, i) => {
      accDelay += getDelayMs();
      const tm = setTimeout(() => {
        if (isChallengeOrLockScreen()) { stopAll("🛡️ ক্যাপচা/লক ধরা পড়েছে — অটো থেমে গেছে!"); return; }
        try {
          b.scrollIntoView({ behavior: "smooth", block: "center" });
          b.click();
          setStatus("✅ " + label + " (" + (i + 1) + "/" + btns.length + ")");
          if (i === btns.length - 1 && window.BrsrBridge) window.BrsrBridge.awardXp(20, label + " x" + btns.length);
        } catch (e) {}
      }, accDelay);
      runningTimers.push(tm);
    });
  }

  function toggleWarmer() {
    if (warmInterval) { clearInterval(warmInterval); warmInterval = null; setStatus("⏹️ ফিড ওয়ার্মার বন্ধ!"); return; }
    const mode = (getConfig().speed || "FAST").toUpperCase();
    const tick = mode === "TURBO" ? 650 : (mode === "FAST" ? 1300 : 2500);
    setStatus("👀 [" + mode + "] হিউম্যান ফিড ওয়ার্মার চলছে...");
    warmInterval = setInterval(() => {
      if (isChallengeOrLockScreen()) { stopAll("🛡️ চ্যালেঞ্জ/লক স্ক্রিন — ওয়ার্মার পজ!"); return; }
      window.scrollBy({ top: 190 + Math.random() * 290, behavior: "smooth" });
      document.querySelectorAll('[data-testid="tweet-text-show-more-link"]').forEach(el => { try { el.click(); } catch (e) {} });
    }, tick);
  }

  function autoLike(keyword) {
    const mode = (getConfig().speed || "FAST").toUpperCase();
    const cap = mode === "TURBO" ? 15 : (mode === "FAST" ? 8 : 5);
    runBatchClicks('[data-testid="like"]', cap, "Like", keyword ? (btn => {
      const art = btn.closest("article");
      return art && art.innerText.toLowerCase().includes(keyword.toLowerCase());
    }) : null);
  }

  function autoFollow() {
    const mode = (getConfig().speed || "FAST").toUpperCase();
    const cap = mode === "TURBO" ? 12 : (mode === "FAST" ? 6 : 4);
    runBatchClicks('[data-testid$="-follow"]', cap, "Follow", null);
  }

  function autoBookmark() {
    const mode = (getConfig().speed || "FAST").toUpperCase();
    const cap = mode === "TURBO" ? 15 : 6;
    runBatchClicks('[data-testid="bookmark"]', cap, "Bookmark", null);
  }

  function autoRetweet() {
    const btns = [...document.querySelectorAll('[data-testid="retweet"]')].slice(0, 4);
    if (!btns.length) return setStatus("⚠️ Retweet বাটন পাওয়া যায়নি!");
    setStatus("🔁 " + btns.length + "টি Retweet চলছে...");
    let d = 0;
    btns.forEach((b, i) => {
      d += getDelayMs();
      runningTimers.push(setTimeout(() => {
        if (isChallengeOrLockScreen()) return stopAll("🛡️ চ্যালেঞ্জ ধরা পড়েছে — পজ!");
        try {
          b.click();
          setTimeout(() => { document.querySelector('[data-testid="retweetConfirm"]')?.click(); }, 250);
          setStatus("🔁 Retweet (" + (i + 1) + "/" + btns.length + ")");
        } catch (e) {}
      }, d));
    });
  }

  function quickReplyDrop(replyText) {
    const txt = (replyText && replyText.trim()) ? (window.BrsrBridge ? window.BrsrBridge.spinText(replyText) : replyText)
      : (window.BrsrBridge ? window.BrsrBridge.genOfflineAi("replies", "") : "Full link right here 🔥👇");
    const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
    if (tb) {
      tb.focus();
      document.execCommand("insertText", false, txt);
      setStatus("💬 রিপ্লাই বসানো হয়েছে—চাইলে Post চাপো!");
      return;
    }
    const rbtn = document.querySelector('[data-testid="reply"]');
    if (rbtn) {
      rbtn.click();
      setTimeout(() => {
        const b = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
        if (b) { b.focus(); document.execCommand("insertText", false, txt); setStatus("💬 রিপ্লাই রেডি ✅"); }
      }, 650);
    } else setStatus("⚠️ কোনো Reply বক্স পাওয়া যায়নি!");
  }

  function scrapeTweetLinks() {
    const links = [...new Set([...document.querySelectorAll('a[href*="/status/"]')].map(a => "https://x.com" + a.getAttribute("href").split("?")[0]))].slice(0, 50);
    if (links.length && window.BrsrBridge) { window.BrsrBridge.copyText("Tweet Links (" + links.length + ")", links.join("\n")); setStatus("🔗 " + links.length + "টি লিংক কপি হয়েছে ✅"); }
    else setStatus("❌ কোনো Tweet লিংক পাওয়া যায়নি!");
  }

  function scrapeHandles() {
    const res = new Set(["home","explore","notifications","messages","i","settings","compose","search","login","signup","tos","privacy","bookmarks","lists","communities","jobs","grok"]);
    const handles = [];
    document.querySelectorAll('a[href^="/"]').forEach(a => {
      const h = (a.getAttribute("href") || "").replace(/^\//, "").split("/")[0];
      if (/^[A-Za-z0-9_]{3,15}$/.test(h) && !res.has(h.toLowerCase()) && !handles.includes("@" + h)) handles.push("@" + h);
    });
    if (handles.length && window.BrsrBridge) { window.BrsrBridge.copyText("Handles (" + handles.length + ")", handles.slice(0, 80).join("\n")); setStatus("👥 " + Math.min(80, handles.length) + "টি @Handle কপি হয়েছে ✅"); }
    else setStatus("❌ কোনো Handle পাওয়া যায়নি!");
  }

  function cloneProfileInfo() {
    const name = document.querySelector('[data-testid="UserName"]')?.innerText?.split("\n")[0] || "";
    const bio = document.querySelector('[data-testid="UserDescription"]')?.innerText || "";
    const av = document.querySelector('img[src*="profile_images"]')?.src?.replace("_normal", "_400x400") || "";
    const out = `Name: ${name}\nBio: ${bio}\nAvatar: ${av}`;
    if ((name || bio) && window.BrsrBridge) { window.BrsrBridge.copyText("Profile Clone", out); setStatus("📋 নাম + বায়ো + অ্যাভাটার কপি ✅"); }
    else setStatus("⚠️ আগে কোনো প্রোফাইল ওপেন করো!");
  }

  window.__b30Auto = {
    onStatus: (fn) => { statusCb = fn; },
    toggleWarmer, autoLike, autoFollow, autoBookmark, autoRetweet,
    quickReplyDrop, scrapeTweetLinks, scrapeHandles, cloneProfileInfo, stopAll
  };
})();

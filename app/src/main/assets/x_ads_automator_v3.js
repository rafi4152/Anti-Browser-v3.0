(function() {
  if (window.__b32AdsAuto) return;

  // Combinatorial Spintax Engine: 15 x 14 x 14 x 14 x 12 x 10 = 4,900,000+ unique safe warm-up articles!
  const OPENERS = [
    "Sharing a quick thought today:", "Just noticed something interesting:", "Daily reminder for everyone:",
    "Here is a clean takeaway from today:", "Simple perspective worth keeping in mind:", "Quick update from my side:",
    "Thinking about how fast things move:", "One small habit that changed my week:", "Good energy on the timeline today:",
    "A short note before wrapping up:", "Learning something new every single day:", "Staying consistent always pays off:",
    "Great conversations happening here lately:", "Fresh mindset for the rest of the day:", "Worth bookmarking this thought:"
  ];
  const SUBJECTS = [
    "focusing on one clear goal", "building steady digital skills", "keeping your workflow clean and simple",
    "learning from real-world experience", "testing small improvements daily", "staying calm under pressure",
    "organizing your daily priorities", "connecting with creative builders", "reading more and rushing less",
    "turning small ideas into real projects", "protecting your focus time", "adapting quickly to new tech",
    "sharing honest progress", "respecting the long game"
  ];
  const VERBS = [
    "always brings better results than", "quietly outperforms", "makes a bigger difference than",
    "creates stronger momentum than", "helps way more than", "builds lasting confidence over",
    "keeps you ahead compared to", "delivers cleaner outcomes than", "saves more time than",
    "matters far more than", "gives better clarity than", "beats", "leads to faster growth than", "works better than"
  ];
  const CONTRASTS = [
    "chasing overnight shortcuts", "overthinking every tiny step", "waiting for the perfect moment",
    "getting distracted by noise", "comparing your day one to someone else", "burning out in one sprint",
    "switching plans every hour", "ignoring the fundamentals", "stressing over things you cannot control",
    "leaving good ideas unfinished", "rushing without a clear checklist", "doubting your own progress",
    "trying to do ten things at once", "skipping the basics"
  ];
  const CLOSERS = [
    "Keep showing up.", "Small wins add up fast.", "One step at a time.", "Stay sharp and keep building.",
    "Consistency beats intensity.", "Onward and upward.", "Let the work speak.", "Progress over perfection.",
    "Back to building now.", "Appreciate everyone on this journey.", "Good things take steady effort.", "Stay focused today."
  ];
  const TAGS = ["", " #mindset", " #tech", " #daily", " #focus", " #growth", " #ideas", " #2026", " #notes", " #update"];

  function pick(arr) { return arr[Math.floor(Math.random() * arr.length)]; }
  function genSafeWarmupArticle() {
    return `${pick(OPENERS)} ${pick(SUBJECTS)} ${pick(VERBS)} ${pick(CONTRASTS)}. ${pick(CLOSERS)}${pick(TAGS)}`;
  }

  let autoTimer = null;
  let postCount = 0;

  function stopAdsAuto(msg) {
    if (autoTimer) { clearInterval(autoTimer); autoTimer = null; }
    const st = document.getElementById("_ads32_st");
    if (st) st.textContent = msg || "⏹️ বন্ধ করা হয়েছে";
  }

  function runOnboardingStep() {
    const st = document.getElementById("_ads32_st");
    const log = (m) => { if (st) st.textContent = m; };
    const countries = ["United States", "United Kingdom", "Canada", "Australia", "Germany", "Singapore", "Netherlands"];

    // 1. Auto-select random country if country dropdown exists
    const sel = document.querySelector("select");
    if (sel && sel.options && sel.options.length > 5 && !sel.dataset._b32Done) {
      const target = pick(countries).toLowerCase();
      for (let i = 0; i < sel.options.length; i++) {
        if (sel.options[i].text.toLowerCase().includes(target)) {
          sel.selectedIndex = i;
          sel.dispatchEvent(new Event("change", { bubbles: true }));
          sel.dataset._b32Done = "1";
          log("🌍 দেশ সিলেক্ট হয়েছে: " + sel.options[i].text);
          return;
        }
      }
    }

    // 2. Click Continue / Next / Get Started / Skip / Close popups / Let's go / Simple
    const btns = [...document.querySelectorAll("button, [role='button'], a")];
    const dismissBtn = btns.find(b => /^(Skip|Not now|Close|Dismiss|No thanks|Got it|✕|×)$/i.test((b.innerText || b.getAttribute("aria-label") || "").trim()));
    if (dismissBtn) { dismissBtn.click(); log("⏩ পপআপ স্কিপ করা হয়েছে!"); return; }

    const nextBtn = btns.find(b => /(Continue|Let.?s go|Get started|Next|Simple|Reach|Website traffic|Confirm)/i.test((b.innerText || "").trim()) && !b.disabled);
    if (nextBtn) { nextBtn.click(); log("⚡ অটো-ক্লিক: " + (nextBtn.innerText || "").trim().slice(0, 24)); return; }

    log("👀 Ads Manager স্ক্রিন চেক চলছে...");
  }

  function injectReactText(tb, txt) {
    tb.focus();
    try {
      const dt = new DataTransfer();
      dt.setData("text/plain", txt);
      tb.dispatchEvent(new ClipboardEvent("paste", { clipboardData: dt, bubbles: true, cancelable: true }));
    } catch (e) {}
    if (!tb.innerText || tb.innerText.trim().length < 5) {
      try { document.execCommand("insertText", false, txt); } catch (e) {}
    }
    tb.dispatchEvent(new Event("input", { bubbles: true }));
  }

  function postSingleSafeWarmup(destUrl, onDone) {
    const txt = genSafeWarmupArticle() + (destUrl ? ("\n" + destUrl) : "");
    const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"],textarea');
    if (tb) {
      injectReactText(tb, txt);
      setTimeout(() => {
        const postBtn = document.querySelector('[data-testid="tweetButton"],[data-testid="tweetButtonInline"],button[type="submit"]');
        if (postBtn && !postBtn.disabled) postBtn.click();
        if (onDone) onDone(true);
      }, 950);
      return;
    }
    const compBtn = document.querySelector('[data-testid*="Tweet_Button"], a[href="/compose/post"]');
    if (compBtn) {
      compBtn.click();
      setTimeout(() => postSingleSafeWarmup(destUrl, onDone), 1300);
    } else if (onDone) {
      onDone(false);
    }
  }

  function openPanel() {
    let box = document.getElementById("_ads32_box");
    if (box) { box.style.display = ""; return; }
    box = document.createElement("div");
    box.id = "_ads32_box";
    box.style.cssText = "position:fixed;top:64px;left:50%;transform:translateX(-50%);z-index:2147483647;width:276px;background:#0F172A;color:#F8FAFC;border:1.5px solid #F59E0B;border-radius:14px;padding:11px;box-shadow:0 16px 38px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:11.5px;";
    box.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;">
        <b style="color:#F59E0B;">🎯 X Ads Auto-Setup & Warmup</b>
        <span id="_ads32_x" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span>
      </div>
      <div style="color:#94A3B8;font-size:10px;margin-bottom:7px;">Ads Manager-এর Country/Continue/Skip অটো করবে + ৪৯ লাখ ইউনিক স্পিনট্যাক্সে ৩টা সেফ x.com ওয়ার্মআপ পোস্ট করবে!</div>
      <input id="_ads32_url" value="https://x.com" placeholder="Destination URL (default: https://x.com)" style="width:100%;box-sizing:border-box;background:#1E293B;color:#fff;border:1px solid #334155;border-radius:7px;padding:6px;margin-bottom:6px;font-size:11px;">
      <div style="display:flex;gap:5px;margin-bottom:6px;">
        <button id="_ads32_onb" style="flex:1;background:#38BDF8;color:#0B0F17;border:0;border-radius:7px;padding:7px;font-weight:900;font-size:10.5px;">🚀 অটো Ads Setup</button>
        <button id="_ads32_stp" style="background:#F43F5E;color:#fff;border:0;border-radius:7px;padding:7px 10px;font-weight:900;font-size:10.5px;">🛑</button>
      </div>
      <button id="_ads32_w3" style="width:100%;background:linear-gradient(135deg,#10B981,#38BDF8);color:#0B0F17;border:0;border-radius:7px;padding:8px;font-weight:900;font-size:11px;margin-bottom:5px;">✍️ ৩টা সেফ ওয়ার্মআপ পোস্ট করো (x.com)</button>
      <button id="_ads32_art" style="width:100%;background:#1E293B;color:#F59E0B;border:1px solid #334155;border-radius:7px;padding:6px;font-weight:700;font-size:10.5px;">🎲 ১টা ইউনিক আর্টিকেল কপি করো</button>
      <div id="_ads32_st" style="color:#10B981;font-size:10.5px;margin-top:6px;text-align:center;">রেডি! Ads Manager-এ গিয়ে বাটন চাপো।</div>
    `;
    document.body.appendChild(box);
    document.getElementById("_ads32_x").onclick = () => { stopAdsAuto(); box.style.display = "none"; };
    document.getElementById("_ads32_stp").onclick = () => stopAdsAuto("🛑 অটো-সেটআপ বন্ধ করা হয়েছে");
    document.getElementById("_ads32_onb").onclick = () => {
      if (!location.hostname.includes("ads.x.com") && !location.hostname.includes("ads.twitter.com")) {
        location.href = "https://ads.x.com/";
        return;
      }
      stopAdsAuto("⚡ Ads Manager অটো-সেটআপ চলছে...");
      autoTimer = setInterval(runOnboardingStep, 1700);
      runOnboardingStep();
    };
    document.getElementById("_ads32_w3").onclick = () => {
      const dest = document.getElementById("_ads32_url").value.trim() || "https://x.com";
      postCount = 0;
      const st = document.getElementById("_ads32_st");
      const nextPost = () => {
        if (postCount >= 3) { st.textContent = "✅ ৩টা সেফ ওয়ার্মআপ পোস্ট সম্পন্ন!"; return; }
        postCount++;
        st.textContent = `✍️ ওয়ার্মআপ পোস্ট ${postCount}/3 করা হচ্ছে...`;
        postSingleSafeWarmup(dest, (ok) => {
          if (!ok) { st.textContent = "⚠️ x.com/home পেজে গিয়ে আবার চাপো!"; return; }
          if (postCount < 3) setTimeout(nextPost, 4500);
          else st.textContent = "✅ ৩টা সেফ ওয়ার্মআপ পোস্ট সম্পন্ন!";
        });
      };
      nextPost();
    };
    document.getElementById("_ads32_art").onclick = () => {
      const a = genSafeWarmupArticle();
      if (window.BrsrBridge) window.BrsrBridge.copyText("Warmup Article", a);
      document.getElementById("_ads32_st").textContent = "📋 কপি: " + a.slice(0, 42) + "...";
    };
  }

  window.__b32AdsAuto = { open: openPanel, genArticle: genSafeWarmupArticle, stop: stopAdsAuto };
})();

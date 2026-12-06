(function() {
  if (window.__b30Card) return;

  const CARD_RE = /card:\/\/\d{15,22}/;
  let cardUri = "";
  let armed = false;
  let autoPin = false;
  let firstComment = "";
  let debugLogs = [];
  let vault = [];
  try { vault = JSON.parse(localStorage.getItem("_b30_card_vault") || "[]"); } catch (e) {}
  if (vault.length) cardUri = vault[0];

  function logStep(msg, isErr) {
    const entry = "[" + new Date().toLocaleTimeString() + "] " + msg;
    debugLogs.unshift(entry);
    debugLogs = debugLogs.slice(0, 40);
    const el = document.getElementById("_cs3_st");
    if (el) { el.textContent = msg; el.style.color = isErr ? "#FDA4AF" : "#00E676"; }
    if (window.BrsrBridge && isErr) window.BrsrBridge.logDebug("CARD_STUDIO", msg);
  }

  function addCard(u) {
    if (!CARD_RE.test(u)) return;
    cardUri = u;
    vault = [...new Set([u, ...vault])].slice(0, 12);
    try { localStorage.setItem("_b30_card_vault", JSON.stringify(vault)); } catch (e) {}
    const inp = document.getElementById("_cs3_uri");
    const sel = document.getElementById("_cs3_sel");
    if (inp) inp.value = u;
    if (sel) sel.innerHTML = vault.map(x => "<option>" + x + "</option>").join("");
    logStep("✅ কার্ড পাওয়া গেছে: " + u, false);
  }

  function xrayScan() {
    let found = "";
    document.querySelectorAll("article, div").forEach(e => {
      if (found) return;
      for (const k in e) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) {
          try {
            const m = JSON.stringify(e[k]).match(CARD_RE);
            if (m) { found = m[0]; break; }
          } catch (x) {}
        }
      }
    });
    return found || (document.body.innerHTML.match(CARD_RE) || [])[0] || "";
  }

  function spin(txt) {
    if (!txt) return "";
    if (window.BrsrBridge) {
      try { return window.BrsrBridge.spinText(txt); } catch (e) {}
    }
    return txt.replace(/\{([^{}]+)\}/g, (_, g) => {
      const p = g.split("|");
      return p[Math.floor(Math.random() * p.length)];
    });
  }

  // Hook JSON.stringify for create_tweet card_uri injection
  const origJson = JSON.stringify;
  JSON.stringify = function(val) {
    if (armed && cardUri && val && val.variables && ("tweet_text" in val.variables)) {
      val.variables.card_uri = cardUri;
      armed = false;
      logStep("🪝 HOOKED card_uri → " + cardUri, false);
    }
    return origJson.apply(this, arguments);
  };

  // Hook fetch for auto-detecting card:// + verifying post success + Auto-Pin + First-Comment Dropper
  const origFetch = window.fetch;
  window.fetch = function(u, o) {
    return origFetch.call(this, u, o).then(r => {
      try {
        r.clone().text().then(t => {
          const m = t.match(CARD_RE);
          if (m && m[0] !== cardUri) addCard(m[0]);
          if (t.includes("create_tweet")) {
            const ok = t.includes('"card":');
            logStep(ok ? "🎉 SUCCESS! ভিডিও কার্ড পোস্ট হয়েছে!" : "⚠️ পোস্ট হয়েছে কিন্তু কার্ড প্রিভিউ ধরেনি!", !ok);
            if (ok && window.BrsrBridge) window.BrsrBridge.awardXp(35, "Card Posted");
            if (ok && autoPin) {
              autoPin = false;
              setTimeout(() => {
                document.querySelector('[data-testid="caret"]')?.click();
                setTimeout(() => {
                  const pinBtn = [...document.querySelectorAll('[role="menuitem"]')].find(el => /Pin/i.test(el.textContent));
                  if (pinBtn) { pinBtn.click(); logStep("📌 Auto-Pin করা হয়েছে!", false); }
                }, 450);
              }, 1400);
            }
            if (ok && firstComment.trim()) {
              const fc = spin(firstComment.trim());
              firstComment = "";
              setTimeout(() => {
                const rep = document.querySelector('[data-testid="reply"]');
                if (rep) {
                  rep.click();
                  setTimeout(() => {
                    const box = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
                    if (box) {
                      box.focus();
                      document.execCommand("insertText", false, fc);
                      setTimeout(() => {
                        document.querySelector('[data-testid*="tweetButton"]')?.click();
                        logStep("💬 ১ম কমেন্টে অফার লিংক ড্রপ হয়েছে ✅", false);
                      }, 500);
                    }
                  }, 600);
                }
              }, 2400);
            }
          }
        }).catch(() => {});
      } catch (e) {}
      return r;
    });
  };

  function openWidget() {
    let box = document.getElementById("_cs3_wrap");
    if (box) { box.style.display = ""; return; }
    box = document.createElement("div");
    box.id = "_cs3_wrap";
    box.style.cssText = "position:fixed;top:52px;left:8px;z-index:2147483646;touch-action:none;font-family:system-ui,sans-serif;";
    box.innerHTML = `
      <style>
        #_cs3_wrap *{box-sizing:border-box;font-size:11px;}
        #_cs3_p{width:236px;background:#091A13;color:#F8FAFC;border:1.5px solid #00E676;padding:8px;border-radius:12px;margin-top:4px;box-shadow:0 12px 30px rgba(0,0,0,0.92);}
        #_cs3_p input,#_cs3_p textarea,#_cs3_p select{width:100%;background:#05130E;color:#fff;border:1px solid #14532D;border-radius:6px;padding:5px;margin-top:4px;}
        #_cs3_p button{border:0;border-radius:6px;font-weight:800;padding:5px;cursor:pointer;}
        .cs3r{display:flex;gap:4px;margin-top:4px;}
      </style>
      <div style="display:flex;gap:4px;align-items:center;">
        <b id="_cs3_hd" style="background:linear-gradient(135deg,#00E676,#FACC15);color:#000;padding:5px 10px;border-radius:14px;cursor:move;">🎬 XCard V3</b>
        <b id="_cs3_cl" style="background:#E11D48;color:#fff;padding:5px 9px;border-radius:14px;cursor:pointer;">✕</b>
      </div>
      <div id="_cs3_p">
        <div class="cs3r">
          <button id="_cs3_xr" style="flex:1;background:#0284C7;color:#fff;">🔬 X-Ray</button>
          <button id="_cs3_hk" style="flex:1;background:#9333EA;color:#fff;">🔥 AI হুক</button>
          <button id="_cs3_lg" style="background:#334155;color:#FACC15;padding:5px 8px;">🐞 Log</button>
        </div>
        <div class="cs3r">
          <input id="_cs3_lnk" placeholder="Ads বা Tweet লিংক দাও..." style="margin:0;flex:1;">
          <button id="_cs3_get" style="background:#10B981;color:#000;padding:5px 8px;">Get</button>
        </div>
        <select id="_cs3_sel"></select>
        <input id="_cs3_uri" value="${cardUri}" placeholder="card://..." style="color:#00E676;">
        <textarea id="_cs3_cap" maxlength="180" style="height:48px;resize:none;" placeholder="ক্যাপশন ({Watch|See} স্পিনট্যাক্স চলবে!)"></textarea>
        <input id="_cs3_fc" placeholder="অপশনাল: ১ম কমেন্টে অফার লিংক...">
        <div style="display:flex;justify-content:space-between;align-items:center;margin:4px 0;color:#94A3B8;">
          <span id="_cs3_cnt">0/180</span>
          <label><input type="checkbox" id="_cs3_pin" style="width:auto;margin:0 3px 0 0;">📌 Auto-Pin</label>
        </div>
        <button id="_cs3_go" style="width:100%;background:linear-gradient(135deg,#00E676,#10B981);color:#000;padding:7px;font-size:12px;">🚀 AUTO POST CARD</button>
        <div id="_cs3_st" style="color:#FACC15;word-break:break-all;margin-top:4px;font-size:10px;">রেডি — X-Ray চাপো বা লিংক দাও!</div>
      </div>
    `;
    document.body.appendChild(box);

    const sel = document.getElementById("_cs3_sel");
    sel.innerHTML = vault.length ? vault.map(x => "<option>" + x + "</option>").join("") : "<option>Card Vault (0)</option>";
    sel.onchange = e => { if (e.target.value.startsWith("card://")) { cardUri = e.target.value; document.getElementById("_cs3_uri").value = cardUri; } };
    document.getElementById("_cs3_uri").oninput = e => { cardUri = e.target.value.trim(); };
    document.getElementById("_cs3_cap").oninput = e => { document.getElementById("_cs3_cnt").textContent = e.target.value.length + "/180"; };
    document.getElementById("_cs3_cl").onclick = () => { box.style.display = "none"; };

    // Draggable header
    let dr = false, mv = false, ox = 0, oy = 0;
    const hd = document.getElementById("_cs3_hd");
    const p = document.getElementById("_cs3_p");
    hd.onpointerdown = e => { dr = true; mv = false; ox = e.clientX - box.offsetLeft; oy = e.clientY - box.offsetTop; };
    document.addEventListener("pointermove", e => {
      if (!dr) return; mv = true;
      box.style.left = Math.min(innerWidth - 70, Math.max(4, e.clientX - ox)) + "px";
      box.style.top = Math.min(innerHeight - 40, Math.max(4, e.clientY - oy)) + "px";
    });
    document.addEventListener("pointerup", () => { dr = false; });
    hd.onclick = () => { if (!mv) p.style.display = p.style.display === "none" ? "" : "none"; };

    document.getElementById("_cs3_xr").onclick = () => {
      const m = xrayScan();
      if (m) addCard(m);
      else logStep("❌ পেজে কোনো card:// পাওয়া যায়নি!", true);
    };
    document.getElementById("_cs3_hk").onclick = () => {
      const hk = window.BrsrBridge ? window.BrsrBridge.genOfflineAi("viral_hooks", "") : "Watch till the end 🔥👇";
      document.getElementById("_cs3_cap").value = hk.slice(0, 176);
      document.getElementById("_cs3_cnt").textContent = document.getElementById("_cs3_cap").value.length + "/180";
      logStep("🔥 অফলাইন AI হুক বসানো হয়েছে!", false);
    };
    document.getElementById("_cs3_lg").onclick = () => {
      const txt = "=== X CARD DEBUG LOG ===\n" + (debugLogs.join("\n") || "Empty");
      if (window.BrsrBridge) window.BrsrBridge.copyText("Card Debug Log", txt);
      alert(txt);
    };
    document.getElementById("_cs3_get").onclick = async () => {
      const u = document.getElementById("_cs3_lnk").value.trim() || location.href;
      const m = u.match(CARD_RE);
      if (m) return addCard(m[0]);
      const id = (u.match(/status\/(\d{15,22})/) || [])[1];
      if (!id) return logStep("⚠️ সঠিক Tweet লিংক দাও!", true);
      logStep("🔍 Syndication API চেক হচ্ছে...", false);
      try {
        const r = await origFetch("https://cdn.syndication.twimg.com/tweet-result?id=" + id + "&lang=en");
        const cm = (await r.text()).match(CARD_RE);
        if (cm) return addCard(cm[0]);
      } catch (e) {}
      logStep("❌ API-তে পাওয়া যায়নি—লিংক ওপেন করে X-Ray দাও!", true);
    };
    document.getElementById("_cs3_go").onclick = () => {
      if (!CARD_RE.test(cardUri)) return logStep("⚠️ আগে বৈধ card:// দাও!", true);
      let cap = spin(document.getElementById("_cs3_cap").value.trim());
      if (cap.length > 0 && cap.length < 178) cap += "\u200B\u200C";
      firstComment = document.getElementById("_cs3_fc").value.trim();
      autoPin = document.getElementById("_cs3_pin").checked;
      armed = true;
      p.style.display = "none";
      logStep("🚀 কম্পোজ ওপেন করে পোস্ট করা হচ্ছে...", false);

      let n = 0;
      const iv = setInterval(() => {
        const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
        if (tb) {
          clearInterval(iv);
          tb.focus();
          if (cap) document.execCommand("insertText", false, cap);
          setTimeout(() => {
            const btn = document.querySelector('[data-testid*="tweetButton"]');
            if (btn) btn.click();
            else logStep("⚠️ Post বাটন পাওয়া যায়নি!", true);
          }, 420);
        } else {
          if (n === 0 || n === 5) document.querySelector('[data-testid*=Tweet_Button],a[href="/compose/post"]')?.click();
          if (++n > 14) { clearInterval(iv); logStep("⚠️ Compose বক্স ওপেন হয়নি!", true); }
        }
      }, 240);
    };

    const dm = xrayScan();
    if (dm && !cardUri) addCard(dm);
  }

  window.__b30Card = { open: openWidget, xray: xrayScan, getLogs: () => debugLogs.join("\n") };
})();

(function() {
  if (window.__b30Sniff) return;

  const tweetMp4Map = new Map();

  function isPlayableMp4(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const low = u.toLowerCase();
    if (low.includes(".m4s") || low.includes(".m3u8") || low.includes(".ts") || low.includes(".mpd")
      || low.includes("init.mp4") || low.includes("mp4a") || low.includes("byterange") || low.includes("segment")) return false;
    if (low.includes("video.twimg.com")) {
      return low.includes(".mp4") && (low.includes("/vid/") || low.includes("tweet_video") || low.includes("amplify_video") || low.includes("ext_tw_video"));
    }
    return low.includes(".mp4") || low.includes(".webm") || low.includes(".mov");
  }

  function qualityScore(url) {
    const m = url.match(/\/(\d+)x(\d+)\//);
    if (m) return parseInt(m[1], 10) * parseInt(m[2], 10);
    if (url.includes("tweet_video")) return 500000;
    return 100000;
  }

  function rankHighMedLow3(urls) {
    const uniq = [];
    const seenBase = new Set();
    const sorted = [...urls].filter(isPlayableMp4).sort((a, b) => qualityScore(b) - qualityScore(a));
    for (const u of sorted) {
      const clean = u.replace(/\\\//g, "/").trim();
      const base = clean.split("?")[0];
      if (!seenBase.has(base)) {
        seenBase.add(base);
        uniq.push(clean);
      }
    }
    if (uniq.length <= 3) return uniq;
    // Strictly pick: Highest (index 0), Medium (middle), Lowest (last)
    return [uniq[0], uniq[Math.floor(uniq.length / 2)], uniq[uniq.length - 1]];
  }

  function registerTweetMp4(tid, url) {
    if (!tid || !isPlayableMp4(url)) return;
    if (!tweetMp4Map.has(tid)) tweetMp4Map.set(tid, new Set());
    tweetMp4Map.get(tid).add(url.replace(/\\\//g, "/").trim());
    if (tweetMp4Map.size > 120) tweetMp4Map.delete(tweetMp4Map.keys().next().value);
  }

  function walkGraphqlForTweetMedia(node, currentTid) {
    if (!node || typeof node !== "object") return;
    if (Array.isArray(node)) { for (let i = 0; i < node.length; i++) walkGraphqlForTweetMedia(node[i], currentTid); return; }
    const tid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id
      : ((typeof node.id_str === "string" && /^\d{15,22}$/.test(node.id_str) && (node.extended_entities || node.entities || node.full_text)) ? node.id_str : currentTid);
    if (node.video_info && Array.isArray(node.video_info.variants) && tid) {
      for (const v of node.video_info.variants) if (v && v.url && isPlayableMp4(v.url)) registerTweetMp4(tid, v.url);
    }
    // ADS / VIDEO CARD SUPPORT: Parse unified_card & binding_values stringified JSON!
    if (tid && typeof node.string_value === "string" && (node.string_value.includes("video.twimg.com") || node.string_value.includes("media_entities"))) {
      try {
        const ms = node.string_value.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || [];
        ms.forEach(u => registerTweetMp4(tid, u));
      } catch (e) {}
    }
    for (const k in node) {
      if (k === "video_info") continue;
      const val = node[k];
      if (val && typeof val === "object") walkGraphqlForTweetMedia(val, tid);
    }
  }

  const _origFetch = window.fetch;
  window.fetch = function(u, o) {
    return _origFetch.call(this, u, o).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("graphql") || s.includes("TweetDetail") || s.includes("HomeTimeline") || s.includes("UserTweets") || s.includes("SearchTimeline")) {
          r.clone().json().then(j => walkGraphqlForTweetMedia(j, "")).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  const _origOpen = XMLHttpRequest.prototype.open;
  XMLHttpRequest.prototype.open = function(m, u) {
    this.addEventListener("load", function() {
      try { if (typeof this.responseText === "string" && this.responseText.includes("video_info")) walkGraphqlForTweetMedia(JSON.parse(this.responseText), ""); } catch (e) {}
    });
    return _origOpen.apply(this, arguments);
  };

  function getArticleTweetId(art) {
    if (art) {
      for (const a of art.querySelectorAll('a[href*="/status/"]')) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m && m[1]) return m[1];
      }
    }
    const urlM = location.href.match(/\/status\/(\d{15,22})/);
    return urlM ? urlM[1] : "";
  }

  function extractExactFiberMp4(targetEl) {
    if (!targetEl) return [];
    const found = [];
    const nodes = [targetEl, ...targetEl.querySelectorAll("video, [data-testid='videoPlayer'], [data-testid='videoComponent'], [data-testid='card.wrapper'], [data-testid='card.layoutLarge.media'], div")].slice(0, 50);
    for (const el of nodes) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) {
          try {
            const raw = JSON.stringify(el[k]);
            if (raw && raw.includes("video.twimg.com")) {
              (raw.match(/https?:\/\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => { if (isPlayableMp4(u)) found.push(u); });
            }
          } catch (e) {}
        }
      }
      if (found.length >= 8) break;
    }
    return rankHighMedLow3(found);
  }

  function getExactMp4ForTarget(art, vid) {
    const collected = [];
    if (vid) {
      if (isPlayableMp4(vid.currentSrc)) collected.push(vid.currentSrc);
      if (isPlayableMp4(vid.src)) collected.push(vid.src);
      vid.querySelectorAll("source").forEach(s => { if (isPlayableMp4(s.src)) collected.push(s.src); });
    }
    const tid = getArticleTweetId(art);
    if (tid && tweetMp4Map.has(tid)) tweetMp4Map.get(tid).forEach(u => collected.push(u));
    if (art && collected.length < 3) extractExactFiberMp4(art).forEach(u => collected.push(u));
    return rankHighMedLow3(collected);
  }

  function buildImageQualityTiers(src) {
    if (!src || !src.startsWith("http")) return [];
    if (src.includes("pbs.twimg.com")) {
      const base = src.replace(/name=[a-z0-9_]+/i, "name=orig");
      const med = base.replace("name=orig", "name=large");
      const low = base.replace("name=orig", "name=small");
      return [
        { lbl: "🔥 HIGH (Original HD)", url: base },
        { lbl: "⚡ MEDIUM (Large)", url: med },
        { lbl: "🪶 LOW (Fast Small)", url: low }
      ];
    }
    return [{ lbl: "🔥 HIGH (Original)", url: src }];
  }

  function scanCurrentPostImages(art) {
    const scope = art || document.querySelector("article") || document;
    const imgs = [];
    scope.querySelectorAll("img").forEach(im => {
      const src = im.currentSrc || im.src || "";
      if (!src.startsWith("http") || src.includes("emoji") || src.includes("profile_images")) return;
      if ((im.naturalWidth || im.width || 0) >= 120 || src.includes("pbs.twimg.com/media")) {
        const hd = src.includes("pbs.twimg.com") ? src.replace(/name=[a-z0-9_]+/i, "name=orig") : src;
        if (!imgs.includes(hd)) imgs.push(hd);
      }
    });
    return imgs.slice(0, 3);
  }

  function renderMediaSheet(title, items) {
    const old = document.getElementById("_b30_ctx");
    if (old) old.remove();
    const menu = document.createElement("div");
    menu.id = "_b30_ctx";
    menu.style.cssText = "position:fixed;left:50%;bottom:74px;transform:translateX(-50%);z-index:2147483647;width:302px;background:#0F172A;color:#F8FAFC;border:1.5px solid #38BDF8;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:12px;";
    menu.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;"><b style="color:#38BDF8;">${title}</b><span id="_b30_cx" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b30_cb"></div>`;
    document.body.appendChild(menu);
    document.getElementById("_b30_cx").onclick = () => menu.remove();

    const body = document.getElementById("_b30_cb");
    const capped = items.slice(0, 3);
    if (!capped.length) {
      body.innerHTML = "<div style='color:#FDA4AF;font-size:11.5px;line-height:1.4;'>এই ভিডিওর ডাইরেক্ট MP4 এখনো লোড হয়নি।<br>👉 টিপস: ভিডিওটা ১ সেকেন্ড প্লে করে আবার ভিডিওর মাঝখানে চাপ দিয়ে ধরো!</div>";
      return;
    }
    const tierNames = ["🔥 HIGH", "⚡ MEDIUM", "🪶 LOW"];
    capped.forEach((it, idx) => {
      const resTag = (it.url.match(/\/(\d+x\d+)\//) || [])[1] || "";
      const card = document.createElement("div");
      card.style.cssText = "background:#1E293B;border:1px solid #334155;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div");
      lbl.textContent = (it.lbl || tierNames[idx]) + (resTag ? ` [${resTag}]` : "") + " • 🧼 Auto-Clean";
      lbl.style.cssText = "color:#E2E8F0;font-size:11px;font-weight:700;margin-bottom:6px;";
      const row = document.createElement("div");
      row.style.cssText = "display:flex;gap:5px;";
      const bPl = document.createElement("button");
      bPl.textContent = "▶ প্লে";
      bPl.style.cssText = "background:#38BDF8;color:#0B0F17;border:0;border-radius:7px;padding:6px 10px;font-weight:800;font-size:10.5px;";
      bPl.onclick = () => { window.open(it.url, "_blank"); menu.remove(); };
      const bCp = document.createElement("button");
      bCp.textContent = "📋 লিংক";
      bCp.style.cssText = "flex:1;background:#F59E0B;color:#0B0F17;border:0;border-radius:7px;padding:6px;font-weight:800;font-size:10.5px;";
      bCp.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText(it.lbl, it.url); menu.remove(); };
      const bDl = document.createElement("button");
      bDl.textContent = "📥 ক্লিন নামাও";
      bDl.style.cssText = "flex:1;background:#10B981;color:#0B0F17;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.downloadUrl(it.url); menu.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl);
      card.appendChild(lbl); card.appendChild(row); body.appendChild(card);
    });
  }

  function openCurrentTweetMediaSheet() {
    let targetArt = null;
    const urlTid = (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
    const arts = [...document.querySelectorAll("article")];
    if (urlTid) targetArt = arts.find(a => getArticleTweetId(a) === urlTid) || arts[0] || null;
    else {
      const cy = window.innerHeight / 2;
      targetArt = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0] || null;
    }
    const vid = targetArt ? targetArt.querySelector("video") : document.querySelector("video");
    const mp4s = getExactMp4ForTarget(targetArt, vid);
    const tierNames = ["🔥 HIGH MP4", "⚡ MEDIUM MP4", "🪶 LOW MP4"];
    const items = mp4s.map((u, i) => ({ lbl: tierNames[i] || ("🎬 MP4 #" + (i + 1)), url: u }));
    if (!items.length) {
      const imgs = scanCurrentPostImages(targetArt);
      if (imgs.length) buildImageQualityTiers(imgs[0]).forEach(x => items.push(x));
    }
    renderMediaSheet("🎬 এক্সাক্ট মিডিয়া (High → Med → Low)", items);
  }

  // FIXED v3.2: ONLY triggers if user directly long-presses an IMG or VIDEO player — NEVER blocks text selection/copying!
  document.addEventListener("contextmenu", (e) => {
    try {
      const t = e.target;
      if (!t || !window.BrsrBridge) return;
      // If user is pressing on text, input, tweetText, span, or link -> DO NOT INTERCEPT! Let normal text copy work!
      if (t.closest && t.closest('[data-testid="tweetText"], input, textarea, [role="textbox"], p, h1, h2, h3')) return;
      const sel = window.getSelection ? String(window.getSelection()).trim() : "";
      if (sel.length > 0) return;

      const isDirectImg = t.tagName === "IMG";
      const vidPlayer = (t.tagName === "VIDEO") ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],[data-testid='videoComponent'],[data-testid='card.wrapper'],[data-testid='card.layoutLarge.media'],video") : null);
      if (!isDirectImg && !vidPlayer) return;

      const art = t.closest ? t.closest("article") : null;
      const items = [];
      if (vidPlayer) {
        const vid = vidPlayer.tagName === "VIDEO" ? vidPlayer : vidPlayer.querySelector("video");
        const tierNames = ["🔥 HIGH MP4", "⚡ MEDIUM MP4", "🪶 LOW MP4"];
        getExactMp4ForTarget(art, vid).forEach((u, i) => items.push({ lbl: tierNames[i] || ("🎬 MP4 #" + (i + 1)), url: u }));
      } else if (isDirectImg && t.src && t.src.startsWith("http") && !t.src.includes("emoji")) {
        buildImageQualityTiers(t.currentSrc || t.src).forEach(x => items.push(x));
      }
      if (!items.length) return;
      e.preventDefault();
      renderMediaSheet("⚡ এক্সাক্ট মিডিয়া (High → Med → Low)", items);
    } catch (err) {}
  }, true);

  window.__b30Sniff = {
    scanPageHtml5Media: () => {
      const urlTid = (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
      const arts = [...document.querySelectorAll("article")];
      const art = urlTid ? (arts.find(a => getArticleTweetId(a) === urlTid) || arts[0]) : arts[0];
      return getExactMp4ForTarget(art, art ? art.querySelector("video") : document.querySelector("video"));
    },
    scanCurrentPostImages,
    scanAllHdImages: () => scanCurrentPostImages(null),
    isPlayable: isPlayableMp4,
    openDirectMediaSheet: openCurrentTweetMediaSheet,
    openCurrentTweetMediaSheet,
    extractTweetMp4: async () => window.__b30Sniff.scanPageHtml5Media()
  };
})();

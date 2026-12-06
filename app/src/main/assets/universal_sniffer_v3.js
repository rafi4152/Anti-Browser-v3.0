(function() {
  if (window.__b30Sniff) return;

  // Map strictly by exact Tweet ID -> Set of verified playable MP4 URLs for THAT tweet ONLY!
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

  function dedupeTop3(urls) {
    const uniq = [];
    const seenBase = new Set();
    const sorted = [...urls].filter(isPlayableMp4).sort((a, b) => qualityScore(b) - qualityScore(a));
    for (const u of sorted) {
      const clean = u.replace(/\\\//g, "/").trim();
      const base = clean.split("?")[0];
      if (!seenBase.has(base)) {
        seenBase.add(base);
        uniq.push(clean);
        if (uniq.length >= 3) break;
      }
    }
    return uniq;
  }

  function registerTweetMp4(tid, url) {
    if (!tid || !isPlayableMp4(url)) return;
    if (!tweetMp4Map.has(tid)) tweetMp4Map.set(tid, new Set());
    tweetMp4Map.get(tid).add(url.replace(/\\\//g, "/").trim());
    if (tweetMp4Map.size > 120) {
      const firstKey = tweetMp4Map.keys().next().value;
      tweetMp4Map.delete(firstKey);
    }
  }

  // Deep recursive JSON walker that maps each tweet's rest_id/id_str ONLY to its OWN video variants!
  function walkGraphqlForTweetMedia(node, currentTid) {
    if (!node || typeof node !== "object") return;
    if (Array.isArray(node)) {
      for (let i = 0; i < node.length; i++) walkGraphqlForTweetMedia(node[i], currentTid);
      return;
    }
    const tid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id
      : ((typeof node.id_str === "string" && /^\d{15,22}$/.test(node.id_str) && (node.extended_entities || node.entities || node.full_text)) ? node.id_str : currentTid);

    if (node.video_info && Array.isArray(node.video_info.variants) && tid) {
      for (const v of node.video_info.variants) {
        if (v && v.url && isPlayableMp4(v.url)) registerTweetMp4(tid, v.url);
      }
    }
    for (const k in node) {
      if (k === "video_info") continue;
      const val = node[k];
      if (val && typeof val === "object") walkGraphqlForTweetMedia(val, tid);
    }
  }

  // Hook Fetch & XHR to populate exact tweet_id -> MP4 map (zero external APIs!)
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
      try {
        if (typeof this.responseText === "string" && this.responseText.includes("video_info")) {
          walkGraphqlForTweetMedia(JSON.parse(this.responseText), "");
        }
      } catch (e) {}
    });
    return _origOpen.apply(this, arguments);
  };

  function getArticleTweetId(art) {
    if (art) {
      const lnks = art.querySelectorAll('a[href*="/status/"]');
      for (const a of lnks) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m && m[1]) return m[1];
      }
    }
    const urlM = location.href.match(/\/status\/(\d{15,22})/);
    return urlM ? urlM[1] : "";
  }

  // Extract ONLY from the exact pressed <article> / <video> React Fiber (never touches other posts!)
  function extractExactFiberMp4(targetEl) {
    if (!targetEl) return [];
    const found = [];
    const nodes = [targetEl, ...targetEl.querySelectorAll("video, [data-testid='videoPlayer'], [data-testid='videoComponent'], div")].slice(0, 35);
    for (const el of nodes) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) {
          try {
            const raw = JSON.stringify(el[k]);
            if (raw && raw.includes("video.twimg.com")) {
              const ms = raw.match(/https?:\/\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || [];
              ms.forEach(u => { if (isPlayableMp4(u)) found.push(u); });
            }
          } catch (e) {}
        }
      }
      if (found.length >= 6) break;
    }
    return dedupeTop3(found);
  }

  function getExactMp4ForTarget(art, vid) {
    const collected = [];
    // 1. Direct <video> src if playable MP4 (works on Facebook, IG, TikTok, direct MP4 sites!)
    if (vid) {
      if (isPlayableMp4(vid.currentSrc)) collected.push(vid.currentSrc);
      if (isPlayableMp4(vid.src)) collected.push(vid.src);
      vid.querySelectorAll("source").forEach(s => { if (isPlayableMp4(s.src)) collected.push(s.src); });
    }
    // 2. Exact Tweet ID from GraphQL Map (100% accurate to THIS tweet!)
    const tid = getArticleTweetId(art);
    if (tid && tweetMp4Map.has(tid)) {
      tweetMp4Map.get(tid).forEach(u => collected.push(u));
    }
    // 3. Exact React Fiber of THIS pressed article ONLY
    if (art && collected.length < 3) {
      extractExactFiberMp4(art).forEach(u => collected.push(u));
    }
    return dedupeTop3(collected); // STRICTLY MAX 3 LINKS!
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
    return imgs.slice(0, 3); // Max 3 clean HD images!
  }

  function renderMediaSheet(title, items) {
    const old = document.getElementById("_b30_ctx");
    if (old) old.remove();
    const menu = document.createElement("div");
    menu.id = "_b30_ctx";
    menu.style.cssText = "position:fixed;left:50%;bottom:84px;transform:translateX(-50%);z-index:2147483647;width:300px;background:#111827;color:#F8FAFC;border:1.5px solid #38BDF8;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:12px;";
    menu.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;"><b style="color:#38BDF8;">${title}</b><span id="_b30_cx" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b30_cb"></div>`;
    document.body.appendChild(menu);
    document.getElementById("_b30_cx").onclick = () => menu.remove();

    const body = document.getElementById("_b30_cb");
    const capped = items.slice(0, 3); // HARD CAP: MAX 3 LINKS!
    if (!capped.length) {
      body.innerHTML = "<div style='color:#FDA4AF;font-size:11.5px;line-height:1.4;'>এই পোস্টের ডাইরেক্ট MP4 এখনো লোড হয়নি।<br>👉 টিপস: ভিডিওটা ১ বার ট্যাপ করে প্লে করো, তারপর চাপ দিয়ে ধরো!</div>";
      return;
    }
    capped.forEach((it, idx) => {
      const resTag = (it.url.match(/\/(\d+x\d+)\//) || [])[1] || "HD";
      const card = document.createElement("div");
      card.style.cssText = "background:#1B2536;border:1px solid #2A374F;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div");
      lbl.textContent = `${it.lbl} [${resTag}]`;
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
      bDl.textContent = "📥 নামাও";
      bDl.style.cssText = "flex:1;background:#10B981;color:#0B0F17;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.downloadUrl(it.url); menu.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl);
      card.appendChild(lbl); card.appendChild(row); body.appendChild(card);
    });
  }

  function openCurrentTweetMediaSheet() {
    // Pick the exact tweet in viewport center or current status page!
    let targetArt = null;
    const urlTid = (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
    const arts = [...document.querySelectorAll("article")];
    if (urlTid) {
      targetArt = arts.find(a => getArticleTweetId(a) === urlTid) || arts[0] || null;
    } else {
      const cy = window.innerHeight / 2;
      targetArt = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0] || null;
    }
    const vid = targetArt ? targetArt.querySelector("video") : document.querySelector("video");
    const mp4s = getExactMp4ForTarget(targetArt, vid);
    const items = mp4s.map((u, i) => ({ lbl: "🎬 Exact MP4 #" + (i + 1), url: u }));
    if (!items.length) {
      scanCurrentPostImages(targetArt).forEach((u, i) => items.push({ lbl: "🖼️ HD ছবি #" + (i + 1), url: u }));
    }
    renderMediaSheet("🎬 এক্সাক্ট মিডিয়া (সর্বোচ্চ ৩ লিংক)", items);
  }

  // Long-Press Smart Media Grabber — STRICTLY THIS PRESSED VIDEO / IMAGE ONLY!
  document.addEventListener("contextmenu", (e) => {
    try {
      const t = e.target;
      if (!t || !window.BrsrBridge) return;
      const img = t.tagName === "IMG" ? t : (t.closest ? t.closest("img") : null);
      const vid = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("video") : null);
      const art = t.closest ? t.closest("article") : null;
      if (!img && !vid && !art) return;

      const items = [];
      // If user pressed directly on a video or video container inside an article, prioritize EXACT video MP4s!
      const isVidPress = !!vid || !!(t.closest && t.closest("[data-testid='videoPlayer'],[data-testid='videoComponent']"));
      if (isVidPress || (art && art.querySelector("video"))) {
        getExactMp4ForTarget(art, vid || (art ? art.querySelector("video") : null)).forEach((u, i) => {
          items.push({ lbl: "🎬 Exact MP4 #" + (i + 1), url: u });
        });
      }
      if (img && img.src && img.src.startsWith("http") && !img.src.includes("emoji") && items.length < 3) {
        const hd = img.src.includes("pbs.twimg.com") ? img.src.replace(/name=[a-z0-9_]+/i, "name=orig") : img.src;
        items.push({ lbl: "🖼️ ফুল HD ছবি", url: hd });
      }
      if (!items.length) return;
      e.preventDefault();
      renderMediaSheet("⚡ এক্সাক্ট মিডিয়া গ্র্যাবার (Max 3)", items);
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

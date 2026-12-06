(function() {
  if (window.__b30Sniff) return;

  const directMp4Pool = [];

  function isPlayable(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const low = u.toLowerCase();
    if (low.includes(".m4s") || low.includes(".m3u8") || low.includes(".ts") || low.includes(".mpd")
      || low.includes("init.mp4") || low.includes("mp4a") || low.includes("byterange") || low.includes("segment")) return false;
    if (low.includes("video.twimg.com")) {
      return low.includes(".mp4") && (low.includes("/vid/") || low.includes("tweet_video") || low.includes("amplify_video") || low.includes("ext_tw_video"));
    }
    return low.includes(".mp4") || low.includes(".webm") || low.includes(".mov");
  }

  function addDirectMp4(u) {
    if (!u) return;
    const clean = String(u).replace(/\\\//g, "/").trim();
    if (isPlayable(clean) && !directMp4Pool.includes(clean)) {
      directMp4Pool.unshift(clean);
      if (directMp4Pool.length > 35) directMp4Pool.pop();
    }
  }

  function harvestMp4FromText(txt) {
    if (!txt || !txt.includes(".mp4")) return;
    const matches = txt.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || [];
    matches.forEach(addDirectMp4);
  }

  // Hook Fetch & XHR directly inside the browser (100% zero external API needed!)
  const _origFetch = window.fetch;
  window.fetch = function(u, o) {
    return _origFetch.call(this, u, o).then(r => {
      try {
        const urlStr = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (urlStr.includes("graphql") || urlStr.includes("TweetDetail") || urlStr.includes("HomeTimeline") || urlStr.includes("UserTweets")) {
          r.clone().text().then(harvestMp4FromText).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  const _origOpen = XMLHttpRequest.prototype.open;
  XMLHttpRequest.prototype.open = function(m, u) {
    this.addEventListener("load", function() {
      try { if (typeof this.responseText === "string") harvestMp4FromText(this.responseText); } catch (e) {}
    });
    return _origOpen.apply(this, arguments);
  };

  // Extract highest-bitrate direct MP4 from React Fiber of the pressed Tweet/Article!
  function extractFromReactFiber(rootEl) {
    const found = [];
    const nodes = rootEl ? [rootEl, ...rootEl.querySelectorAll("div,video")] : [...document.querySelectorAll("article")];
    for (const el of nodes.slice(0, 45)) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) {
          try {
            const raw = JSON.stringify(el[k]);
            if (raw && raw.includes("video.twimg.com")) {
              const ms = raw.match(/https?:\/\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || [];
              ms.forEach(u => { if (isPlayable(u) && !found.includes(u)) found.push(u); });
            }
          } catch (e) {}
        }
      }
      if (found.length >= 6) break;
    }
    // Sort highest resolution first (e.g. 1280x720 / 1080x1920)
    found.sort((a, b) => {
      const ra = (a.match(/\/(\d+)x(\d+)\//) || [0, 0, 0]);
      const rb = (b.match(/\/(\d+)x(\d+)\//) || [0, 0, 0]);
      return (parseInt(rb[1]) * parseInt(rb[2])) - (parseInt(ra[1]) * parseInt(ra[2]));
    });
    return found;
  }

  function scanPageHtml5Media() {
    const found = [...directMp4Pool];
    const push = (u) => { if (isPlayable(u) && !found.includes(u)) found.push(u); };
    document.querySelectorAll("video, source").forEach(el => {
      push(el.currentSrc || "");
      push(el.src || "");
      push(el.getAttribute("data-src") || "");
    });
    extractFromReactFiber(null).forEach(push);
    try {
      if (window.BrsrBridge) JSON.parse(window.BrsrBridge.getSniffedVideos() || "[]").forEach(push);
    } catch (e) {}
    return found;
  }

  function scanAllHdImages() {
    const imgs = [];
    const push = (u) => {
      if (!u || !u.startsWith("http")) return;
      const hd = u.includes("pbs.twimg.com") ? u.replace(/name=[a-z0-9_]+/i, "name=orig") : u;
      if (!imgs.includes(hd)) imgs.push(hd);
    };
    document.querySelectorAll("img").forEach(im => {
      if ((im.naturalWidth || im.width || 0) >= 120 || (im.src || "").includes("pbs.twimg.com/media")) push(im.currentSrc || im.src);
    });
    return imgs.slice(0, 40);
  }

  function renderMediaSheet(title, items) {
    const old = document.getElementById("_b30_ctx");
    if (old) old.remove();
    const menu = document.createElement("div");
    menu.id = "_b30_ctx";
    menu.style.cssText = "position:fixed;left:50%;bottom:84px;transform:translateX(-50%);z-index:2147483647;width:292px;max-height:60vh;overflow:auto;background:#081C15;color:#fff;border:2px solid #00E676;border-radius:15px;padding:11px;box-shadow:0 14px 36px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:12px;";
    menu.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;"><b style="color:#FACC15;">${title}</b><span id="_b30_cx" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b30_cb"></div>`;
    document.body.appendChild(menu);
    document.getElementById("_b30_cx").onclick = () => menu.remove();

    const body = document.getElementById("_b30_cb");
    if (!items.length) {
      body.innerHTML = "<div style='color:#FDA4AF;font-size:11px;'>ভিডিওটা ১ সেকেন্ড প্লে করে আবার চাপ দিয়ে ধরো—ডাইরেক্ট MP4 চলে আসবে!</div>";
      return;
    }
    items.slice(0, 6).forEach(it => {
      const card = document.createElement("div");
      card.style.cssText = "background:#05130E;border:1px solid #14532D;border-radius:9px;padding:7px;margin-bottom:6px;";
      const lbl = document.createElement("div");
      lbl.textContent = it.lbl + " • " + it.url.slice(0, 34) + "...";
      lbl.style.cssText = "color:#A7F3D0;font-size:10px;margin-bottom:5px;word-break:break-all;";
      const row = document.createElement("div");
      row.style.cssText = "display:flex;gap:4px;";
      const bPl = document.createElement("button");
      bPl.textContent = "▶ প্লে";
      bPl.style.cssText = "background:#0284C7;color:#fff;border:0;border-radius:6px;padding:6px 8px;font-weight:800;font-size:10.5px;";
      bPl.onclick = () => { window.open(it.url, "_blank"); menu.remove(); };
      const bCp = document.createElement("button");
      bCp.textContent = "📋 লিংক";
      bCp.style.cssText = "flex:1;background:#FACC15;color:#000;border:0;border-radius:6px;padding:6px;font-weight:800;font-size:10.5px;";
      bCp.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.copyText(it.lbl, it.url); menu.remove(); };
      const bDl = document.createElement("button");
      bDl.textContent = "📥 নামাও";
      bDl.style.cssText = "flex:1;background:#00E676;color:#000;border:0;border-radius:6px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.BrsrBridge) window.BrsrBridge.downloadUrl(it.url); menu.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl);
      card.appendChild(lbl); card.appendChild(row); body.appendChild(card);
    });
  }

  function openDirectMediaSheet() {
    const mp4s = scanPageHtml5Media();
    const items = mp4s.map((u, i) => ({ lbl: "🎬 Direct MP4 #" + (i + 1), url: u }));
    renderMediaSheet("🎬 ইন-ব্রাউজার ডাইরেক্ট MP4 (" + items.length + ")", items);
  }

  // Long-Press Smart Media Grabber (Zero External API — Direct In-Browser MP4 + HD Image!)
  document.addEventListener("contextmenu", (e) => {
    try {
      const t = e.target;
      if (!t || !window.BrsrBridge) return;
      const img = t.tagName === "IMG" ? t : (t.closest ? t.closest("img") : null);
      const vid = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("video") : null);
      const art = t.closest ? t.closest("article") : null;
      if (!img && !vid && !art) return;

      const items = [];
      if (img && img.src && img.src.startsWith("http") && !img.src.includes("emoji")) {
        const hd = img.src.includes("pbs.twimg.com") ? img.src.replace(/name=[a-z0-9_]+/i, "name=orig") : img.src;
        items.push({ lbl: "🖼️ ফুল HD ছবি", url: hd });
      }
      if (vid && isPlayable(vid.currentSrc || vid.src)) {
        items.push({ lbl: "🎬 Direct MP4", url: vid.currentSrc || vid.src });
      }
      if (art) {
        extractFromReactFiber(art).forEach((u, i) => {
          if (!items.some(x => x.url === u)) items.push({ lbl: "🎬 HD MP4 #" + (i + 1), url: u });
        });
      }
      if (!items.length && (vid || (art && art.querySelector("video")))) {
        scanPageHtml5Media().slice(0, 3).forEach((u, i) => items.push({ lbl: "🎬 Sniffed MP4 #" + (i + 1), url: u }));
      }
      if (!items.length) return;
      e.preventDefault();
      renderMediaSheet("⚡ ডাইরেক্ট মিডিয়া গ্র্যাবার (100% Working)", items);
    } catch (err) {}
  }, true);

  window.__b30Sniff = { scanPageHtml5Media, scanAllHdImages, isPlayable, openDirectMediaSheet, extractTweetMp4: async () => scanPageHtml5Media() };
})();

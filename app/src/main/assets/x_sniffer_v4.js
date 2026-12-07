(function() {
  if (window.__b40Sniff) return;
  const mp4Map = new Map();

  function isMp4(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const l = u.toLowerCase();
    if (l.includes(".m4s") || l.includes(".m3u8") || l.includes(".ts") || l.includes(".mpd") || l.includes("init.mp4") || l.includes("mp4a") || l.includes("byterange")) return false;
    return l.includes(".mp4") || l.includes(".webm");
  }
  function isVideoThumb(u) {
    if (!u || typeof u !== "string") return false;
    const l = u.toLowerCase();
    return l.includes("video_thumb") || l.includes("amplify_video") || l.includes("tweet_video");
  }
  function extractMediaIdFromPoster(u) {
    if (!u || typeof u !== "string") return "";
    const m = u.match(/(?:ext_tw_video_thumb|amplify_video_thumb|tweet_video_thumb)\/(\d{10,22})/);
    return m ? m[1] : "";
  }
  function score(u) {
    const m = u.match(/\/(\d+)x(\d+)\//);
    return m ? parseInt(m[1], 10) * parseInt(m[2], 10) : 100000;
  }
  function top3(urls) {
    const out = [], seen = new Set();
    [...urls].filter(isMp4).sort((a, b) => score(b) - score(a)).forEach(u => {
      const c = u.replace(/\\\//g, "/").trim(), b = c.split("?")[0];
      if (!seen.has(b)) { seen.add(b); out.push(c); }
    });
    if (out.length === 0) return [];
    if (out.length === 1) return [out[0]];
    if (out.length === 2) return [out[0], out[1]];
    return [out[0], out[Math.floor(out.length / 2)], out[out.length - 1]];
  }
  function addKey(key, u) {
    if (!isMp4(u) || !key) return;
    const clean = u.replace(/\\\//g, "/").trim();
    if (!mp4Map.has(key)) mp4Map.set(key, new Set());
    mp4Map.get(key).add(clean);
  }
  function walkJson(node, tid, vis, dep) {
    if (!node || typeof node !== "object" || dep > 16 || vis.has(node)) return;
    vis.add(node);
    if (Array.isArray(node)) { node.forEach(x => walkJson(x, tid, vis, dep + 1)); return; }
    const nextTid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id :
                    (typeof node.id_str === "string" && /^\d{15,22}$/.test(node.id_str)) ? node.id_str : tid;
    if (node.video_info && Array.isArray(node.video_info.variants)) {
      node.video_info.variants.forEach(v => {
        if (v && v.url) {
          addKey(nextTid, v.url);
          const mid = (v.url.match(/\/(\d{12,22})\//) || [])[1];
          if (mid) addKey(mid, v.url);
        }
      });
    }
    for (const k in node) {
      try {
        const val = node[k];
        if (typeof val === "string" && val.includes("video.twimg.com")) {
          (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => {
            addKey(nextTid, u);
            const mid = (u.match(/\/(\d{12,22})\//) || [])[1];
            if (mid) addKey(mid, u);
          });
        } else if (val && typeof val === "object") {
          walkJson(val, nextTid, vis, dep + 1);
        }
      } catch (e) {}
    }
  }

  const _of = window.fetch;
  window.fetch = function(u, o) {
    return _of.apply(this, arguments).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("graphql") || s.includes("Tweet") || s.includes("Timeline") || s.includes("cards") || s.includes("adaptive") || s.includes("User")) {
          r.clone().json().then(j => walkJson(j, "", new WeakSet(), 0)).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  const _xo = XMLHttpRequest.prototype.open, _xs = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function(m, u) { this.__b40u = u; return _xo.apply(this, arguments); };
  XMLHttpRequest.prototype.send = function() {
    this.addEventListener("load", function() {
      try {
        if (this.responseText && this.responseText.includes("video.twimg.com")) {
          const j = JSON.parse(this.responseText);
          walkJson(j, "", new WeakSet(), 0);
        }
      } catch (e) {}
    });
    return _xs.apply(this, arguments);
  };

  function extractFromScopedFiber(scopeEl) {
    const found = [];
    if (!scopeEl) return found;
    const vis = new WeakSet();
    function walkFiber(obj, dep) {
      if (!obj || typeof obj !== "object" || dep > 16 || vis.has(obj)) return;
      vis.add(obj);
      if (Array.isArray(obj)) {
        for (let i = 0; i < Math.min(obj.length, 30); i++) walkFiber(obj[i], dep + 1);
        return;
      }
      if (obj.video_info && Array.isArray(obj.video_info.variants)) {
        obj.video_info.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      if (Array.isArray(obj.variants)) {
        obj.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      for (const k in obj) {
        if (k === "return" || k === "_owner" || k === "stateNode" || k === "alternate" || k === "sibling") continue;
        try {
          const val = obj[k];
          if (typeof val === "string" && val.includes("video.twimg.com")) {
            (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => found.push(u));
          } else if (val && typeof val === "object") {
            walkFiber(val, dep + 1);
          }
        } catch (e) {}
      }
    }
    const nodes = [scopeEl, ...scopeEl.querySelectorAll("video,[data-testid='videoPlayer'],[data-testid='card.wrapper'],[data-testid='tweetPhoto'],div")].slice(0, 45);
    for (const el of nodes) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) walkFiber(el[k], 0);
      }
    }
    return found;
  }

  function getTid(art) {
    if (art) {
      for (const a of art.querySelectorAll('a[href*="/status/"]')) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m) return m[1];
      }
    }
    return (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
  }

  function collectVideoForArticle(art, vid) {
    const arr = [];
    const scope = art || (vid ? vid.closest("div") : null);
    if (vid && isMp4(vid.currentSrc || vid.src)) arr.push(vid.currentSrc || vid.src);
    if (vid) vid.querySelectorAll("source").forEach(s => { if (isMp4(s.src)) arr.push(s.src); });

    const tid = getTid(art);
    if (tid && mp4Map.has(tid)) mp4Map.get(tid).forEach(u => arr.push(u));

    // Match poster media ID against mp4Map & Performance Resource Timing entries for this exact video!
    let posterMediaId = vid ? extractMediaIdFromPoster(vid.poster) : "";
    if (!posterMediaId && scope) {
      const thumbImg = scope.querySelector('img[src*="video_thumb"],img[src*="amplify_video"],img[src*="tweet_video"]');
      if (thumbImg) posterMediaId = extractMediaIdFromPoster(thumbImg.src);
    }
    if (posterMediaId) {
      if (mp4Map.has(posterMediaId)) mp4Map.get(posterMediaId).forEach(u => arr.push(u));
      try {
        performance.getEntriesByType("resource").forEach(e => {
          if (isMp4(e.name) && e.name.includes(posterMediaId)) arr.push(e.name);
        });
      } catch (e) {}
    }

    if (scope) extractFromScopedFiber(scope).forEach(u => arr.push(u));
    return top3(arr);
  }

  function openSheet(items, mediaType) {
    const old = document.getElementById("_b40_dl"); if (old) old.remove();
    const m = document.createElement("div"); m.id = "_b40_dl";
    m.style.cssText = "position:fixed;left:50%;bottom:68px;transform:translateX(-50%);z-index:2147483647;width:308px;background:#0B1222;color:#F8FAFC;border:1.8px solid #10B981;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
    m.innerHTML = '<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><b style="color:#10B981;">📥 Direct Media (' + (mediaType || 'Video') + ')</b><span id="_b40_dx" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b40_db"></div>';
    document.body.appendChild(m);
    document.getElementById("_b40_dx").onclick = () => m.remove();
    const db = document.getElementById("_b40_db");
    if (!items.length) {
      db.innerHTML = "<div style='color:#FDA4AF;'>⚠️ এই পোস্টের ভিডিও স্ট্রিম এখনো লোড হয়নি — ভিডিওটি ১ সেকেন্ড প্লে করে আবার চাপো!</div>";
      return;
    }
    const tiers = ["🔥 HIGH HD", "⚡ MEDIUM SD", "📦 LOW SAVER"];
    items.slice(0, 3).forEach((u, i) => {
      const res = (u.match(/\/(\d+x\d+)\//) || [])[1] || "";
      const card = document.createElement("div"); card.style.cssText = "background:#162136;border:1px solid #2C4369;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div"); lbl.textContent = tiers[i] + (res ? " [" + res + "]" : "") + " • Clean"; lbl.style.cssText = "font-size:11px;font-weight:700;margin-bottom:6px;color:#E2E8F0;";
      const row = document.createElement("div"); row.style.cssText = "display:flex;gap:5px;";
      const bPl = document.createElement("button"); bPl.textContent = "▶ নতুন ট্যাব"; bPl.style.cssText = "background:#00E5FF;color:#060B16;border:0;border-radius:7px;padding:6px 9px;font-weight:900;font-size:10.5px;";
      bPl.onclick = () => {
        if (window.B40Bridge && window.B40Bridge.openInNewTab) window.B40Bridge.openInNewTab(u);
        else window.open(u, "_blank");
        m.remove();
      };
      const bCp = document.createElement("button"); bCp.textContent = "📋 লিংক"; bCp.style.cssText = "flex:1;background:#F59E0B;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bCp.onclick = () => { if (window.B40Bridge) window.B40Bridge.copyText("Media URL", u); m.remove(); };
      const bDl = document.createElement("button"); bDl.textContent = "📥 সেভ"; bDl.style.cssText = "flex:1;background:#10B981;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.B40Bridge) window.B40Bridge.downloadUrl(u); m.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl); card.appendChild(lbl); card.appendChild(row); db.appendChild(card);
    });
  }

  function scanCurrent() {
    const cy = window.innerHeight / 2;
    const arts = [...document.querySelectorAll("article")];
    const art = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0];
    if (!art) { openSheet([], "Video"); return; }

    const vid = art.querySelector("video");
    const hasVideoBox = vid || art.querySelector('[data-testid="videoPlayer"],[data-testid="videoComponent"]');
    if (hasVideoBox) {
      const items = collectVideoForArticle(art, vid);
      openSheet(items, "Video");
      return;
    }

    const im = art.querySelector('img[src*="pbs.twimg.com/media"]');
    if (im && im.src && !isVideoThumb(im.src)) {
      const orig = im.src.replace(/name=[a-z0-9_]+/i, "name=orig");
      openSheet([orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")], "Image");
      return;
    }
    openSheet([], "Video");
  }

  document.addEventListener("contextmenu", e => {
    const t = e.target; if (!t || !window.B40Bridge) return;
    if (t.closest && t.closest('[data-testid="tweetText"],input,textarea,[role="textbox"],p,h1,h2,h3')) return;
    if (window.getSelection && String(window.getSelection()).trim().length > 0) return;

    const art = t.closest ? t.closest("article") : null;
    const vBox = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],[data-testid='videoComponent'],[data-testid='card.wrapper'],video") : null);
    const isImg = t.tagName === "IMG";
    const imgIsVideoPoster = isImg && (isVideoThumb(t.src) || Boolean(vBox));

    if (vBox || imgIsVideoPoster) {
      const vid = vBox ? (vBox.tagName === "VIDEO" ? vBox : vBox.querySelector("video")) : (art ? art.querySelector("video") : null);
      const items = collectVideoForArticle(art, vid);
      if (!items.length) return;
      e.preventDefault();
      openSheet(items, "Video");
      return;
    }

    if (isImg && t.src && t.src.startsWith("http") && !t.src.includes("emoji") && !isVideoThumb(t.src)) {
      e.preventDefault();
      const orig = t.src.includes("pbs.twimg.com") ? t.src.replace(/name=[a-z0-9_]+/i, "name=orig") : t.src;
      const items = t.src.includes("pbs.twimg.com") ? [orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")] : [orig];
      openSheet(items, "Image");
    }
  }, true);

  window.__b40Sniff = { openSheet, scanCurrent };
})();

(function() {
  if (window.__b40Sniff) return;
  const mp4Map = new Map();

  function isMp4(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const l = u.toLowerCase();
    if (l.includes(".m4s") || l.includes(".m3u8") || l.includes(".ts") || l.includes(".mpd") || l.includes("init.mp4") || l.includes("mp4a")) return false;
    return l.includes(".mp4") || l.includes(".webm");
  }
  function score(u) { const m = u.match(/\/(\d+)x(\d+)\//); return m ? parseInt(m[1], 10) * parseInt(m[2], 10) : 100000; }
  function top3(urls) {
    const out = [], seen = new Set();
    [...urls].filter(isMp4).sort((a, b) => score(b) - score(a)).forEach(u => {
      const c = u.replace(/\\\//g, "/").trim(), b = c.split("?")[0];
      if (!seen.has(b)) { seen.add(b); out.push(c); }
    });
    return out.length <= 3 ? out : [out[0], out[Math.floor(out.length / 2)], out[out.length - 1]];
  }
  function addTid(tid, u) {
    if (!tid || !isMp4(u)) return;
    if (!mp4Map.has(tid)) mp4Map.set(tid, new Set());
    mp4Map.get(tid).add(u.replace(/\\\//g, "/").trim());
  }
  function walk(node, tid) {
    if (!node || typeof node !== "object") return;
    if (Array.isArray(node)) { node.forEach(x => walk(x, tid)); return; }
    const nextTid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id : tid;
    if (node.video_info && Array.isArray(node.video_info.variants) && nextTid) {
      node.video_info.variants.forEach(v => { if (v && v.url && isMp4(v.url)) addTid(nextTid, v.url); });
    }
    if (nextTid && typeof node.string_value === "string" && node.string_value.includes("video.twimg.com")) {
      (node.string_value.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => addTid(nextTid, u));
    }
    for (const k in node) if (k !== "video_info" && node[k] && typeof node[k] === "object") walk(node[k], nextTid);
  }
  const _of = window.fetch;
  window.fetch = function(u, o) {
    return _of.call(this, u, o).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("graphql") || s.includes("TweetDetail") || s.includes("Timeline")) r.clone().json().then(j => walk(j, "")).catch(() => {});
      } catch (e) {}
      return r;
    });
  };
  function getTid(art) {
    if (art) {
      for (const a of art.querySelectorAll('a[href*="/status/"]')) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m) return m[1];
      }
    }
    return (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
  }
  function collectForArticle(art, vid) {
    const arr = [];
    if (vid && isMp4(vid.currentSrc || vid.src)) arr.push(vid.currentSrc || vid.src);
    const tid = getTid(art);
    if (tid && mp4Map.has(tid)) mp4Map.get(tid).forEach(u => arr.push(u));
    if (art) {
      for (const el of [art, ...art.querySelectorAll("video,[data-testid='videoPlayer'],[data-testid='card.wrapper'],div")].slice(0, 40)) {
        for (const k in el) if (k.startsWith("__react")) {
          try { const s = JSON.stringify(el[k]); if (s.includes("video.twimg.com")) (s.match(/https?:\/\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(x => arr.push(x)); } catch (e) {}
        }
        if (arr.length >= 8) break;
      }
    }
    return top3(arr);
  }
  function openSheet(items) {
    const old = document.getElementById("_b40_dl"); if (old) old.remove();
    const m = document.createElement("div"); m.id = "_b40_dl";
    m.style.cssText = "position:fixed;left:50%;bottom:66px;transform:translateX(-50%);z-index:2147483647;width:302px;background:#0B1222;color:#F8FAFC;border:1.8px solid #10B981;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
    m.innerHTML = '<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><b style="color:#10B981;">📥 Pro Media (High → Med → Low)</b><span id="_b40_dx" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b40_db"></div>';
    document.body.appendChild(m);
    document.getElementById("_b40_dx").onclick = () => m.remove();
    const db = document.getElementById("_b40_db");
    if (!items.length) { db.innerHTML = "<div style='color:#FDA4AF;'>ভিডিওটা ১ সেকেন্ড প্লে করে আবার চেষ্টা করো!</div>"; return; }
    const tiers = ["🔥 HIGH", "⚡ MEDIUM", "🪶 LOW"];
    items.slice(0, 3).forEach((u, i) => {
      const res = (u.match(/\/(\d+x\d+)\//) || [])[1] || "";
      const card = document.createElement("div"); card.style.cssText = "background:#162136;border:1px solid #2C4369;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div"); lbl.textContent = tiers[i] + (res ? " [" + res + "]" : "") + " • 🧼 EXIF/Hash Clean";
      lbl.style.cssText = "font-size:11px;font-weight:700;margin-bottom:6px;color:#E2E8F0;";
      const row = document.createElement("div"); row.style.cssText = "display:flex;gap:5px;";
      const bPl = document.createElement("button"); bPl.textContent = "▶ প্লে"; bPl.style.cssText = "background:#00E5FF;color:#060B16;border:0;border-radius:7px;padding:6px 10px;font-weight:900;font-size:10.5px;";
      bPl.onclick = () => { window.open(u, "_blank"); m.remove(); };
      const bCp = document.createElement("button"); bCp.textContent = "📋 লিংক"; bCp.style.cssText = "flex:1;background:#F59E0B;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bCp.onclick = () => { if (window.B40Bridge) window.B40Bridge.copyText("Media URL", u); m.remove(); };
      const bDl = document.createElement("button"); bDl.textContent = "📥 ক্লিন নামাও"; bDl.style.cssText = "flex:1;background:#10B981;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.B40Bridge) window.B40Bridge.downloadUrl(u); m.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl); card.appendChild(lbl); card.appendChild(row); db.appendChild(card);
    });
  }
  function scanCurrent() {
    const cy = window.innerHeight / 2;
    const arts = [...document.querySelectorAll("article")];
    const art = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0];
    let items = collectForArticle(art, art ? art.querySelector("video") : document.querySelector("video"));
    if (!items.length && art) {
      const im = art.querySelector('img[src*="pbs.twimg.com/media"]');
      if (im && im.src) items = [im.src.replace(/name=[a-z0-9_]+/i, "name=orig")];
    }
    openSheet(items);
  }
  document.addEventListener("contextmenu", e => {
    const t = e.target; if (!t || !window.B40Bridge) return;
    if (t.closest && t.closest('[data-testid="tweetText"],input,textarea,[role="textbox"],p,h1,h2,h3')) return;
    if (window.getSelection && String(window.getSelection()).trim().length > 0) return;
    const isImg = t.tagName === "IMG";
    const vBox = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],[data-testid='card.wrapper'],video") : null);
    if (!isImg && !vBox) return;
    let items = [];
    if (isImg && t.src && t.src.startsWith("http") && !t.src.includes("emoji")) {
      const orig = t.src.includes("pbs.twimg.com") ? t.src.replace(/name=[a-z0-9_]+/i, "name=orig") : t.src;
      items = t.src.includes("pbs.twimg.com") ? [orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")] : [orig];
    } else if (vBox) {
      items = collectForArticle(t.closest ? t.closest("article") : null, vBox.tagName === "VIDEO" ? vBox : vBox.querySelector("video"));
    }
    if (!items.length) return;
    e.preventDefault();
    openSheet(items);
  }, true);
  window.__b40Sniff = { openSheet, scanCurrent };
})();

(function() {
  if (window.__b40Sniff) return;
  function isMp4(u) {
    if (!u || !u.startsWith("http")) return false;
    const l = u.toLowerCase();
    if (l.includes(".m4s") || l.includes(".m3u8") || l.includes(".ts") || l.includes("init.mp4") || l.includes("mp4a")) return false;
    return l.includes(".mp4") || l.includes(".webm");
  }
  function score(u) { const m = u.match(/\/(\d+)x(\d+)\//); return m ? parseInt(m[1], 10) * parseInt(m[2], 10) : 100000; }
  function top3(urls) {
    const out = [], seen = new Set();
    [...urls].filter(isMp4).sort((a, b) => score(b) - score(a)).forEach(u => {
      const b = u.split("?")[0]; if (!seen.has(b)) { seen.add(b); out.push(u); }
    });
    return out.length <= 3 ? out : [out[0], out[Math.floor(out.length / 2)], out[out.length - 1]];
  }
  function openSheet(items) {
    const old = document.getElementById("_b40_dl"); if (old) old.remove();
    const m = document.createElement("div"); m.id = "_b40_dl";
    m.style.cssText = "position:fixed;left:50%;bottom:66px;transform:translateX(-50%);z-index:2147483647;width:292px;background:#0C1221;color:#F8FAFC;border:1.5px solid #10B981;border-radius:15px;padding:12px;box-shadow:0 14px 36px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
    m.innerHTML = '<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><b style="color:#10B981;">📥 Clean Media Downloader (Max 3)</b><span id="_b40_dx" style="color:#EF4444;font-weight:900;cursor:pointer;">✕</span></div><div id="_b40_db"></div>';
    document.body.appendChild(m);
    document.getElementById("_b40_dx").onclick = () => m.remove();
    const db = document.getElementById("_b40_db");
    const tiers = ["🔥 HIGH", "⚡ MEDIUM", "🪶 LOW"];
    items.slice(0, 3).forEach((u, i) => {
      const row = document.createElement("div");
      row.style.cssText = "display:flex;gap:5px;margin-bottom:6px;";
      const b1 = document.createElement("button"); b1.textContent = tiers[i] + " ক্লিন নামাও";
      b1.style.cssText = "flex:1;background:#10B981;color:#060B16;border:0;border-radius:8px;padding:7px;font-weight:800;";
      b1.onclick = () => { if (window.B40Bridge) window.B40Bridge.downloadUrl(u); m.remove(); };
      const b2 = document.createElement("button"); b2.textContent = "📋";
      b2.style.cssText = "background:#38BDF8;color:#060B16;border:0;border-radius:8px;padding:7px 11px;font-weight:800;";
      b2.onclick = () => { if (window.B40Bridge) window.B40Bridge.copyText("Media URL", u); m.remove(); };
      row.appendChild(b1); row.appendChild(b2); db.appendChild(row);
    });
  }
  document.addEventListener("contextmenu", e => {
    const t = e.target; if (!t || !window.B40Bridge) return;
    if (t.closest && t.closest('[data-testid="tweetText"],input,textarea,[role="textbox"],p,h1,h2,h3')) return;
    if (window.getSelection && String(window.getSelection()).trim().length > 0) return;
    const isImg = t.tagName === "IMG";
    const vBox = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],video") : null);
    if (!isImg && !vBox) return;
    let items = [];
    if (isImg && t.src && t.src.startsWith("http")) {
      const orig = t.src.includes("pbs.twimg.com") ? t.src.replace(/name=[a-z0-9_]+/i, "name=orig") : t.src;
      items = [orig];
    } else if (vBox) {
      const v = vBox.tagName === "VIDEO" ? vBox : vBox.querySelector("video");
      if (v && isMp4(v.currentSrc || v.src)) items.push(v.currentSrc || v.src);
      const art = t.closest ? t.closest("article") : null;
      if (art) {
        for (const el of [art, ...art.querySelectorAll("div")].slice(0, 35)) {
          for (const k in el) if (k.startsWith("__react")) {
            try { const s = JSON.stringify(el[k]); (s.match(/https?:\/\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(x => items.push(x)); } catch (er) {}
          }
          if (items.length >= 6) break;
        }
      }
      items = top3(items);
    }
    if (!items.length) return;
    e.preventDefault();
    openSheet(items);
  }, true);
  window.__b40Sniff = { openSheet };
})();

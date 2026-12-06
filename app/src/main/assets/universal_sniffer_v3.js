(function() {
  if (window.__b30Sniff) return;

  function isPlayable(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const low = u.toLowerCase();
    if (low.includes(".m4s") || low.includes(".m3u8") || low.includes(".ts") || low.includes(".mpd")
      || low.includes("init.mp4") || low.includes("mp4a") || low.includes("byterange")) return false;
    return low.includes(".mp4") || low.includes(".webm") || low.includes(".mov") || low.includes(".mp3") || low.includes(".m4a");
  }

  async function extractTweetMp4(tid) {
    const out = [];
    if (!tid) return out;
    try {
      const r = await fetch("https://api.fxtwitter.com/status/" + tid);
      if (r.ok) {
        const j = await r.json();
        for (const v of (j?.tweet?.media?.videos || [])) if (isPlayable(v.url) && !out.includes(v.url)) out.push(v.url);
      }
    } catch (e) {}
    if (!out.length) {
      try {
        const r = await fetch("https://api.vxtwitter.com/Twitter/status/" + tid);
        if (r.ok) {
          const j = await r.json();
          for (const m of (j?.media_extended || [])) if (isPlayable(m.url) && !out.includes(m.url)) out.push(m.url);
        }
      } catch (e) {}
    }
    if (!out.length) {
      try {
        const r = await fetch("https://cdn.syndication.twimg.com/tweet-result?id=" + tid + "&lang=en");
        const t = await r.text();
        for (const raw of (t.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || [])) {
          const c = raw.replace(/\\\//g, "/");
          if (isPlayable(c) && !out.includes(c)) out.push(c);
        }
      } catch (e) {}
    }
    return out;
  }

  function scanPageHtml5Media() {
    const found = [];
    const push = (u) => { if (isPlayable(u) && !found.includes(u)) found.push(u); };
    document.querySelectorAll("video, audio, source").forEach(el => {
      push(el.currentSrc || "");
      push(el.src || "");
      const ds = el.getAttribute("data-src") || el.getAttribute("data-video-url") || "";
      push(ds);
    });
    // Also check native sniffed buffer from BrowserActivity
    try {
      if (window.BrsrBridge) {
        JSON.parse(window.BrsrBridge.getSniffedVideos() || "[]").forEach(push);
      }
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
      if ((im.naturalWidth || im.width || 0) >= 120 || (im.src || "").includes("pbs.twimg.com/media")) {
        push(im.currentSrc || im.src);
      }
    });
    return imgs.slice(0, 40);
  }

  // Long-Press Smart Media Grabber (Images + Videos + Tweet Cards on ANY site!)
  document.addEventListener("contextmenu", async (e) => {
    try {
      const t = e.target;
      if (!t || !window.BrsrBridge) return;
      const img = t.tagName === "IMG" ? t : (t.closest ? t.closest("img") : null);
      const vid = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("video") : null);
      const art = t.closest ? t.closest("article") : null;
      let tid = (location.href.match(/status\/(\d{15,22})/) || [])[1] || "";
      if (!tid && art) {
        const lnk = art.querySelector('a[href*="/status/"]');
        if (lnk) tid = ((lnk.getAttribute("href") || "").match(/status\/(\d{15,22})/) || [])[1] || "";
      }
      if (!img && !vid && !tid) return;
      e.preventDefault();

      const old = document.getElementById("_b30_ctx");
      if (old) old.remove();
      const menu = document.createElement("div");
      menu.id = "_b30_ctx";
      menu.style.cssText = "position:fixed;left:50%;bottom:90px;transform:translateX(-50%);z-index:2147483647;width:276px;background:#0A1F17;color:#fff;border:2px solid #00E676;border-radius:14px;padding:10px;box-shadow:0 12px 32px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:12px;";
      menu.innerHTML = `<div style="display:flex;justify-content:space-between;margin-bottom:7px;"><b style="color:#FACC15;">⚡ স্মার্ট মিডিয়া গ্র্যাবার ৩.০</b><span id="_b30_cx" style="color:#F43F5E;font-weight:900;cursor:pointer;padding:0 5px;">✕</span></div><div id="_b30_cb" style="color:#67E8F9;font-size:11px;">🔍 প্লেয়েবল MP4 / HD ছবি বের হচ্ছে...</div>`;
      document.body.appendChild(menu);
      document.getElementById("_b30_cx").onclick = () => menu.remove();

      const body = document.getElementById("_b30_cb");
      const items = [];
      if (img && img.src && img.src.startsWith("http")) {
        const hd = img.src.includes("pbs.twimg.com") ? img.src.replace(/name=[a-z0-9_]+/i, "name=orig") : img.src;
        items.push({ lbl: "🖼️ HD ছবি", url: hd });
      }
      if (vid && isPlayable(vid.currentSrc || vid.src)) {
        items.push({ lbl: "🎬 ডাইরেক্ট MP4", url: vid.currentSrc || vid.src });
      }
      if (tid) {
        (await extractTweetMp4(tid)).forEach((u, i) => items.push({ lbl: "🎬 Tweet MP4 #" + (i + 1), url: u }));
      }
      body.innerHTML = "";
      if (!items.length) {
        body.innerHTML = "<div style='color:#FDA4AF;'>ডাইরেক্ট মিডিয়া পাওয়া যায়নি—ভিডিওটা ১ সেকেন্ড প্লে করে আবার চেষ্টা করো!</div>";
        return;
      }
      items.slice(0, 5).forEach(it => {
        const row = document.createElement("div");
        row.style.cssText = "display:flex;gap:5px;margin-bottom:6px;";
        const bCp = document.createElement("button");
        bCp.textContent = "📋 কপি " + it.lbl;
        bCp.style.cssText = "flex:1;background:#FACC15;color:#000;border:0;border-radius:7px;padding:7px;font-weight:800;font-size:10.5px;";
        bCp.onclick = () => { window.BrsrBridge.copyText(it.lbl, it.url); menu.remove(); };
        const bDl = document.createElement("button");
        bDl.textContent = "📥 নামাও";
        bDl.style.cssText = "background:#00E676;color:#000;border:0;border-radius:7px;padding:7px 10px;font-weight:900;font-size:10.5px;";
        bDl.onclick = () => { window.BrsrBridge.downloadUrl(it.url); menu.remove(); };
        row.appendChild(bCp); row.appendChild(bDl); body.appendChild(row);
      });
    } catch (err) {}
  }, true);

  window.__b30Sniff = { extractTweetMp4, scanPageHtml5Media, scanAllHdImages, isPlayable };
})();

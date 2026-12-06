# ⚡ Anti Brsr 3.0 (Patch v3.1) — Native Android Anti-Detect & X Automation Suite

[![Engine](https://img.shields.io/badge/Engine-Android%20System%20WebView-10B981?style=for-the-badge)]()
[![Core](https://img.shields.io/badge/Core-Native%20Java%2017-38BDF8?style=for-the-badge)]()
[![Patch](https://img.shields.io/badge/Build-v3.1%20Master%20Fix-F59E0B?style=for-the-badge)]()

**Repository:** `https://github.com/rafi4152/Anti-Browser-v3.0`  
**Package ID:** `com.rafi.antibrsr.v30`

---

## 🔥 What's Fixed & Upgraded in v3.1
- **Modern Layered Dark UI (Zero Clutter):** Clean Material-inspired Obsidian-Slate interface (`#0B0F17` / `#161F30` / `#263349`) with a live **GoLogin-style Top Summary Dashboard** (Total, Running, LIVE, DEAD, Token counts), full app title visibility, and crisp contrast across all themes.
- **Zero Cross-Profile Session Leaks (Async Cookie Isolation):** `CookieVaultEngine` now waits for Android's asynchronous `CookieManager.removeAllCookies(...)` callback to complete before importing the active profile's cookies and loading the URL—eliminating accidental login bleed between Profile #1 and Profile #2.
- **Live SPA URL Bar Sync + Wide URL Box:** Full-width, taller URL bar inside `BrowserActivity` hooked into `doUpdateVisitedHistory`, `history.pushState`, `replaceState`, and `popstate` so navigating to any X profile, post, or video immediately updates the address bar.
- **Exact-Video MP4 Grabber (Max 3 Links, Zero Feed Noise):** Intercepts GraphQL tweets mapped strictly by `tweet_id` + pressed `<article>` React Fiber, returning at most **3 highest-resolution working MP4 links** for the exact clicked video with **▶ Play**, **📋 Copy**, and **📥 Download**.
- **Accurate X Live/Dead Checker:** Parses real JSON responses from FxTwitter & VxTwitter to verify `screen_name` and error codes—dead or non-existent accounts are accurately flagged `DEAD` instead of false `LIVE`.
- **Native-Cloaked 12-Vector Stealth (`Function.prototype.toString`):** Masks WebGL GPU Vendor/Renderer, Canvas 2D, AudioBuffer, `navigator.userAgentData`, Timezone, Language, Screen/DPR, Cores, and RAM with native-code `toString()` cloaking and 1-tap `Full Stealth` ↔ `X-Safe` switching.
- **Global All-Profile Auto-Apply Settings Tab:** Replaced the broken free proxy scraper with a clean **Global Settings & VPN/SIM IP Hub**—edit once (Zoom %, Start URL, Stealth, Automation Speed, Dock, Max Open Limit) and auto-apply to ALL profiles in 1 tap without manually selecting.
- **50 Working Scripts (5 Categories × 10 Cards):** Dedicated `📜 50 স্ক্রিপ্ট` button on the bottom bar; `NEXT ID` moved safely to the bottom of the 3-dot menu; bookmarks include `X Ads`, `X Home`, **`👤 Profile`**, `🦆 Duck.ai`, `🔍 PixelScan`, `🛡️ BrowserScan`, and `🌐 Iphey`.

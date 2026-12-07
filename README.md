# 🛡️ Browser 4.0 — X-Shield Pro Multi-Profile Engine

[![Version](https://img.shields.io/badge/Version-4.0%20X--Shield-00E5FF?style=for-the-badge)]()
[![UI](https://img.shields.io/badge/UI-Material%20Design%203%20XML-10B981?style=for-the-badge)]()
[![Slots](https://img.shields.io/badge/Multi--Process-10%20Isolated%20Slots-F59E0B?style=for-the-badge)]()

**Browser 4.0** হলো এক্সক্লুসিভলি **X (Twitter)** ওয়ার্কফ্লোর জন্য তৈরি একটি ক্লিন, ইন্ডাস্ট্রি-গ্রেড Material Design 3 মাল্টি-প্রোফাইল ব্রাউজার—যেখানে কোনো ফালতু আবর্জনা না রেখে শুধু পাওয়ারফুল ও বাগ-ফ্রি কোর ফিচারগুলো রাখা হয়েছে।

---

## 🚀 মূল ফিচারসমূহ (Browser 4.0)

### ১. 🎨 ইন্ডাস্ট্রি-গ্রেড Material Design 3 XML UI + RecyclerView
* ৬০–১২০ FPS স্মুথ স্ক্রলিং, ক্রিস্প SVG ভেক্টর আইকন, সাবটল বাউন্স অ্যানিমেশন এবং **১০০% লাল ব্যান কার্ড** (কোনো X আইডি সাসপেন্ড/লক হলেই পুরো কার্ড লাল হয়ে যাবে)।
* টপ-বারেই ডেডিকেটেড **🗑️ Trash** এবং **☑️ Bulk** কন্ট্রোল।

### ২. 🖥️ Dual Multi-View (১ স্ক্রিনে ২টা প্রোফাইল) + ১০টি আইসোলেটেড স্লট
* ডিফল্টে সিঙ্গেল ফুল-স্ক্রিন ভিউ থাকে; **Control Hub** থেকে ১ ট্যাপে সব প্রোফাইলে **Dual Multi-View** অন করে একই স্ক্রিনে ২টা প্রোফাইল চালানো যায়।
* `BrowserSlot1Activity` – `BrowserSlot10Activity` (`:slot1`..`:slot10` + `singleTask` + আলাদা `taskAffinity`) থাকায় ব্যাকগ্রাউন্ডে ১০টা প্রোফাইল রিফ্রেশ ছাড়াই লাইভ থাকে এবং ১ ক্লিকে ব্যাচ রান করা যায়।

### ৩. 🛡️ Cromite C++ Bridge + 100M+ Self-Validated Real Hardware Matrix
* ফোনে **Cromite Browser / Cromite SystemWebView** ইনস্টল থাকলে সরাসরি Cromite ব্রিজ সাপোর্ট + বিল্ট-ইন হার্ডেন্ড Chromium কোর (`X-Requested-With` হেডার রিমুভড)।
* **100,000,000+ SHA-256 Deterministic Real Android 13–15 + Chrome 134–139** হার্ডওয়্যার সিড + বিল্ট-ইন রিয়েল/ফেক সেলফ-অডিট। ডিফল্টে **Clean Native Mode** চালু থাকে যাতে X-এর Arkose ক্যাপচা বা PixelScan-এ "Masking Detected" না আসে।

### ৪. 🔘 Clamped Global Floating Orb (বাইরে দৌড় মারবে না!)
* স্ক্রিনের চারপাশে হার্ড-লকড স্মুথ ফ্লোটিং বাটন—ট্যাপ করলেই খুলবে:
  * **🔆 Screen Light / Dimmer Slider (`0% – 75%`)**
  * **👻 Button Opacity Slider (`20% – 100%`)**
  * **⚡ X Anti-Bot Custom Runner (`10/30/50/70/100` + কাস্টম + Anti-Link-Click Guard)**
  * **🎬 X Video Card Studio** ও **📥 Clean Media Downloader** (`⚡Browser-4.0-Downloads⚡` + লাইভ নোটিফিকেশন)।

### ৫. 📦 কমপ্লিট বাল্ক ইঞ্জিন (`user:pass:authtoken`) ও 🔥 ৩,১২০+ মোটিভেশন ভল্ট
* **`user:pass:authtoken`** (`:` কোলন ফরম্যাট) বাল্ক ইমপোর্ট + প্রি-লগইন লাইভ/ডেড চেকার + বাল্ক ফোল্ডার ম্যানেজার + CSV এক্সপোর্ট।
* **৩,১২০+ পাওয়ারফুল বাংলা মোটিভেশন:** `✅ পড়েছি` বাটনে চাপ না দেওয়া পর্যন্ত (অথবা ১৫ মিনিট আইডল না হলে) অটো চেঞ্জ হবে না।

---

## 🛠️ MT Manager Modding Paths (`assets/`)
APK ফাইল MT Manager দিয়ে ওপেন করে নিচের ফাইলগুলো সরাসরি এডিট ও সাইন করা যাবে:
* `assets/x_automator_v4.js` — X Anti-Bot কাস্টম রানার
* `assets/x_card_v4.js` — X Video Card Studio
* `assets/x_sniffer_v4.js` — এক্সাক্ট মিডিয়া ডাউনলোডার
* `assets/x_config_v4.json` — ডিফল্ট বুকমার্ক ও কনফিগ
* `assets/motivation_quotes_v4.json` — ৩,১২০+ বাংলা মোটিভেশন ডেটাবেজ

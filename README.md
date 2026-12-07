<div align="center">

# 🛡️ Browser 4.0 Pro (`v1` Patch) — X-Shield Multi-Profile Suite

**ক্লিন • জিরো-ব্লোট • হাই-স্পিড মাল্টি-প্রোফাইল ব্রাউজার ও বাল্ক ম্যানেজমেন্ট স্যুট (এক্সক্লুসিভলি X / Twitter ওয়ার্কফ্লোর জন্য)**

<p>
  <img src="https://img.shields.io/badge/Version-4.0--Pro--v1-00E5FF?style=for-the-badge&logo=android&logoColor=060B16" alt="Version Badge"/>
  <img src="https://img.shields.io/badge/Display-120Hz%20Forced-10B981?style=for-the-badge&logo=speedtest&logoColor=060B16" alt="120Hz Badge"/>
  <img src="https://img.shields.io/badge/Isolated%20Slots-10%20Processes-A855F7?style=for-the-badge&logo=buffer&logoColor=white" alt="Slots Badge"/>
  <img src="https://img.shields.io/badge/Target-X%20(Twitter)%20Workflow-F59E0B?style=for-the-badge&logo=x&logoColor=060B16" alt="X Workflow Badge"/>
</p>

<img src="https://media.giphy.com/media/v1.Y2lkPTc5MGI3NjExaG5kZzB6b3FqZ3R5d3R6b3R6b3R6b3R6b3R6b3R6b3R6b3R6/26tn33aiTi1jkl6H6/giphy.gif" width="100%" alt="Animated Workflow Banner"/>

</div>

---

## 📋 এই আপডেটেড README-তে কী কী আছে

* **সব লেটেস্ট আপডেটের পূর্ণ হিসাব:** `v1 Patch` ও Repo Root Builder পুশের পর যা যা ঠিক করা হয়েছে এবং যুক্ত করা হয়েছে তার সম্পূর্ণ বিবরণ।
* **সাইলেন্ট ব্যাকগ্রাউন্ড স্লট কন্ট্রোল ও বাউন্স রিটার্ন:** কীভাবে লাল `⏹` বাটনে চাপলে কন্ট্রোলার থেকে বের না হয়ে ব্যাকগ্রাউন্ড স্লট কাটে, এবং ৯ নং প্রোফাইল থেকে ফিরলে ঠিক ওই কার্ডে স্ক্রল করে বাউন্স হাইলাইট দেখায়।
* **ডিস্ক-লেভেল Face Captcha Nuclear Wipe ও Multi-Select Cookie Editor:** অন-ডিস্ক `IndexedDB`, `LocalStorage`, `ServiceWorker` ও `GPUCache` ক্লিন করা এবং ভেতরে-বাইরে মাল্টি-সিলেক্ট কপি সুবিধার বিস্তারিত।
* **Circular-Safe Video Card & Boost Sniffer ও X Sign-In Stabilizer:** কোনো এক্সটার্নাল API ছাড়াই ভিডিও/ছবি স্ক্র্যাপ করে `Download/Browser_4.0` ফোল্ডারে সেভ করা এবং X হোমপেজের Sign-In বাটন স্টেবিলাইজ করার নিয়ম।
* **১-লাইনের Termux কমান্ড ও সিকিউরিটি রুল:** সরাসরি চালানোর কমান্ড, GitHub রিপোজিটরির নিচে মেইন `.sh` ফাইল যাচাইয়ের নিয়ম এবং অ্যাকাউন্ট নিরাপত্তার সতর্কতা।

---

## ⚡ `v1 Patch`-এর মূল আপডেটসমূহ

| মডিউল / সমস্যা | `v1 Patch`-এ যা ঠিক ও আপডেট হয়েছে |
| :--- | :--- |
| **⚙️ Clean Global Settings ট্যাব** | মেইন কন্ট্রোলারের `Settings` ট্যাব থেকে ১০টি X সাইটের কার্ড সরিয়ে শুধু আসল গ্লোবাল সেটিংস (Dual Multi-View, Clean Native / 12-Vector Stealth, WebRTC Block, Auto `@Username` Check, Global Zoom/Start URL, 100M+ UA, Cromite Bridge, SIM IP ও Multi-Format Export) রাখা হয়েছে। ১০টি কালারফুল X সাইটের কার্ড দেওয়া হয়েছে **প্রোফাইলের ভেতরে (টপ গ্রিড ও ফ্লোটিং অর্বে)**। |
| **⏹️ Silent Background Slot Stop** | মেইন কন্ট্রোলার থেকে লাল স্টপ বাটনে চাপলে `BroadcastReceiver` (`ACTION_STOP_SLOT`) ও `ActivityManager.AppTask.finishAndRemoveTask()` দিয়ে ব্যাকগ্রাউন্ড স্লট বন্ধ হয়—কন্ট্রোলার অ্যাপ থেকে বের করে দেয় না বা বন্ধ হওয়া স্লট সামনে আনে না। |
| **📍 Exact Scroll Memory + Bounce Highlight** | ৯ নম্বর বা যেকোনো নিচের প্রোফাইল থেকে হোমে ফিরলে সেই প্রোফাইলের ID মনে রেখে সঠিক পজিশনে স্ক্রল করে এবং কার্ডটি বাউন্স করে হাইলাইট হয়। |
| **🔄 GoLogin-Style Pull-to-Refresh** | প্রোফাইল লিস্টে `SwipeRefreshLayout` যুক্ত করা হয়েছে—নিচে টান দিলেই তালিকা রিফ্রেশ হয়। |
| **💣 Deep Disk Face Captcha Wipe** | `1-Click All Del` চাপলে কুকি ও `WebStorage` ছাড়াও সংশ্লিষ্ট স্লটের অন-ডিস্ক `Local Storage`, `IndexedDB`, `Service Worker`, `Session Storage`, `GPUCache`, `Cookies` ও `Cache` ডিলিট হয়ে নতুন Chrome 134–139 ডিভাইস সিড বসে। |
| **🍪 Full-Featured Cookie Editor** | ফ্লোটিং অর্বে `💣 1-Click All Del`-এর ঠিক পাশেই এবং মেইন কন্ট্রোলারের প্রতিটা কার্ডে `🍪 Cookie & Vault` বাটন রয়েছে। `User`, `Pass`, `auth_token`, `ct0`, `Full Cookies` ও `JSON` মাল্টি-সিলেক্ট চেকবক্স দিয়ে একসাথে বা আলাদা কপি ও এডিট করা যায়। |
| **📥 Circular-Safe Media Sniffer** | কোনো এক্সটার্নাল API ছাড়াই Circular-Safe React Fiber Walker + Fetch/XHR Interceptor + Native Network Sniffer দিয়ে Video Card, Boost ভিডিও ও ছবি স্ক্র্যাপ করে **High / Medium / Low** কোয়ালিটিতে প্লে, লিংক কপি ও `/storage/emulated/0/Download/Browser_4.0` ফোল্ডারে সেভ করে। |
| **🎯 X Home Sign-In Stabilizer** | X হোমপেজ লোড হওয়ার সময় Sign-In বাটন উপরে উঠে ছোট হয়ে যাওয়ার লেআউট শিফট ও ওভারলে জাম্প স্থিতিশীল করা হয়েছে। |
| **🚀 120Hz + Auto `@User` + Bulk Hub** | `RefreshRateHelper` ও হার্ডওয়্যার কম্পোজিটিং দিয়ে সর্বোচ্চ রিফ্রেশ রেট, ইমপোর্ট/অ্যাডে অটো `@username` চেক, এবং মাল্টিপল প্রোফাইলে বাল্ক এডিট/মুভ/ওয়াইপ/এক্সপোর্ট যুক্ত করা হয়েছে। |

---

## 🧩 ফ্লোটিং অর্ব (`Floating Orb`) ও প্রোফাইলের ভেতরের কন্ট্রোল

* **শীর্ষ হাইলাইটেড কার্ড (`🎬 X Video Card Post`):** ফ্লোটিং অর্বে ঢুকলেই সবার ওপরে `card://` XRay স্ক্যান, Spintax ক্যাপশন, Auto Card Post এবং Auto Pin কন্ট্রোল পাওয়া যায়।
* **সতর্কতা ও কুকি কন্ট্রোল:** পাশেপাশে `💣 1-Click All Del` এবং `🍪 Cookie Editor` রাখা হয়েছে যাতে দ্রুত ক্লিন-আপ, কুকি/টোকেন কপি ও রিলোড করা যায়।
* **অফলাইন Batch #35 ও Custom JS/Bookmarklets:** অফলাইন Viral Hook, Viral Reply, Offline ID ও `{a|b}` Spin টুল এবং অ্যাড/এডিট/ডিলিটযোগ্য ম্যানুয়াল Bookmarklet রানার (কখনোই অটো-প্লে হয় না) যুক্ত আছে।
* **স্ক্রিন ডিমার ও অর্ব অপাসিটি:** স্লাইডার দিয়ে স্ক্রিন ডিমার এবং ফ্লোটিং বাটনের অপাসিটি নিয়ন্ত্রণ করা যায়।

---

## 🛠️ Termux কমান্ড ও GitHub রিপোজিটরি ভেরিফিকেশন

* **মেইন Builder স্ক্রিপ্ট পুশ কমান্ড (ফোল্ডার ছাড়া রিপোজিটরির নিচে):**
  ```bash
  bash /sdcard/Download/push_root_sh.sh

<div align="center">

# 🛡️ Browser 4.0 Pro (`v2` Patch) — Chameleon 3D & Storm Edition

**ক্লিন • জিরো-ল্যাগ • ৩০-মিনিট অটো-মরফিং ১০টি 3D/Hacker থিম ও ৬টি ফন্ট • তুফান-স্পিড X অটোমেশন ও মিডিয়া স্নিফার**

<p>
  <img src="https://img.shields.io/badge/Version-4.0--Pro--v2-00E5FF?style=for-the-badge&logo=android&logoColor=060B16" alt="Version"/>
  <img src="https://img.shields.io/badge/Auto--Morph-Every%2030%20Min-A855F7?style=for-the-badge&logo=probot&logoColor=white" alt="Morph"/>
  <img src="https://img.shields.io/badge/Automation-Storm%20Speed%200ms-10B981?style=for-the-badge&logo=lightning&logoColor=060B16" alt="Storm"/>
  <img src="https://img.shields.io/badge/Display-120Hz%20Zero--Lag-F59E0B?style=for-the-badge&logo=speedtest&logoColor=060B16" alt="120Hz"/>
</p>

<img src="https://media.giphy.com/media/v1.Y2lkPTc5MGI3NjExaG5kZzB6b3FqZ3R5d3R6b3R6b3R6b3R6b3R6b3R6b3R6b3R6/26tn33aiTi1jkl6H6/giphy.gif" width="100%" alt="Chameleon 3D Workflow"/>

</div>

---

## 🚀 `v2` Patch-এর সম্পূর্ণ আপডেট ও ফিক্সসমূহ

| সমস্যা / ফিচার | `v2` Patch-এ যা ১০০% সমাধান করা হয়েছে |
| :--- | :--- |
| **📥 Scoped Video & Media Sniffer + New Tab Play** | প্রতিটা পোস্টের ভিডিও শুধু সেই নির্দিষ্ট `<article>` ও `tweetId` থেকে স্ক্র্যাপ হয়—অন্য পোস্টের ভিডিও বা ভিডিওর থাম্বনেইল ছবি প্লে হওয়ার বাগ সম্পূর্ণ বন্ধ! **▶ নতুন ট্যাব** চাপলে মেইন পোস্ট রিফ্রেশ না হয়ে আলাদা ট্যাবে ভিডিও প্লে হয়। |
| **🚫 Zero Duplicate Profile Tasks** | `MainActivity`-কে `singleTask` + আলাদা `taskAffinity` এবং ক্রস-প্রসেস অ্যাটমিক JSON স্টোরেজে নেওয়া হয়েছে, ফলে রিসেন্ট অ্যাপসে একই প্রোফাইল লিস্ট দুবার দেখাবে না এবং প্রোফাইল কার্ডও ডুপ্লিকেট হবে না। |
| **🧭 Twitter/X Bottom Bar Restored** | X হোমপেজের নিচের নেভিগেশন বার (`Home`, `Search`, `Notifications`, `Messages`) হাইড করার CSS রুল সরিয়ে দেওয়া হয়েছে—সব বাটন নিচে দেখা যাবে। |
| **📍 Exact Scroll Return (#8/#20) + Top-Right Red Stop (`⏹`)** | ব্রাউজারের একদম উপরে ডানদিকে Grid ও Home-এর পাশেই ছোট লাল **`⏹` Stop** বাটন যোগ হয়েছে। Home বা Red Stop চাপলে সরাসরি #8 বা #20 নম্বর কার্ডে স্ক্রল করে ওয়েভ/বাউন্স হাইলাইট দেখাবে। |
| **⚡ 0ms Instant Tab Switching + +8% Larger Viewport** | ট্যাব সুইচিংয়ে WebView ডিটাচ না করে `VISIBLE/GONE` ব্যবহার করায় ০ মিলিসেকেন্ডে ইনস্ট্যান্ট সুইচ হয়, এবং ডিফল্ট ভিউপোর্ট +8% বড় (93%) করা হয়েছে। |
| **📥 Bulk Import + Instant Live Banned Reset** | বাল্ক এক্সপোর্টের পাশাপাশি **📥 Bulk Import** (`user:pass:token`, `auth_token`, Cookie, JSON ও ফাইল পিকার) যুক্ত হয়েছে। ব্যান হওয়া প্রোফাইলে ডাটা ক্লিয়ার বা নতুন আইডি দিলে লাল ব্যান স্ট্যাটাস রিসেট হয়ে ইনস্ট্যান্ট লাইভ ফলাফল দেখায়। |
| **🔒 Protected Bookmarklets Inside Profile** | প্রোফাইলের ভেতরে কাস্টম বুকমার্কলেট শুধু **১-ট্যাপ রান** হবে—ভেতরে কোনো ডিলিট বা এডিট বাটন নেই যাতে ভুল করে ডিলিট না হয় (নিরাপদ এডিট/ডিলিট শুধু মেইন `Settings -> Bookmarklet Vault`-এ)। |
| **⚡ Storm-Speed Draggable/Minimizable Automation** | ডিফল্টভাবে কোনো বিরতি ছাড়াই **তুফান গতিতে (0–320ms)** Like, Bookmark, Follow, RT, Smart Reply ও Feed Boost চলে। Optional Human Delay (`≤ 2s`) ডিফল্ট OFF রাখা হয়েছে। মেনুটি ড্র্যাগ করা যায়, মিনিমাইজ (`—`) করলে ব্যাজ হয়ে সাইডে ভাসতে থাকে আর কাজ চলতে থাকে, সাথে লাইভ **Opacity স্লাইডার** আছে। |
| **🎭 30-Min Auto-Morphing Chameleon Engine** | ১০টি মডার্ন 3D/Hacker/Light/Dark থিম ও ৬টি ফন্ট প্রতি **৩০ মিনিট পর পর অটোমেটিক র‍্যান্ডমলি বদলে যাবে** (চাইলে `🎲 Morph Now` দিয়ে সাথে সাথেও বদলানো যাবে)। |
| **🕒 Chrome/GoLogin History + Optional DJ Glow & Firebase + Haptics** | ডুপ্লিকেটমুক্ত ভিজিট-কাউন্ট হিস্ট্রি, ঐচ্ছিক DJ কর্নার RGB লাইটিং, ঐচ্ছিক Firebase Cloud Backup/Restore এবং প্রতিটি অ্যাকশনের জন্য আলাদা মাল্টি-প্যাটার্ন ভাইব্রেশন যুক্ত করা হয়েছে। |

---

## 🛠️ Termux রান ও GitHub বিল্ড নির্দেশনা

```bash
unzip -o /sdcard/Download/Browser_4.0_Pro_v2_Patch.zip -d /sdcard/Download/ && bash /sdcard/Download/Browser_4.0_Pro_v2_Patch.sh
```

* স্ক্রিপ্টটি পুরানো ফাইল ক্লিন করে সব আপডেটেড সোর্স কোড, `README.md` এবং রিপোজিটরির নিচে **`🛡️ Browser 4.0 Pro v2 Termux Builder.sh`** পুশ করবে।
* GitHub Actions-এ সবুজ টিক (✅) এলে `Releases` থেকে নতুন **`Browser_4.0.apk`** ডাউনলোড করে ইনস্টল করুন।

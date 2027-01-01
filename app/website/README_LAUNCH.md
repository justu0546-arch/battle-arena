# Battle Arena — ফ্রি ওয়েবসাইট লঞ্চ গাইড (ডোমেইন কেনা ছাড়াই)

যেহেতু এখনো আলাদা কোনো কাস্টম ডোমেইন কেনা নেই (যেমন `battelarena.bd` বা `battlearenabd.xyz` রেজিস্ট্রার ছাড়া কাজ করে না), তাই **সম্পূর্ণ ফ্রি** লিংক `https://battle-arena-gaming-bd.pages.dev` ব্যবহারের জন্য সব কনফিগারেশন সেট করা হয়েছে। *(আগের `battlearenabd.pages.dev` নামটি অন্য একজনের দখলে থাকায় পরিবর্তন করা হয়েছে।)*

## ১. GitHub → Cloudflare Pages (ফ্রি ও অটো-ডিপ্লয়)
GitHub রিপোজিটরির **Settings → Secrets and variables → Actions**-এ নিচের Secret-গুলো যোগ করুন:
- `GOOGLE_SERVICES_JSON` — আপনার Firebase `app/google-services.json` ফাইলের পুরো কনটেন্ট
- `DEBUG_KEYSTORE_BASE64` — Google Sign-In SHA-1 মেলানোর জন্য
- `CLOUDFLARE_ACCOUNT_ID` — Cloudflare ড্যাশবোর্ডের Account ID
- `CLOUDFLARE_API_TOKEN` — permission: **Account → Cloudflare Pages → Edit**
- *(ঐচ্ছিক)* `CLOUDFLARE_PAGES_PROJECT` — ডিফল্ট হিসেবে `battle-arena-gaming-bd` সেট করা আছে।

পুশ করলেই অটোমেটিক প্রোজেক্ট তৈরি হয়ে `https://battle-arena-gaming-bd.pages.dev` ও `https://battle-arena-gaming-bd.pages.dev/battle-arena.apk` লাইভ হয়ে যাবে। *(ফ্রি `_worker.js` প্রক্সির জন্য GitHub রিপোজিটরিটি Public রাখা জরুরি।)*

## ২. GitHub Pages (কোনো Cloudflare ছাড়াই একদম ফ্রি)
Cloudflare Secrets না দিলেও পুশ করার পর রিপোজিটরির **Settings → Pages → Source: GitHub Actions** অন করে রাখলে আপনার ওয়েবসাইট ও APK সরাসরি `https://<username>.github.io/<repo>/` লিংকে লাইভ থাকবে।

## ৩. ভবিষ্যতে `.bd` বা `.xyz` ডোমেইন কিনলে
Cloudflare Registrar, Namecheap বা Porkbun (`.bd` এর জন্য BTCL) থেকে ডোমেইন রেজিস্টার করে Cloudflare Pages বা GitHub Pages-এর **Custom Domain** অপশনে যুক্ত করলেই সেটি চালু হয়ে যাবে।

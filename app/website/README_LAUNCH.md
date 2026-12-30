# Battle Arena Gaming Website — ফ্রি পাবলিশ গাইড

আপনার গেমিং ওয়েবসাইটটি `app/website/index.html`-এ প্রস্তুত আছে। যেকোনো ব্রাউজারে ও Google-এ লাইভ করার একদম ফ্রি উপায়:

## ১. সবচেয়ে সহজ ফ্রি উপায় — Netlify Drop (১ মিনিট)
1. ব্রাউজারে **`https://app.netlify.com/drop`** ওপেন করুন।
2. আপনার কম্পিউটারে থাকা `app/website` ফোল্ডারটি ড্র্যাগ-অ্যান্ড-ড্রপ করুন।
3. সাথে সাথে একটি ফ্রি লাইভ লিংক (`https://your-site.netlify.app`) পাবেন যা Google Chrome/যেকোনো ব্রাউজারে চলবে!

## ২. GitHub Pages দিয়ে ফ্রি হোস্টিং
1. AI Studio-এর **GitHub** বাটনে ক্লিক করে প্রোজেক্টটি আপনার GitHub রিপোতে পুশ করুন।
2. GitHub-এ **Settings → Pages** খুলে Deploy from branch সিলেক্ট করুন।
3. `app/website/index.html` ফাইলটিকে root-এ বা GitHub Actions দিয়ে লাইভ করুন (`https://username.github.io/repo-name`)।

## ৩. `battlearena.xyz` বা `battlerarena-xyz.com` ডোমেইন যুক্ত করা
- ডোমেইন (`battlearena.xyz` বা `battlerarena-xyz.com`) যেকোনো রেজিস্ট্রার (Namecheap / Porkbun / Cloudflare) থেকে কিনে নিন।
- Netlify / Cloudflare Pages / GitHub Pages-এর **Custom Domain** অপশনে ডোমেইনটি বসিয়ে দেখানো DNS রেকর্ড যোগ করলে ফ্রি SSL (`https://`) সহ লাইভ হয়ে যাবে।

## ৪. Google-এ সার্চে আনার উপায় (ফ্রি SEO)
- ওয়েবসাইট লাইভ হওয়ার পর **Google Search Console** (`search.google.com/search-console`)-এ আপনার লিংক সাবমিট করুন।
- `app/website/index.html`-এর `SITE_CONFIG` অংশে আপনার আসল **APK ডাউনলোড লিংক** ও **Telegram সাপোর্ট লিংক** বসাতে ভুলবেন না।

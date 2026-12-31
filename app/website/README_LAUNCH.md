# Battle Arena — ওয়েবসাইট ও কাস্টম ডোমেইন (`battlearenabd.xyz`) সেটআপ গাইড

আপনার ওয়েবসাইট ফাইল (`app/website/index.html`) সম্পূর্ণভাবে GitHub লিংকমুক্ত ও একই ডোমেইন থেকে সরাসরি `battle-arena.apk` ডাউনলোডের জন্য প্রস্তুত।

## ১. GitHub-ছাড়া স্বাধীন ফ্রি হোস্টিং (Cloudflare Pages / Netlify Drop)
ইউজারদের কাছে কোনো GitHub লিংক বা নাম না দেখিয়ে সরাসরি ডাউনলোড দিতে:
1. প্রোজেক্টের তৈরি হওয়া `battle-arena.apk` ফাইলটি `app/website/` ফোল্ডারের ভেতরে `index.html`-এর পাশে রাখুন।
2. **`https://dash.cloudflare.com`** (Workers & Pages → Upload assets) অথবা **`https://app.netlify.com/drop`** ওপেন করুন।
3. `app/website/` ফোল্ডারটি (যেখানে `index.html` ও `battle-arena.apk` একসাথে আছে) ড্র্যাগ-অ্যান্ড-ড্রপ করে দিন।
4. Chrome থেকে সরাসরি ওই ওয়েবসাইট থেকেই APK ডাউনলোড হবে।

## ২. `battlearenabd.xyz` ডোমেইন চালু করার ধাপ
- ডোমেইনটি (`battlearenabd.xyz`) বর্তমানে কেনা/রেজিস্টার করা না থাকলে Cloudflare Registrar, Namecheap বা Porkbun থেকে রেজিস্টার করুন।
- রেজিস্টার করার পর আপনার হোস্টিং (Cloudflare Pages বা Netlify)-এর **Custom Domain** অপশনে `battlearenabd.xyz` যোগ করে DNS রেকর্ড দিন — সাথে সাথে `https://battlearenabd.xyz` এবং সরাসরি `https://battlearenabd.xyz/battle-arena.apk` চালু হয়ে যাবে।

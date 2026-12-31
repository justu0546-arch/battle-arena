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

## ৩. GitHub → Cloudflare অটো-ডিপ্লয় (কোনো কার্ড/R2 ছাড়াই সম্পূর্ণ ফ্রি!)
GitHub রিপোজিটরির **Settings → Secrets and variables → Actions**-এ শুধু নিচের **৩টি Secret** যোগ করুন (R2 বা কার্ড ভেরিফিকেশন লাগবে না):
- `CLOUDFLARE_ACCOUNT_ID` — Cloudflare ড্যাশবোর্ডের Account ID
- `CLOUDFLARE_API_TOKEN` — permission: **Account → Cloudflare Pages → Edit**
- `CLOUDFLARE_PAGES_PROJECT` — Pages প্রোজেক্টের নাম (যেমন: `battlearenabd`)

এরপর প্রতিবার পুশ করলেই ওয়েবসাইট ও ৩২ MB APK (`_worker.js` স্ট্রিমিং প্রক্সির মাধ্যমে আপনার নিজের `.pages.dev` লিংকেই, কোনো GitHub লিংক দেখানো ছাড়া) অটোমেটিক আপডেট হবে। *(নোট: এর জন্য GitHub রিপোজিটরিটি Public রাখা জরুরি।)*

*(ঐচ্ছিক)* ভবিষ্যতে R2 বাকেট চালু করলে `CLOUDFLARE_R2_BUCKET` এবং `CLOUDFLARE_APK_PUBLIC_URL` যোগ করলেই অটোমেটিক R2-তে সুইচ করবে।


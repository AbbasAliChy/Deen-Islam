# Deen Islam — দ্বীন ইসলাম

সম্পূর্ণ ইসলামিক অ্যান্ড্রয়েড অ্যাপ — কুরআন, হাদিস, নামাজের সময়, কিবলা, তাসবিহ, দোয়া ও হিজরি ক্যালেন্ডার একসাথে।

> **"তোমাদের মধ্যে সর্বোত্তম সে, যে কুরআন শেখে ও শেখায়।"** — বুখারী

---

## ✨ ফিচারসমূহ

| ফিচার | বিবরণ |
|---|---|
| 📖 **কুরআন** | ১১৪ সূরা, বাংলা অনুবাদ, তাফসীর, অডিও, পারা/পৃষ্ঠা |
| 📚 **হাদিস** | বুখারী, মুসলিম, রিয়াযুস সালিহীন (বাংলা) |
| 🕌 **নামাজের সময়** | লোকেশন অনুযায়ী নির্ভুল সময় + নোটিফিকেশন |
| 🧭 **কিবলা কম্পাস** | লাইভ কম্পাস দিয়ে কাবার দিক |
| 📿 **তাসবিহ কাউন্টার** | ডিজিটাল জিকর কাউন্টার + হিস্ট্রি |
| 🤲 **দোয়া ও যিকর** | সকাল/সন্ধ্যা, খাওয়া, ঘুমসহ দৈনন্দিন দোয়া |
| 📅 **হিজরি ক্যালেন্ডার** | বাংলা তারিখসহ হিজরি ক্যালেন্ডার |
| 🔖 **বুকমার্ক ও প্রগ্রেস** | Supabase সিঙ্ক — সব ডিভাইসে একই |

## 🏗️ আর্কিটেকচার

```
Deen-Islam/
├── android/          # Kotlin + Jetpack Compose (Native Android)
├── web/              # Vercel ল্যান্ডিং পেজ + Privacy Policy
├── supabase/         # PostgreSQL স্কিমা + মাইগ্রেশন
├── docs/             # আর্কিটেকচার ও রোডম্যাপ
└── .github/workflows # অটো APK বিল্ড
```

- **অ্যাপ:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **ব্যাকএন্ড:** Supabase (PostgreSQL + Auth + RLS) — `ap-southeast-1` (Singapore)
- **হোস্টিং:** Vercel (ল্যান্ডিং পেজ)
- **CI/CD:** GitHub Actions → APK Release

## 🚀 দ্রুত শুরু

### Android অ্যাপ চালানো
```bash
cd android
# Android Studio দিয়ে খুলুন অথবা:
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

### Supabase
- Dashboard: https://supabase.com/dashboard/project/eprpctflkquwapchlsnr
- URL: `https://eprpctflkquwapchlsnr.supabase.co`
- স্কিমা: `supabase/migrations/001_init.sql`

### Vercel (ল্যান্ডিং পেজ)
- `web/` ফোল্ডারটি Vercel-এ ডিপ্লয় করা হয় (Root Directory: `web`)

## 📥 ডাউনলোড

ল্যান্ডিং পেজ থেকে APK ডাউনলোড করুন — [web/index.html](web/index.html) দেখুন।

## 🤝 কন্ট্রিবিউট

Pull Request স্বাগতম। `docs/ROADMAP.md` দেখুন।

## 📄 লাইসেন্স

© 2026 Abbas Ali — সর্বস্বত্ব সংরক্ষিত। ব্যক্তিগত ও শিক্ষামূলক ব্যবহারের জন্য উন্মুক্ত।

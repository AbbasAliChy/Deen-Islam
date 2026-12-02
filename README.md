# Deen Islam — দ্বীন ইসলাম

সম্পূর্ণ ইসলামিক অ্যান্ড্রয়েড অ্যাপ — কুরআন, হাদিস, নামাজের সময়, কিবলা, তাসবিহ, দোয়া ও হিজরি ক্যালেন্ডার একসাথে।

> **"তোমাদের মধ্যে সর্বোত্তম সে, যে কুরআন শেখে ও শেখায়।"** — বুখারী

---

## ✨ ফিচারসমূহ

| ফিচার | বিবরণ |
|---|---|
| 📖 **কুরআন** | ১১৪ সূরা, ৬,২৩৬ আরবি আয়াত, বাংলা ও ইংরেজি অনুবাদ |
| 📚 **হাদিস** | ছয়টি প্রধান সংগ্রহ, ৩৪,২২৯টি সোর্স রেকর্ড; বই বেছে পেজ ধরে পড়া |
| 🕌 **নামাজের সময়** | লোকেশন অনুযায়ী নির্ভুল সময় + নোটিফিকেশন |
| 🧭 **কিবলা কম্পাস** | লাইভ কম্পাস দিয়ে কাবার দিক |
| 📿 **তাসবিহ কাউন্টার** | ডিজিটাল জিকর কাউন্টার + হিস্ট্রি |
| 🤲 **দোয়া ও যিকর** | হিসনুল মুসলিমের ২৭৪টি দোয়া/নোট (সোর্সে থাকা আরবি ও ইংরেজি; বাংলা অনুবাদ নেই) |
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
- **Content sources, attribution and quality notes:** [`docs/CONTENT_SOURCES.md`](docs/CONTENT_SOURCES.md)

### Live content status
- Supabase contains 114 surahs, 6,236 ayahs, 34,229 hadith records across six collections, and 274 dua/notes entries.
- Some source hadith records have blank text/translation fields; source data is preserved as supplied. The dua source has 30 explanatory entries without Arabic and no Bangla translations.
- Some upstream datasets have no explicit data license. Verify reuse permissions before redistribution; do not treat automated data checks as scholarly review.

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

# Deen Islam — দ্বীন ইসলাম

সম্পূর্ণ ইসলামিক অ্যান্ড্রয়েড অ্যাপ — কুরআন, হাদিস, নামাজের সময়, কিবলা, তাসবিহ ও দোয়া একসাথে।

> **"তোমাদের মধ্যে সর্বোত্তম সে, যে কুরআন শেখে ও শেখায়।"** — বুখারী

---

## ✨ ফিচারসমূহ

| ফিচার | অবস্থা | বিবরণ |
|---|---|---|
| 📖 **কুরআন** | ✅ | ১১৪ সূরা, ৬,২৩৬ আরবি আয়াত, বাংলা ও ইংরেজি অনুবাদ |
| 📚 **হাদিস** | ✅ | ছয়টি প্রধান সংগ্রহ, ৩৪,২২৯টি সোর্স রেকর্ড; বই বেছে পেজ ধরে পড়া |
| 🕌 **নামাজের সময়** | ✅ | লোকেশন অনুযায়ী আজকের ওয়াক্ত + হিজরি তারিখ (Aladhan API) |
| 🧭 **কিবলা** | ✅ | কাবার দিকের কোণ (ডিগ্রি) গণনা |
| 📿 **তাসবিহ কাউন্টার** | ✅ | ডিজিটাল জিকর কাউন্টার |
| 🤲 **দোয়া ও যিকির** | ✅ | ৪২১টি দোয়া/যিকর (আরবি + বাংলা অর্থ, উচ্চারণ ও সূত্র), অফলাইনে বান্ডল করা |
| 📅 **হিজরি ক্যালেন্ডার** | 🚧 | শুধু আজকের হিজরি তারিখ দেখায়; পূর্ণ ক্যালেন্ডার স্ক্রিন এখনো নেই |
| 🔔 **নামাজের নোটিফিকেশন** | 🚧 | পরিকল্পিত (WorkManager + exact alarm) |
| 🔖 **বুকমার্ক ও প্রগ্রেস সিঙ্ক** | 🚧 | ডেটাবেজ টেবিল প্রস্তুত, অ্যাপে ফিচার ও auth এখনো নেই |
| 🎧 **কুরআন অডিও / তাফসীর** | 🚧 | লাইসেন্স-যাচাই সাপেক্ষে পরিকল্পিত |

### বর্তমান সীমাবদ্ধতা (সৎ তালিকা)

- অ্যাপে **সাইন-ইন/অ্যাকাউন্ট নেই**; তাই বুকমার্ক বা প্রগ্রেস কোথাও সিঙ্ক হয় না।
- **ডার্ক মোড, অ্যাপ আইকন ও স্প্ল্যাশ** এখনো যোগ করা হয়নি; থিম কোডে আছে কিন্তু সুইচ নেই।
- স্ক্রিন ঘোরালে বা নেভিগেট করলে কিছু state (যেমন তাসবিহ কাউন্ট) রিসেট হয় — `rememberSaveable`/ViewModel এখনো ব্যবহৃত হয় না।
- কিবলা স্ক্রিনে এখন শুধু **কোণ** দেখানো হয়; কম্পাস-তীর ও ডিভাইস-লোকেশন ভিত্তিক লাইভ দিক উন্নয়নাধীন।
- নামাজের সময় এখন **করাচি পদ্ধতি (method=1) ও ডিফল্ট (শাফেঈ) আসর** হিসাবে আসে; হানাফি আসর সেটিংস আসছে।
- হাদিসের কিছু সোর্স রেকর্ডে আরবি/অনুবাদ ফাঁকা; উৎস ডেটা অপরিবর্তিত রাখা হয়েছে, নতুন লেখা বানানো হয়নি।
- কিছু উৎস ডেটাসেটের স্পষ্ট লাইসেন্স নেই — পুনঃবিতরণের আগে যাচাই করুন। বিস্তারিত: [`docs/CONTENT_SOURCES.md`](docs/CONTENT_SOURCES.md)।

## 🏗️ আর্কিটেকচার

```
Deen-Islam/
├── android/          # Kotlin + Jetpack Compose (Native Android)
├── web/              # Vercel ল্যান্ডিং পেজ + Privacy Policy
├── supabase/         # PostgreSQL স্কিমা + মাইগ্রেশন
├── docs/             # আর্কিটেকচার, রোডম্যাপ, কনটেন্ট সূত্র ও কোড রিভিউ
└── .github/workflows # অটো APK বিল্ড
```

- **অ্যাপ:** Kotlin 2.0, Jetpack Compose, Material 3, Navigation Compose (type-safe routes)
- **ব্যাকএন্ড:** Supabase (PostgreSQL + Auth + RLS) — `ap-southeast-1` (Singapore)
- **হোস্টিং:** Vercel (ল্যান্ডিং পেজ)
- **CI/CD:** GitHub Actions → signed release APK (tag-এ GitHub Release)
- **Content sources, attribution and quality notes:** [`docs/CONTENT_SOURCES.md`](docs/CONTENT_SOURCES.md)

### Live content status
- Supabase: ১১৪ সূরা, ৬,২৩৬ আয়াত, ছয়টি সংগ্রহে ৩৪,২২৯টি হাদিস রেকর্ড।
- অ্যাপে দোয়া আসে বান্ডল করা ৪২১-এন্ট্রির ডেটাসেট থেকে (Supabase-এর পুরোনো ২৭৪-এন্ট্রি `duas` টেবিল অ্যাপে ব্যবহৃত হয় না)।
- কিছু সোর্স হাদিসে ফাঁকা টেক্সট/অনুবাদ আছে; উৎস ডেটা যেমন আছে তেমন রাখা হয়েছে।

## 🚀 দ্রুত শুরু

### Android অ্যাপ চালানো
রিপোজিটরিতে Gradle wrapper কমিট করা নেই। **Android Studio** দিয়ে `android/` খুলুন, অথবা লোকাল Gradle ব্যবহার করুন:

```bash
cd android
gradle testDebugUnitTest assembleDebug   # Gradle 8.9 + JDK 17 + Android SDK 35
# APK: app/build/outputs/apk/debug/app-debug.apk
```

স্বেচ্ছায় wrapper তৈরি করতে চাইলে: `gradle wrapper --gradle-version 8.9`।

### Supabase
- Dashboard: https://supabase.com/dashboard/project/eprpctflkquwapchlsnr
- URL: `https://eprpctflkquwapchlsnr.supabase.co`
- স্কিমা: `supabase/migrations/` (001–007)

> ⚠️ ফ্রি প্ল্যানে দীর্ঘদিন ব্যবহার না হলে Supabase প্রোজেক্ট **পজ (INACTIVE)** হয়ে যায়। তখন অ্যাপের কুরআন/হাদিস স্ক্রিন ফাঁকা দেখাবে — ড্যাশবোর্ড থেকে **Restore** করুন।

### Vercel (ল্যান্ডিং পেজ)
- `web/` ফোল্ডারটি Vercel-এ ডিপ্লয় করা হয় (Root Directory: `web`)

## 📦 রিলিজ বিল্ড (signed APK)

`android/keystore.properties` (কখনো কমিট করবেন না) থাকলে release build স্বয়ংক্রিয়ভাবে সেই কী দিয়ে সাইন হয়; না থাকলে ডিবাগ কী দিয়ে সাইন হয়ে রিভিউ বিল্ড তৈরি হয়।

```properties
storeFile=release.keystore
storePassword=…
keyAlias=…
keyPassword=…
```

CI-তে সাইন করতে রিপোজিটরি Actions secret যোগ করুন: `ANDROID_KEYSTORE_BASE64` (keystore ফাইলের base64), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`।

## 📥 ডাউনলোড

ল্যান্ডিং পেজ থেকে APK ডাউনলোড করুন — [web/index.html](web/index.html) দেখুন। Play Store-এ প্রকাশের আগে signed **AAB** তৈরি করা লাগবে (রোডম্যাপ দেখুন)।

## 🤝 কন্ট্রিবিউট

Pull Request স্বাগতম। `docs/ROADMAP.md` ও `docs/CODE_REVIEW.md` দেখুন।

## 📄 লাইসেন্স

© 2026 Abbas Ali — অ্যাপের কোড সর্বস্বত্ব সংরক্ষিত; ব্যক্তিগত ও শিক্ষামূলক ব্যবহারের জন্য উন্মুক্ত। বান্ডল করা কনটেন্টের নিজস্ব উৎস/লাইসেন্স প্রযোজ্য — [`docs/CONTENT_SOURCES.md`](docs/CONTENT_SOURCES.md)।

# Deen Islam — Android App

Kotlin + Jetpack Compose native Android app.

## Requirements
- Android Studio (Ladybug or newer) **or** local Gradle 8.9
- JDK 17
- Android SDK 35 (`compileSdk`/`targetSdk` = 35, `minSdk` = 26)

## Build
রিপোজিটরিতে Gradle wrapper jar/script রাখা হয়নি; CI নিজেই Gradle 8.9 সেটআপ করে। লোকাল বিল্ড:

```bash
cd android
gradle testDebugUnitTest assembleDebug
# APK → app/build/outputs/apk/debug/app-debug.apk
```

wrapper চাইলে একবার তৈরি করে কমিট করুন (তারপর `./gradlew` কাজ করবে):

```bash
cd android
gradle wrapper --gradle-version 8.9
```

Release build (R8 + resource shrinking):

```bash
gradle assembleRelease
# signed: app/build/outputs/apk/release/app-release.apk
# unsigned fallback: app/build/outputs/apk/release/app-release-unsigned.apk
```

## Release signing

`android/keystore.properties` (git-ignored) থাকলে release build সেই কী দিয়ে সাইন হয়:

```properties
storeFile=release.keystore
storePassword=…
keyAlias=…
keyPassword=…
```

CI-তে সাইনিং: repository secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`। সিক্রেট না থাকলে release build ডিবাগ কী দিয়ে সাইন হয় (শুধু রিভিউ/টেস্টের জন্য, Play-তে দেওয়ার মতো নয়)।

`versionCode` CI-তে `DEEN_VERSION_CODE` (workflow run number) থেকে আসে; লোকাল বিল্ডে ডিফল্ট `1`। `versionName` চাইলে `DEEN_VERSION_NAME` দিয়ে বদলানো যায়।

## Supabase Config
`app/build.gradle.kts`-এ `SUPABASE_URL` ও `SUPABASE_ANON_KEY` BuildConfig-এ দেওয়া আছে (anon key client-এ safe)। সার্ভিস-রোল কী কখনো অ্যাপে নয়।

## Product quality and tests
See [`docs/ANDROID_PRODUCT_PLAN.md`](../docs/ANDROID_PRODUCT_PLAN.md) for the Bengali-first roadmap and content/release checks. Dua & Dhikr reads the bundled Bengali-only `app/src/main/assets/duas_bn.json`, so its list works offline and does not request English fields from Supabase. Regenerate/validate the asset from the pinned upstream dataset with `python3 scripts/build_dua_asset.py` and `python3 scripts/validate_dua_asset.py`.

Android CI validates the content asset, runs unit tests (navigation routes, dua decoding, hadith numbering) and builds both debug and release APKs.

## Screens
- `HomeScreen` — ফিচার গ্রিড
- `QuranScreen` — Supabase থেকে সূরা/আয়াত
- `HadithScreen` — হাদিস বই + পেজ ধরে হাদিস (printed number সহ)
- `PrayerTimesScreen` — Aladhan API + লোকেশন
- `QiblaScreen` — Rotation Vector কম্পাস (লাইভ তীর উন্নয়নাধীন)
- `TasbihScreen` — জিকর কাউন্টার
- `DuasScreen` — দোয়া তালিকা (অফলাইন)
- `SettingsScreen` — আরও ফিচার

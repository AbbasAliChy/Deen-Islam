# Deen Islam — Android App

Kotlin + Jetpack Compose native Android app.

## Requirements
- Android Studio Hedgehog+ (or newer)
- JDK 17
- Android SDK 34

## Build
GitHub Actions-এর Android workflow Gradle 8.7 সেটআপ করে APK তৈরি করে। লোকাল build-এর জন্য Android Studio/SDK সহ Gradle 8.7 ইনস্টল করে wrapper তৈরি করুন:
```bash
cd android
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
# APK → app/build/outputs/apk/debug/app-debug.apk
```

> রিপোজিটরিতে Gradle wrapper jar/script রাখা হয়নি; CI সরাসরি Gradle 8.7 ব্যবহার করে।

## Supabase Config
`app/build.gradle.kts`-এ `SUPABASE_URL` ও `SUPABASE_ANON_KEY` BuildConfig-এ দেওয়া আছে (anon key client-এ safe)।

## Product quality and tests
See [`docs/ANDROID_PRODUCT_PLAN.md`](../docs/ANDROID_PRODUCT_PLAN.md) for the researched Bengali-first feature roadmap and content/release checks. Android CI runs navigation-route and dua-payload serialization unit tests before packaging the APK.

## Screens
- `HomeScreen` — ফিচার গ্রিড
- `QuranScreen` — Supabase থেকে সূরা/আয়াত
- `HadithScreen` — হাদিস বই + হাদিস
- `PrayerTimesScreen` — Aladhan API + লোকেশন
- `QiblaScreen` — Rotation Vector কম্পাস
- `TasbihScreen` — জিকর কাউন্টার
- `DuasScreen` — দোয়া তালিকা
- `SettingsScreen` — আরও ফিচার

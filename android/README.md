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
See [`docs/ANDROID_PRODUCT_PLAN.md`](../docs/ANDROID_PRODUCT_PLAN.md) for the Bengali-first roadmap and content/release checks. Dua & Dhikr reads the bundled Bengali-only `app/src/main/assets/duas_bn.json`, so its list works offline and does not request English fields from Supabase. Regenerate/validate the asset from the pinned upstream dataset with `python3 scripts/build_dua_asset.py` and `python3 scripts/validate_dua_asset.py`. Android CI validates the content asset and runs navigation/data serialization unit tests before packaging the APK.

## Screens
- `HomeScreen` — ফিচার গ্রিড
- `QuranScreen` — Supabase থেকে সূরা/আয়াত
- `HadithScreen` — হাদিস বই + হাদিস
- `PrayerTimesScreen` — Aladhan API + লোকেশন
- `QiblaScreen` — Rotation Vector কম্পাস
- `TasbihScreen` — জিকর কাউন্টার
- `DuasScreen` — দোয়া তালিকা
- `SettingsScreen` — আরও ফিচার

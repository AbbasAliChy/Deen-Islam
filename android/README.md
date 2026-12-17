# Deen Islam — Android App

Kotlin + Jetpack Compose native Android app. Fully offline content; the only network call is the optional prayer-times request to the free Aladhan API.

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

## Offline assets
`app/src/main/assets/` contains:
- `quran_bn.json` — 114 surahs, 6,236 ayahs (Arabic + Bangla)
- `duas_bn.json` — 421 Bengali-first duas
- `namaz_shiksha.json` — Namaz Shiksha guide
- `islamic_basics.json` — Islamic basics guide

Validate them with:
```bash
python3 scripts/validate_dua_asset.py
python3 scripts/validate_content_assets.py
```

## Screens
- `HomeScreen` — ফিচার গ্রিড
- `QuranScreen` — অফলাইন সূরা ও আয়াত
- `NamazShikshaScreen` — নামাজ শিক্ষা
- `IslamicBasicsScreen` — ইসলামিক মৌলিক শিক্ষা
- `PrayerTimesScreen` — Aladhan API + লোকেশন + সংরক্ষিত সময়
- `QiblaScreen` — লোকেশন ও Rotation Vector কম্পাস
- `TasbihScreen` — জিকর কাউন্টার
- `DuasScreen` — অফলাইন দোয়া তালিকা
- `SettingsScreen` — আরও ফিচার

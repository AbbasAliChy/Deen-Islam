# Deen Islam — Android App

Kotlin + Jetpack Compose native Android app.

## Requirements
- Android Studio Hedgehog+ (or newer)
- JDK 17
- Android SDK 34

## Build
```bash
cd android
./gradlew assembleDebug
# APK → app/build/outputs/apk/debug/app-debug.apk
```

> **Note:** Gradle Wrapper (`gradlew` + `gradle/wrapper/`) Android Studio-তে প্রথমবার খুললে auto-generate হবে। অথবা Android Studio → Tools → SDK Manager থেকে Gradle ইনস্টল করুন।

## Supabase Config
`app/build.gradle.kts`-এ `SUPABASE_URL` ও `SUPABASE_ANON_KEY` BuildConfig-এ দেওয়া আছে (anon key client-এ safe)।

## Screens
- `HomeScreen` — ফিচার গ্রিড
- `QuranScreen` — Supabase থেকে সূরা/আয়াত
- `HadithScreen` — হাদিস বই + হাদিস
- `PrayerTimesScreen` — Aladhan API + লোকেশন
- `QiblaScreen` — Rotation Vector কম্পাস
- `TasbihScreen` — জিকর কাউন্টার
- `DuasScreen` — দোয়া তালিকা
- `SettingsScreen` — আরও ফিচার

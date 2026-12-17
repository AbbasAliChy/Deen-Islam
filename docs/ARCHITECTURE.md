# Deen Islam — Architecture

## Overview

Deen Islam is an offline-first Android app. All religious content is bundled inside the APK.
There is no backend, no account, no login, no cloud sync, and no analytics.

```
┌──────────────────────────────┐
│  Android App                 │
│  Kotlin + Jetpack Compose    │
│                              │
│  assets/quran_bn.json        │  114 surahs, 6,236 ayahs (Arabic + Bangla)
│  assets/duas_bn.json         │  421 duas (Bengali-first)
│  assets/namaz_shiksha.json   │  Namaz Shiksha guides
│  assets/islamic_basics.json  │  Islamic basics guides
│  shared preferences          │  Last cached prayer times
└──────────────┬───────────────┘
               │ optional HTTPS (prayer times only)
               ▼
      Aladhan API (free, no key)
```

## Android

- **Language:** Kotlin, **UI:** Jetpack Compose + Material 3
- **Min SDK:** 26 (Android 8.0), **Target:** 34 (Android 14)
- **Navigation:** Navigation Compose (type-safe routes)
- **Data:** Bundled JSON assets read with kotlinx.serialization; SharedPreferences for the daily prayer-time cache
- **Prayer times:** Aladhan API (Method 1, Karachi) with a same-day local cache; the cached times are shown when offline
- **Qibla:** Rotation Vector sensor + great-circle bearing to the Kaaba (21.4225°N, 39.8262°E), using the device location when permission is given
- **Permissions:** Internet (prayer times only) and location (prayer times and Qibla)

## Screens

- Home, Quran, Namaz Shiksha, Islamic Basics, Prayer Times, Qibla, Tasbih, Duas, Settings.

## CI/CD

- `.github/workflows/android.yml` validates the bundled content assets and runs unit tests and debug APK builds on push/PR.
- On tags (`v*`), the workflow uploads the debug APK to a GitHub Release. A signed release build is still a future task.

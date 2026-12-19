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
│  shared preferences          │  Prayer cache, location, theme, method, bookmarks, tasbih
└──────────────┬───────────────┘
               │ optional HTTPS (prayer times only)
               ▼
      Aladhan API (free, no key)
```

## Android

- **Language:** Kotlin, **UI:** Jetpack Compose + Material 3
- **Min SDK:** 26 (Android 8.0), **Target:** 34 (Android 14)
- **Navigation:** Navigation Compose (type-safe routes)
- **Data:** Bundled JSON assets read with kotlinx.serialization; `AppPreferences` stores local-only settings (theme, prayer method, saved location, Quran last-read and bookmarks, dua favorites, tasbih state, font scale) in SharedPreferences
- **Prayer times:** Aladhan API with a selectable calculation method (Karachi default) and a same-day local cache; cached times are shown when offline. Default location is Chattogram until the user sets their own
- **Prayer logic:** Pure Kotlin helpers in `data/PrayerLogic.kt` (time parsing, Bengali clock labels, next-prayer wrap-around, countdown, Hijri formatting) covered by unit tests
- **Qibla:** Rotation Vector sensor (fallback: accelerometer + magnetometer) with a smoothed heading + great-circle bearing to the Kaaba (21.4225°N, 39.8262°E), using the saved device location
- **Permissions:** Internet (prayer times only) and location (prayer times and Qibla). Location permission is requested from an in-screen button, never on launch
- **Theme:** Light and dark color schemes; user selects system, light or dark from Settings

## Screens

- Home, Quran, Namaz Shiksha, Islamic Basics, Prayer Times, Qibla, Tasbih, Duas, Settings.

## CI/CD

- `.github/workflows/android.yml` validates the bundled content assets and runs unit tests, lint, debug build and release (R8) build on push/PR.
- On tags (`v*`), the workflow uploads the debug APK to a GitHub Release. A signed release APK can be built locally with the `DEEN_RELEASE_*` environment variables (see README).

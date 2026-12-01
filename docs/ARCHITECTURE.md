# Deen Islam — Architecture

## Overview

```
┌─────────────────┐     HTTPS      ┌──────────────────┐
│  Android App    │ ─────────────► │  Supabase        │
│  Kotlin/Compose │                │  PostgreSQL      │
│  (android/)     │                │  Auth + RLS      │
└────────┬────────┘                │  ap-southeast-1  │
         │                         └──────────────────┘
         │ Aladhan API (prayer times, free)
         ▼
┌─────────────────┐     ┌──────────────────┐
│  Vercel Web     │     │  GitHub Actions  │
│  Landing page   │     │  APK Build +     │
│  (web/)         │     │  Release         │
└─────────────────┘     └──────────────────┘
```

## Supabase

- **Project ref:** `eprpctflkquwapchlsnr`
- **URL:** `https://eprpctflkquwapchlsnr.supabase.co`
- **Region:** `ap-southeast-1` (Singapore) — বাংলাদেশের সবচেয়ে কাছের রিজিয়ন
- **Tables (11):** `profiles`, `surahs`, `ayahs`, `hadith_books`, `hadiths`, `duas`, `bookmarks`, `user_progress`, `tasbih_sessions`, `app_config`, `announcements`
- **Security:** RLS enabled everywhere. Content tables = public read; user tables = `auth.uid() = user_id`.
- **Keys:** App uses only the ANON/publishable key (safe for client). `service_role` key NEVER ships in the app.

## Android

- **Language:** Kotlin 2.0, **UI:** Jetpack Compose + Material 3
- **Min SDK:** 26 (Android 8.0), **Target:** 34 (Android 14)
- **Navigation:** Navigation Compose (type-safe routes)
- **Data:** Supabase-KT (Postgrest/Auth/Realtime) + Ktor + kotlinx.serialization
- **Prayer times:** Aladhan API (Method 1, Karachi — BD-তে প্রচলিত)
- **Qibla:** Rotation Vector sensor + great-circle bearing to Kaaba (21.4225°N, 39.8262°E)

## Web (Vercel)

- Static site in `web/` — Root Directory = `web`
- Pages: `index.html` (landing + APK download), `privacy.html`
- Security headers via `vercel.json`

## CI/CD

- `.github/workflows/android.yml` — push/PR-এ Debug APK build, tag-এ (`v*`) GitHub Release

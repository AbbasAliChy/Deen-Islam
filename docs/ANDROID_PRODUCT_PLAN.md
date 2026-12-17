# Android product plan — quality and release criteria

## Product direction

Build a calm, fast, Bengali-first offline daily companion. The app should open directly to a useful home screen, keep Quran reading uncluttered, cite its content, work without internet, and run reliably on entry-level Android phones such as the OPPO A16. Do not add advertising, unverified religious text, or AI-generated religious rulings.

## Current feature set

- **Offline content:** Quran (Arabic + Bangla), 421 duas, Namaz Shiksha and Islamic basics are bundled in `app/src/main/assets/`.
- **Prayer times:** Optional network call to the free Aladhan API; same-day results are cached in SharedPreferences and shown when offline.
- **Qibla:** Device location for the bearing; rotation-vector compass with a rotating arrow. Show a clear message when the device has no compass sensor.
- **Tasbih:** Dhikr counter with selectable dhikr and reset.
- **No backend:** No Supabase, no Vercel pages, no login, no cloud sync, no analytics. The only network call is the prayer-time request.

## Quality expectations

- Bengali-first typography, Arabic right-to-left layout, readable font sizes, dynamic text scaling, accessible contrast and screen-reader labels.
- Graceful offline/network handling: friendly Bengali error messages, retry actions, no raw exception messages shown to users.
- Do not show or bundle English translations in the Bengali dua screen.
- Label missing meanings, transliterations and references instead of filling them in.

## Release gates

1. Android unit/build checks pass and navigation/data serializers are covered by tests.
2. Content validation scripts pass: `scripts/validate_dua_asset.py` and `scripts/validate_content_assets.py`.
3. Install and manually test on an Android 11-class device plus a newer Android version; include low-memory testing where available.
4. Test airplane mode, denied location permission, screen scaling, Arabic rendering and process recreation.
5. Have a qualified reviewer verify displayed religious text, translations and references; document reuse terms before public redistribution.
6. The app makes no network request except the optional prayer-time request to Aladhan. Keep it that way unless the user explicitly adds a feature.

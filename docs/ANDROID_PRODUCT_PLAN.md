# Android product plan — research and release criteria

## Product direction

Build a calm, fast, Bengali-first daily companion. The app should open directly to a useful home screen, keep Quran reading uncluttered, cite its content, and work reliably on entry-level Android phones such as the OPPO A16. Do not add advertising, unverified religious text, or AI-generated religious rulings.

## What comparable apps establish as a practical baseline

- Quran for Android lists search, bookmarks/tags/sharing, multiple reciters, verse highlighting, repeat controls, night mode, and translations/tafsir as core reader tools ([Google Play listing](https://play.google.com/store/apps/details?id=com.quran.labs.androidquran&hl=en_CA), [official project site](https://android.quran.com/)).
- Muslim Pro's listing combines location-based prayer times and adhan, Quran/audio, Qibla, Tasbih, and Hijri calendar tools in one daily-use app ([App Store listing](https://apps.apple.com/ae/app/muslim-pro-quran-azkar/id388389451)).

This is a feature benchmark, not a reason to copy another app's design, wording, data, or licensed assets.

## Recommended feature set

### P0 — make the existing core dependable
- Quran: browse by surah, readable Arabic/Bangla/English, precise verse numbers, search, bookmark and restore last reading position.
- Prayer: show today's times for a selected city/location; explain calculation method and Asr setting; handle denied location permission with a manual city/default location.
- Dua & dhikr: Bengali-first UI; do not show English translations. Search across Bengali labels, Arabic, transliteration and references; browse by category; show loading, empty, offline/error and retry states; preserve citations; offer bookmarks and local/offline access.
- Hadith: browse by collection, original numbering, narrator and grade; keep source citation visible; paginate without losing the selected collection.
- Qibla: use device sensor/location correctly, show calibration guidance and a bearing indicator; never imply compass accuracy when sensors are unavailable.
- Tasbih: save the selected dhikr, current count and total across app restarts; add optional haptic feedback and configurable targets.
- Quality: Bengali-first typography, Arabic font sizing and RTL layout, dynamic text scaling, screen-reader labels, accessible contrast, graceful low-memory/network handling, and no blocking backend initialization at app launch.

### P1 — after core reliability
- Quran and dua offline cache/downloads; user-created bookmarks/notes and last-read position.
- Prayer reminders with per-prayer controls, quiet hours and explicit notification permission; persist calculated times so the display remains useful offline.
- Quran audio only from an authorized provider, with reciter selection, verse highlighting, repeat range and download controls.
- Search by Quran translation and hadith text; highlight matches and keep references attached to each result.
- Hijri calendar with a clearly stated calculation/source and a manual correction option for local moon-sighting differences.
- Optional reading goals and progress stored locally by default; cloud sync only after an explicit sign-in/consent flow.

### P2 — only with verified content and release readiness
- Tafsir, word-by-word glosses, additional translations, 99 Names and learning material only when the exact edition, rights, attribution and qualified review are documented.
- App icon, splash/branding, signed release bundle, privacy policy, accessibility/device test matrix, crash diagnostics with consent, and Play internal testing.

## Content currently confirmed in Supabase

- Quran: 114 surahs and 6,236 ayahs.
- Hadith: 34,229 records in six collections; some records have missing translations, and Riyad as-Salihin is only an empty stub.
- Duas: 274 entries in 16 categories; 244 have Arabic, 30 are explanatory notes without Arabic, all 274 have English text and a reference, and none have Bangla translation or transliteration. The app must not invent missing text. The Bengali-first UI shows Arabic where present and source references, hides the English text, and reports the Bangla/transliteration gap honestly until an authorized, reviewed Bengali edition is available.

## Bengali dua translation sourcing

A web search found commercial Bengali editions of Hisnul Muslim attributed to translators/publishers including [Abdur Rahman Mojumdar / Sobujpatra Publications (ISBN 978-984-8927-08-3)](https://www.kitabghor.com/products/details/a4922c92a22411ec84496ec427268214/hisnul-muslim-zikr-doa-cikicsa.html) and [Muhammad Masum Billah / Mina Book House (ISBN 978-9848991074)](https://eboighar.com/bn/booksdetails/15153). These listings identify possible rights holders, **not** permission to reproduce their translations digitally. Do not scrape uploaded PDFs or copy book text. Request written digital-app redistribution permission from the relevant publisher/rights holder, confirm the translation maps to the same dua numbering and references, and arrange qualified Bengali review. Until that is granted, hide English translation text as requested and show Arabic/source citations plus a clear Bengali-translation-unavailable notice.

## Release gates

1. Android unit/build checks pass and navigation/data serializers are covered by tests.
2. Install and manually test on an Android 11-class device plus one newer Android version; include OPPO A16/low-memory testing where available.
3. Test airplane mode, slow network, denied location/notification permission, screen scaling, Arabic rendering, and process recreation.
4. Verify every displayed religious text, grade, translation and source reference; document reuse terms before public redistribution.
5. Never place Supabase service-role keys or private credentials in the APK. Keep public read policies least-privilege and log no user content or location without consent.

# Deen Islam — Roadmap

## ✅ Done — Offline Edition
- [x] Full Quran (114 surahs, 6,236 ayahs) bundled offline with Bangla translation
- [x] 421 Bengali-first duas bundled offline
- [x] Namaz Shiksha added offline: wudu, ghusl, tayammum, prayer steps, rakats, duas
- [x] Islamic basics added offline: pillars, five kalimas, purity, fasting, zakat, hajj, qurbani, Hijri months, brief Seerah
- [x] Prayer times via free Aladhan API with same-day local cache
- [x] Qibla compass uses device location and rotates the arrow
- [x] Removed Supabase backend, Vercel web pages, login/sync code and hadith data
- [x] Content validation scripts and CI asset checks

## ✅ Production polish
- [x] Tasbih persistence across app restarts, target selection (33/99/100) and haptic feedback
- [x] Quran search across Bangla translation, last-read position and bookmarks (stored locally)
- [x] Dark mode setting (system/light/dark), font-size setting and app icon with splash screen
- [x] Prayer calculation method setting, shared saved location, live next-prayer countdown with wrap to next day
- [x] Qibla compass smoothing, sensor fallback (accelerometer + magnetometer) and low-accuracy hint
- [x] Dua favorites, share for ayahs and duas, selectable text, placeholder cleanup for missing values
- [x] Unit tests for prayer logic, Qibla angle and data serializers; lint and release build checks in CI
- [x] Release build config with R8, resource shrinking and optional env-based signing

## 🔜 Next
- [ ] Prayer notifications (WorkManager + notification permission)
- [ ] Offline prayer-time calculation when the device has never been online
- [ ] Hijri calendar screen and local moon-sighting adjustment
- [ ] Scholar review of bundled duas and guide content
- [ ] Signed release build, Play Store listing and device testing on Android 11 and newer

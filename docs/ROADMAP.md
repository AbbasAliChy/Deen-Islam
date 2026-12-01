# Deen Islam — Roadmap

## ✅ Phase 1 — Foundation (Done — 2026-12-01)
- [x] GitHub repo + branch strategy
- [x] Supabase project `eprpctflkquwapchlsnr` + 11 tables + RLS + seed (ফাতিহা, বুখারী/মুসলিম বই, ৪ দোয়া)
- [x] Android scaffold (Compose, 8 screens, Supabase + Prayer API wiring)
- [x] Vercel landing page (`web/`)
- [x] GitHub Actions APK build

## ✅ Phase 2 — Full Content Import (Data Loaded; Source Review Caveats)
- [x] Import 114 surahs and 6,236 Arabic ayahs with Bangla + English translations
- [x] Import six hadith collections (34,229 source records) with Arabic/Bangla/English fields, narrator, grades and original numbering
- [x] Import 274 Hisnul Muslim dua/note entries and remove the four placeholder seed rows
- [x] Verify collection and row counts against source manifests
- [x] Add paginated hadith collection browsing and complete Quran/dua text display in Android UI
- [ ] Select and license-check a Bengali tafsir source before importing tafsir
- [ ] Add Quran audio URLs (everyayah / Islamic Network CDN)
- [ ] Review data reuse terms and have qualified reviewers audit translations/content before public release

## 🔜 Phase 3 — Polish
- [ ] Offline cache (Room DB) + download surah
- [ ] Prayer notification (WorkManager + exact alarm)
- [ ] Hijri calendar screen (Aladhan API)
- [ ] Auth (Google sign-in) + profile sync
- [ ] Search (full-text on ayahs/hadiths)
- [ ] Dark mode + font size settings
- [ ] App icon + splash + Play Store listing

## 🔜 Phase 4 — Release
- [ ] Signed AAB + Play Store internal test
- [ ] Vercel custom domain (e.g. deen-islam.vercel.app)
- [ ] Crashlytics + analytics (privacy-friendly)

## Phase 2 operational notes
- Run `.github/workflows/import-content.yml` manually from the repository's default branch.
- Required repository Actions secret: `SUPABASE_SERVICE_ROLE_KEY` (never put this in the Android app or Git).
- The workflow validates source files before making any database writes. It supports Quran, hadith, duas, surahs, or all.
- See [`CONTENT_SOURCES.md`](CONTENT_SOURCES.md) for dataset sources, attribution and license caveats, and [`PHASE2_STATUS.md`](PHASE2_STATUS.md) for the current import blocker.

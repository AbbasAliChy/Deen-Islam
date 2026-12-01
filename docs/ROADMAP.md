# Deen Islam — Roadmap

## ✅ Phase 1 — Foundation (Done — 2026-12-01)
- [x] GitHub repo + branch strategy
- [x] Supabase project `eprpctflkquwapchlsnr` + 11 tables + RLS + seed (ফাতিহা, বুখারী/মুসলিম বই, ৪ দোয়া)
- [x] Android scaffold (Compose, 8 screens, Supabase + Prayer API wiring)
- [x] Vercel landing page (`web/`)
- [x] GitHub Actions APK build

## 🟡 Phase 2 — Content Import (Importer Ready; Live Import Pending)
- [x] Source discovery and validation: 114 surahs / 6,236 ayahs; six hadith collections / 34,229 records; 274 Hisnul Muslim dua/notes entries
- [x] Idempotent batch importer, dry-run validation and manual GitHub Actions workflow
- [x] Live Supabase schema extended with translation fields and stable source IDs
- [ ] Run importer after adding `SUPABASE_SERVICE_ROLE_KEY` as a GitHub Actions repository secret
- [ ] Verify public read counts after the GitHub Actions run
- [ ] Select and license-check a Bengali tafsir source before importing tafsir
- [ ] Add audio URLs (everyayah / Islamic Network CDN)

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

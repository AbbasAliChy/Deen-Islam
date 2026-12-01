# Deen Islam — Roadmap

## ✅ Phase 1 — Foundation (Done — 2026-12-01)
- [x] GitHub repo + branch strategy
- [x] Supabase project `eprpctflkquwapchlsnr` + 11 tables + RLS + seed (ফাতিহা, বুখারী/মুসলিম বই, ৪ দোয়া)
- [x] Android scaffold (Compose, 8 screens, Supabase + Prayer API wiring)
- [x] Vercel landing page (`web/`)
- [x] GitHub Actions APK build

## 🔜 Phase 2 — Content Import (Next)
- [ ] Full Quran import (6236 ayahs, বাংলা অনুবাদ + তাফসীর) — script via Supabase `service_role`
- [ ] Hadith import (Bukhari/Muslim full text)
- [ ] 200+ duas import (Hisnul Muslim)
- [ ] Audio URLs (everyayah / Islamic Network CDN)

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

## Content Import Script (Phase 2)
```bash
# Supabase dashboard → SQL Editor, অথবা service_role দিয়ে:
# 1. Quran.com API / Tanzil থেকে JSON ডাউনলোড
# 2. Python script দিয়ে batch INSERT (1000 rows/batch)
# 3. Verify: SELECT COUNT(*) FROM ayahs; -- should be 6236
```

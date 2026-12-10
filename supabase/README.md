# Deen Islam — Supabase

- **Project:** Deen-Islam (`eprpctflkquwapchlsnr`)
- **URL:** https://eprpctflkquwapchlsnr.supabase.co
- **Region:** ap-southeast-1 (Singapore)
- **Dashboard:** https://supabase.com/dashboard/project/eprpctflkquwapchlsnr

## Tables (11)
`profiles`, `surahs`, `ayahs`, `hadith_books`, `hadiths`, `duas`, `bookmarks`, `user_progress`, `tasbih_sessions`, `app_config`, `announcements`

## Migrations
- `migrations/001_init.sql` — full schema + RLS (already applied via dashboard migration `init_deen_islam_schema`)
- `migrations/002_phase2_content_columns.sql` — translation and metadata columns
- `migrations/003_hadith_source_keys.sql` — stable hadith source identity and original numbering
- `migrations/004_dua_source_key.sql` — stable dua source identity
- `migrations/005_dua_source_number_text.sql` — retains source numbering suffixes
- `migrations/006_clear_empty_hadith_book_count.sql` — prevents showing a false Riyad as-Salihin count
- `migrations/007_hadith_canonical_number.sql` — keeps the printed hadith number (sunnah.com reference) next to the source sequence, and adds the composite index used by pagination
- `seed.sql` — initial sample data (ফাতিহা + বই + ৪ দোয়া; sample dua rows were replaced by Phase 2 import)
- Full import: see `../scripts/README.md` and `../docs/CONTENT_SOURCES.md`

### 007 backfill
After applying `007_hadith_canonical_number.sql`, re-run the import (`workflow_dispatch` → `only: hadith`) so every row gets its printed `canonical_number`. Until then the Android app falls back to the old source sequence and Sahih Muslim numbers stay off.

## Keys (from Dashboard → Settings → API)
- **Anon / Publishable key** → Android app (`BuildConfig.SUPABASE_ANON_KEY`)
- **Service role key** → ONLY server scripts (content import). NEVER commit to repo.

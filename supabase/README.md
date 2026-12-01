# Deen Islam — Supabase

- **Project:** Deen-Islam (`eprpctflkquwapchlsnr`)
- **URL:** https://eprpctflkquwapchlsnr.supabase.co
- **Region:** ap-southeast-1 (Singapore)
- **Dashboard:** https://supabase.com/dashboard/project/eprpctflkquwapchlsnr

## Tables (11)
`profiles`, `surahs`, `ayahs`, `hadith_books`, `hadiths`, `duas`, `bookmarks`, `user_progress`, `tasbih_sessions`, `app_config`, `announcements`

## Migrations
- `migrations/001_init.sql` — full schema + RLS (already applied via dashboard migration `init_deen_islam_schema`)
- `seed.sql` — sample data (ফাতিহা + বই + দোয়া)

## Keys (from Dashboard → Settings → API)
- **Anon / Publishable key** → Android app (`BuildConfig.SUPABASE_ANON_KEY`)
- **Service role key** → ONLY server scripts (content import). NEVER commit to repo.

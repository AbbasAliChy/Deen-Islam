-- Phase 2 content metadata columns. Idempotent for projects where the changes
-- were already applied through the Supabase dashboard migration tool.
ALTER TABLE public.hadiths ADD COLUMN IF NOT EXISTS english_translation TEXT;
ALTER TABLE public.hadiths ADD COLUMN IF NOT EXISTS authenticity TEXT;
ALTER TABLE public.duas ADD COLUMN IF NOT EXISTS english_translation TEXT;
ALTER TABLE public.duas ADD COLUMN IF NOT EXISTS source_number INT;
ALTER TABLE public.ayahs ADD COLUMN IF NOT EXISTS transliteration TEXT;
ALTER TABLE public.surahs ADD COLUMN IF NOT EXISTS name_bn_meaning TEXT;

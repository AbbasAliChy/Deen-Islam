-- Preserve each source's exact identifier and numbering, including records
-- such as 402.2, which cannot fit in the legacy integer hadith_number column.
ALTER TABLE public.hadiths ADD COLUMN IF NOT EXISTS source_id TEXT;
ALTER TABLE public.hadiths ADD COLUMN IF NOT EXISTS source_number TEXT;
ALTER TABLE public.hadiths DROP CONSTRAINT IF EXISTS hadiths_book_id_hadith_number_key;
CREATE UNIQUE INDEX IF NOT EXISTS hadiths_book_source_unique
  ON public.hadiths(book_id, source_id);

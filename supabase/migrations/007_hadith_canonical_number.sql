-- Keep the number printed in the source edition next to the source sequence.
--
-- HadithBangla exposes two numbers per record. `sequence_number` is the file/import order,
-- while `hadith_number` is the reference used by the printed edition and by
-- sunnah.com links. They differ for 7,212 of Sahih Muslim's 7,396 records (e.g. sequence
-- 93 carries the printed number 8), so showing the sequence mislabels almost the whole book.
ALTER TABLE public.hadiths ADD COLUMN IF NOT EXISTS canonical_number TEXT;

COMMENT ON COLUMN public.hadiths.canonical_number IS
  'Number printed in the source edition (e.g. sunnah.com/muslim:8). Backfilled by re-running scripts/import_content.py --only hadith.';

-- Matches the order used by HadithScreen's paginated query, so offset paging stays stable
-- even when hadith_number repeats (fractional source numbers such as 402.2 collapse to 402).
CREATE INDEX IF NOT EXISTS hadiths_book_paging_idx
  ON public.hadiths(book_id, hadith_number, source_number, id);

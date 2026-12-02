-- The initial seed declared a Riyad as-Salihin count without importing its records.
-- Show zero until a licensed, verified Riyad dataset is imported.
UPDATE public.hadith_books
SET total_hadiths = 0
WHERE slug = 'riyadus-salihin'
  AND NOT EXISTS (
    SELECT 1 FROM public.hadiths WHERE book_id = hadith_books.id
  );

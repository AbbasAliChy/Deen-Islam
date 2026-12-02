-- Preserve source numbering as text because some Hisnul Muslim entries use suffixes (e.g. 205b).
ALTER TABLE public.duas
  ALTER COLUMN source_number TYPE TEXT USING source_number::text;

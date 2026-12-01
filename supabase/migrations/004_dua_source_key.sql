-- Stable source key makes the dua import repeatable without deleting existing content.
ALTER TABLE public.duas ADD COLUMN IF NOT EXISTS source_id TEXT;
CREATE UNIQUE INDEX IF NOT EXISTS duas_source_id_unique
  ON public.duas(source_id);

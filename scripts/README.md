# Content import scripts

## Phase 2 import

`import_content.py` loads full Quran + six hadith collections + Hisnul Muslim duas into Supabase. Source files are cloned by `.github/workflows/import-content.yml` and intentionally not vendored into this repository.

### Local validation

```bash
python3 -m pip install -r scripts/requirements.txt
python3 scripts/import_content.py --dry-run \
  --quran-dir /path/to/quran-cloud-json \
  --hadith-dir /path/to/HadithBangla/kutub-al-sittah-database \
  --duas-file /path/to/hisnul_muslim/src/data/duas.ts
```

Expected validation totals: 114 surahs, 6,236 ayahs, 34,229 hadiths across six collections, and 274 dua/notes entries.

### Supabase write

Use GitHub Actions after adding repository Actions secret `SUPABASE_SERVICE_ROLE_KEY`. Never use the service-role key in Android or expose it in logs. The workflow supports `all`, `quran`, `hadith`, `duas`, or `surahs`.

For detailed source credits and license cautions, see [`docs/CONTENT_SOURCES.md`](../docs/CONTENT_SOURCES.md).

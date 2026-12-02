# Phase 2 status

- [x] Identified and validated complete Quran, six hadith collections, and Hisnul Muslim dua material.
- [x] Applied schema migrations for translations, stable source IDs and original source numbering.
- [x] Imported and verified live content: 114 surahs, 6,236 ayahs, 34,229 hadith records, and 274 sourced dua/notes entries.
- [x] Removed the four placeholder dua seed rows after replacing them with the full source set (274 total).
- [x] Corrected the empty Riyad as-Salihin book stub to show zero until its content is imported.
- [x] Improved Android Quran, hadith and dua screens to browse/read the imported content; hadiths are paginated.
- [x] Removed the temporary import token and `pg_net` extension after import; retired the temporary Edge Function (now returns 410 and requires JWT, with no import code).

## Verification caveats

- Source data has some missing translations/text fields; see `docs/CONTENT_SOURCES.md` and the live per-collection counts. The importer preserves the source content rather than inventing text.
- 30 of the 274 Hisnul Muslim entries are explanatory notes without Arabic; the selected source does not provide Bangla translations for these entries.
- Some source datasets have no explicit data license. Confirm reuse rights and attribution before public distribution or Play Store release.
- Full hadith importing used a temporary authenticated Edge Function and source files fetched from GitHub. The function and its one-time token have been deleted after successful import.

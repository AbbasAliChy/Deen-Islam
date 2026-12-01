# Content Import Sources & Attribution

Phase 2 loads data at workflow runtime; large source datasets are not checked into this repository.
The importer validates expected record counts before writing and is re-runnable for Quran and hadith.

| Content | Runtime source | Fields used | Import target | Notes |
|---|---|---|---|---|
| Quran | [oatmanelfarji/quran-cloud-json](https://github.com/oatmanelfarji/quran-cloud-json) | Uthmani Arabic, Bangla and English translations, chapter metadata | `surahs`, `ayahs` | Expected 114 surahs / 6,236 ayahs. Dataset README attributes Arabic to The Noble Qur'an Encyclopedia, Bangla to Muhiuddin Khan/Tanzil and English to Saheeh International/Tanzil. Preserve the source attribution and check the underlying text terms before redistribution. |
| Hadith | [Yeakob/HadithBangla](https://github.com/Yeakob/HadithBangla) | Arabic, Bangla/English translations, narrator, collection numbering and grade | `hadith_books`, `hadiths` | Six collections, 34,229 source records. Repository README traces Bangla translations to HadithBD; no explicit repository data license was found. Confirm permission/terms before public distribution. Exact source numbers and IDs are retained, including fractional numbering. |
| Duas | [Ikhan/hisnul_muslim](https://github.com/Ikhan/hisnul_muslim) | Arabic, English, category and reference | `duas` | 274 entries in the checked source; some are explanatory notes without Arabic. This source contains no Bangla translation, so the importer leaves `bangla_translation` null rather than inventing one. No explicit repository data license was found; confirm permission/terms before public distribution. |

## Import and data-quality status

The live import was completed using a temporary, token-gated Supabase Edge Function that fetched the source snapshots from GitHub and inserted them in batches. After verification, the one-time token and temporary `pg_net` extension were removed. The function was retired: it now requires JWT and returns HTTP 410, with the import code removed. No service-role key was embedded in the Android client or repository.

Verified live totals: 114 surahs, 6,236 ayahs, 34,229 hadith records across the six imported collections, and 274 dua/notes entries. The four initial sample duas were removed after the 274 sourced entries were loaded. The initial Riyad as-Salihin book stub is retained with count zero; its hadith text was not part of the six-collection source snapshot.

The repository also contains a manual GitHub Actions workflow for future repeat imports; it requires the repository Actions secret `SUPABASE_SERVICE_ROLE_KEY`. It validates counts before writing and uses stable-key conflict-safe upserts. Never embed the service-role key in Android or commit it.

The source snapshots include records with blank fields (the app preserves source data and does not fabricate translations). Verification found 76 hadith records with blank Arabic, 183 with blank Bangla, and 72 with blank English in the source data; these totals overlap. The dua source includes 30 explanatory notes without Arabic and provides no Bangla translation.

## Review before release

- Verify source attribution and applicable translation/data licenses, especially HadithBD-derived Bengali text and the English Hisnul Muslim text.
- Have a qualified reviewer check translations, numbering and grades before publishing or using the content for religious rulings.
- The datasets are community-maintained digital editions; automated count/alignment checks are not scholarly verification.

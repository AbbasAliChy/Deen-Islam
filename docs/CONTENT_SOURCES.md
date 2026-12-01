# Content Import Sources & Attribution

Phase 2 loads data at workflow runtime; large source datasets are not checked into this repository.
The importer validates expected record counts before writing and is re-runnable for Quran and hadith.

| Content | Runtime source | Fields used | Import target | Notes |
|---|---|---|---|---|
| Quran | [oatmanelfarji/quran-cloud-json](https://github.com/oatmanelfarji/quran-cloud-json) | Uthmani Arabic, Bangla and English translations, chapter metadata | `surahs`, `ayahs` | Expected 114 surahs / 6,236 ayahs. Dataset README attributes Arabic to The Noble Qur'an Encyclopedia, Bangla to Muhiuddin Khan/Tanzil and English to Saheeh International/Tanzil. Preserve the source attribution and check the underlying text terms before redistribution. |
| Hadith | [Yeakob/HadithBangla](https://github.com/Yeakob/HadithBangla) | Arabic, Bangla/English translations, narrator, collection numbering and grade | `hadith_books`, `hadiths` | Six collections, 34,229 source records. Repository README traces Bangla translations to HadithBD; no explicit repository data license was found. Confirm permission/terms before public distribution. Exact source numbers and IDs are retained, including fractional numbering. |
| Duas | [Ikhan/hisnul_muslim](https://github.com/Ikhan/hisnul_muslim) | Arabic, English, category and reference | `duas` | 274 entries in the checked source; some are explanatory notes without Arabic. This source contains no Bangla translation, so the importer leaves `bangla_translation` null rather than inventing one. No explicit repository data license was found; confirm permission/terms before public distribution. |

## Secure import

Run the `Import Content to Supabase` GitHub Actions workflow manually after the workflow is on the repository's default branch. It requires the repository Actions secret `SUPABASE_SERVICE_ROLE_KEY`; the service-role key must never be embedded in the Android app, committed, or printed in CI logs. The Supabase URL is public and configured in the workflow.

The first workflow step validates the source files and record counts without database writes. Only after validation succeeds does the importer use the secret to write in batches. Quran, hadith and dua batches use stable-key conflict-safe upserts, so reruns can resume without deleting existing rows.

## Review before release

- Verify source attribution and applicable translation/data licenses, especially HadithBD-derived Bengali text and the English Hisnul Muslim text.
- Have a qualified reviewer check translations, numbering and grades before publishing or using the content for religious rulings.
- The datasets are community-maintained digital editions; automated count/alignment checks are not scholarly verification.

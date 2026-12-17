# Content Sources & Attribution

All app content is bundled inside the APK. The repo does not use a backend or runtime content import.

| Content | Source | Fields | Notes |
|---|---|---|---|
| Quran | [oatmanelfarji/quran-cloud-json](https://github.com/oatmanelfarji/quran-cloud-json) | Uthmani Arabic, Bangla translation, surah metadata | 114 surahs and 6,236 ayahs. Dataset README attributes Arabic to The Noble Qur'an Encyclopedia and Bangla to Muhiuddin Khan / Tanzil. Preserve this attribution and check the underlying text terms before redistribution. |
| Duas | [riadmonir/dua-api](https://github.com/riadmonir/dua-api) pinned at `eba1fd596c1d41ec01a5613e6bcc9fb2aa2198d5` | Arabic, Bangla meaning, transliteration, category, reference | 421 entries, 16 categories. English fields are removed by the exporter. Some entries lack a Bengali meaning, transliteration or reference; the UI marks these instead of filling them in. Upstream README describes the dataset/code as MIT. |
| Namaz Shiksha | Written for this app | Wudu, ghusl, tayammum, prayer steps, rakats, prayer duas | Basic educational summary. Needs review by a qualified scholar before public release. |
| Islamic Basics | Written for this app | Iman, Islam pillars, five kalimas, purity, fasting, zakat, hajj, qurbani, Hijri months, brief Seerah | Basic educational summary. Needs review by a qualified scholar before public release. |
| Prayer times | [Aladhan API](https://aladhan.com/prayer-times-api) | Daily timings and Hijri date | Free API, no key. Optional network call; cached locally for the same day. |

## Data-quality status

- Quran asset: 114 surahs, 6,236 ayahs, all with Arabic and Bangla text.
- Dua asset: 421 unique entries, 16 categories, 409 Arabic texts, 403 Bengali meanings, 388 transliterations, 354 references.
- The guide assets are stored in `android/app/src/main/assets/namaz_shiksha.json` and `islamic_basics.json`.
- Build and validation scripts:
  - `python3 scripts/build_quran_asset.py` regenerates the Quran asset from the free source.
  - `python3 scripts/build_dua_asset.py` regenerates the dua asset from the pinned source.
  - `python3 scripts/validate_dua_asset.py` and `python3 scripts/validate_content_assets.py` validate the bundled assets.

## Review before release

- Verify source attribution and reuse terms, especially for the Bangla Quran translation.
- Have a qualified reviewer check the guide text, duas, translations and references before public distribution. Automated checks are not scholarly verification.
- Some content is a concise educational summary; the app is not a source for religious rulings.

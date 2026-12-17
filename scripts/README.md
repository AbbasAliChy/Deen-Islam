# Content asset scripts

The app is offline-first: all religious content is stored in `android/app/src/main/assets/`.

## Build

```bash
# Rebuild quran_bn.json from the free GitHub dataset
python3 scripts/build_quran_asset.py

# Rebuild duas_bn.json from the pinned DeenOne dua dataset
python3 scripts/build_dua_asset.py
```

## Validate

```bash
python3 scripts/validate_dua_asset.py
python3 scripts/validate_content_assets.py
```

`validate_content_assets.py` checks the Quran asset (114 surahs, 6,236 ayahs with Arabic and Bangla) and the Namaz Shiksha and Islamic Basics guide files (structure, section count and accidental non-Bengali text).

## Content guides

- `namaz_shiksha.json` — offline Namaz Shiksha content for the app
- `islamic_basics.json` — offline Islamic basics content for the app

For sources, attribution and review notes, see [`docs/CONTENT_SOURCES.md`](../docs/CONTENT_SOURCES.md).

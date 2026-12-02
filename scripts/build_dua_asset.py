#!/usr/bin/env python3
"""Build the Bengali-only bundled dua asset from the pinned DeenOne dataset.

The upstream JSON includes English fields. This exporter intentionally omits them.
Run: python3 scripts/build_dua_asset.py
"""
from __future__ import annotations

import io
import json
import urllib.request
import zipfile
from pathlib import Path

SOURCE_REPO = "riadmonir/dua-api"
SOURCE_COMMIT = "eba1fd596c1d41ec01a5613e6bcc9fb2aa2198d5"
SOURCE_FILE = "deenone_all_duas.json"
OUTPUT = Path(__file__).resolve().parents[1] / "android/app/src/main/assets/duas_bn.json"


def source_dataset() -> dict:
    url = f"https://codeload.github.com/{SOURCE_REPO}/zip/{SOURCE_COMMIT}"
    with urllib.request.urlopen(url, timeout=60) as response:
        archive = zipfile.ZipFile(io.BytesIO(response.read()))
    path = next(name for name in archive.namelist() if name.endswith("/" + SOURCE_FILE))
    return json.loads(archive.read(path))


def main() -> None:
    upstream = source_dataset()
    entries = []
    for row in sorted(upstream["duas"], key=lambda item: item["global_id"]):
        entries.append({
            "id": str(row["global_id"]),
            "category": row["category_name"].strip(),
            "title_bn": row["name"].strip(),
            "chapter": row.get("chapter", "").strip() or None,
            "tags": row.get("tags", "").strip() or None,
            "arabic_text": row.get("arabic", "").strip() or None,
            "bangla_translation": row.get("translation", "").strip() or None,
            "transliteration": row.get("transliteration", "").strip() or None,
            "reference": row.get("reference", "").strip() or None,
        })

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(entries, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(f"Wrote {len(entries)} Bengali-first entries to {OUTPUT}")
    print(f"Pinned source: https://github.com/{SOURCE_REPO}/tree/{SOURCE_COMMIT}")


if __name__ == "__main__":
    main()

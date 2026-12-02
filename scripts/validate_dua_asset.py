#!/usr/bin/env python3
"""Regression checks for the bundled Bengali-only dua dataset."""
import json
from pathlib import Path

ASSET = Path(__file__).resolve().parents[1] / "android/app/src/main/assets/duas_bn.json"
rows = json.loads(ASSET.read_text(encoding="utf-8"))
assert len(rows) == 421, f"Expected 421 entries, got {len(rows)}"
assert len({row["id"] for row in rows}) == len(rows), "Dua IDs must be unique"
assert len({row["category"] for row in rows}) == 16, "Unexpected category count"
assert all(row["id"] and row["category"] and row["title_bn"] for row in rows)

expected_nonblank = {
    "arabic_text": 409,
    "bangla_translation": 403,
    "transliteration": 388,
    "reference": 354,
}
for field, expected in expected_nonblank.items():
    actual = sum(bool(row.get(field)) for row in rows)
    assert actual == expected, f"{field}: expected {expected} populated entries, got {actual}"

for row in rows:
    english_keys = [key for key in row if "english" in key.casefold()]
    assert not english_keys, f"English field leaked into bundled data: {english_keys}"

print("Bengali dua asset OK: 421 unique entries, 16 categories, English fields omitted.")

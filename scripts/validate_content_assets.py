#!/usr/bin/env python3
"""Regression checks for the bundled offline Quran and Bengali guide assets."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "android/app/src/main/assets"

# Devanagari danda (U+0964/U+0965) is also used in Bengali text, so it is excluded.
FORBIDDEN_SCRIPTS = re.compile(r"[\u0900-\u0963\u0966-\u097F\u4E00-\u9FFF\uAC00-\uD7AF\u0C00-\u0C7F\u0E00-\u0E7F]")


def load(name):
    return json.loads((ASSETS / name).read_text(encoding="utf-8"))


def check_text(value, where):
    assert isinstance(value, str), f"{where}: expected string"
    assert not FORBIDDEN_SCRIPTS.search(value), f"Unexpected script in {where}: {value[:80]}"
    assert not re.search(r"[A-Za-z]{3,}", value), f"Latin text in {where}: {value[:80]}"


quran = load("quran_bn.json")
surahs = quran["surahs"]
assert len(surahs) == 114, f"Expected 114 surahs, got {len(surahs)}"
assert [surah["id"] for surah in surahs] == list(range(1, 115)), "Surah IDs must be 1..114"
total_ayahs = sum(len(surah["ayahs"]) for surah in surahs)
assert total_ayahs == 6236, f"Expected 6236 ayahs, got {total_ayahs}"
for surah in surahs:
    assert surah["name_ar"] and surah["name_bn"], f"Surah {surah['id']} is missing a name"
    assert surah["total_ayahs"] == len(surah["ayahs"]), f"Surah {surah['id']} ayah count mismatch"
    assert all(ayah["arabic"] and ayah["bangla"] for ayah in surah["ayahs"]), f"Surah {surah['id']} has blank ayah text"
print(f"Quran asset OK: 114 surahs, {total_ayahs} ayahs with Arabic + Bangla.")

for name, label in [("namaz_shiksha.json", "Namaz Shiksha"), ("islamic_basics.json", "Islamic Basics")]:
    sections = load(name)
    assert sections, f"{name} is empty"
    section_ids = [section["id"] for section in sections]
    assert len(section_ids) == len(set(section_ids)), f"{name} has duplicate section IDs"
    entry_count = 0
    for section in sections:
        check_text(section["title"], f"{name}:{section['id']}.title")
        if section.get("summary"):
            check_text(section["summary"], f"{name}:{section['id']}.summary")
        assert section["entries"], f"{name}:{section['id']} has no entries"
        for entry in section["entries"]:
            entry_count += 1
            for key in ("title", "arabic", "pronunciation", "meaning", "text"):
                if entry.get(key):
                    check_text(entry[key], f"{name}:{section['id']}.{key}")
            for step in entry.get("steps", []):
                check_text(step, f"{name}:{section['id']}.steps")
    print(f"{label} asset OK: {len(sections)} sections, {entry_count} entries.")

#!/usr/bin/env python3
"""Build the offline Quran asset from the pinned free dataset.

Source: oatmanelfarji/quran-cloud-json (pinned commit).
Uthmani Arabic + Bangla (Muhiuddin Khan) translation.
Run: python3 scripts/build_quran_asset.py
"""
from __future__ import annotations

import json
import urllib.request
from pathlib import Path

RAW_BASE = "https://raw.githubusercontent.com/oatmanelfarji/quran-cloud-json/main"
OUTPUT = Path(__file__).resolve().parents[1] / "android/app/src/main/assets/quran_bn.json"

SURAH_BN_NAMES = [
    "আল-ফাতিহা", "আল-বাকারা", "আল-ইমরান", "আন-নিসা", "আল-মায়েদা", "আল-আনআম", "আল-আরাফ", "আল-আনফাল", "আত-তাওবা", "ইউনুস",
    "হুদ", "ইউসুফ", "আর-রাদ", "ইবরাহীম", "আল-হিজর", "আন-নাহল", "বনী ইসরাঈল", "আল-কাহফ", "মরিয়ম", "তা-হা",
    "আল-আম্বিয়া", "আল-হজ্জ", "আল-মুমিনূন", "আন-নূর", "আল-ফুরকান", "আশ-শুআরা", "আন-নমল", "আল-কাসাস", "আল-আনকাবূত", "আর-রূম",
    "লুকমান", "আস-সাজদা", "আল-আহযাব", "সাবা", "ফাতির", "ইয়াসীন", "আস-সাফফাত", "সাদ", "আয-যুমার", "গাফির",
    "ফুসসিলাত", "আশ-শূরা", "আয-যুখরুফ", "আদ-দুখান", "আল-জাসিয়া", "আল-আহকাফ", "মুহাম্মদ", "আল-ফাতহ", "আল-হুজুরাত", "কাফ",
    "আয-যারিয়াত", "আত-তূর", "আন-নাজম", "আল-কামার", "আর-রহমান", "আল-ওয়াকিয়া", "আল-হাদীদ", "আল-মুজাদালা", "আল-হাশর", "আল-মুমতাহানা",
    "আস-সাফ", "আল-জুমুআ", "আল-মুনাফিকূন", "আত-তাগাবুন", "আত-তালাক", "আত-তাহরীম", "আল-মুলক", "আল-কলম", "আল-হাক্কা", "আল-মাআরিজ",
    "নূহ", "আল-জিন", "আল-মুযযাম্মিল", "আল-মুদ্দাসসির", "আল-কিয়ামা", "আল-ইনসান", "আল-মুরসালাত", "আন-নাবা", "আন-নাযিয়াত", "আবাসা",
    "আত-তাকভীর", "আল-ইনফিতার", "আল-মুতাফফিফীন", "আল-ইনশিকাক", "আল-বুরূজ", "আত-তারিক", "আল-আলা", "আল-গাশিয়া", "আল-ফজর", "আল-বালাদ",
    "আশ-শামস", "আল-লাইল", "আদ-দুহা", "আশ-শরহ", "আত-তীন", "আল-আলাক", "আল-কদর", "আল-বাইয়্যিনা", "আয-যালযালা", "আল-আদিয়াত",
    "আল-কারিয়া", "আত-তাকাসুর", "আল-আসর", "আল-হুমাযা", "আল-ফীল", "কুরাইশ", "আল-মাউন", "আল-কাওসার", "আল-কাফিরূন", "আন-নাসর",
    "আল-মাসাদ", "আল-ইখলাস", "আল-ফালাক", "আন-নাস",
]


def fetch_json(name: str):
    url = f"{RAW_BASE}/{name}"
    with urllib.request.urlopen(url, timeout=120) as response:
        return json.loads(response.read().decode("utf-8"))


def main() -> None:
    arabic = fetch_json("quran.json")
    bangla = fetch_json("quran_bn.json")
    assert len(arabic) == len(bangla) == 114
    assert len(SURAH_BN_NAMES) == 114

    surahs = []
    total_ayahs = 0
    for index, chapter in enumerate(arabic):
        bn_chapter = bangla[index]
        assert chapter["id"] == bn_chapter["id"]
        assert len(chapter["verses"]) == len(bn_chapter["verses"])
        ayahs = []
        for number, (ayah, bn_ayah) in enumerate(zip(chapter["verses"], bn_chapter["verses"]), start=1):
            assert ayah["id"] == bn_ayah["id"]
            ayahs.append({
                "number": number,
                "arabic": ayah["text"].strip(),
                "bangla": bn_ayah.get("translation", "").strip(),
            })
        total_ayahs += len(ayahs)
        surahs.append({
            "id": chapter["id"],
            "name_ar": chapter["name"].strip(),
            "name_bn": SURAH_BN_NAMES[index],
            "name_en": chapter["transliteration"].strip(),
            "meaning_bn": bn_chapter.get("translation", "").strip(),
            "revelation": "মাক্কী" if chapter.get("type") == "meccan" else "মাদানী",
            "total_ayahs": chapter["total_verses"],
            "ayahs": ayahs,
        })

    assert total_ayahs == 6236, f"Expected 6236 ayahs, got {total_ayahs}"
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {"surahs": surahs}
    OUTPUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Wrote {len(surahs)} surahs, {total_ayahs} ayahs to {OUTPUT} ({OUTPUT.stat().st_size} bytes)")
    print(f"Source: {RAW_BASE}")


if __name__ == "__main__":
    main()

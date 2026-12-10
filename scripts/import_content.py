#!/usr/bin/env python3
"""
Deen Islam — Phase 2 Content Import
Imports full Quran (6,236 ayahs), six hadith collections (34,229 source records), and 274
Hisnul Muslim dua/notes entries into Supabase via REST API (service_role key).

Sources (all from GitHub, cloned at runtime by the workflow):
  - Quran:  oatmanelfarji/quran-cloud-json (Arabic Uthmani + Bangla Muhiuddin Khan + English Saheeh International)
  - Hadith: Yeakob/HadithBangla -> kutub-al-sittah-database/*.json (Arabic + Bangla + English + grades)
  - Duas:   Ikhan/hisnul_muslim -> src/data/duas.ts (Arabic + English + reference)

Env:
  SUPABASE_URL=https://eprpctflkquwapchlsnr.supabase.co
  SUPABASE_SERVICE_ROLE_KEY=... (GitHub Secret, NEVER commit)

Usage:
  python3 scripts/import_content.py --quran-dir /tmp/quran-cloud-json --hadith-dir /tmp/HadithBangla/kutub-al-sittah-database --duas-file /tmp/hisnul/src/data/duas.ts
  python3 scripts/import_content.py --only quran|hadith|duas|surahs
"""
import argparse
import json
import os
import re
import sys
import time

try:
    import requests
except ImportError:
    print("requests not installed. Run: pip install requests", file=sys.stderr)
    sys.exit(1)

SUPABASE_URL = os.environ.get("SUPABASE_URL", "https://eprpctflkquwapchlsnr.supabase.co").rstrip("/")
SERVICE_KEY = os.environ.get("SUPABASE_SERVICE_ROLE_KEY", "")

HEADERS = {
    "apikey": SERVICE_KEY,
    "Authorization": f"Bearer {SERVICE_KEY}",
    "Content-Type": "application/json",
    "Prefer": "return=minimal",
}

# 114 Bangla surah names (transliterated) + meanings from Tanzil BN
SURAH_BN_NAMES = [
    "আল-ফাতিহা","আল-বাকারা","আল-ইমরান","আন-নিসা","আল-মায়েদা","আল-আনআম","আল-আরাফ","আল-আনফাল","আত-তাওবা","ইউনুস",
    "হুদ","ইউসুফ","আর-রাদ","ইবরাহীম","আল-হিজর","আন-নাহল","বনী ইসরাঈল","আল-কাহফ","মরিয়ম","তা-হা",
    "আল-আম্বিয়া","আল-হজ্জ","আল-মুমিনূন","আন-নূর","আল-ফুরকান","আশ-শুআরা","আন-নমল","আল-কাসাস","আল-আনকাবূত","আর-রূম",
    "লুকমান","আস-সাজদা","আল-আহযাব","সাবা","ফাতির","ইয়াসীন","আস-সাফফাত","সাদ","আয-যুমার","গাফির",
    "ফুসসিলাত","আশ-শূরা","আয-যুখরুফ","আদ-দুখান","আল-জাসিয়া","আল-আহকাফ","মুহাম্মদ","আল-ফাতহ","আল-হুজুরাত","কাফ",
    "আয-যারিয়াত","আত-তূর","আন-নাজম","আল-কামার","আর-রহমান","আল-ওয়াকিয়া","আল-হাদীদ","আল-মুজাদালা","আল-হাশর","আল-মুমতাহানা",
    "আস-সাফ","আল-জুমুআ","আল-মুনাফিকূন","আত-তাগাবুন","আত-তালাক","আত-তাহরীম","আল-মুলক","আল-কলম","আল-হাক্কা","আল-মাআরিজ",
    "নূহ","আল-জিন","আল-মুযযাম্মিল","আল-মুদ্দাসসির","আল-কিয়ামা","আল-ইনসান","আল-মুরসালাত","আন-নাবা","আন-নাযিয়াত","আবাসা",
    "আত-তাকভীর","আল-ইনফিতার","আল-মুতাফফিফীন","আল-ইনশিকাক","আল-বুরূজ","আত-তারিক","আল-আলা","আল-গাশিয়া","আল-ফজর","আল-বালাদ",
    "আশ-শামস","আল-লাইল","আদ-দুহা","আশ-শরহ","আত-তীন","আল-আলাক","আল-কদর","আল-বাইয়্যিনা","আয-যালযালা","আল-আদিয়াত",
    "আল-কারিয়া","আত-তাকাসুর","আল-আসর","আল-হুমাযা","আল-ফীল","কুরাইশ","আল-মাউন","আল-কাওসার","আল-কাফিরূন","আন-নাসর",
    "আল-মাসাদ","আল-ইখলাস","আল-ফালাক","আন-নাস",
]
assert len(SURAH_BN_NAMES) == 114

HADITH_BOOKS = [
    ("bukhari", "সহীহ বুখারী", "Sahih al-Bukhari"),
    ("muslim", "সহীহ মুসলিম", "Sahih Muslim"),
    ("abudawud", "সুনান আবু দাউদ", "Sunan Abu Dawud"),
    ("tirmidhi", "জামে' তিরমিজী", "Jami' at-Tirmidhi"),
    ("nasai", "সুনান নাসাঈ", "Sunan an-Nasa'i"),
    ("ibnmajah", "সুনান ইবনে মাজাহ", "Sunan Ibn Majah"),
]

DUA_CATEGORY_BN = {
    "sleep": "ঘুম", "morning_evening": "সকাল-সন্ধ্যা", "salah": "নামাজ",
    "home_mosque": "ঘর ও মসজিদ", "clothing_ablution": "পোশাক ও ওজু",
    "food_drink": "খাওয়া-দাওয়া", "travel": "সফর", "hajj_umrah": "হজ্জ-উমরা",
    "social": "সামাজিক", "protection": "সুরক্ষা", "distress_hardship": "দুঃখ-কষ্ট",
    "sickness_death": "অসুস্থতা-মৃত্যু", "weather_nature": "আবহাওয়া-প্রকৃতি",
    "emotional_states": "মানসিক অবস্থা", "guidance_forgiveness": "হেদায়েত-ক্ষমা",
    "remembrance": "যিকর",
}


def api(method, path, json_body=None, params=None, retries=3):
    url = f"{SUPABASE_URL}/rest/v1/{path}"
    for attempt in range(retries):
        try:
            r = requests.request(method, url, headers=HEADERS, json=json_body, params=params, timeout=60)
            if r.status_code in (200, 201, 204):
                return r
            print(f"  ! {method} {path} -> {r.status_code}: {r.text[:500]}")
            if r.status_code in (429, 500, 502, 503, 504) and attempt < retries - 1:
                time.sleep(2 ** attempt)
                continue
            r.raise_for_status()
        except requests.RequestException as e:
            print(f"  ! attempt {attempt+1} failed: {e}")
            if attempt < retries - 1:
                time.sleep(2 ** attempt)
            else:
                raise
    return None


def upsert(table, rows, on_conflict, batch=500):
    total = 0
    for i in range(0, len(rows), batch):
        chunk = rows[i:i + batch]
        h = dict(HEADERS)
        h["Prefer"] = "return=minimal,resolution=merge-duplicates" if on_conflict else "return=minimal"
        url = f"{SUPABASE_URL}/rest/v1/{table}"
        params = {"on_conflict": on_conflict} if on_conflict else None
        r = requests.post(url, headers=h, json=chunk, params=params, timeout=120)
        if r.status_code not in (200, 201, 204):
            print(f"  ! upsert {table} batch {i//batch+1} -> {r.status_code}: {r.text[:800]}")
            r.raise_for_status()
        total += len(chunk)
        print(f"  ✓ {table}: {total}/{len(rows)}")
    return total


def count(table):
    r = requests.get(f"{SUPABASE_URL}/rest/v1/{table}", headers={**HEADERS, "Prefer": "count=exact"},
                     params={"select": "id", "limit": "1"}, timeout=30)
    return r.headers.get("content-range", "?").split("/")[-1] if r.ok else "?"


def load_quran(quran_dir):
    ar = json.load(open(os.path.join(quran_dir, "quran.json"), encoding="utf-8"))
    bn = json.load(open(os.path.join(quran_dir, "quran_bn.json"), encoding="utf-8"))
    en = json.load(open(os.path.join(quran_dir, "quran_en.json"), encoding="utf-8"))
    return ar, bn, en


def import_surahs(ar, bn):
    rows = []
    for i, ch in enumerate(ar):
        sid = ch["id"]
        rev = "মাক্কী" if ch.get("type") == "meccan" else "মাদানী"
        rows.append({
            "id": sid,
            "name_ar": ch["name"],
            "name_bn": SURAH_BN_NAMES[sid - 1] if sid - 1 < len(SURAH_BN_NAMES) else ch["transliteration"],
            "name_en": ch["transliteration"],
            "revelation_type": rev,
            "total_ayahs": ch["total_verses"],
            "name_bn_meaning": bn[i].get("translation", "") if i < len(bn) else "",
        })
    print(f"Importing {len(rows)} surahs...")
    upsert("surahs", rows, "id", batch=114)
    print(f"  surahs total in DB: {count('surahs')}")


def import_ayahs(ar, bn, en):
    # ayah_number is the verse's local number (1..total_verses) within each surah.
    rows = []
    for ci, ch in enumerate(ar):
        sid = ch["id"]
        bn_verses = {v["id"]: v.get("translation", "") for v in bn[ci]["verses"]}
        en_verses = {v["id"]: v.get("translation", "") for v in en[ci]["verses"]}
        for idx, v in enumerate(ch["verses"], start=1):
            vid = v["id"]
            rows.append({
                "surah_id": sid,
                "ayah_number": idx,
                "arabic_text": v["text"],
                "bangla_translation": bn_verses.get(vid, ""),
                "english_translation": en_verses.get(vid, ""),
            })
    print(f"Importing {len(rows)} ayahs...")
    upsert("ayahs", rows, "surah_id,ayah_number", batch=500)
    print(f"  ayahs total in DB: {count('ayahs')}")


def import_hadith_books(hadith_dir):
    rows = []
    for slug, bn_name, en_name in HADITH_BOOKS:
        path = os.path.join(hadith_dir, f"{slug}.json")
        n = len(json.load(open(path, encoding="utf-8"))) if os.path.exists(path) else 0
        rows.append({"slug": slug, "name_bn": bn_name, "name_en": en_name, "total_hadiths": n})
    print(f"Importing {len(rows)} hadith books...")
    upsert("hadith_books", rows, "slug", batch=10)
    # fetch ids
    r = requests.get(f"{SUPABASE_URL}/rest/v1/hadith_books", headers=HEADERS,
                     params={"select": "id,slug"}, timeout=30)
    return {row["slug"]: row["id"] for row in r.json()}


def import_hadiths(hadith_dir, book_ids):
    for slug, _, _ in HADITH_BOOKS:
        path = os.path.join(hadith_dir, f"{slug}.json")
        if not os.path.exists(path):
            print(f"  skip {slug} (not found)")
            continue
        data = json.load(open(path, encoding="utf-8"))
        rows = []
        skipped = 0
        renumbered = 0
        for rec in data:
            seq = str(rec.get("sequence_number", "")).strip()
            if not re.fullmatch(r"\d+(?:\.\d+)?", seq):
                skipped += 1
                continue
            # The printed reference (sunnah.com/muslim:8) is not the file order (sequence 93)
            # for most Sahih Muslim records. Store both: source_number keeps the exact source
            # identity, canonical_number is what the app shows, hadith_number is only ordering.
            canonical = str(rec.get("hadith_number", "")).strip()
            if not re.fullmatch(r"\d+(?:\.\d+)?", canonical):
                canonical = seq
            if canonical != seq:
                renumbered += 1
            grades = rec.get("grades") or []
            grade = rec.get("authenticity_bn") or rec.get("authenticity") or ""
            if grades:
                grade = "; ".join(f"{g.get('grader','')}: {g.get('grade','')}" for g in grades if isinstance(g, dict))
            rows.append({
                "book_id": book_ids[slug],
                "hadith_number": int(canonical.split(".", 1)[0]),
                "source_number": seq,
                "canonical_number": canonical,
                "source_id": rec.get("id", f"{slug}-{seq}"),
                "arabic_text": rec.get("arabic_text", ""),
                "bangla_translation": rec.get("bangla_translation", ""),
                "english_translation": rec.get("english_translation", ""),
                "narrator": rec.get("narrator", ""),
                "grade": grade,
                "authenticity": rec.get("authenticity", ""),
            })
        print(f"Importing {len(rows)} hadiths from {slug} (skipped {skipped}, renumbered {renumbered})...")
        upsert("hadiths", rows, "book_id,source_id", batch=500)
        print(f"  hadiths total in DB: {count('hadiths')}")


def load_duas(duas_file):
    txt = open(duas_file, encoding="utf-8").read()
    start = txt.find("= [")
    if start < 0:
        raise ValueError(f"Could not find JSON array in {duas_file}")
    arr, _ = json.JSONDecoder().raw_decode(txt[start + 2:])
    rows = []
    for cat_index, cat in enumerate(arr, start=1):
        slug = cat.get("category", "")
        cat_bn = DUA_CATEGORY_BN.get(slug, cat.get("categoryLabel", slug))
        title = cat.get("title", "")
        for ordinal, d in enumerate(cat.get("duas", []), start=1):
            number = d.get("number")
            rows.append({
                "source_id": f"hisnul-{cat_index}-{ordinal}",
                "category": cat_bn,
                # This dataset does not contain Bangla translations; do not mislabel English text.
                "title_bn": f"{cat_bn} — দোয়া {number}" if number is not None else cat_bn,
                "title_en": title,
                "arabic_text": d.get("arabic", ""),
                "english_translation": d.get("english", ""),
                "bangla_translation": None,
                "reference": d.get("reference", ""),
                "source_number": number,
            })
    return rows


def import_duas(duas_file):
    rows = load_duas(duas_file)
    print(f"Upserting {len(rows)} source duas/notes...")
    upsert("duas", rows, "source_id", batch=200)
    print(f"  duas total in DB: {count('duas')}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--quran-dir", default="/tmp/quran-cloud-json")
    ap.add_argument("--hadith-dir", default="/tmp/HadithBangla/kutub-al-sittah-database")
    ap.add_argument("--duas-file", default="/tmp/hisnul/src/data/duas.ts")
    ap.add_argument("--only", default="all", choices=["all", "quran", "hadith", "duas", "surahs"])
    ap.add_argument("--dry-run", action="store_true", help="Validate source files and report counts without writing to Supabase")
    args = ap.parse_args()

    if args.dry_run:
        if args.only in ("all", "quran", "surahs"):
            ar, bn, en = load_quran(args.quran_dir)
            ayah_count = sum(len(ch["verses"]) for ch in ar)
            assert len(ar) == 114, f"Expected 114 surahs, got {len(ar)}"
            assert len(SURAH_BN_NAMES) == 114
            assert ayah_count == 6236, f"Expected 6236 ayahs, got {ayah_count}"
            assert len(bn) == len(en) == 114
            assert all(len(ar[i]["verses"]) == len(bn[i]["verses"]) == len(en[i]["verses"]) for i in range(114))
            print(f"Quran validated: {len(ar)} surahs, {ayah_count} ayahs; Arabic + Bangla + English alignment OK")
        if args.only in ("all", "hadith"):
            hadith_total = 0
            for slug, _, _ in HADITH_BOOKS:
                path = os.path.join(args.hadith_dir, f"{slug}.json")
                data = json.load(open(path, encoding="utf-8"))
                sequences = [str(r.get("sequence_number", "")).strip() for r in data]
                assert all(re.fullmatch(r"\d+(?:\.\d+)?", seq) for seq in sequences), f"{slug} has invalid sequence numbers"
                assert len(set(sequences)) == len(sequences), f"{slug} has duplicate sequence numbers"
                canonical_numbers = [str(r.get("hadith_number", "")).strip() for r in data]
                assert all(
                    re.fullmatch(r"\d+(?:\.\d+)?", value) or value == ""
                    for value in canonical_numbers
                ), f"{slug} has invalid hadith_number values"
                renumbered = sum(
                    1 for r, value in zip(data, canonical_numbers)
                    if value and value != str(r.get("sequence_number", "")).strip()
                )
                hadith_total += len(data)
                print(f"  {slug}: {len(data)} hadiths ({renumbered} use a printed number that differs from the source sequence)")
            assert hadith_total == 34229, f"Expected 34,229 hadiths, got {hadith_total}"
            print(f"Hadith validated: {len(HADITH_BOOKS)} collections, {hadith_total} records")
        if args.only in ("all", "duas"):
            duas = load_duas(args.duas_file)
            assert len(duas) == 274, f"Expected 274 duas, got {len(duas)}"
            assert all(row["english_translation"] for row in duas)
            missing_arabic = sum(not row["arabic_text"] for row in duas)
            print(f"Duas validated: {len(duas)} entries (Arabic + English; {missing_arabic} are explanatory notes without Arabic; source has no Bangla translation)")
        print("Dry run successful; no database writes performed.")
        return

    if not SERVICE_KEY:
        print("ERROR: SUPABASE_SERVICE_ROLE_KEY is not set. Add it as a GitHub Actions secret before importing.", file=sys.stderr)
        sys.exit(1)

    print(f"Supabase: {SUPABASE_URL}")
    if args.only in ("all", "quran", "surahs"):
        ar, bn, en = load_quran(args.quran_dir)
        import_surahs(ar, bn)
        if args.only in ("all", "quran"):
            import_ayahs(ar, bn, en)
    if args.only in ("all", "hadith"):
        book_ids = import_hadith_books(args.hadith_dir)
        import_hadiths(args.hadith_dir, book_ids)
    if args.only in ("all", "duas"):
        import_duas(args.duas_file)

    print("\n=== FINAL COUNTS ===")
    for t in ["surahs", "ayahs", "hadith_books", "hadiths", "duas"]:
        print(f"  {t}: {count(t)}")
    print("Done.")


if __name__ == "__main__":
    main()

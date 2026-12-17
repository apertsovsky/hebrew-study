# -*- coding: utf-8 -*-
"""Generate ~1000 new vocabulary words from vocab_part1..4 and patch the Kotlin sources.

Patches:
  - Vocabulary.kt: new Category enum entries (before QUESTIONS) + add(w(...)) block (before .filter marker)
  - RussianTranslations.kt: merge new en->ru entries (skipping existing keys)

Idempotency: run only once per branch; re-running would duplicate words.
"""
import importlib
import io
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

DATA_DIR = os.path.join(HERE, "..", "app", "src", "main", "java", "com", "hebrewstudy", "app", "data")
VOCAB = os.path.join(DATA_DIR, "Vocabulary.kt")
RU = os.path.join(DATA_DIR, "RussianTranslations.kt")

heb_re = re.compile(r"[\u0590-\u05FF]")
cyr_re = re.compile(r"[\u0400-\u04FF]")
bad_re = re.compile(r"[\u0600-\u06FF\u4E00-\u9FFF\u0E00-\u0E7F]")


def esc(s: str) -> str:
    return s.replace("\\", "\\\\").replace('"', '\\"')


def collect():
    cats = []  # (ENUM, en, ru, he, icon, entries)
    for n in (1, 2, 3, 4):
        mod = importlib.import_module(f"vocab_part{n}")
        cats.extend(getattr(mod, f"PART{n}"))
    return cats


def validate(cats):
    errors = []
    seen_en = {}
    for enum, enl, rul, hel, icon, entries in cats:
        for e in entries:
            he, tr, en, ru, em = e
            if not str(he).strip():
                errors.append(f"{enum}: empty he in {e!r}")
            if not str(en).strip():
                errors.append(f"{enum}: empty en in {e!r}")
            if bad_re.search(str(he)):
                errors.append(f"{enum}: bad script in he: {he!r}")
            if cyr_re.search(str(he)):
                errors.append(f"{enum}: cyrillic in he: {he!r}")
            key = str(en).strip()
            ruv = str(ru).strip()
            if key in seen_en and seen_en[key] != ruv:
                errors.append(f"duplicate en key with different ru: {key!r}")
            seen_en.setdefault(key, ruv)
    return errors


def main():
    cats = collect()
    errs = validate(cats)
    if errs:
        print("VALIDATION ERRORS:")
        for e in errs:
            print(" -", e)
        sys.exit(1)

    total = sum(len(c[5]) for c in cats)
    print(f"collected {total} entries in {len(cats)} categories")

    # ---- build new enum lines ----
    enum_lines = []
    for enum, enl, rul, hel, icon, entries in cats:
        enum_lines.append(f'    {enum}("{enl}", "{rul}", "{hel}", "{icon}"),')
    enum_block = "\n".join(enum_lines)

    # ---- build add(w(...)) block ----
    add_lines = []
    for enum, enl, rul, hel, icon, entries in cats:
        add_lines.append(f"        // ---------- {enum} ----------")
        add_lines.append(f"        val c = Category.{enum}")
        for he, tr, en, ru, em in entries:
            add_lines.append(
                f'        add(w("{esc(str(he))}", "{esc(str(tr))}", "{esc(str(en))}", "{em}", c))'
            )
    add_block = "\n".join(add_lines)

    # ---- patch Vocabulary.kt ----
    src = io.open(VOCAB, encoding="utf-8").read()

    if "GEN-VOCAB-NEW-CATEGORIES" in src:
        print("Vocabulary.kt already patched; aborting (idempotency guard).")
        sys.exit(2)

    # 1) enum: insert before QUESTIONS line, turning its trailing ; into ,
    m = re.search(r"^(    QUESTIONS\(.*?\);)$", src, re.M)
    if not m:
        print("could not find QUESTIONS enum line")
        sys.exit(1)
    quest_line = m.group(1)
    new_quest = quest_line[:-1] + ","
    src = src.replace(quest_line, enum_block + "\n" + new_quest, 1)

    # 2) words: insert before the .filter marker
    marker = "    }.filter { it.he.isNotBlank() && it.en.isNotBlank() }"
    if marker not in src:
        print("could not find .filter marker")
        sys.exit(1)
    src = src.replace(marker, add_block + "\n" + marker, 1)

    io.open(VOCAB, "w", encoding="utf-8", newline="\n").write(
        "// GEN-VOCAB-NEW-CATEGORIES (generated: 1000 new words, add-1000-words branch)\n" + src
    )
    print("patched", VOCAB)

    # ---- patch RussianTranslations.kt: merge new en->ru ----
    ru_src = io.open(RU, encoding="utf-8").read()
    existing = dict(re.findall(r'put\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', ru_src))
    print(f"existing ru map entries: {len(existing)}")

    new_pairs = []
    added = 0
    for enum, enl, rul, hel, icon, entries in cats:
        for he, tr, en, ru, em in entries:
            key = str(en).strip()
            val = str(ru).strip()
            if key not in existing:
                existing[key] = val
                new_pairs.append(f'        put("{esc(key)}", "{esc(val)}")')
                added += 1
    print(f"new ru map entries to add: {added}")

    # insert before the closing brace of buildMap: find last '    }' before 'operator fun'
    m2 = re.search(r"\n(\s*)\}\n\n    operator fun get", ru_src)
    if not m2:
        print("could not find map closing in RussianTranslations.kt")
        sys.exit(1)
    block = "\n        // ---------- GEN-VOCAB-NEW ----------\n" + "\n".join(new_pairs) + "\n"
    pos = ru_src.rfind("\n    }\n\n    operator fun get")
    ru_src = ru_src[:pos] + block + ru_src[pos:]
    io.open(RU, "w", encoding="utf-8", newline="\n").write(ru_src)
    print("patched", RU)
    print(f"TOTAL new words: {total}")


if __name__ == "__main__":
    main()
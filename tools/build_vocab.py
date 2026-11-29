#!/usr/bin/env python3
"""Build app/src/main/assets/hsk_vocab.json from HSK 3.0 data plus Tatoeba examples.

One-shot and repeatable: sources are cached in tools/.data/, so re-running never
re-downloads unless the cache is deleted. See tools/README.md for usage.
"""

from __future__ import annotations

import argparse
import bz2
import json
import random
import re
import shutil
import subprocess
import sys
import urllib.request
from pathlib import Path

TOOLS_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = TOOLS_DIR.parent
DATA_DIR = TOOLS_DIR / ".data"
HSK_REPO = DATA_DIR / "complete-hsk-vocabulary"
OUTPUT = PROJECT_ROOT / "app" / "src" / "main" / "assets" / "hsk_vocab.json"

HSK_REPO_URL = "https://github.com/drkameleon/complete-hsk-vocabulary"
COMPLETE_JSON_URL = (
    "https://raw.githubusercontent.com/drkameleon/complete-hsk-vocabulary/main/complete.json"
)
# Tatoeba's own per-language exports: Mandarin sentences, their English translations,
# and the link table between them. Sentence ids are Tatoeba ids.
TATOEBA_FILES = {
    "cmn_sentences.tsv.bz2": (
        "https://downloads.tatoeba.org/exports/per_language/cmn/cmn_sentences.tsv.bz2"
    ),
    "cmn-eng_links.tsv.bz2": (
        "https://downloads.tatoeba.org/exports/per_language/cmn/cmn-eng_links.tsv.bz2"
    ),
    "eng_sentences.tsv.bz2": (
        "https://downloads.tatoeba.org/exports/per_language/eng/eng_sentences.tsv.bz2"
    ),
}

LEVEL_TAG = re.compile(r"^new-(\d+)$")
NUMERIC_PINYIN = re.compile(r"[a-zA-Z]+\d")
HANZI = re.compile(r"[\u3400-\u4DBF\u4E00-\u9FFF]")
LATIN = re.compile(r"[A-Za-z]")
DIGIT = re.compile(r"[0-9]")
# Characters that only live in the traditional set; any hit means the sentence is not simplified.
TRADITIONAL_MARKERS = re.compile(r"[個們這來時說話國學對開關為與後裡麼還進發現問題聽點經濟廣東歲讓給帶關係]")

SENTENCE_END = "。！？…"

# Gloss fragments that carry no meaning for a learner.
GLOSS_NOISE = (
    "CL:",
    "variant of",
    "old variant",
    "Japanese variant",
    "used in",
    "see also",
    "surname ",
    "example:",
)

# Tatoeba cleaning: foreign names, profanity, and topics outside a vocabulary app.
SENTENCE_BLOCKLIST = (
    "·",
    "操",
    "妈的",
    "他妈",
    "婊",
    "妓",
    "强奸",
    "性交",
    "阴茎",
    "阴道",
    "杀人",
    "自杀",
    "血腥",
    "暴力",
    "共产党",
    "政治",
    "共产主义",
    "国民党",
    "六四",
    "台独",
    "吸毒",
    "海洛因",
    "大麻",
    "上帝",
    "圣经",
    "耶稣",
    "穆斯林",
    "伊斯兰",
)



def run(cmd: list[str]) -> None:
    subprocess.run(cmd, text=True, capture_output=True, check=True)


def ensure_hsk_data() -> Path:
    complete = HSK_REPO / "complete.json"
    if complete.exists():
        print(f"vocabulary: cached {complete}")
        return complete
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    if shutil.which("git"):
        print(f"vocabulary: cloning {HSK_REPO_URL}")
        run(["git", "clone", "--depth", "1", HSK_REPO_URL, str(HSK_REPO)])
        if complete.exists():
            return complete
    target = DATA_DIR / "complete.json"
    print(f"vocabulary: downloading {COMPLETE_JSON_URL}")
    urllib.request.urlretrieve(COMPLETE_JSON_URL, target)
    return target


def normalize_pinyin(value: str) -> str:
    return re.sub(r"\s+", " ", value.strip().lower())


def glue_erhua(pinyin: str) -> str:
    """CC-CEDICT writes the erhua suffix as its own syllable; learners read it attached."""
    return re.sub(r"\s+r\b", "r", pinyin)


PINYIN_PUNCTUATION = str.maketrans(
    {"，": ",", "。": ".", "！": "!", "？": "?", "；": ";", "：": ":", "、": ","}
)


def finish_pinyin(text: str) -> str:
    """Latin punctuation, one space after it, and a capital letter to open the line."""
    text = text.translate(PINYIN_PUNCTUATION)
    text = glue_erhua(text)
    text = re.sub(r"\s+([,.!?;:])", r"\1", text)
    text = re.sub(r"([,.!?;:])(?=\S)", r"\1 ", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text[:1].upper() + text[1:] if text else text


# CC-CEDICT likes to open a gloss with a grammar note, e.g. "(after a noun) the reason why".
LEADING_NOTE = re.compile(r"^\((?:[^()]|\([^()]*\))*\)\s+(.+)$")


def tidy_sense(sense: str) -> str:
    """Drop leading grammar notes, or the brackets around a gloss that is all note.

    Notes can stack ("(Tw) (coll.) what?"), so peel until neither rule applies.
    """
    for _ in range(4):
        match = LEADING_NOTE.match(sense)
        if match:
            sense = match.group(1).strip()
        elif sense.startswith("(") and sense.endswith(")") and sense.count("(") == 1:
            sense = sense[1:-1].strip()
        else:
            break
    return sense


def pick_english(meanings: list[str]) -> str:
    """Up to three short senses in dictionary order, joined by a semicolon.

    CC-CEDICT lists one sense per line, so stopping at the first line would ship "to" for
    给 and "ma" for 妈; three lines give "to; for; for the benefit of" and "ma; mom; mother".
    """
    senses: list[str] = []
    for meaning in meanings:
        for sense in meaning.split(";"):
            sense = tidy_sense(sense.strip().strip(","))
            if not sense or sense in senses:
                continue
            if any(noise.lower() in sense.lower() for noise in GLOSS_NOISE):
                continue
            senses.append(sense)
            if len(senses) == 3:
                return "; ".join(senses)
    return "; ".join(senses)


def load_vocabulary(complete: Path) -> list[dict]:
    with complete.open(encoding="utf-8") as handle:
        raw = json.load(handle)
    print(f"vocabulary: {len(raw)} raw entries in {complete.name}")

    entries: dict[tuple[str, str], dict] = {}
    numeric_pinyin = 0
    for item in raw:
        levels = []
        for tag in item.get("level", []):
            match = LEVEL_TAG.match(tag)
            if match:
                # HSK 3.0 keeps 7-9 as one "new-7" band, so the tag is already 1-7.
                levels.append(int(match.group(1)))
        if not levels:
            continue  # old-HSK-only word
        level = min(levels)

        hanzi = (item.get("simplified") or "").strip()
        if not hanzi:
            continue

        for form in item.get("forms", []):
            pinyin = (form.get("transcriptions", {}).get("pinyin") or "").strip()
            if not pinyin:
                continue
            if NUMERIC_PINYIN.search(pinyin):
                numeric_pinyin += 1
                continue  # the app only ships tone-marked pinyin
            pinyin = glue_erhua(pinyin)
            english = pick_english(form.get("meanings", []))
            if not english:
                continue
            key = (hanzi, normalize_pinyin(pinyin))
            existing = entries.get(key)
            if existing is None or level < existing["level"]:
                entries[key] = {
                    "hanzi": hanzi,
                    "pinyin": pinyin,
                    "english": english,
                    "level": level,
                }

    print(f"vocabulary: dropped {numeric_pinyin} numeric-pinyin forms")
    words = sorted(entries.values(), key=lambda w: (w["level"], w["hanzi"], w["pinyin"]))
    print(f"vocabulary: {len(words)} unique (hanzi, pinyin) entries")
    return words


def download(url: str, target: Path) -> None:
    if target.exists():
        return
    target.parent.mkdir(parents=True, exist_ok=True)
    print(f"download: {url}")
    urllib.request.urlretrieve(url, target)  # noqa: S310 - fixed, development-time URL


def ensure_tatoeba() -> list[tuple[str, str]]:
    import opencc

    for name, url in TATOEBA_FILES.items():
        download(url, DATA_DIR / name)

    def rows(name: str) -> list[list[str]]:
        with bz2.open(DATA_DIR / name, "rt", encoding="utf-8") as handle:
            return [line.rstrip("\n").split("\t") for line in handle]

    mandarin = {parts[0]: parts[2] for parts in rows("cmn_sentences.tsv.bz2") if len(parts) > 2}
    links = [(parts[0], parts[1]) for parts in rows("cmn-eng_links.tsv.bz2") if len(parts) > 1]
    wanted = {english_id for cmn_id, english_id in links if cmn_id in mandarin}
    print(
        f"tatoeba: {len(mandarin)} Mandarin sentences, {len(links)} links, "
        f"{len(wanted)} distinct English translations"
    )

    english = {
        parts[0]: parts[2]
        for parts in rows("eng_sentences.tsv.bz2")
        if len(parts) > 2 and parts[0] in wanted
    }

    # Tatoeba writes Mandarin in whichever script the contributor used; the app
    # teaches simplified characters, so convert once here instead of discarding most
    # of the corpus.
    converter = opencc.OpenCC("t2s")
    pairs: list[tuple[str, str]] = []
    for cmn_id, english_id in links:
        mandarin_text = mandarin.get(cmn_id)
        english_text = english.get(english_id)
        if mandarin_text and english_text:
            pairs.append((converter.convert(mandarin_text), english_text))
    print(f"tatoeba: {len(pairs)} Mandarin-English pairs")
    return pairs


def hanzi_length(sentence: str) -> int:
    return len(HANZI.findall(sentence))


def acceptable_sentence(sentence: str, english: str) -> bool:
    if not english:
        return False
    length = hanzi_length(sentence)
    if length < 4 or length > 25:
        return False
    if sentence[-1] not in SENTENCE_END:
        return False
    if LATIN.search(sentence) or DIGIT.search(sentence):
        return False
    if TRADITIONAL_MARKERS.search(sentence):
        return False
    return not any(word in sentence for word in SENTENCE_BLOCKLIST)


def sentence_pinyin(tokens: list[str]) -> str:
    """Tone-marked pinyin with a space between words and punctuation glued to its word."""
    from pypinyin import Style, lazy_pinyin

    chunks: list[str] = []
    for token in tokens:
        if not token.strip():
            continue
        if HANZI.search(token):
            chunks.append(" ".join(lazy_pinyin(token, style=Style.TONE)))
        else:
            chunks.append(token)

    text = " ".join(chunk for chunk in chunks if chunk)
    return finish_pinyin(text)


def word_pinyin_in_sentence(word: str) -> str:
    from pypinyin import Style, lazy_pinyin

    return " ".join(lazy_pinyin(word, style=Style.TONE))


def select_examples(
    words: list[dict], pairs: list[tuple[str, str]]
) -> dict[tuple[str, str], dict]:
    import jieba

    jieba.setLogLevel(60)

    by_hanzi: dict[str, list[dict]] = {}
    vocab_level: dict[str, int] = {}
    for word in words:
        by_hanzi.setdefault(word["hanzi"], []).append(word)
        previous = vocab_level.get(word["hanzi"])
        if previous is None or word["level"] < previous:
            vocab_level[word["hanzi"]] = word["level"]

    best: dict[tuple[str, str], tuple[float, int, dict]] = {}
    for index, (mandarin, english) in enumerate(pairs):
        if index and index % 10000 == 0:
            print(f"  scanned {index}/{len(pairs)} pairs, {len(best)} words matched")
        if not acceptable_sentence(mandarin, english):
            continue
        tokens = [token for token in jieba.cut(mandarin, HMM=False) if token.strip()]
        targets = {token for token in tokens if token in by_hanzi}
        if not targets:
            continue

        content = [token for token in tokens if HANZI.search(token)]
        length = hanzi_length(mandarin)
        for target in targets:
            pinyin_here = normalize_pinyin(word_pinyin_in_sentence(target))
            for word in by_hanzi[target]:
                if normalize_pinyin(word["pinyin"]) != pinyin_here:
                    continue  # polyphonic word read differently here
                ceiling = word["level"] + 1
                others = [token for token in content if token != target]
                if others:
                    easy = sum(1 for token in others if vocab_level.get(token, 99) <= ceiling)
                    ratio = easy / len(others)
                else:
                    ratio = 1.0
                score = ratio - 0.01 * length
                key = (word["hanzi"], normalize_pinyin(word["pinyin"]))
                current = best.get(key)
                if current is None or score > current[0] or (
                    score == current[0] and length < current[1]
                ):
                    best[key] = (
                        score,
                        length,
                        {
                            "hanzi": mandarin,
                            "pinyin": sentence_pinyin(tokens),
                            "english": english,
                        },
                    )

    print(f"tatoeba: {len(best)} of {len(words)} words gained an example")
    return {key: value[2] for key, value in best.items()}


# Glosses the build truncates into nonsense, pinned by hand. CC-CEDICT lists the everyday
# sense after the three a word keeps: 别 leads with "to leave; to part (from)" while HSK 1
# means the imperative "don't", and 差 keeps "different; wrong" while cutting "not up to
# standard", the sense behind 很差. Keyed by (hanzi, normalized pinyin).
PINNED_GLOSSES: dict[tuple[str, str], str] = {
    ("别", "bié"): "don't (do sth); other; to part (from)",
    ("差", "chà"): "different; wrong; not up to standard",
    ("上", "shàng"): "up; above; on",
}

# Examples the token match cannot get right, pinned by hand. A word can be one jieba
# token and still carry another sense in the sentence: 不过 in "我不过生日" is 不 + 过
# (to celebrate), not the adverb "only"; 别 in "别听她的" is the imperative "don't",
# not "to part". Keyed by (hanzi, normalized pinyin); None means the word ships with
# no example rather than with a misleading one.
PINNED_EXAMPLES: dict[tuple[str, str], dict | None] = {
    ("不过", "bù guò"): {
        "hanzi": "他不过是个孩子。",
        "pinyin": "Tā bù guò shì gè hái zi.",
        "english": "He is but a child.",
    },
    # Tatoeba links this sentence to "I can never forget my hometown", which it does
    # not say; the Chinese is a clean example of 不由得, so the translation is ours.
    ("不由得", "bù yóu de"): {
        "hanzi": "不由得想起了故乡。",
        "pinyin": "Bù yóu de xiǎng qǐ le gù xiāng.",
        "english": "I couldn't help thinking of my hometown.",
    },
    ("别", "bié"): {
        "hanzi": "别听她的。",
        "pinyin": "Bié tīng tā de.",
        "english": "Don't listen to her.",
    },
    ("差", "chà"): {
        "hanzi": "我的英语真的很差。",
        "pinyin": "Wǒ de yīng yǔ zhēn de hěn chà.",
        "english": "My English is really bad.",
    },
    # 上 in "穿上衣服" is the directional complement, not "up; above; on".
    ("上", "shàng"): {
        "hanzi": "书在桌子上。",
        "pinyin": "Shū zài zhuō zi shàng.",
        "english": "The book is on the table.",
    },
    # 步 in "散了步" is bound to 散; "前进两步" shows the step itself.
    ("步", "bù"): {
        "hanzi": "前进两步。",
        "pinyin": "Qián jìn liǎng bù.",
        "english": "Advance two steps.",
    },
    # The corpus has no sentence that uses these words in the sense their gloss gives.
    ("第", "dì"): None,
    ("报", "bào"): None,
    ("口", "kǒu"): None,
    ("子", "zi"): None,
}


def merged(words: list[dict], examples: dict[tuple[str, str], dict]) -> list[dict]:
    output = []
    for word in words:
        key = (word["hanzi"], normalize_pinyin(word["pinyin"]))
        entry = dict(word)
        if key in PINNED_GLOSSES:
            entry["english"] = PINNED_GLOSSES[key]
        example = PINNED_EXAMPLES[key] if key in PINNED_EXAMPLES else examples.get(key)
        if example:
            entry["example"] = example
        output.append(entry)
    return output


def report(entries: list[dict], path: Path) -> None:
    level_name = {level: f"HSK {level}" for level in range(1, 7)} | {7: "HSK 7-9"}
    size = path.stat().st_size
    print()
    print("=== Word counts by level (entries / distinct hanzi) ===")
    total = 0
    for level in range(1, 8):
        group = [entry for entry in entries if entry["level"] == level]
        total += len(group)
        distinct = len({entry["hanzi"] for entry in group})
        print(f"  {level_name[level]}: {len(group)} entries, {distinct} hanzi")
    print(f"  total: {total} entries")
    print()
    print("=== Words with an example sentence ===")
    with_example = 0
    for level in range(1, 8):
        group = [entry for entry in entries if entry["level"] == level]
        covered = sum(1 for entry in group if entry.get("example"))
        with_example += covered
        share = 100.0 * covered / len(group) if group else 0.0
        print(f"  {level_name[level]}: {covered}/{len(group)} ({share:.1f}%)")
    share = 100.0 * with_example / len(entries) if entries else 0.0
    print(f"  overall: {with_example}/{len(entries)} ({share:.1f}%)")
    print()
    print("=== File ===")
    print(f"  {path} - {size:,} bytes ({size / 1024 / 1024:.2f} MiB)")
    print()
    print("=== 15 random entries ===")
    rng = random.Random(42)
    for entry in rng.sample(entries, min(15, len(entries))):
        print(json.dumps(entry, ensure_ascii=False))


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description="Build hsk_vocab.json for the app.")
    parser.add_argument("--no-examples", action="store_true", help="skip Tatoeba entirely")
    args = parser.parse_args()

    complete = ensure_hsk_data()
    words = load_vocabulary(complete)

    examples: dict[tuple[str, str], dict] = {}
    if not args.no_examples:
        examples = select_examples(words, ensure_tatoeba())

    entries = merged(words, examples)
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT.open("w", encoding="utf-8") as handle:
        json.dump(entries, handle, ensure_ascii=False, separators=(",", ":"))
    report(entries, OUTPUT)
    return 0


if __name__ == "__main__":
    sys.exit(main())

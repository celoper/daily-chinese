# Building the vocabulary

`build_vocab.py` turns three open data sets into the one file the app ships:

```
app/src/main/assets/hsk_vocab.json
```

The script is repeatable. Sources are cached in `tools/.data/`, and a rerun with the same
cache produces a byte-identical file (SHA-256 `0e7cb205...278853` for the current data).

## Requirements

Python 3.10 or newer, plus:

```bash
pip install jieba pypinyin opencc-python-reimplemented
```

`git` is used when available to clone the word list repository; otherwise the script falls
back to downloading `complete.json` directly. Network access is only needed the first time,
or after deleting `tools/.data/`.

## Usage

```bash
python tools/build_vocab.py              # words plus Tatoeba examples
python tools/build_vocab.py --no-examples   # words only, for a quick check
```

The run prints the word counts per level, the example coverage per level, the file size,
and 15 randomly sampled entries (seeded, so the sample is the same every run).

On Windows, set `PYTHONIOENCODING=utf-8` if the console cannot print hanzi.

## Sources

| File | Source | License |
| --- | --- | --- |
| `tools/.data/complete-hsk-vocabulary/complete.json` | https://github.com/drkameleon/complete-hsk-vocabulary | MIT |
| `tools/.data/cmn_sentences.tsv.bz2` | https://downloads.tatoeba.org/exports/per_language/cmn/ | CC BY 2.0 FR / CC0 |
| `tools/.data/cmn-eng_links.tsv.bz2` | same export, sentence links | CC BY 2.0 FR / CC0 |
| `tools/.data/eng_sentences.tsv.bz2` | https://downloads.tatoeba.org/exports/per_language/eng/ | CC BY 2.0 FR / CC0 |

See `../DATA_LICENSES.md` for attribution and the transformation applied to the sentences.

## Vocabulary rules

- Only HSK 3.0 tags are used (`new-1` ... `new-7`); a word tagged with several levels gets
  the lowest one. Words that only carry old-HSK tags are dropped.
- The HSK 7-9 band is stored as level `7`; the app labels it "HSK 7-9".
- One entry per `(hanzi, pinyin)` pair, so polyphonic words keep both readings: 行 háng and
  行 xíng, 了 le and liǎo, 长 cháng and zhǎng, 还 huán and hái, 重 chóng and zhòng.
- Pinyin must be tone-marked; CC-CEDICT forms written with tone numbers are dropped.
  Erhua is glued on (`nǎr` instead of `nǎ r`).
- The English gloss is up to three short senses in dictionary order, joined with `; `.
  Classifier notes (`CL:...`) and cross-reference notes (`variant of...`, `see also...`) are
  removed, and a leading grammar note is peeled off its gloss (`(coll.) what?` becomes
  `what?`; notes can stack, as in `(Tw) (coll.) what?`). An entry with no usable gloss is
  dropped.
- Entries are sorted by level, then hanzi, then pinyin.

## Example sentence rules

A Tatoeba pair is considered only when the Mandarin side:

- has 4 to 25 hanzi;
- ends with `。`, `！`, `？`, or `…`;
- contains no Latin letters and no digits;
- contains no traditional-only characters (sentences are converted with OpenCC `t2s`,
  and this check catches anything the converter left behind);
- contains none of the blocked words: foreign names, profanity, and political or religious
  topics that do not belong in a vocabulary widget.

The English side must be non-empty.

Words are matched with jieba, on token boundaries rather than substrings, so 学生 never
matches inside 大学生 by accident. A sentence is rejected for a word when pypinyin gives
the word a different reading there, which keeps 行 háng away from sentences that say xíng.

Each candidate pair scores:

```
score = share_of_other_tokens_at_or_below (word level + 1) - 0.01 * hanzi_length
```

So a short sentence made of words the learner probably knows wins. Ties go to the shorter
sentence. The best sentence per word is kept; words with no candidate get no `example` key
at all, and the widget simply shows less. No sentence is ever written by hand or generated.

Sentence pinyin is produced with pypinyin (`Style.TONE`) per jieba token, with the first
letter capitalized and Latin punctuation, e.g. `这是谎言！` becomes `Zhè shì huǎng yán!`.

## Output

```json
{"hanzi":"谎言","pinyin":"huǎng yán","english":"lie","level":7,
 "example":{"hanzi":"这是谎言！","pinyin":"Zhè shì huǎng yán!","english":"That's a lie!"}}
```

`example` is absent when no Tatoeba sentence qualified. Entries are written compactly
(`separators=(',', ':')`, no ASCII escaping) to keep the asset at 2.11 MiB.

## What the current data looks like

```
complete.json:            11470 raw entries
numeric-pinyin dropped:      10
unique (hanzi, pinyin):   11315
Tatoeba pairs scanned:    78127
words with an example:     7176 (63.4%)
output:              2,212,991 bytes (2.11 MiB)
```

| Level | Entries | Distinct hanzi | With example |
| --- | --- | --- | --- |
| HSK 1 | 572 | 506 | 425 (74.3%) |
| HSK 2 | 795 | 747 | 668 (84.0%) |
| HSK 3 | 983 | 952 | 864 (87.9%) |
| HSK 4 | 1009 | 969 | 823 (81.6%) |
| HSK 5 | 1089 | 1056 | 819 (75.2%) |
| HSK 6 | 1170 | 1123 | 803 (68.6%) |
| HSK 7-9 | 5697 | 5599 | 2774 (48.7%) |

## Known gaps

- The per-language Tatoeba exports carry no sentence IDs or author names, so the bundled
  examples cannot be traced back to an individual contributor. Rebuild from the
  sentence-level export if that matters for distribution.
- Matching is token based, so a sentence for a two-character word is only found when jieba
  segments it as that word; rarer words therefore have thinner example coverage.
- Coverage of HSK 7-9 is 48.7%. The alternative was stretching the filters and shipping
  awkward sentences, which would teach the wrong thing.
- A word is matched by its characters and reading, not by which sense its English gloss
  names, so a word with several senses can be paired with a sentence that uses another one
  (大夫 is listed as the imperial title `dà fū`, but most Tatoeba sentences use the doctor
  reading). Entries are kept because the extra reading is still worth seeing.
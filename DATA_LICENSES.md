# Data licenses

Daily Chinese Word ships a snapshot of three openly licensed bodies of data. Nothing is
downloaded at runtime; the app has no internet permission. Each source keeps its own
license, and the bundled `app/src/main/assets/hsk_vocab.json` is a derivative of all three.

| Source | What it provides | License |
| --- | --- | --- |
| [Complete HSK Vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary) | which words belong to which HSK 3.0 level | MIT |
| [CC-CEDICT](https://cc-cedict.org) | English definitions and tone-marked pinyin | CC BY-SA 4.0 |
| [Tatoeba](https://tatoeba.org) | example sentences, their pinyin, and their English translations | mostly CC BY 2.0 FR, some CC0 |

The source snapshot was taken in March 2026. Rebuilding the file with `tools/build_vocab.py`
fetches the then-current data from the same three sources.

## 1. Complete HSK Vocabulary (MIT)

Used for: the HSK 3.0 word list and each word's level, read from the repository's `new-`
tags. Only the word list and its level tags are used; the English glosses and pinyin come
from CC-CEDICT.

```
MIT License

Copyright (c) 2026 Yanis Zafirópulos

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## 2. CC-CEDICT (CC BY-SA 4.0)

Used for: the English definition of each word and its pinyin. The build keeps at most three
short senses per word, drops classifier notes ("CL:...") and cross-reference notes
(“variant of...”), and keeps tone marks rather than tone numbers.

CC-CEDICT is compiled by MDBG and distributed under the Creative Commons
Attribution-ShareAlike 4.0 International license:
https://creativecommons.org/licenses/by-sa/4.0/

Because the bundled JSON contains a transformed subset of CC-CEDICT, that data remains
under CC BY-SA 4.0 and may be reused under the same terms. Sharing the file is fine;
attribution is this document plus the CC-CEDICT link.

## 3. Tatoeba (CC BY 2.0 FR, some CC0)

Used for: one example sentence per word where a suitable sentence exists. Each sentence is
a real Tatoeba sentence; no sentence was written or machine-translated for this app. Words
without a suitable sentence simply have no example. The one exception in the shipment is
the English line for 不由得, corrected by hand because its Tatoeba link says the opposite
of what the Chinese sentence means (see below).

Sentences in the build are selected from the Mandarin and English exports and are matched
to words with jieba segmentation. One transformation is applied: sentences written in
traditional characters are converted to simplified characters with OpenCC, because the
bundled words are simplified. The sentence text is otherwise unchanged.

### Examples pinned by hand

jieba can match the characters of a word without matching its sense: 不过 is one token in
"我不过生日", where it is really 不 + 过 (to celebrate), and 别 in "别听她的" is the
imperative "don't", not "to part". The generator cannot see that, so `PINNED_EXAMPLES`
in `tools/build_vocab.py` overrides the automatic choice where it went wrong. 不过, 别,
差, 上 and 步 get a sentence that shows the sense the card teaches; 第, 报, 口 and 子 ship
with no example, because the corpus has no sentence that uses them in that sense; 不由得
keeps its Tatoeba sentence with a corrected translation, which is the one English line in
the file written here rather than by a Tatoeba contributor.

`PINNED_GLOSSES` in the same file overrides three CC-CEDICT glosses: 别, 差 and 上, where
the build keeps the first three senses and the one HSK teaches comes later ("don't",
"not up to standard", "on"). Those three glosses are written here; every other gloss in
the file is CC-CEDICT's.

Tatoeba sentences are contributed by individual volunteers and are mostly licensed
CC BY 2.0 FR (https://creativecommons.org/licenses/by/2.0/fr/), with a subset released
as CC0. Attribution: Tatoeba contributors, https://tatoeba.org.

### What this build does not track

The per-language Tatoeba exports used here do not carry sentence IDs or author names, so
the bundled file cannot point back to an individual sentence or contributor. This is fine
for personal use, which is what the app is for. Anyone redistributing the data further
should rebuild with the sentence-level export and attach each sentence's ID and author.

## 4. Artwork

The two ink landscapes behind the widget are not third-party works. They were made by the
owner of this project with AI image tools and supplied for the app; no stock library,
photographer, or illustrator holds rights in them, and no attribution is owed. Each original
ships in two crops, with the backdrop alpha applied at build time:

| File | Size | Used by | Alpha |
| --- | --- | --- | --- |
| `bg_ink_sun.webp` | 979x551 | four by two, and the tall card (centre-cropped) | 0.30 |
| `bg_ink_sun_band.webp` | 979x260 | four by one | 0.30 |
| `bg_ink_mist.webp` | 979x551 | four by two, and the tall card | 0.28 |
| `bg_ink_mist_band.webp` | 979x260 | four by one | 0.28 |

All four live in `app/src/main/res/drawable-nodpi/`; the drop is 8-bit WebP at quality 82
and 50, 31, 16 and 12 KB. "Sun" is the 720x360 ink landscape with the small red sun, "mist"
the 720x404 pale crane-and-mountain one; the widget shows one at a time and they alternate
with the word. A third upload — a 570x570 photograph of a framed cherry-blossom painting in a
room — was used to draft a crop and then dropped at the owner's request; nothing of it is in
the app. The 0.28 on the mist pair is not taste: its sky is nearly white, and 0.30 dropped the
two small lines under 4.5:1 (measured 4.39/4.33).

If the app ever ships to a store, the generated artwork needs to comply with that store's
policy on synthetic media, which is a question for the distributor rather than a license
question.

## The app itself

The Kotlin code, Compose settings screen, and Glance widget are not derived from any of
the sources above and are not covered by their licenses. The artwork above is the only
bundled asset with no third-party license at all, and it is the project's own.
# Product

## One line

A home screen widget that keeps one Mandarin word in front of you, and changes it on a
rhythm you choose.

## Who it is for

One person: the owner of the phone, studying Mandarin on their own, somewhere around HSK
1 to 3. They will not open a study app, but they unlock their phone dozens of times a day.
The widget meets them there.

## The problem

Vocabulary apps ask for a session: open, review, answer, close. That is a decision every
time, and the decision is where the habit dies. A word that simply appears, already on the
screen, costs nothing to notice.

## The core loop

1. Glance at the home screen, read a word.
2. Tap it and the same word opens larger, over a dimmed home screen, with its example. If it is
   not the one you want, tap the panel and get another; the widget behind follows. Tap the
   backdrop to go back to the home screen. No buttons on either surface.
3. If it is the rhythm or the levels, tap the level badge in the corner and change them.
4. Come back later; the word has moved on by itself.

There is no streak, no score, no reminder. The only feedback is the word.

## Principles

- **The home screen is the product.** The app is a settings screen, nothing more. If a
  feature needs a session, it does not belong here.
- **The character leads.** Hanzi is the largest thing in the widget and never truncates.
  Pinyin and English exist to make the character readable, not to compete with it.
- **Silence is a feature.** No notifications, no badges, no nudges. The word changes
  because time passed, not because the app demanded attention.
- **Offline by construction.** No INTERNET permission at all, so the app cannot phone home
  even by accident. The vocabulary is a bundled asset. The only permissions in the merged
  manifest are WorkManager's install-time normal ones, none of which opens a socket.
- **Change is immediate.** Ticking a level or changing the interval repaints the widget
  on the spot. Waiting for the next refresh would feel broken.

## In scope

- One word at a time, with hanzi, pinyin, English, and an example sentence where the data
  has one.
- HSK 3.0 levels 1 to 6 and the 7-9 band, filterable, at least one always on.
- Six intervals from 30 minutes to a day, with the 24 hour option landing on local midnight.
- Four responsive widget shapes: character only, character with reading, the band — the full
  entry turned on its side, one row or two, with the sentence beside the word — and the tall
  poster, with the word centred and the sentence along the bottom.
- One tap in settings places the widget on the home screen at its intended size, four cells
  wide and one row tall, instead of a drag out of the launcher's picker.
- A swap that never opens the app — the card itself, at every size, with no button to find —
  and a separate, small door into settings, the level chip in the corner.
- Light and dark, Material You where Android offers it.

## Out of scope, on purpose

- Quizzes, spaced repetition scheduling, scores, streaks.
- Audio, handwriting, stroke order.
- Accounts, sync, cloud backup.
- Sentence search, favourites, a browse-the-dictionary screen.
- Any permission the app itself must ask for. No INTERNET, no storage, no location, no
  notifications; WorkManager's normal install-time permissions are the only exception and
  never prompt.

## Assumptions

The brief fixed the stack, the data sources, and the widget behaviour. Where it did not
decide, these are the calls that were made, and why:

- **ASSUMPTION: one person, one phone.** No multi-profile handling, no per-widget
  settings. All widget copies share the same word and the same Next counter, which is
  coherent for a personal widget and wrong for a shared device.
- **ASSUMPTION: English is the only interface language.** The brief asked for English
  strings; a Chinese UI would compete with the content and a translated UI is not
  needed by the one user.
- **ASSUMPTION: 30 minutes is short enough, a day is long enough.** A shorter interval
  turns the widget into a slot machine; longer makes it furniture.
- **ASSUMPTION: an example is better than none, but only when it is real.** Coverage of
  63.4% overall and 48.7% for HSK 7-9 was accepted rather than inventing sentences.
- **ASSUMPTION: the widget should arrive full width.** A four-cell, two-row widget is the
  default because a home screen row is what the eye lands on; anyone who wants it smaller can
  shrink it, and the layout drops the example before it drops the character.
- **ASSUMPTION: settings can be a single scrolling column.** Six levels, six intervals,
  one toggle, one credits row. Tabs or sub-screens would be structure without content.

## What success looks like

- The widget is on the home screen after a week, still.
- The word is read without opening anything.
- Changing levels is two taps and takes effect while the finger is still there.
- Nobody ever sees a spinner, a permission dialog, or an error about the network.

## Failure states

- No level selected (only reachable if the data is corrupt): the widget says "Select an
  HSK level in settings" and the whole surface opens settings.
- A word with no example, or examples switched off: the widget shows a bigger character,
  centred in the card, and more of the meaning instead of an empty right half.
- The vocabulary asset fails to load: the widget shows the same empty state rather than a
  crash. Settings still work.

## Content policy

Words: HSK 3.0, new list only, lowest level wins, polyphonic readings kept as separate
entries. Sentences: Tatoeba only, 4 to 25 characters, no Latin script, no digits, no
foreign names, no profanity, no political or religious topics. A word without a sentence
that passes those filters gets no example.
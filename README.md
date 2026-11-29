# Daily Chinese Word

A home screen widget that teaches one Mandarin word at a time. Hanzi, pinyin, English, and,
wherever the widget finds room for it, an example sentence from Tatoeba. Everything is bundled
in the APK: no network calls, no accounts, nothing to sign in to.

The app itself is only a settings screen. The widget does the work.

## The widget

The widget arrives four cells wide and one row tall, which is the full width of a four column
launcher in the least room it needs to be useful: word and sentence side by side on one line.
Sizes are responsive, so it shows more as it grows, and stretched to two rows it keeps that same
band and spends the new height on type rather than on a second composition.

| Size | Shows |
| --- | --- |
| Narrow, 2 cells (2x2) | level chip in the top corner, then hanzi, pinyin and one line of English, all three centred under it; the card swaps the word, the chip opens settings |
| One row, 4 cells (4x1) | the word column, the hairline and the sentence column on one line; the level badge floats in the corner over the text instead of taking a column of its own, and the sentence is set two columns of every four, its type growing or shrinking with its own length, so a short sentence is large and a long one drops a step instead of being cut |
| Wide, 4 cells by 2 rows (a full screen width) | the same band as one row, with the height spent on type: the same word column, hairline and sentence column, set larger (character up to 40 sp, sentence up to 24 sp); with no sentence the word takes the whole card at 52 sp |
| Tall, 3 rows or more | a poster: the character centred in the card, horizontally and vertically, with its pinyin and English under it, and the example sentence full width along the bottom under a hairline; with no sentence the block sits in the middle of the whole card; the type follows the height, the character from 44 sp to 60 sp and the sentence from 28 sp to 38 sp |

| Where things live | |
| --- | --- |
| The big view | the whole card, on every size: it lifts the same word onto a panel over the launcher, which stays undimmed |
| The next word | the panel itself, once open: a tap anywhere on it steps forward, with no button to aim at |
| Settings | the level chip, on every size — the only thing in a card that is not the word |
| Two cells or less, and the tall card | the chip floats in the card's top corner, taking no lane of its own, so the word block below it is centred and not pushed down |

- **The card opens the big view.** A tap anywhere except the chip lifts
  the same word onto a panel: the HSK badge, the character at up to 96 sp, pinyin, meaning, and
  the example sentence under a hairline. Nothing on either surface is a button: the panel is
  the next word, so a tap on it steps forward and repaints the widget behind, and a tap on the
  backdrop or Back closes it. The level chip is still the way into settings, and still the
  only small target on the card.
- The level chip shows one number: 1 to 6 for HSK 1-6, `7+` for the combined HSK 7-9 band. A
  screen reader hears "HSK level 3" or "HSK levels 7 to 9".
- The card never opens the settings screen; the chip is the only tap that does.
- The settings screen follows the phone: Material You on Android 12+, the app's ink-and-jade
  palette below that. The widget is always the dark one, whatever the phone is set to, because
  an ink painting sits behind the word and a light ground turns it grey.
- Four by one, four by two and the tall card carry a painting; one cell and two cells wide
  stay plain, where a backdrop would be a stain behind the only word on the card.
- There are two of them, and they take turns with the word: every new word brings the other
  painting, and repainting the same word (a settings change) keeps the one on screen.
- Hanzi is never truncated; secondary lines are ellipsized instead.
- If no word can be shown, the widget says so and offers a tap through to settings.
- The widget repaints when the app is opened and after an app update, so a widget left behind
  by a killed process corrects itself instead of waiting for the next scheduled change.

## Settings

| Setting | Options | Default |
| --- | --- | --- |
| HSK levels | 1, 2, 3, 4, 5, 6, 7-9 (at least one) | 1, 2, 3 |
| Change word every | 30 min, 1 h, 3 h, 6 h, 12 h, 24 h | 3 h |
| Show example sentence | on / off | on |

Under **Home screen**, **Add widget** pins the widget to the home screen in one tap: Android
places it at the size it asks for, four cells by two, instead of making the user drag it out of
the picker. The row is hidden on launchers that do not support pinning.

Changes are written to DataStore and the widget follows them at once: its composition
collects a flow of settings plus word, so a settings change repaints the widget even while it
is sitting on the home screen. The choice of interval also reschedules the next refresh.

## Screenshots

Taken on an emulator (1080x2400, Android 16) with the app's default settings.

| One row, sun painting | One row, mist painting |
| --- | --- |
| ![One row: ink mountains and a red sun behind level chip, word column, hairline, sentence column](docs/shots/widget-one-row.png) | ![The same one row card with the paler mist painting behind the word](docs/shots/widget-one-row-mist.png) |

`widget-medium.png`, `widget-dark.png` and `widget-hsk6.png` still show the flat card from
before the paintings landed; they are re-shot once the human has sized the card by hand.

| Narrow widget (2x2) | Widget picker | Settings screen |
| --- | --- | --- |
| ![Narrow widget: level chip floating in the top corner, hanzi, pinyin and meaning centred below](docs/shots/widget-small.png) | ![The widget's static picker preview, labelled 4 by 2](docs/shots/widget-picker.png) | ![Settings screen](docs/shots/settings.png) |

The one row shot is the same widget dragged down to a single cell of height, on a long sentence:
twenty-one characters of hanzi take two lines at 15 sp, the translation takes two lines and is
complete, and only the reading is cut. A short sentence is set at 16 sp on a single line. The
level badge floats over the corner, so both text columns run to the card's edges; the character
is centred in its column and stays clear of the badge, two characters at 24 sp, three at 20 sp,
four at 15 sp. A tap anywhere on the card opens its big view; the badge itself opens the app.

The wide shot is that same band two cells tall: the columns keep their split and the character
grows with the clearance the floating badge no longer needs, two characters at 40 sp, three at
27, four at 20, and the sentence starts at 24 sp on one line and steps down to 12 to stay
inside two or three. With no sentence to set, the card turns into a poster of the word: 52 sp
for the character, 20 for the reading, 17 for the meaning.

The HSK 6 shot is the settings change in action: ticking HSK 6 and unticking 1 to 3 repaints
the widget on the home screen without reopening anything.

![Widget showing an HSK 6 word](docs/shots/widget-hsk6.png)

The big view, opened by tapping the card: the launcher stays as it is, the word is lifted onto a panel
with the badge in words, the example under a hairline, and one line of instructions. A tap on
the panel is another word; the backdrop closes it. It is an activity with a transparent window
and the panel drawn in Compose, because a widget cannot draw over the launcher itself. Closing
fades the panel out in place over 260 ms, with no slide and no lift, and Back
takes the same path as the backdrop. Opening fades in over 80 ms. The card hands its tap to a
windowless `WordPanelLauncher` first, because the launcher animates any window it opens for it —
a scale up from the widget that lasts about half a second and that an app cannot switch off —
and that scale is what made the overlay look like a box that grows.

| Big view, light | Big view, dark |
| --- | --- |
| ![The big view over a dimmed home screen: HSK 2 badge, 不行 at 76 sp, pinyin, meaning, example under a hairline](docs/shots/widget-panel.png) | ![The same panel in dark theme](docs/shots/widget-panel-dark.png) |

## Build

Requirements: JDK 17 and the Android SDK with platform 37.2. The project was built with
Gradle 9.9.3, AGP 9.5.3, Kotlin 2.4.21, compileSdk 37.2 / targetSdk 37, minSdk 26.

```bash
./gradlew assembleDebug     # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew test              # unit tests, no device needed
./gradlew assembleRelease   # APK: app/build/outputs/apk/release/app-release.apk
```

The release build is minified with R8 and shrinks resources, which brings the APK from
17.1 MB (debug) down to 2.65 MB. Signing is read from `keystore.properties` in the project
root, which is not committed:

```properties
storeFile=C:/Users/Anthony/Files/LearnChinese/keystore/clover.jks
storePassword=…
keyAlias=dailychineseword
keyPassword=…
```

Without that file `assembleRelease` still succeeds and writes `app-release-unsigned.apk`.
The key itself lives outside the project.

A minified build has to be installed and tapped before it counts: Glance builds each
`ActionCallback` from its class name by reflection, so a missing keep rule surfaces as taps
that silently do nothing — `NoSuchMethodException` in logcat, not a build error. The rules
for that are in `app/proguard-rules.pro`.

## How a word is chosen

The word is a pure function of the clock and the settings, not a stored sequence:

```
slot   = now / intervalMs
index  = (Random(slot).nextInt(candidates.size) + nextOffset) mod candidates.size
```

`candidates` is the vocabulary filtered to the selected levels. Every slot therefore has a
stable word that survives reboots, widget re-adds, and app restarts, and the same slot is
shown by every copy of the widget.

Next — a tap on the panel the card opens, at every size — persists `nextOffset` for the current
slot, so it walks forward instead of reshuffling. A new slot also reads what the previous slot
drew and steps past it, so the same word never appears twice in a row. The panel and the Glance
callback call the same `NextWordAction.step`, so there is one definition of "one word forward".

`WordSelection` is a plain object with no Android dependencies; the unit tests cover level
filtering, slot stability, offset wrapping, the no-repeat rule, and the empty case.

## How the refresh is scheduled

The widget never relies on `updatePeriodMillis` (it is set to 0). Instead a self-rescheduling
one-time `WorkManager` job is used, which gives exact placement on the slot grid:

- sub-daily intervals are aligned to epoch multiples of the interval;
- the 24 hour option is aligned to the next local midnight;
- the worker repaints the widget and enqueues the next run as unique work (REPLACE);
- the chain starts when the widget is added, is re-placed when the interval changes, and
  is cancelled when the last widget is removed;
- WorkManager persists the chain across reboots.

## Project layout

```
app/src/main/kotlin/com/dailychineseword/
  MainActivity.kt              settings screen host
  data/HskWord.kt              serializable word and example
  data/VocabularyRepository.kt one-time asset parse, cached in memory
  data/WordSelection.kt        pure word choice (slot + offset + no repeat)
  settings/AppSettings.kt      defaults and the interval menu
  settings/SettingsRepository.kt DataStore, plus the widget's Next offset
  ui/SettingsScreen.kt         Material 3 settings
  ui/theme/Theme.kt            colour schemes and dynamic colour
  ui/WordPanelLauncher.kt      windowless handover, so the launcher has nothing to scale
  ui/PanelPrewarm.kt           loads the word while the panel window is being created
  ui/WordDialogActivity.kt     the big view: panel, next word on tap
  widget/DailyChineseWordWidget.kt  Glance UI, three size tiers
  widget/WordWidgetReceiver.kt  widget lifecycle, starts and stops the schedule
  widget/NextWordAction.kt      one word forward, shared by the panel and the Glance callback
  work/WordSchedule.kt         grid maths and unique work
  work/WordRefreshWorker.kt    repaint, then schedule the next slot
```

```
app/src/main/assets/hsk_vocab.json   the bundled vocabulary
app/src/test/kotlin/...              selection, data, and schedule tests
tools/build_vocab.py                 rebuilds the vocabulary from source data
tools/README.md                      how the data was built and filtered
DATA_LICENSES.md                     attribution for the bundled data
```

## The data

Vocabulary comes from [complete-hsk-vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary)
(MIT), using only the HSK 3.0 `new-` tags, so each word sits at the level its own tag names.
Level 7 is the HSK 7-9 band. Definitions and pinyin come from CC-CEDICT, and example
sentences from Tatoeba. The bundled file holds 11,315 entries, 63.4% of which carry an
example sentence; every example is a real Tatoeba sentence, none is generated.

| Level | Entries | Distinct hanzi | With example |
| --- | --- | --- | --- |
| HSK 1 | 572 | 506 | 425 (74.3%) |
| HSK 2 | 795 | 747 | 668 (84.0%) |
| HSK 3 | 983 | 952 | 864 (87.9%) |
| HSK 4 | 1009 | 969 | 823 (81.6%) |
| HSK 5 | 1089 | 1056 | 819 (75.2%) |
| HSK 6 | 1170 | 1123 | 803 (68.6%) |
| HSK 7-9 | 5697 | 5599 | 2774 (48.7%) |
| Total | 11315 | | 7176 (63.4%) |

The official HSK 3.0 lists 500 / 772 / 973 / 1000 / 1071 / 1140 / 5636 words. The small
differences come from keeping one entry per (hanzi, pinyin) pair, so words with a second
reading (行 háng and xíng) appear twice, and from assigning each word the lowest level it
carries. The JSON is 2.11 MiB.

See [tools/README.md](tools/README.md) for the filtering rules and how to rerun the build.

## Tests

`./gradlew test` runs 22 tests on the JVM:

- `WordSelectionTest` - level filtering, deterministic slots, offset walking, no immediate
  repeat, empty candidates, words without examples;
- `VocabularyDataTest` - the shipped JSON has valid levels, no duplicate hanzi/pinyin pairs,
  tone marks instead of numbers, complete examples, and keeps multiple readings of 行;
- `WordScheduleTest` - interval and midnight alignment, and that a delay is never zero.

`./gradlew lintDebug` reports no issues. The test task takes the vocabulary asset as an
input, so rebuilding the data reruns `VocabularyDataTest` instead of reusing a cached pass.

## Permissions and size

The app asks for no permissions of its own: no INTERNET, no storage, no location, no
notifications. The merged manifest still lists four normal, install-time permissions that
WorkManager contributes and that never prompt: `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED` (so the
schedule survives a reboot), `ACCESS_NETWORK_STATE` and `FOREGROUND_SERVICE`. None of them
gives the app a network connection.

Debug APK 17.1 MB; release APK 2.64 MB (R8 + resource shrinking).

## Licenses

The bundled data is MIT (word lists), CC BY-SA 4.0 (CC-CEDICT definitions), and mostly
CC BY 2.0 FR (Tatoeba sentences). Details, including the traditional-to-simplified
conversion applied to some sentences, are in [DATA_LICENSES.md](DATA_LICENSES.md).

## Known limits

- Verified on an emulator (Android 16, 1080x2400): placing and resizing the widget, the
  picker preview, repainting on every settings change, Next, and the body tap. It has not been
  run on a physical device or on an Android release older than 16.
- That emulator's launcher ignores resize drags sent as synthetic touches, so the widgets in
  these screenshots were placed with the app's own Add widget action; the three-row layout was
  exercised through its tier thresholds and has no screenshot of its own. Wide and narrow
  two-row layouts are photographed.
- The picker preview is a static layout, not a live render: same dark ground, same painting,
  same split as the four by one card, but the word in it is fixed. It is the card drawn in
  [the pin sheet](docs/shots/widget-pin-preview.png).
- The widget ignores the phone's theme on purpose and gives up Material You's wallpaper
  colours; the settings screen still follows both. On Android 11 and older the card's corners
  come from a 28 dp radius on its own background rather than from the launcher's clip.

- On a cold start of a memory-starved emulator the system can freeze the app mid-update and
  leave the widget on its loading spinner; opening the app repaints it. A physical device has
  more headroom, but this was only seen on the emulator.
- Sub-daily intervals align to epoch multiples. In time zones offset by 30 or 45 minutes that
  puts the change a little off the hour; the 24 hour option always lands on local midnight.
- Example coverage for HSK 7-9 is 48.7%: those words are rarer in Tatoeba, and a missing
  example is left out rather than written by hand.

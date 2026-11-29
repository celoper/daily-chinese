# Design

Material 3 is the pinned world here: the brief names Compose Material 3 and Glance Material 3,
so the component shapes, elevation model, and motion are Material's. What is authored below is
the palette, the type ramp, the spacing rhythm, and how a widget fits inside that world.

Surface mode: Operate. The user is glancing and toggling, not reading a story; every choice
favours legibility at arm's length over expression.

## Palette

Ink and jade. Green carries meaning (a word, a next step) without looking like a game; the
ground is warm off-white rather than stark white, which reads calmer under hanzi.

| Role | Light | Dark | Used for |
| --- | --- | --- | --- |
| primary | #2E6A57 | #98D5BB | pinyin, links, the settings screen's filled controls, level accent |
| primaryContainer | #B4F1DA | #15503F | reserved for filled accents |
| secondaryContainer | #CDE8DC | #344C42 | level chip on the widget |
| surface / background | #FBF9F6 | #101412 | widget ground, screen ground |
| onSurface | #1A1C1A | #E2E3DF | the character, headings |
| onSurfaceVariant | #414944 | #C1C9C2 | meanings, hints, secondary text |
| surfaceVariant | #DCE5DE | #414944 | hairline dividers on the widget |
| outlineVariant | #C1C9C2 | #414944 | dividers in settings |

Colour is never referenced as hex at a usage site. The app uses `MaterialTheme.colorScheme`,
the widget uses `GlanceTheme.colors` so it follows the same names.

Material You: on Android 12 and up the settings screen takes the wallpaper palette. The
widget does not — it is pinned to the dark palette on every version. A painting sits behind
the word, and a light ground turns it into a grey smear: the ink was drawn on dark paper and
the card is the only place in the app where the system theme is overruled. Material You's
dynamic colour is given up for the widget with it, because wallpaper tones over a painted
backdrop never matched. The light palette still governs the settings screen, and every
contrast number below is measured against the dark one.


## Type

The app uses the Material 3 type scale as-is: `headlineMedium` for the screen title,
`titleMedium` for section headers, `bodyLarge` for control labels, `bodyMedium` for hints,
`bodySmall` for notes and the license text.

The widget has its own ramp, because it is read at a distance and its space is fixed:

| Element | Narrow (2 cells) | One row (4 cells) | Wide (4 cells, two rows) | Tall (three rows) |
| --- | --- | --- | --- | --- |
| Hanzi | 26-38 sp bold, stepped by height | 24 sp max, stepped by length and by the room the corner badge leaves, 28 sp without the sentence | 40 sp max, stepped by length and by the room the corner badge leaves, 52 sp without the sentence | 36, 44, 52, 60 sp on the height ladder, stepped down further by length |
| Pinyin | 11-12 sp, primary | 11 sp, primary | 14 sp, primary, 20 sp without the sentence | 14-18 sp, primary |
| Meaning | 11-12 sp, one line | 10 sp, up to two lines | 12 sp, up to two lines, 17 sp without the sentence | 13-16 sp, one to three lines |
| Level chip | 11 sp medium | 10 sp medium, dense, floating | 11 sp medium, floating | 11 sp medium |
| Example | — | 10-16 sp hanzi on a ladder by length, 9-11 sp pinyin and English | 12-24 sp hanzi on the same ladder, 11-16 sp pinyin and English, up to three lines | 22-38 sp hanzi on its own ladder by height and length, 13-20 sp pinyin and English, up to three lines |

No surface draws a Next control: the card opens the big view, the panel is the swap, and the
level chip is the only thing on the card that is not the word. A label would repeat what the
surface already does, and on a band or a two cell card it would take the room the character
needs.

Three numbers are fixed by measurement rather than taste. The narrow character steps up with
the height (26, 32, 38 sp) because a 2-cell card stretched to three rows would otherwise leave
a void under three lines of text. The band — one row and four by two — is one composition with
two ladders rather than two layouts: the character is capped at 24 sp on 79 dp of content and
at 40 sp on 186 dp, the sentence at 16 sp and 24 sp, and both read their columns from the same
box model. The tall layout tops out at 60 sp on five rows, 52 on four and 44 on three — where a
four-character word still fits, because the ladder also steps down by length — and its example
climbs with it: 22, 28, 34 and 38 sp, so a three row card sets a sentence twice the size of the
one row card's instead of a 13 sp footnote under a void. The band is the tightest budget in the app —
79 dp of content once the 10 dp padding is taken — so its sentence is sized per word instead
of once for the tier.
The size is searched from 16 sp down and a step is kept only if its lines fit the height that
is there, so the sentence hanzi is never ellipsized, and neither is the translation (up to
three lines at the smallest body size). Over the 7,176 packaged example sentences the ladder
now sets 6,022 at the 16 sp ceiling and 970 at 15 sp; only 129 fall to 10 sp, and those are the
thirty character ones. The same ladder over the 172 dp the sentence had while the badge still
owned a lane set 5,053 at 16 sp and left 1,924 readings ellipsized; with the lane gone it is
1,059, forty five percent fewer, and 925 sentences lose a line. 16 sp on one row and 24 sp on
four by two is the ceiling, because above it the sentence starts competing with the character.
The reading
is the one thing that can be cut: when even the smallest body size cannot hold the whole
pinyin, the sentence keeps its size and the pinyin ellipsizes, because the hanzi and the
translation already say what the sentence means.

The level chip sits in the top-left corner of the card in every tier. In the band it is a badge
that floats over the corner instead of a column of its own: it is drawn on top of the full width
layout, so the word and the sentence both start at the card's edge. It is the densest form of
the chip in the app (10 sp on a 10 dp pill) because it now sits inside the text's field, and its
tap area is padded out to about 38x25 dp so the settings door is not a 20 dp speck. On four by
two the badge keeps the same corner and tap area but is set one step larger (11 sp on an 8x2 dp
pill) because the card under it grew. On the tall card it floats for the same reason the badge
does: sat in the column it would take a lane and push the word block down by half its height,
which reads as off-centre on a card whose whole point is that the word is in the middle.

The band splits its columns two to four rather than evenly: the character column takes a third
of what is left after the hairline, the sentence takes the rest — 114 dp and 222 dp on a 373 dp
card. The character pays for that with size, and it also has to stay out of the badge's way: it
is centred in its column, so 28 dp of clearance on each side is the price of a floating badge
on one row. That leaves 24 sp for two characters, 20 for three, 15 for four. Four by two is the
same 373 dp wide and the same split, but the character sits far below the corner instead of
under the badge, so it gives up 18 dp a side instead of 28 and the column stops binding where
the ceiling is: two characters reach 40 sp, three take 27, four 20. Without a sentence the
character takes the whole card — 28 sp on one row and 52 sp on four by two, with the reading at
11 and 20 sp and the meaning at 10 and 17 sp, all centred.

Tapping the card body opens the big view and the level chip opens the app, in every tier. The
chip is deliberately the only small target: reading the word is what a reader does a dozen
times a day and setting the levels is what they do once, so the frequent action gets the whole
card and the rare one gets the corner. Nothing else on a card is tappable, so there is no
button to look for and nothing to read before tapping.

### The big view

A tap on the card opens the same word on a panel over the launcher: an activity whose window is
transparent, with the panel drawn in Compose because a widget cannot paint over the home screen.
Nothing is painted behind it. The wallpaper and the widgets stay exactly as they were, undimmed,
so the panel has to hold its own edge: tonal surface, 28 dp radius, 16 dp shadow, on its own
width capped at 420 dp. The area around it is still the close target; it is simply invisible,
and it carries no ripple: a Material press on an invisible full-screen box paints a dark
veil across the whole screen for the length of the press, which is what a flicker at the
start of the close turned out to be.

The panel fades as one layer: a glimpse in over 80 ms, out over 260 ms, and never in motion.
A window transition would slide the whole surface away from under the finger,
so `overrideActivityTransition` (or `overridePendingTransition` below API 34) turns the system
animation off and the fade is drawn in Compose. Taps are ignored once the fade out starts, and
Back takes the same path as the backdrop.

Two details keep the close from flashing dark. The system keeps a snapshot of the task for its
closing transition, and a snapshot of a transparent window is black wherever the window is
empty, so the activity turns screenshots off (`setRecentsScreenshotEnabled(false)`, API 33).
The window also lives two frames past the end of the fade before it finishes, so it is removed
when it is already fully transparent, not in the same frame its last pixel went out.

Opening needed one more piece. A tap that comes from the launcher makes the launcher play its
own app-launch animation on the window being opened: a scale up from the widget that runs about
520 ms after the activity is already displayed, and that no manifest flag or transition
override turns off (measured: transition 03.272, displayed +180 ms 03.449, launcher animation
start 03.493, finished 04.015). Drawing the overlay during that window is what made it look like a
box that grows. So the card hands its tap to `ui.WordPanelLauncher` — a windowless activity
whose window the launcher is welcome to animate, because there is nothing in it to see — which
starts `WordDialogActivity` from inside the app and finishes. The panel is now opened by us,
where `overrideActivityTransition(0, 0)` holds, and the fade in is the only motion.

A tap starts a cold process, and the panel cannot draw until it knows its word. Left to load
after the first frame, that wait landed 400-900 ms after the fade had finished: the launcher
dimmed, then the panel turned up late (measured cold open, tap to panel 2.1 s). `PanelPrewarm`
now starts the vocabulary and the settings snapshot in `WordPanelLauncher`, during the ~500 ms
the dialog spends composing, so the panel has its word on its very first frame. Remaining cold
cost on the AVD is the process start and Compose's first composition; a warm tap shows the
window in about 180 ms.

| Panel element | Spec |
| --- | --- |
| Panel | 28 dp corners, screen width minus 20 dp a side, at most 420 dp wide, `surface` ground, 3 dp tonal and 16 dp shadow elevation, 26 x 24 dp inside |
| Badge | the chip's colour roles in words: `HSK 2`, `HSK 7–9`, 12 sp medium on `secondaryContainer` |
| Character | 96 sp for one character, 76 for two, 58 for three, 46 for four, 36 beyond, so four characters still fit a 360 dp phone |
| Pinyin | 20 sp medium, `primary` |
| Meaning | 17 sp on a 24 sp line, `onSurfaceVariant` |
| Example | hairline in `surfaceVariant`, hanzi 20 sp, pinyin 14 sp in `primary`, English 14 sp on 20 sp, only when the setting is on and the word has one |
| Footer | 12 sp `onSurfaceVariant`: "Tap for another word · tap outside to close" |

The tap contract moves with the word: the panel is the next word and the backdrop, or Back,
closes. The panel is the only place the example is always full width with no ladder to climb,
which is what the card was too small to give at one row.

## Spacing

A 4 dp grid, with 8 dp as the normal gap between related lines and 16 dp between groups.

- Settings screen: 20 dp horizontal, 24 dp vertical, 28 dp between sections.
- Widget padding: 10 dp (small), 12 dp (medium), 14 dp (large) — the tighter the surface,
  the tighter the margin, so the character keeps its size.
- Every tappable row in settings is at least 48 dp tall.

## Widget composition

Content order is fixed across sizes: the level chip in the corner, then character, pinyin,
meaning, and the example last. Growing the widget reveals more of that order rather than
rearranging it, and the word block itself is centred in the card on every size where it does
not have to share a line. The band is the exception, at one row and at four by two: the badge floats, the way
forward is the card itself, and the taller card differs only in its type ladder. Two cells and
smaller follow the band, not the tall card: the card opens the big view, the chip is the door.

| Size | Budget | Content |
| --- | --- | --- |
| Narrow, 2x2 | ~180x170 dp | chip in the top corner, then character, pinyin, one line of meaning, the three lines centred; the card opens the big view, the chip opens the app |
| One row, 4x1 | ~375x99 dp | badge floating in the corner, character column, hairline, sentence column, all on one line |
| Wide, 4x2 | ~375x210 dp | the same band as one row, one ladder higher: badge floating in the corner, character column, hairline, sentence column, both columns centred instead of hung from the top |
| Tall, 3 rows and up | ~375x310 dp and up | chip floating in the corner, character, pinyin and meaning centred in the card, then the hairline and the example along the bottom edge at the full width |

Rules that hold at every size:

- The character is never ellipsized. Secondary lines ellipsize instead (Glance's default
  `ellipsize=end` with an explicit `maxLines`).
- The way forward is the surface itself, in every tier — the card opens the panel, the panel
  steps the word — so no control has to earn its own millimetre. A widget that is too short
  drops the example block, then loses meaning lines to ellipsis; the character and the action
  never move.
- The level chip swallows its own tap to open settings. The card is the frequent action, the
  chip the rare one, and the chip's tap area is padded wherever it floats so it is not a 20 dp
  speck.
- Two paintings, on the cards that have room for them, one card at a time.
  `bg_ink_sun` / `bg_ink_mist` (979x551) fill the four by two and the tall card, the
  `_band` pair (979x260) the four by one; all four full bleed under the padding, drawn as
  their own layer above `widgetBackground` rather than as a tinted background. They take
  turns with the word: `artFor(slot, offset)` is the parity of the slot plus the Next
  counter, so a new word brings the other painting, a repaint of the same word does not, and
  a settings change never flickers the picture. Two cells, one cell, and the empty card stay
  plain: at that size the word is the whole card and a painting behind it is a stain.
  The alpha is baked into each asset — 0.30 for the sun painting, 0.28 for the paler mist
  one, which loses contrast faster because its sky is nearly white — so the theme's own
  surface shows through and the card keeps its colour; a scrim layer would have made the
  card a fixed colour instead. No gradient, no border, never two paintings on one card.
- With nothing beside it, the word moves to the middle of the card rather than hugging the
  left edge: a full width card with a left-aligned word and an empty right half reads as a
  layout that failed to load.
- A card with one column of text — two cells wide, two cells tall, anything smaller, and the
  tall card above its sentence — sets that column in the middle: the character, the reading and
  the meaning are centred, with the chip floating in its corner. On the tall card the column is
  centred in what the example leaves rather than pushed against the top edge, and with no
  example it is centred in the whole card: air above and below instead of a hole under the word. The column is the card at that size,
  and a stack hung from the left edge leaves a strip of empty paper that reads as a missing
  picture. Under one row of height there is no room for three lines beside a control, so the
  smallest card is the character alone, centred, with the chip floating in the corner as the
  only door: its tap area is padded the way the band's badge is.

The example block appears only when the toggle is on and the word has one; otherwise the
character gets the space and the meaning is allowed more lines. Which shape the block takes
depends on the room it has, and it moves before it is dropped:

- a single row: the sentence keeps that same column rather than being dropped, and the card
  simply loses length — two lines of hanzi and two of translation instead of three.
- two rows tall and wide: the sentence sits in its own column to the right of the word, divided
  by a hairline. A wide short card has an empty right half; the sentence is what belongs there.
- three rows or more: the block is anchored to the bottom edge rather than floated under the
  meaning, so the sentence reads as a footnote with a hairline above it.
- neither: the block is dropped and the meaning takes its lines.

The word column always keeps the top row to itself, so the level chip never has to share its line
with the sentence. The band's floating badge does sit on that row, so the character's first line
is held to a width that clears it.

Four implementation notes that the rules above depend on:

- `SizeMode.Exact`. The layout branches on `LocalSize`, so a resized widget has to be rendered
  for its new size; the pre-rendered buckets of `Responsive` showed stale content after a resize.
- Settings and word are derived inside the composition, from a flow the composition collects.
  A live widget session only recomposes when it is asked to update, so anything read before
  `provideContent` is captured once and never changes again.
- Glance truncates a `Column` at ten children without failing, which silently ate the example
  block; the example therefore lives in its own nested `Column` and counts as one child.
- The example moves before it disappears: beside the word from 240 dp of width, along the
  bottom from 230 dp of height. A 4-cell widget at two rows (about 375 dp) gets the side
  column, three rows (about 340 dp) gets the footnote. The widget picker draws a static
  `previewLayout` with a sample word, not a live render, so the tile never depends on where
  the user's own word has got to; it mirrors the four-cell composition — dark ground, the band
  asset under the text, the same split and badge — because the card itself is always dark now,
  and a light preview would promise a widget that does not exist.

## Settings screen

One scrolling column, four groups, then About. The order follows the questions a user
actually asks: which words, how often, how much detail, and where does it go.

- **HSK levels**: two-column checkbox grid, because seven options in one column waste
  vertical space and read as a list of equal choices. The last remaining level is disabled
  and explained in a line underneath, rather than allowing an empty state.
- **Interval**: radio rows, one line per option, in ascending duration. Radios, not a
  slider, because the choice is a small fixed set and the exact value matters.
- **Show example**: switch with a one-line hint that says where the example appears.
- **Home screen**: one text button, Add widget, which asks Android to pin the widget at its
  intended size. Hidden on launchers without pin support, so it is never a dead control.
- **About**: credits in one sentence, a Data licenses button that opens the bundled text,
  and the version number.

There is no save button. Every control writes to DataStore and repaints the widget
immediately; the switch flips under the finger and the widget is already correct.

## States

| State | What it looks like |
| --- | --- |
| Empty (no levels) | "Select an HSK level in settings", then "Open settings"; the whole widget opens settings |
| No example, toggle on | character at full size, centred, meaning takes the freed lines, no empty divider |
| Toggle off | no example block at all; the character stays the anchor |
| One level left | that checkbox is disabled, with the reason printed under the grid |

## Accessibility

- Settings targets are at least 48 dp. In the widget the split is the opposite of the screen:
  the card is a full-size target for the frequent action — swapping the word — and the level
  chip is the small one, padded to about 38x25 dp where it floats, the largest it can be before
  it starts stealing taps from the word beside it.
- The level chip is read out as "HSK level 3" or "HSK levels 7 to 9", so the visual shorthand
  `7+` is not what a screen reader hears. In the band the badge is a button as well as a
  label, so it is described as the settings door, not only as a level.
- Contrast: `onSurface` on `surface` and `primary` on `surface` both clear 4.5:1 in the
  ink-and-jade palettes; Material You palettes are generated to the same bar. Over the
  paintings, measured against the brightest 5% of pixels under the text: the sun painting
  6.1:1, the reading 4.7:1 and the meaning 4.7:1; the mist painting 6.1 / 4.7 / 4.7. That is
  why they carry 0.30 and 0.28 and not 0.35, which measured 5.2, 4.0 and 4.0.
- The widget leans on size and weight, not colour alone, to establish hierarchy.
- Hanzi at 30 sp or more stays legible with the system font scale raised; the secondary
  lines ellipsize rather than pushing the character out of the frame.

## What was deliberately not done

- No animation. A widget that fades between words draws attention to the transition
  instead of the word.
- No mascot, no decorative seal, no ornament for its own sake. One ink painting, and only
  where it can sit behind the text without competing with it: the character is still the
  visual.
- No cards inside the widget; a single flat ground reads better under text at a glance.
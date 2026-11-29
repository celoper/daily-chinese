package com.dailychineseword.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import com.dailychineseword.ui.WordPanelLauncher
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProviders
import androidx.glance.layout.Alignment
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders as material3ColorProviders
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.dailychineseword.MainActivity
import com.dailychineseword.R
import com.dailychineseword.data.HskExample
import com.dailychineseword.data.HskWord
import com.dailychineseword.data.VocabularyRepository
import com.dailychineseword.data.WidgetArt
import com.dailychineseword.settings.SettingsRepository
import com.dailychineseword.ui.theme.DarkScheme

/**
 * The home screen widget: one word, three shapes.
 *
 * A small widget is the character alone, a medium one adds pinyin and meaning, and a
 * large one adds the example sentence when the user asked for one and the word has one.
 * The character never shrinks to make room for anything below it.
 */
class DailyChineseWordWidget : GlanceAppWidget() {

    // Exact, not Responsive: the layout adapts to the measured size, so a resized widget has to
    // be re-rendered for that size rather than served a pre-rendered bucket.
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = SettingsRepository.get(context)
        val words = runCatching { VocabularyRepository.get(context).words() }.getOrDefault(emptyList())
        // Observed inside the composition, not captured around it: a live session recomposes when
        // the user changes a setting, which is what makes the settings screen repaint the widget.
        val initial = repository.snapshot(words)

        provideContent {
            // One flow for the life of the composition; a fresh instance per recomposition would
            // restart the DataStore collection every time the card is drawn.
            val snapshots = remember(words) { repository.snapshots(words) }
            val snapshot by snapshots.collectAsState(initial = initial)
            GlanceTheme(colors = widgetColors()) {
                val word = snapshot.word
                if (word == null) {
                    EmptyContent()
                } else {
                    WordContent(
                        word = word,
                        showExample = snapshot.settings.showExample,
                        art = snapshot.art,
                    )
                }
            }
        }
    }

}

/**
 * The card is always the ink one, whatever the phone is wearing: the painting behind the word
 * is ink on dark paper, and on a light surface it turns into a grey smear. The settings screen
 * still follows the system theme; only this card is pinned. That also gives up Material You's
 * dynamic colour for the widget, which never sat well under a painted background anyway.
 */
@Composable
private fun widgetColors(): ColorProviders =
    material3ColorProviders(light = DarkScheme, dark = DarkScheme)

private enum class Tier { Small, Compact, Banner, Medium, Large }

// Compact is the two-cell-tall widget, the smallest size the provider allows. It is still a
// whole word: a character, its reading, and one line of meaning will fit where two cells give
// roughly 110-135 dp of height.
private fun tierFor(size: DpSize): Tier = when {
    // Large starts where the example sentence starts, otherwise it is Medium with bigger type.
    size.height >= 230.dp && size.width >= 240.dp -> Tier.Large
    size.height >= 135.dp && size.width >= 190.dp -> Tier.Medium
    // One row measures about 99 dp of height: too short to stack four lines, wide enough at
    // four cells to lay the whole entry on its side. A narrow single row keeps the stacked
    // words but drops to the smallest type.
    size.height >= 90.dp && size.width >= 240.dp -> Tier.Banner
    size.height >= 90.dp -> Tier.Compact
    else -> Tier.Small
}

@Composable
private fun WordContent(word: HskWord, showExample: Boolean, art: WidgetArt) {
    val size = LocalSize.current
    val example = word.example?.takeIf { showExample }

    when (tierFor(size)) {
        Tier.Small -> SmallWord(word, size)
        Tier.Compact -> CompactWord(word, size)
        Tier.Banner, Tier.Medium -> BandWord(word, example, size, art)
        Tier.Large -> LargeWord(word, example, size, art)
    }
}

// Two crops of each painting: the card-shaped one for four by two and up, the slice for the
// single row. Kept here so the two composables that paint a card cannot drift apart.
private fun tallArt(art: WidgetArt): Int = when (art) {
    WidgetArt.Sun -> R.drawable.bg_ink_sun
    WidgetArt.Mist -> R.drawable.bg_ink_mist
}

private fun bandArt(art: WidgetArt): Int = when (art) {
    WidgetArt.Sun -> R.drawable.bg_ink_sun_band
    WidgetArt.Mist -> R.drawable.bg_ink_mist_band
}

/**
 * The smallest card: a character, and the level it belongs to.
 *
 * There is no room for a button beside the language, so the card itself is the swap — the same
 * bargain the band makes — and the level chip in the corner is the way into the app. A card
 * this short has no second line to hang a header on, so the chip floats over the corner the way
 * the band's badge does.
 */
@Composable
private fun SmallWord(word: HskWord, size: DpSize) {
    val openSettings = openSettingsAction()
    Box(modifier = surface(padding = 10.dp)) {
        Column(
            modifier = GlanceModifier.fillMaxSize().clickable(openPanelAction()),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = word.hanzi,
                style = hanziStyle(30.sp),
                maxLines = if (size.height >= 135.dp) 2 else 1,
            )
        }
        Box(modifier = GlanceModifier.clickable(openSettings)) {
            Box(modifier = GlanceModifier.padding(end = 18.dp, bottom = 14.dp)) {
                LevelChip(level = word.level, dense = true)
            }
        }
    }
}

/**
 * Two cells: the level, the way forward, the character, its reading, one line of meaning.
 * The example sentence is the only thing that does not survive at this height.
 *
 * The three lines are the card, so they are set in the middle of it rather than hung from the
 * left edge: on a card this narrow a left stack leaves a column of empty paper down the right
 * side that reads as a missing picture. The level chip stays in the corner, where it is found
 * rather than read.
 *
 * The card is the swap, as on the band: two cells is still a card to tap, not a page to open.
 * No card carries a button any more — a label that repeats what the whole surface already does
 * spends room the word needs — so the chip is the only thing in this card that is not the word.
 */
@Composable
private fun CompactWord(word: HskWord, size: DpSize) {
    val openSettings = openSettingsAction()
    // Narrow launchers still stretch the box to three rows; the type follows the height so the
    // card fills instead of floating three lines at the top of a void.
    val hanziSize = when {
        size.height >= 200.dp -> 38.sp
        size.height >= 160.dp -> 32.sp
        // One row is about 99 dp: four lines only fit at the bottom of the ramp.
        size.height < 110.dp -> 22.sp
        else -> 26.sp
    }
    val bodySize = when {
        size.height >= 160.dp -> 12.sp
        size.height < 110.dp -> 10.sp
        else -> 11.sp
    }
    val tight = size.height < 110.dp

    Column(
        modifier = surface(padding = 10.dp).clickable(openPanelAction()),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(modifier = GlanceModifier.clickable(openSettings)) {
                LevelChip(level = word.level)
            }
            Spacer(GlanceModifier.defaultWeight())
        }
        Spacer(GlanceModifier.height(if (tight) 1.dp else 3.dp))
        Text(
            text = word.hanzi,
            style = hanziStyle(hanziSize, TextAlign.Center),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(if (tight) 1.dp else 2.dp))
        Text(
            text = word.pinyin,
            style = TextStyle(
                fontSize = bodySize,
                color = GlanceTheme.colors.primary,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(if (tight) 1.dp else 2.dp))
        Text(
            text = word.english,
            style = TextStyle(
                fontSize = bodySize,
                color = GlanceTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
    }
}

/**
 * The band: the whole entry laid on its side.
 *
 * One row of height, about 99 dp, cannot stack four lines, but four cells of width can carry
 * two columns. So the entry is turned ninety degrees rather than cut down: the word, the same
 * hairline, the sentence. Nothing is dropped but length, and the sentence keeps the larger
 * share of the width, two cells of every four, because it is the text that needs it. The level
 * badge floats over the corner instead of owning a lane of its own, so both columns run to the
 * card's edges: the card swaps the word, the badge opens the app.
 *
 * The four by two card is the same band with height to spare: same padding, same split, same
 * hairline, same tap rules, because height is all it gained. Only the type steps up.
 */
@Composable
private fun BandWord(word: HskWord, example: HskExample?, size: DpSize, art: WidgetArt) {
    val openSettings = openSettingsAction()
    val metrics = bandMetrics(size.width, size.height)
    val sentence = example?.let {
        bandSentenceType(
            hanziLength = it.hanzi.length,
            pinyinLength = it.pinyin.length,
            englishLength = it.english.length,
            width = metrics.sentenceWidth,
            height = metrics.sentenceHeight,
            scale = metrics.sentenceScale,
        )
    }
    // The character is centred in its column and the badge floats over the column's top left
    // corner, so on one row a wide word would slide under it: 28 dp of clearance on each side
    // keeps every length clear at the size it can afford. On four by two the character sits far
    // below the corner, so the column gives up almost nothing and the word grows with it. The
    // ceiling is what the height buys, and it stays above the sentence's own ceiling so the
    // character is still the loudest thing on the card.
    val hanziSize = ((metrics.wordWidth.value - metrics.hanziClearance) / (word.hanzi.length * 0.95f))
        .coerceIn(metrics.hanziFloor, metrics.hanziCap)
        .toInt()
        .sp

    ArtSurface(
        // The taller card has the height for the whole painting; the single row only the slice.
        art = if (size.height >= 135.dp) tallArt(art) else bandArt(art),
        padding = metrics.padding,
        contentScale = ContentScale.FillBounds,
    ) {
        Row(
            // The card is the swap: a tap on either column steps the word on, and the badge in
            // the corner is the only way into the app from here. The taller card centres both
            // columns instead of hanging them from the top: the height it gained is air, and a
            // floating badge in the corner reads the same over text that sits in the middle.
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(openPanelAction()),
            verticalAlignment = if (metrics.roomy) {
                Alignment.Vertical.CenterVertically
            } else {
                Alignment.Vertical.Top
            },
        ) {
        Column(
            modifier = if (example == null) {
                GlanceModifier.defaultWeight()
            } else {
                GlanceModifier.width(metrics.wordWidth)
            },
            // The word sits in the middle of its column, with or without a sentence beside it:
            // a one character word pinned to the left of a 120 dp column leaves a hole that
            // reads as a mistake, and the sentence column next to it starts flush left anyway.
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = word.hanzi,
                style = hanziStyle(if (example == null) metrics.lonelyHanzi else hanziSize),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(1.dp))
            Text(
                text = word.pinyin,
                style = TextStyle(
                    fontSize = if (example == null) metrics.lonelyPinyin else metrics.pinyin,
                    color = GlanceTheme.colors.primary,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(1.dp))
            Text(
                text = word.english,
                style = TextStyle(
                    fontSize = if (example == null) metrics.lonelyEnglish else metrics.english,
                    color = GlanceTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
                maxLines = if (example == null && metrics.roomy) 3 else 2,
            )
        }
        if (example != null && sentence != null) {
            Spacer(GlanceModifier.width(8.dp))
            Spacer(
                GlanceModifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(GlanceTheme.colors.surfaceVariant),
            )
            Spacer(GlanceModifier.width(8.dp))
            // Both text columns share one edge: the top on the one row band, the middle on the
            // taller card, where the extra height is spent on air rather than on more lines.
            Box(
                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                contentAlignment = if (metrics.roomy) {
                    Alignment.CenterStart
                } else {
                    Alignment.TopStart
                },
            ) {
            Column {
                Text(
                    text = example.hanzi,
                    style = TextStyle(fontSize = sentence.hanzi, color = GlanceTheme.colors.onSurface),
                    maxLines = sentence.hanziLines,
                )
                Spacer(GlanceModifier.height(1.dp))
                Text(
                    text = example.pinyin,
                    style = TextStyle(fontSize = sentence.pinyin, color = GlanceTheme.colors.primary),
                    maxLines = sentence.pinyinLines,
                )
                Spacer(GlanceModifier.height(1.dp))
                Text(
                    text = example.english,
                    style = TextStyle(
                        fontSize = sentence.english,
                        color = GlanceTheme.colors.onSurfaceVariant,
                    ),
                    maxLines = sentence.englishLines,
                )
            }
            }
        }
        }
        // The level is a label on the card, not a caption on the character: it floats over the
        // corner on top of the text instead of queueing in a lane of its own, and it is the
        // door to the settings screen now that the card swaps the word.
        Box(
            modifier = GlanceModifier.clickable(openSettings),
            contentAlignment = Alignment.TopStart,
        ) {
            Box(modifier = GlanceModifier.padding(end = 18.dp, bottom = 14.dp)) {
                LevelChip(level = word.level, dense = !metrics.roomy)
            }
        }
    }
}

@Composable
private fun LargeWord(word: HskWord, example: HskExample?, size: DpSize, art: WidgetArt) {
    val openSettings = openSettingsAction()
    // The card's type is read from its height, and the example gets whatever the word block
    // above it did not spend, so a four row card is not a three row card with a hole in it.
    val metrics = tallMetrics(size.width, size.height, word.hanzi.length)
    // Below this height the divider and three example lines do not fit; the character gets
    // the room instead, which is the fallback the brief asks for.
    val sentenceWord = example?.takeIf { size.height >= 230.dp && size.width >= 240.dp }
    val sentence = sentenceWord?.let {
        bandSentenceType(
            hanziLength = it.hanzi.length,
            pinyinLength = it.pinyin.length,
            englishLength = it.english.length,
            width = (size.width - 28.dp).coerceAtLeast(120.dp),
            height = metrics.exampleRoom,
            scale = metrics.sentenceScale,
        )
    }

    ArtSurface(
        art = tallArt(art),
        padding = 14.dp,
        contentScale = ContentScale.Crop,
        modifier = GlanceModifier.clickable(openPanelAction()),
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Equal weights above and below the word block put it exactly in the middle of
            // what the example leaves, instead of against the top edge with a hole under it.
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = word.hanzi,
                style = hanziStyle(metrics.hanzi, textAlign = TextAlign.Center),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = word.pinyin,
                style = TextStyle(
                    fontSize = metrics.pinyin,
                    color = GlanceTheme.colors.primary,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(3.dp))
            Text(
                text = word.english,
                style = TextStyle(
                    fontSize = metrics.english,
                    color = GlanceTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
                maxLines = metrics.meaningLines,
            )
            Spacer(GlanceModifier.defaultWeight())

            if (sentenceWord != null && sentence != null) {
                // The sentence is the footnote of the card: it keeps the bottom edge and the
                // full width, under a hairline, while the word above it is centred.
                ExampleBlock(
                    example = sentenceWord,
                    type = sentence,
                    modifier = GlanceModifier.fillMaxWidth(),
                )
            }
        }

        // The chip floats over the corner rather than taking a lane of its own: if it sat in
        // the column it would push the word block down by half its height, which is exactly
        // the off-centre the card had.
        Box(modifier = GlanceModifier.clickable(openSettings)) {
            LevelChip(level = word.level)
        }
    }
}

/**
 * The example sits in its own column: Glance caps a Column at ten children and truncates the
 * rest, so keeping it flat would silently drop the sentence on large widgets.
 */
@Composable
private fun ExampleBlock(
    example: HskExample,
    type: BandSentenceType,
    modifier: GlanceModifier = GlanceModifier,
) {
    Column(modifier = modifier) {
        Spacer(GlanceModifier.height(6.dp))
        Spacer(
            GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(GlanceTheme.colors.surfaceVariant),
        )
        Spacer(GlanceModifier.height(5.dp))
        Text(
            text = example.hanzi,
            style = TextStyle(fontSize = type.hanzi, color = GlanceTheme.colors.onSurface),
            maxLines = type.hanziLines,
        )
        Spacer(GlanceModifier.height(1.dp))
        Text(
            text = example.pinyin,
            style = TextStyle(fontSize = type.pinyin, color = GlanceTheme.colors.primary),
            maxLines = type.pinyinLines,
        )
        Spacer(GlanceModifier.height(1.dp))
        Text(
            text = example.english,
            style = TextStyle(fontSize = type.english, color = GlanceTheme.colors.onSurfaceVariant),
            maxLines = type.englishLines,
        )
    }
}

@Composable
private fun EmptyContent() {
    val openSettings = openSettingsAction()
    Column(
        modifier = surface(padding = 16.dp).clickable(openSettings),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = contextString(R.string.widget_empty),
            style = TextStyle(fontSize = 14.sp, color = GlanceTheme.colors.onSurfaceVariant),
            maxLines = 3,
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
            text = contextString(R.string.widget_empty_action),
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = GlanceTheme.colors.primary,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun LevelChip(level: Int, dense: Boolean = false) {
    val description = levelDescription(level)
    Box(
        modifier = GlanceModifier
            .background(GlanceTheme.colors.secondaryContainer)
            .cornerRadius(if (dense) 5.dp else 6.dp)
            .padding(horizontal = if (dense) 5.dp else 8.dp, vertical = if (dense) 1.dp else 2.dp),
    ) {
        Text(
            text = levelLabel(level),
            modifier = GlanceModifier.semantics { contentDescription = description },
            style = TextStyle(
                fontSize = if (dense) 10.sp else 11.sp,
                fontWeight = FontWeight.Medium,
                color = GlanceTheme.colors.onSecondaryContainer,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun hanziStyle(size: TextUnit, textAlign: TextAlign? = null): TextStyle = TextStyle(
    fontSize = size,
    fontWeight = FontWeight.Bold,
    color = GlanceTheme.colors.onSurface,
    textAlign = textAlign,
)

@Composable
private fun surface(padding: Dp): GlanceModifier = GlanceModifier
    .fillMaxSize()
    .appWidgetBackground()
    .background(GlanceTheme.colors.widgetBackground)
    .padding(padding)

/**
 * The same card with a painting behind it. The artwork is its own layer rather than a tinted
 * background, so where the ink is thin the card still shows the theme's own colour and the
 * backdrop stays dark. Its alpha was baked in at 0.30 when the asset was made: against the
 * brightest patch of sky that still measures 6.1:1 for the character, 4.7:1 for the reading
 * and 4.7:1 for the meaning, while 0.35 dropped the last two to 4.0:1. Baking it into the
 * file rather than drawing a scrim keeps the card colour honest under dynamic colour.
 */
@Composable
private fun ArtSurface(
    art: Int,
    padding: Dp,
    contentScale: ContentScale,
    modifier: GlanceModifier = GlanceModifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            // The launcher rounds the corners itself on Android 12 and up; this covers older
            // devices, where a square-cornered painting would give the card away.
            .cornerRadius(28.dp)
            .then(modifier),
    ) {
        Image(
            provider = ImageProvider(art),
            contentDescription = null,
            contentScale = contentScale,
            modifier = GlanceModifier.fillMaxSize(),
        )
        Box(modifier = GlanceModifier.fillMaxSize().padding(padding)) {
            content()
        }
    }
}

/**
 * Glance 1.2 dropped the reified actionStartActivity<T>(); the intent has to be built here,
 * and it must be an explicit intent to the app's own activity.
 */
@Composable
private fun openSettingsAction(): Action {
    val context = LocalContext.current
    return actionStartActivity(Intent(context, MainActivity::class.java))
}

/**
 * The card body opens the big view: the same word, readable size, on the launcher.
 * The panel repeats this tap for the next word, so the whole surface still means one thing.
 */
@Composable
private fun openPanelAction(): Action {
    val context = LocalContext.current
    return actionStartActivity(
        Intent(context, WordPanelLauncher::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION,
        ),
    )
}

/** Resolves a string at composition time; Glance keeps its own recomposition scope. */
@Composable
private fun contextString(id: Int, vararg args: Any): String =
    LocalContext.current.getString(id, *args)

/**
 * The chip is a number, not "HSK 3": at two cells the label competes with the word for width.
 * The level still reaches a screen reader in words, through the content description.
 */
@Composable
private fun levelLabel(level: Int): String = if (level == 7) {
    contextString(R.string.widget_level_7_9)
} else {
    contextString(R.string.widget_level, level)
}

@Composable
private fun levelDescription(level: Int): String = if (level == 7) {
    contextString(R.string.widget_level_7_9_description)
} else {
    contextString(R.string.widget_level_description, level)
}

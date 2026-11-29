package com.dailychineseword.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailychineseword.widget.NextWordAction
import com.dailychineseword.R
import com.dailychineseword.data.HskWord
import com.dailychineseword.data.VocabularyRepository
import com.dailychineseword.settings.SettingsRepository
import com.dailychineseword.ui.theme.DailyChineseTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The big view a tap on the widget opens.
 *
 * A home-screen widget cannot draw over the launcher, so the overlay is an activity with a
 * transparent window: the launcher stays visible around the panel, undimmed, and the
 * panel carries the card to a size worth reading. The tap contract moves with it - the panel
 * is the next word, the backdrop closes - so the card behaves the same way, only larger.
 */
class WordDialogActivity : ComponentActivity() {

    private var refreshTick by mutableIntStateOf(0)
    private var dismissTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Nothing here should be screenshotted: a snapshot of a transparent window is black
        // wherever it is empty, and the system can play that snapshot back as a dark frame
        // when the panel closes.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }
        // The panel fades itself in and out. A window transition on top of that would slide it
        // away from under the finger, so every system animation is turned off.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
        onBackPressedDispatcher.addCallback(this) { dismissTick++ }
        setContent {
            DailyChineseTheme {
                WordPanel(
                    refresh = refreshTick,
                    dismiss = dismissTick,
                    onDismiss = ::finish,
                )
            }
        }
    }

    /** A second tap on the widget while the panel is open refreshes it instead of stacking. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        refreshTick++
    }
}

/** Opening is the gesture's own speed; closing is deliberately slower than it opens. */
private const val FADE_IN_MS = 80
private const val FADE_OUT_MS = 260

@Composable
private fun WordPanel(refresh: Int, dismiss: Int, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { SettingsRepository.get(context) }
    val scope = rememberCoroutineScope()

    // Drawn straight from the prewarm when it is ready, so the first frame already has a word.
    val warm = remember { PanelPrewarm.peek() }
    var words by remember { mutableStateOf(warm?.words) }
    var word by remember { mutableStateOf(warm?.word) }
    var showExample by remember { mutableStateOf(warm?.showExample ?: true) }

    // The overlay fades as one layer: no lift, no slide, nothing that moves under the finger.
    val alpha = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    fun close() {
        if (closing) return
        closing = true
        scope.launch {
            alpha.animateTo(0f, tween(FADE_OUT_MS, easing = LinearEasing))
            // One more frame, so the window is already fully transparent when it goes away
            // instead of vanishing in the same frame its last pixel faded.
            delay(48)
            onDismiss()
        }
    }


    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(FADE_IN_MS, easing = LinearEasing))
    }

    // Back comes from the activity as a counter; the fade is composed, so it runs here.
    LaunchedEffect(dismiss) {
        if (dismiss > 0) close()
    }

    // The pool is cached by VocabularyRepository for the life of the process, and the widget
    // that was just tapped has usually loaded it already, so this is normally instant.
    LaunchedEffect(Unit) {
        words = runCatching { VocabularyRepository.get(context).words() }.getOrNull()
    }

    LaunchedEffect(words, refresh) {
        val pool = words ?: return@LaunchedEffect
        val snapshot = repository.snapshot(pool)
        word = snapshot.word
        showExample = snapshot.settings.showExample
    }

    fun step() {
        scope.launch {
            val pool = words ?: return@launch
            NextWordAction.step(context)
            word = repository.snapshot(pool).word
        }
    }

    val closeLabel = stringResource(R.string.dialog_close)
    val nextLabel = stringResource(R.string.dialog_next)

    // Nothing is painted behind the panel: the launcher stays as it is, undimmed. The full
    // size box is still there to catch a tap outside the panel, which is how it closes.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            // No indication: this box paints nothing, and its ripple was a full-screen
            // dark veil that appeared exactly when the close began.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !closing,
                role = Role.Button,
                onClickLabel = closeLabel,
                onClick = ::close,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val current = word ?: return@Box
        val shape = RoundedCornerShape(28.dp)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .clip(shape)
                .clickable(
                    enabled = !closing,
                    role = Role.Button,
                    onClickLabel = nextLabel,
                    onClick = ::step,
                ),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 3.dp,
            shadowElevation = 16.dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 26.dp, vertical = 24.dp)) {
                LevelPill(level = current.level)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = current.hanzi,
                    fontSize = panelHanziSize(current.hanzi.length),
                    lineHeight = panelHanziSize(current.hanzi.length) * 1.12f,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = current.pinyin,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = current.english,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val example = current.example
                if (showExample && example != null) {
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = example.hanzi,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = example.pinyin,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = example.english,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.dialog_hint),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** The channel the widget has no room for: named, not a bare number. */
@Composable
private fun LevelPill(level: Int) {
    val label = if (level == 7) {
        stringResource(R.string.dialog_level_7_9)
    } else {
        stringResource(R.string.dialog_level, level)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** The panel has 260 dp of line for the character on a 360 dp phone: 4 characters is the wall. */
private fun panelHanziSize(length: Int): TextUnit = when {
    length <= 1 -> 96.sp
    length == 2 -> 76.sp
    length == 3 -> 58.sp
    length == 4 -> 46.sp
    else -> 36.sp
}
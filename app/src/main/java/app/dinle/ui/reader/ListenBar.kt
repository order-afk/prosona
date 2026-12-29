package app.dinle.ui.reader

import android.text.format.DateFormat
import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.core.tts.SleepTimer
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.MediaDirection
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.forFigures
import app.dinle.ui.common.readInLayoutDirection
import app.dinle.ui.common.screenMargin
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.TABULAR_NUMS
import java.util.Date

private val PROGRESS_HEIGHT = 4.dp
private val ERROR_ROW_HEIGHT = 48.dp

/** What the transport's row is higher than its play button: room for the ring around it. */
private val TRANSPORT_AIR = 12.dp

// From this font scale on (Android 14 offers up to 2.0) an error in the dock takes two rows; at 1.0 one.
internal const val LARGE_FONT_SCALE: Float = 1.3f

/** The rows of an error in the dock, from the font scale alone. */
internal fun dockStatusRows(fontScale: Float): Int = if (fontScale >= LARGE_FONT_SCALE) 2 else 1

/**
 * Sync's dock (v1.9.0 spec §5): the chapter's progress in the book's colour over one row, the transport between speed and
 * sleep. It floats over the text, so its height moves no line; nothing but an error changes it, and an error's row is
 * added above the transport, which stays under the finger.
 * Everything that changes a setting lives in the Listening sheet; speed and sleep only show state and open it (D5). There
 * is no engine choice (v1.7.1): what is heard is said on the Listen stage and in that sheet.
 */
@Composable
fun ListenBar(
    listen: ListenState,
    speed: Float,
    chapterProgress: Float?,      // 0..1 of the audible (or last spoken) segment in the displayed chapter; null: no fill
    onPlayPause: () -> Unit,
    onSkip: (Int) -> Unit,
    onOpenListening: () -> Unit,
    onOpenModels: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val book = LocalBookColors.current
    Surface(color = colors.readerModeSurface(), contentColor = colors.onSurface) {
        Column(Modifier.fillMaxWidth()) {
            MediaDirection { ThinBar(chapterProgress ?: 0f, PROGRESS_HEIGHT, colors.primary, colors.outlineVariant) }
            val margin = Modifier.fillMaxWidth().padding(horizontal = screenMargin())
            val error = shownError(listen)
            if (error != null) {
                val rows = dockStatusRows(LocalDensity.current.fontScale)
                ErrorRow(error.stopped, error.error, onOpenModels, preferredLines = rows + 1, modifier = margin.height(ERROR_ROW_HEIGHT * rows))
            }
            Controls(
                listen, speed, onPlayPause, onSkip, onOpenListening,
                TransportLook(ink = colors.onSurface, button = book.flood, onButton = book.onFlood, ring = colors.primary, play = 68.dp),
                margin,
            )
        }
    }
}

/** What went wrong, and whether it stopped the voice: an engine switch that failed leaves the old voice reading. */
internal class ShownError(val stopped: Boolean, val error: PlaybackError?)

internal fun shownError(listen: ListenState): ShownError? = when {
    listen.status == PlaybackStatus.ERROR -> ShownError(stopped = true, playbackErrorOf(listen.error ?: ""))
    else -> listen.error?.let { ShownError(stopped = false, playbackErrorOf(it)) }
}

/**
 * The message whole, whatever the language and the font scale, in a row whose height the caller fixes: an error never
 * moves the reader's text. What is beside the message makes room for it in this order: the icon goes, then "Get voices"
 * becomes a chevron and the whole row the button. A message still longer than [preferredLines] takes every line the row's
 * height has, and only then smaller letters, never smaller than they are at font scale 1.0.
 */
@Composable
internal fun ErrorRow(
    stopped: Boolean,
    error: PlaybackError?,
    onOpenModels: () -> Unit,
    preferredLines: Int,
    modifier: Modifier = Modifier,
    /** The one colour of everything in it, on a book's colour; null: the page's own. */
    ink: Color? = null,
) {
    val reason = stringResource(playbackErrorMessage(error))
    val message = if (stopped) reason else stringResource(R.string.engine_switch_failed, reason)
    val getVoices = stringResource(R.string.action_get_voices)
    val style = MaterialTheme.typography.labelMedium
    val buttonStyle = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterStart) {
        val (form, fitted) = remember(message, getVoices, error, preferredLines, constraints, measurer, density, direction, style, buttonStyle) {
            val padding = ButtonDefaults.TextButtonContentPadding
            val button = with(density) { measurer.measure(getVoices, buttonStyle, maxLines = 1).size.width.toDp() } +
                padding.calculateStartPadding(direction) + padding.calculateEndPadding(direction)
            val forms = if (error == PlaybackError.NO_MODEL) ErrorForm.entries else ErrorForm.entries - ErrorForm.ROW_BUTTON
            fun fits(form: ErrorForm, style: TextStyle, maxLines: Int): Boolean {
                val action = when {
                    error != PlaybackError.NO_MODEL -> 0.dp
                    form == ErrorForm.ROW_BUTTON -> ERROR_CHEVRON + ERROR_GAP
                    else -> maxOf(button, ButtonDefaults.MinWidth) + ERROR_GAP
                }
                val room = maxWidth - action - if (form == ErrorForm.ICON) ERROR_ICON + ERROR_GAP else 0.dp
                return room > 0.dp && measurer.fits(message, style, constraints.copy(minWidth = 0, minHeight = 0, maxWidth = with(density) { room.roundToPx() }), maxLines)
            }
            forms.firstOrNull { fits(it, style, preferredLines) }?.let { it to style }
                ?: style.downToUnscaled(density).firstNotNullOfOrNull { smaller ->
                    forms.firstOrNull { fits(it, smaller, Int.MAX_VALUE) }?.let { it to smaller }
                }
                ?: (forms.last() to style.downToUnscaled(density).last())
        }
        val rowButton = form == ErrorForm.ROW_BUTTON
        Row(
            Modifier
                .fillMaxWidth()
                .then(
                    if (rowButton) {
                        Modifier.fillMaxHeight().heightIn(min = 48.dp).clickable(onClickLabel = getVoices, role = Role.Button, onClick = onOpenModels)
                    } else {
                        Modifier
                    },
                ),
            horizontalArrangement = Arrangement.spacedBy(ERROR_GAP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (form == ErrorForm.ICON) {
                Icon(
                    painterResource(R.drawable.ic_info),
                    contentDescription = null,
                    tint = ink ?: MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(ERROR_ICON),
                )
            }
            Text(
                message,
                style = fitted,
                color = ink ?: MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (rowButton) {
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = ink ?: MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(ERROR_CHEVRON),
                )
            } else if (error == PlaybackError.NO_MODEL) {
                TextButton(onClick = onOpenModels, colors = ButtonDefaults.textButtonColors(contentColor = ink ?: MaterialTheme.colorScheme.primary)) { Text(getVoices) }
            }
        }
    }
}

/** What stands beside an error's message, the roomiest for the message last. */
private enum class ErrorForm { ICON, NO_ICON, ROW_BUTTON }

private val ERROR_ICON = 18.dp
private val ERROR_CHEVRON = 24.dp
private val ERROR_GAP = 8.dp

/** This style, then ever smaller, down to the size it has at font scale 1.0 (the last one). */
private fun TextStyle.downToUnscaled(density: Density): Sequence<TextStyle> {
    val least = with(density) { fontSize.value.dp.toSp() }.value / fontSize.value
    return generateSequence(1f) { it - ERROR_SIZE_STEP }.takeWhile { it > least }.plus(least)
        .map { copy(fontSize = fontSize * it, lineHeight = lineHeight * it) }
}

private const val ERROR_SIZE_STEP = 0.05f

private fun TextMeasurer.fits(text: String, style: TextStyle, room: Constraints, maxLines: Int): Boolean {
    val result = measure(text, style, maxLines = maxLines, constraints = room)
    return !result.didOverflowHeight && !result.didOverflowWidth && !result.multiParagraph.didExceedMaxLines
}

/** The transport's colours and the size of its play button: on the page in the dock, on the book's colour on the stage. */
internal class TransportLook(val ink: Color, val button: Color, val onButton: Color, val ring: Color, val play: Dp)

/**
 * The dock's and the Listen stage's transport: speed, previous, play, next and sleep from left to right in every UI
 * ([MediaDirection]). Speed and sleep share what the three buttons leave.
 */
@Composable
internal fun Controls(
    listen: ListenState,
    speed: Float,
    onPlayPause: () -> Unit,
    onSkip: (Int) -> Unit,
    onOpenListening: () -> Unit,
    look: TransportLook,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val haptic: () -> Unit = { view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK) }
    val openLabel = stringResource(R.string.listening_title)
    CompositionLocalProvider(LocalContentColor provides look.ink) {
        MediaDirection {
            Row(modifier.height(look.play + TRANSPORT_AIR).readInLayoutDirection(), verticalAlignment = Alignment.CenterVertically) {
                val shownSpeed = speedLabel(speed)
                SideButton(stringResource(R.string.cd_speed, shownSpeed), openLabel, onOpenListening, Alignment.CenterStart, Modifier.weight(1f)) {
                    val style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold, fontFeatureSettings = TABULAR_NUMS)
                    FittedText(shownSpeed, style.forFigures(), cramped = true)
                }
                SkipButton(R.drawable.ic_skip_previous, R.string.cd_previous_sentence, listen.engaged) { haptic(); onSkip(-1) }
                PlayButton(listen, look) { haptic(); onPlayPause() }
                SkipButton(R.drawable.ic_skip_next, R.string.cd_next_sentence, listen.engaged) { haptic(); onSkip(+1) }
                SideButton(sleepDescription(listen), openLabel, onOpenListening, Alignment.CenterEnd, Modifier.weight(1f)) {
                    // Set, it says when, under the moon: a clock time or the chapter's end.
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_bedtime), contentDescription = null, modifier = Modifier.size(24.dp))
                        sleepLabel(listen)?.let {
                            FittedText(it, MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TABULAR_NUMS), cramped = true)
                        }
                    }
                }
            }
        }
    }
}

/** Speed or sleep: shows a state and opens the Listening sheet. As wide as its share of the row, its content at the edge. */
@Composable
private fun SideButton(description: String, openLabel: String, onClick: () -> Unit, content: Alignment, modifier: Modifier, label: @Composable () -> Unit) {
    Box(
        modifier
            .heightIn(min = 56.dp)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = content,
    ) { label() }
}

@Composable
private fun SkipButton(@DrawableRes icon: Int, @StringRes description: Int, enabled: Boolean, onClick: () -> Unit) {
    // On a very narrow phone the words under the moon need the room more.
    val size = if (screenMargin() < 24.dp) 48.dp else 56.dp
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(size)) {
        Icon(painterResource(icon), contentDescription = stringResource(description), modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun PlayButton(listen: ListenState, look: TransportLook, onClick: () -> Unit) {
    val preparing = listen.status == PlaybackStatus.PREPARING || listen.status == PlaybackStatus.BUFFERING
    Box(Modifier.size(look.play), contentAlignment = Alignment.Center) {
        // The ring is around the button the user just pressed, not at the side.
        if (preparing) CircularProgressIndicator(Modifier.requiredSize(look.play + 8.dp), strokeWidth = 3.dp, color = look.ring)
        val playDescription = stringResource(if (listen.active) R.string.cd_pause else R.string.cd_play)
        val preparingDescription = stringResource(R.string.state_preparing_audio)
        FilledIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = look.button, contentColor = look.onButton),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = playDescription
                    if (preparing) stateDescription = preparingDescription
                },
        ) {
            Icon(
                painterResource(if (listen.active) R.drawable.ic_pause else R.drawable.ic_play),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

/** The words under the moon for a set sleep timer; null (the moon alone) while it is off. */
@Composable
internal fun sleepLabel(listen: ListenState): String? = when {
    listen.sleepAtMillis != null -> clockTime(listen.sleepAtMillis)
    listen.sleepTimer == SleepTimer.EndOfChapter -> stringResource(R.string.dock_sleep_chapter_end)
    else -> null
}

@Composable
internal fun sleepDescription(listen: ListenState): String = when {
    listen.sleepAtMillis != null -> stringResource(R.string.cd_sleep_on, clockTime(listen.sleepAtMillis))
    listen.sleepTimer == SleepTimer.EndOfChapter -> stringResource(R.string.cd_sleep_on, stringResource(R.string.sleep_end_of_chapter))
    else -> stringResource(R.string.cd_sleep_off)
}

@Composable
private fun clockTime(millis: Long): String = DateFormat.getTimeFormat(LocalContext.current).format(Date(millis))

package app.dinle.ui.reader

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.dinle.ui.theme.LocalBookColors

/** v1.9.0 spec §5.1: long and slim, but not too thin. */
internal const val LEVEL_BAR_DP: Int = 28
internal const val LEVEL_BAR_TOUCH_DP: Int = 48
private val BAR_RADIUS = 8.dp

/** One arrow key press where the bar has no steps of its own. */
private const val KEY_STEP = 0.05f

/** The level under a finger: from the foot of a [standing] bar, from the start edge of a flat one. */
internal fun levelAt(x: Float, y: Float, width: Float, height: Float, standing: Boolean, rtl: Boolean): Float {
    val length = if (standing) height else width
    if (length <= 0f) return 0f
    val fromStart = if (standing) (height - y) / length else x / length
    return (if (!standing && rtl) 1f - fromStart else fromStart).coerceIn(0f, 1f)
}

/**
 * A slider the size of a finger, on the book's colour: the whole bar is the thumb. On a standing bar the press itself sets
 * the level, like the reader's own brightness slider. [onChange] gets every place the finger passes, [onRelease] the end of the touch.
 * A key press or a TalkBack swipe is both.
 */
@Composable
internal fun LevelBar(
    level: Float,
    description: String,
    percent: String,
    standing: Boolean,
    onChange: (level: Float) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    /** The two colours; by default for a bar on the book's own. */
    fill: Color = LocalBookColors.current.onFlood,
    track: Color = LocalBookColors.current.floodTrack,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val now by rememberUpdatedState(level)
    val change by rememberUpdatedState(onChange)
    val release by rememberUpdatedState(onRelease)
    val nudge = if (steps > 0) 1f / (steps + 1) else KEY_STEP
    Spacer(
        modifier
            .then(if (standing) Modifier.width(LEVEL_BAR_TOUCH_DP.dp).fillMaxHeight() else Modifier.height(LEVEL_BAR_TOUCH_DP.dp).fillMaxWidth())
            .pointerInput(standing, rtl) {
                awaitEachGesture {
                    fun at(place: Offset) = levelAt(place.x, place.y, size.width.toFloat(), size.height.toFloat(), standing, rtl)
                    val down = awaitFirstDown()
                    // A flat bar lies in a page that may scroll: it waits for a finger that goes along it, or lifts again.
                    val from = if (standing) down else awaitHorizontalTouchSlopOrCancellation(down.id) { it, _ -> it.consume() }
                    if (from != null) {
                        from.consume()
                        change(at(from.position))
                        drag(from.id) {
                            change(at(it.position))
                            it.consume()
                        }
                        release()
                    } else {
                        val tap = currentEvent.changes.firstOrNull { it.id == down.id && it.changedToUp() } ?: return@awaitEachGesture
                        tap.consume()
                        change(at(tap.position))
                        release()
                    }
                }
            }
            .onKeyEvent { event ->
                // The other two arrows move the focus on.
                val up = when (event.key) {
                    if (standing) Key.DirectionUp else if (rtl) Key.DirectionLeft else Key.DirectionRight -> true
                    if (standing) Key.DirectionDown else if (rtl) Key.DirectionRight else Key.DirectionLeft -> false
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) {
                    change((now + if (up) nudge else -nudge).coerceIn(0f, 1f))
                    release()
                }
                true
            }
            .focusable()
            .semantics {
                contentDescription = description
                stateDescription = percent
                progressBarRangeInfo = ProgressBarRangeInfo(level, 0f..1f, steps)
                setProgress {
                    change(it.coerceIn(0f, 1f))
                    release()
                    true
                }
            }
            .drawBehind {
                val thick = LEVEL_BAR_DP.dp.toPx()
                val bar = if (standing) Size(thick, size.height) else Size(size.width, thick)
                val corner = Offset((size.width - bar.width) / 2, (size.height - bar.height) / 2)
                val radius = CornerRadius(BAR_RADIUS.toPx())
                drawRoundRect(track, corner, bar, radius)
                val filled = if (standing) Size(bar.width, bar.height * now) else Size(bar.width * now, bar.height)
                val from = when {
                    standing -> Offset(corner.x, corner.y + bar.height - filled.height)
                    rtl -> Offset(corner.x + bar.width - filled.width, corner.y)
                    else -> corner
                }
                // Clipped to the bar's own shape: rounded at the ends, straight where the level is.
                val shape = Path().apply { addRoundRect(RoundRect(corner.x, corner.y, corner.x + bar.width, corner.y + bar.height, radius)) }
                clipPath(shape) { drawRect(fill, from, filled) }
            },
    )
}

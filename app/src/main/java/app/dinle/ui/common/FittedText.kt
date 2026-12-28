package app.dinle.ui.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Nothing is drawn smaller than this, whatever the room. */
internal const val MIN_FITTED_SP: Float = 11f
private const val STEP_SP = 0.5f

/** The largest size from [largest] down to [least] at which a line of [widthAt] fits [room]. By steps: see [WholeWordText]. */
internal fun fittedSp(largest: Float, room: Float, least: Float = MIN_FITTED_SP, widthAt: (Float) -> Float): Float =
    generateSequence(largest) { it - STEP_SP }.first { it <= least || widthAt(it) <= room }.coerceAtLeast(least)

/**
 * [style] at the one size at which each of [lines] fits [room] px on a line of its own, so that a row of them matches.
 * [cramped]: a small label in a place of fixed width. At 200% it may go below the usual least size, down to the size it
 * has at 100%: smaller than asked for, but never smaller than without large text, and whole.
 */
@Composable
internal fun rememberFittedStyle(lines: List<String>, style: TextStyle, room: Int, cramped: Boolean = false): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(lines, style, room, cramped, measurer, density) {
        fun at(sp: Float) = style.copy(fontSize = sp.sp, lineHeight = style.lineHeight * (sp / style.fontSize.value))
        val least = if (cramped) with(density) { MIN_FITTED_SP.dp.toSp() }.value else MIN_FITTED_SP
        at(
            fittedSp(style.fontSize.value, room.toFloat(), least) { sp ->
                lines.maxOf { measurer.measure(it, at(sp), softWrap = false, maxLines = 1).size.width }.toFloat()
            },
        )
    }
}

/** One line that shrinks to its room instead of being cut: the big figures of the coloured areas. */
@Composable
fun FittedText(text: String, style: TextStyle, modifier: Modifier = Modifier, cramped: Boolean = false) {
    BoxWithConstraints(modifier) {
        Text(text, style = rememberFittedStyle(listOf(text), style, constraints.maxWidth, cramped), maxLines = 1, softWrap = false)
    }
}

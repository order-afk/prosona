package app.dinle.ui.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val STEP_SP = 0.5f
private const val MIN_SP = 11f

/**
 * A label that wraps between words only. Some single words are wider than a whole row at 200% ("Uitspraakwoordenboek"),
 * and Android then breaks them anywhere; such a label steps down in size until its longest word is whole. Every other
 * label keeps the size of [style].
 */
@Composable
fun WholeWordText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    /** The app's own words: smaller until all of them are in [maxLines]. Else (a name from a book) they end in an ellipsis. */
    whole: Boolean = false,
) {
    BoxWithConstraints(modifier) {
        Text(text, style = rememberWholeWords(text, style, constraints.maxWidth, maxLines, whole), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

/** [style] at the size [WholeWordText] draws [text] with in [room] px: for a parent that asks its children how tall they are. */
@Composable
internal fun rememberWholeWords(
    text: String,
    style: TextStyle,
    room: Int,
    maxLines: Int = Int.MAX_VALUE,
    whole: Boolean = false,
    /** As in [rememberFittedStyle]: at 200% it may get as small as the least size at 100%. */
    cramped: Boolean = false,
): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(text, style, room, maxLines, whole, cramped, measurer, density) {
        val least = if (cramped) with(density) { MIN_SP.dp.toSp() }.value else MIN_SP
        fun fits(at: TextStyle): Boolean = measurer.longestWordPx(text, at) <= room &&
            (!whole || !measurer.measure(text, at, maxLines = maxLines, constraints = Constraints(maxWidth = room)).multiParagraph.didExceedMaxLines)
        // By steps, not by a ratio: Android 14 enlarges small text more than large text.
        generateSequence(style.fontSize.value) { it - STEP_SP }
            .map { style.copy(fontSize = it.sp, lineHeight = style.lineHeight * (it / style.fontSize.value)) }
            .first { it.fontSize.value <= least || fits(it) }
    }
}

package app.dinle.ui.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp

/** A plain square-ended bar filling from the UI's start edge. Decoration: the text or label beside it says the number. */
@Composable
fun ThinBar(fraction: Float, height: Dp, color: Color, track: Color, modifier: Modifier = Modifier) {
    Spacer(
        modifier.fillMaxWidth().height(height).clearAndSetSemantics {}.drawBehind {
            drawRect(track)
            val span = progressSpan(fraction, size.width, layoutDirection)
            drawRect(color, Offset(span.start, 0f), Size(span.endInclusive - span.start, size.height))
        },
    )
}

package app.dinle.ui.start

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.LayoutDirection
import app.dinle.ui.theme.LocalBookColors
import kotlin.math.min

/** Both pictures are drawn on a page of 100 by 138, a phone's outline included. */
private const val PAGE_WIDTH = 100f
private const val PAGE_HEIGHT = 138f
internal const val PICTURE_RATIO = PAGE_HEIGHT / PAGE_WIDTH

private val COVER = Color(0xFF101B3F)
private val COVER_LABEL = Color(0xFFF3F6FB)
private val SHELF = listOf(Color(0xFFC22F45), Color(0xFFF3A9BA), Color(0xFFF4B63F))

private class Inks(val page: Color, val ink: Color, val flood: Color, val onFlood: Color, val pale: Color)

@Composable
private fun inks(): Inks = LocalBookColors.current.let { Inks(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, it.flood, it.onFlood, it.tint) }

/** Easy view's Now in small: the book, one very large play button, one more below it. */
@Composable
internal fun EasyPicture(modifier: Modifier = Modifier) {
    val inks = inks()
    Canvas(modifier) {
        page(inks, mirrored = layoutDirection == LayoutDirection.Rtl) {
            box(inks.pale, 8f, 8f, 84f, 38f)
            box(COVER, 14f, 14f, 18f, 27f)
            box(inks.ink, 38f, 22f, 40f, 7f)
            box(inks.flood, 8f, 46f, 84f, 58f)
            box(inks.pale, 8f, 104f, 84f, 26f)
            drawPath(openBook(), inks.ink, style = Stroke(2.4f, join = StrokeJoin.Round))
        }
        // Play points to the right in every language, as on the real button.
        page(null, mirrored = false) {
            drawPath(Path().apply { moveTo(41f, 60f); lineTo(41f, 90f); lineTo(65f, 75f); close() }, inks.onFlood)
        }
    }
}

/** Full view's Now in small: the cover on its colour, two buttons, and the desk of other books. */
@Composable
internal fun FullPicture(modifier: Modifier = Modifier) {
    val inks = inks()
    Canvas(modifier) {
        page(inks, mirrored = layoutDirection == LayoutDirection.Rtl) {
            box(inks.flood, 8f, 8f, 84f, 76f)
            box(COVER_LABEL, 15f, 15f, 28f, 42f)
            box(COVER, 15f, 36f, 28f, 21f)
            box(inks.onFlood, 49f, 42f, 24f, 9f)
            box(inks.onFlood, 15f, 66f, 38f, 11f, corner = 2f)
            drawRoundRect(inks.onFlood, Offset(58f, 67f), Size(26f, 9f), CornerRadius(2f), Stroke(1.6f))
            SHELF.forEachIndexed { i, color -> box(color, 15f + i * 26f, 92f, 18f, 27f) }
        }
    }
}

/** [draw] on the page of 100 by 138, as large as it fits and in the middle; with [inks], the phone's outline under it. */
private fun DrawScope.page(inks: Inks?, mirrored: Boolean, draw: DrawScope.() -> Unit) {
    val scale = min(size.width / PAGE_WIDTH, size.height / PAGE_HEIGHT)
    withTransform({
        translate((size.width - PAGE_WIDTH * scale) / 2, (size.height - PAGE_HEIGHT * scale) / 2)
        scale(scale, scale, Offset.Zero)
        if (mirrored) scale(-1f, 1f, Offset(PAGE_WIDTH / 2, 0f))
    }) {
        if (inks != null) {
            drawRoundRect(inks.page, Offset(1.5f, 1.5f), Size(97f, 135f), CornerRadius(9f))
            drawRoundRect(inks.ink, Offset(1.5f, 1.5f), Size(97f, 135f), CornerRadius(9f), Stroke(2f))
        }
        draw()
    }
}

private fun DrawScope.box(color: Color, x: Float, y: Float, width: Float, height: Float, corner: Float = 0f) =
    drawRoundRect(color, Offset(x, y), Size(width, height), CornerRadius(corner))

private fun openBook(): Path = Path().apply {
    moveTo(50f, 111f)
    relativeCubicTo(-4f, -3f, -9f, -3f, -13f, -2f)
    relativeLineTo(0f, 13f)
    relativeCubicTo(4f, -1f, 9f, -1f, 13f, 2f)
    relativeCubicTo(4f, -3f, 9f, -3f, 13f, -2f)
    relativeLineTo(0f, -13f)
    relativeCubicTo(-4f, -1f, -9f, -1f, -13f, 2f)
    close()
}

package app.dinle.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.dinle.ui.theme.LocalBookColors

/*
 * v1.9.0 spec §5.2: who is speaking, drawn. All coordinates are dp in the drawing the spec shows. Drawn in the draw phase
 * alone, so a motion recomposes nothing.
 */

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

// One mask, 40 × 47, drawn 36 dp wide.
private const val MASK_WIDTH = 40f
private const val MASK_HEIGHT = 47f
private const val MASK_SCALE = 0.9f
private val Face = path("M3 6C12 10 28 10 37 6V24C37 36 29 44 20 44C11 44 3 36 3 24Z")

private class Mask(eyes: String, mouth: String, /** -1: stands on the left, 1: on the right. */ val side: Int) {
    val eyes: Path = path(eyes)
    val mouth: Path = path(mouth)
}

private val Comedy = Mask("M9.5 21.5q4-5 8 0M22.5 21.5q4-5 8 0", "M10 27.5C15 29.5 25 29.5 30 27.5C29.5 35.5 25 39 20 39C15 39 10.5 35.5 10 27.5Z", side = -1)
private val Tragedy = Mask("M9 21.5q5-.5 8-4.5M31 21.5q-5-.5-8-4.5", "M11 38.5C11 31 15.5 28 20 28C24.5 28 29 31 29 38.5C25 35 15 35 11 38.5Z", side = 1)

/** Where a mask stands: its corner, how far it leans to its own side, and its size. */
internal data class MaskPose(val x: Float, val y: Float, val lean: Float, val size: Float)

/** The left mask's three places; the right one's mirror them ([RIGHT_MASK_X]). */
private val InFront = MaskPose(0f, 5f, 7f, 1f)
private val Behind = MaskPose(1f, -2f, 11f, 0.84f)
private val Apart = MaskPose(-7f, 2f, 13f, 0.92f)

private fun MaskPose.onSide(side: Int): MaskPose = if (side < 0) {
    copy(lean = -lean)
} else {
    // From the drawing: the pair is a little closer behind and when parted than a plain mirror image.
    copy(x = when (this) { InFront -> 24f; Behind -> 25f; else -> 39f })
}

/** Between its place at rest and parted; [apart] may go a little below 0 while the masks settle. */
internal fun maskPose(side: Int, front: Boolean, apart: Float): MaskPose {
    val rest = (if (front) InFront else Behind).onSide(side)
    val away = Apart.onSide(side)
    fun mix(a: Float, b: Float) = a + (b - a) * apart
    return MaskPose(mix(rest.x, away.x), mix(rest.y, away.y), mix(rest.lean, away.lean), mix(rest.size, away.size))
}

internal const val MASKS_WIDTH_DP: Int = 72
internal const val SPEAKER_ICON_DP: Int = 48
internal const val BOOK_WIDTH_DP: Int = 52

/** What the pair takes of its [MASKS_WIDTH_DP] at rest; the rest is for the motion. */
private const val MASKS_AT_REST = 60f

/** Persona: comedy on the left, tragedy on the right, one in front of the other, in Arabic too. */
@Composable
internal fun TheatreMasks(change: SpeakerChange, modifier: Modifier = Modifier) {
    val book = LocalBookColors.current
    Canvas(modifier.size(MASKS_WIDTH_DP.dp, SPEAKER_ICON_DP.dp)) {
        val apart = change.apart
        val start = if (layoutDirection == LayoutDirection.Rtl) MASKS_WIDTH_DP - MASKS_AT_REST else 0f
        val order = if (change.tragedyInFront) listOf(Comedy, Tragedy) else listOf(Tragedy, Comedy)
        order.forEachIndexed { i, mask ->
            val front = i == 1
            val rest = if (front) book.onFlood else book.floodTrack
            val pose = maskPose(mask.side, front, apart).let { it.copy(x = it.x + start) }
            drawMask(mask, pose, lerp(rest, book.onFloodSecondary, apart.coerceIn(0f, 1f)), book.flood)
        }
    }
}

private fun DrawScope.drawMask(mask: Mask, pose: MaskPose, tone: Color, ground: Color) = scale(density, pivot = Offset.Zero) {
    val centre = Offset(MASK_WIDTH * MASK_SCALE / 2, MASK_HEIGHT * MASK_SCALE / 2)
    withTransform({
        translate(pose.x, pose.y)
        rotate(pose.lean, centre)
        scale(pose.size, pose.size, centre)
        scale(MASK_SCALE, MASK_SCALE, Offset.Zero)
    }) {
        // The ground's own colour around the face keeps the two apart where they overlap.
        drawPath(Face, ground, style = Stroke(5f, join = StrokeJoin.Round))
        drawPath(Face, tone)
        drawPath(mask.eyes, ground, style = Stroke(3.2f, cap = StrokeCap.Round))
        drawPath(mask.mouth, ground)
    }
}

private val Leaf = path("M26 13C32 8.5 42 8 50 10V40C42 38 32 38.5 26 43Z")
private const val SPINE = 26f

/** The turning leaf is a shade darker until it lies down, or it could not be seen on the page under it. */
internal fun leafShade(turned: Float): Float = minOf(turned / 0.05f, (1f - turned) / 0.08f, 1f).coerceAtLeast(0f)

/** Sona: an open book. A leaf lies on each side and a third one turns from the right to the left. */
@Composable
internal fun OpenBook(page: PageTurn, modifier: Modifier = Modifier) {
    val book = LocalBookColors.current
    Canvas(modifier.size(BOOK_WIDTH_DP.dp, SPEAKER_ICON_DP.dp)) {
        fun leaf(across: Float, tone: Color) = scale(density, pivot = Offset.Zero) {
            scale(across, 1f, Offset(SPINE, 0f)) {
                drawPath(Leaf, book.flood, style = Stroke(3f, join = StrokeJoin.Round))
                drawPath(Leaf, tone)
            }
        }
        leaf(-1f, book.onFlood)
        leaf(1f, book.onFlood)
        val turned = page.turned
        if (turned > 0f) leaf(1f - 2f * turned, lerp(book.onFlood, book.onFloodSecondary, leafShade(turned)))
    }
}

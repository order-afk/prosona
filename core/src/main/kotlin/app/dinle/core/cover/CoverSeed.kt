package app.dinle.core.cover

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * v1.9.0 spec §4.1: the one colour a book's cover gives the screen, in OKLCH. [CoverColors] makes every colour on the
 * screen from it.
 */
data class CoverSeed(val lightness: Double, val chroma: Double, val hue: Double) {
    /** Too little colour to name a hue: the screen gets a plain blue-grey. */
    val isGrey: Boolean get() = chroma < MIN_CHROMA

    /**
     * One line to keep beside the cover: the rule's version, the size of the cover file it was read from, and the seed.
     * [coverBytes] tells a replaced or half-written cover from the one this seed belongs to; the line break at the end
     * tells a whole line from one cut short.
     */
    fun encode(coverBytes: Long): String = "$RULE_VERSION $coverBytes $lightness $chroma $hue\n"

    companion object {
        /** Raise it when the rule below gives any cover another seed: every stored seed is then read again. */
        private const val RULE_VERSION = 1

        /** The cover is scaled to this before [of]: enough for its colours, and quick on any phone. */
        const val SAMPLE_WIDTH: Int = 48
        const val SAMPLE_HEIGHT: Int = 72

        val GREY: CoverSeed = CoverSeed(lightness = 0.40, chroma = 0.03, hue = 265.0)

        private const val MIN_CHROMA = 0.045
        private const val MIN_LIGHTNESS = 0.12
        private const val MIN_COLOURED_SHARE = 0.06
        private const val BIN_DEGREES = 20
        private val OLD_PAPER_HUES = 55.0..115.0
        private const val OLD_PAPER_WEIGHT = 0.25

        /** The seed of a cover's pixels, in any order. A see-through pixel counts as one without colour. */
        fun of(argb: IntArray): CoverSeed {
            val bins = Array(360 / BIN_DEGREES) { Bin() }
            var coloured = 0
            for (pixel in argb) {
                if (pixel ushr 24 < 0x80) continue
                val color = Oklch.ofArgb(pixel)
                if (color.chroma < MIN_CHROMA || color.lightness < MIN_LIGHTNESS) continue
                coloured++
                bins[(color.hue / BIN_DEGREES).toInt()].add(color)
            }
            if (coloured == 0 || coloured < argb.size * MIN_COLOURED_SHARE) return GREY
            return bins.maxBy { it.weight }.mean()
        }

        /** The seed of one plain colour, for a screen that keeps the same colour whatever the book. */
        fun ofColor(argb: Int): CoverSeed = Oklch.ofArgb(argb).let { CoverSeed(it.lightness, it.chroma, it.hue) }

        /** What [encode] wrote for a cover of [coverBytes] by the rule of today; null for anything else. */
        fun decode(text: String, coverBytes: Long): CoverSeed? {
            if (!text.endsWith('\n')) return null
            val parts = text.dropLast(1).split(' ')
            if (parts.size != 5 || parts[0] != RULE_VERSION.toString() || parts[1] != coverBytes.toString()) return null
            val (lightness, chroma, hue) = parts.drop(2).map { part -> part.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null }
            return CoverSeed(lightness, chroma, hue)
        }
    }

    /** Pixels of about one hue. The strongest of them count most: the cube of the chroma. */
    private class Bin {
        var weight = 0.0
            private set
        private var lightness = 0.0
        private var chroma = 0.0
        private var x = 0.0
        private var y = 0.0

        fun add(color: Oklch) {
            // Old paint and old paper are brown and yellow everywhere, so any other real colour should win.
            val w = color.chroma * color.chroma * color.chroma * if (color.hue in OLD_PAPER_HUES) OLD_PAPER_WEIGHT else 1.0
            weight += w
            lightness += w * color.lightness
            chroma += w * color.chroma
            x += w * cos(color.hue * PI / 180)
            y += w * sin(color.hue * PI / 180)
        }

        fun mean(): CoverSeed = CoverSeed(lightness / weight, chroma / weight, Oklch.hueOf(x, y))
    }
}

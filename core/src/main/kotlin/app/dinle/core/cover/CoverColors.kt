package app.dinle.core.cover

import kotlin.math.roundToInt

/**
 * v1.9.0 spec §4.1: the colours a screen takes from one [CoverSeed], as opaque ARGB. Whatever the cover, text on
 * [flood] has at least 7:1 (11:1 in the dark theme), and [accent] at least 4.5:1 on the page and on [tint].
 */
data class CoverColors(
    /** The large coloured area. */
    val flood: Int,
    /** Titles, icons and the filled part of a bar on [flood]: white, or ink on a bright flood. */
    val onFlood: Int,
    /** Quieter text on [flood]; still 5:1. */
    val onFloodSecondary: Int,
    /** The unfilled part of a bar on [flood]. */
    val floodTrack: Int,
    /** Coloured text, icons and bars on the page itself. */
    val accent: Int,
    /** A pale (dark theme: deep) surface of the same hue. */
    val tint: Int,
    /** Behind the sentence being read. */
    val highlight: Int,
) {
    companion object {
        private val WHITE = 0xFFFFFFFF.toInt()
        private val INK = 0xFF14171F.toInt()
        private val DARK_PAGE = 0xFF15161A.toInt()

        /** A darkened yellow is mud, and a deep one is olive. */
        private val YELLOW_HUES = 72.0..118.0
        private const val BROWN_HUE = 65.0

        /** How far the lightness moves between two looks at the contrast. */
        private const val STEP = 0.005

        /**
         * [page] is the plain page the colours are drawn on: white and near-black in the app, or one of the reader's own
         * papers. [flood] is the same on every page; [accent], [tint] and [highlight] fit theirs.
         */
        fun of(seed: CoverSeed, dark: Boolean, page: Int = if (dark) DARK_PAGE else WHITE): CoverColors =
            if (dark) night(seed, page) else day(seed, page)

        private fun day(seed: CoverSeed, page: Int): CoverColors {
            val hue = seed.hue
            // Darkening dulls a colour; this gives a little back.
            val chroma = if (!seed.isGrey && seed.lightness < 0.68) minOf(seed.chroma * 1.15, 0.20) else seed.chroma
            val tint = Oklch(Oklch.ofArgb(page).lightness - 0.07, minOf(chroma, 0.045), hue).toArgb()
            val bright = !seed.isGrey && (seed.lightness >= 0.68 || hue in YELLOW_HUES)
            if (bright) {
                val flood = Oklch(maxOf(seed.lightness, 0.80), chroma.coerceIn(0.09, 0.16), hue).toArgb()
                val accent = Oklch(minOf(seed.lightness, 0.60), chroma, hue).movedUntil(5.8, page, -STEP)
                return withFlood(flood, INK, accent = accent.toArgb(), tint = tint, highlight = tint)
            }
            var start = minOf(seed.lightness, 0.56)
            // A nearly black cover still has to look like its colour.
            while (start < 0.56 && contrast(Oklch(start, chroma, hue).toArgb(), WHITE) > 9.3) start += STEP
            val flood = Oklch(start, chroma, hue).movedUntil(7.0, WHITE, -STEP)
            val accent = flood.movedUntil(5.8, page, -STEP)
            return withFlood(flood.toArgb(), WHITE, accent = accent.toArgb(), tint = tint, highlight = tint)
        }

        private fun night(seed: CoverSeed, page: Int): CoverColors {
            val hue = if (!seed.isGrey && seed.hue in YELLOW_HUES) BROWN_HUE else seed.hue
            val chroma = minOf(seed.chroma, 0.13)
            val pageLightness = Oklch.ofArgb(page).lightness
            // On pure black a step up from the page would still look black, so both have a floor.
            return withFlood(
                flood = Oklch(0.42, chroma, hue).movedUntil(11.0, WHITE, -STEP).toArgb(),
                onFlood = WHITE,
                accent = Oklch(0.60, chroma, hue).movedUntil(7.0, page, STEP).toArgb(),
                tint = Oklch(maxOf(pageLightness + 0.07, 0.24), minOf(chroma, 0.05), hue).toArgb(),
                highlight = Oklch(maxOf(pageLightness + 0.16, 0.31), minOf(chroma, 0.08), hue).toArgb(),
            )
        }

        private fun withFlood(flood: Int, onFlood: Int, accent: Int, tint: Int, highlight: Int): CoverColors {
            // Towards the flood by 30%, and by less where that would be too faint to read.
            val secondary = generateSequence(0.30) { it - 0.02 }.map { mix(onFlood, flood, it) }.first { contrast(it, flood) >= 5.0 }
            return CoverColors(flood, onFlood, secondary, floodTrack = mix(flood, onFlood, 0.28), accent, tint, highlight)
        }

        /** This colour, made lighter or darker by [step] until it has [ratio] against [background]. */
        private fun Oklch.movedUntil(ratio: Double, background: Int, step: Double): Oklch {
            var color = this
            while (contrast(color.toArgb(), background) < ratio && color.lightness in 0.0..1.0) {
                color = color.copy(lightness = color.lightness + step)
            }
            return color
        }

        /** [from] with [share] of [to] mixed in, channel by channel. */
        private fun mix(from: Int, to: Int, share: Double): Int = listOf(16, 8, 0).fold(0xFF) { argb, shift ->
            val a = from shr shift and 0xFF
            val b = to shr shift and 0xFF
            (argb shl 8) or (a + (b - a) * share).roundToInt()
        }
    }
}

package app.dinle.core.cover

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A colour as [lightness] (0..1), [chroma] (0 is grey) and [hue] (degrees, 0 until 360). In OKLCH a step in lightness
 * looks the same size in every hue, which is what lets one rule darken a yellow and a blue alike. The matrices are Björn
 * Ottosson's, as CSS Color 4 uses them.
 */
internal data class Oklch(val lightness: Double, val chroma: Double, val hue: Double) {
    /** Opaque ARGB. A colour the screen cannot show loses chroma, never lightness or hue: contrast hangs on lightness. */
    fun toArgb(): Int {
        var c = chroma
        var rgb = linearRgb(c)
        while (c > 0 && rgb.any { it < -GAMUT_SLACK || it > 1 + GAMUT_SLACK }) {
            c = (c - CHROMA_STEP).coerceAtLeast(0.0)
            rgb = linearRgb(c)
        }
        return rgb.fold(0xFF) { argb, channel -> (argb shl 8) or (encodeGamma(channel.coerceIn(0.0, 1.0)) * 255).roundToInt() }
    }

    private fun linearRgb(chroma: Double): DoubleArray {
        val a = chroma * cos(hue * PI / 180)
        val b = chroma * sin(hue * PI / 180)
        val l = (lightness + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val m = (lightness - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val s = (lightness - 0.0894841775 * a - 1.2914855480 * b).pow(3)
        return doubleArrayOf(
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        )
    }

    companion object {
        private const val CHROMA_STEP = 0.004
        private const val GAMUT_SLACK = 0.0005

        /** Alpha is ignored. */
        fun ofArgb(argb: Int): Oklch {
            val r = decodeGamma(argb shr 16 and 0xFF)
            val g = decodeGamma(argb shr 8 and 0xFF)
            val b = decodeGamma(argb and 0xFF)
            val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
            val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
            val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
            val labA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
            val labB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
            return Oklch(
                lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
                chroma = hypot(labA, labB),
                hue = hueOf(labA, labB),
            )
        }

        /** The direction of ([x], [y]) in degrees, 0 until 360. */
        fun hueOf(x: Double, y: Double): Double {
            val hue = (atan2(y, x) * 180 / PI).mod(360.0)
            // A hair below zero rounds up to a full turn.
            return if (hue < 360.0) hue else 0.0
        }
    }
}

/** WCAG 2.1 contrast of two opaque colours, 1..21. */
internal fun contrast(a: Int, b: Int): Double {
    val first = luminance(a)
    val second = luminance(b)
    return (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
}

private fun luminance(argb: Int): Double =
    0.2126 * decodeGamma(argb shr 16 and 0xFF) + 0.7152 * decodeGamma(argb shr 8 and 0xFF) + 0.0722 * decodeGamma(argb and 0xFF)

private fun decodeGamma(channel: Int): Double {
    val c = channel / 255.0
    return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}

private fun encodeGamma(linear: Double): Double =
    if (linear <= 0.0031308) 12.92 * linear else 1.055 * linear.pow(1 / 2.4) - 0.055

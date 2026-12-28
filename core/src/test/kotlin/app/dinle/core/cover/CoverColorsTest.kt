package app.dinle.core.cover

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.pow

/** v1.9.0 spec §4.1 and §4.2: the colours a screen gets from a cover, and that text on them can always be read. */
class CoverColorsTest {
    private fun assertColor(name: String, expected: String, actual: Int) {
        val want = expected.removePrefix("#").toInt(16)
        val near = listOf(16, 8, 0).all { abs((want shr it and 0xFF) - (actual shr it and 0xFF)) <= 2 }
        assertTrue("$name: expected $expected, was ${hex(actual)}", near)
        assertEquals("$name is opaque", 0xFF, actual ushr 24)
    }

    private fun hex(argb: Int): String = "#" + (argb and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

    /** WCAG 2.1 contrast, written here on its own so that a mistake in the rule's own copy shows. */
    private fun contrast(a: Int, b: Int): Double {
        fun luminance(argb: Int): Double = listOf(16 to 0.2126, 8 to 0.7152, 0 to 0.0722).sumOf { (shift, weight) ->
            val c = (argb shr shift and 0xFF) / 255.0
            weight * if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        val (dark, light) = listOf(luminance(a), luminance(b)).sorted()
        return (light + 0.05) / (dark + 0.05)
    }

    /** §4.2's table, worked out by the prototype and not by this code. */
    private data class Row(
        val name: String,
        val seed: CoverSeed,
        val flood: String,
        val text: String,
        val accent: String,
        val tint: String,
        val darkFlood: String,
        val darkAccent: String,
        val darkHighlight: String,
    )

    private val table = listOf(
        Row("blue", CoverSeed(0.42, 0.14, 266.0), "#2342A3", "#FFFFFF", "#2342A3", "#DEE8FF", "#1D3580", "#7DA0F4", "#293B67"),
        Row("red", CoverSeed(0.54, 0.18, 18.0), "#B20533", "#FFFFFF", "#B20533", "#FDE0E0", "#751424", "#EE8489", "#60292D"),
        Row("green", CoverSeed(0.64, 0.13, 124.0), "#4A6000", "#FFFFFF", "#4A6000", "#E1EECD", "#314101", "#8EAC4A", "#34440C"),
        Row("pink", CoverSeed(0.77, 0.09, 4.0), "#F0A6B7", "#14171F", "#925061", "#FFDEE5", "#642739", "#D58D9E", "#5F2938"),
        Row("yellow", CoverSeed(0.81, 0.15, 79.0), "#F4B43A", "#14171F", "#865D00", "#F8E5C7", "#5A3200", "#DC9242", "#593301"),
        Row("dark olive", CoverSeed(0.40, 0.07, 95.0), "#D0BE79", "#14171F", "#554703", "#F1E8C7", "#56340E", "#C29A75", "#56340E"),
        Row("grey", CoverSeed.GREY, "#404858", "#FFFFFF", "#404858", "#DEE8FD", "#343C4C", "#98A2B5", "#353D4D"),
    )

    @Test
    fun `the reference covers get the approved colours in the light theme`() {
        for (row in table) {
            val colors = CoverColors.of(row.seed, dark = false)
            assertColor("${row.name} flood", row.flood, colors.flood)
            assertColor("${row.name} text", row.text, colors.onFlood)
            assertColor("${row.name} accent", row.accent, colors.accent)
            assertColor("${row.name} tint", row.tint, colors.tint)
            assertColor("${row.name} highlight", row.tint, colors.highlight)
        }
    }

    @Test
    fun `the reference covers get the approved colours in the dark theme`() {
        for (row in table) {
            val colors = CoverColors.of(row.seed, dark = true)
            assertColor("${row.name} flood", row.darkFlood, colors.flood)
            assertColor("${row.name} text", "#FFFFFF", colors.onFlood)
            assertColor("${row.name} accent", row.darkAccent, colors.accent)
            assertColor("${row.name} highlight", row.darkHighlight, colors.highlight)
        }
    }

    /** The reader's own pages: warmer than white, or darker than the app's dark page. Each with its ink. */
    private val readerPages = listOf(
        Triple("Paper", 0xFFFAF6EF, 0xFF292521),
        Triple("Sepia", 0xFFF2E8D5, 0xFF3A2E22),
        Triple("Night", 0xFF16130F, 0xFFE9E0CF),
        Triple("Black", 0xFF000000, 0xFFDCD4C8),
    )

    @Test
    fun `on the reader's own pages the colours fit the page and stay readable`() {
        for ((name, page, ink) in readerPages) {
            val dark = name in listOf("Night", "Black")
            for (seed in SEEDS) {
                val colors = CoverColors.of(seed, dark, page.toInt())
                fun assertAtLeast(floor: Double, what: String, a: Int, b: Int) =
                    assertTrue("$name $seed: $what is ${contrast(a, b)}:1", contrast(a, b) >= floor)
                assertAtLeast(if (dark) 7.0 else 5.8, "accent on the page", colors.accent, page.toInt())
                assertAtLeast(4.5, "accent on its tint", colors.accent, colors.tint)
                assertAtLeast(7.0, "ink on the highlight", ink.toInt(), colors.highlight)
                assertAtLeast(if (dark) 1.4 else 1.15, "the highlight against the page", colors.highlight, page.toInt())
            }
        }
    }

    @Test
    fun `the flood does not depend on the page`() {
        val seed = table.first().seed
        for ((name, page, _) in readerPages) {
            val dark = name in listOf("Night", "Black")
            assertEquals(name, CoverColors.of(seed, dark).flood, CoverColors.of(seed, dark, page.toInt()).flood)
        }
    }

    /** Far more colours than covers have: every hue, from black to white and from pale to neon, and a grey. */
    private companion object {
        val SEEDS: List<CoverSeed> = buildList {
            add(CoverSeed.GREY)
            for (lightness in 12..98 step 4) for (chroma in 45..325 step 40) for (hue in 0 until 360 step 6) {
                add(CoverSeed(lightness / 100.0, chroma / 1000.0, hue.toDouble()))
            }
        }
        val DAY: List<CoverColors> by lazy { SEEDS.map { CoverColors.of(it, dark = false) } }
        val NIGHT: List<CoverColors> by lazy { SEEDS.map { CoverColors.of(it, dark = true) } }
    }

    private fun assertReadable(dark: Boolean, what: String, atLeast: Double, pair: (CoverColors) -> Pair<Int, Int>) {
        val (seed, ratio) = SEEDS.zip(if (dark) NIGHT else DAY) { seed, colors ->
            val (text, background) = pair(colors)
            seed to contrast(text, background)
        }.minBy { it.second }
        assertTrue("$what falls to $ratio:1 for $seed (dark=$dark)", ratio >= atLeast)
    }

    private fun argb(rgb: Long): Int = (0xFF000000 or rgb).toInt()

    @Test
    fun `text on the flood can be read whatever the cover`() {
        assertReadable(dark = false, "text on the flood", 7.0) { it.onFlood to it.flood }
        assertReadable(dark = true, "text on the flood", 11.0) { it.onFlood to it.flood }
        for (dark in listOf(false, true)) {
            assertReadable(dark, "secondary text on the flood", 5.0) { it.onFloodSecondary to it.flood }
        }
    }

    @Test
    fun `coloured text can be read on the page and on its tint whatever the cover`() {
        assertReadable(dark = false, "accent on white", 5.8) { it.accent to argb(0xFFFFFF) }
        assertReadable(dark = true, "accent on the dark page", 7.0) { it.accent to argb(0x15161A) }
        for (dark in listOf(false, true)) assertReadable(dark, "accent on its tint", 4.5) { it.accent to it.tint }
    }

    @Test
    fun `the sentence being read can be read whatever the cover`() {
        assertReadable(dark = false, "ink on the highlight", 7.0) { argb(0x14171F) to it.highlight }
        assertReadable(dark = true, "ink on the highlight", 7.0) { argb(0xF1F2F5) to it.highlight }
    }

    @Test
    fun `the unfilled part of a bar stands apart from the filled part`() {
        for (dark in listOf(false, true)) assertReadable(dark, "filled against unfilled", 3.0) { it.onFlood to it.floodTrack }
    }
}

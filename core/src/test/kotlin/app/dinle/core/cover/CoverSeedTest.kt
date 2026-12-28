package app.dinle.core.cover

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §4.1, "Seed": which of a cover's colours the screen takes. */
class CoverSeedTest {
    /** Each pair is a colour and how many of the cover's 100 pixels have it. */
    private fun cover(vararg areas: Pair<Long, Int>): IntArray {
        require(areas.sumOf { it.second } == 100)
        return areas.flatMap { (argb, count) -> List(count) { argb.toInt() } }.toIntArray()
    }

    private fun assertHue(expected: Double, seed: CoverSeed) {
        assertFalse("grey", seed.isGrey)
        assertEquals(expected, seed.hue, 1.0)
    }

    @Test
    fun `a cover of one colour gives that colour`() {
        // CSS Color 4 gives sRGB red as oklch(0.628 0.2577 29.23).
        val seed = CoverSeed.of(cover(0xFFFF0000 to 100))
        assertEquals(0.628, seed.lightness, 0.001)
        assertEquals(0.2577, seed.chroma, 0.001)
        assertEquals(29.23, seed.hue, 0.1)
    }

    @Test
    fun `black, white and grey print has no colour`() {
        val seed = CoverSeed.of(cover(0xFF000000 to 30, 0xFFFFFFFF to 40, 0xFF808080 to 30))
        assertEquals(CoverSeed.GREY, seed)
        assertTrue(seed.isGrey)
    }

    @Test
    fun `a stamp smaller than six percent leaves a grey cover grey`() {
        assertEquals(CoverSeed.GREY, CoverSeed.of(cover(0xFF888888 to 95, 0xFFFF0000 to 5)))
        assertHue(29.23, CoverSeed.of(cover(0xFF888888 to 94, 0xFFFF0000 to 6)))
    }

    @Test
    fun `a near-black red is not a colour`() {
        // sRGB #100000 has a measurable hue but L 0.11: the eye sees black.
        assertEquals(CoverSeed.GREY, CoverSeed.of(cover(0xFF100000 to 100)))
    }

    @Test
    fun `a small vivid area beats a large dull one`() {
        // Slate blue (C 0.06) nearly everywhere, pure red on a tenth of the cover.
        assertHue(29.23, CoverSeed.of(cover(0xFF4A6180 to 90, 0xFFFF0000 to 10)))
    }

    @Test
    fun `old paper gives way to any other real colour`() {
        // Brown (hue 64, C 0.09) covers four times what the equally strong blue does.
        assertHue(253.8, CoverSeed.of(cover(0xFF8F5F2F to 80, 0xFF3D6799 to 20)))
    }

    @Test
    fun `a cover that is only brown stays brown`() {
        assertHue(63.7, CoverSeed.of(cover(0xFF8F5F2F to 100)))
    }

    @Test
    fun `see-through pixels are no colour`() {
        assertEquals(CoverSeed.GREY, CoverSeed.of(cover(0x00FF0000L to 100)))
        assertHue(29.23, CoverSeed.of(cover(0x000000FFL to 60, 0xFFFF0000 to 40)))
    }

    @Test
    fun `a hue a hair below zero is not a full turn`() {
        // Rounding makes 360 - 1e-15 exactly 360.0, which is no hue and has no bin.
        assertEquals(0.0, Oklch.hueOf(x = 1.0, y = -1e-17), 0.0)
    }

    @Test
    fun `no pixels at all is a grey cover`() {
        assertEquals(CoverSeed.GREY, CoverSeed.of(IntArray(0)))
    }

    @Test
    fun `one fixed colour is a seed too`() {
        // Terracotta: oklch(0.503 0.124 41). Graphite is a grey whatever its trace of warmth.
        val terracotta = CoverSeed.ofColor(0xFF9D4725.toInt())
        assertEquals(0.503, terracotta.lightness, 0.001)
        assertEquals(0.124, terracotta.chroma, 0.001)
        assertEquals(40.97, terracotta.hue, 0.1)
        assertTrue(CoverSeed.ofColor(0xFF4A4642.toInt()).isGrey)
    }

    @Test
    fun `a written seed reads back the same`() {
        val seed = CoverSeed.of(cover(0xFF3D6799 to 100))
        assertEquals(seed, CoverSeed.decode(seed.encode(coverBytes = 41_203), coverBytes = 41_203))
        assertEquals(CoverSeed.GREY, CoverSeed.decode(CoverSeed.GREY.encode(coverBytes = 7), coverBytes = 7))
    }

    @Test
    fun `a seed of another cover, another rule or a broken file is not used`() {
        val text = CoverSeed.GREY.encode(coverBytes = 41_203)
        assertNull("the cover file changed", CoverSeed.decode(text, coverBytes = 41_204))
        assertNull("an older rule", CoverSeed.decode("0" + text.dropWhile { it != ' ' }, coverBytes = 41_203))
        for (broken in listOf("", " ", "x", text.dropLast(6).substringBeforeLast(' '), "$text 1", text.dropLast(1), text.dropLast(2), text.replace("265.0", "NaN"))) {
            assertNull("\"$broken\"", CoverSeed.decode(broken, coverBytes = 41_203))
        }
    }
}

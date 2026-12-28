package app.dinle.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FittedTextTest {
    /** Half an em to a letter, as a stand-in for the measurer. */
    private fun width(letters: Int): (Float) -> Float = { sp -> letters * sp * 0.5f }

    @Test
    fun `a text with room keeps its size`() = assertEquals(54f, fittedSp(54f, room = 120f, widthAt = width(4)), 0f)

    @Test
    fun `a text without room is as large as fits`() {
        val sp = fittedSp(54f, room = 100f, widthAt = width(8))
        assertTrue("$sp", sp in 24f..25f)
    }

    @Test
    fun `it stops at the smallest readable size`() = assertEquals(MIN_FITTED_SP, fittedSp(54f, room = 1f, widthAt = width(8)), 0f)

    /** Android 14 enlarges small text more than large text, so the width is not in proportion to the size. */
    @Test
    fun `it holds where the width shrinks slower than the size`() {
        val slow: (Float) -> Float = { sp -> 60f + sp * 2f }
        val sp = fittedSp(54f, room = 100f, widthAt = slow)
        assertTrue("$sp", slow(sp) <= 100f && sp > 18f)
    }
}

package app.dinle.ui.reader

import app.dinle.ui.ALL_LOCALES
import app.dinle.ui.FontAdvances
import app.dinle.ui.common.MIN_FITTED_SP
import app.dinle.ui.localeStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v1.9.0: speed and sleep share what the three buttons leave of the transport's row. Their words shrink to fit, but never
 * below the size they have at font scale 1.0, so there they must fit. The drawn result: `DockMatrixTest` (`-PreleaseQa`).
 */
class ListenBarFitTest {
    /** One side of the row on the stage (its play button is the larger one), by the phone's width. */
    private fun side(phone: Float): Float = if (phone >= 360f) (phone - 2 * 24f - 2 * 56f - 76f) / 2 else (phone - 2 * 16f - 2 * 48f - 76f) / 2

    @Test
    fun aSetTimerIsNamedWholeUnderTheMoon() {
        for (phone in listOf(320f, 360f, 412f)) for (language in ALL_LOCALES) {
            for (words in listOf(localeStrings(language).getValue("dock_sleep_chapter_end"), "10:48 PM", "23:45")) {
                val width = FontAdvances.BOLD.widthSp(words, MIN_FITTED_SP)
                assertTrue("$phone $language $words: $width in ${side(phone)}", width <= side(phone))
            }
        }
    }

    @Test
    fun theSpeedKeepsItsSizeAt200Percent() {
        assertTrue(FontAdvances.BOLD.widthSp("1.2×", 17f) * 1.5f <= side(360f))
    }

    @Test
    fun anErrorsRowsFollowTheFontScaleAlone() {
        assertEquals(1, dockStatusRows(1.0f))
        assertEquals(1, dockStatusRows(1.29f))
        assertEquals(2, dockStatusRows(1.3f))
        assertEquals(2, dockStatusRows(2.0f))
    }
}

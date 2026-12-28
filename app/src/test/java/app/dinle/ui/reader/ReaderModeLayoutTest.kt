package app.dinle.ui.reader

import androidx.compose.ui.graphics.Color
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.model.Chapter
import app.dinle.data.AccentPalette
import app.dinle.ui.theme.Palette
import app.dinle.ui.theme.colorSchemeFor
import app.dinle.ui.theme.seed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The 3-mode reader's surfaces, the stage's two layouts and the Read mode's numbers. The bar itself: `LayoutMatrixTest`. */
class ReaderModeLayoutTest {
    @Test
    fun amoledKeepsEveryModeSurfacePureBlackForEveryAccent() {
        for (accent in AccentPalette.entries) {
            assertEquals("$accent", Color.Black, colorSchemeFor(Palette.BLACK, accent.seed).readerModeSurface())
        }
    }

    @Test
    fun theModeSurfaceIsThePaletteBackgroundElsewhere() {
        for (palette in Palette.entries) {
            val scheme = colorSchemeFor(palette)
            assertEquals("$palette", scheme.background, scheme.readerModeSurface())
        }
    }

    @Test
    fun theStageStacksOnAPortraitPhoneAndGoesSideBySideInLandscapeOrWhenShort() {
        assertFalse(listenStageSideBySide(360f, 740f))
        assertTrue(listenStageSideBySide(740f, 360f))
        // Beside a cover a narrow window has no room for the transport, however short it is.
        assertFalse(listenStageSideBySide(360f, 450f)) // a small phone, less its bars
        assertFalse(listenStageSideBySide(360f, 300f)) // split screen
    }

    private fun book(vararg chars: Int) = Book(
        id = BookId("b"),
        title = "T",
        author = null,
        language = BookLanguage.EN,
        chapters = chars.mapIndexed { i, c -> Chapter(i, "c$i.xhtml", "C$i", c, chars.take(i).sum()) },
        coverPath = null,
        textVersion = 2,
    )

    @Test
    fun bookProgressCountsTheChaptersBeforeAndTheOffsetIn() {
        val b = book(100, 300, 600)
        assertEquals(0f, bookFraction(b, 0, 0)!!, 0.0001f)
        assertEquals(0.25f, bookFraction(b, 1, 150)!!, 0.0001f)
        assertEquals(1f, bookFraction(b, 2, 10_000)!!, 0.0001f)
        assertNull(bookFraction(b, 7, 0))
        assertNull(bookFraction(book(0), 0, 0))
    }

    @Test
    fun theReadPercentNeverClaimsTheEndEarly() {
        assertEquals(0, readPercent(0f))
        assertEquals(42, readPercent(0.4299f))
        assertEquals(99, readPercent(0.9999f))
        assertEquals(100, readPercent(1f))
    }
}

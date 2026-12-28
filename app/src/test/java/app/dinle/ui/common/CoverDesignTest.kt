package app.dinle.ui.common

import app.dinle.core.model.BookLanguage
import app.dinle.ui.theme.Palette
import app.dinle.ui.theme.bookColorsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer
import kotlin.math.abs

/** Pinned: a book's generated cover must keep its place in the list of colours from one release to the next. */
class CoverDesignTest {
    @Test fun turkishTitle() = assertEquals(6, coverClothIndex("Kürk Mantolu Madonna", "Sabahattin Ali"))

    @Test fun englishTitle() = assertEquals(5, coverClothIndex("Pride and Prejudice", "Jane Austen"))

    @Test fun caseAndOuterSpaceDoNotMatter() = assertEquals(5, coverClothIndex("  PRIDE AND PREJUDICE ", "Jane Austen"))

    @Test fun decomposedTextMatchesPrecomposed() {
        val decomposed = Normalizer.normalize("Kürk Mantolu Madonna", Normalizer.Form.NFD)
        assertTrue(decomposed.length > "Kürk Mantolu Madonna".length)
        assertEquals(6, coverClothIndex(decomposed, "Sabahattin Ali"))
    }

    @Test fun alwaysInRange() {
        listOf("", "a", "İstanbul", "ıIiİ", "x".repeat(500), "\u0000", "🙂").forEach { t ->
            assertTrue(coverClothIndex(t, t.reversed()) in 0..7)
        }
        assertEquals(8, COVER_SEEDS.size)
    }

    @Test fun theColourFollowsTheIndex() {
        assertEquals(COVER_SEEDS[6], generatedCoverSeed("Kürk Mantolu Madonna", "Sabahattin Ali"))
        assertEquals(COVER_SEEDS[5], generatedCoverSeed("Pride and Prejudice", "Jane Austen"))
    }

    /** A shelf of books without covers should not look like one book eight times. */
    @Test fun theEightCoversAreToldApart() {
        val floods = COVER_SEEDS.map { bookColorsFor(it, Palette.LIGHT).flood }
        floods.forEachIndexed { i, a ->
            floods.drop(i + 1).forEachIndexed { j, b ->
                val distance = maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))
                assertTrue("colours $i and ${i + 1 + j} are alike", distance >= 0.15f)
            }
        }
        assertTrue("none is a grey", COVER_SEEDS.none { it.isGrey })
    }

    @Test fun theInitialIsACapitalInTheBooksOwnLanguage() {
        assertEquals("K", coverInitial("Kaşağı", BookLanguage.TR))
        assertEquals("İ", coverInitial("ince Memed", BookLanguage.TR))
        assertEquals("I", coverInitial("ince Memed", BookLanguage.EN))
        assertEquals("В", coverInitial("«война и мир»", BookLanguage.RU))
        assertEquals("أ", coverInitial("ألف ليلة وليلة", BookLanguage.AR))
        assertEquals("1", coverInitial("  1984", BookLanguage.EN))
    }

    @Test fun aLetterKeepsItsMarks() {
        assertEquals("É", Normalizer.normalize(coverInitial("E\u0301tranger", BookLanguage.FR)!!, Normalizer.Form.NFC))
    }

    @Test fun aTitleWithoutLettersHasNoInitial() {
        listOf("", "   ", "…", "🙂").forEach { assertNull("\"$it\"", coverInitial(it, BookLanguage.EN)) }
    }
}

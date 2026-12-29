package app.dinle.ui.journal

import app.dinle.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.YearMonth
import java.util.Locale

/** The Journal's calendar in the interface's own letters and figures. */
class CalendarTextTest {
    private val december = YearMonth.of(2026, 12)

    private fun locale(language: AppLanguage): Locale = Locale.forLanguageTag(language.tag!!)

    /** `getString("%d")` writes Nepali and Bengali figures; a year in Latin ones beside them came from another language. */
    @Test
    fun theYearHasTheFiguresOfTheLanguage() {
        assertTrue(monthText(december, locale(AppLanguage.NE)), monthText(december, locale(AppLanguage.NE)).endsWith("२०२६"))
        assertTrue(monthText(december, locale(AppLanguage.BN)), monthText(december, locale(AppLanguage.BN)).endsWith("২০২৬"))
        assertEquals("Aralık 2026", monthText(december, locale(AppLanguage.TR)))
        assertTrue("२९" in dayFormat(locale(AppLanguage.NE)).format(december.atDay(29)))
    }

    @Test
    fun everyDayOfTheWeekHasAName() {
        AppLanguage.entries.filter { it.tag != null }.forEach { language ->
            val names = weekdayNames(DayOfWeek.MONDAY, locale(language))
            assertEquals("$language", 7, names.size)
            assertTrue("$language $names", names.none { it.isBlank() })
        }
    }

    /** Unicode's data has the English S M T W T F S for these two. */
    @Test
    fun urduAndSwahiliDaysAreNotEnglishOnes() {
        assertEquals(listOf("ا", "پ", "م", "ب", "ج", "ج", "ہ"), weekdayNames(DayOfWeek.SUNDAY, locale(AppLanguage.UR)))
        assertEquals(listOf("Jtt", "Jnn", "Jtn", "Alh", "Iju", "Jms", "Jpl"), weekdayNames(DayOfWeek.MONDAY, locale(AppLanguage.SW)))
    }
}

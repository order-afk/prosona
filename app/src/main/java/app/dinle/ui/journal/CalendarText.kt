package app.dinle.ui.journal

import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** java.time writes Latin figures unless told otherwise; every other number on the page has the language's own. */
private fun DateTimeFormatter.inFiguresOf(locale: Locale): DateTimeFormatter = withDecimalStyle(DecimalStyle.of(locale))

/** "December 2026". */
internal fun monthText(month: YearMonth, locale: Locale): String =
    DateTimeFormatter.ofPattern("LLLL yyyy", locale).inFiguresOf(locale).format(month).replaceFirstChar { it.titlecase(locale) }

/** "December 29, 2026", for TalkBack on a day of the calendar. */
internal fun dayFormat(locale: Locale): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale).inFiguresOf(locale)

/** The heads of the calendar's columns, from [firstDay]: a letter, or as few as the language uses, to fit at 200%. */
internal fun weekdayNames(firstDay: DayOfWeek, locale: Locale): List<String> = List(7) { i ->
    val day = firstDay.plus(i.toLong())
    OWN_WEEKDAYS[locale.language]?.get(day.value - 1) ?: day.getDisplayName(TextStyle.NARROW, locale)
}

/** Monday first. For these languages Unicode's one-letter names are the English ones. */
private val OWN_WEEKDAYS: Map<String, List<String>> = mapOf(
    "ur" to listOf("پ", "م", "ب", "ج", "ج", "ہ", "ا"),
    "sw" to listOf("Jtt", "Jnn", "Jtn", "Alh", "Iju", "Jms", "Jpl"),
)

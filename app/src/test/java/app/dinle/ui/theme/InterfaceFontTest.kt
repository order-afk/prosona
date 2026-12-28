package app.dinle.ui.theme

import androidx.compose.ui.text.font.FontFamily
import app.dinle.data.AppLanguage
import app.dinle.ui.FontAdvances
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** v1.9.0 spec §5: the interface is set in Hanken Grotesk exactly where it has the letters. */
class InterfaceFontTest {
    private val hanken = FontAdvances(File("src/main/res/font/hanken_grotesk_variable.ttf"))

    /** Every letter of the interface in [language], from its own strings.xml. */
    private fun letters(language: AppLanguage): Set<Char> {
        val folder = when (language) {
            AppLanguage.EN -> "values"
            AppLanguage.ID -> "values-in"
            else -> "values-${language.tag}"
        }
        val text = Regex(">([^<]*)</(string|item)>").findAll(File("src/main/res/$folder/strings.xml").readText())
        return text.flatMap { it.groupValues[1].asIterable() }.filter { it.isLetter() }.toSet()
    }

    @Test
    fun everyLanguageIsDrawnInAFontThatHasItsLetters() {
        AppLanguage.entries.filter { it.tag != null }.forEach { language ->
            val missing = letters(language).filterNot(hanken::has)
            val expected = if (missing.isEmpty()) HankenGrotesk else FontFamily.Default
            assertEquals("$language, missing in Hanken Grotesk: $missing", expected, interfaceFont(language.tag!!))
        }
    }

    @Test
    fun aRegionDoesNotMatterAndAnUnknownLanguageHasLatinLetters() {
        assertEquals(HankenGrotesk, interfaceFont("sw"))
        assertEquals(HankenGrotesk, interfaceFont(""))
    }
}

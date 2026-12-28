package app.dinle.core.text

import org.junit.Assert.assertEquals
import org.junit.Test

class TurkishNumbersTest {
    @Test
    fun goldenCardinalsAndOrdinals() {
        for ((number, cardinal, ordinal) in Golden.rows("turkish_numbers.txt")) {
            assertEquals("cardinal $number", cardinal, TurkishNumbers.cardinal(number.toLong()))
            assertEquals("ordinal $number", ordinal, TurkishNumbers.ordinal(number.toLong()))
        }
    }

    @Test
    fun percentWithDecimalAndSuffix() =
        assertEquals("yüzde üç virgül beşi", TurkishNumbers.normalize("%3,5'i"))

    @Test
    fun decimalWithLeadingZeroDigits() = assertEquals("iki virgül sıfır beş", TurkishNumbers.normalize("2,05"))

    @Test
    fun timeWithColon() = assertEquals("saat yirmi üç kırk beş", TurkishNumbers.normalize("saat 23:45"))

    @Test
    fun sentenceFinalNumberStaysCardinal() = assertEquals("yıl bin dokuz yüz doksan.", TurkishNumbers.normalize("yıl 1990."))

    @Test
    fun hugeNumberIsReadDigitByDigit() =
        assertEquals("bir iki üç dört beş altı yedi sekiz dokuz sıfır bir iki üç dört", TurkishNumbers.normalize("12345678901234"))

    @Test
    fun thousandsDotsAreNotATime() = assertEquals("on iki bin beş yüz", TurkishNumbers.normalize("12.500"))

    @Test
    fun dortSoftensBeforeAVowelSuffix() {
        assertEquals("dörde", TurkishNumbers.normalize("4'e"))
        assertEquals("dördü", TurkishNumbers.normalize("4'ü"))
        assertEquals("dördüncü", TurkishNumbers.normalize("4'üncü"))
        assertEquals("bin dokuz yüz on dördün", TurkishNumbers.normalize("1914'ün"))
        assertEquals("saat on yediyi yirmi dörde", TurkishNumbers.normalize("saat 17'yi 24'e"))
        assertEquals("on sekiz otuz dörde", TurkishNumbers.normalize("18:34'e"))
        assertEquals("yüzde dördü", TurkishNumbers.normalize("%4'ü"))
        assertEquals("iki virgül dördü", TurkishNumbers.normalize("2,4'ü"))
    }

    @Test
    fun dortStaysHardBeforeAConsonantOrAlone() {
        assertEquals("bin dokuz yüz on dörtte", TurkishNumbers.normalize("1914'te"))
        assertEquals("dörtlük", TurkishNumbers.normalize("4'lük"))
        assertEquals("dört elma", TurkishNumbers.normalize("4 elma"))
        assertEquals("kırkı", TurkishNumbers.normalize("40'ı"))
    }
}

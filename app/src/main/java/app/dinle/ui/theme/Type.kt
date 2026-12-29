package app.dinle.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.ui.reader.ReaderTextShaping

/** Spec §5.1 (D3): the default for books. The heaviest bundled weight is SemiBold: never ask Literata for Bold. */
val Literata: FontFamily = FontFamily(
    Font(R.font.literata_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.literata_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.literata_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.literata_semibold_italic, FontWeight.SemiBold, FontStyle.Italic),
)

/** v1.9.0 spec §5: the interface's own type, one variable file. Every weight the interface uses is named here. */
val HankenGrotesk: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold).map { weight ->
        Font(R.font.hanken_grotesk_variable, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    },
)

/** Languages (ISO 639) written in letters Hanken Grotesk does not have. */
private val OTHER_SCRIPTS: Set<String> = setOf("ru", "uk", "hi", "ne", "bn", "ar", "ur")

/**
 * The type for an interface, or a generated cover, in [language]. Where Hanken Grotesk lacks the letters the phone's own font draws everything:
 * mixed with it, the figures and the odd Latin word would come from another font than the sentence around them.
 */
fun interfaceFont(language: String): FontFamily = if (language in OTHER_SCRIPTS) FontFamily.Default else HankenGrotesk

private val M3 = Typography()

/**
 * Spec §5.2, v1.9.0: titles are bold rather than serif. displayX and headlineLarge take the nearest row above them,
 * headlineMedium.
 */
fun dinleTypography(family: FontFamily): Typography {
    fun style(base: TextStyle, size: Int, line: Int, weight: FontWeight): TextStyle = base.copy(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = NO_LIGATURES,
    )
    val headlineMedium = style(M3.headlineMedium, 28, 36, FontWeight.ExtraBold)
    return Typography(
        displayLarge = headlineMedium,
        displayMedium = headlineMedium,
        displaySmall = headlineMedium,
        headlineLarge = headlineMedium,
        headlineMedium = headlineMedium,
        headlineSmall = style(M3.headlineSmall, 24, 32, FontWeight.ExtraBold),
        titleLarge = style(M3.titleLarge, 20, 26, FontWeight.ExtraBold),
        titleMedium = style(M3.titleMedium, 16, 20, FontWeight.Bold),
        titleSmall = style(M3.titleSmall, 14, 18, FontWeight.Bold),
        bodyLarge = style(M3.bodyLarge, 16, 24, FontWeight.Normal),
        bodyMedium = style(M3.bodyMedium, 14, 20, FontWeight.Normal),
        bodySmall = style(M3.bodySmall, 12, 16, FontWeight.Normal),
        labelLarge = style(M3.labelLarge, 14, 20, FontWeight.SemiBold),
        labelMedium = style(M3.labelMedium, 12, 16, FontWeight.SemiBold),
        labelSmall = style(M3.labelSmall, 11, 16, FontWeight.SemiBold),
    )
}

/** Hanken Grotesk's `fi` swallows the dot of the i, which in Turkish is another letter. */
private const val NO_LIGATURES: String = "'liga' 0"

/** Numbers that change in place (percent, speed, sleep time, chapter n of m) keep their width. */
const val TABULAR_NUMS: String = "'tnum', $NO_LIGATURES"

/** The book text's usual size, at a font scale of 1. */
const val BOOK_TEXT_SP: Float = 18f

/**
 * Spec §5.3: the book text. [shaping] gives the locale (hyphenation, Turkish `locl`) and, for Turkish, turns the
 * `fi` ligature off (N8, which supersedes D9). No lineHeightStyle is set: the probe was tuned on the defaults.
 * v1.4 §4.1: [fontFamily] is the reader's chosen font; the shaping applies to it whether bundled or imported.
 */
fun bookTextStyle(
    fontScale: Float,
    lineHeight: Float,
    shaping: ReaderTextShaping,
    color: Color = Color.Unspecified,
    fontFamily: FontFamily = Literata,
): TextStyle =
    shaping.applyTo(
        TextStyle(
            fontFamily = fontFamily,
            fontSize = BOOK_TEXT_SP.sp * fontScale,
            lineHeight = BOOK_TEXT_SP.sp * fontScale * lineHeight,
            color = color,
            textAlign = TextAlign.Start,
            lineBreak = LineBreak.Paragraph,
            hyphens = Hyphens.Auto,
        ),
    )

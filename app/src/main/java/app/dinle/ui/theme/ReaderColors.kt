package app.dinle.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Spec §4.3: colours only the reader draws, kept beside the Material scheme of the same palette. */
@Immutable
data class ReaderColors(
    /** The rect behind the audible sentence: the book's colour. */
    val highlightPlaying: Color,
    /** The rect behind the tapped sentence. */
    val highlightSelected: Color,
    /** Paused: the underline under the last spoken sentence. */
    val spokenUnderline: Color,
    /** The start bar of a QUOTE block. */
    val quoteBar: Color,
)

fun readerColorsFor(palette: Palette, scheme: ColorScheme, book: BookColors): ReaderColors = ReaderColors(
    highlightPlaying = book.highlight,
    // Grey, and a step stronger than any book's highlight: a tapped sentence never looks like the one being read.
    highlightSelected = when (palette) {
        Palette.LIGHT -> Color(0xFFCDD1DA)
        Palette.DARK -> Color(0xFF4A4E5A)
        Palette.PAPER -> Color(0xFFD3CDC2)
        Palette.SEPIA -> Color(0xFFCBBFA6)
        Palette.NIGHT -> Color(0xFF4C453B)
        Palette.BLACK -> Color(0xFF403B35)
    },
    spokenUnderline = scheme.primary.copy(alpha = 0.7f),
    quoteBar = scheme.outlineVariant,
)

val LocalReaderColors = staticCompositionLocalOf {
    readerColorsFor(Palette.LIGHT, colorSchemeFor(Palette.LIGHT), bookColorsFor(NO_BOOK_SEED, Palette.LIGHT))
}

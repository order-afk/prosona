package app.dinle.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * v1.9.0 spec §4: the colours of the book this part of the screen belongs to, kept beside the Material scheme of the same
 * page. The names are [app.dinle.core.cover.CoverColors]'s.
 */
@Immutable
data class BookColors(
    /** The large coloured area. */
    val flood: Color,
    /** Titles, icons and the filled part of a bar on [flood]: white, or ink on a bright flood. */
    val onFlood: Color,
    /** Quieter text on [flood]. */
    val onFloodSecondary: Color,
    /** The unfilled part of a bar on [flood]. */
    val floodTrack: Color,
    /** Coloured text, icons and bars on the page itself; the Material scheme's primary. */
    val accent: Color,
    /** A pale surface of the same hue; the Material scheme's containers. */
    val tint: Color,
    /** Behind the sentence being read. */
    val highlight: Color,
)

val LocalBookColors = staticCompositionLocalOf { bookColorsFor(NO_BOOK_SEED, Palette.LIGHT) }

/** The colour in force. Every nested [DinleTheme] (the reader's own page included) draws with it. */
val LocalBookSeed = staticCompositionLocalOf { NO_BOOK_SEED }

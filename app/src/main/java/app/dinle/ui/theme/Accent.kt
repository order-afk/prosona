package app.dinle.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.dinle.core.cover.CoverSeed
import app.dinle.data.AccentPalette
import kotlin.math.max
import kotlin.math.min

/**
 * v1.9.0: a fixed colour goes through the same rule as a cover's ([app.dinle.core.cover.CoverColors]), so a screen looks
 * the same whether its blue came from a book or from Settings. These are the colours the names stand for; the rule
 * darkens or lightens them for the screen.
 */
val AccentPalette.seed: CoverSeed
    get() = CoverSeed.ofColor(
        when (this) {
            AccentPalette.TERRACOTTA -> 0xFF9D4725
            AccentPalette.SLATE_BLUE -> 0xFF2B5B84
            AccentPalette.FOREST_GREEN -> 0xFF3B6B4C
            AccentPalette.CLARET_RED -> 0xFF943742
            AccentPalette.OCHRE_AMBER -> 0xFFDFB26D
            AccentPalette.MUTED_TEAL -> 0xFF26686C
            AccentPalette.DUSTY_PLUM -> 0xFF6D4C7D
            AccentPalette.GRAPHITE_INK -> 0xFF4A4642
        }.toInt(),
    )

/** What a new install shows before there is any book. */
val NO_BOOK_SEED: CoverSeed = AccentPalette.SLATE_BLUE.seed

/** WCAG 2.1. */
internal fun contrast(a: Color, b: Color): Double {
    val la = a.luminance().toDouble()
    val lb = b.luminance().toDouble()
    return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
}

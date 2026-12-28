package app.dinle.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import app.dinle.core.cover.CoverSeed
import app.dinle.data.AccentPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §4: one book colour on every palette. Only interactive roles take it, and all of it can be read. */
class BookSchemeTest {
    private companion object {
        /** Hues all round, from near black to near white and from pale to neon, and the eight fixed colours. */
        val SEEDS: List<Pair<String, CoverSeed>> = buildList {
            add("grey" to CoverSeed.GREY)
            AccentPalette.entries.forEach { add(it.name to it.seed) }
            for (lightness in listOf(0.15, 0.4, 0.6, 0.8, 0.95)) for (chroma in listOf(0.05, 0.15, 0.3)) for (hue in 0 until 360 step 20) {
                add("$lightness $chroma $hue" to CoverSeed(lightness, chroma, hue.toDouble()))
            }
        }
    }

    private fun eachScheme(block: (name: String, palette: Palette, scheme: ColorScheme, reader: ReaderColors) -> Unit) {
        for (palette in Palette.entries) for ((name, seed) in SEEDS) {
            val book = bookColorsFor(seed, palette)
            val scheme = colorSchemeFor(palette, seed)
            block("$palette $name", palette, scheme, readerColorsFor(palette, scheme, book))
        }
    }

    private fun check(name: String, fg: Color, bg: Color, floor: Double) {
        val r = contrast(fg, bg)
        assertTrue("$name: %.2f < %.1f".format(java.util.Locale.ROOT, r, floor), r >= floor)
    }

    /** Every role of [c], named, so two schemes can be compared role by role (ColorScheme has no equals). */
    private fun roles(c: ColorScheme): Map<String, Color> = mapOf(
        "primary" to c.primary, "onPrimary" to c.onPrimary, "primaryContainer" to c.primaryContainer,
        "onPrimaryContainer" to c.onPrimaryContainer, "inversePrimary" to c.inversePrimary,
        "secondary" to c.secondary, "onSecondary" to c.onSecondary, "secondaryContainer" to c.secondaryContainer,
        "onSecondaryContainer" to c.onSecondaryContainer, "tertiary" to c.tertiary, "onTertiary" to c.onTertiary,
        "tertiaryContainer" to c.tertiaryContainer, "onTertiaryContainer" to c.onTertiaryContainer,
        "background" to c.background, "onBackground" to c.onBackground, "surface" to c.surface, "onSurface" to c.onSurface,
        "surfaceVariant" to c.surfaceVariant, "onSurfaceVariant" to c.onSurfaceVariant, "surfaceTint" to c.surfaceTint,
        "inverseSurface" to c.inverseSurface, "inverseOnSurface" to c.inverseOnSurface, "error" to c.error,
        "onError" to c.onError, "errorContainer" to c.errorContainer, "onErrorContainer" to c.onErrorContainer,
        "outline" to c.outline, "outlineVariant" to c.outlineVariant, "scrim" to c.scrim,
        "surfaceBright" to c.surfaceBright, "surfaceDim" to c.surfaceDim, "surfaceContainer" to c.surfaceContainer,
        "surfaceContainerHigh" to c.surfaceContainerHigh, "surfaceContainerHighest" to c.surfaceContainerHighest,
        "surfaceContainerLow" to c.surfaceContainerLow, "surfaceContainerLowest" to c.surfaceContainerLowest,
        "primaryFixed" to c.primaryFixed, "primaryFixedDim" to c.primaryFixedDim, "onPrimaryFixed" to c.onPrimaryFixed,
        "onPrimaryFixedVariant" to c.onPrimaryFixedVariant, "secondaryFixed" to c.secondaryFixed,
        "secondaryFixedDim" to c.secondaryFixedDim, "onSecondaryFixed" to c.onSecondaryFixed,
        "onSecondaryFixedVariant" to c.onSecondaryFixedVariant, "tertiaryFixed" to c.tertiaryFixed,
        "tertiaryFixedDim" to c.tertiaryFixedDim, "onTertiaryFixed" to c.onTertiaryFixed,
        "onTertiaryFixedVariant" to c.onTertiaryFixedVariant,
    )

    /** The roles a book's colour may change; everything else is the palette's own. */
    private val bookRoles = setOf(
        "primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary", "surfaceTint",
        "secondaryContainer", "onSecondaryContainer", "primaryFixed", "primaryFixedDim", "onPrimaryFixed",
        "onPrimaryFixedVariant", "secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant",
    )

    /** Pages, text, the lighter voice's green and error look the same whatever the book. */
    @Test
    fun onlyInteractiveRolesTakeTheBooksColour() {
        Palette.entries.forEach { p ->
            val base = roles(colorSchemeFor(p, CoverSeed.GREY))
            AccentPalette.entries.forEach { a ->
                val colored = roles(colorSchemeFor(p, a.seed))
                base.keys.filter { it !in bookRoles }.forEach { role -> assertEquals("$p $a $role", base[role], colored[role]) }
                assertTrue("$p $a", a == AccentPalette.GRAPHITE_INK || base["primary"] != colored["primary"])
            }
        }
    }

    @Test
    fun everyBookMeetsAaOnEveryPalette() = eachScheme { n, _, c, _ ->
        check("$n primary/surface", c.primary, c.surface, 5.8)
        check("$n primary/sheet", c.primary, c.surfaceContainerLow, 4.5)
        check("$n primary/card", c.primary, c.surfaceContainer, 4.5)
        // Dialogs sit on surfaceContainerHigh and their buttons are primary text.
        check("$n primary/dialog", c.primary, c.surfaceContainerHigh, 4.5)
        check("$n primary/selected", c.primary, c.secondaryContainer, 4.5)
        check("$n onPrimary/primary", c.onPrimary, c.primary, 4.5)
        check("$n inversePrimary/inverseSurface", c.inversePrimary, c.inverseSurface, 4.5)
        check("$n onPrimaryContainer/primaryContainer", c.onPrimaryContainer, c.primaryContainer, 7.0)
        check("$n onSecondaryContainer/secondaryContainer", c.onSecondaryContainer, c.secondaryContainer, 7.0)
        check("$n onSurfaceVariant/secondaryContainer", c.onSurfaceVariant, c.secondaryContainer, 4.5)
    }

    /** Containers stay quiet: a tint of the page, not a block of colour (eye comfort on long reads). */
    @Test
    fun containersStayCalm() = eachScheme { n, _, c, _ ->
        assertTrue("$n primaryContainer", contrast(c.primaryContainer, c.surface) < 2.0)
        assertTrue("$n secondaryContainer", contrast(c.secondaryContainer, c.surface) < 2.0)
    }

    /** The sentence being read carries the book's colour; the tapped one is plain grey, so the two never look alike. */
    @Test
    fun theSpokenAndTheTappedSentenceAreToldApart() = eachScheme { n, _, c, r ->
        check("$n ink/playing", c.onSurface, r.highlightPlaying, 7.0)
        check("$n ink/selected", c.onSurface, r.highlightSelected, 7.0)
        check("$n playing/page", r.highlightPlaying, c.surface, 1.15)
        check("$n selected/playing", r.highlightSelected, r.highlightPlaying, 1.12)
        assertEquals("$n underline", c.primary.copy(alpha = 0.7f), r.spokenUnderline)
    }

    /** Spec §2: the reader's own papers keep their colours. The app's own pages are plain. */
    @Test
    fun thePages() {
        val pages = Palette.entries.associateWith { colorSchemeFor(it, CoverSeed.GREY).background }
        assertEquals(
            mapOf(
                Palette.LIGHT to Color(0xFFFFFFFF),
                Palette.DARK to Color(0xFF15161A),
                Palette.PAPER to Color(0xFFFAF6EF),
                Palette.SEPIA to Color(0xFFF2E8D5),
                Palette.NIGHT to Color(0xFF16130F),
                Palette.BLACK to Color(0xFF000000),
            ),
            pages,
        )
    }

    @Test
    fun theEightFixedColoursAreDistinctAndNoneIsBaselinePurple() {
        val purple = listOf(0xFF6750A4, 0xFFD0BCFF, 0xFF625B71, 0xFFCCC2DC, 0xFF7D5260, 0xFFEFB8C8).map { Color(it) }
        Palette.entries.forEach { p ->
            val floods = AccentPalette.entries.map { bookColorsFor(it.seed, p).flood }
            val primaries = AccentPalette.entries.map { colorSchemeFor(p, it.seed).primary }
            assertEquals("$p floods", 8, floods.toSet().size)
            assertEquals("$p primaries", 8, primaries.toSet().size)
            primaries.forEach { assertFalse("$p uses baseline $it", it in purple) }
        }
    }
}

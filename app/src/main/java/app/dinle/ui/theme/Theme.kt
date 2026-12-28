package app.dinle.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import app.dinle.core.cover.CoverSeed
import app.dinle.data.AppTheme
import app.dinle.data.ReaderTheme
import app.dinle.ui.common.readInLayoutDirection

/**
 * Spec §4.1, v1.9.0: LIGHT and DARK are the app's own plain pages; PAPER, SEPIA and NIGHT are the reader's. BLACK (pure
 * #000000) is the AMOLED page of both.
 */
enum class Palette(val isLight: Boolean) { LIGHT(true), DARK(false), PAPER(true), SEPIA(true), NIGHT(false), BLACK(false) }

/** v1.5.2 §2.2: the app chrome's palette. Only SYSTEM looks at the phone's setting; AMOLED is Night on pure black. */
fun AppTheme.resolve(systemDark: Boolean): Palette = when (this) {
    AppTheme.SYSTEM -> if (systemDark) Palette.DARK else Palette.LIGHT
    AppTheme.PAPER -> Palette.LIGHT
    AppTheme.NIGHT -> Palette.DARK
    AppTheme.AMOLED -> Palette.BLACK
}

/**
 * Spec §4.6, v1.5.2 §2.4: the reader's palette. AUTO takes the resolved app palette ([app]), not the raw system
 * setting, so an AMOLED app opens AUTO books on Black and the light/dark brightness slot follows along.
 */
fun ReaderTheme.resolve(app: Palette): Palette = when (this) {
    ReaderTheme.AUTO -> app
    ReaderTheme.PAPER -> Palette.PAPER
    ReaderTheme.SEPIA -> Palette.SEPIA
    ReaderTheme.NIGHT -> Palette.NIGHT
    ReaderTheme.BLACK -> Palette.BLACK
}

/** The palette in force, for the few things that differ between light and dark (shadows only in light, §6.3). */
val LocalPalette = staticCompositionLocalOf { Palette.LIGHT }

/**
 * v1.5.2: the resolved app palette, kept apart from [LocalPalette] because the reader overrides that one with its own
 * theme. The reader reads this to resolve AUTO and to hand the system bars back to the app's look when it leaves.
 */
val LocalAppPalette = staticCompositionLocalOf { Palette.LIGHT }

/**
 * v1.5.2 §2.2: the app's root theme. [appTheme] is resolved here, against the phone's setting only for SYSTEM. v1.9.0:
 * [seed] is the colour of the book in hand, or the fixed one from Settings.
 */
@Composable
fun DinleTheme(appTheme: AppTheme, seed: CoverSeed, content: @Composable () -> Unit) {
    val palette = appTheme.resolve(isSystemInDarkTheme())
    CompositionLocalProvider(LocalAppPalette provides palette) {
        DinleTheme(palette, seed) {
            // The app's outermost node: it gives TalkBack the UI's direction, which the window's own root does not.
            Box(Modifier.readInLayoutDirection(), propagateMinConstraints = true) { content() }
        }
    }
}

/** [palette]'s page with the colours of [seed]. Dynamic colour stays off: the colour belongs to the book, not the phone. */
@Composable
fun DinleTheme(palette: Palette, seed: CoverSeed = LocalBookSeed.current, content: @Composable () -> Unit) {
    val book = remember(palette, seed) { bookColorsFor(seed, palette) }
    val scheme = remember(palette, seed) { colorSchemeFor(palette, seed) }
    val readerColors = remember(palette, scheme, book) { readerColorsFor(palette, scheme, book) }
    val language = LocalConfiguration.current.locales[0].language
    val typography = remember(language) { dinleTypography(interfaceFont(language)) }
    CompositionLocalProvider(
        LocalBookSeed provides seed,
        LocalBookColors provides book,
        LocalReaderColors provides readerColors,
        LocalPalette provides palette,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = DinleShapes, content = content)
    }
}

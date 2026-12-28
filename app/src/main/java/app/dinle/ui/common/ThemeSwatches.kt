package app.dinle.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.data.AccentPalette
import app.dinle.data.ColorSource
import app.dinle.data.ReaderTheme
import app.dinle.ui.theme.Literata
import app.dinle.ui.theme.LocalPalette
import app.dinle.ui.theme.Palette
import app.dinle.ui.theme.bookColorsFor
import app.dinle.ui.theme.colorSchemeFor
import app.dinle.ui.theme.resolve
import app.dinle.ui.theme.seed
import kotlinx.coroutines.flow.map

/**
 * The five reader themes as radio swatches (spec §10.5), in the reader's sheet and in Settings. The row scrolls, and
 * each swatch widens to its one-line label, so 200% font scale never breaks "Otomatik" or clips "Siyah".
 */
@Composable
fun ThemeSwatches(selected: ReaderTheme, onSelect: (ReaderTheme) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.selectableGroup().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ReaderTheme.entries.forEach { theme ->
            Swatch(theme, theme == selected) { onSelect(theme) }
        }
    }
}

@Composable
private fun Swatch(theme: ReaderTheme, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .widthIn(min = 64.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            SwatchCircle(theme)
            val ring = if (selected) scheme.primary else scheme.outline
            Box(Modifier.size(48.dp).border(if (selected) 2.dp else 1.dp, ring, CircleShape))
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = scheme.surface,
                    contentColor = scheme.primary,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = 2.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
        Text(
            stringResource(theme.label),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            softWrap = false,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SwatchCircle(theme: ReaderTheme) {
    if (theme == ReaderTheme.AUTO) {
        // Two halves, the app's light page on the start side and its dark one on the end side.
        val day = colorSchemeFor(Palette.LIGHT).surface
        val night = colorSchemeFor(Palette.DARK).surface
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Canvas(Modifier.size(48.dp)) {
            val start = if (rtl) night else day
            val end = if (rtl) day else night
            drawArc(start, 90f, 180f, useCenter = true, topLeft = Offset.Zero, size = Size(size.width, size.height))
            drawArc(end, 270f, 180f, useCenter = true, topLeft = Offset.Zero, size = Size(size.width, size.height))
        }
    } else {
        // Only AUTO depends on the app palette, and AUTO is drawn above; any palette works for the rest.
        val scheme = colorSchemeFor(theme.resolve(app = Palette.LIGHT))
        Surface(shape = CircleShape, color = scheme.surface, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) {
                // "Aa" is a visual type sample, not a word: the one literal the spec allows here.
                Text("Aa", fontFamily = Literata, fontSize = 18.sp, color = scheme.onSurface)
            }
        }
    }
}

@get:StringRes
private val ReaderTheme.label: Int
    get() = when (this) {
        ReaderTheme.AUTO -> R.string.theme_auto
        ReaderTheme.PAPER -> R.string.theme_paper
        ReaderTheme.SEPIA -> R.string.theme_sepia
        ReaderTheme.NIGHT -> R.string.theme_night
        ReaderTheme.BLACK -> R.string.theme_black
    }

/**
 * v1.6.1: the eight fixed colours as radio swatches ([selected] null: none of them), wrapping onto a second row rather than scrolling so all are seen at
 * once. A name is never broken: a wide one widens its swatch, as in [ThemeSwatches].
 */
@Composable
fun AccentSwatches(selected: AccentPalette?, onSelect: (AccentPalette) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AccentPalette.entries.forEach { accent ->
            AccentSwatch(accent, accent == selected) { onSelect(accent) }
        }
    }
}

@Composable
private fun AccentSwatch(accent: AccentPalette, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalPalette.current
    val colors = remember(accent, palette) { bookColorsFor(accent.seed, palette) }
    // The dark floods are too deep to be told apart as dots, so there it is the colour of buttons and bars.
    val (dot, mark) = if (palette.isLight) colors.flood to colors.onFlood else colors.accent to scheme.surface
    Column(
        Modifier
            .widthIn(min = 64.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(36.dp).background(dot, CircleShape))
            if (selected) {
                Box(Modifier.size(46.dp).border(2.dp, scheme.onSurface, CircleShape))
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = mark,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            stringResource(accent.label),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            softWrap = false,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@get:StringRes
val AccentPalette.label: Int
    get() = when (this) {
        AccentPalette.TERRACOTTA -> R.string.accent_terracotta
        AccentPalette.SLATE_BLUE -> R.string.accent_slate_blue
        AccentPalette.FOREST_GREEN -> R.string.accent_forest_green
        AccentPalette.CLARET_RED -> R.string.accent_claret_red
        AccentPalette.OCHRE_AMBER -> R.string.accent_ochre_amber
        AccentPalette.MUTED_TEAL -> R.string.accent_muted_teal
        AccentPalette.DUSTY_PLUM -> R.string.accent_dusty_plum
        AccentPalette.GRAPHITE_INK -> R.string.accent_graphite_ink
    }

/** Beside Settings → Color: a few book colours in a strip, or the one that was chosen. Decoration: the row names it. */
@Composable
fun ColorStrip(source: ColorSource, accent: AccentPalette, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    val colors = remember(source, accent, palette) {
        val seeds = if (source == ColorSource.COVER) COVER_SEEDS.take(STRIP_COLORS) else listOf(accent.seed)
        seeds.map { bookColorsFor(it, palette).let { book -> if (palette.isLight) book.flood else book.accent } }
    }
    Row(modifier.clearAndSetSemantics {}) {
        colors.forEach { Box(Modifier.size(width = if (colors.size == 1) 28.dp else 12.dp, height = 28.dp).background(it)) }
    }
}

private const val STRIP_COLORS = 5

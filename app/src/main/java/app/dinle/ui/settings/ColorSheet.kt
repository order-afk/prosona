package app.dinle.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.data.AccentPalette
import app.dinle.data.ColorSource
import app.dinle.ui.common.AccentSwatches
import app.dinle.ui.common.DinleSheet
import app.dinle.ui.common.SectionTitle

/**
 * v1.9.0 spec §4.3: the colour of the open book, or one of eight that never changes. Picking one of the eight is choosing
 * a fixed colour, so there is no second switch. The sheet stays open after a choice, as [AppThemeSheet] does.
 */
@Composable
internal fun ColorSheet(
    source: ColorSource,
    accent: AccentPalette,
    onFromCover: () -> Unit,
    onPickAccent: (AccentPalette) -> Unit,
    onDismiss: () -> Unit,
) {
    DinleSheet(title = stringResource(R.string.settings_color), onDismiss = onDismiss) {
        ColorChoices(source, accent, onFromCover, onPickAccent)
    }
}

@Composable
internal fun ColorChoices(
    source: ColorSource,
    accent: AccentPalette,
    onFromCover: () -> Unit,
    onPickAccent: (AccentPalette) -> Unit,
) {
    Column(Modifier.padding(top = 8.dp)) {
        RadioRow(
            stringResource(R.string.color_from_cover),
            selected = source == ColorSource.COVER,
            supporting = stringResource(R.string.color_from_cover_help),
            onClick = onFromCover,
        )
        SectionTitle(stringResource(R.string.color_fixed))
        AccentSwatches(accent.takeIf { source == ColorSource.ACCENT }, onPickAccent)
    }
}

package app.dinle.ui.reader

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import app.dinle.R
import app.dinle.ui.common.NameBar
import app.dinle.ui.common.NameBarColors
import app.dinle.ui.theme.LocalBookColors

/** Sync's and Read's bars. `surface` is the palette's background: pure #000000 on the AMOLED (Black) palette, no grey wash. */
internal fun ColorScheme.readerModeSurface(): Color = surface

private val MODE_NAMES = mapOf(
    ReaderMode.LISTEN to R.string.reader_mode_listen,
    ReaderMode.SYNC to R.string.reader_mode_sync,
    ReaderMode.READ to R.string.reader_mode_read,
)

/** The three names in bar order, for Full view's bar and Easy view's. */
@Composable
internal fun readerModeNames(): List<String> = ReaderMode.entries.map { stringResource(MODE_NAMES.getValue(it)) }

/**
 * Listen | Sync | Read (Dinle | Takip | Oku), docked at the very bottom of the reader above the navigation bar: the app's
 * own tab bar, on the book's colour in Listen and on the page in the other two.
 */
@Composable
internal fun ReaderModeBar(
    mode: ReaderMode,
    onSelect: (ReaderMode) -> Unit,
    modifier: Modifier = Modifier,
    /** Whether the stage is above it. */
    onFlood: Boolean = mode == ReaderMode.LISTEN,
) {
    val page = MaterialTheme.colorScheme
    val book = LocalBookColors.current
    NameBar(
        names = readerModeNames(),
        selected = mode.ordinal,
        onSelect = { onSelect(ReaderMode.entries[it]) },
        colors = if (onFlood) {
            NameBarColors(book.flood, book.onFlood, book.onFloodSecondary, book.onFlood, book.floodTrack)
        } else {
            NameBarColors(page.readerModeSurface(), page.onSurface, page.onSurfaceVariant, page.primary, page.outlineVariant)
        },
        insets = WindowInsets.navigationBars,
        modifier = modifier,
        label = stringResource(R.string.cd_reader_modes),
    )
}

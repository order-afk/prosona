package app.dinle.ui.easy

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import app.dinle.domain.library.BookProgress
import app.dinle.domain.library.ShelfStatus
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.forBookText
import app.dinle.ui.library.LibraryItem
import app.dinle.ui.library.bookDescription
import app.dinle.ui.library.openLabel
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.LocalPalette
import app.dinle.ui.theme.TABULAR_NUMS
import app.dinle.ui.theme.bookColorsFor

/** Two beside each other on every phone, more on a screen held sideways or on a tablet. */
private val TILE_LEAST = 150.dp
private val TILE_COVER = 96.dp
private val TILE_BAR = 12.dp

/** Easy view's Library (v1.9.0 spec §6): every book a tile in its own colour. A long press opens the book's options. */
@Composable
internal fun EasyTiles(
    items: List<LibraryItem>,
    seeds: Map<BookId, CoverSeed>,
    onOpen: (LibraryItem) -> Unit,
    onOptions: ((LibraryItem) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        GridCells.Adaptive(TILE_LEAST),
        modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(EASY_GAP),
        verticalArrangement = Arrangement.spacedBy(EASY_GAP),
    ) {
        items(items, key = { it.book.id.value }) { item ->
            EasyTile(item, seeds[item.book.id], onOpen = { onOpen(item) }, onOptions = onOptions?.let { { it(item) } })
        }
    }
}

/** One book: its cover, how far along it is as a word and as a bar, its title. A tile is one button. */
@Composable
internal fun EasyTile(item: LibraryItem, seed: CoverSeed?, onOpen: () -> Unit, onOptions: (() -> Unit)?) {
    val palette = LocalPalette.current
    val screen = LocalBookColors.current
    val own = remember(seed, palette, screen) { seed?.let { bookColorsFor(it, palette) } ?: screen }
    val description = bookDescription(item)
    val optionsLabel = stringResource(R.string.cd_book_options, item.book.title)
    val finished = item.status == ShelfStatus.FINISHED
    val said = when {
        // Not the word: it is too long for a tile in half of the languages, and 100% is the same in all.
        finished || item.started -> stringResource(R.string.percent_value, if (finished) 100 else item.progressPercent)
        else -> stringResource(R.string.library_new)
    }
    val small = !easyTall()
    Column(
        Modifier
            .fillMaxWidth()
            .background(own.flood)
            .combinedClickable(
                onClickLabel = stringResource(openLabel(item)),
                onLongClick = onOptions,
                onLongClickLabel = optionsLabel.takeIf { onOptions != null },
                role = Role.Button,
                onClick = onOpen,
            )
            .semantics { contentDescription = description },
    ) {
        // The label above says it all: TalkBack reads a tile once.
        Column(Modifier.clearAndSetSemantics {}.padding(if (small) 12.dp else 16.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val cover = minOf(TILE_COVER, maxWidth * 0.56f)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    BookCover(item.book, Modifier.size(cover, cover * 3 / 2), edge = own.onFlood)
                    FittedText(
                        said,
                        easyStyle(26, 30).copy(color = own.onFlood, fontFeatureSettings = TABULAR_NUMS, textAlign = TextAlign.End),
                        Modifier.weight(1f),
                        cramped = true,
                    )
                }
            }
            Text(
                item.book.title,
                style = easyStyle(20, 27).copy(color = own.onFlood).forBookText(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            )
            if (item.epubMissing) {
                WholeWordText(stringResource(R.string.library_epub_pending), easyStyle(16, 21, FontWeight.SemiBold).copy(color = own.onFlood), maxLines = 2)
            }
        }
        ThinBar(if (finished) 1f else BookProgress.fraction(item.progressPercent), TILE_BAR, own.onFlood, own.floodTrack)
    }
}

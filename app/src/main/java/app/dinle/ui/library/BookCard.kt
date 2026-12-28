package app.dinle.ui.library

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.cover.CoverSeed
import app.dinle.core.language.LanguageProfile
import app.dinle.core.model.BookLanguage
import app.dinle.domain.library.BookProgress
import app.dinle.domain.library.ShelfStatus
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.forBookText
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.theme.LocalPalette
import app.dinle.ui.theme.bookColorsFor

/** The height the options button and the words beside it share, under each cover. */
private val FOOT = 48.dp

/** The dots and the air before them. */
private val DOTS = 24.dp

/**
 * One book in the grid (spec §10.1.2, v1.9.0 §5): the cover, its title and a thin bar in the book's own colour ([seed]), full
 * and ticked when it is finished, or the word "New". A long press, or the dots, opens its options. A pending book (v1.3) keeps its
 * generated cover and saved percent and adds the "EPUB pending" badge.
 */
@Composable
fun BookCard(item: LibraryItem, onOpen: () -> Unit, onOptions: () -> Unit, seed: CoverSeed? = null) {
    val book = item.book
    val colors = MaterialTheme.colorScheme
    val palette = LocalPalette.current
    val accent = remember(seed, palette) { seed?.let { bookColorsFor(it, palette).accent } } ?: colors.primary
    val description = bookDescription(item)
    val optionsLabel = stringResource(R.string.cd_book_options, book.title)
    val large = LocalDensity.current.fontScale >= LARGE_FONT_SCALE

    Column {
        BookCover(
            book,
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .combinedClickable(
                    onClickLabel = stringResource(openLabel(item)),
                    onLongClick = onOptions,
                    onLongClickLabel = optionsLabel,
                    onClick = onOpen,
                )
                .semantics { contentDescription = description },
        )
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    // The words belong to the cover: a tap opens the book too, and TalkBack has heard them there.
                    .clearAndSetSemantics {}
                    .clickable(onClick = onOpen)
                    .heightIn(min = FOOT)
                    .padding(top = 8.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold).forBookText(),
                    maxLines = if (large) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // v1.3 spec §4.1: restored without its EPUB; a tap links it instead of opening the reader.
                if (item.epubMissing) PendingBadge()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).heightIn(min = 20.dp), contentAlignment = Alignment.CenterStart) {
                        if (item.started || item.status == ShelfStatus.FINISHED) {
                            ThinBar(BookProgress.fraction(item.progressPercent), 5.dp, accent, colors.surfaceContainerHighest)
                        } else {
                            // Clear of the options button, whose touch area is wider than its dots.
                            FittedText(
                                stringResource(R.string.library_new),
                                MaterialTheme.typography.bodySmall.copy(color = colors.onSurfaceVariant),
                                Modifier.padding(end = FOOT - DOTS),
                            )
                        }
                    }
                    // "Finished" is too long a word for a third of a phone in half of the languages; a tick is one in all.
                    if (item.status == ShelfStatus.FINISHED) {
                        Icon(
                            painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.padding(start = 4.dp).size(16.dp),
                        )
                    }
                    Icon(
                        painterResource(R.drawable.ic_more_vert),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp).size(DOTS - 4.dp),
                    )
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(FOOT)
                    .clickable(role = Role.Button, onClick = onOptions)
                    .semantics { contentDescription = optionsLabel },
            )
        }
    }
}

/** What TalkBack reads for a book, in the grid and on the shelf alike: title, author and how far along it is. */
@Composable
fun bookDescription(item: LibraryItem): String {
    val author = item.book.author.orEmpty().trim()
    val progressPhrase = if (item.started) {
        stringResource(R.string.library_read_percent, item.progressPercent)
    } else {
        stringResource(R.string.library_new)
    }
    // v1.3: the badge is visual, so TalkBack hears the same status after the progress.
    val status = if (item.epubMissing) "$progressPhrase. ${stringResource(R.string.library_epub_pending)}" else progressPhrase
    return if (author.isNotEmpty()) {
        stringResource(R.string.cd_book_with_author, item.book.title, author, status)
    } else {
        stringResource(R.string.cd_book, item.book.title, status)
    }
}

/** What a tap does: open the reader, or for a pending book (v1.3) link its EPUB. */
@StringRes
fun openLabel(item: LibraryItem): Int = if (item.epubMissing) R.string.pending_sheet_link else R.string.action_open_book

/** The book language's own name ("Türkçe"), never `enum.name`. */
fun languageName(language: BookLanguage): String = LanguageProfile.of(language).endonym

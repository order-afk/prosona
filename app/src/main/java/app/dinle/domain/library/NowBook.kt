package app.dinle.domain.library

import app.dinle.core.model.BookId
import app.dinle.core.model.ReadingPosition
import app.dinle.core.tts.PlaybackState
import app.dinle.core.tts.PlaybackStatus
import app.dinle.data.repository.LibraryBook

/** Statuses in which the player still holds a book (active or paused). */
private val HELD: Set<PlaybackStatus> = setOf(
    PlaybackStatus.PREPARING,
    PlaybackStatus.PLAYING,
    PlaybackStatus.BUFFERING,
    PlaybackStatus.PAUSED,
)

fun PlaybackState.holds(id: BookId): Boolean = bookId == id && status in HELD

/**
 * The book in hand: the one in the player, otherwise the one read last, a book still being read before a finished one.
 * Before any was opened, the newest one, so that the first book somebody adds waits there with its Listen button. It
 * opens the Now tab and, since v1.9.0, colours the app. A pending book (v1.3: its file is not on the device) can be neither
 * opened nor played, so it is never the one: null when there is no other.
 */
fun nowBook(library: List<LibraryBook>, saved: Map<BookId, ReadingPosition>, player: PlaybackState): LibraryBook? {
    val here = library.filterNot { it.epubMissing }
    here.firstOrNull { player.holds(it.book.id) }?.let { return it }
    val opened = here.filter { it.book.id in saved }
    val lastTouched = { item: LibraryBook -> saved.getValue(item.book.id).updatedAtMillis }
    return opened.filter { it.status == ShelfStatus.READING }.maxByOrNull(lastTouched)
        ?: opened.maxByOrNull(lastTouched)
        ?: here.maxByOrNull { it.addedAtMillis }
}

package app.dinle.domain.library

import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.core.tts.PlaybackState
import app.dinle.core.tts.PlaybackStatus
import app.dinle.data.repository.LibraryBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The one book the Now tab opens with, which since v1.9.0 also gives the whole app its colour. */
class NowBookTest {
    private fun item(id: String, status: ShelfStatus = ShelfStatus.READING, missing: Boolean = false, added: Long = 0) = LibraryBook(
        book = Book(BookId(id), id, null, BookLanguage.EN, emptyList(), null, 2),
        estimatedChars = 0,
        status = status,
        finishedAtEpochMs = null,
        addedAtMillis = added,
        shelfIds = emptySet(),
        epubMissing = missing,
    )

    private fun saved(vararg at: Pair<String, Long>) =
        at.associate { (id, time) -> BookId(id) to ReadingPosition(BookId(id), 0, 0, PositionSource.MANUAL, time) }

    private fun player(id: String?, status: PlaybackStatus) = PlaybackState(status = status, bookId = id?.let(::BookId))

    private val idle = player(null, PlaybackStatus.IDLE)

    @Test
    fun `the book in the player comes first, also while it is paused`() {
        val library = listOf(item("a"), item("b"))
        for (status in listOf(PlaybackStatus.PREPARING, PlaybackStatus.PLAYING, PlaybackStatus.BUFFERING, PlaybackStatus.PAUSED)) {
            assertEquals("$status", "a", nowBook(library, saved("a" to 1, "b" to 2), player("a", status))?.book?.title)
        }
    }

    @Test
    fun `a player that has let go of its book does not count`() {
        val library = listOf(item("a"), item("b"))
        assertEquals("b", nowBook(library, saved("a" to 1, "b" to 2), player("a", PlaybackStatus.IDLE))?.book?.title)
    }

    @Test
    fun `then the book read last, a finished one only when nothing else is being read`() {
        val library = listOf(item("old"), item("last"), item("done", ShelfStatus.FINISHED))
        val at = saved("old" to 1, "last" to 5, "done" to 9)
        assertEquals("last", nowBook(library, at, idle)?.book?.title)
        assertEquals("done", nowBook(library.filter { it.book.title == "done" }, at, idle)?.book?.title)
    }

    @Test
    fun `before any book was opened it is the newest one waiting`() {
        val library = listOf(item("first", ShelfStatus.UNREAD, added = 1), item("newest", ShelfStatus.UNREAD, added = 7), item("mid", ShelfStatus.UNREAD, added = 3))
        assertEquals("newest", nowBook(library, emptyMap(), idle)?.book?.title)
        assertEquals("an opened one goes before it", "first", nowBook(library, saved("first" to 1), idle)?.book?.title)
    }

    @Test
    fun `a book whose file is not here is never it`() {
        assertNull(nowBook(listOf(item("new", ShelfStatus.UNREAD, missing = true)), emptyMap(), idle))
        assertNull(nowBook(listOf(item("away", missing = true)), saved("away" to 1), idle))
        assertNull(nowBook(emptyList(), emptyMap(), idle))
    }
}

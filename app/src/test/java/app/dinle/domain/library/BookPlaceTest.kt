package app.dinle.domain.library

import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.model.Chapter
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Now tab and the mini-player say the same thing about the same book, because both ask here. */
class BookPlaceTest {
    private val book = Book(
        BookId("b"), "B", null, BookLanguage.EN,
        listOf(chapter(0, start = 0, chars = 9_000), chapter(1, start = 9_000, chars = 18_000)),
        coverPath = null, textVersion = 2,
    )

    private fun chapter(index: Int, start: Int, chars: Int) =
        Chapter(index, href = "$index", title = "C$index", charCount = chars, startCharInBook = start)

    private fun at(chapter: Int, offset: Int) = ReadingPosition(BookId("b"), chapter, offset, PositionSource.MANUAL, 1L)

    @Test
    fun `the place counts the chapters before it`() {
        val place = bookPlace(book, 27_000, at(1, 4_500), speed = 1f)
        assertEquals(1, place.chapterIndex)
        assertEquals(50, place.percent)
        assertEquals(15, place.remaining?.chapterMinutes)
        assertEquals(15, place.remaining?.bookMinutes)
    }

    @Test
    fun `a faster voice leaves less time`() {
        assertEquals(10, bookPlace(book, 27_000, at(1, 0), speed = 2f).remaining?.chapterMinutes)
    }

    @Test
    fun `a book never opened is at its first chapter`() {
        val place = bookPlace(book, 27_000, null, speed = 1f)
        assertEquals(0 to 0, place.chapterIndex to place.percent)
        assertEquals(10, place.remaining?.chapterMinutes)
    }

    @Test
    fun `a place in a chapter the book no longer has is no percent, and an unknown length no time`() {
        assertEquals(0, bookPlace(book, 27_000, at(9, 10), speed = 1f).percent)
        assertNull(bookPlace(book, 0, at(0, 10), speed = 1f).remaining)
    }
}

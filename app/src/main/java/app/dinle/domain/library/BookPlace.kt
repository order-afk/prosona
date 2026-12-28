package app.dinle.domain.library

import app.dinle.core.model.Book
import app.dinle.core.model.ReadingPosition
import app.dinle.domain.stats.RemainingTime
import app.dinle.domain.stats.RemainingTimeEstimator

/** How far a book is and how long is left of it. [remaining] is null when the book's length is unknown. */
data class BookPlace(val chapterIndex: Int, val percent: Int, val remaining: RemainingTime?)

/** One answer for the Now tab and the mini-player. [estimatedChars]: the book's length; [speed]: the reading voice's. */
fun bookPlace(book: Book, estimatedChars: Long, position: ReadingPosition?, speed: Float): BookPlace {
    val index = position?.chapterIndex ?: 0
    val offset = position?.charOffset ?: 0
    val chapter = book.chapters.getOrNull(index)
    val before = ((chapter?.startCharInBook ?: 0) + offset).toLong()
    return BookPlace(
        chapterIndex = index,
        percent = bookPercent(book, position),
        remaining = RemainingTimeEstimator.estimate(
            estimatedChars = estimatedChars,
            charsRead = before,
            chapterCharsLeft = chapter?.let { (it.charCount - offset).toLong() },
            speed = speed,
        ),
    )
}

/**
 * How far into [book] the saved [position] is, 0..100. A pending book (v1.3) has its chapter skeleton from the
 * backup, so the same arithmetic gives the progress it had on the other phone.
 */
fun bookPercent(book: Book, position: ReadingPosition?): Int {
    val total = book.totalChars
    val chapter = position?.let { book.chapters.getOrNull(it.chapterIndex) }
    if (total == 0 || chapter == null) return 0
    return ((chapter.startCharInBook + position.charOffset).toLong() * 100 / total).toInt().coerceIn(0, 100)
}

package app.dinle.data

import android.database.sqlite.SQLiteConstraintException
import app.dinle.core.model.BookId
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.data.db.PositionDao
import app.dinle.data.db.PositionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Audit regression: a place taken for a book that is deleted before the write lands (the engine's debounced save, or
 * its final flush on stop) failed the positions → books foreign key, and the exception escaped into appScope.
 */
class PositionRepositoryTest {

    private class FakePositionDao(private val books: Set<String>) : PositionDao {
        val rows = HashMap<String, PositionEntity>()

        override fun observe(bookId: String): Flow<PositionEntity?> = emptyFlow()
        override fun observeAll(): Flow<List<PositionEntity>> = emptyFlow()

        override suspend fun upsert(position: PositionEntity) {
            // What SQLite does with PRAGMA foreign_keys = ON (Room turns it on).
            if (position.bookId !in books) throw SQLiteConstraintException("FOREIGN KEY constraint failed")
            rows[position.bookId] = position
        }
    }

    private fun place(id: String) = ReadingPosition(BookId(id), 1, 40, PositionSource.TTS, 1_000L)

    @Test
    fun `a place for a deleted book is dropped instead of thrown`() = runTest {
        val dao = FakePositionDao(books = emptySet())
        val repo = PositionRepository(dao, backgroundScope)
        repo.saveNow(place("0123456789abcdef"))
        repo.flush()
        assertEquals(emptyMap<String, PositionEntity>(), dao.rows)
    }

    @Test
    fun `a place for an existing book is still written`() = runTest {
        val dao = FakePositionDao(books = setOf("0123456789abcdef"))
        val repo = PositionRepository(dao, backgroundScope)
        repo.save(place("0123456789abcdef"))
        repo.flush()
        assertEquals(40, dao.rows.getValue("0123456789abcdef").charOffset)
    }

    /** One book is heard while another is leafed through: neither place may push the other out before it is written. */
    @Test
    fun `places of two books that wait together are both written`() = runTest {
        val heard = "0123456789abcdef"
        val read = "fedcba9876543210"
        val dao = FakePositionDao(books = setOf(heard, read))
        val repo = PositionRepository(dao, backgroundScope)
        repo.save(place(heard))
        repo.saveNow(place(read))
        repo.save(place(heard).copy(charOffset = 80))
        repo.flush()
        assertEquals(mapOf(heard to 80, read to 40), dao.rows.mapValues { it.value.charOffset })
    }

    @Test
    fun `a deleted book's place does not take another one with it`() = runTest {
        val kept = "fedcba9876543210"
        val dao = FakePositionDao(books = setOf(kept))
        val repo = PositionRepository(dao, backgroundScope)
        repo.save(place("0123456789abcdef"))
        repo.save(place(kept))
        repo.flush()
        assertEquals(setOf(kept), dao.rows.keys)
    }
}

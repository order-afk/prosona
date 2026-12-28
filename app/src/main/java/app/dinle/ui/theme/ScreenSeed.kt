package app.dinle.ui.theme

import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.data.ColorSource
import app.dinle.data.Settings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch

/**
 * v1.9.0 spec §4.3: the one colour the app is drawn in. The colour of [book], the book in hand, or the fixed colour of
 * [settings]: always when the user chose one, otherwise only while there is no book.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun screenSeed(settings: Flow<Settings>, book: Flow<Book?>, seedOf: suspend (Book) -> CoverSeed): Flow<CoverSeed> =
    settings.map { it.colorSource to it.accentPalette }.distinctUntilChanged().flatMapLatest { (source, accent) ->
        when (source) {
            ColorSource.ACCENT -> flowOf(accent.seed)
            ColorSource.COVER -> book.distinctUntilChangedBy { it?.colourKey() }
                .mapLatest { b -> if (b == null) accent.seed else seedOf(b) }
        }
    }.distinctUntilChanged()

/**
 * v1.9.0 spec §5: the colour of each of [books], for the bar under its cover. Empty while one fixed colour is chosen: then
 * everything has that one. A colour is asked for once, however often a playing book's row changes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun bookSeeds(settings: Flow<Settings>, books: Flow<List<Book>>, seedOf: suspend (Book) -> CoverSeed): Flow<Map<BookId, CoverSeed>> =
    settings.map { it.colorSource }.distinctUntilChanged().flatMapLatest { source ->
        when (source) {
            ColorSource.ACCENT -> flowOf(emptyMap())
            ColorSource.COVER -> {
                val known = HashMap<List<Any?>, CoverSeed>()
                books.mapLatest { list -> list.associate { book -> book.id to known.getOrPut(book.colourKey()) { seedOf(book) } } }
            }
        }
    }.distinctUntilChanged()

/** Only what the colour depends on: a playing book's row changes every few seconds. */
private fun Book.colourKey(): List<Any?> = listOf(id, title, author, coverPath)

/** This flow, with [fallback] in front when nothing has come after [timeoutMs]. */
fun <T> Flow<T>.orAfter(timeoutMs: Long, fallback: suspend () -> T): Flow<T> = channelFlow {
    val waiting = launch {
        delay(timeoutMs)
        send(fallback())
    }
    collect {
        waiting.cancel()
        send(it)
    }
    waiting.cancel()
}

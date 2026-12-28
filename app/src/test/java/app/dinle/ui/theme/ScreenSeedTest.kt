package app.dinle.ui.theme

import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.data.AccentPalette
import app.dinle.data.ColorSource
import app.dinle.data.Settings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** v1.9.0 spec §4.3: which colour the whole app has. */
@OptIn(ExperimentalCoroutinesApi::class)
class ScreenSeedTest {
    private val red = CoverSeed(0.54, 0.18, 18.0)
    private val blue = CoverSeed(0.42, 0.14, 266.0)

    private fun book(title: String, coverPath: String? = null) =
        Book(BookId(title), title, null, BookLanguage.EN, emptyList(), coverPath, 2)

    private val asked = ArrayList<String>()
    private val seedOf: suspend (Book) -> CoverSeed = { asked += it.title; if (it.title == "red") red else blue }

    @Test
    fun `the screen follows the book and is the chosen colour without one`() = runTest(UnconfinedTestDispatcher()) {
        val settings = MutableStateFlow(Settings(colorSource = ColorSource.COVER, accentPalette = AccentPalette.DUSTY_PLUM))
        val now = MutableStateFlow<Book?>(null)
        val seen = ArrayList<CoverSeed>()
        backgroundScope.launch { screenSeed(settings, now, seedOf).collect(seen::add) }
        now.value = book("red")
        now.value = book("blue")
        now.value = null
        assertEquals(listOf(AccentPalette.DUSTY_PLUM.seed, red, blue, AccentPalette.DUSTY_PLUM.seed), seen)
    }

    @Test
    fun `a fixed colour ignores the books and does not wait for the library`() = runTest(UnconfinedTestDispatcher()) {
        val settings = MutableStateFlow(Settings(colorSource = ColorSource.ACCENT, accentPalette = AccentPalette.MUTED_TEAL))
        val neverLoaded = flow<Book?> { awaitCancellation() }
        assertEquals(AccentPalette.MUTED_TEAL.seed, screenSeed(settings, neverLoaded, seedOf).first())
        assertEquals(emptyList<String>(), asked)
    }

    @Test
    fun `switching the source shows at once`() = runTest(UnconfinedTestDispatcher()) {
        val settings = MutableStateFlow(Settings(colorSource = ColorSource.ACCENT, accentPalette = AccentPalette.MUTED_TEAL))
        val seen = ArrayList<CoverSeed>()
        backgroundScope.launch { screenSeed(settings, MutableStateFlow(book("red")), seedOf).collect(seen::add) }
        settings.value = settings.value.copy(colorSource = ColorSource.COVER)
        settings.value = settings.value.copy(colorSource = ColorSource.ACCENT)
        assertEquals(listOf(AccentPalette.MUTED_TEAL.seed, red, AccentPalette.MUTED_TEAL.seed), seen)
    }

    /** While a book plays, its position and so its row change every few seconds. */
    @Test
    fun `turning pages does not read the cover again, a new cover does`() = runTest(UnconfinedTestDispatcher()) {
        val now = MutableStateFlow<Book?>(book("red"))
        val settings = MutableStateFlow(Settings())
        backgroundScope.launch { screenSeed(settings, now, seedOf).collect {} }
        now.value = book("red").copy(textVersion = 3)
        settings.value = Settings(speed = 1.5f)
        assertEquals(listOf("red"), asked)
        now.value = book("red", coverPath = "/covers/red.jpg")
        assertEquals(listOf("red", "red"), asked)
    }

    @Test
    fun `a slow start shows the fallback and then the real thing`() = runTest {
        val slow = flow { delay(3_000); emit("book") }
        assertEquals(listOf("fallback", "book"), slow.orAfter(700) { "fallback" }.toList())
        val quick = flow { delay(100); emit("book"); delay(5_000); emit("next") }
        assertEquals(listOf("book", "next"), quick.orAfter(700) { "fallback" }.toList())
    }

    @Test
    fun `every book has its own colour, read once`() = runTest(UnconfinedTestDispatcher()) {
        val books = MutableStateFlow(listOf(book("red")))
        val seen = ArrayList<Map<BookId, CoverSeed>>()
        backgroundScope.launch { bookSeeds(MutableStateFlow(Settings(colorSource = ColorSource.COVER)), books, seedOf).collect(seen::add) }
        books.value = listOf(book("red"), book("blue"))
        assertEquals(mapOf(BookId("red") to red, BookId("blue") to blue), seen.last())
        assertEquals(listOf("red", "blue"), asked)
    }

    @Test
    fun `with one fixed colour no book has its own`() = runTest(UnconfinedTestDispatcher()) {
        val settings = MutableStateFlow(Settings(colorSource = ColorSource.ACCENT))
        assertEquals(emptyMap<BookId, CoverSeed>(), bookSeeds(settings, MutableStateFlow(listOf(book("red"))), seedOf).first())
        assertEquals(emptyList<String>(), asked)
    }
}

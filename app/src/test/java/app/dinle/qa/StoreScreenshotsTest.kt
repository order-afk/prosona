package app.dinle.qa

import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.AudioManager
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.core.model.BookLanguage
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.core.model.SegmentRef
import app.dinle.core.tts.EngineKind
import app.dinle.core.tts.PlaybackState
import app.dinle.core.tts.PlaybackStatus
import app.dinle.data.InstalledModel
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import app.dinle.data.db.ReadingSessionEntity
import app.dinle.domain.library.ShelfStatus
import app.dinle.importer.ImportResult
import app.dinle.playback.PlaybackEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.time.LocalDate

/**
 * The captures behind the READMEs and the store listings (docs/screenshots/README.md): the app itself, drawn on the JVM with
 * the books of `<releaseQa.shots>/books/<en|tr>/`, in the order of their file names. Without that property nothing runs.
 */
@RunWith(AndroidJUnit4::class)
class StoreScreenshotsTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()
    private val folder: File? = System.getProperty("releaseQa.shots")?.let(::File)

    @Before
    fun setUp() {
        assumeTrue("-PreleaseQa.shots is not set", folder != null)
        QaDevice.setUp()
    }

    @After
    fun tearDown() {
        if (folder != null) runBlocking { app.container.settingsRepository.update { Settings() } }
        QaDevice.reset()
    }

    @Test
    fun english() = everyScreen("en", "en-rUS", easySentence = 3)

    @Test
    fun turkish() = everyScreen("tr", "tr", easySentence = 2)

    /** [easySentence]: the one the voice is at in Easy view, where it has to be whole on a page of large text. */
    private fun everyScreen(language: String, qualifier: String, easySentence: Int) {
        phone(qualifier, night = false)
        ActivityScenario.launch(MainActivity::class.java).use {
            settings(Settings())
            waitFor(text(R.string.start_title))
            shot(language, "08-first-launch")
        }
        val books = shelve(File(folder, "books/$language"))
        for ((night, look) in listOf(false to "light", true to "dark")) {
            val dark = if (night) "-dark" else ""
            phone(qualifier, night)
            settings(Settings(screenLayout = ScreenLayout.FULL))
            inHand(books[0])
            app {
                shot(language, "01-now-$look")
                press(tab(R.string.tab_library))
                shot(language, "04-library-$look")
                press(tab(R.string.tab_journal))
                shot(language, "09-journal-$look")
                press(tab(R.string.tab_now))
                read()
                hear(books[0], SENTENCE)
                press(tab(R.string.reader_mode_sync))
                shot(language, "03-sync-$look")
                press(says(R.string.reader_text_and_theme))
                shot(language, "07-themes$dark")
            }
            app {
                read()
                press(tab(R.string.reader_mode_read))
                shot(language, "10-read-$look")
            }
            inHand(books[1])
            app {
                read()
                hear(books[1], SENTENCE)
                press(tab(R.string.reader_mode_listen))
                shot(language, "02-listen-$look")
            }
        }
        for (night in listOf(false, true)) {
            val dark = if (night) "-dark" else ""
            phone(qualifier, night)
            settings(Settings(screenLayout = ScreenLayout.EASY))
            inHand(books[0])
            app {
                shot(language, "05-easy-now$dark")
                read()
                hear(books[0], easySentence)
                press(tab(R.string.reader_mode_sync))
                shot(language, "06-easy-sync$dark")
            }
        }
    }

    private fun phone(qualifier: String, night: Boolean) {
        RuntimeEnvironment.setQualifiers("$qualifier-ldltr-w390dp-h844dp-port-${if (night) "night" else "notnight"}-xxhdpi")
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun settings(settings: Settings) = runBlocking { app.container.settingsRepository.update { settings } }

    /** The first five are being read, the sixth is finished and the rest are new. */
    private fun shelve(folder: File): List<Book> = runBlocking {
        val files = folder.listFiles { file -> file.extension == "epub" }.orEmpty().sortedBy { it.name }
        check(files.size >= 2) { "no books in $folder" }
        app.container.modelRepository.add(InstalledModel("shots", EngineKind.QUALITY, "Voice", "/nowhere", BookLanguage.entries.toSet(), 10, 44_100, 10, "x", 0))
        // The last one added stands first in the Library.
        val ids = files.reversed().map { file -> (app.container.epubImporter.importFrom(file.name) { file.inputStream() } as ImportResult.Imported).id }.reversed()
        val books = ids.map { app.container.bookRepository.book(it)!! }
        app.container.database.readingSessionDao().insertAll(MINUTES.mapIndexed { daysAgo, minutes -> session(LocalDate.now().minusDays(daysAgo.toLong()), minutes, folder.name) })
        app.getSystemService(AudioManager::class.java).setStreamVolume(AudioManager.STREAM_MUSIC, 9, 0)
        books.forEachIndexed { i, book ->
            if (i < 5) place(book, updatedAt = (files.size - i).toLong())
            app.container.bookRepository.setStatus(book.id, if (i < 5) ShelfStatus.READING else if (i == 5) ShelfStatus.FINISHED else ShelfStatus.UNREAD)
        }
        books
    }

    private fun session(day: LocalDate, minutes: Int, language: String) = ReadingSessionEntity(
        bookId = null, localDate = day.toString(), startedAtEpochMs = 0, durationSec = minutes * 60, mode = if (minutes % 2 == 0) "READ" else "LISTEN", bookLanguage = language,
    )

    /** Further into some books than into others. */
    private val Book.chapterInHand: Int get() = chapters.size * (2 + title.length % 5) / 9

    private suspend fun place(book: Book, updatedAt: Long) =
        app.container.positionRepository.saveNow(ReadingPosition(book.id, book.chapterInHand, 0, PositionSource.TTS, updatedAt))

    private fun inHand(book: Book) = runBlocking {
        place(book, updatedAt = System.currentTimeMillis())
        app.container.positionRepository.flush()
    }

    private fun app(act: () -> Unit) {
        player(PlaybackState())
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(tab(R.string.tab_library))
            act()
        }
        player(PlaybackState())
    }

    /** No voice can speak here, so the player is told what it would say while one does. */
    private fun hear(book: Book, sentence: Int) =
        player(PlaybackState(PlaybackStatus.PLAYING, book.id, SegmentRef(book.chapterInHand, sentence), EngineKind.QUALITY, bufferedMs = 9_000))

    private fun player(state: PlaybackState) {
        val field = PlaybackEngine::class.java.getDeclaredField("_state").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(app.container.playbackEngine) as MutableStateFlow<PlaybackState>).value = state
    }

    /** From Now, where the book in hand is. */
    private fun read() {
        press(text(R.string.action_read) and hasClickAction())
        waitFor(tab(R.string.reader_mode_sync))
    }

    private fun text(id: Int): SemanticsMatcher = hasText(app.getString(id))

    private fun says(id: Int): SemanticsMatcher = hasContentDescription(app.getString(id)) and hasClickAction()

    private fun tab(id: Int): SemanticsMatcher = text(id) and hasClickAction() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun waitFor(matcher: SemanticsMatcher) = compose.waitUntil(30_000) {
        compose.waitForIdle()
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun press(matcher: SemanticsMatcher) {
        waitFor(matcher)
        compose.onAllNodes(matcher).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** Every window of the app, a sheet over its page, once the covers are read and the movements are over. */
    private fun shot(language: String, name: String) {
        repeat(5) {
            compose.waitForIdle()
            Thread.sleep(200)
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        val windows = compose.onAllNodes(isRoot())
        val page = windows[0].captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
        // captureToImage gives the page again for a sheet's window, so a sheet draws itself.
        for (sheet in windows.fetchSemanticsNodes().drop(1)) (sheet.root as ViewRootForTest).view.rootView.draw(Canvas(page))
        File(folder, language).mkdirs()
        File(folder, "$language/$name.png").outputStream().use { page.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        /** A long one in the middle of the first page of both languages. */
        const val SENTENCE = 3

        /** An example reader's days for the Journal, today first; 0 is a day without the book. */
        val MINUTES = listOf(13, 24, 31, 18, 27, 0, 22, 35, 12, 21, 0, 0, 29, 16, 41, 20, 8, 0, 25, 33, 14, 23)
    }
}

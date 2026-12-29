package app.dinle.qa

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.core.tts.EngineKind
import app.dinle.data.InstalledModel
import app.dinle.data.PageFlipMode
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import app.dinle.importer.ImportResult
import app.dinle.ui.reader.ReaderMode
import app.dinle.ui.reader.ReaderViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** v1.9.0 spec §6, in the real app with a real book: what Easy view's buttons do, and that the way back loses nothing. */
@RunWith(AndroidJUnit4::class)
class EasyViewTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()
    private val imported = ArrayList<BookId>()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() {
        app.container.playback.stop()
        runBlocking {
            imported.forEach { app.container.epubImporter.delete(it) }
            app.container.settingsRepository.update { Settings() }
        }
        QaDevice.reset()
    }

    private fun stored(): Settings = runBlocking { app.container.settingsRepository.settings.first() }

    private fun bookInHand(settings: Settings, offset: Int = 0, voice: Boolean = true): BookId = runBlocking {
        app.container.settingsRepository.update { settings }
        if (voice) app.container.modelRepository.add(InstalledModel("easy", EngineKind.QUALITY, "Voice", "/nowhere", BookLanguage.entries.toSet(), 1, 44_100, 10, "x", 0))
        val title = "Easy ${System.nanoTime()}"
        val file = Fixtures.epub(title, "en", List(40) { "Sentence $it climbed the stairs every evening. He lit the lamp before the sun had set, and wrote a long letter." })
        val id = (app.container.epubImporter.importFrom("e.epub") { file.inputStream() } as ImportResult.Imported).id
        imported += id
        app.container.positionRepository.saveNow(ReadingPosition(id, 0, offset, PositionSource.MANUAL, System.currentTimeMillis()))
        app.container.positionRepository.flush()
        id
    }

    private val button = { id: Int -> hasText(app.getString(id)) and hasClickAction() }

    /** The modes share a word with a button (Now's Read is not the reader's Read). */
    private val tab = { id: Int -> button(id) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab) }

    /** The main thread's own work has to go on meanwhile: a write comes back to it. */
    private fun until(condition: () -> Boolean) = compose.waitUntil(20_000) {
        compose.waitForIdle()
        condition()
    }

    private fun waitFor(matcher: SemanticsMatcher) = until { shown(matcher) }

    private fun press(matcher: SemanticsMatcher) {
        waitFor(matcher)
        compose.onAllNodes(matcher).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun shown(matcher: SemanticsMatcher): Boolean = compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun ActivityScenario<MainActivity>.reader(id: BookId): ReaderViewModel {
        lateinit var vm: ReaderViewModel
        onActivity { vm = ViewModelProvider(it)["reader-${id.value}", ReaderViewModel::class.java] }
        return vm
    }

    private val easy = Settings(screenLayout = ScreenLayout.EASY)

    @Test
    fun theThreeTabsHaveTheirOwnScreens() {
        bookInHand(easy, offset = 400)
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(button(R.string.action_listen))
            assertTrue(shown(button(R.string.action_read)))
            press(tab(R.string.tab_library))
            // No filters and no options dots: a tile is one button, its options are on the long press.
            waitFor(SemanticsMatcher("a book") { n -> imported.any { runBlocking { app.container.bookRepository.book(it) }!!.title in n.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.joinToString() } })
            assertTrue(!shown(button(R.string.filter_all)))
            press(tab(R.string.tab_journal))
            waitFor(button(R.string.quotes_filter_bookmarks))
            assertTrue(shown(button(R.string.easy_finished)))
        }
    }

    @Test
    fun forwardAndBackTurnThePagesOfRead() {
        val id = bookInHand(easy)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            press(button(R.string.action_read))
            waitFor(button(R.string.easy_next))
            compose.onNode(tab(R.string.reader_mode_read)).assertIsSelected()
            val vm = scenario.reader(id)
            val start = vm.anchorOffset
            compose.waitUntil(20_000) { // paginated in the background
                press(button(R.string.easy_next))
                vm.anchorOffset > start
            }
            press(button(R.string.easy_previous))
            compose.waitUntil(20_000) {
                compose.waitForIdle()
                vm.anchorOffset == start
            }
        }
    }

    @Test
    fun theTextSizeIsEasyViewsOwn() {
        bookInHand(easy.copy(fontScale = 1.2f))
        ActivityScenario.launch(MainActivity::class.java).use {
            press(button(R.string.action_read))
            press(hasContentDescription(app.getString(R.string.cd_text_larger)))
            until { stored().easyTextSp == 32 }
            press(hasContentDescription(app.getString(R.string.cd_text_smaller)))
            until { stored().easyTextSp == 28 }
            assertEquals(1.2f, stored().fontScale, 0f)
        }
    }

    /** No voice is installed here, so the big button of Listen says what is missing instead of a Play that cannot. */
    @Test
    fun withoutAVoiceTheBigButtonGetsOne() {
        bookInHand(easy, voice = false)
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(button(R.string.action_read))
            press(button(R.string.action_get_voices))
            waitFor(hasText(app.getString(R.string.voices_title)))
        }
    }

    @Test
    fun moreSavesTheSentenceAndTheBookmark() {
        val id = bookInHand(easy, offset = 400)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            press(button(R.string.action_read))
            press(tab(R.string.reader_mode_listen))
            press(hasContentDescription(app.getString(R.string.easy_more)))
            press(button(R.string.sentence_bookmark_add))
            waitFor(button(R.string.bookmark_added))
            press(button(R.string.easy_save_sentence))
            waitFor(button(R.string.easy_sentence_saved))
            assertEquals(setOf("BOOKMARK", "QUOTE"), scenario.reader(id).bookmarks.value.map { it.kind }.toSet())
            press(button(R.string.bookmark_added))
            waitFor(button(R.string.sentence_bookmark_add))
        }
    }

    /** The three modes share one page: a switch between them never moves a word. */
    @Test
    fun theTextStaysWhereItIsFromModeToMode() {
        bookInHand(easy, offset = 900)
        ActivityScenario.launch(MainActivity::class.java).use {
            press(button(R.string.action_read))
            fun page(): List<Rect> = compose.onAllNodes(hasText("climbed the stairs", substring = true)).fetchSemanticsNodes().map { it.boundsInRoot }
            until { page().isNotEmpty() }
            val read = page()
            press(tab(R.string.reader_mode_sync))
            assertEquals(read, page())
            press(tab(R.string.reader_mode_listen))
            assertEquals("out of TalkBack's way under Listen", emptyList<Rect>(), page())
            press(tab(R.string.reader_mode_read))
            assertEquals(read, page())
        }
    }

    @Test
    fun backLeavesOnePageAtATime() {
        bookInHand(easy)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val back = { scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }; compose.waitForIdle() }
            press(button(R.string.action_read))
            press(tab(R.string.reader_mode_listen))
            press(hasContentDescription(app.getString(R.string.easy_more)))
            press(button(R.string.easy_change_voice))
            waitFor(hasText(app.getString(R.string.voice_number, 0)))
            assertFalse("nothing of the screen beneath", shown(tab(R.string.reader_mode_listen)))
            back()
            waitFor(button(R.string.easy_to_full))
            back()
            waitFor(tab(R.string.reader_mode_listen))
            press(hasContentDescription(app.getString(R.string.cd_speed, "1.0×")))
            press(hasContentDescription(app.getString(R.string.easy_faster)))
            until { stored().speed == 1.1f }
            back()
            assertTrue("the row of four is back", shown(hasContentDescription(app.getString(R.string.easy_more))))
            back()
            waitFor(tab(R.string.tab_now))
        }
    }

    /** Easy always turns pages; Full keeps the scrolling the reader chose there. */
    @Test
    fun switchingToFullViewKeepsTheBookTheModeAndThePlace() {
        val id = bookInHand(easy.copy(pageFlipMode = PageFlipMode.VERTICAL), offset = 900)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            press(button(R.string.action_read))
            press(tab(R.string.reader_mode_listen))
            val vm = scenario.reader(id)
            until { vm.state.value.chapter != null }
            fun place() = Triple(vm.state.value.chapterIndex, vm.state.value.chapter!!.segmentIndexAt(vm.anchorOffset), app.container.playback.state.value)
            val before = place()
            assertNotEquals("the page of the saved place", 0, before.second)
            press(hasContentDescription(app.getString(R.string.easy_more)))
            press(button(R.string.easy_to_full))
            waitFor(hasContentDescription(app.getString(R.string.cd_volume_slider))) // only Full view's stage has one
            compose.waitForIdle()
            assertEquals(ReaderMode.LISTEN, vm.mode.value)
            assertEquals("the same sentence, and nothing asked of the player", before, place())
            assertEquals(ScreenLayout.FULL, stored().screenLayout)
            assertEquals(PageFlipMode.VERTICAL, stored().pageFlipMode)
        }
    }

    @Test
    fun settingsSwitchTheLayoutBothWays() {
        bookInHand(Settings())
        ActivityScenario.launch(MainActivity::class.java).use {
            press(hasContentDescription(app.getString(R.string.cd_settings)))
            waitFor(hasText(app.getString(R.string.layout_title)))
            press(button(R.string.layout_easy))
            until { stored().screenLayout == ScreenLayout.EASY }
            waitFor(hasText(app.getString(R.string.layout_easy_help)))
            press(button(R.string.layout_full))
            until { stored().screenLayout == ScreenLayout.FULL }
            waitFor(hasText(app.getString(R.string.layout_full_help)))
        }
    }
}

package app.dinle.qa

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.model.BookId
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.importer.ImportResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The Now tab's two buttons go where they say: Listen starts the voice, Read opens a silent page. */
@RunWith(AndroidJUnit4::class)
class NowButtonsTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() {
        app.container.playback.stop()
        QaDevice.reset()
    }

    private fun bookInHand(title: String, offset: Int): BookId = runBlocking {
        val file = Fixtures.epub(title, "en", List(20) { "Sentence $it of $title stands on a line of its own." })
        val id = (app.container.epubImporter.importFrom("$title.epub") { file.inputStream() } as ImportResult.Imported).id
        app.container.positionRepository.saveNow(ReadingPosition(id, 0, offset, PositionSource.MANUAL, System.currentTimeMillis()))
        app.container.positionRepository.flush()
        id
    }

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(20_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun button(id: Int): SemanticsMatcher = hasText(app.getString(id)) and hasClickAction()

    @Test
    fun listenOpensTheStageAndAsksForTheVoice() {
        val id = bookInHand("Aloud", offset = 400)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitFor(button(R.string.action_listen))
            compose.onNode(button(R.string.action_listen)).performClick()
            waitFor(button(R.string.reader_mode_listen))
            compose.onNode(button(R.string.reader_mode_listen)).assertIsSelected()
            // No voice is installed here, so being asked to speak is as far as the player gets.
            compose.waitUntil(20_000) { app.container.playback.state.value.error == PlaybackError.NO_MODEL }
            assertEquals(id, app.container.playback.state.value.bookId)

            // Once per press: a rotation, or coming back to the app, never starts the voice again.
            app.container.playback.stop()
            compose.waitUntil(20_000) { app.container.playback.state.value.status == PlaybackStatus.IDLE }
            scenario.recreate()
            waitFor(button(R.string.reader_mode_listen))
            compose.mainClock.advanceTimeBy(1_000)
            compose.waitForIdle()
            assertEquals(PlaybackStatus.IDLE, app.container.playback.state.value.status)
        }
    }

    @Test
    fun readOpensAPageAndStaysSilent() {
        bookInHand("Silent", offset = 400)
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(button(R.string.action_read))
            compose.onNode(button(R.string.action_read)).performClick()
            waitFor(hasContentDescription(app.getString(R.string.cd_reader_modes)))
            compose.waitForIdle()
            compose.onNode(button(R.string.reader_mode_read)).assertIsSelected()
            assertEquals(PlaybackStatus.IDLE, app.container.playback.state.value.status)
        }
    }
}

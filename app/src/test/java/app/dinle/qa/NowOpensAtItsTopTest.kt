package app.dinle.qa

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.model.PositionSource
import app.dinle.core.model.ReadingPosition
import app.dinle.data.AppLanguage
import app.dinle.importer.ImportResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The book to pick up is the first thing on the Now tab, however late it is loaded and however large the text. */
@RunWith(AndroidJUnit4::class)
class NowOpensAtItsTopTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() = QaDevice.reset()

    @Test
    fun theBookIsNotScrolledAwayWhenItArrives() {
        QaDevice.configure(AppLanguage.EN, 2f)
        runBlocking {
            for (n in 1..5) {
                val file = Fixtures.epub("Book $n", "en", List(20) { "Sentence $it of book $n stands on a line of its own." })
                val id = (app.container.epubImporter.importFrom("$n.epub") { file.inputStream() } as ImportResult.Imported).id
                if (n == 1) app.container.positionRepository.saveNow(ReadingPosition(id, 0, 60, PositionSource.MANUAL, 1L))
            }
            app.container.positionRepository.flush()
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            val first = app.getString(R.string.tab_now)
            val desk = app.getString(R.string.now_continue_reading)
            compose.waitUntil(20_000) { compose.onAllNodes(hasText("Book 5"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() || compose.onAllNodes(hasText(desk), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            compose.waitForIdle()
            val title = compose.onAllNodesWithText(first, useUnmergedTree = true).onFirst().fetchSemanticsNode()
            val label = compose.onAllNodesWithText(desk, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
            assertTrue("the Continue card is not on screen", label != null && label.positionInRoot.y >= title.positionInRoot.y + title.size.height)
        }
    }
}

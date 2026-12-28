package app.dinle.qa

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.data.db.ReadingSessionEntity
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The first look at a tab never shows an empty shelf, or a lost streak, that is only not read yet. */
@RunWith(AndroidJUnit4::class)
class TabsWaitForTheirDataTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() = QaDevice.reset()

    private fun count(text: String): Int = compose.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun theFirstFrameOfATabIsNotTheEmptyOne() {
        runBlocking {
            val file = Fixtures.epub("Shelved", "en", listOf("One sentence is enough."))
            app.container.epubImporter.importFrom("s.epub") { file.inputStream() }
            app.container.database.readingSessionDao().insertAll(
                listOf(
                    ReadingSessionEntity(
                        bookId = null, localDate = LocalDate.now().toString(), startedAtEpochMs = 0,
                        durationSec = 300, mode = "READ", bookLanguage = "en",
                    ),
                ),
            )
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            for ((tab, wrong) in listOf(R.string.tab_library to R.string.library_empty_title, R.string.tab_journal to R.string.now_streak_none)) {
                val name = hasText(app.getString(tab)) and hasClickAction()
                compose.waitUntil(20_000) { compose.onAllNodes(name).fetchSemanticsNodes().isNotEmpty() }
                compose.mainClock.autoAdvance = false
                compose.onNode(name).performClick()
                repeat(30) {
                    compose.mainClock.advanceTimeByFrame()
                    assertEquals("frame $it of ${app.getString(tab)}", 0, count(app.getString(wrong)))
                }
                compose.mainClock.autoAdvance = true
                compose.waitForIdle()
            }
        }
    }
}

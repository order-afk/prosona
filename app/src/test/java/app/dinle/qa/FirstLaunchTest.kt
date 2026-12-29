package app.dinle.qa

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.data.AppLanguage
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** v1.9.0 spec §7, in the real app: the one question of the first launch. */
@RunWith(AndroidJUnit4::class)
class FirstLaunchTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        QaDevice.setUp()
        forget()
    }

    @After
    fun tearDown() {
        forget()
        app.container.appLocaleController.apply(AppLanguage.SYSTEM)
        QaDevice.reset()
    }

    /** DataStore outlives a test: the next one would find this one's answer. */
    private fun forget() = runBlocking { app.container.settingsRepository.update { Settings() } }

    private fun text(id: Int): SemanticsMatcher = hasText(app.getString(id))

    private fun button(id: Int): SemanticsMatcher = text(id) and hasClickAction()

    private fun shown(matcher: SemanticsMatcher): Boolean = compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(matcher: SemanticsMatcher) = compose.waitUntil(20_000) {
        compose.waitForIdle()
        shown(matcher)
    }

    private fun press(matcher: SemanticsMatcher) {
        waitFor(matcher)
        compose.onAllNodes(matcher).onFirst().performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun chosen(): ScreenLayout? = runBlocking { app.container.settingsRepository.settings.first() }.screenLayout

    private val question by lazy { text(R.string.start_title) and isHeading() }

    @Test
    fun easyOpensEasyViewAndIsNotAskedAgain() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitFor(question)
            assertTrue("each choice says what it is", shown(button(R.string.layout_easy) and text(R.string.start_easy)))
            assertTrue(shown(button(R.string.layout_full) and text(R.string.start_full)))
            assertFalse("the tabs wait for the answer", shown(text(R.string.tab_library)))
            press(button(R.string.layout_easy))
            waitFor(text(R.string.easy_empty_title))
            assertTrue(shown(button(R.string.library_add_book)))
            assertFalse(shown(question))
            assertEquals(ScreenLayout.EASY, chosen())
            scenario.recreate()
            waitFor(text(R.string.easy_empty_title))
            assertFalse(shown(question))
        }
    }

    @Test
    fun fullOpensFullView() {
        ActivityScenario.launch(MainActivity::class.java).use {
            press(button(R.string.layout_full))
            waitFor(text(R.string.now_empty_title))
            assertEquals(ScreenLayout.FULL, chosen())
        }
    }

    @Test
    fun aLibraryWithABookIsNotInterrupted() {
        runBlocking { app.container.epubImporter.importFrom("s.epub") { Fixtures.epub("Kept", "en", listOf("One sentence is enough.")).inputStream() } }
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(text(R.string.tab_library))
            assertFalse(shown(question))
            assertNull("the choice stays open in Settings", chosen())
        }
    }

    @Test
    fun backLeavesTheAppAndTheQuestionComesBack() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitFor(question)
            scenario.onActivity {
                it.onBackPressedDispatcher.onBackPressed()
                assertTrue(it.isFinishing)
            }
        }
        assertNull(chosen())
        ActivityScenario.launch(MainActivity::class.java).use { waitFor(question) }
    }

    @Test
    fun theLanguageCanBeChangedBeforeAnswering() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // In its own name, not as "System default": that would say nothing here.
            press(hasContentDescription(app.getString(R.string.settings_language)) and hasText("English") and hasClickAction())
            waitFor(hasSetTextAction())
            press(hasText("Deutsch") and hasClickAction())
            compose.waitForIdle()
            assertEquals(AppLanguage.DE, app.container.appLocaleController.current())
            assertNull(chosen())
        }
    }
}

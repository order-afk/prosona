package app.dinle.qa

import androidx.compose.ui.geometry.Offset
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
import app.dinle.data.AppLanguage
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The three tabs' titles stand in one place, so switching tabs moves nothing but the word. */
@RunWith(AndroidJUnit4::class)
class TabTitlesTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    /** Answered before the first launch: no question in the tabs' place. */
    private fun choose(layout: ScreenLayout?) = runBlocking {
        ApplicationProvider.getApplicationContext<DinleApp>().container.settingsRepository.update { Settings(screenLayout = layout) }
    }

    @Before
    fun setUp() {
        QaDevice.setUp()
        choose(ScreenLayout.FULL)
    }

    @After
    fun tearDown() {
        choose(null)
        QaDevice.reset()
    }

    @Test
    fun everyTabsTitleStandsWhereNowsDoes() {
        for (language in listOf(AppLanguage.EN, AppLanguage.TR, AppLanguage.AR)) for (scale in listOf(1f, 2f)) {
            QaDevice.configure(language, scale)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val places = listOf(R.string.tab_now to R.string.tab_now, R.string.tab_library to R.string.library_title, R.string.tab_journal to R.string.tab_journal)
                    .map { (tab, title) ->
                        lateinit var words: Pair<String, String>
                        scenario.onActivity { words = it.getString(tab) to it.getString(title) }
                        val name = hasText(words.first) and hasClickAction()
                        // The first frame waits for the settings and the colour of the book in hand.
                        compose.waitUntil(20_000) { compose.onAllNodes(name).fetchSemanticsNodes().isNotEmpty() }
                        compose.onNode(name).performClick()
                        compose.waitForIdle()
                        // The tab bar holds the same word: the title is the one without a click.
                        val bounds = compose.onNode(hasText(words.second) and !hasClickAction()).fetchSemanticsNode().boundsInRoot
                        Offset(if (language == AppLanguage.AR) bounds.right else bounds.left, bounds.top)
                    }
                assertEquals("${language.tag} $scale: $places", 1, places.toSet().size)
            }
        }
    }
}

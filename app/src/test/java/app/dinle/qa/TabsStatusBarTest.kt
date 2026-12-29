package app.dinle.qa

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.core.view.WindowCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.data.AccentPalette
import app.dinle.data.AppTheme
import app.dinle.data.ColorSource
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The clock and the battery stand on the book's colour on Now and Journal, and on the page in the Library. */
@RunWith(AndroidJUnit4::class)
class TabsStatusBarTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() {
        runBlocking { app.container.settingsRepository.update { Settings() } }
        QaDevice.reset()
    }

    /** Dark icons on: Now, Library, Journal. */
    private fun darkIcons(theme: AppTheme, accent: AccentPalette): List<Boolean> {
        runBlocking { app.container.settingsRepository.update { Settings(screenLayout = ScreenLayout.FULL, appTheme = theme, colorSource = ColorSource.ACCENT, accentPalette = accent) } }
        val seen = ArrayList<Boolean>()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            for (tab in listOf(R.string.tab_now, R.string.tab_library, R.string.tab_journal)) {
                val name = hasText(app.getString(tab)) and hasClickAction()
                compose.waitUntil(20_000) { compose.onAllNodes(name).fetchSemanticsNodes().isNotEmpty() }
                compose.onNode(name).performClick()
                compose.waitForIdle()
                scenario.onActivity { seen += WindowCompat.getInsetsController(it.window, it.window.decorView).isAppearanceLightStatusBars }
            }
        }
        return seen
    }

    @Test
    fun aDeepColourTakesLightIconsAndTheWhitePageDarkOnes() =
        assertEquals(listOf(false, true, false), darkIcons(AppTheme.PAPER, AccentPalette.SLATE_BLUE))

    @Test
    fun aBrightColourTakesDarkIcons() =
        assertEquals(listOf(true, true, true), darkIcons(AppTheme.PAPER, AccentPalette.OCHRE_AMBER))

    /** In the dark theme even a bright cover gives a deep area. */
    @Test
    fun theDarkThemeTakesLightIconsEverywhere() =
        assertEquals(listOf(false, false, false), darkIcons(AppTheme.NIGHT, AccentPalette.OCHRE_AMBER))
}

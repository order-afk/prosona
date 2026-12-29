package app.dinle.qa

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.data.AppLanguage
import app.dinle.data.AppTheme
import app.dinle.qa.ScreenAudit.flatten
import app.dinle.qa.ScreenAudit.spokenLabel
import app.dinle.ui.theme.DinleTheme
import app.dinle.ui.theme.NO_BOOK_SEED
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import kotlin.math.min

/** Easy view's screens (v1.9.0 spec §6) on small, usual and large phones, both ways up, at 100% and 200%. */
@RunWith(AndroidJUnit4::class)
class EasyScreensTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() {
        RuntimeEnvironment.setQualifiers("+w360dp-h740dp-port")
        QaDevice.reset()
    }

    private class Shown(val merged: SemanticsNode, val unmerged: SemanticsNode, val density: Density, val words: (Int) -> String)

    private fun eachScreen(sizes: List<String>, languages: List<AppLanguage>, scales: List<Float>, check: Shown.(case: String, EasySurfaces.Easy, rtl: Boolean) -> Unit) {
        for (size in sizes) for (language in languages) for (scale in scales) {
            RuntimeEnvironment.setQualifiers("+$size")
            QaDevice.configure(language, scale)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var shown by mutableStateOf<EasySurfaces.Easy?>(null)
                var density = Density(1f)
                lateinit var words: (Int) -> String
                scenario.onActivity { activity ->
                    density = Density(activity.resources.displayMetrics.density, scale)
                    words = { activity.getString(it) }
                    activity.setContent {
                        DinleTheme(AppTheme.PAPER, NO_BOOK_SEED) { Surface(Modifier.fillMaxSize()) { shown?.let { key(it.name) { it.content() } } } }
                    }
                }
                for (easy in EasySurfaces.ALL) {
                    shown = easy
                    compose.waitForIdle()
                    val merged = compose.onAllNodes(isRoot()).fetchSemanticsNodes()[0]
                    val unmerged = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()[0]
                    Shown(merged, unmerged, density, words).check("$size ${language.tag} $scale ${easy.name}", easy, language.isRtl)
                }
            }
        }
    }

    @Test
    fun everyScreenIsWholeAndOrderedOnEveryPhone() {
        val found = ArrayList<String>()
        eachScreen(SIZES, LANGUAGES, listOf(1f, 2f)) { case, easy, rtl ->
            val media = TRANSPORT.map(words).toSet()
            found += (
                ScreenAudit.layout(unmerged, density, userText = setOf(EasySurfaces.BOOK.title)) +
                    ScreenAudit.accessibility(merged, density, rtl, alwaysLtr = media) +
                    ScreenAudit.order(merged, easy.fromStart.map(words).let { if (rtl) it.reversed() else it }) +
                    ScreenAudit.order(merged, easy.fromLeft.map(words))
                ).map { "$case: $it" }
        }
        assertEquals("", found.joinToString("\n"))
    }

    /** "Touch targets are at least 56 dp; the main action is the largest thing on the screen", and nothing is off it at 100%. */
    @Test
    fun everyButtonIsLargeAndOnTheScreen() {
        val found = ArrayList<String>()
        eachScreen(SIZES, listOf(AppLanguage.EN, AppLanguage.RU, AppLanguage.AR), listOf(1f)) { case, easy, _ ->
            val least = 48 // the sun's and the bar's own; every other one is 56
            val buttons = merged.flatten().filter { it.config.contains(SemanticsActions.OnClick) }
            for (button in buttons) {
                val want = if (button.spokenLabel() in setOf(words(R.string.cd_brightness_auto_on))) least else 56
                if (min(button.size.width, button.size.height) < want * density.density - 1) found += "$case: ${button.spokenLabel()} is ${button.size}"
                val scrolls = easy.name in setOf("Easy-Library", "Easy-Voices")
                if (!scrolls && (button.boundsInRoot.height < button.size.height - 1 || button.boundsInRoot.width < button.size.width - 1)) found += "$case: ${button.spokenLabel()} is not all on the screen"
            }
            MAIN[easy.name]?.let { main ->
                val largest = buttons.maxBy { it.size.width.toLong() * it.size.height }
                if (largest.spokenLabel() != words(main)) found += "$case: the largest button is ${largest.spokenLabel()}"
            }
        }
        assertEquals("", found.joinToString("\n"))
    }

    private companion object {
        val SIZES = listOf("w320dp-h568dp-port", "w360dp-h640dp-port", "w390dp-h844dp-port", "w412dp-h915dp-port", "w640dp-h360dp-land", "w844dp-h390dp-land")
        val LANGUAGES = listOf(AppLanguage.EN, AppLanguage.TR, AppLanguage.DE, AppLanguage.RU, AppLanguage.HI, AppLanguage.BN, AppLanguage.AR, AppLanguage.UR)
        val TRANSPORT = listOf(R.string.easy_previous, R.string.easy_next, R.string.cd_play, R.string.cd_pause, R.string.action_get_voices)
        val MAIN = mapOf(
            "Easy-Now" to R.string.action_listen, "Easy-Now-playing" to R.string.cd_pause, "Easy-Empty" to R.string.library_add_book,
            "Easy-Listen" to R.string.cd_pause, "Easy-Listen-idle" to R.string.cd_play, "Easy-Listen-noVoice" to R.string.action_get_voices,
            "Easy-Sync" to R.string.cd_pause, "Easy-Read" to R.string.easy_next,
        )
    }
}

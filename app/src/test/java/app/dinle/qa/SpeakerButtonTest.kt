package app.dinle.qa

import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.MainActivity
import app.dinle.core.tts.EngineKind
import app.dinle.data.AppLanguage
import app.dinle.data.AppTheme
import app.dinle.ui.reader.ActiveSpeaker
import app.dinle.ui.reader.EnginePill
import app.dinle.ui.reader.SpeakerButton
import app.dinle.ui.reader.SpeakerMotion
import app.dinle.ui.reader.rememberSpeakerMotion
import app.dinle.ui.theme.DinleTheme
import app.dinle.ui.theme.NO_BOOK_SEED
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** v1.9.0 spec §5.2: when the icon moves, and when it must not. How it moves: `SpeakerChangeTest`. */
@RunWith(AndroidJUnit4::class)
class SpeakerButtonTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val ahab = ActiveSpeaker.Character("Ahab", 7)
    private val sona = ActiveSpeaker.Sona(EngineKind.ECO, 3)
    private var speaker: ActiveSpeaker by mutableStateOf(ahab)
    private var paragraph: Int? by mutableStateOf(1)
    private var playing by mutableStateOf(true)
    private lateinit var motion: SpeakerMotion

    @Before
    fun setUp() {
        QaDevice.setUp()
        QaDevice.configure(AppLanguage.EN, 1f)
    }

    @After
    fun tearDown() = QaDevice.reset()

    private fun shown(test: () -> Unit) = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        scenario.onActivity { activity ->
            activity.setContent {
                DinleTheme(AppTheme.PAPER, NO_BOOK_SEED) {
                    motion = rememberSpeakerMotion(speaker, paragraph, playing)
                    SpeakerButton(motion, speaker, EnginePill.LIGHTER_AUTO, lying = false, onClick = {})
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        test()
        compose.mainClock.autoAdvance = true
    }

    /** What is said in the test reaches the screen at once; the clock stands still. */
    private fun moves(): Boolean {
        Snapshot.sendApplyNotifications()
        repeat(6) {
            compose.mainClock.advanceTimeByFrame()
            if (motion.change.apart != 0f || motion.page.turned != 0f) return true
        }
        return false
    }

    private fun spoken(): String = compose.onNode(hasClickAction()).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    @Test
    fun anotherCharacterMovesTheMasksAndTalkBackHasTheNameAtOnce() = shown {
        assertEquals("nothing moves when the stage opens", false, moves())
        speaker = ActiveSpeaker.Character("Stubb", 2)
        assertTrue(moves())
        assertEquals("Now speaking: Stubb · Voice 2", spoken())
        compose.mainClock.advanceTimeBy(700)
        assertEquals(speaker, motion.change.shown)
        assertEquals("a new paragraph turns no page here", false, run { paragraph = 2; moves() })
    }

    @Test
    fun inAPauseTheNameChangesAndNothingMoves() = shown {
        playing = false
        speaker = ActiveSpeaker.Narrator(4)
        assertEquals(false, moves())
        assertEquals(speaker, motion.change.shown)
        speaker = sona
        paragraph = 2
        assertEquals(false, moves())
    }

    @Test
    fun aNewParagraphTurnsSonasPage() {
        speaker = sona
        shown {
            assertEquals("not when the stage opens", false, moves())
            paragraph = 2
            assertTrue(moves())
            compose.mainClock.advanceTimeBy(700)
            assertEquals(0f, motion.page.turned, 0f)
            paragraph = null // the voice went on to a chapter that is not shown yet
            assertEquals(false, moves())
            paragraph = 9
            assertEquals("coming back is no new paragraph", false, moves())
        }
    }

    /** The safety net is never taken for a choice: it says what it is and that it ends by itself. */
    @Test
    fun aLighterVoiceNobodyChoseIsExplained() {
        speaker = sona
        shown { assertEquals("Now speaking: Sona · Lighter voice · auto · Voice 3. Voice: a lighter voice for now. Your main voice returns on its own.", spoken()) }
    }
}

package app.dinle.qa

import android.text.format.DateFormat
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.tts.EngineKind
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.core.tts.SleepTimer
import app.dinle.data.AppLanguage
import app.dinle.data.AppTheme
import app.dinle.qa.ScreenAudit.flatten
import app.dinle.qa.ScreenAudit.spokenLabel
import app.dinle.ui.reader.ListenBar
import app.dinle.ui.reader.ListenState
import app.dinle.ui.theme.DinleTheme
import app.dinle.ui.theme.NO_BOOK_SEED
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import java.util.Date

/**
 * The dock's crowded states, which [LayoutMatrixTest] only samples: every error it can show and every sleep timer, in
 * every UI language, at 1.0x, just under the two-row threshold, and at 2.0x. Nothing may be cut. No state of the voice may
 * change the dock's height, and an error, which adds its row on top, may not move the transport.
 */
@RunWith(AndroidJUnit4::class)
class DockMatrixTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private class State(val name: String, val listen: ListenState)

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() = QaDevice.reset()

    @Test
    fun everyMessageAndEveryVoiceNameIsWholeInADockOfOneHeight() {
        val report = QaReport("dock")
        for (language in AppLanguage.entries.filter { it.tag != null && (QaDevice.languages.isEmpty() || it.tag in QaDevice.languages) }) {
            for (scale in SCALES) audit(language, scale, report)
        }
        report.finish()
    }

    private fun audit(language: AppLanguage, scale: Float, report: QaReport) {
        QaDevice.configure(language, scale)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var shown by mutableStateOf(IDLE)
            var density = Density(1f)
            lateinit var words: (Int) -> String
            lateinit var sides: List<String>
            scenario.onActivity { activity ->
                assertEquals("font scale", scale, activity.resources.configuration.fontScale, 0.01f)
                density = Density(activity.resources.displayMetrics.density, scale)
                words = { id -> activity.getString(id) }
                val clock = DateFormat.getTimeFormat(activity).format(Date(LATE))
                sides = listOf(activity.getString(R.string.cd_speed, "1.2×"), words(R.string.cd_sleep_off)) +
                    listOf(words(R.string.sleep_end_of_chapter), clock).map { activity.getString(R.string.cd_sleep_on, it) }
                activity.setContent {
                    DinleTheme(AppTheme.PAPER, NO_BOOK_SEED) {
                        Surface(Modifier.fillMaxSize()) {
                            Box(contentAlignment = Alignment.BottomCenter) {
                                Box(Modifier.testTag(DOCK)) {
                                    key(shown.name) {
                                        ListenBar(shown.listen, speed = 1.2f, chapterProgress = 0.4f, onPlayPause = {}, onSkip = {}, onOpenListening = {}, onOpenModels = {})
                                    }
                                }
                            }
                        }
                    }
                }
            }
            var height = 0
            var play = Offset.Zero
            for (state in STATES) {
                shown = state
                compose.waitForIdle()
                val root = compose.onNodeWithTag(DOCK)
                val merged = root.fetchSemanticsNode()
                val unmerged = compose.onNodeWithTag(DOCK, useUnmergedTree = true).fetchSemanticsNode()
                val transport = listOf(R.string.cd_previous_sentence, if (state.listen.active) R.string.cd_pause else R.string.cd_play, R.string.cd_next_sentence).map(words)
                val place = merged.flatten().first { it.spokenLabel() == transport[1] }.positionInRoot
                if (state === IDLE) {
                    height = merged.size.height
                    play = place
                }
                val texts = unmerged.flatten().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }
                val sleep = state.listen.sleepTimer == SleepTimer.EndOfChapter && words(R.string.dock_sleep_chapter_end) !in texts
                val findings = ScreenAudit.layout(unmerged, density) +
                    ScreenAudit.accessibility(merged, density, language == AppLanguage.AR, alwaysLtr = (transport + sides).toSet()) +
                    ScreenAudit.order(merged, transport) +
                    listOfNotNull(
                        "the dock is ${merged.size.height} px high, not $height".takeIf { state.listen.error == null && merged.size.height != height },
                        "Play moved from $play to $place".takeIf { place != play },
                        "the sleep timer's label is gone".takeIf { sleep },
                    )
                report.record(language.tag!!, scale.toString(), state.name, findings, root)
            }
        }
    }

    private companion object {
        const val DOCK = "dock"
        val SCALES = listOf(1f, 1.15f, 1.29f, 1.3f, 2f)
        val IDLE = State("idle", ListenState())

        /** The longest a 12-hour clock gets. */
        val LATE: Long = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 22, 48, 0) }.timeInMillis

        val PLAYING = ListenState(PlaybackStatus.PLAYING, engine = EngineKind.QUALITY)

        val STATES: List<State> = listOf(
            IDLE,
            State("playing", PLAYING),
            State("preparing", ListenState(PlaybackStatus.BUFFERING)),
            State("chapterEnd", PLAYING.copy(sleepTimer = SleepTimer.EndOfChapter)),
            State("clock", PLAYING.copy(sleepTimer = SleepTimer.Minutes(30), sleepAtMillis = LATE)),
        ) +
            PlaybackError.entries.flatMap { e ->
                listOf(
                    State("stopped-$e", ListenState(PlaybackStatus.ERROR, error = e.name)),
                    // "Could not change the voice." and the reason, while the old voice reads on.
                    State("switch-$e", ListenState(PlaybackStatus.PLAYING, engine = EngineKind.QUALITY, error = e.name)),
                )
            }
    }
}

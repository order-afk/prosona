package app.dinle.ui.reader

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.ui.MotionDurationScale
import app.dinle.core.tts.EngineKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §5.2: how the masks trade places and the page turns, frame by frame. */
class SpeakerChangeTest {
    private val ahab = ActiveSpeaker.Character("Ahab", 7)
    private val stubb = ActiveSpeaker.Character("Stubb", 2)
    private val narrator = ActiveSpeaker.Narrator(4)
    private val sona = ActiveSpeaker.Sona(EngineKind.QUALITY, 3)

    private class Clock(val scope: CoroutineScope, val frames: BroadcastFrameClock) {
        var now = 0L

        /** [ms] of frames, 10 ms each. */
        suspend fun run(ms: Int, each: () -> Unit = {}) {
            repeat(ms / 10) {
                repeat(3) { yield() }
                now += 10
                frames.sendFrame(now * 1_000_000)
                repeat(3) { yield() }
                each()
            }
        }
    }

    private fun frames(scale: Float = 1f, test: suspend Clock.() -> Unit) = runBlocking {
        val frames = BroadcastFrameClock()
        val motion = object : MotionDurationScale { override val scaleFactor = scale }
        val job = Job()
        Clock(CoroutineScope(coroutineContext + frames + motion + job), frames).test()
        job.cancel()
    }

    private fun Clock.show(change: SpeakerChange, speaker: ActiveSpeaker, animate: Boolean = true): Job = scope.launch { change.show(speaker, animate) }

    @Test
    fun theMaskBehindComesToTheFront() = frames {
        val change = SpeakerChange(ahab)
        assertFalse("comedy is in front at first", change.tragedyInFront)
        show(change, stubb)
        run(100)
        assertEquals("the old name until the masks are apart", ahab, change.shown)
        assertTrue(change.apart in 0.1f..0.95f)
        run(110) // 190 ms, and a frame to start on
        assertEquals(stubb, change.shown)
        assertTrue(change.tragedyInFront)
        run(350)
        assertEquals("closed again", 0f, change.apart, 0f)
        show(change, narrator)
        run(600)
        assertFalse("and back: the narrator is a speaker too", change.tragedyInFront)
        assertEquals(narrator, change.shown)
    }

    /** They trade depth only while they do not touch. */
    @Test
    fun theyTradeDepthOnlyWhenFullyApart() = frames {
        val change = SpeakerChange(ahab)
        show(change, stubb)
        var before = change.apart
        run(600) {
            if (change.tragedyInFront && before >= 0f) {
                assertTrue("$before", before > 0.9f)
                before = -1f
            } else if (before >= 0f) {
                before = change.apart
            }
        }
        assertEquals(-1f, before, 0f)
    }

    /** Motions never queue: what comes while the masks part is what they close on, after one swap. */
    @Test
    fun aChangeDuringTheMotionIsTakenIntoIt() = frames {
        val change = SpeakerChange(ahab)
        val first = show(change, stubb)
        run(100)
        first.cancelAndJoin()
        show(change, narrator)
        run(600)
        assertEquals(narrator, change.shown)
        assertTrue("one swap", change.tragedyInFront)
        assertEquals(0f, change.apart, 0f)
    }

    @Test
    fun backToTheSameSpeakerBeforeTheSwapClosesThemAgain() = frames {
        val change = SpeakerChange(ahab)
        val first = show(change, stubb)
        run(100)
        first.cancelAndJoin()
        show(change, ahab)
        run(600)
        assertEquals(ahab, change.shown)
        assertFalse(change.tragedyInFront)
        assertEquals(0f, change.apart, 0f)
    }

    /** Another voice for the same character is no other speaker. */
    @Test
    fun aNewVoiceForTheSameCharacterMovesNothing() = frames {
        val change = SpeakerChange(ahab)
        show(change, ahab.copy(voiceId = 1))
        run(50) { assertEquals(0f, change.apart, 0f) }
        assertEquals(ahab.copy(voiceId = 1), change.shown)
        assertFalse(change.tragedyInFront)
    }

    /** Paused (a skipped sentence), and to or from Sona, whose icon is another one. */
    @Test
    fun withoutMotionTheIconChangesAtOnce() = frames {
        val change = SpeakerChange(ahab)
        show(change, stubb, animate = false)
        run(10)
        assertEquals(stubb, change.shown)
        assertTrue(change.tragedyInFront)
        assertEquals(0f, change.apart, 0f)
        show(change, sona)
        run(10)
        assertEquals(sona, change.shown)
        assertEquals(0f, change.apart, 0f)
    }

    /** "Remove animations" in the phone's settings is a duration scale of 0. */
    @Test
    fun withAnimationsRemovedItIsDoneInTheNextFrames() = frames(scale = 0f) {
        val change = SpeakerChange(ahab)
        show(change, stubb)
        run(40)
        assertEquals(stubb, change.shown)
        assertTrue(change.tragedyInFront)
        assertEquals(0f, change.apart, 0f)
    }

    // --- Sona's page ---

    @Test
    fun aPageTurnsOnceAndLiesFlatAgain() = frames {
        val page = PageTurn()
        scope.launch { page.turn() }
        run(300)
        assertTrue(page.turned in 0.2f..0.98f)
        run(300)
        assertEquals(0f, page.turned, 0f)
    }

    /** Two short paragraphs in half a second: the page that is turning goes on. */
    @Test
    fun aParagraphDuringTheTurnDoesNotRestartIt() = frames {
        val page = PageTurn()
        scope.launch { page.turn() }
        run(300)
        val at = page.turned
        scope.launch { page.turn() }
        run(20)
        assertTrue("$at then ${page.turned}", page.turned >= at)
        run(270)
        assertEquals(0f, page.turned, 0f)
    }
}

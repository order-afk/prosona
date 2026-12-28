package app.dinle.ui.reader

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.dinle.core.model.ChapterText
import app.dinle.core.model.SegmentRef

/*
 * v1.9.0 spec §5.2: the two motions of the Listen stage. Each runs for about half a second and stands still otherwise.
 * With animations removed in the phone's settings Compose's clock finishes them in the next frame, by itself.
 */

private const val PART_MS = 190
private const val CLOSE_MS = 330
private const val TURN_MS = 560
private val PartEasing = CubicBezierEasing(0.3f, 0f, 0.5f, 1f)

/** Goes a little past the closed place and comes back. */
private val CloseEasing = CubicBezierEasing(0.3f, 1.35f, 0.5f, 1f)
private val TurnEasing = CubicBezierEasing(0.45f, 0f, 0.3f, 1f)

/** Whether [this] and [other] are the same speaker, whatever voice they have now. */
private fun ActiveSpeaker.isSame(other: ActiveSpeaker): Boolean = when (this) {
    is ActiveSpeaker.Character -> other is ActiveSpeaker.Character && other.name == name
    is ActiveSpeaker.Narrator -> other is ActiveSpeaker.Narrator
    is ActiveSpeaker.Sona -> other is ActiveSpeaker.Sona
}

/**
 * Persona: the masks part, trade depth while they do not touch, and close on the new speaker. One [show] at a time (the
 * caller cancels the last one): what comes during the motion is taken into it, so motions never queue.
 */
@Stable
internal class SpeakerChange(speaker: ActiveSpeaker) {
    /** Whose name is on the screen. */
    var shown: ActiveSpeaker by mutableStateOf(speaker)
        private set

    /** Which mask is in front says who speaks has changed, and nothing about the character or the mood. */
    var tragedyInFront: Boolean by mutableStateOf(false)
        private set

    private val gap = Animatable(0f)

    /** 0: closed, 1: fully parted. A little below 0 while they settle. */
    val apart: Float get() = gap.value

    suspend fun show(speaker: ActiveSpeaker, animate: Boolean) {
        val moves = animate && shown !is ActiveSpeaker.Sona && speaker !is ActiveSpeaker.Sona
        if (!speaker.isSame(shown)) {
            if (moves) gap.animateTo(1f, tween(PART_MS, easing = PartEasing))
            tragedyInFront = !tragedyInFront
        }
        shown = speaker
        if (moves) gap.animateTo(0f, tween(CLOSE_MS, easing = CloseEasing)) else gap.snapTo(0f)
    }
}

/** Sona: one page of the open book turns. */
@Stable
internal class PageTurn {
    private val leaf = Animatable(0f)

    /** 0: the leaf lies on the right, or none is turning; 1: it lies on the left. */
    val turned: Float get() = leaf.value

    /** A page that is turning goes on turning. */
    suspend fun turn() {
        if (leaf.isRunning) return
        leaf.animateTo(1f, tween(TURN_MS, easing = TurnEasing))
        leaf.snapTo(0f)
    }
}

/** The paragraph the sentence [heard] stands in, as a value that changes when another one starts; null: not in [chapter]. */
internal fun paragraphOf(chapter: ChapterText?, heard: SegmentRef?): Pair<Int, Int>? {
    if (chapter == null || heard == null || heard.chapterIndex != chapter.chapterIndex) return null
    return chapter.segments.getOrNull(heard.segmentIndex)?.let { chapter.chapterIndex to it.blockIndex }
}

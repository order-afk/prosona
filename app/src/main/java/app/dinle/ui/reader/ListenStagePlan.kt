package app.dinle.ui.reader

import app.dinle.core.model.ChapterText
import app.dinle.domain.stats.RemainingTimeEstimator

/*
 * v1.9.0 spec §5.1: the Listen stage's decisions, kept pure. All sizes in dp.
 */

/** A bar shorter than this is a button, not a bar. */
internal const val STAGE_BAR_MIN_DP: Int = 88

/** What stands under a bar beside the cover: its icon, and the gap to the voice. */
internal const val STAGE_BAR_FOOT_DP: Int = LEVEL_BAR_TOUCH_DP + 8

/** The two bars' own row where they lie flat. */
internal const val STAGE_FLAT_BARS_DP: Int = LEVEL_BAR_TOUCH_DP + 4

/** A smaller cover says nothing. */
internal const val STAGE_COVER_MIN_DP: Int = 72

/** Between the cover and what stands beside it. */
internal const val STAGE_HERO_GAP_DP: Int = 20

/** The two bars side by side, by their touch areas: the least that stands beside the cover. */
internal const val STAGE_BARS_DP: Int = LEVEL_BAR_TOUCH_DP * 2

/** The least a name needs beside its icon, at font scale 1.0. */
private const val NAME_ROOM_DP = 100

/**
 * The cover is [cover] high (2:3; 0: not drawn), with the bars standing [beside] it or lying flat below the progress.
 * [lying]: the voice's icon next to its words instead of over them.
 */
internal data class StagePlan(val beside: Boolean, val cover: Int, val lying: Boolean)

/**
 * [free] is what everything below the cover leaves of the screen, the flat bars' row not counted, [width] the stage's and
 * [voice] the height of the voice with its icon on top. The controls come first: the cover shrinks before the bars lie
 * down, and goes before anything has to be scrolled to.
 */
internal fun stagePlan(free: Int, width: Int, voice: Int, fontScale: Float): StagePlan {
    val most = (width - STAGE_HERO_GAP_DP - STAGE_BARS_DP).coerceAtLeast(0) * 3 / 2
    val high = minOf(free, most)
    if (fontScale < LARGE_FONT_SCALE && high - voice - STAGE_BAR_FOOT_DP >= STAGE_BAR_MIN_DP) return StagePlan(beside = true, cover = high, lying = false)
    val low = minOf(free - STAGE_FLAT_BARS_DP, most)
    val lying = low < voice
    val nameRoom = width - low * 2 / 3 - STAGE_HERO_GAP_DP - MASKS_WIDTH_DP - VOICE_ICON_GAP_DP
    val drawn = low >= STAGE_COVER_MIN_DP && !(lying && nameRoom < NAME_ROOM_DP * fontScale)
    return StagePlan(beside = false, cover = if (drawn) low else 0, lying = lying || !drawn)
}

/** What the transport needs beside the cover and the bars. */
private const val STAGE_CONTROLS_DP = 290f

/** Landscape: how high the cover and the bars stand, so that a cover of 2:3 leaves the transport its [width]. */
internal fun stageBesideHeight(width: Float, viewport: Float): Float =
    minOf(viewport - 16f, 360f, (width - STAGE_CONTROLS_DP - STAGE_BARS_DP - 2 * STAGE_HERO_GAP_DP) * 3 / 2).coerceAtLeast(0f)

/** Whole minutes from sentence [segment] to the end of [chapter] at [speed]; null without a sentence to count from. */
internal fun chapterMinutesLeft(chapter: ChapterText?, segment: Int?, speed: Float): Int? {
    val from = segment?.let { chapter?.segments?.getOrNull(it) } ?: return null
    return chapter?.let { RemainingTimeEstimator.minutes((it.text.length - from.start).toLong(), speed) }
}

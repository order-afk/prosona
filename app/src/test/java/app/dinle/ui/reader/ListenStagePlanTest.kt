package app.dinle.ui.reader

import app.dinle.core.model.Block
import app.dinle.core.model.BlockKind
import app.dinle.core.model.ChapterText
import app.dinle.core.model.SegmentRef
import app.dinle.core.model.TextSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §5.1: where the two bars stand, and what the cover gives up for the controls. All in dp here. */
class ListenStagePlanTest {
    /** A phone's stage: [width] less its margins, [free] high above the title. */
    private fun plan(width: Int, free: Int, voice: Int = 100, fontScale: Float = 1f): StagePlan = stagePlan(free, width, voice, fontScale)

    @Test
    fun besideTheCoverOfAnOrdinaryPhone() {
        // 390 × 844, as drawn: a cover of 226 × 339, the bars as tall as the voice leaves.
        val drawn = plan(width = 342, free = 380)
        assertTrue(drawn.beside)
        assertEquals(339, drawn.cover)
        // 360 × 800
        val common = plan(width = 312, free = 330)
        assertTrue(common.beside)
        assertEquals(294, common.cover)
    }

    /** The cover shrinks before the bars leave its side, and the bars leave before a control is scrolled away. */
    @Test
    fun aLowerScreenTakesFromTheCoverFirst() {
        val lower = plan(width = 312, free = 260)
        assertTrue(lower.beside)
        assertEquals(260, lower.cover)
        val flat = plan(width = 312, free = 200)
        assertFalse(flat.beside)
        assertEquals("less the bars' own row", 200 - STAGE_FLAT_BARS_DP, flat.cover)
    }

    @Test
    fun aBarIsNeverAStub() {
        for (free in 0..500) for (voice in listOf(76, 120, 160)) {
            val plan = plan(312, free, voice)
            if (plan.beside) assertTrue("$free $voice", plan.cover - voice - STAGE_BAR_FOOT_DP >= STAGE_BAR_MIN_DP)
        }
    }

    /** Beside a low cover the voice's icon stands next to its words, not over them, or the voice would be the higher one. */
    @Test
    fun theVoiceLiesDownBesideALowCover() {
        assertFalse(plan(312, free = 200).lying)
        val low = plan(312, free = 150)
        assertEquals(98, low.cover)
        assertTrue(low.lying)
        assertTrue("without a cover too", plan(312, free = 0).lying)
    }

    /** At large text the name needs the width more than the book needs a small picture. */
    @Test
    fun atLargeTextTheNameComesBeforeASmallCover() {
        assertEquals(98, plan(312, free = 150, voice = 116, fontScale = 1.3f).cover)
        assertEquals(0, plan(312, free = 150, voice = 144, fontScale = 2f).cover)
        assertEquals("a cover as high as the voice leaves it its width", 208, plan(312, free = 260, voice = 144, fontScale = 2f).cover)
    }

    /** Beside the cover there are 96 dp for a name: not enough for large letters. */
    @Test
    fun atLargeTextTheBarsLieFlat() {
        assertTrue(plan(312, free = 400).beside)
        assertFalse(plan(312, free = 400, fontScale = 1.3f).beside)
    }

    /** On a tablet's half screen a cover as high as the window would leave the transport half its width. */
    @Test
    fun besideTheCoverTheTransportKeepsItsWidth() {
        assertEquals("a phone on its side: the height decides", 175f, stageBesideHeight(692f, 191f), 0f)
        for (width in listOf(512f, 552f, 692f, 1200f)) for (viewport in listOf(179f, 313f, 700f)) {
            val cover = stageBesideHeight(width, viewport) * 2 / 3
            assertTrue("$width $viewport", width - cover - STAGE_BARS_DP - 2 * STAGE_HERO_GAP_DP >= 290f - 0.5f)
        }
    }

    /** A cover the size of a stamp says nothing: its room goes to the controls. */
    @Test
    fun belowAStampTheCoverGoes() {
        assertEquals(0, plan(312, STAGE_FLAT_BARS_DP + STAGE_COVER_MIN_DP - 1).cover)
        assertEquals(STAGE_COVER_MIN_DP, plan(312, STAGE_FLAT_BARS_DP + STAGE_COVER_MIN_DP).cover)
        assertEquals(0, plan(312, -200).cover)
    }

    // --- The start of a paragraph, for Sona's page ---

    private val chapter = ChapterText(
        chapterIndex = 3,
        text = "Loomings\nCall me Ishmael. Some years ago.\nIt is a way I have.",
        blocks = listOf(Block(0, BlockKind.HEADING, 0, 8), Block(1, BlockKind.PARAGRAPH, 9, 41), Block(2, BlockKind.PARAGRAPH, 42, 61)),
        segments = listOf(TextSegment(0, 0, 0, 8, ""), TextSegment(1, 1, 9, 25, ""), TextSegment(2, 1, 26, 41, ""), TextSegment(3, 2, 42, 61, "")),
    )

    @Test
    fun aParagraphKeepsItsPlaceThroughItsSentences() {
        val places = (0..3).map { paragraphOf(chapter, SegmentRef(3, it)) }
        assertEquals(places[1], places[2])
        assertEquals(3, places.toSet().size)
    }

    /** The first paragraph of the next chapter is a new one too, although both are number 0. */
    @Test
    fun anotherChapterIsAnotherParagraph() {
        val next = chapter.copy(chapterIndex = 4)
        assertTrue(paragraphOf(chapter, SegmentRef(3, 0)) != paragraphOf(next, SegmentRef(4, 0)))
    }

    @Test
    fun aSentenceOfAChapterThatIsNotShownIsUnknown() {
        assertNull(paragraphOf(chapter, SegmentRef(4, 0)))
        assertNull(paragraphOf(chapter, null))
        assertNull(paragraphOf(null, SegmentRef(3, 0)))
        assertNull(paragraphOf(chapter, SegmentRef(3, 99)))
    }

    // --- The minutes under the bar ---

    @Test
    fun theMinutesCountFromTheSentenceHeard() {
        val long = chapter.copy(text = "x".repeat(9_000), segments = listOf(TextSegment(0, 0, 0, 4_500, ""), TextSegment(1, 0, 4_500, 9_000, "")))
        assertEquals(10, chapterMinutesLeft(long, 0, speed = 1f))
        assertEquals(5, chapterMinutesLeft(long, 1, speed = 1f))
        assertEquals(5, chapterMinutesLeft(long, 0, speed = 2f))
        assertNull(chapterMinutesLeft(long, null, speed = 1f))
        assertNull(chapterMinutesLeft(null, 0, speed = 1f))
        assertNull(chapterMinutesLeft(long, 7, speed = 1f))
    }
}

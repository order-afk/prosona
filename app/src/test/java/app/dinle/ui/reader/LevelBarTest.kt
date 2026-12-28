package app.dinle.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Test

/** v1.9.0 spec §5.1: the bars fill from the foot, or from the start edge when they lie flat. */
class LevelBarTest {
    @Test
    fun aStandingBarFillsFromTheFoot() {
        assertEquals(1f, levelAt(x = 24f, y = 0f, width = 48f, height = 200f, standing = true, rtl = false), 0f)
        assertEquals(0.25f, levelAt(24f, 150f, 48f, 200f, standing = true, rtl = false), 0f)
        assertEquals(0f, levelAt(24f, 200f, 48f, 200f, standing = true, rtl = false), 0f)
        assertEquals("the screen's direction changes nothing", 0.25f, levelAt(24f, 150f, 48f, 200f, standing = true, rtl = true), 0f)
    }

    @Test
    fun aFlatBarFillsFromTheStartEdge() {
        assertEquals(0.25f, levelAt(50f, 10f, 200f, 48f, standing = false, rtl = false), 0f)
        assertEquals(0.75f, levelAt(50f, 10f, 200f, 48f, standing = false, rtl = true), 0f)
    }

    /** A finger may leave the bar while it drags. */
    @Test
    fun outsideTheBarIsItsNearestEnd() {
        assertEquals(1f, levelAt(0f, -80f, 48f, 200f, standing = true, rtl = false), 0f)
        assertEquals(0f, levelAt(0f, 900f, 48f, 200f, standing = true, rtl = false), 0f)
        assertEquals(0f, levelAt(0f, 0f, 0f, 0f, standing = true, rtl = false), 0f)
    }
}

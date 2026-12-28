package app.dinle.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §5.2: the places of the two masks, from the approved drawing. */
class SpeakerIconsTest {
    @Test
    fun atRestTheFrontMaskIsLargerAndLower() {
        assertEquals(MaskPose(0f, 5f, -7f, 1f), maskPose(-1, front = true, apart = 0f))
        assertEquals(MaskPose(25f, -2f, 11f, 0.84f), maskPose(1, front = false, apart = 0f))
        assertEquals(MaskPose(24f, 5f, 7f, 1f), maskPose(1, front = true, apart = 0f))
        assertEquals(MaskPose(1f, -2f, -11f, 0.84f), maskPose(-1, front = false, apart = 0f))
    }

    /** Fully apart front and back stand in the same place, so the change of depth cannot be seen as a jump. */
    @Test
    fun apartTheyDoNotTouchAndDepthMakesNoDifference() {
        for (side in listOf(-1, 1)) assertEquals(maskPose(side, front = true, apart = 1f), maskPose(side, front = false, apart = 1f))
        val left = maskPose(-1, true, 1f)
        val right = maskPose(1, true, 1f)
        val halfFace = 34f * 0.9f * 0.92f / 2 // the face is 34 of the mask's 40 wide
        assertTrue((right.x + 18f) - (left.x + 18f) > 2 * halfFace)
    }

    @Test
    fun theTurningLeafIsShadedOnlyWhileItIsInTheAir() {
        assertEquals(0f, leafShade(0f), 0f)
        assertEquals(1f, leafShade(0.5f), 0f)
        assertEquals(0f, leafShade(1f), 0f)
    }
}

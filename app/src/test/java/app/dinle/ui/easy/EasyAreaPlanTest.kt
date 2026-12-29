package app.dinle.ui.easy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §6: what stands in one of Easy view's big areas, whatever its size. All in dp. */
class EasyAreaPlanTest {
    @Test
    fun aRoomyAreaHasItsPictureOverTheWord() {
        assertEquals(EasyAreaPlan(icon = 118, beside = false), easyAreaPlan(width = 390, height = 330, wordWidth = 180, wordHeight = 46, icon = 118))
    }

    @Test
    fun aLowerAreaShrinksThePictureBeforeTheWord() {
        val plan = easyAreaPlan(width = 390, height = 130, wordWidth = 180, wordHeight = 46, icon = 118)
        assertTrue("$plan", !plan.beside && plan.icon in 24..117)
        assertTrue("$plan", plan.icon + 46 <= 130)
    }

    /** A phone on its side, or 200%: there is no height for two things, but there may be width. */
    @Test
    fun aFlatAreaHasThePictureBesideTheWord() {
        val plan = easyAreaPlan(width = 300, height = 64, wordWidth = 120, wordHeight = 40, icon = 56)
        assertTrue("$plan", plan.beside && plan.icon in 24..48)
    }

    @Test
    fun theWordStaysWhenThereIsRoomForOneThingOnly() {
        assertEquals(0, easyAreaPlan(width = 120, height = 60, wordWidth = 104, wordHeight = 44, icon = 56).icon)
    }

    @Test
    fun nothingIsEverLargerThanTheArea() {
        for (width in 60..800 step 20) for (height in 56..700 step 12) for (word in 20..120 step 20) {
            val plan = easyAreaPlan(width, height, minOf(word * 2, width), word, icon = 132)
            val case = "$width x $height, word $word: $plan"
            if (plan.icon == 0) continue
            assertTrue(case, plan.icon in 24..132)
            if (plan.beside) assertTrue(case, plan.icon + minOf(word * 2, width) <= width && plan.icon <= height) else assertTrue(case, plan.icon + word <= height && plan.icon <= width)
        }
    }
}

package app.dinle.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §5.1: the volume bar is the phone's own media volume, in the phone's own steps. */
class MediaVolumeTest {
    private class Phone(override var least: Int, override var most: Int, override var index: Int, val refuses: Boolean = false) : PhoneVolume {
        val written = ArrayList<Int>()

        override fun set(index: Int) {
            if (refuses) throw SecurityException("Not allowed to change Do Not Disturb state")
            written += index
            this.index = index
        }
    }

    private fun volume(phone: Phone) = MediaVolume(phone).apply { refresh() }

    @Test
    fun theBarStandsWhereThePhoneIs() {
        assertEquals(0f, volume(Phone(0, 15, 0)).level, 0f)
        assertEquals(0.4f, volume(Phone(0, 15, 6)).level, 0.001f)
        assertEquals(1f, volume(Phone(0, 15, 15)).level, 0f)
        assertEquals("from the phone's least, not from zero", 0.5f, volume(Phone(1, 11, 6)).level, 0.001f)
    }

    @Test
    fun aTouchSetsTheNearestStepAndTheFootIsSilence() {
        val phone = Phone(0, 15, 6)
        val volume = volume(phone)
        volume.set(0.98f)
        assertEquals(15, phone.index)
        volume.set(0.02f)
        assertEquals(0, phone.index)
        assertEquals(0f, volume.level, 0f)
        volume.set(Float.NaN)
        volume.set(-3f)
        assertEquals(0, phone.index)
        volume.set(3f)
        assertEquals(15, phone.index)
    }

    /** The finger passes many places within one step; each write is a call into the system. */
    @Test
    fun aDragWritesOncePerStep() {
        val phone = Phone(0, 15, 6)
        val volume = volume(phone)
        for (i in 40..60) volume.set(i / 100f)
        assertEquals(listOf(7, 8, 9), phone.written)
    }

    /** While the finger is down the bar is under it; let go, it stands on the phone's step. */
    @Test
    fun theBarFollowsTheFingerAndSettlesOnTheStep() {
        val volume = volume(Phone(0, 10, 5))
        volume.set(0.63f, touching = true)
        assertEquals(0.63f, volume.level, 0f)
        volume.settle()
        assertEquals(0.6f, volume.level, 0.001f)
    }

    /** Android refuses a change that would leave Do Not Disturb, and may hold a loud step back on headphones. */
    @Test
    fun aRefusedChangeLeavesTheBarWhereThePhoneIs() {
        val volume = volume(Phone(0, 15, 6, refuses = true))
        volume.set(0.9f, touching = true)
        volume.settle()
        assertEquals(0.4f, volume.level, 0.001f)
    }

    @Test
    fun theVolumeKeysMoveTheBarButNotUnderAFinger() {
        val phone = Phone(0, 15, 6)
        val volume = volume(phone)
        phone.index = 9
        volume.refresh()
        assertEquals(0.6f, volume.level, 0.001f)
        volume.set(0.3f, touching = true)
        volume.refresh() // the broadcast of our own change
        assertEquals(0.3f, volume.level, 0f)
        phone.index = 12
        volume.settle()
        assertEquals(0.8f, volume.level, 0.001f)
    }

    /** Another device (headphones) can have another number of steps. */
    @Test
    fun theNumberOfStepsMayChange() {
        val phone = Phone(0, 15, 15)
        val volume = volume(phone)
        phone.most = 30
        volume.refresh()
        assertEquals(0.5f, volume.level, 0.001f)
    }

    /** One TalkBack swipe is one of the phone's steps: a twentieth of the bar would round back to the same one. */
    @Test
    fun aTalkBackSwipeAlwaysMovesAStep() {
        assertEquals(14, volume(Phone(0, 15, 6)).stops)
        assertEquals(9, volume(Phone(0, 10, 6)).stops)
        assertEquals("150 steps are too many swipes: Compose's own twentieths", 0, volume(Phone(0, 150, 6)).stops)
        val phone = Phone(0, 10, 6)
        val volume = volume(phone)
        volume.set(volume.level - 1f / (volume.stops + 1))
        assertEquals(5, phone.index)
    }

    @Test
    fun aPhoneWithoutStepsIsNotDividedByZero() {
        assertEquals(0f, volume(Phone(0, 0, 0)).level, 0f)
        assertTrue(volume(Phone(0, 1, 1)).level == 1f)
    }
}

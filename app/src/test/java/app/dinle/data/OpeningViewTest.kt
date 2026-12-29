package app.dinle.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** v1.9.0 spec §7: who is asked how the screen should look, and that nobody is asked twice. */
@OptIn(ExperimentalCoroutinesApi::class)
class OpeningViewTest {
    private val settings = MutableStateFlow(Settings())
    private var books = false

    private fun seen(act: () -> Unit): List<OpeningView> {
        val seen = ArrayList<OpeningView>()
        runTest(UnconfinedTestDispatcher()) {
            val job = launch { openingView(settings) { books }.toList(seen) }
            act()
            job.cancel()
        }
        return seen
    }

    private fun choose(layout: ScreenLayout?) {
        settings.value = settings.value.copy(screenLayout = layout)
    }

    @Test
    fun anEmptyLibraryWithoutAChoiceIsAsked() = assertEquals(listOf(OpeningView.QUESTION), seen {})

    @Test
    fun theAnswerIsTheNextThingOnTheScreen() {
        // Not Full view for a moment and then Easy.
        assertEquals(listOf(OpeningView.QUESTION, OpeningView.EASY), seen { choose(ScreenLayout.EASY) })
        choose(null)
        assertEquals(listOf(OpeningView.QUESTION, OpeningView.FULL), seen { choose(ScreenLayout.FULL) })
    }

    @Test
    fun peopleWithBooksKeepFullViewUnasked() {
        books = true
        assertEquals(listOf(OpeningView.FULL), seen {})
    }

    /** The question belongs to the start of the app, not to the moment after deleting a book. */
    @Test
    fun removingTheLastBookAsksNothing() {
        books = true
        assertEquals(
            listOf(OpeningView.FULL),
            seen {
                books = false
                settings.value = settings.value.copy(speed = 1.2f)
            },
        )
    }

    @Test
    fun aChoiceIsKeptWhateverTheLibraryHolds() {
        choose(ScreenLayout.EASY)
        assertEquals(listOf(OpeningView.EASY), seen {})
        books = true
        assertEquals(listOf(OpeningView.EASY, OpeningView.FULL), seen { choose(ScreenLayout.FULL) })
    }
}

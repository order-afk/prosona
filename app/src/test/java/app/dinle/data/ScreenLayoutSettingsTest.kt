package app.dinle.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** v1.9.0 spec §8: the screen layout and Easy view's text size in DataStore. */
class ScreenLayoutSettingsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val file: File get() = File(tmp.root, "settings.preferences_pb")
    private val layoutKey = stringPreferencesKey("screen_layout")
    private val textKey = intPreferencesKey("easy_text_sp")

    private fun <T> withStore(block: suspend (DataStore<Preferences>) -> T): T = runBlocking {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        try {
            block(store)
        } finally {
            job.cancelAndJoin() // one active DataStore per file: close before the next instance opens it
        }
    }

    private fun <T> withRepository(block: suspend (SettingsRepository) -> T): T = withStore { block(SettingsRepository(it)) }

    @Test
    fun nothingIsChosenOnANewInstallAndTheScreenIsFull() {
        val s = withRepository { it.settings.first() }
        assertNull(s.screenLayout)
        assertFalse(s.easyView)
        assertEquals(28, s.easyTextSp)
    }

    /** Every write stores every setting: "not chosen" must stay out, or the first launch never asks. */
    @Test
    fun changingSomethingElseDoesNotChooseALayout() {
        withRepository { repo -> repo.update { it.copy(speed = 1.2f) } }
        assertFalse(withStore { layoutKey in it.data.first() })
        assertNull(withRepository { it.settings.first() }.screenLayout)
    }

    @Test
    fun aChosenLayoutIsKeptAndCanBeTakenBack() {
        ScreenLayout.entries.forEach { layout ->
            withRepository { repo -> repo.update { it.copy(screenLayout = layout) } }
            val s = withRepository { it.settings.first() }
            assertEquals(layout, s.screenLayout)
            assertEquals(layout == ScreenLayout.EASY, s.easyView)
        }
        withRepository { repo -> repo.update { it.copy(screenLayout = null) } }
        assertFalse(withStore { layoutKey in it.data.first() })
    }

    @Test
    fun anUnknownLayoutReadsAsNotChosen() {
        withStore { store -> store.edit { it[layoutKey] = "HUGE" } }
        assertNull(withRepository { it.settings.first() }.screenLayout)
    }

    @Test
    fun aTextStepChangesTheLayoutInUseAlone() {
        val full = Settings(fontScale = 1f, easyTextSp = 28)
        assertEquals(1.1f, full.withTextStep(+1).fontScale, 0.001f)
        assertEquals(28, full.withTextStep(+1).easyTextSp)
        val easy = full.copy(screenLayout = ScreenLayout.EASY)
        assertEquals(24, easy.withTextStep(-1).easyTextSp)
        assertEquals(1f, easy.withTextStep(-1).fontScale, 0f)
        assertEquals(EASY_TEXT_SP.last, generateSequence(easy) { it.withTextStep(+1) }.elementAt(20).easyTextSp)
        assertEquals(FONT_SCALES.start, generateSequence(full) { it.withTextStep(-1) }.elementAt(20).fontScale, 0f)
    }

    @Test
    fun easyViewsTextSizeIsItsOwnAndStaysInItsRange() {
        withRepository { repo -> repo.update { it.copy(easyTextSp = 36) } }
        val s = withRepository { it.settings.first() }
        assertEquals(36, s.easyTextSp)
        assertEquals("Full view's size is untouched", 1f, s.fontScale)
        withRepository { repo -> repo.update { it.copy(easyTextSp = 400) } }
        assertEquals(EASY_TEXT_SP.last, withRepository { it.settings.first() }.easyTextSp)
        withStore { store -> store.edit { it[textKey] = 1 } }
        assertEquals(EASY_TEXT_SP.first, withRepository { it.settings.first() }.easyTextSp)
    }
}

package app.dinle.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** v1.6.1: the accent palette in DataStore, beside the app theme; v1.9.0: whether it or the book colours the screen. */
class AccentPaletteSettingsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun <T> withStore(file: File, block: suspend (DataStore<Preferences>) -> T): T = runBlocking {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        try {
            block(store)
        } finally {
            job.cancelAndJoin() // one active DataStore per file: close before the next instance opens it
        }
    }

    private fun <T> withRepository(file: File, block: suspend (SettingsRepository) -> T): T = withStore(file) { block(SettingsRepository(it)) }

    private val accentKey = stringPreferencesKey("accent_palette")

    /** v1.9.0: the colour comes from the book; with no book yet it is Indigo. */
    @Test
    fun aNewInstallTakesTheBooksColour() {
        val s = withRepository(File(tmp.root, "settings.preferences_pb")) { it.settings.first() }
        assertEquals(ColorSource.COVER, s.colorSource)
        assertEquals(AccentPalette.SLATE_BLUE, s.accentPalette)
    }

    /**
     * v1.8.1 and before wrote the accent with every settings change, so a stored Terracotta was never chosen by most;
     * any other accent was.
     */
    @Test
    fun anUpdateKeepsAChosenAccentAndLetsTerracottaGo() {
        AccentPalette.entries.forEach { stored ->
            val file = File(tmp.root, "v181_${stored.name}.preferences_pb")
            withStore(file) { store -> store.edit { it[accentKey] = stored.name } }
            val s = withRepository(file) { it.settings.first() }
            assertEquals("$stored", stored, s.accentPalette)
            assertEquals("$stored", if (stored == AccentPalette.TERRACOTTA) ColorSource.COVER else ColorSource.ACCENT, s.colorSource)
        }
    }

    @Test
    fun theSourceIsKeptWhateverTheAccent() {
        ColorSource.entries.forEach { source ->
            AccentPalette.entries.forEach { accent ->
                val file = File(tmp.root, "${source.name}_${accent.name}.preferences_pb")
                withRepository(file) { repo -> repo.update { it.copy(accentPalette = accent, colorSource = source) } }
                val s = withRepository(file) { it.settings.first() }
                assertEquals("$source $accent", source, s.colorSource)
                assertEquals("$source $accent", accent, s.accentPalette)
            }
        }
    }

    /** Changing something else on a phone that was updated must not turn "nothing chosen" into a choice. */
    @Test
    fun anUnrelatedChangeAfterTheUpdateKeepsTheSource() {
        for (stored in listOf(AccentPalette.TERRACOTTA, AccentPalette.DUSTY_PLUM)) {
            val file = File(tmp.root, "later_${stored.name}.preferences_pb")
            withStore(file) { store -> store.edit { it[accentKey] = stored.name } }
            val before = withRepository(file) { it.settings.first() }
            withRepository(file) { repo -> repo.update { it.copy(fontScale = 1.4f) } }
            assertEquals(before.copy(fontScale = 1.4f), withRepository(file) { it.settings.first() })
        }
    }

    @Test
    fun anUnknownSourceReadsAsIfNoneWereStored() {
        val file = File(tmp.root, "settings.preferences_pb")
        withStore(file) { store ->
            store.edit {
                it[accentKey] = AccentPalette.MUTED_TEAL.name
                it[stringPreferencesKey("color_source")] = "WALLPAPER"
            }
        }
        assertEquals(ColorSource.ACCENT, withRepository(file) { it.settings.first() }.colorSource)
    }

    @Test
    fun everyAccentSurvivesANewDataStore() {
        AccentPalette.entries.forEach { accent ->
            val file = File(tmp.root, "settings_${accent.name}.preferences_pb")
            withRepository(file) { repo -> repo.update { it.copy(accentPalette = accent, appTheme = AppTheme.AMOLED) } }
            val s = withRepository(file) { it.settings.first() } // a fresh process reading the same file
            assertEquals(accent, s.accentPalette)
            assertEquals(AppTheme.AMOLED, s.appTheme)
        }
    }

    @Test
    fun theKeyHoldsTheEnumName() {
        val file = File(tmp.root, "settings.preferences_pb")
        withRepository(file) { repo -> repo.update { it.copy(accentPalette = AccentPalette.DUSTY_PLUM) } }
        val raw = withStore(file) { store -> store.data.first()[stringPreferencesKey("accent_palette")] }
        assertEquals("DUSTY_PLUM", raw)
    }

    @Test
    fun anUnknownAccentReadsAsIfNoneWereStored() {
        val file = File(tmp.root, "settings.preferences_pb")
        withStore(file) { store -> store.edit { it[stringPreferencesKey("accent_palette")] = "NEON_PINK" } }
        val s = withRepository(file) { it.settings.first() }
        assertEquals(AccentPalette.SLATE_BLUE, s.accentPalette)
        assertEquals(ColorSource.COVER, s.colorSource)
    }

    @Test
    fun changingTheAccentLeavesOtherSettingsAlone() {
        val file = File(tmp.root, "settings.preferences_pb")
        withRepository(file) { repo ->
            repo.update { it.copy(appTheme = AppTheme.PAPER, readerTheme = ReaderTheme.SEPIA, fontScale = 1.3f) }
            repo.update { it.copy(accentPalette = AccentPalette.MUTED_TEAL) }
        }
        val s = withRepository(file) { it.settings.first() }
        assertEquals(Settings(appTheme = AppTheme.PAPER, readerTheme = ReaderTheme.SEPIA, fontScale = 1.3f, accentPalette = AccentPalette.MUTED_TEAL), s)
    }
}

package app.dinle.backup

import app.dinle.core.backup.BackupCodec
import app.dinle.core.backup.BackupData
import app.dinle.core.backup.BackupDecodeResult
import app.dinle.core.backup.BackupEnvelope
import app.dinle.core.backup.BackupPreferences
import app.dinle.data.AccentPalette
import app.dinle.data.AppTheme
import app.dinle.data.ColorSource
import app.dinle.data.ReaderTheme
import app.dinle.data.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.6.1: the accent palette in a backup's preferences, from Settings to .prosona.json text and back. */
class PreferencesBackupAccentTest {

    private fun exportText(s: Settings): String = encode(
        BackupSnapshot.toBackupData(
            RoomRows(),
            PreferencesBackup.toBackup(s),
            readerPreferences = PreferencesBackup.toReaderBackup(s),
        ).data,
    )

    private fun encode(data: BackupData): String = BackupCodec.encode(
        BackupEnvelope(
            appVersion = "1.6.1",
            exportedAt = "2026-12-13T09:00:00Z",
            exportedAtEpochMs = 1_765_616_400_000L,
            includesEpubs = false,
            data = data,
        ),
    )

    private fun restore(current: Settings, text: String): Settings {
        val decoded = BackupCodec.decode(text)
        assertTrue("expected Ok, got $decoded", decoded is BackupDecodeResult.Ok)
        val prefs = (decoded as BackupDecodeResult.Ok).envelope.data.preferences!!
        return PreferencesBackup.applyPreferences(current, prefs)
    }

    @Test
    fun exportWritesTheAccentName() {
        AccentPalette.entries.forEach { accent ->
            assertEquals(accent.name, PreferencesBackup.toBackup(Settings(accentPalette = accent)).accentPalette)
        }
        ColorSource.entries.forEach { source ->
            assertEquals(source.name, PreferencesBackup.toBackup(Settings(colorSource = source)).colorSource)
        }
    }

    /** Export, change the accent, restore: the exported accent is back, and the app theme travels with it. */
    @Test
    fun exportChangeRestoreBringsTheAccentBack() {
        AccentPalette.entries.forEach { exported ->
            val text = exportText(Settings(appTheme = AppTheme.AMOLED, accentPalette = exported))
            AccentPalette.entries.filter { it != exported }.forEach { changed ->
                val restored = restore(Settings(accentPalette = changed), text)
                assertEquals("$exported over $changed", exported, restored.accentPalette)
                assertEquals(AppTheme.AMOLED, restored.appTheme)
            }
        }
    }

    @Test
    fun exportChangeRestoreBringsTheSourceBack() {
        ColorSource.entries.forEach { exported ->
            AccentPalette.entries.forEach { accent ->
                val text = exportText(Settings(accentPalette = accent, colorSource = exported))
                ColorSource.entries.forEach { current ->
                    val restored = restore(Settings(colorSource = current), text)
                    assertEquals("$exported $accent over $current", exported, restored.colorSource)
                    assertEquals(accent, restored.accentPalette)
                }
            }
        }
    }

    /** A v1.6.1–v1.8.1 file has an accent and no source: as on an updated phone, only Terracotta was no choice. */
    @Test
    fun aV181BackupKeepsAChosenAccentAndLetsTerracottaGo() {
        AccentPalette.entries.forEach { accent ->
            val restored = PreferencesBackup.applyPreferences(Settings(), BackupPreferences(accentPalette = accent.name))
            assertEquals("$accent", accent, restored.accentPalette)
            assertEquals("$accent", if (accent == AccentPalette.TERRACOTTA) ColorSource.COVER else ColorSource.ACCENT, restored.colorSource)
        }
        val unknown = BackupPreferences(accentPalette = "MUTED_TEAL", colorSource = "WALLPAPER")
        assertEquals(ColorSource.ACCENT, PreferencesBackup.applyPreferences(Settings(), unknown).colorSource)
    }

    /** A v1.3–v1.6.0 file has no colour at all: it says nothing, so this phone's choice stands. */
    @Test
    fun aBackupWithoutAColourLeavesTheChoiceAlone() {
        val v160 = PreferencesBackup.toBackup(Settings(readerTheme = ReaderTheme.SEPIA, appTheme = AppTheme.NIGHT)).copy(accentPalette = null, colorSource = null)
        val text = encode(BackupData(preferences = v160))
        assertFalse(text, text.contains("accentPalette") || text.contains("colorSource"))
        ColorSource.entries.forEach { source ->
            val restored = restore(Settings(accentPalette = AccentPalette.CLARET_RED, colorSource = source), text)
            assertEquals(AccentPalette.CLARET_RED, restored.accentPalette)
            assertEquals(source, restored.colorSource)
            assertEquals(ReaderTheme.SEPIA, restored.readerTheme)
            assertEquals(AppTheme.NIGHT, restored.appTheme)
        }
    }

    @Test
    fun anUnknownAccentNameLeavesTheChoiceAlone() {
        val current = Settings(accentPalette = AccentPalette.MUTED_TEAL, colorSource = ColorSource.ACCENT)
        listOf("NEON_PINK", "", "slate_blue", "Blue").forEach { name ->
            assertEquals("'$name'", current, PreferencesBackup.applyPreferences(current, BackupPreferences(accentPalette = name)))
        }
    }

    @Test
    fun theAccentDoesNotTouchOtherSettings() {
        val current = Settings(appTheme = AppTheme.PAPER, readerTheme = ReaderTheme.BLACK, fontScale = 1.4f)
        val restored = PreferencesBackup.applyPreferences(current, BackupPreferences(accentPalette = "OCHRE_AMBER"))
        assertEquals(current.copy(accentPalette = AccentPalette.OCHRE_AMBER, colorSource = ColorSource.ACCENT), restored)
    }
}

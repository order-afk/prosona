package app.dinle.backup

import app.dinle.core.backup.BackupCodec
import app.dinle.core.backup.BackupData
import app.dinle.core.backup.BackupDecodeResult
import app.dinle.core.backup.BackupEnvelope
import app.dinle.core.backup.BackupPreferences
import app.dinle.data.ScreenLayout
import app.dinle.data.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0 spec §8: the screen layout and Easy view's text size, from Settings to .prosona.json text and back. */
class PreferencesBackupLayoutTest {

    private fun exportText(s: Settings): String = BackupCodec.encode(
        BackupEnvelope(
            appVersion = "1.9.0",
            exportedAt = "2026-12-29T09:00:00Z",
            exportedAtEpochMs = 1L,
            includesEpubs = false,
            data = BackupData(preferences = PreferencesBackup.toBackup(s)),
        ),
    )

    private fun restore(current: Settings, text: String): Settings {
        val decoded = BackupCodec.decode(text)
        assertTrue("expected Ok, got $decoded", decoded is BackupDecodeResult.Ok)
        return PreferencesBackup.applyPreferences(current, (decoded as BackupDecodeResult.Ok).envelope.data.preferences!!)
    }

    @Test
    fun bothTravel() {
        ScreenLayout.entries.forEach { layout ->
            val restored = restore(Settings(), exportText(Settings(screenLayout = layout, easyTextSp = 40)))
            assertEquals(layout, restored.screenLayout)
            assertEquals(40, restored.easyTextSp)
        }
    }

    /** Nobody chose on the old phone: this phone's choice stands, and one that was never asked is still to be asked. */
    @Test
    fun aLayoutNobodyChoseIsNotInTheFile() {
        val text = exportText(Settings())
        assertFalse(text, text.contains("screenLayout"))
        assertEquals(ScreenLayout.EASY, restore(Settings(screenLayout = ScreenLayout.EASY), text).screenLayout)
        assertNull(restore(Settings(), text).screenLayout)
    }

    @Test
    fun whatThisBuildCannotUseLeavesTheChoiceAlone() {
        val current = Settings(screenLayout = ScreenLayout.EASY, easyTextSp = 32)
        assertEquals(current, PreferencesBackup.applyPreferences(current, BackupPreferences()))
        listOf("HUGE", "", "easy").forEach { name ->
            assertEquals("'$name'", current, PreferencesBackup.applyPreferences(current, BackupPreferences(screenLayout = name)))
        }
        listOf(0, 19, 4000).forEach { sp ->
            assertEquals("$sp", current, PreferencesBackup.applyPreferences(current, BackupPreferences(easyTextSp = sp)))
        }
    }
}

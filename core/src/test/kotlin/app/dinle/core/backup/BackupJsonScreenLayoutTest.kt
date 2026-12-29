package app.dinle.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0: the optional `preferences.screenLayout` and `preferences.easyTextSp` keys. */
class BackupJsonScreenLayoutTest {
    private val v181Prefs = BackupPreferences(
        readerTheme = "AUTO",
        appTheme = "PAPER",
        accentPalette = "TERRACOTTA",
        prosodyPreset = "CALM",
        defaultVoiceCastMode = "SINGLE_VOICE",
    )

    private fun encode(prefs: BackupPreferences): String = BackupCodec.encode(
        BackupEnvelope(
            appVersion = "1.9.0",
            exportedAt = "2026-12-29T09:00:00Z",
            exportedAtEpochMs = 1L,
            includesEpubs = false,
            data = BackupData(preferences = prefs),
        ),
    )

    private fun decode(text: String): BackupPreferences? {
        val result = BackupCodec.decode(text)
        assertTrue("expected Ok, got $result", result is BackupDecodeResult.Ok)
        return (result as BackupDecodeResult.Ok).envelope.data.preferences
    }

    @Test
    fun bothRoundTripWithEverythingBesideThem() {
        val prefs = v181Prefs.copy(colorSource = "COVER", screenLayout = "EASY", easyTextSp = 32)
        assertEquals(prefs, decode(encode(prefs)))
    }

    /** v1.8.1's own hash of its own payload, as in [BackupJsonColorSourceTest]. */
    @Test
    fun aFileWithoutTheKeysKeepsItsBytes() {
        val text = encode(v181Prefs)
        assertFalse(text.contains("screenLayout") || text.contains("easyTextSp"))
        assertNull(decode(text)?.screenLayout)
        assertNull(decode(text)?.easyTextSp)
        assertEquals(
            "73b0ca3b6bb531490b7846d56b48f25f08c4213d337f4ddfed2d7d91eba422a8",
            BackupCodec.payloadSha256(BackupData(preferences = v181Prefs)),
        )
    }
}

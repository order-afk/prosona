package app.dinle.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.9.0: the optional `preferences.colorSource` key, beside v1.6.1's `accentPalette`. */
class BackupJsonColorSourceTest {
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
            exportedAt = "2026-12-28T09:00:00Z",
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
    fun theSourceRoundTripsWithEverythingBesideIt() {
        val prefs = v181Prefs.copy(colorSource = "COVER")
        assertEquals(prefs, decode(encode(prefs)))
    }

    /** What v1.8.1 wrote hashes as it did: this is its payload, hashed by v1.8.1's own code. */
    @Test
    fun aFileWithoutTheKeyKeepsItsBytes() {
        val text = encode(v181Prefs)
        assertFalse(text.contains("colorSource"))
        assertNull(decode(text)?.colorSource)
        assertEquals(V181_SHA256, BackupCodec.payloadSha256(BackupData(preferences = v181Prefs)))
    }

    @Test
    fun aSourceThisBuildDoesNotKnowIsLeftForTheAppToJudge() {
        assertEquals("WALLPAPER", decode(encode(v181Prefs.copy(colorSource = "WALLPAPER")))?.colorSource)
    }

    private companion object {
        const val V181_SHA256 = "73b0ca3b6bb531490b7846d56b48f25f08c4213d337f4ddfed2d7d91eba422a8"
    }
}

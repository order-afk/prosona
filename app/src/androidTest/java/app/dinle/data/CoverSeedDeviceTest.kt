package app.dinle.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

/** The part of [CoverSeedStore] that JVM tests cannot run: a real JPEG, decoded and shrunk by the platform. */
@RunWith(AndroidJUnit4::class)
class CoverSeedDeviceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val id = BookId("0123456789abcdef")

    /** A white cover with a blue band over its lower third. */
    private fun writeCover(width: Int, height: Int) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            drawRect(0f, height * 2 / 3f, width.toFloat(), height.toFloat(), Paint().apply { color = 0xFF3D6799.toInt() })
        }
        coverFile(tmp.root, id).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bitmap.recycle()
    }

    private fun seed(): CoverSeed? = runBlocking { CoverSeedStore(tmp.root).seedFor(id) }

    @Test
    fun theColourOfACoverIsFoundWhateverItsShape() {
        for ((width, height) in listOf(267 to 400, 400 to 267, 400 to 30, 20 to 31)) {
            writeCover(width, height)
            // #3D6799 is oklch(0.506 0.093 253.8); JPEG and scaling may move it a little.
            val seed = checkNotNull(seed()) { "$width × $height did not decode" }
            assertEquals("$width × $height", 0.506, seed.lightness, 0.03)
            assertEquals("$width × $height", 0.093, seed.chroma, 0.015)
            assertEquals("$width × $height", 253.8, seed.hue, 5.0)
        }
    }

    @Test
    fun aBrokenCoverHasNoColour() {
        coverFile(tmp.root, id).writeText("not a JPEG")
        assertNull(seed())
    }
}

package app.dinle.data

import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** v1.9.0 spec §4.3: a cover's colour is read once, kept beside the cover and gone with it. */
class CoverSeedStoreTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val covers: File by lazy { tmp.newFolder("covers") }
    private val id = BookId("0123456789abcdef")
    private val cover: File get() = coverFile(covers, id)

    /** The covers that were decoded, in order. */
    private val decoded = ArrayList<String>()

    /** A "cover" here is a file whose text is its one colour; anything else does not decode, as a broken JPEG would not. */
    private fun store(whileDecoding: (File) -> Unit = {}) = CoverSeedStore(covers) { file ->
        decoded += file.name
        val text = file.readText()
        whileDecoding(file)
        text.trim().toLongOrNull(16)?.let { color -> IntArray(100) { color.toInt() } }
    }

    private val redHue = 29.23
    private val blueHue = 264.05

    private fun hueOf(seed: CoverSeed?): Double = checkNotNull(seed) { "no seed" }.hue

    private fun names(): List<String> = covers.list()!!.sorted()

    @Test
    fun `a cover is decoded once and its colour outlives the process`() = runTest {
        cover.writeText("FFFF0000")
        assertEquals(redHue, hueOf(store().seedFor(id)), 0.1)
        assertEquals(redHue, hueOf(store().seedFor(id)), 0.1)
        assertEquals(listOf(cover.name), decoded)
    }

    @Test
    fun `a book without a cover has no colour`() = runTest {
        assertNull(store().seedFor(id))
        assertEquals(emptyList<String>(), names())
    }

    @Test
    fun `a replaced cover is read again`() = runTest {
        cover.writeText("FFFF0000")
        store().seedFor(id)
        cover.writeText(" FF0000FF ")
        assertEquals(blueHue, hueOf(store().seedFor(id)), 0.1)
        assertEquals("and only once", blueHue, hueOf(store().seedFor(id)), 0.1)
        assertEquals(2, decoded.size)
    }

    @Test
    fun `a cover caught half written is read again when it is whole`() = runTest {
        cover.writeText("FF0000FF")
        // Another import finishes writing the file while it is being read.
        store(whileDecoding = { it.writeText("  FFFF0000") }).seedFor(id)
        assertEquals(redHue, hueOf(store().seedFor(id)), 0.1)
    }

    @Test
    fun `a cover that does not decode has no colour until it does`() = runTest {
        cover.writeText("not a picture")
        assertNull(store().seedFor(id))
        assertEquals(listOf(cover.name), names())
        cover.writeText("FFFF0000")
        assertEquals(redHue, hueOf(store().seedFor(id)), 0.1)
    }

    @Test
    fun `a colour that cannot be kept is still given`() = runTest {
        cover.writeText("FFFF0000")
        // A folder in the way of the file: the write fails as it does on a full disk.
        File(covers, "${id.value}.seed").mkdirs()
        assertEquals(redHue, hueOf(store().seedFor(id)), 0.1)
    }

    @Test
    fun `a book deleted while its cover is read leaves nothing behind`() = runTest {
        cover.writeText("FFFF0000")
        store(whileDecoding = { deleteCover(covers, id) }).seedFor(id)
        assertEquals(emptyList<String>(), names())
    }

    @Test
    fun `at app start every cover without a colour is read, and a colour without its cover goes`() = runTest {
        val other = BookId("fedcba9876543210")
        cover.writeText("FFFF0000")
        coverFile(covers, other).writeText("FF0000FF")
        store().seedFor(id)
        val gone = BookId("00000000deadbeef")
        coverFile(covers, gone).writeText("FFFF0000")
        store().seedFor(gone)
        assertTrue(coverFile(covers, gone).delete())
        decoded.clear()

        store().readAll()

        assertEquals("only the one that was missing", listOf(coverFile(covers, other).name), decoded)
        assertEquals(blueHue, hueOf(store().seedFor(other)), 0.1)
        assertEquals(emptyList<String>(), names().filter { it.startsWith(gone.value) })
    }

    @Test
    fun `a library without covers is no error`() = runTest {
        CoverSeedStore(File(tmp.root, "never made")) { error("nothing to read") }.readAll()
    }
}

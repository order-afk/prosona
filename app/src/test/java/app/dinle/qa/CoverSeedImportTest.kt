package app.dinle.qa

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.core.cover.CoverSeed
import app.dinle.importer.ImportResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** v1.9.0 spec §4.3 on the app's own importer and files: a new book's cover is read by itself, and goes with the book. */
@RunWith(AndroidJUnit4::class)
class CoverSeedImportTest {
    private val app: DinleApp get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() = QaDevice.reset()

    @Test
    fun aNewBooksCoverIsReadAndGoesWithTheBook() = runBlocking {
        val covers = File(app.filesDir, "covers")
        // A full page: one line of text would be taken for a scan.
        val lines = List(20) { Fixtures.Line("Line ${it + 1} of a page of black letters on white paper.", 72f, 720f - 20 * it) }
        val pdf = Fixtures.pdf("Plain", lines)
        val id = (app.container.epubImporter.importFrom("plain.pdf") { pdf.inputStream() } as ImportResult.Imported).id
        withTimeout(10_000) { while (covers.list().orEmpty().size < 2) delay(20) }
        assertEquals("black on white has no colour", CoverSeed.GREY, app.container.coverSeedStore.seedFor(id))

        app.container.epubImporter.delete(id)
        assertEquals(emptyList<String>(), covers.list()!!.toList())
    }
}

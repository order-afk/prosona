package app.dinle.data

import android.graphics.BitmapFactory
import android.util.Log
import androidx.core.graphics.scale
import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** The thumbnail of book [id], whether or not it has one. */
internal fun coverFile(coversDir: File, id: BookId): File = File(coversDir, id.value + COVER_SUFFIX)

/** The cover first: [CoverSeedStore] looks for it after writing a seed, so none outlives a cover deleted meanwhile. */
internal fun deleteCover(coversDir: File, id: BookId) {
    coverFile(coversDir, id).delete()
    seedFile(coversDir, id).delete()
}

private fun seedFile(coversDir: File, id: BookId): File = File(coversDir, id.value + SEED_SUFFIX)

private const val COVER_SUFFIX = ".jpg"
private const val SEED_SUFFIX = ".seed"

/**
 * v1.9.0 spec §4.3: the colour each cover gives the screen. Decoding a cover takes far longer than reading a line of
 * text, so the seed is worked out once and kept in a small file beside the cover. It is derived data: not in Room and
 * not in backups, and read again when the cover or the rule has changed ([CoverSeed.decode]).
 */
class CoverSeedStore(
    private val coversDir: File,
    /** A cover's pixels at the size the rule wants, or null when it does not decode. Replaced in JVM tests. */
    private val readPixels: (File) -> IntArray? = ::sampleCover,
) {
    /** One cover at a time: a screen that asks while [readAll] runs waits for one cover, not for the library. */
    private val lock = Mutex()

    /** The colour of book [id]'s cover; null when it has no cover, or one that does not decode. */
    suspend fun seedFor(id: BookId): CoverSeed? = withContext(Dispatchers.IO) { lock.withLock { stored(id) ?: read(id) } }

    /** Reads every cover that has no seed by today's rule, and drops the seeds whose cover is gone. */
    suspend fun readAll(): Unit = withContext(Dispatchers.IO) {
        val names = coversDir.list().orEmpty()
        for (name in names.filter { it.endsWith(COVER_SUFFIX) }) {
            val _ = seedFor(BookId(name.removeSuffix(COVER_SUFFIX)))
        }
        for (name in names.filter { it.endsWith(SEED_SUFFIX) }) {
            val id = BookId(name.removeSuffix(SEED_SUFFIX))
            lock.withLock { if (!coverFile(coversDir, id).isFile) seedFile(coversDir, id).delete() }
        }
    }

    private fun stored(id: BookId): CoverSeed? = try {
        seedFile(coversDir, id).takeIf { it.isFile }?.let { CoverSeed.decode(it.readText(), coverFile(coversDir, id).length()) }
    } catch (e: IOException) {
        null
    }

    private fun read(id: BookId): CoverSeed? {
        val cover = coverFile(coversDir, id)
        // Before decoding: if an import is still writing the cover, the size no longer fits and it is read again.
        val coverBytes = cover.length()
        val seed = cover.takeIf { it.isFile }?.let(readPixels)?.let(CoverSeed::of) ?: return null
        val file = seedFile(coversDir, id)
        try {
            file.writeText(seed.encode(coverBytes))
            if (!cover.isFile) file.delete()
        } catch (e: IOException) {
            Log.w(TAG, "cover colour not kept; it is read again next time", e)
        }
        return seed
    }

    private companion object {
        const val TAG = "CoverSeedStore"
    }
}

/** [cover] at 48 × 72, whatever its shape. Decoded near that size first, so a book-shaped one is at most halved after. */
internal fun sampleCover(cover: File): IntArray? {
    val width = CoverSeed.SAMPLE_WIDTH
    val height = CoverSeed.SAMPLE_HEIGHT
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(cover.path, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= width && bounds.outHeight / (sample * 2) >= height) sample *= 2
    val decoded = BitmapFactory.decodeFile(cover.path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
    val small = decoded.scale(width, height)
    val pixels = IntArray(width * height)
    small.getPixels(pixels, 0, width, 0, 0, width, height)
    if (small !== decoded) small.recycle()
    decoded.recycle()
    return pixels
}

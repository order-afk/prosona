package app.dinle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** What a right-to-left layout needs from the sources and no JVM test can draw: checked by reading them. */
class RtlAuditTest {
    // Gradle runs unit tests from the module folder, the IDE sometimes from the project root.
    private val main: File = listOf(File("src/main"), File("app/src/main")).first(File::isDirectory)
    private val ui: List<File> = File(main, "java/app/dinle/ui").walk().filter { it.extension == "kt" }.toList()

    private fun source(name: String): String = ui.single { it.name == name }.readText()

    private fun mirrored(icon: String): Boolean =
        "android:autoMirrored=\"true\"" in File(main, "res/drawable/$icon.xml").readText()

    @Test fun theManifestSupportsRightToLeft() {
        assertTrue("android:supportsRtl=\"true\"" in File(main, "AndroidManifest.xml").readText())
    }

    @Test fun iconsThatPointAlongTheTextMirror() {
        listOf("ic_arrow_back", "ic_chevron_left", "ic_chevron_right", "ic_open_in_new", "ic_toc", "ic_volume_up", "ic_file")
            .forEach { assertTrue(it, mirrored(it)) }
    }

    /** The transport stays left to right (MediaDirection), so its icons must too, or they would point at each other. */
    @Test fun mediaIconsNeverMirror() {
        listOf("ic_play", "ic_pause", "ic_skip_previous", "ic_skip_next").forEach { assertTrue(it, !mirrored(it)) }
    }

    @Test fun theTransportAndBothAudioBarsAreInMediaDirection() {
        fun body(file: String, function: String): String =
            source(file).substringAfter(Regex("""fun (\w+\.)?$function\(""").find(source(file))!!.value).substringBefore("\n}\n")
        assertTrue("MediaDirection { ThinBar(" in body("ListenBar.kt", "ListenBar"))
        assertTrue("MediaDirection { ThinBar(" in body("ReaderListenStage.kt", "StageProgress"))
        assertTrue(body("ListenBar.kt", "Controls").substringBefore("SkipButton(").contains("MediaDirection {"))
        // The dock and the Listen stage share that one transport; nobody else in Full view draws a skip button.
        assertTrue("Controls(" in body("ReaderListenStage.kt", "StageControls"))
        // Easy view's large buttons are a second one: Sync's three, Listen's two and the chapter's bar over both.
        assertEquals(setOf("ListenBar.kt", "EasyReader.kt"), ui.filter { "ic_skip_" in it.readText() }.map { it.name }.toSet())
        assertTrue("MediaDirection { ThinBar(" in body("EasyReader.kt", "EasyProgress"))
        assertTrue(body("EasyReader.kt", "TextControls").substringBefore("EasySkip(").substringAfter("BookDirection(").contains("MediaDirection {"))
        assertTrue(body("EasyListen.kt", "EasyListen").substringBefore("EasySkip(").contains("MediaDirection {"))
    }

    /** Absolute sides are allowed only where they are the point; everything else says start and end. */
    @Test fun noScreenIsLaidOutByLeftAndRight() {
        val absolute = Regex(
            """absolutePadding|Arrangement\.Absolute|AbsoluteAlignment|AbsoluteRoundedCorner|TextAlign\.(Left|Right)|absoluteOffset\(|padding\((left|right)\s*=""",
        )
        val allowed = setOf("LayoutDirections.kt")
        assertEquals(emptyList<String>(), ui.filter { it.name !in allowed && absolute.containsMatchIn(it.readText()) }.map { it.name })
    }

    /** A bar drawn to a share of its width starts at x = 0, the wrong end in a right-to-left layout: progressSpan. */
    @Test fun drawnProgressGoesThroughProgressSpan() {
        val fromTheLeft = Regex("""size\s*=\s*Size\(size\.width \*""")
        assertEquals(emptyList<String>(), ui.filter { fromTheLeft.containsMatchIn(it.readText()) }.map { it.name })
    }

    /** "9 / 40" has no letter to go by: in the book's direction an English reader would see "40 / 9". */
    @Test fun thePageCounterKeepsTheUisOrder() {
        val row = source("CompactPageRow.kt").substringAfter("internal fun CompactPageRow(").substringBefore("\n}\n")
        assertEquals(2, Regex("""Counter\(content""").findAll(row).count())
        assertEquals(2, Regex("""UiDirection \{ \w+Counter\(content""").findAll(row).count())
    }

    /** A figure is left to right, so in a slot wider than itself it would sit at the wrong end of an RTL row. */
    @Test fun figuresAreNeverStretched() {
        val texts = ui.flatMap { file -> file.readLines().filter { "Text(" in it && ("forFigures()" in it || "style = small" in it) } }
        assertTrue(texts.isNotEmpty())
        assertEquals(emptyList<String>(), texts.filter { "weight(" in it || "fillMaxWidth" in it })
    }
}

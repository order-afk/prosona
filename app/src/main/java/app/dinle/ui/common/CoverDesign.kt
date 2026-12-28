package app.dinle.ui.common

import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookLanguage
import java.text.BreakIterator
import java.text.Normalizer

/**
 * v1.9.0 spec §4.3: the eight colours of generated covers, the same in every theme (covers are objects, not chrome). They
 * go through the rule for real covers, so such a book colours the screen as any other does.
 */
val COVER_SEEDS: List<CoverSeed> = listOf(
    CoverSeed(lightness = 0.55, chroma = 0.19, hue = 28.0), // red
    CoverSeed(lightness = 0.48, chroma = 0.17, hue = 264.0), // blue
    CoverSeed(lightness = 0.46, chroma = 0.12, hue = 150.0), // green
    CoverSeed(lightness = 0.82, chroma = 0.16, hue = 84.0), // yellow
    CoverSeed(lightness = 0.48, chroma = 0.16, hue = 300.0), // violet
    CoverSeed(lightness = 0.52, chroma = 0.09, hue = 205.0), // teal
    CoverSeed(lightness = 0.74, chroma = 0.16, hue = 50.0), // orange
    CoverSeed(lightness = 0.76, chroma = 0.13, hue = 355.0), // pink
)

/** Stable across releases: the same title and author always get the same place in [COVER_SEEDS]. */
fun coverClothIndex(title: String, author: String): Int {
    // NFC first, so a decomposed "ü" from one EPUB matches a precomposed one; lowercase() is locale-invariant.
    val key = Normalizer.normalize(title.trim() + "\u001F" + author.trim(), Normalizer.Form.NFC).lowercase()
    return Math.floorMod(key.hashCode(), COVER_SEEDS.size)
}

fun generatedCoverSeed(title: String, author: String): CoverSeed = COVER_SEEDS[coverClothIndex(title, author)]

/**
 * The first letter or figure of [title], a capital where the script has them ("ince Memed" is İ in Turkish), with the
 * marks that belong to it. Null when there is none.
 */
fun coverInitial(title: String, language: BookLanguage): String? {
    val start = title.indices.firstOrNull { title[it].isLetterOrDigit() } ?: return null
    val end = BreakIterator.getCharacterInstance(language.locale).apply { setText(title) }.following(start)
    return title.substring(start, end).uppercase(language.locale)
}

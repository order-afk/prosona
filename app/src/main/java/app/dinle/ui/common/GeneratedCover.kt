package app.dinle.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dinle.core.model.BookLanguage
import app.dinle.ui.theme.CoverShape
import app.dinle.ui.theme.Palette
import app.dinle.ui.theme.bookColorsFor
import app.dinle.ui.theme.interfaceFont
import java.text.Normalizer

/** A cover narrower than this is the letter alone: a title on it would be too small to read. */
private val TITLE_FROM: Dp = 72.dp

/** The author needs more room still. */
private val AUTHOR_FROM: Dp = 104.dp

/** The smallest type on a cover. */
private val MIN_TEXT: Dp = 10.dp

private val INK = Color(0xFF14171F)

/**
 * v1.9.0 spec §4.3: a cover for a book that has none. Its first letter, too big for the page, in one of eight colours
 * that the title and author choose ([generatedCoverSeed]). A picture, so it is the same in every theme and does not grow
 * with the font size; decorative, so the card around it carries the text.
 */
@Composable
fun GeneratedCover(title: String, author: String, language: BookLanguage, modifier: Modifier = Modifier) {
    val colors = remember(title, author) { bookColorsFor(generatedCoverSeed(title, author), Palette.LIGHT) }
    val initial = remember(title, language) { coverInitial(title, language) }
    val measurer = rememberTextMeasurer()
    // It is the book's own cover: letter and title stand on the edge the book is read from.
    BookDirection(language.isRtl) {
        BoxWithConstraints(modifier.clip(CoverShape).background(colors.tint)) {
            val width = maxWidth
            val density = LocalDensity.current
            // Sizes are shares of the cover's width: dividing by the font scale keeps the picture a picture.
            fun size(share: Float, min: Dp = 0.dp) = with(density) { (width * share).coerceAtLeast(min).toSp() }
            val base = TextStyle(fontFamily = interfaceFont(language.tag), color = INK, localeList = LocaleList(language.tag))
            val letter = remember(initial, width, density, colors) {
                initial?.let {
                    val style = base.copy(color = colors.flood, fontWeight = FontWeight.ExtraBold, fontSize = size(it.share()))
                    measurer.measure(it, style, softWrap = false, maxLines = 1, constraints = Constraints())
                }
            }
            val height = maxHeight
            Box(
                Modifier.matchParentSize().drawBehind {
                    if (letter == null) return@drawBehind
                    val inset = this.size.width * 0.03f
                    val x = if (language.isRtl) this.size.width - letter.size.width - inset else inset
                    // The foot of the letter falls just off the page.
                    drawText(letter, topLeft = Offset(x, this.size.height * 1.03f - letter.firstBaseline))
                },
            ) {
                if (width >= TITLE_FROM) {
                    Column(Modifier.padding(horizontal = width * 0.08f).padding(top = width * 0.08f)) {
                        BasicText(
                            title,
                            style = base.copy(fontWeight = FontWeight.ExtraBold, lineBreak = LineBreak.Heading, hyphens = Hyphens.Auto),
                            overflow = TextOverflow.Ellipsis,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = size(0.085f, MIN_TEXT),
                                maxFontSize = size(0.175f, MIN_TEXT),
                                stepSize = size(0.01f),
                            ),
                            // Above the letter, which begins at about two fifths of the page.
                            modifier = Modifier.fillMaxWidth().heightIn(max = height * 0.27f),
                        )
                        if (width >= AUTHOR_FROM && author.isNotBlank()) {
                            BasicText(
                                author,
                                style = base.copy(fontWeight = FontWeight.Medium, fontSize = size(0.07f, MIN_TEXT)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The letter's type size as a share of the cover's width: smaller for one that carries a mark on top (İ, É). */
private fun String.share(): Float = if (Normalizer.normalize(this, Normalizer.Form.NFD).length > 1) 1.05f else 1.32f

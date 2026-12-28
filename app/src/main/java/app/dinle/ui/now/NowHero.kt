package app.dinle.ui.now

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.core.tts.PlaybackStatus
import app.dinle.playback.PlaybackEngine
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.FLOOD_BUTTON_GAP_DP
import app.dinle.ui.common.FLOOD_BUTTON_ICON_DP
import app.dinle.ui.common.FLOOD_BUTTON_SIDE_DP
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.FloodArea
import app.dinle.ui.common.FloodButton
import app.dinle.ui.common.forBookText
import app.dinle.ui.common.minutesText
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.common.screenMargin
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.theme.CoverShape
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.TABULAR_NUMS

private val COVER_WIDTH = 170.dp

/** From here on the words stand beside the cover, as on a phone held sideways. */
private val WIDE = 600.dp
private val WIDE_COVER_WIDTH = 132.dp
private const val LISTEN_SHARE = 0.6f

/**
 * v1.9.0 spec §5: the book to pick up, in its own colour: the one in the player, else the one read last. The cover and
 * the title open it as it is; the two buttons say how. While it plays the first one pauses it.
 */
@Composable
fun NowHero(item: HeroItem, onOpen: () -> Unit, onListen: () -> Unit, onRead: () -> Unit, onPause: () -> Unit, onResume: () -> Unit) {
    val margin = screenMargin()
    val large = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val open = Modifier.clickable(onClickLabel = stringResource(R.string.action_open_book), role = Role.Button, onClick = onOpen)
    val buttons = @Composable { place: Modifier -> HeroButtons(item.playerStatus, onListen, onRead, onPause, onResume, place) }
    FloodArea {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= WIDE) {
                // A phone on its side is not tall enough for a column: the buttons would be below the fold.
                Row(
                    Modifier.fillMaxWidth().padding(start = margin, end = margin, top = 4.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroCover(item, open.width(WIDE_COVER_WIDTH))
                    Column(Modifier.weight(1f)) {
                        Column(open.fillMaxWidth()) {
                            HeroTitle(item, MaterialTheme.typography.headlineMedium, lines = 2)
                            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Percent(item, MaterialTheme.typography.headlineMedium)
                                Column(Modifier.weight(1f)) { TimeLeft(item) }
                            }
                        }
                        buttons(Modifier.padding(top = 14.dp))
                    }
                }
            } else {
                Column {
                    Column(open.fillMaxWidth().padding(start = margin, end = margin, top = 8.dp, bottom = 16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Bottom) {
                            HeroCover(item, Modifier.width(min(COVER_WIDTH, (this@BoxWithConstraints.maxWidth - margin * 2) / 2)))
                            Column(Modifier.weight(1f)) {
                                Percent(item, MaterialTheme.typography.headlineMedium.copy(fontSize = 54.sp, lineHeight = 58.sp))
                                // Beside the cover at 200% a word such as "Poglavlje" would not fit: below, it has the whole width.
                                if (!large) TimeLeft(item)
                            }
                        }
                        HeroTitle(
                            item,
                            if (large) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp, lineHeight = 38.sp),
                            lines = 3,
                            Modifier.padding(top = 16.dp),
                        )
                        if (large) TimeLeft(item)
                    }
                    buttons(Modifier.padding(start = margin, end = margin, bottom = 24.dp))
                }
            }
        }
    }
}

@Composable
private fun HeroCover(item: HeroItem, modifier: Modifier) {
    BookCover(item.book, modifier.shadow(8.dp, CoverShape).aspectRatio(2f / 3f), edge = Color.Transparent)
}

@Composable
private fun Percent(item: HeroItem, style: TextStyle) {
    FittedText(stringResource(R.string.percent_value, item.percent), style.copy(fontFeatureSettings = TABULAR_NUMS))
}

/** The title and, quieter, the chapter. */
@Composable
private fun HeroTitle(item: HeroItem, style: TextStyle, lines: Int, modifier: Modifier = Modifier) {
    val chapter = item.book.chapters.getOrNull(item.chapterIndex)?.title.orEmpty()
        .ifBlank { stringResource(R.string.chapter_number, item.chapterIndex + 1) }
    Column(modifier) {
        Text(item.book.title, style = style.forBookText(), maxLines = lines, overflow = TextOverflow.Ellipsis)
        Text(
            chapter,
            style = MaterialTheme.typography.bodyLarge.forBookText(),
            color = LocalBookColors.current.onFloodSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TimeLeft(item: HeroItem) {
    val style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = TABULAR_NUMS)
    item.remaining?.chapterMinutes?.let { Text(stringResource(R.string.now_left_chapter, minutesText(it)), style = style) }
    item.remaining?.bookMinutes?.let {
        Text(stringResource(R.string.now_left_book, minutesText(it)), style = style, color = LocalBookColors.current.onFloodSecondary)
    }
}

/** Side by side while both names fit on one line, otherwise one above the other. */
@Composable
private fun HeroButtons(
    status: PlaybackStatus?,
    onListen: () -> Unit,
    onRead: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (label, icon, press) = when {
        status in PlaybackEngine.ACTIVE -> Triple(R.string.cd_pause, R.drawable.ic_pause, onPause)
        status == PlaybackStatus.PAUSED -> Triple(R.string.cd_resume, R.drawable.ic_play, onResume)
        else -> Triple(R.string.action_listen, R.drawable.ic_play, onListen)
    }
    val first = stringResource(label)
    val second = stringResource(R.string.action_read)
    val style: TextStyle = MaterialTheme.typography.titleLarge
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val sides = with(density) { (2 * FLOOD_BUTTON_SIDE_DP).dp.toPx() }
        val picture = with(density) { (FLOOD_BUTTON_ICON_DP + FLOOD_BUTTON_GAP_DP).dp.toPx() }
        val row = constraints.maxWidth - with(density) { 12.dp.toPx() }
        fun wide(text: String) = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width
        val beside = wide(first) + picture + sides <= row * LISTEN_SHARE && wide(second) + sides <= row * (1 - LISTEN_SHARE)
        val fitted = rememberFittedStyle(listOf(first, second), style, (constraints.maxWidth - sides - picture).toInt())
        if (beside) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FloodButton(first, filled = true, press, Modifier.weight(LISTEN_SHARE), icon)
                FloodButton(second, filled = false, onRead, Modifier.weight(1 - LISTEN_SHARE))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FloodButton(first, filled = true, press, Modifier.fillMaxWidth(), icon, style = fitted)
                FloodButton(second, filled = false, onRead, Modifier.fillMaxWidth(), style = fitted)
            }
        }
    }
}

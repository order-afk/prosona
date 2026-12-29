package app.dinle.ui.easy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.playback.PlaybackEngine
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.forBookText
import app.dinle.ui.common.minutesText
import app.dinle.ui.now.HeroItem
import app.dinle.ui.reader.LARGE_FONT_SCALE

/**
 * Easy view's Now (v1.9.0 spec §6): the book in hand, Listen on most of the screen and Read below it. While the book is
 * heard the large area pauses it. [onOpen] is a tap on the book itself: it opens as it is.
 */
@Composable
internal fun EasyNow(
    hero: HeroItem,
    /** Without a voice the large area gets one: a Listen that cannot speak would be a dead end. */
    hasVoices: Boolean,
    onOpen: () -> Unit,
    onListen: () -> Unit,
    onRead: () -> Unit,
    onPause: () -> Unit,
    onGetVoices: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tall = easyTall()
    val info = @Composable { place: Modifier ->
        EasyBookInfo(
            hero.book,
            hero.remaining?.chapterMinutes?.let { stringResource(R.string.now_left_chapter, minutesText(it)) },
            coverHeight = if (easyRoomy()) 168.dp else 114.dp,
            place.clickable(onClickLabel = stringResource(R.string.action_open_book), role = Role.Button, onClick = onOpen),
        )
    }
    val main = @Composable { place: Modifier ->
        val (word, icon, press) = when {
            !hasVoices -> Triple(R.string.action_get_voices, R.drawable.ic_volume_up, onGetVoices)
            hero.playerStatus in PlaybackEngine.ACTIVE -> Triple(R.string.cd_pause, R.drawable.ic_pause, onPause)
            else -> Triple(R.string.action_listen, R.drawable.ic_play, onListen)
        }
        EasyArea(stringResource(word), icon, press, place, EasyTone.MAIN, iconSize = 132, style = if (tall) easyStyle(48, 58) else easyStyle(36, 43))
    }
    val read = @Composable { place: Modifier ->
        EasyArea(stringResource(R.string.action_read), R.drawable.ic_book_open, onRead, place, iconSize = 56, style = if (tall) easyStyle(32, 38) else easyStyle(26, 31))
    }
    if (easyWide()) {
        Row(modifier.fillMaxSize()) {
            info(Modifier.weight(1f).fillMaxHeight())
            main(Modifier.weight(1.2f).fillMaxHeight())
            read(Modifier.weight(0.8f).fillMaxHeight())
        }
    } else {
        EasyFill(
            least = 120.dp,
            modifier,
            above = { info(Modifier.fillMaxWidth()) },
            below = { read(Modifier.fillMaxWidth().height(if (easyRoomy()) 142.dp else 104.dp)) },
        ) { main(Modifier.fillMaxSize()) }
    }
}

/** The book's cover, title and one line about it, on the pale ground. The cover goes first where there is no room for it. */
@Composable
internal fun EasyBookInfo(
    book: Book,
    line: String?,
    coverHeight: Dp,
    modifier: Modifier = Modifier,
    /** The line is a message: it has the whole width, and the title one line. */
    alert: Boolean = false,
) {
    val large = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val roomy = easyTall() && !large
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.background(EasyTone.PALE.ground()).padding(start = EASY_MARGIN, end = EASY_MARGIN, top = 4.dp, bottom = if (roomy) 20.dp else 14.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!alert && easyTall() && !easyWide() && (easyRoomy() || !large)) BookCover(book, Modifier.size(coverHeight * 2 / 3, coverHeight))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                book.title,
                (if (roomy) easyStyle(34, 38) else easyStyle(24, 28)).copy(color = colors.onSurface).forBookText(),
                maxLines = if (alert) 1 else if (roomy) 3 else 2,
            )
            if (line != null) {
                WholeWordText(line, (if (roomy) easyStyle(20, 27, FontWeight.Medium) else easyStyle(17, 23, FontWeight.Medium)).copy(color = colors.onSurface), maxLines = LINE_MOST, whole = true)
            }
        }
    }
}

/** No books yet, on Now and in the Library: one sentence, and one thing to press. */
@Composable
internal fun EasyEmpty(importing: Boolean, onImport: () -> Unit, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    val tall = easyTall()
    val said = Modifier.fillMaxWidth().background(EasyTone.PALE.ground()).padding(horizontal = EASY_MARGIN)
    EasyFill(
        least = 120.dp,
        modifier,
        above = {
            WholeWordText(
                stringResource(R.string.easy_empty_title),
                (if (tall) easyStyle(30, 37) else easyStyle(24, 30)).copy(color = ink),
                said.padding(top = 8.dp, bottom = if (tall) 24.dp else 14.dp),
            )
        },
        below = {
            WholeWordText(
                stringResource(R.string.library_empty_body),
                (if (tall) easyStyle(20, 28, FontWeight.Medium) else easyStyle(17, 23, FontWeight.Medium)).copy(color = ink),
                said.padding(vertical = if (tall) 22.dp else 12.dp),
            )
        },
    ) {
        EasyArea(
            stringResource(R.string.library_add_book), R.drawable.ic_add, { if (!importing) onImport() }, Modifier.fillMaxSize(), EasyTone.MAIN,
            iconSize = 108, style = if (tall) easyStyle(44, 53) else easyStyle(32, 38),
            busy = if (importing) stringResource(R.string.library_adding) else null,
        )
    }
}

package app.dinle.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.TABULAR_NUMS

/**
 * The book in the player while a session exists. [playing]: PREPARING, PLAYING or BUFFERING (else PAUSED).
 * [chapterMinutes]: left in the chapter, null when unknown.
 */
data class MiniPlayerItem(val book: Book, val playing: Boolean, val chapterMinutes: Int? = null)

/**
 * v1.1 T2: one row above the tabs on Library and Journal, since v1.9.0 in the book's colour. Tapping the row opens the
 * reader; the button pauses or resumes. It grows with the font scale instead of clipping.
 */
@Composable
fun MiniPlayerBar(item: MiniPlayerItem, onOpen: () -> Unit, onPlayPause: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.cd_mini_player, item.book.title)
    val state = stringResource(if (item.playing) R.string.state_playing else R.string.library_paused)
    val margin = screenMargin()
    FloodArea(modifier) {
        Row(
            Modifier
                .clickable(onClickLabel = stringResource(R.string.action_open_book), role = Role.Button, onClick = onOpen)
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    stateDescription = state
                }
                .heightIn(min = 68.dp)
                // The play button's picture ends on the margin; its touch area reaches past it.
                .padding(start = margin, end = margin - 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(item.book, Modifier.size(width = 36.dp, height = 54.dp), edge = Color.Transparent)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    item.book.title,
                    style = MaterialTheme.typography.titleMedium.forBookText(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.chapterMinutes?.let { stringResource(R.string.now_left_chapter, minutesText(it)) } ?: state,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TABULAR_NUMS),
                    color = LocalBookColors.current.onFloodSecondary,
                )
            }
            IconButton(onClick = onPlayPause, modifier = Modifier.size(56.dp)) {
                Icon(
                    painterResource(if (item.playing) R.drawable.ic_pause else R.drawable.ic_play),
                    contentDescription = stringResource(if (item.playing) R.string.cd_pause else R.string.cd_resume),
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

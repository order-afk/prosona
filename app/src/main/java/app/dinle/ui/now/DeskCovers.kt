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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import app.dinle.R
import app.dinle.core.model.BookId
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.screenMargin
import app.dinle.ui.theme.TABULAR_NUMS

private val GAP = 16.dp
private val WIDEST = 128.dp

/** What is next on the desk: covers side by side, each with how far along it is. The titles are on the covers. */
@Composable
fun DeskCovers(items: List<DeskItem>, onOpen: (BookId) -> Unit) {
    val margin = screenMargin()
    Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {
        Text(
            stringResource(R.string.now_on_desk),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 10.dp).semantics { heading() },
        )
        BoxWithConstraints {
            val width = min((maxWidth - GAP * (NowViewModel.DESK_SIZE - 1)) / NowViewModel.DESK_SIZE, WIDEST)
            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                items.forEach { DeskCover(it, Modifier.width(width), onOpen = { onOpen(it.book.id) }) }
            }
        }
    }
}

@Composable
private fun DeskCover(item: DeskItem, modifier: Modifier, onOpen: () -> Unit) {
    val book = item.book
    val author = book.author.orEmpty().trim()
    val phrase = if (item.started) stringResource(R.string.library_read_percent, item.percent) else stringResource(R.string.library_new)
    val description = if (author.isNotEmpty()) {
        stringResource(R.string.cd_book_with_author, book.title, author, phrase)
    } else {
        stringResource(R.string.cd_book, book.title, phrase)
    }
    Column(
        modifier
            .clickable(onClickLabel = stringResource(R.string.action_open_book), role = Role.Button, onClick = onOpen)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        BookCover(book, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        FittedText(
            if (item.started) stringResource(R.string.percent_value, item.percent) else stringResource(R.string.library_new),
            MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = TABULAR_NUMS,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            Modifier.padding(top = 6.dp),
        )
    }
}

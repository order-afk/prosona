package app.dinle.ui.library

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.data.repository.Shelf
import app.dinle.domain.library.ShelfQuery
import app.dinle.domain.library.StatusFilter
import app.dinle.ui.common.screenMargin

private val STATUS_TABS = listOf(
    StatusFilter.READING to R.string.status_reading,
    StatusFilter.UNREAD to R.string.status_unread,
    StatusFilter.FINISHED to R.string.status_finished,
)

/** A tab's own side padding: the first word stands on the screen's margin, the touch area reaches past it. */
private val SIDE = 10.dp
private val UNDERLINE = 3.dp

/**
 * The statuses (single choice), then one tab per custom shelf (one at a time), then the ways to make and manage shelves.
 * "All" clears both, so it is the one way back to the whole library. The row scrolls; its line is the grid's upper edge.
 */
@Composable
fun FilterTabs(
    query: ShelfQuery,
    shelves: List<Shelf>,
    onAll: () -> Unit,
    onStatus: (StatusFilter) -> Unit,
    onShelf: (Long) -> Unit,
    onNewShelf: () -> Unit,
    onManageShelves: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = screenMargin() - SIDE),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "all") {
                FilterTab(stringResource(R.string.filter_all), query.status == StatusFilter.ALL && query.shelfId == null, onAll)
            }
            items(STATUS_TABS, key = { "status-${it.first.name}" }) { (status, label) ->
                FilterTab(stringResource(label), query.status == status, onClick = { onStatus(status) })
            }
            items(shelves, key = { "shelf-${it.id}" }) { shelf ->
                FilterTab(shelf.name, query.shelfId == shelf.id, onClick = { onShelf(shelf.id) })
            }
            item(key = "new-shelf") { ShelfAction(stringResource(R.string.library_new_shelf), R.drawable.ic_add, onNewShelf) }
            if (shelves.isNotEmpty()) {
                item(key = "manage-shelves") { ShelfAction(stringResource(R.string.library_manage_shelves), R.drawable.ic_edit, onManageShelves) }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun FilterTab(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .drawBehind {
                val line = UNDERLINE.toPx()
                if (selected) drawRect(colors.primary, Offset(0f, size.height - line), Size(size.width, line))
            }
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .padding(horizontal = SIDE, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        TabLabel(text, if (selected) FontWeight.ExtraBold else FontWeight.Medium, if (selected) colors.onSurface else colors.onSurfaceVariant)
    }
}

/** Not a filter: it opens a sheet, so it looks like a link beside the tabs. */
@Composable
private fun ShelfAction(text: String, @DrawableRes icon: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = SIDE, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
        TabLabel(text, FontWeight.SemiBold, colors.primary)
    }
}

/** Shelf names are user data of any length: cap the tab and ellipsize. */
@Composable
private fun TabLabel(text: String, weight: FontWeight, color: Color) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = weight),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 240.dp),
    )
}

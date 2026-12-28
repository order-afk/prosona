package app.dinle.ui.library

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.data.LibraryViewMode
import app.dinle.ui.common.TabTopBar
import app.dinle.ui.common.tabTopBarColors
import app.dinle.ui.common.tabTopBarPadding

/**
 * The Library's top bar, one row like Now's and Journal's. Idle: search, the Covers/Spines toggle, a new book and Settings.
 * Searching: the title is the search field and has the row to itself.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryTopBar(
    searching: Boolean,
    searchText: String,
    viewMode: LibraryViewMode,
    importing: Boolean,
    /** Without a book there is nothing to look for, or to look at in another way. */
    hasBooks: Boolean,
    onOpenSearch: () -> Unit,
    onSearchText: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onToggleView: () -> Unit,
    onAdd: () -> Unit,
    onSettings: () -> Unit,
) {
    if (searching) {
        TopAppBar(
            title = { SearchField(searchText, onSearchText) },
            navigationIcon = {
                IconButton(onClick = onCloseSearch) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.cd_search_close))
                }
            },
            colors = tabTopBarColors(flood = false),
            contentPadding = tabTopBarPadding(),
        )
    } else {
        TabTopBar(stringResource(R.string.library_title), onSettings, flood = false) {
            if (hasBooks) {
                IconButton(onClick = onOpenSearch) {
                    Icon(painterResource(R.drawable.ic_search), contentDescription = stringResource(R.string.library_search))
                }
                val spines = viewMode == LibraryViewMode.SPINES
                IconButton(onClick = onToggleView) {
                    Icon(
                        painterResource(if (spines) R.drawable.ic_view_covers else R.drawable.ic_view_spines),
                        contentDescription = stringResource(if (spines) R.string.library_show_covers else R.string.library_show_spines),
                    )
                }
            }
            IconButton(onClick = onAdd, enabled = !importing) {
                if (importing) {
                    val busy = stringResource(R.string.library_adding)
                    CircularProgressIndicator(Modifier.size(20.dp).semantics { contentDescription = busy }, strokeWidth = 2.dp)
                } else {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.library_add_book))
                }
            }
        }
    }
}

@Composable
private fun SearchField(text: String, onText: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    TextField(
        value = text,
        onValueChange = onText,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.library_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingIcon = if (text.isNotEmpty()) {
            {
                IconButton(onClick = { onText("") }) {
                    Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.cd_search_clear))
                }
            }
        } else {
            null
        },
        // Results update as you type; the search key only hides the keyboard.
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
    )
    // Opening search puts the cursor in the field straight away.
    LaunchedEffect(Unit) { focus.requestFocus() }
}

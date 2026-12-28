package app.dinle.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.theme.ButtonShape

/** No books at all: an invitation to import the first one. */
@Composable
fun EmptyShelf(importing: Boolean, onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 40.dp)) {
        WholeWordText(stringResource(R.string.library_empty_title), MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.library_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        Button(
            onClick = onAdd,
            enabled = !importing,
            shape = ButtonShape,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp).heightIn(min = 56.dp),
        ) {
            if (importing) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(if (importing) R.string.library_adding else R.string.library_add_book),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/** Books exist, but the search and the tabs leave none. */
@Composable
fun NoResults(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = 40.dp)) {
        WholeWordText(stringResource(R.string.library_no_results), MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.library_no_results_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

package app.dinle.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.ui.theme.ButtonShape

/** Reading works without voices; on Now and in the Library this points the way to listening (the Voices screen). */
@Composable
fun NoVoicesStrip(onGetVoices: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().background(colors.secondaryContainer).padding(horizontal = screenMargin(), vertical = 16.dp)) {
        Text(stringResource(R.string.library_no_voices_title), style = MaterialTheme.typography.titleMedium, color = colors.onSecondaryContainer)
        Text(
            stringResource(R.string.library_no_voices_body),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSecondaryContainer,
            modifier = Modifier.padding(top = 2.dp),
        )
        Button(onClick = onGetVoices, shape = ButtonShape, modifier = Modifier.padding(top = 12.dp).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.action_get_voices))
        }
    }
}

package app.dinle.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** How far a group's rows reach past the text around them: a row's own side padding, so that its words line up with the title. */
private val REACH = 16.dp

/** v1.9.0 spec §5: [rows] on the page itself, with hairlines between them and no card around them. */
@Composable
fun SettingsGroup(rows: List<@Composable () -> Unit>, modifier: Modifier = Modifier) {
    Column(modifier.bleed(REACH).fillMaxWidth()) {
        rows.forEachIndexed { i, row ->
            if (i > 0) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = REACH),
                )
            }
            row()
        }
    }
}

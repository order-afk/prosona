package app.dinle.ui.journal

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.screenMargin

/** One plain row that leads somewhere, between two lines and as wide as the screen. */
@Composable
fun JournalRow(title: String, detail: String, @DrawableRes icon: Int, onClick: () -> Unit, modifier: Modifier = Modifier, clickLabel: String? = null) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(Modifier.padding(horizontal = screenMargin()), thickness = 1.dp, color = colors.outlineVariant)
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
                .heightIn(min = 64.dp)
                .padding(horizontal = screenMargin(), vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                WholeWordText(title, MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Icon(painterResource(icon), contentDescription = null, tint = colors.onSurfaceVariant)
        }
        HorizontalDivider(Modifier.padding(horizontal = screenMargin()), thickness = 1.dp, color = colors.outlineVariant)
    }
}

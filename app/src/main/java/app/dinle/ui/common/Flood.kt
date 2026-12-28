package app.dinle.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.dinle.ui.theme.ButtonShape
import app.dinle.ui.theme.LocalBookColors

/** What a [FloodButton] keeps for itself beside its words. */
internal const val FLOOD_BUTTON_SIDE_DP: Float = 16f
internal const val FLOOD_BUTTON_ICON_DP: Float = 24f
internal const val FLOOD_BUTTON_GAP_DP: Float = 8f

/** v1.9.0 spec §5: a full-width area in the book's colour, square and flat. Icons and text on it default to its ink. */
@Composable
fun FloodArea(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val book = LocalBookColors.current
    Surface(color = book.flood, contentColor = book.onFlood, modifier = modifier.fillMaxWidth()) { Column(content = content) }
}

/** A large button on [FloodArea]: [filled] is the thing to press, the other is drawn as an outline. */
@Composable
fun FloodButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    busy: Boolean = false,
    style: TextStyle = MaterialTheme.typography.titleLarge,
) {
    val book = LocalBookColors.current
    Surface(
        onClick = onClick,
        enabled = !busy,
        shape = ButtonShape,
        color = if (filled) book.onFlood else Color.Transparent,
        contentColor = if (filled) book.flood else book.onFlood,
        border = if (filled) null else BorderStroke(2.dp, book.onFlood),
        modifier = modifier.semantics { role = Role.Button },
    ) {
        Row(
            Modifier.heightIn(min = 56.dp).padding(horizontal = FLOOD_BUTTON_SIDE_DP.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(FLOOD_BUTTON_GAP_DP.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (busy) {
                CircularProgressIndicator(Modifier.size(FLOOD_BUTTON_ICON_DP.dp), color = book.flood, strokeWidth = 2.dp)
            } else if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(FLOOD_BUTTON_ICON_DP.dp))
            }
            Text(text, style = style)
        }
    }
}

package app.dinle.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val NAME_SIDE = 4.dp
private val NAME_MARK = 3.dp

/** The colours of a [NameBar]: the page's own, or a book's. */
data class NameBarColors(val container: Color, val name: Color, val quiet: Color, val mark: Color, val line: Color)

/**
 * v1.9.0 spec §5: names without pictures, the chosen one marked at the top. The app's tabs and the reader's modes. All
 * names share one size, the largest at which the longest is whole. The height follows the font scale alone, so choosing
 * moves nothing.
 */
@Composable
internal fun NameBar(
    names: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    colors: NameBarColors,
    insets: WindowInsets,
    modifier: Modifier = Modifier,
    /** What TalkBack calls the group. */
    label: String? = null,
) {
    Surface(color = colors.container, modifier = modifier) {
        Column(Modifier.fillMaxWidth().windowInsetsPadding(insets)) {
            HorizontalDivider(thickness = 1.dp, color = colors.line)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val room = constraints.maxWidth / names.size - with(LocalDensity.current) { (NAME_SIDE * 2).roundToPx() }
                // Measured in the heavier weight, so a name keeps its size when it is chosen.
                val style = rememberFittedStyle(names, MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold), room)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
                        .selectableGroup(),
                ) {
                    names.forEachIndexed { i, name ->
                        val chosen = i == selected
                        Box(
                            Modifier
                                .weight(1f)
                                .selectable(selected = chosen, role = Role.Tab, onClick = { onSelect(i) })
                                .drawBehind { if (chosen) drawRect(colors.mark, size = Size(size.width, NAME_MARK.toPx())) }
                                .heightIn(min = 64.dp)
                                .padding(horizontal = NAME_SIDE),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                name,
                                style = if (chosen) style else style.copy(fontWeight = FontWeight.Medium),
                                color = if (chosen) colors.name else colors.quiet,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

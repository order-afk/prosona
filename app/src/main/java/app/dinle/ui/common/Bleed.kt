package app.dinle.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset

/** Reaches [by] past the padding on both sides, for a row or a colour that runs wider than the column it stands in. */
fun Modifier.bleed(by: Dp): Modifier = layout { measurable, constraints ->
    val px = by.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = px * 2))
    layout((placeable.width - px * 2).coerceAtLeast(0), placeable.height) { placeable.place(-px, 0) }
}

/** The same on the start side alone: an icon button stands on the column's edge while its touch area reaches over it. */
fun Modifier.bleedStart(by: Dp): Modifier = layout { measurable, constraints ->
    val px = by.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = px))
    layout((placeable.width - px).coerceAtLeast(0), placeable.height) { placeable.placeRelative(-px, 0) }
}

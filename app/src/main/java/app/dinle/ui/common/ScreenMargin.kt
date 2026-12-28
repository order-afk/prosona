package app.dinle.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** v1.9.0 spec §5: 24dp side margins, 16dp where the window is too narrow to spare them. */
@Composable
fun screenMargin(): Dp {
    val width: Dp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return if (width >= 360.dp) 24.dp else 16.dp
}

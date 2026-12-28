package app.dinle.ui.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * v1.9.0 spec §5: the tabs whose top is the book's colour. The status bar's icons take the colour of the text on it, which
 * is dark on a bright cover whatever the theme; [onFlood] false gives them back to the page. Below [SystemBarsAppearance].
 */
@Composable
fun StatusBarOnFlood(onFlood: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    val page = LocalAppPalette.current.isLight
    val darkIcons = if (onFlood) LocalBookColors.current.onFlood.luminance() < 0.5f else page
    DisposableEffect(darkIcons, page) {
        val bars = WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = darkIcons
        onDispose { bars.isAppearanceLightStatusBars = page }
    }
}

/**
 * v1.5.2 §2.3: dark status/navigation-bar icons on a light palette, light icons on a dark one. Follows the resolved
 * app theme, not the phone's setting, so Night or AMOLED on a light phone (and Paper on a dark one) stay readable.
 * Placed below `enableEdgeToEdge()`, so this wins over its system-based guess; the reader sets its own on top.
 */
@Composable
fun SystemBarsAppearance(light: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(light) {
        val bars = WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = light
        bars.isAppearanceLightNavigationBars = light
        onDispose { }
    }
}

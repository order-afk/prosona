package app.dinle.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.ui.theme.LocalBookColors

/** What Material keeps before a title that has no navigation icon, and around an action's 24dp picture. */
private val MATERIAL_INSET = 16.dp

/**
 * v1.9.0 spec §5: one top bar for the three tabs, so the title stands in the same place on each. [flood]: in the book's
 * colour, one area with the header under it (Now, Journal); otherwise in the page's (Library).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabTopBar(title: String, onSettings: () -> Unit, flood: Boolean, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        // "Библиотека" beside four buttons at 200%: smaller rather than cut.
        title = { FittedText(title, MaterialTheme.typography.headlineSmall) },
        actions = {
            actions()
            IconButton(onClick = onSettings) {
                Icon(painterResource(R.drawable.ic_tune), contentDescription = stringResource(R.string.cd_settings))
            }
        },
        colors = tabTopBarColors(flood),
        contentPadding = tabTopBarPadding(),
    )
}

/** The bar's text and icons start and end on the screen's margin. */
@Composable
internal fun tabTopBarPadding(): PaddingValues = PaddingValues(horizontal = screenMargin() - MATERIAL_INSET)

/** The bar never changes with scrolling: under it the header's colour, or the filters' own line, already marks the edge. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun tabTopBarColors(flood: Boolean): TopAppBarColors {
    val scheme = MaterialTheme.colorScheme
    val book = LocalBookColors.current
    val container = if (flood) book.flood else scheme.surface
    val content = if (flood) book.onFlood else scheme.onSurface
    return TopAppBarDefaults.topAppBarColors(
        containerColor = container,
        scrolledContainerColor = container,
        titleContentColor = content,
        navigationIconContentColor = content,
        actionIconContentColor = content,
    )
}

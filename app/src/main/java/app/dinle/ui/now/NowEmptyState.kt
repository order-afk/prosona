package app.dinle.ui.now

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.ui.common.FloodArea
import app.dinle.ui.common.FloodButton
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.screenMargin
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.theme.LocalBookColors

/** No books yet: an empty desk and one way forward, importing a book. */
@Composable
fun NowEmptyState(importing: Boolean, onImport: () -> Unit) {
    val margin = screenMargin()
    val density = LocalDensity.current
    val tall = with(density) { LocalWindowInfo.current.containerSize.height.toDp() } >= 640.dp
    val large = density.fontScale >= LARGE_FONT_SCALE
    FloodArea {
        Spacer(Modifier.height(if (tall && !large) 112.dp else 24.dp))
        WholeWordText(
            stringResource(R.string.now_empty_title),
            MaterialTheme.typography.headlineMedium.let { if (large) it else it.copy(fontSize = 36.sp, lineHeight = 42.sp) },
            Modifier.padding(horizontal = margin),
        )
        Text(
            stringResource(R.string.now_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = LocalBookColors.current.onFloodSecondary,
            modifier = Modifier.padding(start = margin, end = margin, top = 8.dp),
        )
        FloodButton(
            stringResource(if (importing) R.string.library_adding else R.string.now_import),
            filled = true,
            onClick = onImport,
            modifier = Modifier.fillMaxWidth().padding(start = margin, end = margin, top = 24.dp, bottom = 24.dp),
            icon = R.drawable.ic_add,
            busy = importing,
        )
    }
}

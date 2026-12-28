package app.dinle.ui.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.ui.common.FloodArea
import app.dinle.ui.common.durationText
import app.dinle.ui.common.screenMargin
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.TABULAR_NUMS
import java.text.NumberFormat

/** v1.9.0 spec §5: the streak, very large on the book's colour, with what today still asks for. */
@Composable
fun StreakHeader(state: JournalUiState) {
    val book = LocalBookColors.current
    val margin = screenMargin()
    val locale = LocalResources.current.configuration.locales[0]
    val days = state.currentStreakDays
    FloodArea {
        // The words go below the number where they do not fit beside it. TalkBack hears "12 days in a row" in one piece.
        FlowRow(
            Modifier.fillMaxWidth().padding(start = margin, end = margin, top = 4.dp).semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            itemVerticalAlignment = Alignment.Bottom,
        ) {
            Text(
                NumberFormat.getIntegerInstance(locale).format(days),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 72.sp, lineHeight = 72.sp, fontFeatureSettings = TABULAR_NUMS),
                maxLines = 1,
                softWrap = false,
            )
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(pluralStringResource(R.plurals.streak_in_a_row, days), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.journal_streak_longest) + ": " +
                        pluralStringResource(R.plurals.days_count, state.longestStreakDays, state.longestStreakDays),
                    style = MaterialTheme.typography.bodyLarge,
                    color = book.onFloodSecondary,
                )
            }
        }
        Text(
            stringResource(
                when {
                    days <= 0 -> R.string.now_streak_none
                    state.streakQualifiedToday -> R.string.now_streak_kept
                    else -> R.string.now_streak_pending
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = book.onFloodSecondary,
            modifier = Modifier.padding(start = margin, end = margin, top = 8.dp, bottom = 20.dp),
        )
    }
}

/** Everything heard and read so far. Side by side while there is room; at 200% one above the other. */
@Composable
fun TotalsRow(state: JournalUiState, modifier: Modifier = Modifier) {
    val listened = @Composable { place: Modifier -> Total(stringResource(R.string.journal_listening), durationText(state.allTime.listenSeconds), place) }
    val read = @Composable { place: Modifier -> Total(stringResource(R.string.journal_reading), durationText(state.allTime.readSeconds), place) }
    if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listened(Modifier.fillMaxWidth())
            read(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listened(Modifier.weight(1f))
            read(Modifier.weight(1f))
        }
    }
}

/** One label + value pair, read by TalkBack as a single node. */
@Composable
private fun Total(label: String, value: String, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = TABULAR_NUMS))
    }
}

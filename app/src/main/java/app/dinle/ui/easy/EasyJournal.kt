package app.dinle.ui.easy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import app.dinle.domain.stats.StreakCalculator
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.minutesText
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.journal.JournalUiState
import app.dinle.ui.library.LibraryItem
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.theme.TABULAR_NUMS
import java.text.NumberFormat
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

/**
 * Easy view's Journal (v1.9.0 spec §6): the streak as one number with the last seven days as ticks, today against the goal,
 * and two things to press: the bookmarks and the finished books.
 */
@Composable
internal fun EasyJournal(state: JournalUiState, onGoal: () -> Unit, onBookmarks: () -> Unit, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val names = listOf(stringResource(R.string.quotes_filter_bookmarks), stringResource(R.string.easy_finished))
    val buttons = @Composable {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
            EasyArea(names[0], R.drawable.ic_bookmark, onBookmarks, Modifier.weight(1f).fillMaxHeight(), EasyTone.MAIN, iconSize = 58, style = easyStyle(25, 30), match = names)
            EasyArea(names[1], R.drawable.ic_check, onFinished, Modifier.weight(1f).fillMaxHeight(), EasyTone.MAIN, iconSize = 58, style = easyStyle(25, 30), match = names)
        }
    }
    if (easyWide()) {
        Row(modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxHeight().background(EasyTone.PALE.ground())) { EasyStreak(state, Modifier.verticalScroll(rememberScrollState())) }
            EasyFill(least = 96.dp, Modifier.weight(1f), above = { EasyGoal(state, onGoal) }) { buttons() }
        }
    } else {
        EasyFill(
            least = 112.dp,
            modifier,
            above = {
                EasyStreak(state)
                EasyGoal(state, onGoal)
            },
        ) { buttons() }
    }
}

@Composable
private fun EasyStreak(state: JournalUiState, modifier: Modifier = Modifier) {
    val locale = LocalResources.current.configuration.locales[0]
    val ink = MaterialTheme.colorScheme.onSurface
    val roomy = easyRoomy() && LocalDensity.current.fontScale < LARGE_FONT_SCALE
    Column(
        modifier
            .fillMaxWidth()
            .background(EasyTone.PALE.ground())
            .padding(start = EASY_MARGIN, end = EASY_MARGIN, bottom = if (roomy) 22.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (roomy) 16.dp else 8.dp),
    ) {
        // The words go below the number where they do not fit beside it. TalkBack hears "12 days in a row" in one piece.
        FlowRow(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            itemVerticalAlignment = Alignment.Bottom,
        ) {
            Text(
                NumberFormat.getIntegerInstance(locale).format(state.currentStreakDays),
                style = (if (roomy) easyStyle(112, 112) else easyStyle(56, 60)).copy(fontFeatureSettings = TABULAR_NUMS),
                color = ink,
                maxLines = 1,
                softWrap = false,
            )
            WholeWordText(
                pluralStringResource(R.plurals.streak_in_a_row, state.currentStreakDays),
                (if (roomy) easyStyle(27, 32) else easyStyle(20, 25)).copy(color = ink),
                Modifier.widthIn(max = 160.dp * LocalDensity.current.fontScale).padding(bottom = if (roomy) 14.dp else 6.dp),
            )
        }
        EasyWeek(state, locale)
    }
}

/** The last seven days up to today: a filled square with a tick for a day that counted, an empty one for a day that did not. */
@Composable
private fun EasyWeek(state: JournalUiState, locale: Locale) {
    val colors = MaterialTheme.colorScheme
    val days = remember(state.today) { (6L downTo 0L).map { state.today.minusDays(it) } }
    val names = remember(days, locale) { days.map { it.dayOfWeek.getDisplayName(DateTextStyle.SHORT, locale) } }
    val counted = days.map { (state.dailySeconds[it] ?: 0L) >= StreakCalculator.QUALIFYING_SECONDS }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val room = constraints.maxWidth / 7 - with(LocalDensity.current) { 4.dp.roundToPx() }
        val style = rememberFittedStyle(names, easyStyle(17, 22), room, cramped = true)
        val square = minOf(44.dp, maxWidth / 7 - 4.dp)
        Row(Modifier.fillMaxWidth()) {
            days.forEachIndexed { i, day ->
                val full = remember(day, locale) { day.dayOfWeek.getDisplayName(DateTextStyle.FULL, locale) }
                val today = i == days.lastIndex
                Column(
                    Modifier.weight(1f).semantics(mergeDescendants = true) {
                        contentDescription = full
                        toggleableState = if (counted[i]) ToggleableState.On else ToggleableState.Off
                    },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        names[i], style = if (today) style else style.copy(fontWeight = FontWeight.Medium), color = colors.onSurface,
                        maxLines = 1, softWrap = false, modifier = Modifier.clearAndSetSemantics {},
                    )
                    Box(
                        Modifier.size(square).then(if (counted[i]) Modifier.background(colors.onSurface) else Modifier.border(2.dp, colors.onSurface)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (counted[i]) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.surface, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

/** Today's minutes and the goal, over a bar. A tap changes the goal. */
@Composable
private fun EasyGoal(state: JournalUiState, onGoal: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val minutes = ((state.dailySeconds[state.today] ?: 0L) / 60).toInt()
    val roomy = easyTall()
    val style = if (roomy) easyStyle(21, 28) else easyStyle(18, 24)
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .clickable(onClickLabel = stringResource(R.string.goal_edit), role = Role.Button, onClick = onGoal)
            .heightIn(min = 56.dp)
            .padding(horizontal = EASY_MARGIN, vertical = if (roomy) 18.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.now_today) + " " + minutesText(minutes), style = style, color = colors.onSurface)
            Text(stringResource(R.string.easy_goal, minutesText(state.goalMinutes)), style = style.copy(fontWeight = FontWeight.Medium), color = colors.onSurface)
        }
        ThinBar(minutes.toFloat() / state.goalMinutes, 14.dp, colors.onSurface, colors.surfaceContainerHighest)
    }
}

/** The finished books, newest first, as the Library's own tiles. */
@Composable
internal fun EasyFinished(books: List<LibraryItem>, seeds: Map<BookId, CoverSeed>, onOpen: (LibraryItem) -> Unit, modifier: Modifier = Modifier) {
    if (books.isEmpty()) {
        Text(
            stringResource(R.string.journal_finished_empty),
            style = easyStyle(20, 28, FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = modifier.padding(EASY_MARGIN),
        )
    } else {
        EasyTiles(books, seeds, onOpen, onOptions = null, modifier)
    }
}

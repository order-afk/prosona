package app.dinle.ui.journal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dinle.AppContainer
import app.dinle.R
import app.dinle.core.model.BookId
import app.dinle.ui.common.DailyGoalSheet
import app.dinle.ui.common.TabTopBar
import app.dinle.ui.common.screenMargin
import app.dinle.ui.easy.EasyFinished
import app.dinle.ui.easy.EasyIcon
import app.dinle.ui.easy.EasyJournal
import app.dinle.ui.easy.EasyTone
import app.dinle.ui.easy.EasyTopBar
import app.dinle.ui.library.PendingBookSheet
import app.dinle.ui.nav.Navigator
import app.dinle.ui.nav.Route
import app.dinle.ui.theme.StatusBarOnFlood
import app.dinle.ui.theme.bookSeeds
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The Journal tab: the streak in the book's colour, then totals, a month of activity, the saved sentences, this year's
 * finished books, where the time went, and the daily goal. Independent keyed items on the page itself, without cards.
 * [easy]: v1.9.0 Easy view's, over the same state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(container: AppContainer, navigator: Navigator, easy: Boolean = false) {
    val vm: JournalViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                JournalViewModel(
                    container.readingStatsRepository,
                    container.settingsRepository,
                    container.bookRepository,
                    container.shelfRepository.observeMemberships(),
                )
            }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    // v1.2: only the count is shown here; the archive screen owns the list.
    val savedCount by remember(container) { container.bookmarkRepository.observeAll().map { it.size } }
        .collectAsStateWithLifecycle(initialValue = 0)
    var editingGoal by rememberSaveable { mutableStateOf(false) }
    // v1.3: a finished book can be pending (restored without its EPUB); it gets the link sheet, never the reader.
    var pendingFor by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    // Easy view: the finished books are a page of their own, over the Journal.
    var showFinished by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = easy && showFinished) { showFinished = false }
    val openFinished = { id: BookId -> if (id in state.pendingIds) pendingFor = id.value else navigator.push(Route.Reader(id)) }
    val openSettings = { navigator.push(Route.Settings) }

    StatusBarOnFlood(!easy)
    Scaffold(
        topBar = {
            when {
                easy && showFinished -> EasyTopBar(stringResource(R.string.easy_finished), EasyTone.PLAIN, onBack = { showFinished = false })
                easy -> EasyTopBar(stringResource(R.string.tab_journal), EasyTone.PALE) { EasyIcon(R.drawable.ic_tune, stringResource(R.string.cd_settings), openSettings) }
                else -> TabTopBar(stringResource(R.string.tab_journal), openSettings, flood = true)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        // Before that it would be a lost streak, for a moment.
        if (!state.loaded) return@Scaffold
        if (easy) {
            val place = Modifier.padding(padding)
            if (showFinished) {
                val seeds by remember(state.finished) { bookSeeds(container.settingsRepository.settings, flowOf(state.finished.map { it.book }), container::seedOf) }
                    .collectAsStateWithLifecycle(emptyMap())
                EasyFinished(state.finished, seeds, { openFinished(it.book.id) }, place)
            } else {
                EasyJournal(state, onGoal = { editingGoal = true }, onBookmarks = { navigator.push(Route.Quotes) }, onFinished = { showFinished = true }, place)
            }
            return@Scaffold
        }
        val inset = Modifier.padding(horizontal = screenMargin())
        val quotes = if (savedCount > 0) {
            pluralStringResource(R.plurals.journal_quotes_count, savedCount, savedCount)
        } else {
            stringResource(R.string.journal_quotes_empty)
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 32.dp)) {
            item(key = "header") { StreakHeader(state) }
            item(key = "totals") { TotalsRow(state, inset.padding(top = 16.dp)) }
            item(key = "activity") {
                MonthHeatmap(
                    month = state.month,
                    today = state.today,
                    dailySeconds = state.dailySeconds,
                    goalMinutes = state.goalMinutes,
                    canGoNext = state.canGoNext,
                    onPrevious = vm::previousMonth,
                    onNext = vm::nextMonth,
                    modifier = inset.padding(top = 12.dp),
                )
            }
            item(key = "quotes") {
                JournalRow(
                    stringResource(R.string.journal_quotes_title), quotes, R.drawable.ic_chevron_right,
                    onClick = { navigator.push(Route.Quotes) },
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
            item(key = "finished") {
                FinishedShelf(state.finishedThisYear, onOpen = { openFinished(it.id) })
            }
            item(key = "breakdown") { BreakdownBars(state.monthBreakdown, state.month, inset) }
            item(key = "goal") {
                JournalRow(
                    stringResource(R.string.goal_title),
                    pluralStringResource(R.plurals.goal_minutes_per_day, state.goalMinutes, state.goalMinutes),
                    R.drawable.ic_edit,
                    onClick = { editingGoal = true },
                    modifier = Modifier.padding(top = 24.dp),
                    clickLabel = stringResource(R.string.goal_edit),
                )
            }
        }
    }

    if (editingGoal) {
        DailyGoalSheet(minutes = state.goalMinutes, onChange = vm::setGoal, onDismiss = { editingGoal = false })
    }

    pendingFor?.let { id ->
        PendingBookSheet(
            container = container,
            bookId = BookId(id),
            onDismiss = { pendingFor = null },
            onLinked = {
                pendingFor = null
                scope.launch { snackbar.showSnackbar(resources.getString(R.string.pending_link_done)) }
            },
        )
    }
}

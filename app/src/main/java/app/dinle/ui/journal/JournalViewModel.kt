package app.dinle.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.data.BookRepository
import app.dinle.data.SettingsRepository
import app.dinle.data.repository.LibraryBook
import app.dinle.data.repository.ReadingStatsRepository
import app.dinle.data.repository.StatsBreakdown
import app.dinle.domain.library.ShelfStatus
import app.dinle.domain.stats.StreakCalculator
import app.dinle.domain.stats.StreakSummary
import app.dinle.ui.library.LibraryItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Everything the Journal draws; typed values only, the screen turns them into text. */
data class JournalUiState(
    /** False until everything below has been read once. */
    val loaded: Boolean = false,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    /** Today already counts toward the streak. */
    val streakQualifiedToday: Boolean = false,
    /** All-time totals for the header tiles. */
    val allTime: StatsBreakdown = StatsBreakdown(),
    val goalMinutes: Int = StreakCalculator.DEFAULT_GOAL_MINUTES,
    val month: YearMonth = YearMonth.now(),
    val canGoNext: Boolean = false,
    val today: LocalDate = LocalDate.now(),
    /** Active seconds per local day (any month; the heatmap picks its own days). */
    val dailySeconds: Map<LocalDate, Long> = emptyMap(),
    /** Mode and language split for [month] only. */
    val monthBreakdown: StatsBreakdown = StatsBreakdown(),
    /** Every finished book, newest first (Easy view's list). */
    val finished: List<LibraryItem> = emptyList(),
    /** Books finished this calendar year, newest first. */
    val finishedThisYear: List<Book> = emptyList(),
    /** v1.3: books waiting for their EPUB; tapping one links it instead of opening the reader. */
    val pendingIds: Set<BookId> = emptySet(),
)

private data class Totals(val streak: StreakSummary, val allTime: StatsBreakdown, val daily: Map<LocalDate, Long>)

class JournalViewModel(
    stats: ReadingStatsRepository,
    private val settings: SettingsRepository,
    books: BookRepository,
    memberships: Flow<Map<BookId, Set<Long>>>,
) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now())

    private val goal: Flow<Int> = settings.settings.map { it.dailyGoalMinutes }.distinctUntilChanged()

    private val totals: Flow<Totals> = combine(
        stats.observeStreak({ LocalDate.now() }, goal),
        stats.observeAllTimeBreakdown(),
        stats.observeDailyTotals().map { days -> days.associate { it.date to it.seconds } },
    ) { streak, allTime, daily -> Totals(streak, allTime, daily) }

    // The month and its breakdown travel together so the bars never show one month's numbers under another's title.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val monthData: Flow<Pair<YearMonth, StatsBreakdown>> = month.flatMapLatest { m ->
        stats.observeBreakdown(m.atDay(1), m.atEndOfMonth()).map { m to it }
    }

    private class Finished(val all: List<LibraryBook>, val pending: Set<BookId>)

    private val finished: Flow<Finished> = books.observeLibrary(memberships).map { library ->
        Finished(
            library.filter { it.status == ShelfStatus.FINISHED }.sortedByDescending { it.finishedAtEpochMs ?: 0L },
            library.filter { it.epubMissing }.map { it.book.id }.toSet(),
        )
    }

    val state: StateFlow<JournalUiState> = combine(totals, monthData, goal, finished) { t, (m, breakdown), g, done ->
        JournalUiState(
            loaded = true,
            currentStreakDays = t.streak.currentStreakDays,
            longestStreakDays = t.streak.longestStreakDays,
            streakQualifiedToday = t.streak.todayStreakQualified,
            allTime = t.allTime,
            goalMinutes = g,
            month = m,
            canGoNext = m < YearMonth.now(),
            today = LocalDate.now(),
            dailySeconds = t.daily,
            monthBreakdown = breakdown,
            finished = done.all.map { LibraryItem(it.book, 100, started = true, it.status, it.shelfIds, it.estimatedChars, it.epubMissing) },
            finishedThisYear = thisYear(done.all),
            pendingIds = done.pending,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JournalUiState())

    fun previousMonth() {
        month.update { it.minusMonths(1) }
    }

    /** Never past the current month: the future has nothing to show. */
    fun nextMonth() {
        month.update { if (it < YearMonth.now()) it.plusMonths(1) else it }
    }

    fun setGoal(minutes: Int) {
        val clamped = StreakCalculator.clampGoal(minutes)
        viewModelScope.launch { settings.update { it.copy(dailyGoalMinutes = clamped) } }
    }

    private fun thisYear(finished: List<LibraryBook>): List<Book> {
        val zone = ZoneId.systemDefault()
        val year = LocalDate.now(zone).year
        return finished.filter { item -> item.finishedAtEpochMs?.let { Instant.ofEpochMilli(it).atZone(zone).year == year } == true }.map { it.book }
    }
}

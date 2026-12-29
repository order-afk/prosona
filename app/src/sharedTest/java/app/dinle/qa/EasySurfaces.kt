package app.dinle.qa

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.tts.EngineKind
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.core.tts.SleepTimer
import app.dinle.data.AppLanguage
import app.dinle.data.Settings
import app.dinle.domain.library.ShelfStatus
import app.dinle.domain.stats.RemainingTime
import app.dinle.ui.easy.EasyEmpty
import app.dinle.ui.easy.EasyIcon
import app.dinle.ui.easy.EasyJournal
import app.dinle.ui.easy.EasyMore
import app.dinle.ui.easy.EasyNow
import app.dinle.ui.easy.EasyReader
import app.dinle.ui.easy.EasyReaderActions
import app.dinle.ui.easy.EasySleep
import app.dinle.ui.easy.EasyTiles
import app.dinle.ui.easy.EasyTone
import app.dinle.ui.easy.EasyTopBar
import app.dinle.ui.easy.EasyVoices
import app.dinle.ui.journal.JournalUiState
import app.dinle.ui.library.LibraryItem
import app.dinle.ui.navigation.EasyTabBar
import app.dinle.ui.navigation.MainTab
import app.dinle.ui.now.HeroItem
import app.dinle.ui.reader.ActiveSpeaker
import app.dinle.ui.reader.EnginePill
import app.dinle.ui.reader.ListenState
import app.dinle.ui.reader.ManualHold
import app.dinle.ui.reader.ReaderMode
import app.dinle.ui.reader.StageActions
import app.dinle.ui.reader.StageState
import app.dinle.ui.reader.VoiceChoice
import app.dinle.ui.start.FirstLaunch
import java.time.LocalDate

/** Easy view's screens (v1.9.0 spec §6) with their bars, each in the state with the most words in it. */
internal object EasySurfaces {
    /** [fromStart] swap sides in a right-to-left UI, [fromLeft] never do. */
    class Easy(val name: String, val fromStart: List<Int> = emptyList(), val fromLeft: List<Int> = emptyList(), val content: @Composable () -> Unit)

    val BOOK = Book(BookId("0123456789abcdef"), "Test", null, BookLanguage.EN, emptyList(), null, 2)

    private val PLAYING = ListenState(PlaybackStatus.PLAYING, engine = EngineKind.QUALITY)
    private val NO_VOICE = ListenState(PlaybackStatus.ERROR, error = PlaybackError.NO_MODEL.name)
    private val TABS = listOf(R.string.tab_now, R.string.tab_library, R.string.tab_journal)
    private val SKIPS = listOf(R.string.easy_previous, R.string.easy_next)
    private val MODES = listOf(R.string.reader_mode_listen, R.string.reader_mode_sync, R.string.reader_mode_read)

    private fun item(status: ShelfStatus, percent: Int, id: String = "a", pending: Boolean = false): LibraryItem =
        LibraryItem(BOOK.copy(id = BookId(id)), percent, started = percent > 0, status = status, shelfIds = emptySet(), estimatedChars = 0, epubMissing = pending)

    private fun now(name: String, status: PlaybackStatus?, hasVoices: Boolean = true): Easy = Easy(name) {
        Tab({ EasyTopBar(stringResource(R.string.tab_now), EasyTone.PALE) { Tune() } }) {
            EasyNow(HeroItem(BOOK, chapterIndex = 47, percent = 100, remaining = RemainingTime(85, 1_265), playerStatus = status), hasVoices, {}, {}, {}, {}, {}, it)
        }
    }

    private fun journal(name: String, days: Int): Easy = Easy(name) {
        Tab({ EasyTopBar(stringResource(R.string.tab_journal), EasyTone.PALE) { Tune() } }) {
            val today = LocalDate.of(2026, 12, 30)
            EasyJournal(JournalUiState(currentStreakDays = days, goalMinutes = 180, today = today, dailySeconds = (0L until minOf(days, 5)).associate { d -> today.minusDays(d) to 7_100L }), {}, {}, {}, it)
        }
    }

    private fun reader(name: String, mode: ReaderMode, listen: ListenState, settings: Settings = Settings(speed = 1.2f)): Easy = Easy(
        name,
        // An English book's pages turn to the right, whatever the UI; the modes follow the UI.
        // In some languages the settings in Listen's top bar have the name of its mode.
        fromStart = if (mode == ReaderMode.LISTEN) emptyList() else MODES,
        fromLeft = SKIPS,
    ) {
        val state = StageState(
            BOOK, chapterTitle = BOOK.title, listen, ActiveSpeaker.Narrator(4), EnginePill.MAIN, paragraph = null, settings,
            progress = 0.4f, minutesLeft = 85, bookmarked = false, canActOnSentence = true,
        )
        EasyReader(mode, state, readerActions(), null, quoted = false, remember { ManualHold() }, WindowInsets.safeDrawing) {}
    }

    fun readerActions(stage: StageActions = StageActions({}, {}, {}, {}, {}, {}, {}, {}), onMode: (ReaderMode) -> Unit = {}): EasyReaderActions =
        EasyReaderActions(stage, onBack = {}, onMode, onTurn = {}, onTextSize = {}, onSpeed = {}, onSleep = {}, onVoice = {}, onToggleQuote = {}, onOpenText = {}, onFullView = {})

    private fun more(name: String, done: Boolean): Easy = Easy(name) {
        val state = StageState(
            BOOK, BOOK.title, PLAYING, ActiveSpeaker.Narrator(4), EnginePill.MAIN, null, Settings(), 0.4f, 85, bookmarked = done, canActOnSentence = true,
        )
        EasyMore(state, quoted = done, readerActions(), WindowInsets.safeDrawing, {}, {}, {}, {})
    }

    val ALL: List<Easy> = listOf(
        // The longest of the languages' names.
        Easy("First-launch") { FirstLaunch(AppLanguage.ID.endonym!!, onPick = {}, onLanguage = {}) },
        // The titles above are the same words, so the order of the tabs is looked at alone.
        Easy("Easy-Tabs", fromStart = TABS) { Column { EasyTabBar(MainTab.LIBRARY, onTab = {}) } },
        now("Easy-Now", null),
        now("Easy-Now-playing", PlaybackStatus.PLAYING),
        now("Easy-Now-noVoice", null, hasVoices = false),
        Easy("Easy-Empty") {
            Tab({ LibraryBar() }) { EasyEmpty(importing = false, onImport = {}, it) }
        },
        Easy("Easy-Empty-busy") {
            Tab({ LibraryBar() }) { EasyEmpty(importing = true, onImport = {}, it) }
        },
        Easy("Easy-Library") {
            Tab({ LibraryBar() }) {
                val books = listOf(item(ShelfStatus.UNREAD, 0, "a"), item(ShelfStatus.FINISHED, 100, "b"), item(ShelfStatus.READING, 42, "c"), item(ShelfStatus.READING, 88, "d", pending = true))
                EasyTiles(books, emptyMap(), onOpen = {}, onOptions = {}, it)
            }
        },
        journal("Easy-Journal", days = 128),
        journal("Easy-Journal-new", days = 0),
        reader("Easy-Listen", ReaderMode.LISTEN, PLAYING.copy(sleepTimer = SleepTimer.EndOfChapter)),
        reader("Easy-Listen-idle", ReaderMode.LISTEN, ListenState()),
        reader("Easy-Listen-noVoice", ReaderMode.LISTEN, NO_VOICE),
        reader("Easy-Sync", ReaderMode.SYNC, PLAYING),
        reader("Easy-Sync-noVoice", ReaderMode.SYNC, NO_VOICE),
        reader("Easy-Read", ReaderMode.READ, ListenState()),
        more("Easy-More", done = false),
        more("Easy-More-done", done = true),
        Easy("Easy-Sleep") { EasySleep(SleepTimer.EndOfChapter, WindowInsets.safeDrawing, onBack = {}, onPick = {}) },
        Easy("Easy-Voices") { EasyVoices(VoiceChoice(EngineKind.QUALITY, BookLanguage.EN, count = 3, current = 1), WindowInsets.safeDrawing, onBack = {}, onPick = {}, onGetVoices = {}) },
    )

    @Composable
    private fun Tune() = EasyIcon(R.drawable.ic_tune, stringResource(R.string.cd_settings), {})

    @Composable
    private fun LibraryBar() = EasyTopBar(stringResource(R.string.library_title), EasyTone.PLAIN) {
        EasyIcon(R.drawable.ic_search, stringResource(R.string.library_search), {})
        EasyIcon(R.drawable.ic_add, stringResource(R.string.library_add_book), {})
        Tune()
    }

    /** As the shell and a tab's own Scaffold put it, with the tab bar's room left empty: what scrolls under it is no overlap. */
    @Composable
    private fun Tab(top: @Composable () -> Unit, content: @Composable (Modifier) -> Unit) = Column(Modifier.fillMaxSize()) {
        top()
        Box(Modifier.weight(1f)) { content(Modifier) }
        Spacer(Modifier.height(84.dp))
    }
}

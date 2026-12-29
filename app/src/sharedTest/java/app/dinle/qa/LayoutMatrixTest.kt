package app.dinle.qa

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dinle.DinleApp
import app.dinle.MainActivity
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.core.model.BookId
import app.dinle.core.model.BookLanguage
import app.dinle.core.pdf.PdfRejection
import app.dinle.core.prosody.ProsodyPreset
import app.dinle.core.tts.EngineKind
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.core.tts.SleepTimer
import app.dinle.data.AccentPalette
import app.dinle.data.AppLanguage
import app.dinle.data.AppTheme
import app.dinle.data.ColorSource
import app.dinle.data.Settings
import app.dinle.data.repository.StatsBreakdown
import app.dinle.domain.library.ShelfQuery
import app.dinle.domain.library.ShelfStatus
import app.dinle.domain.stats.RemainingTime
import app.dinle.importer.BatchProgress
import app.dinle.importer.BatchSummary
import app.dinle.importer.FailedFile
import app.dinle.importer.ImportResult
import app.dinle.playback.DowngradeReason
import app.dinle.playback.EffectivePlaybackState
import app.dinle.qa.ScreenAudit.flatten
import app.dinle.ui.common.ConfirmRemoveDialog
import app.dinle.ui.common.MiniPlayerBar
import app.dinle.ui.common.MiniPlayerItem
import app.dinle.ui.common.NoVoicesStrip
import app.dinle.ui.journal.BreakdownBars
import app.dinle.ui.journal.JournalRow
import app.dinle.ui.journal.JournalUiState
import app.dinle.ui.journal.MonthHeatmap
import app.dinle.ui.journal.StreakHeader
import app.dinle.ui.journal.TotalsRow
import app.dinle.ui.library.AddBookSheet
import app.dinle.ui.library.BookCard
import app.dinle.ui.library.EmptyShelf
import app.dinle.ui.library.FilterTabs
import app.dinle.ui.library.FolderUnavailableDialog
import app.dinle.ui.library.ImportProgressBar
import app.dinle.ui.library.ImportSummarySheet
import app.dinle.ui.library.LibraryItem
import app.dinle.ui.library.NoResults
import app.dinle.ui.library.TWO_COLUMN_FONT_SCALE
import app.dinle.ui.nav.Navigator
import app.dinle.ui.navigation.MainShell
import app.dinle.ui.navigation.MainTab
import app.dinle.ui.now.DeskCovers
import app.dinle.ui.now.DeskItem
import app.dinle.ui.now.GoalLine
import app.dinle.ui.now.GoalState
import app.dinle.ui.now.HeroItem
import app.dinle.ui.now.NowEmptyState
import app.dinle.ui.now.NowHero
import app.dinle.ui.reader.ActiveSpeaker
import app.dinle.ui.reader.EnginePill
import app.dinle.ui.reader.ListenBar
import app.dinle.ui.reader.ListenState
import app.dinle.ui.reader.ListenTopBar
import app.dinle.ui.reader.ListeningSheet
import app.dinle.ui.reader.ManualHold
import app.dinle.ui.reader.ReaderListenStage
import app.dinle.ui.reader.ReaderMode
import app.dinle.ui.reader.ReaderModeBar
import app.dinle.ui.reader.ReaderViewModel
import app.dinle.ui.reader.StageActions
import app.dinle.ui.reader.StageState
import app.dinle.ui.reader.VoiceChoice
import app.dinle.ui.settings.ColorSheet
import app.dinle.ui.settings.SettingsScreen
import app.dinle.ui.theme.DinleTheme
import app.dinle.ui.theme.NO_BOOK_SEED
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Tracks A1 and A2: every UI language at 1.0x and 2.0x on the tight surfaces, inside the app's real Activity. */
@RunWith(AndroidJUnit4::class)
class LayoutMatrixTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private class Surface(
        val name: String,
        /** On-screen labels from the start edge to the end edge; they swap sides in a right-to-left UI. */
        val fromStart: List<Int> = emptyList(),
        /** Media controls: left to right in every UI. */
        val fromLeft: List<Int> = emptyList(),
        val part: (SemanticsNode) -> SemanticsNode? = { it },
        val shrinks: ((scale: Float) -> ScreenAudit.Shrinks)? = null,
        val content: @Composable (DinleApp) -> Unit,
    )

    @Before
    fun setUp() = QaDevice.setUp()

    @After
    fun tearDown() = QaDevice.reset()

    @Test
    fun everyLanguageAtBothFontScales() {
        val languages = AppLanguage.entries.filter { it.tag != null }
        assertEquals("the brief's 22 languages", 22, languages.size)
        val report = QaReport("layout")
        for (language in languages.filter { QaDevice.languages.isEmpty() || it.tag in QaDevice.languages }) {
            for (scale in listOf(1f, 2f)) auditScreens(language, scale, report)
        }
        report.finish()
    }

    private fun auditScreens(language: AppLanguage, scale: Float, report: QaReport) {
        QaDevice.configure(language, scale)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var shown by mutableStateOf<Surface?>(null)
            var density = Density(1f)
            lateinit var words: (Int) -> String
            lateinit var transport: Set<String>
            scenario.onActivity { activity ->
                val config = activity.resources.configuration
                assertEquals("language", language, AppLanguage.fromLanguageTags(config.locales.toLanguageTags()))
                assertEquals("font scale", scale, config.fontScale, 0.01f)
                assertEquals("direction", language == AppLanguage.AR, config.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL)
                density = Density(activity.resources.displayMetrics.density, scale)
                words = { id -> activity.getString(id) }
                transport = TRANSPORT.map(words).toSet() + activity.getString(R.string.cd_speed, "1.2×") + activity.getString(R.string.cd_sleep_on, activity.getString(R.string.sleep_end_of_chapter))
                val app = activity.application as DinleApp
                activity.setContent {
                    DinleTheme(AppTheme.PAPER, NO_BOOK_SEED) {
                        Surface(Modifier.fillMaxSize()) { shown?.let { key(it.name) { it.content(app) } } }
                    }
                }
            }
            for (surface in SURFACES) {
                shown = surface
                compose.waitForIdle()
                val rtl = language == AppLanguage.AR
                val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
                // A sheet is a window of its own, above the empty Activity.
                val index = roots.indices.maxBy { roots[it].flatten().size }
                val merged = compose.onAllNodes(isRoot()).fetchSemanticsNodes()[index]
                val part = surface.part(roots[index])
                val mergedPart = surface.part(merged)
                val findings = if (part == null || mergedPart == null || part.flatten().size < 3) {
                    listOf("nothing on screen")
                } else {
                    ScreenAudit.layout(part, density, userText = setOf(BOOK.title), shrinks = surface.shrinks?.invoke(scale)) +
                        ScreenAudit.accessibility(mergedPart, density, rtl, alwaysLtr = transport) +
                        ScreenAudit.order(mergedPart, surface.fromStart.map(words).let { if (rtl) it.reversed() else it }) +
                        ScreenAudit.order(mergedPart, surface.fromLeft.map(words))
                }
                val root = compose.onAllNodes(isRoot())[index]
                report.record(language.tag!!, scale.toString(), surface.name, findings + QaDevice.accessibilityFindings(compose, root), root)
            }
        }
    }

    private companion object {
        val BOOK = Book(BookId("0123456789abcdef"), "Test", null, BookLanguage.EN, emptyList(), null, 2)
        val TRANSPORT = listOf(R.string.easy_previous, R.string.easy_next, R.string.action_get_voices, R.string.cd_previous_sentence, R.string.cd_play, R.string.cd_pause, R.string.cd_next_sentence, R.string.cd_sleep_off)

        val IMPORTED = BatchSummary(
            added = 1888,
            alreadyPresent = 12,
            removedEarlier = 3,
            failed = listOf(
                FailedFile(BOOK.title, ImportResult.Rejected(PdfRejection.SCANNED_OR_EMPTY)),
                FailedFile(BOOK.title, ImportResult.Failed("EpubException")),
            ),
            incomplete = true,
        )

        val PLAYING = ListenState(PlaybackStatus.PLAYING, engine = EngineKind.QUALITY)

        val SURFACES: List<Surface> = ReaderMode.entries.map { mode ->
            Surface(
                "ReaderModeBar-${mode.name}",
                fromStart = listOf(R.string.reader_mode_listen, R.string.reader_mode_sync, R.string.reader_mode_read),
            ) { AtBottom { ReaderModeBar(mode, onSelect = {}) } }
        } + listOf(
            dock("ListenBar-idle", ListenState()),
            dock("ListenBar-sleep", PLAYING.copy(sleepTimer = SleepTimer.EndOfChapter)),
            dock("ListenBar-noVoice", ListenState(PlaybackStatus.ERROR, error = PlaybackError.NO_MODEL.name)),
            // Persona keeps room for a name of two lines; Sona's longest line is the safety net's.
            stage("Stage-narrator", PLAYING.copy(sleepTimer = SleepTimer.EndOfChapter), ActiveSpeaker.Narrator(4), EnginePill.MAIN),
            stage("Stage-sona", ListenState(), ActiveSpeaker.Sona(EngineKind.QUALITY, 10), EnginePill.MAIN),
            stage("Stage-auto", PLAYING.copy(engine = EngineKind.ECO), ActiveSpeaker.Sona(EngineKind.ECO, null), EnginePill.LIGHTER_AUTO),
            stage("Stage-noVoice", ListenState(PlaybackStatus.ERROR, error = PlaybackError.NO_MODEL.name), ActiveSpeaker.Sona(EngineKind.QUALITY, null), EnginePill.MAIN),
            Surface("ListeningSheet") { app ->
                val vm = remember { app.readerViewModel(BOOK.id) }
                ListeningSheet(
                    listen = PLAYING.copy(sleepTimer = SleepTimer.EndOfChapter),
                    runtime = EffectivePlaybackState(effectiveEngine = EngineKind.ECO, downgradeReason = DowngradeReason.THERMAL),
                    prosodyPreset = ProsodyPreset.DEFAULT,
                    speed = 1.2f,
                    voice = VoiceChoice(EngineKind.QUALITY, BookLanguage.EN, count = 10, current = 3),
                    vm = vm,
                    pronunciationRuleCount = 3,
                    onOpenPronunciation = {},
                    onDismiss = {},
                )
            },
            Surface("Settings") { app -> SettingsScreen(app.container, onBack = {}, onLicenses = {}, onModels = {}, onPronunciation = {}) },
            Surface("ColorSheet") { _ -> ColorSheet(ColorSource.COVER, AccentPalette.SLATE_BLUE, onFromCover = {}, onPickAccent = {}, onDismiss = {}) },
            Surface(
                "BottomNav",
                fromStart = listOf(R.string.tab_now, R.string.tab_library, R.string.tab_journal),
                part = { root -> root.flatten().lastOrNull { n -> n.children.count { it.isTab() } == MainTab.entries.size } },
            ) { app -> MainShell(app.container, remember { Navigator() }, MainTab.LIBRARY, onTab = {}, tabStates = rememberSaveableStateHolder()) },
            // A dialog is a window of its own, with a reading order of its own.
            Surface("ConfirmDialog") { _ ->
                ConfirmRemoveDialog(stringResource(R.string.font_delete_title), stringResource(R.string.pending_delete_body), onConfirm = {}, onDismiss = {})
            },
            Surface("AddBook") { _ -> AddBookSheet(folder = null, onFiles = {}, onPickFolder = {}, onSync = {}, onUnlink = {}, onDismiss = {}) },
            Surface("AddBook-linked") { _ -> AddBookSheet(BOOK.title, onFiles = {}, onPickFolder = {}, onSync = {}, onUnlink = {}, onDismiss = {}) },
            // The widest counts a phone is likely to see.
            Surface("ImportProgress") { _ -> AtBottom { ImportProgressBar(BatchProgress(done = 1888, total = 2000), onStop = {}) } },
            Surface("ImportProgress-scanning") { _ -> AtBottom { ImportProgressBar(BatchProgress(), onStop = {}) } },
            Surface("ImportProgress-stopping") { _ -> AtBottom { ImportProgressBar(BatchProgress(3, 9, stopping = true), onStop = {}) } },
            Surface("ImportSummary") { _ -> ImportSummarySheet(IMPORTED, onDismiss = {}) },
            Surface("ImportSummary-stopped") { _ -> ImportSummarySheet(BatchSummary(added = 1, stopped = true), onDismiss = {}) },
            Surface("ImportSummary-empty") { _ -> ImportSummarySheet(BatchSummary(), onDismiss = {}) },
            Surface("FolderUnavailable") { _ -> FolderUnavailableDialog(onPickFolder = {}, onDismiss = {}) },
            Surface("MiniPlayer") { _ -> AtBottom { MiniPlayerBar(MiniPlayerItem(BOOK, playing = true, chapterMinutes = 85), onOpen = {}, onPlayPause = {}) } },
            Surface("MiniPlayer-paused") { _ -> AtBottom { MiniPlayerBar(MiniPlayerItem(BOOK, playing = false), onOpen = {}, onPlayPause = {}) } },
            Surface("NowHero") { _ -> hero(null) },
            Surface("NowHero-playing") { _ -> hero(PlaybackStatus.PLAYING) },
            Surface("NowHero-paused") { _ -> hero(PlaybackStatus.PAUSED) },
            Surface("NowRest") { _ ->
                Column {
                    NoVoicesStrip(onGetVoices = {})
                    GoalLine(GoalState(todayMinutes = 118, goalMinutes = 120, goalMet = true, progress = 1f), onEdit = {})
                    DeskCovers(List(3) { DeskItem(BOOK.copy(id = BookId("$it")), percent = 100, started = it > 0) }, onOpen = {})
                }
            },
            Surface("NowEmpty") { _ -> NowEmptyState(importing = false, onImport = {}) },
            Surface("NowEmpty-busy") { _ -> NowEmptyState(importing = true, onImport = {}) },
            Surface("FilterTabs", fromStart = listOf(R.string.filter_all, R.string.status_reading)) { _ ->
                FilterTabs(ShelfQuery(), emptyList(), onAll = {}, onStatus = {}, onShelf = {}, onNewShelf = {}, onManageShelves = {})
            },
            Surface("BookCards") { _ ->
                Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // As many beside each other as the Library's own grid puts there.
                    val columns = if (LocalDensity.current.fontScale >= TWO_COLUMN_FONT_SCALE) 2 else 3
                    for (item in listOf(card(ShelfStatus.UNREAD, 0), card(ShelfStatus.FINISHED, 100), card(ShelfStatus.READING, 42)).take(columns)) {
                        Box(Modifier.weight(1f)) { BookCard(item, onOpen = {}, onOptions = {}) }
                    }
                }
            },
            Surface("LibraryEmpty") { _ -> Box(Modifier.padding(horizontal = 24.dp)) { EmptyShelf(importing = false, onAdd = {}) } },
            Surface("LibraryNoResults") { _ -> Box(Modifier.padding(horizontal = 24.dp)) { NoResults() } },
            journal("Journal", days = 128, longest = 365),
            journal("Journal-new", days = 0, longest = 0),
        ) + EasySurfaces.ALL.map { easy -> Surface(easy.name, easy.fromStart, easy.fromLeft) { easy.content() } }

        fun card(status: ShelfStatus, percent: Int): LibraryItem =
            LibraryItem(BOOK, percent, started = percent > 0, status = status, shelfIds = emptySet(), estimatedChars = 0)

        @Composable
        fun hero(status: PlaybackStatus?) = Column(Modifier.verticalScroll(rememberScrollState())) {
            NowHero(
                HeroItem(BOOK, chapterIndex = 47, percent = 100, remaining = RemainingTime(85, 1_265), playerStatus = status),
                onOpen = {}, onListen = {}, onRead = {}, onPause = {}, onResume = {},
            )
        }

        fun journal(name: String, days: Int, longest: Int): Surface = Surface(name) { _ ->
            val state = JournalUiState(
                currentStreakDays = days,
                longestStreakDays = longest,
                allTime = StatsBreakdown(listenSeconds = 51_600, readSeconds = 21_900, turkishSeconds = 73_500),
            )
            Column(Modifier.verticalScroll(rememberScrollState())) {
                StreakHeader(state)
                TotalsRow(state, Modifier.padding(horizontal = 24.dp))
                MonthHeatmap(state.month, state.today, emptyMap(), 30, canGoNext = false, onPrevious = {}, onNext = {}, modifier = Modifier.padding(horizontal = 24.dp))
                JournalRow(stringResource(R.string.journal_quotes_title), stringResource(R.string.journal_quotes_empty), R.drawable.ic_chevron_right, onClick = {})
                BreakdownBars(state.allTime, state.month, Modifier.padding(horizontal = 24.dp))
            }
        }

        fun SemanticsNode.isTab(): Boolean = config.getOrNull(SemanticsProperties.Role) == Role.Tab

        fun buttons(listen: ListenState): List<Int> = listOf(R.string.cd_previous_sentence, if (listen.active) R.string.cd_pause else R.string.cd_play, R.string.cd_next_sentence)

        fun dock(name: String, listen: ListenState): Surface = Surface(name, fromLeft = buttons(listen)) {
            AtBottom {
                ListenBar(listen, speed = 1.2f, chapterProgress = 0.4f, onPlayPause = {}, onSkip = {}, onOpenListening = {}, onOpenModels = {})
            }
        }

        /** As it stands between its bars in the reader. */
        fun stage(name: String, listen: ListenState, speaker: ActiveSpeaker, heard: EnginePill): Surface = Surface(
            name,
            fromStart = listOf(R.string.reader_contents, R.string.sentence_bookmark_add, R.string.listen_quote_sentence),
            fromLeft = buttons(listen),
        ) { _ ->
            val state = StageState(
                BOOK, chapterTitle = BOOK.title, listen, speaker, heard, paragraph = null, Settings(speed = 1.2f),
                progress = 0.4f, minutesLeft = 85, bookmarked = false, canActOnSentence = true,
            )
            val actions = StageActions({}, {}, {}, {}, {}, {}, {}, {})
            Column(Modifier.safeDrawingPadding()) {
                ListenTopBar(state, actions, onBack = {}, WindowInsets(0))
                ReaderListenStage(
                    state,
                    actions,
                    remember { ManualHold() },
                    Modifier.weight(1f),
                )
                ReaderModeBar(ReaderMode.LISTEN, onSelect = {})
            }
        }

        @Composable
        fun AtBottom(content: @Composable () -> Unit) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { content() }
        }
    }
}

/** As ReaderScreen builds it. */
internal fun DinleApp.readerViewModel(id: BookId): ReaderViewModel = with(container) {
    ReaderViewModel(
        id, bookRepository, positionRepository, chapterTextCache, epubImporter, settingsRepository,
        playback, playbackEngine.events, playbackEngine.sleepTimer, modelRepository.observeModels(), playbackEngine::voiceChanged,
        bookmarkRepository, pronunciationRepository, runtime = playbackEngine.runtimeState, castRepository = castRepository,
    )
}

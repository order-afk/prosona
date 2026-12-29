package app.dinle.ui.now

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dinle.AppContainer
import app.dinle.R
import app.dinle.core.model.BookId
import app.dinle.ui.common.BOOK_IMPORT_TYPES
import app.dinle.ui.common.DailyGoalSheet
import app.dinle.ui.common.NoVoicesStrip
import app.dinle.ui.common.TabTopBar
import app.dinle.ui.common.messageRes
import app.dinle.ui.easy.EasyEmpty
import app.dinle.ui.easy.EasyIcon
import app.dinle.ui.easy.EasyNow
import app.dinle.ui.easy.EasyTone
import app.dinle.ui.easy.EasyTopBar
import app.dinle.ui.nav.Navigator
import app.dinle.ui.nav.Route
import app.dinle.ui.theme.StatusBarOnFlood

/** The Now tab ("Reading Desk"): continue, today's goal, and what is next on the desk. [easy]: v1.9.0 Easy view's, the same state. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowScreen(container: AppContainer, navigator: Navigator, easy: Boolean = false) {
    val vm: NowViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                NowViewModel(
                    books = container.bookRepository,
                    memberships = container.shelfRepository.observeMemberships(),
                    positions = container.positionRepository,
                    stats = container.readingStatsRepository,
                    settings = container.settingsRepository,
                    controller = container.playback,
                    importer = container.epubImporter,
                    models = container.modelRepository.observeModels(),
                )
            }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(vm::import) }
    val importBook = { if (!state.importing) picker.launch(BOOK_IMPORT_TYPES) }
    var editingGoal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(
            when (message) {
                NowMessage.Duplicate -> resources.getString(R.string.library_duplicate)
                is NowMessage.ImportFailed -> resources.getString(R.string.library_import_failed, message.detail)
                is NowMessage.PdfRejected -> resources.getString(message.reason.messageRes())
            },
        )
        vm.messageShown()
    }

    StatusBarOnFlood(!easy)
    val openSettings = { navigator.push(Route.Settings) }
    Scaffold(
        topBar = {
            if (easy) {
                EasyTopBar(stringResource(R.string.tab_now), EasyTone.PALE) { EasyIcon(R.drawable.ic_tune, stringResource(R.string.cd_settings), openSettings) }
            } else {
                TabTopBar(stringResource(R.string.tab_now), openSettings, flood = true)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        // A list keeps its place when something is added above it: started early, it would open below the book in hand.
        if (!state.loaded) return@Scaffold
        val open = { id: BookId -> navigator.push(Route.Reader(id)) }
        val listen = { id: BookId -> navigator.push(Route.Reader(id, listen = true)) }
        if (easy) {
            val place = Modifier.padding(padding)
            when (val hero = state.hero) {
                null -> EasyEmpty(state.importing, importBook, place)
                else -> EasyNow(
                    hero, state.hasVoices,
                    onOpen = { open(hero.book.id) },
                    onListen = { listen(hero.book.id) },
                    onRead = { open(hero.book.id) },
                    onPause = vm::pause,
                    onGetVoices = { navigator.push(Route.Models) },
                    place,
                )
            }
            return@Scaffold
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (state.isEmpty) item(key = "empty") { NowEmptyState(state.importing, importBook) }
            state.hero?.let { hero ->
                item(key = "hero") {
                    NowHero(
                        hero,
                        onOpen = { open(hero.book.id) },
                        onListen = { listen(hero.book.id) },
                        onRead = { open(hero.book.id) },
                        onPause = vm::pause,
                        onResume = vm::resume,
                    )
                }
            }
            if (!state.hasVoices) item(key = "no-voices") { NoVoicesStrip(onGetVoices = { navigator.push(Route.Models) }) }
            item(key = "goal") { GoalLine(state.goal, onEdit = { editingGoal = true }) }
            if (state.desk.isNotEmpty()) item(key = "desk") { DeskCovers(state.desk, onOpen = open) }
        }
    }

    if (editingGoal) {
        DailyGoalSheet(
            minutes = state.dailyGoalMinutes,
            onChange = vm::setGoal,
            onDismiss = { editingGoal = false },
        )
    }
}

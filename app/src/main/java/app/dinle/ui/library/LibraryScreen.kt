package app.dinle.ui.library

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dinle.AppContainer
import app.dinle.R
import app.dinle.core.cover.CoverSeed
import app.dinle.core.model.BookId
import app.dinle.data.LibraryViewMode
import app.dinle.importer.BatchOutcome
import app.dinle.ui.common.BOOK_IMPORT_TYPES
import app.dinle.ui.common.ConfirmRemoveDialog
import app.dinle.ui.common.NoVoicesStrip
import app.dinle.ui.common.bleed
import app.dinle.ui.common.messageRes
import app.dinle.ui.common.screenMargin
import app.dinle.ui.easy.EasyEmpty
import app.dinle.ui.easy.EasyIcon
import app.dinle.ui.easy.EasyTiles
import app.dinle.ui.easy.EasyTone
import app.dinle.ui.easy.EasyTopBar
import app.dinle.ui.nav.Navigator
import app.dinle.ui.nav.Route
import app.dinle.ui.theme.StatusBarOnFlood

/** Under the last row. */
private val LIST_END = 24.dp

/** From here on a cover's words need more than a third of a phone's width. */
internal const val TWO_COLUMN_FONT_SCALE = 1.5f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    container: AppContainer,
    navigator: Navigator,
    /** v1.9.0 spec §6: Easy view's tiles; search, adding and a book's options are the same. */
    easy: Boolean = false,
) {
    val vm: LibraryViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                LibraryViewModel(
                    container.bookRepository, container.positionRepository,
                    container.shelfRepository, container.settingsRepository,
                    container.epubImporter,
                    container.modelRepository.observeModels(),
                    container.playback,
                    container.batchImporter,
                    container.importLedger.folder,
                    container::seedOf,
                )
            }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments(), vm::import)
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> uri?.let(vm::linkFolder) }
    var addSheet by rememberSaveable { mutableStateOf(false) }
    val addBook = { if (!state.importing) addSheet = true }

    var searching by rememberSaveable { mutableStateOf(false) }
    // Ids as strings: rememberSaveable keeps them across process death without a custom Saver.
    var optionsFor by rememberSaveable { mutableStateOf<String?>(null) }
    var removeId by rememberSaveable { mutableStateOf<String?>(null) }
    // v1.3: the pending book whose link sheet is open.
    var pendingFor by rememberSaveable { mutableStateOf<String?>(null) }
    var shelfManager by rememberSaveable { mutableStateOf(false) }
    var focusCreate by rememberSaveable { mutableStateOf(false) }

    // Easy view has no filters: one left on in Full view would hide books with nothing on the screen to say so.
    LaunchedEffect(easy) { if (easy) vm.showAll() }

    val closeSearch = {
        vm.setSearchText("")
        searching = false
    }
    val openShelfManager = { create: Boolean ->
        vm.clearShelfError()
        focusCreate = create
        shelfManager = true
    }
    // v1.3 spec §4.2: a pending book has no EPUB to read, so a tap offers to link one instead of opening the reader.
    val openBook = { item: LibraryItem ->
        if (item.epubMissing) pendingFor = item.book.id.value else navigator.push(Route.Reader(item.book.id))
    }

    // Declared after MainShell's handler, so while searching back closes search before it switches tabs.
    BackHandler(enabled = searching) { closeSearch() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(
            when (message) {
                LibraryMessage.Duplicate -> resources.getString(R.string.library_duplicate)
                is LibraryMessage.ImportFailed -> resources.getString(R.string.library_import_failed, message.detail)
                is LibraryMessage.PdfRejected -> resources.getString(message.reason.messageRes())
                LibraryMessage.Linked -> resources.getString(R.string.pending_link_done)
            },
        )
        vm.messageShown()
    }

    StatusBarOnFlood(false)
    Scaffold(
        topBar = {
            if (easy && !searching) {
                EasyTopBar(stringResource(R.string.library_title), EasyTone.PLAIN) {
                    if (state.totalBooks > 0) EasyIcon(R.drawable.ic_search, stringResource(R.string.library_search), { searching = true })
                    EasyIcon(R.drawable.ic_add, stringResource(R.string.library_add_book), addBook, enabled = !state.importing)
                    EasyIcon(R.drawable.ic_tune, stringResource(R.string.cd_settings), { navigator.push(Route.Settings) })
                }
            } else {
                LibraryTopBar(
                    searching = searching,
                    searchText = state.query.text,
                    viewMode = state.viewMode,
                    importing = state.importing,
                    hasBooks = state.totalBooks > 0,
                    onOpenSearch = { searching = true },
                    onSearchText = vm::setSearchText,
                    onCloseSearch = closeSearch,
                    onToggleView = {
                        vm.setViewMode(if (state.viewMode == LibraryViewMode.SPINES) LibraryViewMode.COVERS else LibraryViewMode.SPINES)
                    },
                    onAdd = addBook,
                    onSettings = { navigator.push(Route.Settings) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        // Before that it would be an empty shelf, for a moment.
        if (!state.loaded) return@Scaffold
        val banner: (@Composable () -> Unit)? = if (state.hasVoices) {
            null
        } else {
            { NoVoicesStrip(onGetVoices = { navigator.push(Route.Models) }) }
        }
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.totalBooks > 0 && !easy) {
                FilterTabs(
                    query = state.query,
                    shelves = state.shelves,
                    onAll = vm::showAll,
                    onStatus = vm::setStatusFilter,
                    onShelf = vm::toggleShelfFilter,
                    onNewShelf = { openShelfManager(true) },
                    onManageShelves = { openShelfManager(false) },
                )
            }
            state.batch?.let { ImportProgressBar(it, onStop = vm::stopBatch) }
            Box(Modifier.weight(1f)) {
                when {
                    easy && state.totalBooks == 0 -> EasyEmpty(state.importing, addBook)
                    easy && state.items.isNotEmpty() -> EasyTiles(state.items, state.seeds, openBook, onOptions = { optionsFor = it.book.id.value })
                    state.totalBooks == 0 || state.items.isEmpty() -> MessageColumn(banner) {
                        if (state.totalBooks == 0) EmptyShelf(state.importing, addBook) else NoResults()
                    }
                    state.viewMode == LibraryViewMode.SPINES -> SpineShelf(
                        items = state.items,
                        contentPadding = PaddingValues(top = if (banner == null) 16.dp else 0.dp, bottom = LIST_END),
                        header = banner,
                        onOpen = openBook,
                        onOptions = { optionsFor = it.book.id.value },
                    )
                    else -> CoverGrid(
                        items = state.items,
                        seeds = state.seeds,
                        header = banner,
                        onOpen = openBook,
                        onOptions = { optionsFor = it.book.id.value },
                    )
                }
            }
        }
    }

    if (addSheet) {
        // Closed first: the picker, the progress or the result takes the sheet's place.
        val then = { action: () -> Unit ->
            addSheet = false
            action()
        }
        AddBookSheet(
            folder = state.linkedFolder?.name,
            onFiles = { then { filePicker.launch(BOOK_IMPORT_TYPES) } },
            onPickFolder = { then { folderPicker.launch(null) } },
            onSync = { then(vm::syncFolder) },
            onUnlink = { then(vm::unlinkFolder) },
            onDismiss = { addSheet = false },
        )
    }

    when (val outcome = state.batchOutcome) {
        is BatchOutcome.Finished -> ImportSummarySheet(outcome.summary, onDismiss = vm::batchOutcomeShown)
        BatchOutcome.FolderUnavailable -> FolderUnavailableDialog(
            onPickFolder = {
                vm.batchOutcomeShown()
                folderPicker.launch(null)
            },
            onDismiss = vm::batchOutcomeShown,
        )
        null -> Unit
    }

    // Looked up in the whole library, so changing the status under an active filter does not close the sheet.
    state.library.firstOrNull { it.book.id.value == optionsFor }?.let { item ->
        BookOptionsSheet(
            item = item,
            shelves = state.shelves,
            onDismiss = { optionsFor = null },
            onOpen = {
                optionsFor = null
                openBook(item)
            },
            onStatus = { vm.setStatus(item.book.id, it) },
            onShelves = { vm.setBookShelves(item.book.id, it) },
            onNewShelf = {
                optionsFor = null
                openShelfManager(true)
            },
            onLanguage = { vm.setLanguage(item.book.id, it) },
            onRemove = {
                optionsFor = null
                removeId = item.book.id.value
            },
        )
    }

    if (shelfManager) {
        ShelfManagerSheet(
            shelves = state.shelves,
            counts = state.shelfCounts,
            error = state.shelfError,
            focusCreate = focusCreate,
            onDismiss = {
                shelfManager = false
                vm.clearShelfError()
            },
            onCreate = vm::createShelf,
            onRename = vm::renameShelf,
            onDelete = vm::deleteShelf,
            onEditStarted = vm::clearShelfError,
        )
    }

    state.library.firstOrNull { it.book.id.value == removeId }?.let { item ->
        val confirm = {
            removeId = null
            vm.delete(item.book.id)
        }
        if (item.epubMissing) {
            // Spec §4.4: say what happens to a pending book's quotes and rules.
            PendingDeleteDialog(onConfirm = confirm, onDismiss = { removeId = null })
        } else {
            ConfirmRemoveDialog(
                title = stringResource(R.string.dialog_remove_title, item.book.title),
                body = stringResource(R.string.library_remove_body),
                onConfirm = confirm,
                onDismiss = { removeId = null },
            )
        }
    }

    pendingFor?.let { id ->
        PendingBookSheet(
            container = container,
            bookId = BookId(id),
            onDismiss = { pendingFor = null },
            onLinked = {
                pendingFor = null
                vm.linked()
            },
        )
    }
}

@Composable
private fun CoverGrid(
    items: List<LibraryItem>,
    seeds: Map<BookId, CoverSeed>,
    header: (@Composable () -> Unit)?,
    onOpen: (LibraryItem) -> Unit,
    onOptions: (LibraryItem) -> Unit,
) {
    val margin = screenMargin()
    val narrowest = if (LocalDensity.current.fontScale >= TWO_COLUMN_FONT_SCALE) 136.dp else 96.dp
    LazyVerticalGrid(
        columns = GridCells.Adaptive(narrowest),
        modifier = Modifier.fillMaxSize(),
        // No room is added between rows: each book already ends with its options button's.
        contentPadding = PaddingValues(start = margin, end = margin, top = if (header == null) 16.dp else 0.dp, bottom = LIST_END),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.bleed(margin).padding(bottom = 16.dp)) { header() } }
        }
        items(items, key = { it.book.id.value }) { item ->
            BookCard(item, onOpen = { onOpen(item) }, onOptions = { onOptions(item) }, seed = seeds[item.book.id])
        }
    }
}

/** The empty and no-results states, scrollable so they never clip at large font sizes. */
@Composable
private fun MessageColumn(banner: (@Composable () -> Unit)?, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = LIST_END)) {
        banner?.invoke()
        Column(Modifier.fillMaxWidth().padding(horizontal = screenMargin())) { content() }
    }
}

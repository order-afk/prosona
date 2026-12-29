package app.dinle.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dinle.AppContainer
import app.dinle.R
import app.dinle.ui.common.MiniPlayerBar
import app.dinle.ui.common.NameBar
import app.dinle.ui.common.NameBarColors
import app.dinle.ui.easy.EasyBar
import app.dinle.ui.journal.JournalScreen
import app.dinle.ui.library.LibraryScreen
import app.dinle.ui.nav.Navigator
import app.dinle.ui.nav.Route
import app.dinle.ui.now.NowScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * v1.1 §4: the three tabs over one bottom bar, with the mini-player above it on Library and Journal. [tab] and
 * [tabStates] are hoisted above the NavHost (MainActivity), so the reader and back keeps the tab and its scroll.
 * Each tab screen owns its Scaffold and top bar; this one only adds the bottom bar and consumes its height.
 */
@Composable
fun MainShell(
    container: AppContainer,
    navigator: Navigator,
    tab: MainTab,
    onTab: (MainTab) -> Unit,
    tabStates: SaveableStateHolder,
    /** v1.9.0 spec §6: Easy view's screens and tab bar, without a mini-player: Now has the large Pause. */
    easy: Boolean = false,
) {
    val miniPlayer: MiniPlayerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                MiniPlayerViewModel(
                    container.playback,
                    container.bookRepository.observeLibrary(flowOf(emptyMap())),
                    container.positionRepository.observeAll(),
                    container.settingsRepository.settings.map { it.speed }.distinctUntilChanged(),
                )
            }
        },
    )
    val item by miniPlayer.item.collectAsStateWithLifecycle()

    // Back from Library or Journal goes to Now first; back on Now leaves the app.
    BackHandler(enabled = tab != MainTab.NOW) { onTab(MainTab.NOW) }

    Scaffold(
        // The tab screens' own Scaffolds take the status bar; here only the bottom bar's height is reserved.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Column {
                val playing = item
                if (playing != null && tab.showsMiniPlayer && !easy) {
                    MiniPlayerBar(
                        playing,
                        onOpen = { navigator.push(Route.Reader(playing.book.id)) },
                        onPlayPause = miniPlayer::playPause,
                    )
                }
                if (easy) EasyTabBar(tab, onTab) else TabBar(tab, onTab)
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            tabStates.SaveableStateProvider(tab.name) {
                when (tab) {
                    MainTab.NOW -> NowScreen(container, navigator, easy)
                    MainTab.LIBRARY -> LibraryScreen(container, navigator, easy)
                    MainTab.JOURNAL -> JournalScreen(container, navigator, easy)
                }
            }
        }
    }
}

/** v1.9.0 spec §5: the three tabs on the page's own surface, the chosen one marked in the book's colour. */
@Composable
internal fun TabBar(selected: MainTab, onTab: (MainTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    NameBar(
        names = MainTab.entries.map { stringResource(it.label) },
        selected = selected.ordinal,
        onSelect = { onTab(MainTab.entries[it]) },
        colors = NameBarColors(colors.surface, colors.onSurface, colors.onSurfaceVariant, colors.primary, colors.outlineVariant),
        insets = NavigationBarDefaults.windowInsets,
    )
}

private val EASY_TAB_ICONS = mapOf(MainTab.NOW to R.drawable.ic_bookmark, MainTab.LIBRARY to R.drawable.ic_shelf, MainTab.JOURNAL to R.drawable.ic_calendar)

/** The same three tabs in Easy view: each a picture with its name, the chosen one filled. */
@Composable
internal fun EasyTabBar(selected: MainTab, onTab: (MainTab) -> Unit) {
    EasyBar(
        names = MainTab.entries.map { stringResource(it.label) },
        selected = selected.ordinal,
        onSelect = { onTab(MainTab.entries[it]) },
        insets = NavigationBarDefaults.windowInsets,
        icons = MainTab.entries.map { EASY_TAB_ICONS.getValue(it) },
    )
}

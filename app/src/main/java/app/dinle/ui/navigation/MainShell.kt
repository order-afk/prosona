package app.dinle.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dinle.AppContainer
import app.dinle.ui.common.MiniPlayerBar
import app.dinle.ui.common.rememberFittedStyle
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
                if (playing != null && tab.showsMiniPlayer) {
                    MiniPlayerBar(
                        playing,
                        onOpen = { navigator.push(Route.Reader(playing.book.id)) },
                        onPlayPause = miniPlayer::playPause,
                    )
                }
                TabBar(tab, onTab)
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            tabStates.SaveableStateProvider(tab.name) {
                when (tab) {
                    MainTab.NOW -> NowScreen(container, navigator)
                    MainTab.LIBRARY -> LibraryScreen(container, navigator)
                    MainTab.JOURNAL -> JournalScreen(container, navigator)
                }
            }
        }
    }
}

/** The three tabs' names share one size, the largest at which the longest is whole. */
private val TAB_SIDE = 4.dp
private val TAB_MARK = 3.dp

/**
 * v1.9.0 spec §5: names without pictures on the page's own surface, the chosen one marked at the top in the book's colour.
 * The height follows the font scale alone, so switching tabs moves nothing.
 */
@Composable
internal fun TabBar(selected: MainTab, onTab: (MainTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface) {
        Column(Modifier.fillMaxWidth().windowInsetsPadding(NavigationBarDefaults.windowInsets)) {
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val names = MainTab.entries.map { stringResource(it.label) }
                val room = constraints.maxWidth / MainTab.entries.size - with(LocalDensity.current) { (TAB_SIDE * 2).roundToPx() }
                // Measured in the heavier weight, so a name keeps its size when it is chosen.
                val style = rememberFittedStyle(names, MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold), room)
                Row(Modifier.fillMaxWidth().selectableGroup()) {
                    MainTab.entries.forEachIndexed { i, tab ->
                        val chosen = tab == selected
                        Box(
                            Modifier
                                .weight(1f)
                                .selectable(selected = chosen, role = Role.Tab, onClick = { onTab(tab) })
                                .drawBehind { if (chosen) drawRect(colors.primary, size = Size(size.width, TAB_MARK.toPx())) }
                                .heightIn(min = 64.dp)
                                .padding(horizontal = TAB_SIDE),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                names[i],
                                style = if (chosen) style else style.copy(fontWeight = FontWeight.Medium),
                                color = if (chosen) colors.onSurface else colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

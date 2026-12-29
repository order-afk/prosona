package app.dinle.ui.easy

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.tts.SleepTimer
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.reader.LARGE_FONT_SCALE
import app.dinle.ui.reader.StageState
import app.dinle.ui.reader.VoiceChoice

private val ROW_LEAST = 68.dp
private val ROW_AIR = 8.dp

/** Easy view's More (v1.9.0 spec §6): what Listen has no button for, as six large rows that fill the screen. */
@Composable
internal fun EasyMore(
    state: StageState,
    quoted: Boolean,
    actions: EasyReaderActions,
    insets: WindowInsets,
    onBack: () -> Unit,
    onContents: () -> Unit,
    onVoices: () -> Unit,
    onText: () -> Unit,
) {
    val sentence = state.canActOnSentence
    val rows: List<@Composable (Modifier) -> Unit> = listOf(
        { EasyRow(stringResource(R.string.reader_contents), R.drawable.ic_toc, onContents, it) },
        {
            // Done, the row says so, and a second press takes it back.
            EasyRow(
                stringResource(if (state.bookmarked) R.string.bookmark_added else R.string.sentence_bookmark_add),
                if (state.bookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                actions.stage.onToggleBookmark, it, sentence, stringResource(R.string.sentence_bookmark_remove).takeIf { _ -> state.bookmarked },
            )
        },
        {
            EasyRow(
                stringResource(if (quoted) R.string.easy_sentence_saved else R.string.easy_save_sentence),
                if (quoted) R.drawable.ic_check else R.drawable.ic_format_quote,
                actions.onToggleQuote, it, sentence, stringResource(R.string.sentence_quote_remove).takeIf { _ -> quoted },
            )
        },
        { EasyRow(stringResource(R.string.easy_change_voice), R.drawable.ic_volume_up, onVoices, it) },
        { EasyRow(stringResource(R.string.reader_text_and_theme), R.drawable.ic_text_format, onText, it) },
        { EasyRow(stringResource(R.string.easy_to_full), R.drawable.ic_view_full, actions.onFullView, it) },
    )
    EasyPageFrame(stringResource(R.string.easy_more), insets, onBack) { FillRows(rows) }
}

/** The screen shared out between [rows], two beside each other on a phone on its side. A row grows with its words, and then they scroll. */
@Composable
private fun FillRows(rows: List<@Composable (Modifier) -> Unit>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val lines = rows.chunked(if (easyWide()) 2 else 1)
        val height = with(LocalDensity.current) {
            // Whole pixels, rounded down: rounded up they would add up to a screen that scrolls by a hair.
            val share = ((constraints.maxHeight - EASY_GAP.roundToPx() * (lines.size - 1)) / lines.size).toDp()
            maxOf(ROW_LEAST, share)
        }
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(EASY_GAP)) {
            for (line in lines) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
                for (row in line) row(Modifier.weight(1f).heightIn(min = height))
            }
        }
    }
}

/** When the voice stops by itself. A choice is made and the page is gone. */
@Composable
internal fun EasySleep(timer: SleepTimer?, insets: WindowInsets, onBack: () -> Unit, onPick: (SleepTimer?) -> Unit) {
    val choices: List<SleepTimer?> = listOf(null) + EASY_SLEEP_MINUTES.map(SleepTimer::Minutes) + SleepTimer.EndOfChapter
    EasyPageFrame(stringResource(R.string.listening_sleep), insets, onBack) {
        FillRows(
            choices.map { choice ->
                { place ->
                    val word = when (choice) {
                        null -> stringResource(R.string.sleep_off)
                        is SleepTimer.Minutes -> pluralStringResource(R.plurals.sleep_minutes, choice.minutes, choice.minutes)
                        SleepTimer.EndOfChapter -> stringResource(R.string.sleep_end_of_chapter)
                    }
                    EasyChoice(word, timer == choice, place) { onPick(choice) }
                }
            },
            Modifier.selectableGroup(),
        )
    }
}

/** A few of the Listening sheet's own, far enough apart to choose between. */
private val EASY_SLEEP_MINUTES = listOf(15, 30, 60)

/** The voices that can read this book. A press is heard at once, so the page stays for the next one. */
@Composable
internal fun EasyVoices(voice: VoiceChoice?, insets: WindowInsets, onBack: () -> Unit, onPick: (Int) -> Unit, onGetVoices: () -> Unit) {
    EasyPageFrame(stringResource(R.string.easy_change_voice), insets, onBack) {
        LazyColumn(Modifier.fillMaxSize().selectableGroup(), verticalArrangement = Arrangement.spacedBy(EASY_GAP)) {
            if (voice != null) items(voice.count) { id -> EasyChoice(stringResource(R.string.voice_number, id), id == voice.current, Modifier.fillMaxWidth()) { onPick(id) } }
            item { EasyRow(stringResource(R.string.action_get_voices), R.drawable.ic_add, onGetVoices, Modifier.fillMaxWidth().heightIn(min = ROW_LEAST)) }
        }
    }
}

@Composable
private fun EasyPageFrame(title: String, insets: WindowInsets, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        EasyTopBar(title, EasyTone.PLAIN, insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal), onBack)
        Box(Modifier.weight(1f).windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) { content() }
    }
}

/** A pale row with a picture and a word, or two lines of them. */
@Composable
private fun EasyRow(
    word: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean = true,
    /** What the press does, where the row's words say how things stand. */
    clickLabel: String? = null,
) {
    Row(
        modifier
            .background(EasyTone.PALE.ground())
            .clickable(enabled = enabled, onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else EASY_DISABLED)
            .padding(horizontal = 24.dp, vertical = ROW_AIR),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = EasyTone.PALE.ink(), modifier = Modifier.size(38.dp))
        WholeWordText(word, rowStyle().copy(color = MaterialTheme.colorScheme.onSurface), Modifier.weight(1f), maxLines = 2, whole = true)
    }
}

/** One of several, the chosen one filled with the page's ink and ticked. */
@Composable
private fun EasyChoice(word: String, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .background(if (chosen) colors.onSurface else EasyTone.PALE.ground())
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = ROW_LEAST)
            .padding(horizontal = 24.dp, vertical = ROW_AIR),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val ink = if (chosen) colors.surface else colors.onSurface
        WholeWordText(word, rowStyle().copy(color = ink), Modifier.weight(1f), maxLines = 2, whole = true)
        if (chosen) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = ink, modifier = Modifier.size(32.dp))
    }
}

@Composable
@ReadOnlyComposable
private fun rowStyle(): TextStyle = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) easyStyle(20, 25) else easyStyle(24, 30)

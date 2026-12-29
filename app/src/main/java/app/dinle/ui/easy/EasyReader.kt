package app.dinle.ui.easy

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.tts.PlaybackError
import app.dinle.core.tts.PlaybackStatus
import app.dinle.core.tts.SleepTimer
import app.dinle.data.EASY_TEXT_SP
import app.dinle.data.Settings
import app.dinle.ui.common.BookDirection
import app.dinle.ui.common.MediaDirection
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.isRtl
import app.dinle.ui.common.readInLayoutDirection
import app.dinle.ui.reader.ManualHold
import app.dinle.ui.reader.ReaderMode
import app.dinle.ui.reader.StageActions
import app.dinle.ui.reader.StageState
import app.dinle.ui.reader.VoiceChoice
import app.dinle.ui.reader.blockTouches
import app.dinle.ui.reader.playbackErrorMessage
import app.dinle.ui.reader.readerModeNames
import app.dinle.ui.reader.shownError

/** What a touch in Easy view's reader asks for, beside what the Listen stage's own [StageActions] do. */
internal class EasyReaderActions(
    val stage: StageActions,
    val onBack: () -> Unit,
    val onMode: (ReaderMode) -> Unit,
    /** Read's Back and Forward: a page. */
    val onTurn: (delta: Int) -> Unit,
    /** One of [app.dinle.data.EASY_TEXT_SP]'s steps smaller or larger. */
    val onTextSize: (steps: Int) -> Unit,
    val onSpeed: (Float) -> Unit,
    val onSleep: (SleepTimer?) -> Unit,
    val onVoice: (Int) -> Unit,
    val onToggleQuote: () -> Unit,
    val onOpenText: () -> Unit,
    val onFullView: () -> Unit,
)

/** A page over the whole reader, opened from Listen. */
private enum class EasyPage { MORE, SLEEP, VOICES }

/** How much of a phone on its side the buttons take; the text or the large Pause has the rest. */
private const val SIDE_SHARE = 0.44f

private val TEXT_BAR = 64.dp

/** Sync's and Read's buttons with the bar over them: one height, so that a change of mode never moves the text. */
@Composable
private fun controlsHeight(): Dp = if (easyTall()) 140.dp else 112.dp

/**
 * Easy view's reader (v1.9.0 spec §6): Listen, Sync and Read as three plain screens over the same ViewModel as Full view's.
 * The bars never hide and never cover the text. [text] is the page itself; under Listen it stays composed, as in Full view,
 * so that Play still starts from it and a change of mode finds it where it was.
 */
@Composable
internal fun EasyReader(
    mode: ReaderMode,
    state: StageState?,
    actions: EasyReaderActions,
    voice: VoiceChoice?,
    quoted: Boolean,
    brightnessHold: ManualHold,
    insets: WindowInsets,
    text: @Composable () -> Unit,
) {
    var page by rememberSaveable { mutableStateOf<EasyPage?>(null) }
    val shown = page.takeIf { mode == ReaderMode.LISTEN && state != null }
    BackHandler(enabled = shown != null) { page = if (page == EasyPage.VOICES) EasyPage.MORE else null }
    val wide = easyWide()
    val top = insets.only(WindowInsetsSides.Top + if (wide) WindowInsetsSides.Start else WindowInsetsSides.Horizontal)
    val bottom = insets.only(WindowInsetsSides.Bottom + if (wide) WindowInsetsSides.End else WindowInsetsSides.Horizontal)
    val names = readerModeNames()
    val modes = @Composable { EasyBar(names, mode.ordinal, { actions.onMode(ReaderMode.entries[it]) }, bottom, label = stringResource(R.string.cd_reader_modes)) }
    val listening = state?.takeIf { mode == ReaderMode.LISTEN }
    val listen = @Composable { it: StageState ->
        EasyListen(it, actions, brightnessHold, top, onSleep = { page = EasyPage.SLEEP }, onMore = { page = EasyPage.MORE }, Modifier.blockTouches(), modes.takeIf { wide }, insets)
    }
    val silent = Modifier.clearAndSetSemantics {}
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxSize().then(if (shown != null) silent else Modifier)) {
            Box(Modifier.weight(1f)) {
                Box(Modifier.fillMaxSize().then(if (listening != null) silent else Modifier)) {
                    if (wide) TextBeside(mode, state, actions, insets, modes, text, covered = listening != null) else TextStacked(mode, state, actions, top, text, covered = listening != null)
                }
                if (listening != null) listen(listening)
            }
            if (!wide) modes()
        }
        if (shown != null && state != null) {
            val close = { page = null }
            // A sheet takes the page's place, so closing it leads back to Listen.
            val leaving = { action: () -> Unit -> { close(); action() } }
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).blockTouches()) {
                when (shown) {
                    EasyPage.MORE -> EasyMore(state, quoted, actions, insets, onBack = close, onContents = leaving(actions.stage.onOpenContents), onVoices = { page = EasyPage.VOICES }, onText = leaving(actions.onOpenText))
                    EasyPage.SLEEP -> EasySleep(state.listen.sleepTimer, insets, onBack = close, onPick = { actions.onSleep(it); close() })
                    EasyPage.VOICES -> EasyVoices(voice, insets, onBack = { page = EasyPage.MORE }, actions.onVoice, onGetVoices = leaving(actions.stage.onOpenModels))
                }
            }
        }
    }
}

@Composable
private fun TextStacked(mode: ReaderMode, state: StageState?, actions: EasyReaderActions, insets: WindowInsets, text: @Composable () -> Unit, covered: Boolean) {
    Column(Modifier.fillMaxSize()) {
        TextBar(state, actions, Modifier.windowInsetsPadding(insets), covered)
        TextWithError(mode, state, Modifier.weight(1f).windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal)), text)
        TextControls(mode, state, actions, Modifier.fillMaxWidth().height(controlsHeight()), covered)
    }
}

/** A phone on its side: the page has the height, the buttons stand beside it. */
@Composable
private fun TextBeside(
    mode: ReaderMode,
    state: StageState?,
    actions: EasyReaderActions,
    insets: WindowInsets,
    modes: @Composable () -> Unit,
    text: @Composable () -> Unit,
    covered: Boolean,
) {
    Row(Modifier.fillMaxSize()) {
        TextWithError(mode, state, Modifier.weight(1f - SIDE_SHARE).fillMaxHeight().windowInsetsPadding(insets.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)), text)
        Column(Modifier.weight(SIDE_SHARE).fillMaxHeight()) {
            TextBar(state, actions, Modifier.windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.End)), covered)
            TextControls(mode, state, actions, Modifier.fillMaxWidth().weight(1f).windowInsetsPadding(insets.only(WindowInsetsSides.End)), covered)
            if (!covered) modes()
        }
    }
}

/** Why the voice stopped, over the foot of the page: it must not push the text about. */
@Composable
private fun TextWithError(mode: ReaderMode, state: StageState?, modifier: Modifier, text: @Composable () -> Unit) {
    val error = state?.listen?.let(::shownError)?.takeIf { mode == ReaderMode.SYNC }
    Box(modifier) {
        text()
        if (error != null) {
            val colors = MaterialTheme.colorScheme
            WholeWordText(
                stringResource(playbackErrorMessage(error.error)),
                easyStyle(18, 24, FontWeight.SemiBold).copy(color = colors.inverseOnSurface),
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(colors.inverseSurface).padding(horizontal = EASY_MARGIN, vertical = 12.dp),
            )
        }
    }
}

/** Back, and the size of the text: a small A and a large one. [covered] by Listen it only keeps its place. */
@Composable
private fun TextBar(state: StageState?, actions: EasyReaderActions, modifier: Modifier, covered: Boolean) {
    if (covered) return Spacer(modifier.height(TEXT_BAR))
    val size = state?.settings?.easyTextSp ?: Settings.DEFAULT_EASY_TEXT_SP
    Row(
        modifier.fillMaxWidth().height(TEXT_BAR).padding(start = EASY_MARGIN - EASY_ICON_OVERHANG, end = EASY_MARGIN),
        horizontalArrangement = Arrangement.spacedBy(EASY_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EasyIcon(R.drawable.ic_arrow_back, stringResource(R.string.action_back), actions.onBack)
        Spacer(Modifier.weight(1f))
        SizeButton(19, R.string.cd_text_smaller, size > EASY_TEXT_SP.first) { actions.onTextSize(-1) }
        SizeButton(32, R.string.cd_text_larger, size < EASY_TEXT_SP.last) { actions.onTextSize(+1) }
    }
}

@Composable
private fun SizeButton(letter: Int, @StringRes says: Int, enabled: Boolean, onClick: () -> Unit) {
    val description = stringResource(says)
    // The letter is a picture here: it stays the size it is drawn, whatever the font scale.
    val sp = with(LocalDensity.current) { letter.dp.toSp() }
    Box(
        Modifier
            .size(60.dp, 56.dp)
            .background(EasyTone.PALE.ground())
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                if (enabled) onClick { onClick(); true } else disabled()
            }
            .alpha(if (enabled) 1f else EASY_DISABLED),
        contentAlignment = Alignment.Center,
    ) { Text("A", style = easyStyle(20, 24).copy(fontSize = sp, lineHeight = sp * 1.2f), color = MaterialTheme.colorScheme.onSurface) }
}

/** Sync: Back, the large Pause and Forward, a sentence each, under the chapter's bar. Read: Back and the large Forward, a page each. */
@Composable
private fun TextControls(mode: ReaderMode, state: StageState?, actions: EasyReaderActions, modifier: Modifier, covered: Boolean) {
    if (state == null || covered) return Spacer(modifier)
    if (mode == ReaderMode.READ) {
        // The pages turn in the book's direction, and the buttons stand on the side they lead to.
        BookDirection(state.book.language.isRtl) {
            val names = listOf(stringResource(R.string.easy_previous), stringResource(R.string.easy_next))
            Row(modifier.readInLayoutDirection(), horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
                EasyArea(names[0], R.drawable.ic_chevron_left, { actions.onTurn(-1) }, Modifier.weight(1f).fillMaxHeight(), clickLabel = stringResource(R.string.cd_page_previous))
                EasyArea(names[1], R.drawable.ic_chevron_right, { actions.onTurn(+1) }, Modifier.weight(1.6f).fillMaxHeight(), EasyTone.MAIN, iconSize = 60, clickLabel = stringResource(R.string.cd_page_next))
            }
        }
    } else {
        Column(modifier) {
            EasyProgress(state, 8.dp)
            MediaDirection {
                Row(Modifier.fillMaxWidth().weight(1f).readInLayoutDirection(), horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
                    EasySkip(state, actions, -1, Modifier.weight(1f).fillMaxHeight(), iconSize = 44, style = easyStyle(20, 24))
                    EasyPlay(state, actions, Modifier.weight(1.5f).fillMaxHeight(), iconSize = 56, style = easyStyle(24, 29))
                    EasySkip(state, actions, +1, Modifier.weight(1f).fillMaxHeight(), iconSize = 44, style = easyStyle(20, 24))
                }
            }
        }
    }
}

/** The chapter's progress as a plain bar: time heard, so it fills from the left in every UI. The words beside it say it. */
@Composable
internal fun EasyProgress(state: StageState, height: Dp) {
    val colors = MaterialTheme.colorScheme
    MediaDirection { ThinBar(state.progress ?: 0f, height, colors.onSurface, colors.surfaceContainerHighest) }
}

/** The large coloured button of Listen and Sync: pause, play, or get the voice that is missing. */
@Composable
internal fun EasyPlay(state: StageState, actions: EasyReaderActions, modifier: Modifier, iconSize: Int, style: TextStyle) {
    val listen = state.listen
    val haptic = rememberTransportHaptic()
    if (shownError(listen)?.error == PlaybackError.NO_MODEL) {
        EasyArea(stringResource(R.string.action_get_voices), R.drawable.ic_volume_up, actions.stage.onOpenModels, modifier, EasyTone.MAIN, iconSize, style)
        return
    }
    val preparing = listen.status == PlaybackStatus.PREPARING || listen.status == PlaybackStatus.BUFFERING
    EasyArea(
        // Not Listen: that is a mode's name here, one bar below.
        stringResource(if (listen.active) R.string.cd_pause else R.string.cd_play),
        if (listen.active) R.drawable.ic_pause else R.drawable.ic_play,
        { haptic(); actions.stage.onPlayPause() },
        modifier, EasyTone.MAIN, iconSize, style,
        busy = if (preparing) stringResource(R.string.state_preparing_audio) else null,
    )
}

/** One sentence back or forward. Both words share the size of the longer one. */
@Composable
internal fun EasySkip(state: StageState, actions: EasyReaderActions, delta: Int, modifier: Modifier, iconSize: Int, style: TextStyle) {
    val names = listOf(stringResource(R.string.easy_previous), stringResource(R.string.easy_next))
    val haptic = rememberTransportHaptic()
    EasyArea(
        if (delta < 0) names[0] else names[1],
        if (delta < 0) R.drawable.ic_skip_previous else R.drawable.ic_skip_next,
        { haptic(); actions.stage.onSkip(delta) },
        modifier, EasyTone.PALE, iconSize, style, match = names,
        enabled = state.listen.engaged,
        clickLabel = stringResource(if (delta < 0) R.string.cd_previous_sentence else R.string.cd_next_sentence),
    )
}

@Composable
private fun rememberTransportHaptic(): () -> Unit {
    val view = LocalView.current
    return remember(view) { { val _ = view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK) } }
}

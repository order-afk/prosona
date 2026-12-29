package app.dinle.ui.easy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.MediaDirection
import app.dinle.ui.common.WholeWordText
import app.dinle.ui.common.forBookText
import app.dinle.ui.common.forFigures
import app.dinle.ui.common.minutesText
import app.dinle.ui.common.readInLayoutDirection
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.reader.BrightnessControls
import app.dinle.ui.reader.LevelBar
import app.dinle.ui.reader.ManualHold
import app.dinle.ui.reader.SPEED_RANGE
import app.dinle.ui.reader.StageState
import app.dinle.ui.reader.SunIcon
import app.dinle.ui.reader.SunToggle
import app.dinle.ui.reader.playbackErrorMessage
import app.dinle.ui.reader.rememberBrightnessTouch
import app.dinle.ui.reader.shownError
import app.dinle.ui.reader.sleepDescription
import app.dinle.ui.reader.sleepLabel
import app.dinle.ui.reader.speedLabel
import app.dinle.ui.theme.TABULAR_NUMS
import kotlin.math.roundToInt

/** A message about the voice gets smaller rather than push the buttons off a small screen. */
internal const val LINE_MOST = 3

/** What takes the row of four's place while it is being set. */
private enum class EasyPanel { SPEED, BRIGHTNESS }

/**
 * Easy view's Listen (v1.9.0 spec §6): the book and the time left, the large Pause, Back and Forward, and a row of four:
 * speed, sleep, brightness and everything else. [modes]: the mode bar, which on a phone on its side stands under the
 * buttons instead of under the whole screen.
 */
@Composable
internal fun EasyListen(
    state: StageState,
    actions: EasyReaderActions,
    brightnessHold: ManualHold,
    top: WindowInsets,
    onSleep: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    modes: (@Composable () -> Unit)? = null,
    insets: WindowInsets = top,
) {
    var panel by rememberSaveable { mutableStateOf<EasyPanel?>(null) }
    BackHandler(enabled = panel != null) { panel = null }
    val tall = easyTall()
    val pause = @Composable { EasyPlay(state, actions, Modifier.fillMaxSize(), iconSize = 118, style = if (tall) easyStyle(38, 46) else easyStyle(32, 38)) }
    val skips = @Composable { place: Modifier ->
        MediaDirection {
            Row(place.readInLayoutDirection(), horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
                for (delta in listOf(-1, +1)) EasySkip(state, actions, delta, Modifier.weight(1f).fillMaxHeight(), iconSize = 52, style = easyStyle(24, 29))
            }
        }
    }
    val four = @Composable {
        Box(Modifier.fillMaxWidth().height(if (tall) 86.dp else 68.dp).background(EasyTone.PLAIN.ground())) {
            when (panel) {
                EasyPanel.SPEED -> SpeedPanel(state.settings.speed, actions.onSpeed) { panel = null }
                EasyPanel.BRIGHTNESS -> BrightnessPanel(state, actions, brightnessHold) { panel = null }
                null -> FourButtons(state, onSpeed = { panel = EasyPanel.SPEED }, onSleep, onBrightness = { panel = EasyPanel.BRIGHTNESS }, onMore)
            }
        }
    }
    val ground = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
    if (modes != null) {
        Row(ground) {
            EasyFill(least = 96.dp, Modifier.weight(1f), above = { ListenTop(state, actions, top) }) { pause() }
            Column(Modifier.weight(0.8f).fillMaxHeight()) {
                skips(Modifier.fillMaxWidth().weight(1f).padding(start = EASY_GAP).windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.End)))
                Box(Modifier.windowInsetsPadding(insets.only(WindowInsetsSides.End))) { four() }
                modes()
            }
        }
    } else {
        EasyFill(
            least = 104.dp,
            ground,
            above = { ListenTop(state, actions, top) },
            below = {
                skips(Modifier.fillMaxWidth().height(if (easyRoomy()) 142.dp else 104.dp).padding(vertical = EASY_GAP))
                four()
            },
        ) { pause() }
    }
}

/** Back, the listening settings, the book and the time left. On a short screen one bar holds it all. */
@Composable
private fun ListenTop(state: StageState, actions: EasyReaderActions, insets: WindowInsets) {
    val error = shownError(state.listen)
    val line = when {
        error != null -> stringResource(playbackErrorMessage(error.error))
        else -> state.minutesLeft?.let { stringResource(R.string.now_left_chapter, minutesText(it)) }
    }
    val back = @Composable { EasyIcon(R.drawable.ic_arrow_back, stringResource(R.string.action_back), actions.onBack) }
    val tune = @Composable { EasyIcon(R.drawable.ic_tune, stringResource(R.string.listening_title), actions.stage.onOpenListening) }
    val bar = Modifier.fillMaxWidth().background(EasyTone.PALE.ground()).windowInsetsPadding(insets).padding(horizontal = EASY_MARGIN - EASY_ICON_OVERHANG)
    if (easyTall()) {
        Row(bar.padding(top = 4.dp)) {
            back()
            Spacer(Modifier.weight(1f))
            tune()
        }
        EasyBookInfo(state.book, line, coverHeight = 114.dp, Modifier.fillMaxWidth(), alert = error != null)
    } else {
        val ink = MaterialTheme.colorScheme.onSurface
        Row(bar.heightIn(min = 66.dp), verticalAlignment = Alignment.CenterVertically) {
            back()
            Column(Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 6.dp)) {
                Text(state.book.title, style = easyStyle(22, 26).copy(color = ink).forBookText(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (line != null && error == null) WholeWordText(line, easyStyle(16, 21, FontWeight.Medium).copy(color = ink), maxLines = 2, whole = true)
            }
            tune()
        }
        if (line != null && error != null) {
            // Under the bar, where it has the whole width.
            WholeWordText(
                line, easyStyle(17, 23, FontWeight.SemiBold).copy(color = ink),
                Modifier.fillMaxWidth().background(EasyTone.PALE.ground()).windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal)).padding(start = EASY_MARGIN, end = EASY_MARGIN, bottom = 10.dp),
                maxLines = LINE_MOST, whole = true,
            )
        }
    }
    EasyProgress(state, 12.dp)
}

@Composable
private fun FourButtons(state: StageState, onSpeed: () -> Unit, onSleep: () -> Unit, onBrightness: () -> Unit, onMore: () -> Unit) {
    val sleep = sleepLabel(state.listen)
    val names = listOf(
        stringResource(R.string.listening_speed),
        sleep ?: stringResource(R.string.easy_sleep),
        stringResource(R.string.cd_brightness_slider),
        stringResource(R.string.easy_more),
    )
    val speed = speedLabel(state.settings.speed)
    val says = listOf(stringResource(R.string.cd_speed, speed), sleepDescription(state.listen), names[2], names[3])
    val ink = EasyTone.PLAIN.ink()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val style = rememberFittedStyle(names, if (easyTall()) easyStyle(16, 20, FontWeight.SemiBold) else easyStyle(15, 18, FontWeight.SemiBold), constraints.maxWidth / 4 - with(LocalDensity.current) { 8.dp.roundToPx() }, cramped = true)
        Row(Modifier.fillMaxSize()) {
            listOf(onSpeed, onSleep, onBrightness, onMore).forEachIndexed { i, press ->
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(role = Role.Button, onClick = press)
                        .semantics { contentDescription = says[i] }
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(if (easyTall()) 6.dp else 2.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.height(30.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                        when (i) {
                            // A figure in the picture's place, so the size of a picture: the word under it grows with the text.
                            0 -> FittedText(speed, easyStyle(22, 26).copy(color = ink, fontSize = with(LocalDensity.current) { 22.dp.toSp() }, lineHeight = with(LocalDensity.current) { 26.dp.toSp() }, fontFeatureSettings = TABULAR_NUMS).forFigures(), cramped = true)
                            1 -> FourIcon(R.drawable.ic_bedtime, ink)
                            2 -> FourIcon(R.drawable.ic_brightness, ink)
                            else -> FourIcon(R.drawable.ic_more_horiz, ink)
                        }
                    }
                    Text(names[i], style = style, color = ink, maxLines = 1, softWrap = false, modifier = Modifier.clearAndSetSemantics {})
                }
            }
        }
    }
}

@Composable
private fun FourIcon(icon: Int, ink: Color) = Icon(painterResource(icon), contentDescription = null, tint = ink, modifier = Modifier.size(28.dp))

/** Slower, the speed, faster. Every press is heard at once, from the sentence being read. */
@Composable
private fun SpeedPanel(speed: Float, onSpeed: (Float) -> Unit, onClose: () -> Unit) {
    val step = { by: Int -> onSpeed((((speed * 10).roundToInt() + by) / 10f).coerceIn(SPEED_RANGE)) }
    val label = speedLabel(speed)
    PanelRow(onClose) {
        EasyIcon(R.drawable.ic_remove, stringResource(R.string.easy_slower), { step(-1) }, enabled = speed > SPEED_RANGE.start + 0.01f)
        val name = stringResource(R.string.listening_speed)
        FittedText(
            label,
            easyStyle(30, 36).copy(color = EasyTone.PLAIN.ink(), fontFeatureSettings = TABULAR_NUMS, textAlign = TextAlign.Center).forFigures(),
            Modifier.weight(1f).wrapContentWidth().semantics(mergeDescendants = true) {
                contentDescription = "$name $label"
                liveRegion = LiveRegionMode.Polite
            },
            cramped = true,
        )
        EasyIcon(R.drawable.ic_add, stringResource(R.string.easy_faster), { step(+1) }, enabled = speed < SPEED_RANGE.endInclusive - 0.01f)
    }
}

/** The sun, which gives the brightness back to the phone, and the bar. */
@Composable
private fun BrightnessPanel(state: StageState, actions: EasyReaderActions, hold: ManualHold, onClose: () -> Unit) {
    val touch = rememberBrightnessTouch(state.settings, actions.stage.onUpdateSettings, hold)
    val colors = MaterialTheme.colorScheme
    PanelRow(onClose) {
        SunToggle(
            auto = state.settings.brightnessAuto,
            face = SunIcon.face(state.settings.brightnessAuto, hold.held),
            onToggle = {
                hold.drop()
                actions.stage.onUpdateSettings(SunIcon::onTap)
            },
            modifier = Modifier.padding(4.dp),
        )
        LevelBar(
            touch.fraction, stringResource(R.string.cd_brightness_slider), stringResource(R.string.percent_value, BrightnessControls.percent(touch.shown)),
            standing = false, touch::move, touch::release, Modifier.weight(1f), fill = colors.onSurface, track = colors.surfaceContainerHighest,
        )
    }
}

@Composable
private fun PanelRow(onClose: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxSize().padding(horizontal = EASY_MARGIN - EASY_ICON_OVERHANG),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
        EasyIcon(R.drawable.ic_close, stringResource(R.string.action_close), onClose)
    }
}

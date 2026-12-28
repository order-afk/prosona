package app.dinle.ui.reader

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.data.Settings
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.MediaDirection
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.bleed
import app.dinle.ui.common.bleedStart
import app.dinle.ui.common.forBookText
import app.dinle.ui.common.minutesText
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.common.screenMargin
import app.dinle.ui.theme.CoverShape
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.TABULAR_NUMS
import kotlin.math.ceil

/** From this width (dp) on, a cover and the two bars leave the transport and the actions the room they need beside them. */
internal const val LISTEN_STAGE_SIDE_BY_SIDE_FROM_DP: Float = 560f

/** Whether the stage lays the cover beside the controls instead of above them: landscape, in a [widthDp] wide enough. */
internal fun listenStageSideBySide(widthDp: Float, heightDp: Float): Boolean =
    widthDp > heightDp && widthDp >= LISTEN_STAGE_SIDE_BY_SIDE_FROM_DP

/** How far a standing bar's touch area reaches past the bar itself: over the margins, so the bars stand on the text's edge. */
private val BAR_OVERHANG = ((LEVEL_BAR_TOUCH_DP - LEVEL_BAR_DP) / 2).dp
private val STAGE_MOST_WIDTH = 480.dp

/** What the stage shows, as [ReaderScreen] has it. */
internal class StageState(
    val book: Book,
    val chapterTitle: String,
    val listen: ListenState,
    val speaker: ActiveSpeaker,
    /** Which voice is really heard, for Sona's line. */
    val heard: EnginePill,
    /** See [paragraphOf]. */
    val paragraph: Any?,
    val settings: Settings,
    /** 0..1 of the chapter, and the minutes to its end; null: unknown. */
    val progress: Float?,
    val minutesLeft: Int?,
    val bookmarked: Boolean,
    /** Whether a sentence was heard that a bookmark or a quote can be about. */
    val canActOnSentence: Boolean,
)

/** What a touch on the stage asks of the reader. */
internal class StageActions(
    val onPlayPause: () -> Unit,
    val onSkip: (Int) -> Unit,
    val onOpenListening: () -> Unit,
    val onOpenModels: () -> Unit,
    val onOpenContents: () -> Unit,
    val onToggleBookmark: () -> Unit,
    val onQuote: () -> Unit,
    val onUpdateSettings: ((Settings) -> Settings) -> Unit,
)

/**
 * The Listen mode: the book as an audiobook (v1.9.0 spec §5), all of it on the cover's colour. The cover with the
 * brightness and the volume bars beside it and the voice under them, the title, how much of the chapter is left, the
 * dock's own transport (so Play resolves its start exactly as the dock does) and three offline actions on the sentence
 * heard. It covers the text, which stays composed beneath it, so leaving Listen finds the list or page where it was.
 */
@Composable
internal fun ReaderListenStage(
    state: StageState,
    actions: StageActions,
    brightnessHold: ManualHold,
    modifier: Modifier = Modifier,
    /** The cover beside the controls ([listenStageSideBySide]). The three actions are in the top bar then. */
    beside: Boolean = false,
    /** The phone's media volume; null: a device whose volume is fixed has no volume bar. */
    volume: MediaVolume? = rememberMediaVolume(),
) {
    val colors = LocalBookColors.current
    val motion = rememberSpeakerMotion(state.speaker, state.paragraph, state.listen.active)
    val brightness = rememberBrightnessTouch(state.settings, actions.onUpdateSettings, brightnessHold)
    val bars: @Composable (Boolean, Modifier) -> Unit = { standing, place -> StageBars(state, actions, brightnessHold, brightness, volume, standing, place) }
    val voice: @Composable (Boolean, Modifier) -> Unit = { lying, place -> SpeakerButton(motion, state.speaker, state.heard, lying, actions.onOpenListening, place) }
    Surface(color = colors.flood, contentColor = colors.onFlood, modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val margin = screenMargin()
            if (beside) {
                StageBeside(state, actions, maxWidth - margin * 2, viewport = maxHeight, bars, voice, Modifier.padding(horizontal = margin))
            } else {
                StageStacked(
                    state, actions, viewport = maxHeight, bars, voice,
                    // Scrolls as a last resort, at 200% on a small phone: nothing is ever clipped.
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = margin).widthIn(max = STAGE_MOST_WIDTH).fillMaxWidth(),
                )
            }
        }
    }
}

private enum class Part { COVER, BARS, VOICE, WORDS, PROGRESS, ERROR, CONTROLS, ACTIONS }

/**
 * Portrait. Everything under the cover takes the height it needs, the cover gets what is left of [viewport], and
 * [stagePlan] says whether the bars stand beside it or lie under the progress. What is still over spreads the parts.
 */
@Composable
private fun StageStacked(
    state: StageState,
    actions: StageActions,
    viewport: Dp,
    bars: @Composable (standing: Boolean, Modifier) -> Unit,
    voice: @Composable (lying: Boolean, Modifier) -> Unit,
    modifier: Modifier,
) {
    SubcomposeLayout(modifier) { constraints ->
        val width = constraints.maxWidth
        val whole = Constraints.fixedWidth(width)
        fun part(part: Part, content: @Composable () -> Unit) = subcompose(part, content).single().measure(whole)
        val words = part(Part.WORDS) { StageWords(state, Modifier.fillMaxWidth()) }
        val progress = part(Part.PROGRESS) { StageProgress(state, Modifier.fillMaxWidth()) }
        val controls = part(Part.CONTROLS) { StageControls(state, actions) }
        val below = part(Part.ACTIONS) { SentenceActions(state, actions) }
        val error = shownError(state.listen)?.let { part(Part.ERROR) { StageError(it, actions.onOpenModels) } }

        val wordsGap = 16.dp.roundToPx()
        val progressGap = 12.dp.roundToPx()
        val end = 8.dp.roundToPx()
        val fixed = words.height + progress.height + controls.height + below.height + wordsGap + progressGap + end
        val free = viewport.roundToPx() - fixed - (error?.height ?: 0)
        val plan = stagePlan(
            free.toDp().value.toInt(), width.toDp().value.toInt(), ceil(speakerBlockHeight(state.speaker, state.heard).value).toInt(), fontScale,
        )

        val coverHeight = plan.cover.dp.roundToPx()
        val cover = if (plan.cover > 0) subcompose(Part.COVER) { StageCover(state.book) }.single().measure(Constraints.fixed(coverHeight * 2 / 3, coverHeight)) else null
        val beside = width - (cover?.let { it.width + STAGE_HERO_GAP_DP.dp.roundToPx() } ?: 0)
        val hero = subcompose(Part.VOICE) { voice(plan.lying, Modifier.fillMaxWidth()) }.single().measure(Constraints.fixedWidth(beside))
        val heroHeight = maxOf(coverHeight, hero.height)
        val levels = subcompose(Part.BARS) { if (plan.beside) bars(true, Modifier.bleed(BAR_OVERHANG).fillMaxSize()) else bars(false, Modifier.fillMaxWidth()) }
            .single().measure(if (plan.beside) Constraints.fixed(beside, heroHeight - hero.height - 8.dp.roundToPx()) else whole)
        val used = fixed + heroHeight + (error?.height ?: 0) + if (plan.beside) 0 else levels.height
        val total = maxOf(viewport.roundToPx(), used)
        // A tall phone: some air between the parts, and what is still over around them all.
        val air = ((total - used) / 5).coerceAtMost(14.dp.roundToPx())
        layout(width, total) {
            val top = (total - used - air * 5) / 2
            cover?.placeRelative(0, top)
            hero.placeRelative(width - beside, top + heroHeight - hero.height)
            if (plan.beside) levels.placeRelative(width - beside, top)
            var y = top + heroHeight + wordsGap + air
            words.placeRelative(0, y)
            y += words.height + progressGap + air
            progress.placeRelative(0, y)
            y += progress.height
            if (!plan.beside) {
                levels.placeRelative(0, y)
                y += levels.height
            }
            error?.placeRelative(0, y)
            y += (error?.height ?: 0) + air
            controls.placeRelative(0, y)
            y += controls.height + air
            below.placeRelative(0, y)
        }
    }
}

/**
 * Landscape: the cover, then the two bars standing as high as it, then everything else. A phone on its side has no height
 * to spare, so the actions stand in the top bar ([ListenTopBar]) and nothing has to be scrolled to at normal text sizes.
 */
@Composable
private fun StageBeside(
    state: StageState,
    actions: StageActions,
    width: Dp,
    viewport: Dp,
    bars: @Composable (standing: Boolean, Modifier) -> Unit,
    voice: @Composable (lying: Boolean, Modifier) -> Unit,
    modifier: Modifier,
) {
    val largeText = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val height = stageBesideHeight(width.value, viewport.value).dp
    val standing = !largeText && height - LEVEL_BAR_TOUCH_DP.dp >= STAGE_BAR_MIN_DP.dp
    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(STAGE_HERO_GAP_DP.dp), verticalAlignment = Alignment.CenterVertically) {
        if (height >= STAGE_COVER_MIN_DP.dp) StageCover(state.book, Modifier.size(height * 2f / 3f, height))
        if (standing) Box(Modifier.size(STAGE_BARS_DP.dp - BAR_OVERHANG * 2, height)) { bars(true, Modifier.bleed(BAR_OVERHANG).fillMaxSize()) }
        Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
            if (largeText) {
                StageWords(state, Modifier.fillMaxWidth())
                voice(true, Modifier)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    StageWords(state, Modifier.weight(3f), MaterialTheme.typography.headlineSmall, lines = 1)
                    voice(true, Modifier.weight(2f))
                }
            }
            StageProgress(state, Modifier.padding(top = 8.dp).fillMaxWidth())
            if (!standing) bars(false, Modifier.fillMaxWidth())
            shownError(state.listen)?.let { StageError(it, actions.onOpenModels) }
            StageControls(state, actions, play = 68.dp)
        }
    }
}

@Composable
private fun StageCover(book: Book, modifier: Modifier = Modifier) {
    BookCover(book, modifier.clearAndSetSemantics {}.shadow(8.dp, CoverShape), edge = Color.Transparent)
}

@Composable
private fun StageWords(state: StageState, modifier: Modifier, title: TextStyle = MaterialTheme.typography.headlineMedium, lines: Int = 2) {
    val shaping = rememberReaderTextShaping(state.book.language)
    Column(modifier) {
        Text(
            state.book.title,
            style = shaping.applyTo(title).forBookText(),
            maxLines = lines,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            state.chapterTitle,
            style = shaping.applyTo(MaterialTheme.typography.bodyLarge).forBookText(),
            color = LocalBookColors.current.onFloodSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * The chapter's progress and the minutes to its end. The bar is decorative (the words say it) and time heard, so it fills
 * from the left in every UI, like the transport under it ([MediaDirection]). The words keep their line while unknown.
 */
@Composable
private fun StageProgress(state: StageState, modifier: Modifier) {
    val colors = LocalBookColors.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MediaDirection { ThinBar(state.progress ?: 0f, 6.dp, colors.onFlood, colors.floodTrack) }
        Text(
            state.minutesLeft?.let { stringResource(R.string.now_left_chapter, minutesText(it)) }.orEmpty(),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, fontFeatureSettings = TABULAR_NUMS),
        )
    }
}

@Composable
private fun StageControls(state: StageState, actions: StageActions, play: Dp = 76.dp) {
    val colors = LocalBookColors.current
    Controls(
        state.listen, state.settings.speed, actions.onPlayPause, actions.onSkip, actions.onOpenListening,
        TransportLook(ink = colors.onFlood, button = colors.onFlood, onButton = colors.flood, ring = colors.onFlood, play),
        Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StageError(error: ShownError, onOpenModels: () -> Unit) {
    // The stage scrolls, so its message may take a line more than the dock's.
    val lines = dockStatusRows(LocalDensity.current.fontScale) + 2
    ErrorRow(error.stopped, error.error, onOpenModels, lines, Modifier.fillMaxWidth().heightIn(min = 56.dp), ink = LocalBookColors.current.onFlood)
}

/**
 * Brightness and volume (v1.9.0 spec §5.1), always there. [standing]: each fills from the foot with its icon under it;
 * else both lie in one row, each beside its icon. The sun is the reader's own switch between automatic and manual.
 */
@Composable
private fun StageBars(
    state: StageState,
    actions: StageActions,
    hold: ManualHold,
    brightness: BrightnessTouch,
    volume: MediaVolume?,
    standing: Boolean,
    modifier: Modifier,
) {
    val ink = LocalBookColors.current.onFlood
    val light: @Composable (Modifier) -> Unit = {
        LevelBar(
            brightness.fraction, stringResource(R.string.cd_brightness_slider),
            stringResource(R.string.percent_value, BrightnessControls.percent(brightness.shown)),
            standing, brightness::move, brightness::release, it,
        )
    }
    val sun: @Composable () -> Unit = {
        SunToggle(
            auto = state.settings.brightnessAuto,
            face = SunIcon.face(state.settings.brightnessAuto, hold.held),
            onToggle = {
                hold.drop()
                actions.onUpdateSettings(SunIcon::onTap)
            },
            ink = ink,
        )
    }
    val sound: @Composable (MediaVolume, Modifier) -> Unit = { phone, place ->
        LevelBar(
            phone.level, stringResource(R.string.cd_volume_slider),
            stringResource(R.string.percent_value, volumePercent(phone.level)),
            standing, { phone.set(it, touching = true) }, phone::settle, place, steps = phone.stops,
        )
    }
    val speaker: @Composable () -> Unit = {
        Box(Modifier.size(LEVEL_BAR_TOUCH_DP.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_volume_up), contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
    if (standing) {
        Row(modifier, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.fillMaxHeight()) { light(Modifier.weight(1f)); sun() }
            if (volume != null) Column(Modifier.fillMaxHeight()) { sound(volume, Modifier.weight(1f)); speaker() }
        }
    } else {
        // The sun stands on the text's edge; its touch area reaches over it.
        Row(modifier.bleedStart(12.dp), verticalAlignment = Alignment.CenterVertically) {
            sun()
            light(Modifier.weight(1f))
            if (volume != null) {
                speaker()
                sound(volume, Modifier.weight(1f))
            }
        }
    }
}

/** Contents, bookmark or quote: what an offline audiobook needs, the last two on the sentence heard. */
private class SentenceAction(@StringRes val name: Int, @DrawableRes val icon: Int, @StringRes val says: Int, val enabled: Boolean, val onClick: () -> Unit)

private fun sentenceActions(state: StageState, actions: StageActions): List<SentenceAction> = listOf(
    SentenceAction(R.string.reader_contents, R.drawable.ic_toc, R.string.reader_contents, enabled = true, actions.onOpenContents),
    SentenceAction(
        R.string.listen_bookmark, if (state.bookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
        if (state.bookmarked) R.string.sentence_bookmark_remove else R.string.sentence_bookmark_add, state.canActOnSentence, actions.onToggleBookmark,
    ),
    SentenceAction(R.string.listen_quote, R.drawable.ic_format_quote, R.string.listen_quote_sentence, state.canActOnSentence, actions.onQuote),
)

@Composable
private fun SentenceActions(state: StageState, actions: StageActions) {
    val all = sentenceActions(state, actions)
    val names = all.map { stringResource(it.name) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val room = constraints.maxWidth / names.size - with(LocalDensity.current) { 8.dp.roundToPx() }
        val style = rememberFittedStyle(names, MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium), room, cramped = true)
        Row(Modifier.fillMaxWidth()) { all.forEachIndexed { i, action -> ActionButton(names[i], action, style, Modifier.weight(1f)) } }
    }
}

/** A picture with its name under it; TalkBack reads what it does, which may say more ("Add bookmark"). */
@Composable
private fun ActionButton(name: String, action: SentenceAction, style: TextStyle, modifier: Modifier) {
    val description = stringResource(action.says)
    Column(
        modifier
            .clickable(enabled = action.enabled, role = Role.Button, onClick = action.onClick)
            .semantics { contentDescription = description }
            .alpha(if (action.enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = 56.dp)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(action.icon), contentDescription = null, modifier = Modifier.size(24.dp))
        Text(name, style = style, maxLines = 1, softWrap = false)
    }
}

/** Material's own share for something that cannot be pressed now. */
private const val DISABLED_ALPHA = 0.38f

/**
 * Listen's top bar: back, and the Listening sheet. The title is on the stage. [beside]: also the three actions, for which
 * the stage has no room on a phone on its side.
 */
@Composable
internal fun ListenTopBar(state: StageState?, actions: StageActions, onBack: () -> Unit, insets: WindowInsets, beside: Boolean = false) {
    val colors = LocalBookColors.current
    Surface(color = colors.flood, contentColor = colors.onFlood) {
        // The icons stand on the margins; their touch areas reach over them.
        Row(Modifier.fillMaxWidth().windowInsetsPadding(insets).padding(horizontal = screenMargin() - 12.dp, vertical = 4.dp)) {
            BarButton(R.drawable.ic_arrow_back, R.string.action_back, onClick = onBack)
            Spacer(Modifier.weight(1f))
            if (beside && state != null) for (action in sentenceActions(state, actions)) BarButton(action.icon, action.says, action.enabled, action.onClick)
            BarButton(R.drawable.ic_tune, R.string.listening_title, onClick = actions.onOpenListening)
        }
    }
}

@Composable
private fun BarButton(@DrawableRes icon: Int, @StringRes says: Int, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(icon), contentDescription = stringResource(says))
    }
}

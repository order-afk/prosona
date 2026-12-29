package app.dinle.ui.easy

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.MIN_FITTED_SP
import app.dinle.ui.common.fittedSp
import app.dinle.ui.common.longestWordPx
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.theme.LocalBookColors
import app.dinle.ui.theme.LocalPalette

/** What an area of Easy view is for (v1.9.0 spec §6). One rule: the coloured one is the one to press. */
enum class EasyTone { MAIN, PALE, PLAIN }

@Composable
@ReadOnlyComposable
internal fun EasyTone.ground(): Color = when (this) {
    EasyTone.MAIN -> LocalBookColors.current.flood
    EasyTone.PALE -> LocalBookColors.current.tint
    EasyTone.PLAIN -> MaterialTheme.colorScheme.surface
}

/** The colour of a button's word and picture. On the dark palettes' pale ground the page's own ink reads better than the accent. */
@Composable
@ReadOnlyComposable
internal fun EasyTone.ink(): Color = when (this) {
    EasyTone.MAIN -> LocalBookColors.current.onFlood
    EasyTone.PALE -> if (LocalPalette.current.isLight) LocalBookColors.current.accent else MaterialTheme.colorScheme.onSurface
    EasyTone.PLAIN -> MaterialTheme.colorScheme.onSurface
}

/** The page's own colour between two areas of the same one. */
internal val EASY_GAP = 4.dp

/** Easy view's side margin, and the air inside its areas. */
internal val EASY_MARGIN = 20.dp
private const val PAD = 8
private const val GAP = 6
private const val LEAST_ICON = 24

/** Under this window height the cover goes and the sizes shrink. */
private val EASY_TALL = 640.dp

/** From this one on, the book and the numbers may be as large as they are drawn without taking the main button's place. */
private val EASY_ROOMY = 720.dp

@Composable
internal fun easyTall(): Boolean = windowHeight() >= EASY_TALL

@Composable
internal fun easyRoomy(): Boolean = windowHeight() >= EASY_ROOMY

@Composable
private fun windowHeight(): Dp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }

/** A phone on its side: its areas stand beside each other. */
@Composable
internal fun easyWide(): Boolean {
    val (width, height) = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.let { it.width.toDp() to it.height.toDp() } }
    return width > height && width >= 480.dp
}

/** A title or a word in Easy view, [size] sp with [line] sp from line to line. */
@Composable
@ReadOnlyComposable
internal fun easyStyle(size: Int, line: Int, weight: FontWeight = FontWeight.ExtraBold): TextStyle =
    MaterialTheme.typography.titleLarge.copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

/** What stands in an area, in dp: the picture's size (0: none) and whether it is beside the word instead of over it. */
internal data class EasyAreaPlan(val icon: Int, val beside: Boolean)

/** The word comes first. The picture takes what it leaves, over it or, in a flat area, beside it, and goes last. */
internal fun easyAreaPlan(width: Int, height: Int, wordWidth: Int, wordHeight: Int, icon: Int): EasyAreaPlan {
    val over = minOf(icon, height - wordHeight - PAD * 2 - GAP, width - PAD * 2)
    if (over >= LEAST_ICON) return EasyAreaPlan(over, beside = false)
    val beside = minOf(icon, height - PAD * 2, width - wordWidth - PAD * 2 - GAP)
    return if (beside >= LEAST_ICON) EasyAreaPlan(beside, beside = true) else EasyAreaPlan(0, beside = false)
}

/**
 * One of Easy view's big buttons: a whole area with a picture and a word, in the middle of whatever size it is given
 * ([modifier] must bound it). The word shrinks to its room, two words stand on two lines before they get small ([wordsIn]);
 * [match] are the words of the areas beside it, so that all of them share one size.
 */
@Composable
internal fun EasyArea(
    word: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier,
    tone: EasyTone = EasyTone.PALE,
    iconSize: Int = 52,
    style: TextStyle = easyStyle(24, 29),
    match: List<String> = listOf(word),
    enabled: Boolean = true,
    /** A ring in the picture's place: the press was heard, the answer is on its way. */
    busy: String? = null,
    /** What the press does, where the word alone does not say it. */
    clickLabel: String? = null,
) {
    val ink = tone.ink()
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(
        modifier
            .background(tone.ground())
            .clickable(enabled = enabled, onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .semantics { if (busy != null) stateDescription = busy }
            .alpha(if (enabled) 1f else EASY_DISABLED),
        contentAlignment = Alignment.Center,
    ) {
        val room = constraints.maxWidth - with(density) { (PAD * 2).dp.roundToPx() }
        val fitted = remember(match, style, room, constraints.maxHeight, density, measurer) { measurer.wordsIn(match, style, room, constraints.maxHeight, density) }
        val size = remember(word, fitted, room, density, measurer) { measurer.measure(word, fitted, constraints = Constraints(maxWidth = room)).size }
        val plan = with(density) { easyAreaPlan(maxWidth.value.toInt(), maxHeight.value.toInt(), size.width.toDp().value.toInt(), size.height.toDp().value.toInt(), iconSize) }
        val picture = @Composable {
            when {
                plan.icon == 0 -> Unit
                busy != null -> CircularProgressIndicator(Modifier.padding((plan.icon / 8).dp).size((plan.icon * 3 / 4).dp), color = ink, strokeWidth = 4.dp)
                else -> Icon(painterResource(icon), contentDescription = null, tint = ink, modifier = Modifier.size(plan.icon.dp))
            }
        }
        val name = @Composable { Text(word, style = fitted, color = ink) }
        if (plan.beside) {
            Row(horizontalArrangement = Arrangement.spacedBy(GAP.dp), verticalAlignment = Alignment.CenterVertically) { picture(); name() }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(GAP.dp), horizontalAlignment = Alignment.CenterHorizontally) { picture(); name() }
        }
    }
}

/** On one line down to this share of the size asked for; smaller than that, two lines read better. */
private const val ONE_LINE_SHARE = 0.8f

/**
 * [style] at the size at which every one of [words] is whole in [room] px: on one line, or on two of whole words where one
 * line would make it small. Two lines take no more than three quarters of [height]. Never smaller than the least size at 100%.
 */
internal fun TextMeasurer.wordsIn(words: List<String>, style: TextStyle, room: Int, height: Int, density: Density): TextStyle {
    val centred = style.copy(textAlign = TextAlign.Center)
    val least = with(density) { MIN_FITTED_SP.dp.toSp() }.value
    fun at(sp: Float) = centred.copy(fontSize = sp.sp, lineHeight = style.lineHeight * (sp / style.fontSize.value))
    val oneLine = fittedSp(style.fontSize.value, room.toFloat(), least) { sp -> words.maxOf { measure(it, at(sp), softWrap = false, maxLines = 1).size.width }.toFloat() }
    if (oneLine >= style.fontSize.value * ONE_LINE_SHARE || words.none { ' ' in it }) return at(oneLine)
    val twoLines = generateSequence(style.fontSize.value) { it - 0.5f }.first { sp ->
        sp <= oneLine || words.all { word ->
            val lines = measure(word, at(sp), maxLines = 2, constraints = Constraints(maxWidth = room))
            !lines.multiParagraph.didExceedMaxLines && lines.size.height <= height * 3 / 4 && longestWordPx(word, at(sp)) <= room
        }
    }
    return at(twoLines)
}

/** Material's own share for something that cannot be pressed now. */
internal const val EASY_DISABLED = 0.38f

/** A square button with a picture alone, in a top bar: only for what stands outside the screen's own work. */
@Composable
internal fun EasyIcon(@DrawableRes icon: Int, says: String, onClick: () -> Unit, modifier: Modifier = Modifier, ink: Color = MaterialTheme.colorScheme.onSurface, enabled: Boolean = true) {
    Box(
        modifier
            .size(EASY_ICON_BUTTON)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = says }
            .alpha(if (enabled) 1f else EASY_DISABLED),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), contentDescription = null, tint = ink, modifier = Modifier.size(30.dp)) }
}

internal val EASY_ICON_BUTTON = 56.dp

/** How far an [EasyIcon]'s touch area reaches past its picture: over the margin, so that the picture stands on it. */
internal val EASY_ICON_OVERHANG = 13.dp

/**
 * One screen of Easy view: [main] takes all the height that [above] and [below] leave. Where they leave less than [least]
 * (200% on a small phone) the whole scrolls: nothing is ever cut.
 */
@Composable
internal fun EasyFill(
    least: Dp,
    modifier: Modifier = Modifier,
    above: @Composable ColumnScope.() -> Unit = {},
    below: @Composable ColumnScope.() -> Unit = {},
    main: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val viewport = constraints.maxHeight
        Layout(
            contents = listOf({ Column(content = above) }, { Box { main() } }, { Column(content = below) }),
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) { (top, middle, bottom), constraints ->
            val wide = Constraints.fixedWidth(constraints.maxWidth)
            val over = top.single().measure(wide)
            val under = bottom.single().measure(wide)
            val height = maxOf(viewport - over.height - under.height, least.roundToPx())
            val rest = middle.single().measure(Constraints.fixed(constraints.maxWidth, height))
            layout(constraints.maxWidth, over.height + height + under.height) {
                over.placeRelative(0, 0)
                rest.placeRelative(0, over.height)
                under.placeRelative(0, over.height + height)
            }
        }
    }
}

/** The bar at the top of Easy view's screens: a large word and one or a few pictures, 56 dp each. */
@Composable
internal fun EasyTopBar(
    title: String,
    tone: EasyTone,
    insets: WindowInsets = TopAppBarDefaults.windowInsets,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(tone.ground())
            .windowInsetsPadding(insets)
            .heightIn(min = 64.dp)
            .padding(horizontal = EASY_MARGIN - EASY_ICON_OVERHANG),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) EasyIcon(R.drawable.ic_arrow_back, stringResource(R.string.action_back), onBack)
        FittedText(
            title,
            easyStyle(27, 34).copy(color = MaterialTheme.colorScheme.onSurface),
            Modifier.weight(1f).padding(start = if (onBack == null) EASY_ICON_OVERHANG else 4.dp, end = 4.dp).semantics { heading() },
            cramped = true,
        )
        actions()
    }
}

/**
 * Easy view's tabs and modes: large names, over them a picture where there are [icons] and room for it, the chosen one
 * filled with the page's ink. The height follows the font scale and the window, never the choice.
 */
@Composable
internal fun EasyBar(
    names: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    insets: WindowInsets,
    modifier: Modifier = Modifier,
    icons: List<Int>? = null,
    label: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val tall = easyTall()
    val flat = easyWide()
    val least = when {
        flat -> 56.dp
        icons != null -> if (tall) 84.dp else 72.dp
        else -> if (tall) 66.dp else 58.dp
    }
    Column(modifier.fillMaxWidth().background(colors.surface).windowInsetsPadding(insets)) {
        HorizontalDivider(thickness = 2.dp, color = colors.onSurface)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val picture = if (flat && icons != null) 36.dp else 0.dp
            val room = constraints.maxWidth / names.size - with(LocalDensity.current) { (picture + 12.dp).roundToPx() }
            val base = if (icons != null) easyStyle(17, 20) else easyStyle(19, 24)
            // Measured in the heavier weight, so a name keeps its size when it is chosen.
            val style = rememberFittedStyle(names, base, room, cramped = true)
            Row(
                Modifier
                    .fillMaxWidth()
                    .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
                    .selectableGroup(),
            ) {
                names.forEachIndexed { i, name ->
                    val chosen = i == selected
                    val ink = if (chosen) colors.surface else colors.onSurface
                    val mark = @Composable { if (icons != null) Icon(painterResource(icons[i]), contentDescription = null, tint = ink, modifier = Modifier.size(30.dp)) }
                    val word = @Composable { Text(name, style = if (chosen) style else style.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = 1, softWrap = false) }
                    val place = Modifier
                        .weight(1f)
                        .selectable(selected = chosen, role = Role.Tab, onClick = { onSelect(i) })
                        .background(if (chosen) colors.onSurface else colors.surface)
                        .heightIn(min = least)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                    if (flat) {
                        Row(place, Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) { mark(); word() }
                    } else {
                        Column(place, Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) { mark(); word() }
                    }
                }
            }
        }
    }
}

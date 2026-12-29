package app.dinle.ui.start

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.dinle.AppContainer
import app.dinle.R
import app.dinle.data.AppLanguage
import app.dinle.data.ScreenLayout
import app.dinle.ui.common.longestWordPx
import app.dinle.ui.common.rememberFittedStyle
import app.dinle.ui.common.rememberWholeWords
import app.dinle.ui.easy.EASY_GAP
import app.dinle.ui.easy.easyStyle
import app.dinle.ui.easy.easyTall
import app.dinle.ui.easy.easyWide
import app.dinle.ui.settings.AppLanguageSheet
import app.dinle.ui.settings.settingsViewModel
import app.dinle.ui.theme.LocalBookColors

/** v1.9.0 spec §7: asked once, while the library is empty. The answer is stored, and MainActivity shows the tabs. */
@Composable
fun FirstLaunchScreen(container: AppContainer) {
    val vm = settingsViewModel(container)
    val state by vm.state.collectAsStateWithLifecycle()
    var pickingLanguage by rememberSaveable { mutableStateOf(false) }
    val shown = AppLanguage.shownFor(LocalResources.current.configuration.locales.toLanguageTags())
    FirstLaunch(shown.endonym.orEmpty(), onPick = vm::setScreenLayout, onLanguage = { pickingLanguage = true })
    if (pickingLanguage) AppLanguageSheet(state.appLanguage, vm::setAppLanguage, onDismiss = { pickingLanguage = false })
}

private val MARGIN = 24.dp

/**
 * How should the screen look? Easy and Full are two areas of one size, and a tap on one is the answer: there is nothing to
 * confirm. Easy stands first, because the people who need it are the least likely to look for it. Where the words need more
 * height than the window has (200% on a small phone) the whole scrolls.
 */
@Composable
internal fun FirstLaunch(
    /** The app's language in its own name. */
    language: String,
    onPick: (ScreenLayout) -> Unit,
    onLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val easy = @Composable { width: Dp, beside: Boolean, place: Modifier ->
        Choice(R.string.layout_easy, R.string.start_easy, { EasyPicture(it) }, width, beside, { onPick(ScreenLayout.EASY) }, place)
    }
    val full = @Composable { width: Dp, beside: Boolean, place: Modifier ->
        Choice(R.string.layout_full, R.string.start_full, { FullPicture(it) }, width, beside, { onPick(ScreenLayout.FULL) }, place)
    }
    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).windowInsetsPadding(WindowInsets.safeDrawing)) {
        val page = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).height(IntrinsicSize.Min)
        if (easyWide()) {
            val share = (maxWidth - EASY_GAP * 2) / (2 + QUESTION_SHARE)
            Row(page, horizontalArrangement = Arrangement.spacedBy(EASY_GAP)) {
                // One group: TalkBack reads this column to its end, and then the answers.
                Column(Modifier.weight(QUESTION_SHARE).fillMaxHeight().semantics { isTraversalGroup = true }) {
                    Question(share * QUESTION_SHARE, lines = Int.MAX_VALUE)
                    Spacer(Modifier.weight(1f))
                    LanguageRow(language, share * QUESTION_SHARE, onLanguage)
                }
                easy(share, false, Modifier.weight(1f).fillMaxHeight())
                full(share, false, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            val width = maxWidth
            Column(page) {
                Question(width, lines = 2)
                easy(width, true, Modifier.weight(1f).fillMaxWidth())
                Spacer(Modifier.height(EASY_GAP))
                full(width, true, Modifier.weight(1f).fillMaxWidth())
                LanguageRow(language, width, onLanguage)
            }
        }
    }
}

/** [lines]: with large text the question gets smaller rather than push an answer off the screen. */
@Composable
private fun Question(width: Dp, lines: Int) {
    val tall = easyTall()
    val ink = MaterialTheme.colorScheme.onSurface
    val title = stringResource(R.string.start_title)
    val later = stringResource(R.string.start_later)
    val room = roomPx(width - MARGIN * 2)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = MARGIN).padding(top = if (tall) 28.dp else 12.dp, bottom = if (tall) 24.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (tall) 8.dp else 4.dp),
    ) {
        val question = (if (tall) easyStyle(34, 40) else easyStyle(25, 30)).copy(lineBreak = LineBreak.Heading)
        val line = (if (tall) easyStyle(20, 27, FontWeight.Normal) else easyStyle(17, 22, FontWeight.Normal)).copy(lineBreak = LineBreak.Heading)
        Text(title, style = rememberWholeWords(title, question, room, lines, whole = true, cramped = true), color = ink, modifier = Modifier.semantics { heading() })
        Text(later, style = rememberWholeWords(later, line, room, lines, whole = true, cramped = true), color = ink)
    }
}

/**
 * One answer: a whole area of the book colour with a small picture of the screen, its name and a few words about it. The
 * picture is [beside] the words or over them. The words come first: where they need its place (200%) it is left out, on both.
 */
@Composable
private fun Choice(name: Int, help: Int, picture: @Composable (Modifier) -> Unit, width: Dp, beside: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val tall = easyTall()
    val margin = if (beside) MARGIN else 16.dp
    val gap = if (tall) 24.dp else 16.dp
    val names = listOf(stringResource(R.string.layout_easy), stringResource(R.string.layout_full))
    // Both answers measure both texts, so that they look alike.
    val helps = stringResource(R.string.start_easy) + " " + stringResource(R.string.start_full)
    val nameStyle = if (tall) easyStyle(42, 48) else easyStyle(32, 38)
    // Lines of one length: "Large buttons, / few words", not a last word on a line of its own.
    val helpStyle = (if (tall) easyStyle(20, 27, FontWeight.Medium) else easyStyle(17, 23, FontWeight.Medium)).copy(lineBreak = LineBreak.Heading)
    val whole = width - margin * 2
    val pictureWidth = (width * PICTURE_SHARE).coerceAtMost(PICTURE_WIDTH)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val pictured = remember(helps, helpStyle, whole, beside, measurer, density) {
        if (beside) measurer.longestWordPx(helps, helpStyle) <= with(density) { (whole - pictureWidth - gap).toPx() } else density.fontScale < PICTURE_FONT_SCALE
    }
    val room = roomPx(if (beside && pictured) whole - pictureWidth - gap else whole)
    val ink = LocalBookColors.current.onFlood
    val align = if (beside) TextAlign.Start else TextAlign.Center
    val words = @Composable { place: Modifier ->
        Column(place, horizontalAlignment = if (beside) Alignment.Start else Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(name), style = rememberFittedStyle(names, nameStyle, room, cramped = true), color = ink, maxLines = 1, softWrap = false)
            Text(stringResource(help), style = rememberWholeWords(helps, helpStyle, room, cramped = true).copy(textAlign = align), color = ink)
        }
    }
    val place = modifier
        .background(LocalBookColors.current.flood)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = margin, vertical = 12.dp)
    // The picture takes no height of its own when the page asks how tall it has to be: it shrinks before anything scrolls.
    val drawn = Modifier.width(pictureWidth).heightIn(max = pictureWidth * PICTURE_RATIO).fillMaxHeight()
    if (beside) {
        Row(place, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
            if (pictured) picture(drawn)
            words(Modifier.weight(1f))
        }
    } else {
        Column(place, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
            if (pictured) picture(drawn.weight(1f, fill = false))
            words(Modifier)
        }
    }
}

/** The app's language, under the answers: someone who cannot read the question needs it first. */
@Composable
private fun LanguageRow(language: String, width: Dp, onClick: () -> Unit) {
    val tall = easyTall()
    val ink = MaterialTheme.colorScheme.onSurface
    val gap = 14.dp
    val icon = 30.dp
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = if (tall) 84.dp else 60.dp)
            .padding(horizontal = MARGIN, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_language), contentDescription = stringResource(R.string.settings_language), tint = ink, modifier = Modifier.size(icon))
        val style: TextStyle = easyStyle(20, 27, FontWeight.SemiBold)
        Text(language, style = rememberWholeWords(language, style, roomPx(width - MARGIN * 2 - icon - CHEVRON - gap * 2), cramped = true), color = ink, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = ink, modifier = Modifier.size(CHEVRON))
    }
}

@Composable
private fun roomPx(room: Dp): Int = with(LocalDensity.current) { room.roundToPx() }

private val CHEVRON = 26.dp

/** On its side, the question's column beside an answer's. */
private const val QUESTION_SHARE = 1.25f
private val PICTURE_WIDTH = 128.dp
private const val PICTURE_SHARE = 0.33f

/** On its side a phone has no height for the picture over large words. */
private const val PICTURE_FONT_SCALE = 1.3f

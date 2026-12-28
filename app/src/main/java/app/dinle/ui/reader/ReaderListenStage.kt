package app.dinle.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.core.model.Book
import app.dinle.core.tts.PlaybackStatus
import app.dinle.data.Settings
import app.dinle.ui.common.BookCover
import app.dinle.ui.common.MediaDirection
import app.dinle.ui.common.progressSpan

/** From this width (dp) on, a cover leaves the transport and the actions the 250 dp they need beside it. */
internal const val LISTEN_STAGE_SIDE_BY_SIDE_FROM_DP: Float = 560f

/** Whether the stage lays the cover beside the controls instead of above them: landscape, in a window wide enough. */
internal fun listenStageSideBySide(widthDp: Float, heightDp: Float): Boolean =
    widthDp > heightDp && widthDp >= LISTEN_STAGE_SIDE_BY_SIDE_FROM_DP

/**
 * The cover's usual width on the stage: at most 62% of the width, and short enough (2:3) to leave the controls about
 * 58% of the height when stacked (less on a small phone, see [CoverAboveDetails]); beside the controls, 80% of the height and at most 40% of the width.
 */
internal fun listenStageCoverWidth(widthDp: Float, heightDp: Float, sideBySide: Boolean): Float =
    if (sideBySide) minOf(heightDp * 0.8f * 2f / 3f, widthDp * 0.4f) else minOf(widthDp * 0.62f, heightDp * 0.42f * 2f / 3f)

/**
 * The Listen mode: the book as an audiobook. Cover, who is speaking (a tap opens the Listening sheet), chapter
 * progress, the dock's own transport (so Play resolves its start exactly as the dock does) with speed and sleep, and
 * offline actions on the sentence heard (Contents, bookmark, quote), beside a sun that opens the reader's brightness
 * slider in their place. It covers the text, which stays composed beneath it, so leaving Listen finds the list or page
 * exactly where it was. Opaque `surface` (#000000 on AMOLED).
 */
@Composable
internal fun ReaderListenStage(
    book: Book,
    chapterTitle: String,
    listen: ListenState,
    speaker: ActiveSpeaker,
    settings: Settings,
    brightnessHold: ManualHold,
    chapterProgress: Float?,
    bookmarked: Boolean,
    canActOnSentence: Boolean,
    onPlayPause: () -> Unit,
    onSkip: (Int) -> Unit,
    onOpenListening: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenContents: () -> Unit,
    onToggleBookmark: () -> Unit,
    onQuote: () -> Unit,
    onUpdateSettings: ((Settings) -> Settings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.readerModeSurface(), modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val sideBySide = listenStageSideBySide(maxWidth.value, maxHeight.value)
            val coverWidth = listenStageCoverWidth(maxWidth.value, maxHeight.value, sideBySide).dp
            val details: @Composable ColumnScope.() -> Unit = {
                StageDetails(
                    book, chapterTitle, listen, speaker, settings, brightnessHold, chapterProgress, bookmarked, canActOnSentence,
                    onPlayPause, onSkip, onOpenListening, onOpenModels, onOpenContents, onToggleBookmark, onQuote, onUpdateSettings,
                )
            }
            if (sideBySide) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StageCover(book, coverWidth)
                    Column(
                        Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        content = details,
                    )
                }
            } else {
                // Scrolls as a last resort, at 200% on a small phone: nothing is ever clipped.
                CoverAboveDetails(
                    coverWidth,
                    viewport = maxHeight - 32.dp,
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
                    cover = { StageCover(book, coverWidth) },
                    details = details,
                )
            }
        }
    }
}

/**
 * The details take the height they need and the cover what they leave of [viewport], up to its usual size ([coverWidth],
 * 2:3). On a small phone the cover shrinks before a control is scrolled away, and below [STAGE_COVER_MIN_HEIGHT] it goes.
 */
@Composable
private fun CoverAboveDetails(
    coverWidth: Dp,
    viewport: Dp,
    modifier: Modifier,
    cover: @Composable () -> Unit,
    details: @Composable ColumnScope.() -> Unit,
) {
    Layout(
        content = {
            cover()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = details,
            )
        },
        modifier = modifier,
    ) { (coverSlot, detailsSlot), constraints ->
        val width = constraints.maxWidth
        val below = detailsSlot.measure(Constraints.fixedWidth(width))
        val free = viewport.roundToPx() - STAGE_COVER_GAP.roundToPx() - below.height
        val shown = free >= STAGE_COVER_MIN_HEIGHT.roundToPx()
        val height = if (shown) minOf(free, (coverWidth * 1.5f).roundToPx()) else 0
        val gap = if (shown) STAGE_COVER_GAP.roundToPx() else 0
        val art = coverSlot.measure(Constraints.fixed(height * 2 / 3, height))
        val used = height + gap + below.height
        val total = maxOf(viewport.roundToPx(), used)
        layout(width, total) {
            val top = (total - used) / 2
            art.place((width - art.width) / 2, top)
            below.place(0, top + height + gap)
        }
    }
}

private val STAGE_COVER_MIN_HEIGHT = 72.dp
private val STAGE_COVER_GAP = 24.dp

@Composable
private fun StageCover(book: Book, width: Dp) {
    Box(
        Modifier
            .width(width)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp))
            .clearAndSetSemantics {},
    ) {
        BookCover(book, Modifier.fillMaxSize())
    }
}

@Composable
private fun ColumnScope.StageDetails(
    book: Book,
    chapterTitle: String,
    listen: ListenState,
    speaker: ActiveSpeaker,
    settings: Settings,
    brightnessHold: ManualHold,
    chapterProgress: Float?,
    bookmarked: Boolean,
    canActOnSentence: Boolean,
    onPlayPause: () -> Unit,
    onSkip: (Int) -> Unit,
    onOpenListening: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenContents: () -> Unit,
    onToggleBookmark: () -> Unit,
    onQuote: () -> Unit,
    onUpdateSettings: ((Settings) -> Settings) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shaping = rememberReaderTextShaping(book.language)
    Text(
        book.title,
        style = shaping.applyTo(MaterialTheme.typography.titleLarge),
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        chapterTitle,
        style = shaping.applyTo(MaterialTheme.typography.bodyMedium),
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.height(12.dp))
    SpeakerPill(speaker, onOpenListening, Modifier.widthIn(max = 480.dp))
    Spacer(Modifier.height(16.dp))
    StageProgress(chapterProgress, Modifier.fillMaxWidth().widthIn(max = 480.dp))
    val errorName = if (listen.status == PlaybackStatus.ERROR) listen.error ?: "" else listen.error
    // One row at any font scale: the pills hold one line, so the transport below never moves.
    val row = Modifier.fillMaxWidth().widthIn(max = 480.dp).heightIn(min = 56.dp)
    if (errorName != null) {
        // The stage scrolls, so its message may take a line more than the dock's.
        val maxLines = dockStatusRows(LocalDensity.current.fontScale) + 2
        ErrorRow(listen.status == PlaybackStatus.ERROR, playbackErrorOf(errorName), onOpenModels, maxLines, row)
    } else {
        // Speed at one end, sleep at the other.
        Row(row, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SpeedAndSleepPills(listen, settings.speed, stringResource(R.string.listening_title), onOpenListening)
        }
    }
    Controls(listen, onPlayPause, onSkip)
    var brightness by rememberSaveable { mutableStateOf(false) }
    // One place of one height for both, so opening the slider moves nothing above it.
    Row(
        Modifier.widthIn(max = 480.dp).fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (brightness) {
            BrightnessRow(settings, brightnessHold, onUpdateSettings, R.drawable.ic_close, onClose = { brightness = false })
        } else {
            StageActions(bookmarked, canActOnSentence, onOpenContents, onToggleBookmark, onQuote, onBrightness = { brightness = true })
        }
    }
}

/**
 * The chapter's progress as a rounded 4 dp bar; decorative (TalkBack reads no percentage), empty when unknown. It is
 * the time heard, so it fills from the left in every UI, like the transport under it ([MediaDirection]).
 */
@Composable
private fun StageProgress(progress: Float?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    MediaDirection {
        Box(
            modifier
                .height(4.dp)
                .clearAndSetSemantics {}
                .drawBehind {
                    val r = CornerRadius(size.height / 2f)
                    drawRoundRect(colors.outlineVariant, cornerRadius = r)
                    if (progress != null) {
                        val span = progressSpan(progress, size.width, layoutDirection)
                        drawRoundRect(colors.primary, Offset(span.start, 0f), Size(span.endInclusive - span.start, size.height), r)
                    }
                },
        )
    }
}

/** Contents, bookmark and quote: what an offline audiobook needs, on the sentence heard. And the way to the slider. */
@Composable
private fun StageActions(
    bookmarked: Boolean,
    canActOnSentence: Boolean,
    onOpenContents: () -> Unit,
    onToggleBookmark: () -> Unit,
    onQuote: () -> Unit,
    onBrightness: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onOpenContents) {
            Icon(painterResource(R.drawable.ic_toc), contentDescription = stringResource(R.string.reader_contents))
        }
        IconButton(onClick = onToggleBookmark, enabled = canActOnSentence) {
            Icon(
                painterResource(if (bookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark),
                contentDescription = stringResource(if (bookmarked) R.string.sentence_bookmark_remove else R.string.sentence_bookmark_add),
            )
        }
        IconButton(onClick = onQuote, enabled = canActOnSentence) {
            Icon(painterResource(R.drawable.ic_format_quote), contentDescription = stringResource(R.string.listen_quote_sentence))
        }
        IconButton(onClick = onBrightness) {
            Icon(painterResource(R.drawable.ic_brightness), contentDescription = stringResource(R.string.cd_brightness_expand))
        }
    }
}

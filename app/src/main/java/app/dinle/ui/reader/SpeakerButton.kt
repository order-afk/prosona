package app.dinle.ui.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dinle.R
import app.dinle.ui.common.FittedText
import app.dinle.ui.common.WholeWordText
import kotlinx.coroutines.launch

/** What the Listen stage's icon is doing. Outlives the button, which stands in another place after a rotation. */
@Stable
internal class SpeakerMotion(speaker: ActiveSpeaker) {
    val change = SpeakerChange(speaker)
    val page = PageTurn()
}

/**
 * v1.9.0 spec §5.2: the masks follow [speaker], Sona's page the [paragraph] (null: unknown). Only while [playing]: a
 * sentence skipped in a pause changes the name and the icon at once.
 */
@Composable
internal fun rememberSpeakerMotion(speaker: ActiveSpeaker, paragraph: Any?, playing: Boolean): SpeakerMotion {
    val motion = remember { SpeakerMotion(speaker) }
    val moves by rememberUpdatedState(playing)
    LaunchedEffect(speaker) { motion.change.show(speaker, animate = moves) }
    val turns by rememberUpdatedState(playing && speaker is ActiveSpeaker.Sona)
    val scope = rememberCoroutineScope()
    var before by remember { mutableStateOf(paragraph) }
    LaunchedEffect(paragraph) {
        val starts = paragraph != null && before != null && paragraph != before
        before = paragraph
        // Not in this effect, which the next paragraph cancels: a page that is turning goes on turning.
        if (starts && turns) scope.launch { motion.page.turn() }
    }
    return motion
}

@Composable
private fun voiceName(id: Int?): String? = id?.let { stringResource(R.string.voice_number, it) }

@Composable
private fun EnginePill.name(): String = stringResource(
    when (this) {
        EnginePill.MAIN -> R.string.engine_quality
        EnginePill.MAIN_LOWERED -> R.string.engine_quality_lowered
        EnginePill.LIGHTER -> R.string.engine_eco
        EnginePill.LIGHTER_AUTO -> R.string.engine_eco_auto
    },
)

/** The name, then the voice. Persona: the character, or the narrator, and its number. Sona: the engine that is heard. */
@Composable
private fun speakerWords(speaker: ActiveSpeaker, heard: EnginePill): Pair<String, String?> = when (speaker) {
    is ActiveSpeaker.Character -> speaker.name to voiceName(speaker.voiceId)
    is ActiveSpeaker.Narrator -> stringResource(R.string.cast_narrator) to voiceName(speaker.voiceId)
    is ActiveSpeaker.Sona -> stringResource(R.string.cast_mode_single) to heard.name()
}

/** All of it for TalkBack: also Sona's voice number, and why a lighter voice is heard when nobody chose it. */
@Composable
private fun speakerDescription(speaker: ActiveSpeaker, heard: EnginePill): String {
    val (name, voice) = speakerWords(speaker, heard)
    val number = if (speaker is ActiveSpeaker.Sona) voiceName(speaker.voiceId) else null
    val said = stringResource(R.string.cd_speaker_pill, listOfNotNull(name, voice, number).joinToString(" · "))
    val why = when {
        speaker !is ActiveSpeaker.Sona -> null
        heard == EnginePill.MAIN_LOWERED -> stringResource(R.string.cd_engine_lowered)
        heard == EnginePill.LIGHTER_AUTO -> stringResource(R.string.cd_engine_auto)
        else -> null
    }
    return if (why == null) said else "$said. $why"
}

private val NAME_LINE = 24.sp
private val VOICE_LINE = 20.sp
private val WORDS_GAP = 4.dp

/** Between the icon and the words beside it. */
internal const val VOICE_ICON_GAP_DP: Int = 8

/** "Lighter voice · auto" is the one voice line that is too long for the place beside the cover: it takes two. */
private fun ActiveSpeaker.voiceWraps(heard: EnginePill): Boolean = this is ActiveSpeaker.Sona && (heard == EnginePill.MAIN_LOWERED || heard == EnginePill.LIGHTER_AUTO)

/**
 * The most the standing block takes. While Persona reads it always takes it: a name may have two lines, and the bars over
 * the block must stay as they are from one speaker to the next.
 */
internal fun Density.speakerBlockHeight(speaker: ActiveSpeaker, heard: EnginePill): Dp {
    val names = if (speaker is ActiveSpeaker.Sona) 1 else 2
    val voices = if (speaker.voiceWraps(heard)) 2 else 1
    return SPEAKER_ICON_DP.dp + WORDS_GAP * 2 + (NAME_LINE * names).toDp() + (VOICE_LINE * voices).toDp()
}

/**
 * Who is speaking, on the Listen stage; a tap opens the Listening sheet (narration, voice, and from there the cast).
 * [lying]: the icon beside the words, on one line each; else above them ([speakerBlockHeight]).
 */
@Composable
internal fun SpeakerButton(motion: SpeakerMotion, speaker: ActiveSpeaker, heard: EnginePill, lying: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = speakerDescription(speaker, heard)
    val openLabel = stringResource(R.string.listening_title)
    val change = motion.change
    val shown = change.shown
    val (name, voice) = speakerWords(shown, heard)
    val nameStyle = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, lineHeight = NAME_LINE)
    val voiceStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = VOICE_LINE, fontWeight = FontWeight.Medium)
    // Read in the draw phase only: the words fade over while the masks are apart.
    val fade = Modifier.graphicsLayer { alpha = 1f - change.apart.coerceIn(0f, 1f) }
    val icon: @Composable () -> Unit = { if (shown is ActiveSpeaker.Sona) OpenBook(motion.page) else TheatreMasks(change) }
    val press = modifier
        .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
        .clearAndSetSemantics {
            contentDescription = description
            role = Role.Button
            onClick(openLabel) { onClick(); true }
        }
    if (lying) {
        Row(press.heightIn(min = 56.dp), horizontalArrangement = Arrangement.spacedBy(VOICE_ICON_GAP_DP.dp), verticalAlignment = Alignment.CenterVertically) {
            icon()
            Column(fade.weight(1f, fill = false)) {
                WholeWordText(name, nameStyle, maxLines = 1)
                if (voice != null) VoiceLine(voice, voiceStyle, wraps = false)
            }
        }
    } else {
        val reserved = if (shown is ActiveSpeaker.Sona) 0.dp else LocalDensity.current.speakerBlockHeight(shown, heard)
        Column(press.heightIn(min = reserved), verticalArrangement = Arrangement.spacedBy(WORDS_GAP)) {
            icon()
            WholeWordText(name, nameStyle, fade, maxLines = 2)
            if (voice != null) VoiceLine(voice, voiceStyle, shown.voiceWraps(heard), fade)
        }
    }
}

@Composable
private fun VoiceLine(voice: String, style: TextStyle, wraps: Boolean, modifier: Modifier = Modifier) {
    if (wraps) WholeWordText(voice, style, modifier, maxLines = 2, whole = true) else FittedText(voice, style, modifier, cramped = true)
}

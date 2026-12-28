package app.dinle.ui.reader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.roundToInt

/** The phone's media volume, in its own steps. */
internal interface PhoneVolume {
    val least: Int
    val most: Int
    val index: Int

    /** May throw [SecurityException]: Android refuses a change that would switch Do Not Disturb. */
    fun set(index: Int)
}

/**
 * v1.9.0 spec §5.1: the volume bar's value. It is the phone's media volume and never one of the app's own, so the bar
 * and the volume keys always agree. While a finger is on the bar the bar stands under it; let go ([settle]), it stands
 * on the step the phone really has, which is another one if the phone refused.
 */
@Stable
internal class MediaVolume(private val phone: PhoneVolume) {
    private var finger: Float? by mutableStateOf(null)
    private var onPhone: Float by mutableFloatStateOf(0f)

    /** The stops between silence and the loudest, for a slider's semantics; 0 when there are too many to swipe through. */
    var stops: Int by mutableIntStateOf(0)
        private set

    /** 0..1 */
    val level: Float get() = finger ?: onPhone

    fun set(level: Float, touching: Boolean = false) {
        val wanted = if (level.isNaN()) 0f else level.coerceIn(0f, 1f)
        if (touching) finger = wanted
        val index = phone.least + (wanted * range()).roundToInt()
        if (index != phone.index) {
            try {
                phone.set(index)
            } catch (_: SecurityException) {
                // The bar goes back to where the phone is, which is the answer.
            }
        }
        refresh()
    }

    fun settle() {
        finger = null
        refresh()
    }

    /** The phone's volume or its output (with other steps) changed. */
    fun refresh() {
        val range = range()
        onPhone = if (range == 0) 0f else ((phone.index - phone.least).toFloat() / range).coerceIn(0f, 1f)
        stops = if (range in 1..MOST_SWIPES) range - 1 else 0
    }

    private fun range(): Int = (phone.most - phone.least).coerceAtLeast(0)

    private companion object {
        /** Compose's own slider step is a twentieth of the range. */
        const val MOST_SWIPES = 20
    }
}

/** What TalkBack reads: 0% is silence, and nothing else is. */
internal fun volumePercent(level: Float): Int = if (level <= 0f) 0 else (level * 100).roundToInt().coerceIn(1, 100)

private class MusicStream(private val audio: AudioManager) : PhoneVolume {
    override val least: Int get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) leastFrom28() else 0
    override val most: Int get() = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    override val index: Int get() = audio.getStreamVolume(AudioManager.STREAM_MUSIC)

    /** No flags: the phone's own volume panel would cover the bar. */
    override fun set(index: Int) = audio.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0)

    @RequiresApi(Build.VERSION_CODES.P)
    private fun leastFrom28(): Int = audio.getStreamMinVolume(AudioManager.STREAM_MUSIC)
}

/**
 * The phone's media volume while this is on screen, or null on a device whose volume is fixed (`isVolumeFixed`). It
 * needs no permission. The broadcast is the one AndroidX Media listens to: Android has no public callback for a change
 * by the volume keys. Were it ever withheld, coming back to the screen still reads the volume again.
 */
@Composable
internal fun rememberMediaVolume(): MediaVolume? {
    val context = LocalContext.current
    val audio = remember(context) { context.getSystemService(AudioManager::class.java) } ?: return null
    if (remember(audio) { audio.isVolumeFixed }) return null
    val volume = remember(audio) { MediaVolume(MusicStream(audio)).apply { refresh() } }
    DisposableEffect(context, volume) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = volume.refresh()
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(VOLUME_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    LifecycleResumeEffect(volume) {
        volume.refresh()
        onPauseOrDispose { volume.settle() }
    }
    return volume
}

private const val VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"

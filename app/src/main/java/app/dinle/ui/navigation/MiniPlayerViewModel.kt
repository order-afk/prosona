package app.dinle.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.dinle.core.model.BookId
import app.dinle.core.model.ReadingPosition
import app.dinle.core.tts.PlaybackController
import app.dinle.core.tts.PlaybackStatus
import app.dinle.data.repository.LibraryBook
import app.dinle.domain.library.bookPlace
import app.dinle.ui.common.MiniPlayerItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * v1.1 T2: the mini-player's book while a playback session exists (playing or paused), else null. v1.9.0: with the time left
 * in the chapter, from the same place the Now tab counts from.
 */
class MiniPlayerViewModel(
    private val controller: PlaybackController,
    books: Flow<List<LibraryBook>>,
    positions: Flow<Map<BookId, ReadingPosition>>,
    speed: Flow<Float>,
) : ViewModel() {
    val item: StateFlow<MiniPlayerItem?> = combine(controller.state, books, positions, speed) { player, list, saved, rate ->
        val id = player.bookId?.takeIf { player.status in SESSION } ?: return@combine null
        list.firstOrNull { it.book.id == id }?.let { held ->
            val place = bookPlace(held.book, held.estimatedChars, saved[id], rate)
            MiniPlayerItem(held.book, playing = player.status != PlaybackStatus.PAUSED, chapterMinutes = place.remaining?.chapterMinutes)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Resume when paused; otherwise pause. Never starts a new run: that needs the reader's viewport. */
    fun playPause() {
        if (controller.state.value.status == PlaybackStatus.PAUSED) controller.resume() else controller.pause()
    }

    private companion object {
        val SESSION = setOf(PlaybackStatus.PREPARING, PlaybackStatus.PLAYING, PlaybackStatus.BUFFERING, PlaybackStatus.PAUSED)
    }
}

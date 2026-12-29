package app.dinle.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** v1.9.0 spec §7: what the app shows. QUESTION: nobody has said yet how the screen should look, and there is no book either. */
enum class OpeningView { QUESTION, FULL, EASY }

/**
 * The view that belongs to [settings]. Whether to ask is settled once, at the start: people who update with books in their
 * library keep Full view, and removing the last book asks nothing. One flow for the question and the answer, so that nobody
 * who picks Easy sees Full view first.
 */
fun openingView(settings: Flow<Settings>, hasBooks: suspend () -> Boolean): Flow<OpeningView> = flow {
    val ask = settings.first().screenLayout == null && !hasBooks()
    emitAll(
        settings.map {
            when (it.screenLayout) {
                ScreenLayout.EASY -> OpeningView.EASY
                ScreenLayout.FULL -> OpeningView.FULL
                null -> if (ask) OpeningView.QUESTION else OpeningView.FULL
            }
        },
    )
}.distinctUntilChanged()

package com.maxrave.data.librarysync

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Process-local signal emitted only after a new playback event has been persisted.
 * Android observes this to schedule a debounced SimpCloud upload.
 */
object PlaybackSyncSignal {
    private val mutableEvents = MutableSharedFlow<Unit>(replay = 1, extraBufferCapacity = 1)
    val events = mutableEvents.asSharedFlow()

    fun notifyNewPlayback() {
        mutableEvents.tryEmit(Unit)
    }
}

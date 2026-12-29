package com.ethora.chat.core.store

import com.ethora.chat.core.models.Room
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * Loads the room list, and with `enableRoomsRetry` tries again for a while: a room created moments
 * ago on the host's backend may not be listed yet.
 */
object RoomsRetry {
    const val MAX_RETRIES = 10
    const val DELAY_MS = 7_500L

    /** Is the wanted room listed, or anything at all when none is wanted? */
    internal fun isComplete(rooms: List<Room>, wantedJid: String?): Boolean =
        if (wantedJid.isNullOrBlank()) rooms.isNotEmpty() else findRoomByJid(rooms, wantedJid) != null

    /** Returns the last list received; throws when no attempt was answered. */
    suspend fun load(
        enabled: Boolean,
        wantedJid: String?,
        maxRetries: Int = MAX_RETRIES,
        delayMs: Long = DELAY_MS,
        onPartial: (List<Room>) -> Unit = {},
        fetch: suspend () -> List<Room>
    ): List<Room> {
        var last: List<Room>? = null
        var error: Exception? = null
        for (attempt in 0..(if (enabled) maxRetries else 0)) {
            if (attempt > 0) delay(delayMs)
            try {
                val rooms = fetch()
                last = rooms
                if (!enabled || isComplete(rooms, wantedJid)) return rooms
                if (rooms.isNotEmpty()) onPartial(rooms)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e
            }
        }
        return last ?: throw (error ?: IllegalStateException("No rooms"))
    }
}

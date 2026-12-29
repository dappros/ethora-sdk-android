package com.ethora.chat.core.e2ee

import com.ethora.chat.core.models.Room

/** How a queued attachment may leave the device. */
enum class AttachmentRoute {
    CLEAR,
    SEALED,
    /** Not known yet whether the room is encrypted: it must wait. */
    HOLD;

    companion object {
        /**
         * @param queuedE2ee what was known when the attachment was queued; null when nothing was.
         *   A room that was encrypted then never gets the file in clear, whatever is said now.
         */
        fun of(e2eeEnabled: Boolean, queuedE2ee: Boolean?, room: Room?): AttachmentRoute = when {
            !e2eeEnabled -> if (queuedE2ee == true) HOLD else CLEAR
            room == null || room.isPlaceholder || !room.e2eeKnown -> HOLD
            room.e2ee || queuedE2ee == true -> SEALED
            else -> CLEAR
        }
    }
}

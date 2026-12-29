package com.ethora.chat.core.call.p2p

import com.ethora.chat.core.store.ChatToasts

/** User-facing texts of the p2p call (web `describeMediaError` / `remoteEndNotice`). In the reader's language. */

/** What to show when the camera or microphone could not be opened. */
fun describeMediaError(error: Throwable?): String {
    val text = error?.message.orEmpty().lowercase()
    return when {
        error is SecurityException || text.contains("permission") || text.contains("denied") ->
            ChatToasts.tr("call.error.deviceBlocked")
        text.contains("no camera") || text.contains("not found") ->
            ChatToasts.tr("call.error.deviceNotFound")
        text.contains("in use") || text.contains("busy") ->
            ChatToasts.tr("call.error.deviceInUse")
        else -> ChatToasts.tr("call.error.deviceGeneric")
    }
}

/**
 * What to show when the PEER ended the call for a reason that is a failure rather than a
 * normal hang up / decline. Null means "just close the call".
 */
fun remoteEndNotice(reason: String): String? = when (reason) {
    "media-error" -> ChatToasts.tr("call.error.p2pPeerMedia")
    "connect-timeout", "connection-failed", "negotiation-error", "setup-error" -> ChatToasts.tr("call.error.p2pConnect")
    else -> null
}

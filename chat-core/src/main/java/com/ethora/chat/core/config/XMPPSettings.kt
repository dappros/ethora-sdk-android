package com.ethora.chat.core.config

data class HistoryQoSSettings(
    val maxInFlightHistory: Int = 2,
    val softPauseAfterSendMs: Long = 1200L,
    val activeRoomBoostTtlMs: Long = 8000L,
    /** Rooms joined in parallel by the background sweep after a connect. */
    val joinConcurrency: Int = 5,
    /** Messages the server replays on a room join. 0: history comes from the archive only. */
    val joinHistoryStanzas: Int = 0,
    /** Pause before a room whose join failed is tried again. */
    val presenceFailureBackoffMs: Long = 2000L,
    /** History of the open room goes ahead of every other request. */
    val alwaysPrioritizeActiveRoom: Boolean = true,
    /** Rooms the background preload covers. `ChatConfig.historyPreload.topRooms` wins. */
    val preloadTopKRooms: Int? = null,
    /** Preload in two passes: a preview page, then a full one. */
    val stagedPreloadEnabled: Boolean = true,
    val stagedPreloadFirstPassSize: Int = 1,
    val stagedPreloadSecondPassSize: Int = 15,
    /** Rooms preloaded in parallel. `ChatConfig.historyPreload.concurrency` wins. */
    val stagedPreloadConcurrency: Int? = null
)

/**
 * XMPP connection settings
 */
data class XMPPSettings(
    val xmppServerUrl: String,
    val host: String,
    val conference: String,
    val xmppPingOnSendEnabled: Boolean = true,
    val historyQoS: HistoryQoSSettings = HistoryQoSSettings(),
    /**
     * Keep the socket open while the app is in the background. By default the SDK closes it, so
     * the server delivers pushes, and reopens it on return. A call or a media upload in progress
     * always keeps it open until it ends.
     */
    val keepAliveInBackground: Boolean = false,
    /** Same as [ChatConfig.disableLastRead]. */
    val disableLastRead: Boolean = false
) {
    // Backward-compatible alias used by internal components.
    val devServer: String
        get() = xmppServerUrl
}

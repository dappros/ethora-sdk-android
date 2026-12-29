package com.ethora.chat.core.config

/** What the background history preload of the room list covers. */
enum class HistoryPreloadMode {
    /** The [HistoryPreloadConfig.topRooms] most recently active rooms, a small first page, then a full one. */
    STAGED,

    /** Every room. */
    ALL,

    /** Nothing: a room loads when it is opened. */
    OFF
}

/**
 * Background history preload (RN `historyPreload`). A field left null falls back to the matching
 * `xmppSettings.historyQoS` option, then to the default. A room the user opens always loads first.
 */
data class HistoryPreloadConfig(
    val mode: HistoryPreloadMode? = null,
    /** Rooms, by recent activity, the sweep covers. Default 8. */
    val topRooms: Int? = null,
    /** Rooms loaded in parallel. Default 3. */
    val concurrency: Int? = null
)

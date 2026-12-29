package com.ethora.chat.core.models

import com.google.gson.annotations.SerializedName

/**
 * Room member
 */
data class RoomMember(
    val id: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val xmppUsername: String? = null,
    val banStatus: String? = null,
    val jid: String? = null,
    val name: String? = null,
    val role: String? = null,
    val lastActive: Long? = null,
    val description: String? = null,
    /** Avatar URL when the API sends it (used for the peer avatar of 1:1 rooms). */
    val profileImage: String? = null
)

/**
 * Room type. Backend JSON uses lowercase ("public", "group", "private") —
 * @SerializedName lets Gson deserialize those into the enum. Without this
 * annotation, parsing ApiRoom silently leaves `type` null (Gson is
 * case-sensitive on enum constant names) and rooms fail to render
 * after GET /chats/my or POST /chats.
 */
enum class RoomType {
    @SerializedName("public")
    PUBLIC,

    @SerializedName("group")
    GROUP,

    @SerializedName("private")
    PRIVATE
}

enum class HistoryPreloadState {
    IDLE,
    LOADING,
    DONE,
    ERROR
}

/**
 * Message statistics
 */
data class MessageStats(
    val lastMessageTimestamp: Long? = null,
    val firstMessageTimestamp: Long? = null
)

/**
 * Room model
 */
data class Room(
    val id: String,
    val jid: String,
    val name: String,
    val title: String,
    val usersCnt: Int = 0,
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val roomBg: String? = null,
    val members: List<RoomMember>? = null,
    val type: RoomType? = null,
    val createdAt: String? = null,
    val appId: String? = null,
    val createdBy: String? = null,
    val description: String? = null,
    val isAppChat: Boolean? = null,
    val picture: String? = null,
    val updatedAt: String? = null,
    val lastMessage: LastMessage? = null,
    val lastMessageTimestamp: Long? = null,
    val icon: String? = null,
    val composing: Boolean? = null,
    val composingList: List<String>? = null,
    val lastViewedTimestamp: Long? = null,
    /** XEP-0333 read marker per user: local part -> id of the newest message they displayed.
     *  Mirrors web IRoom.lastDisplayedByUser. Session-only. */
    val lastDisplayedByUser: Map<String, String>? = null,
    /**
     * Web parity (`@ethora/chat-component@26.3.20`, room reducer):
     *   `unreadBaselineTimestamp: i?.lastViewedTimestamp ?? n.unreadBaselineTimestamp
     *                              ?? n.lastViewedTimestamp ?? 0`
     * Frozen baseline used by `computeUnreadForRoom` (a.k.a. web's `AT()`)
     * when `lastViewedTimestamp` is not yet set on this room — e.g. fresh
     * room never opened on this device but the server told us when the user
     * last read it on another device. Without this field, the unread
     * counter could only ever fall back to "0 if lastViewed is unset" OR
     * "all messages are unread" — both wrong. The baseline lets us
     * preserve the cross-device read marker until the user actually
     * opens the room locally.
     */
    val unreadBaselineTimestamp: Long? = null,
    val unreadMessages: Int = 0,
    val pendingMessages: Int = 0,
    val unreadCapped: Boolean = false,
    val noMessages: Boolean? = null,
    val role: String? = null,
    val messageStats: MessageStats? = null,
    val historyComplete: Boolean? = null,
    val historyPreloadState: HistoryPreloadState = HistoryPreloadState.IDLE,
    val isPlaceholder: Boolean = false,
    val presenceReady: Boolean = false,
    /** Per-user mute (web `IRoom.muted`). Null when the backend has not reported it. */
    val muted: Boolean? = null,
    /** Backend marked this room end-to-end encrypted. Only acted on when E2EE is enabled. */
    val e2ee: Boolean = false,
    /** For an entry of `ChatConfig.defaultRooms`: the user may leave it. Default false (web F10). */
    val removable: Boolean? = null,
    /** Unread messages the server reported on GET /chats/my, and when that was. */
    val apiUnreadCount: Int? = null,
    val apiUnreadSeededAt: Long? = null,
    /**
     * [e2ee] is what the server said in this run of the app. False for a placeholder and for a room
     * restored from storage, where `e2ee = false` may only mean "not known". Never stored.
     */
    @Transient val e2eeKnown: Boolean = false
)

/**
 * API-level room representation (matches TypeScript ApiRoom)
 */
data class ApiRoom(
    val name: String,
    val type: RoomType,
    val title: String? = null,
    val description: String? = null,
    val picture: String? = null,
    val members: List<RoomMember>? = null,
    val createdBy: String? = null,
    val appId: String? = null,
    val _id: String? = null,
    val isAppChat: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val __v: Int? = null,
    val reported: Boolean? = null,
    /** Per-user mute, reported by /chats/my only when the backend supports it. */
    val muted: Boolean? = null,
    /** True total; `members` is capped (30) for big public rooms. */
    val usersCnt: Int? = null,
    /** End-to-end encrypted (OMEMO) room, as the backend reports it on GET chats/my. */
    val e2ee: Boolean? = null,
    /** Unread messages for this reader. Untyped: a backend may send anything here. */
    val unreadCount: com.google.gson.JsonElement? = null,
    /** The newest message, for the preview in the room list. */
    val lastMessage: com.google.gson.JsonElement? = null
)

/** A number of zero or more, else null. */
internal fun readApiUnreadCount(value: com.google.gson.JsonElement?): Int? =
    value?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble
        ?.takeIf { it.isFinite() && it >= 0 }?.toInt()

/** The preview of `lastMessage`; null without a text. */
internal fun mapApiLastMessage(value: com.google.gson.JsonElement?): LastMessage? {
    val json = value?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
    fun text(key: String) = json.get(key)?.takeIf { it.isJsonPrimitive }?.asString
    val body = text("body")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val at = com.ethora.chat.core.xmpp.TimestampUtils.getTimestampFromUnknown(text("createdAt"))
    return LastMessage(body = body, date = at.takeIf { it > 0 }?.let { java.util.Date(it) })
}

/**
 * Convenience function to create Room from ApiRoom
 */
fun createRoomFromApi(apiRoom: ApiRoom, conferenceDomain: String, usersArrayLength: Int = 0): Room {
    val jid = "${apiRoom.name}@$conferenceDomain"
    val preview = mapApiLastMessage(apiRoom.lastMessage)
    val unreadCount = readApiUnreadCount(apiRoom.unreadCount)
    return Room(
        id = apiRoom._id ?: apiRoom.name,
        jid = jid,
        name = apiRoom.title ?: apiRoom.name,
        title = apiRoom.title ?: apiRoom.name,
        usersCnt = apiRoom.members
            ?.let { maxOf(apiRoom.usersCnt ?: 0, it.size) }
            ?: apiRoom.usersCnt?.takeIf { it > 0 }
            ?: (usersArrayLength + 1),
        messages = emptyList(),
        isLoading = false,
        roomBg = null,
        members = apiRoom.members,
        type = apiRoom.type,
        createdAt = apiRoom.createdAt,
        appId = apiRoom.appId,
        createdBy = apiRoom.createdBy,
        description = apiRoom.description,
        isAppChat = apiRoom.isAppChat,
        picture = apiRoom.picture,
        updatedAt = apiRoom.updatedAt,
        lastMessage = preview,
        lastMessageTimestamp = preview?.date?.time,
        icon = if (apiRoom.picture != null && apiRoom.picture != "none") apiRoom.picture else null,
        composing = null,
        composingList = null,
        lastViewedTimestamp = 0,
        e2ee = apiRoom.e2ee == true,
        e2eeKnown = true,
        unreadBaselineTimestamp = 0,
        unreadMessages = 0,
        pendingMessages = 0,
        unreadCapped = false,
        noMessages = null,
        role = null,
        messageStats = null,
        historyComplete = null,
        historyPreloadState = HistoryPreloadState.IDLE,
        isPlaceholder = false,
        presenceReady = false,
        muted = apiRoom.muted,
        apiUnreadCount = unreadCount,
        apiUnreadSeededAt = unreadCount?.let { System.currentTimeMillis() }
    )
}

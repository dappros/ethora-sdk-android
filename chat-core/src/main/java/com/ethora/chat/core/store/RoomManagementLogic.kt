package com.ethora.chat.core.store

import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.networking.PublicChat
import com.ethora.chat.core.networking.PublicChatsPage

/**
 * Pure rules behind the room management screens (public directory, report sheet, members),
 * ported from the web modals so they can be tested without a UI.
 */
object RoomManagementLogic {

    /**
     * A report category: [id] is its English name, [labelKey] the UI string key and [api] the
     * lowercase category the server accepts (web `helpers/reportRoom.ts`; `violance` is the
     * server's spelling). Anything else gets 422.
     */
    data class ReportCategory(val id: String, val labelKey: String, val api: String = "other")

    /** Web `ModalReportChat`: the six fixed categories, then `Other` (which asks for details). */
    val REPORT_CATEGORIES: List<ReportCategory> = listOf(
        ReportCategory("Spam", "report.category.spam", "spam"),
        ReportCategory("Violence", "report.category.violence", "violance"),
        ReportCategory("Child Abuse", "report.category.childAbuse", "other"),
        ReportCategory("Pornography", "report.category.pornography", "pornography"),
        ReportCategory("Personal Details", "report.category.personalDetails", "personal details"),
        ReportCategory("Illegal Drugs", "report.category.illegalDrugs", "illegal drugs")
    )
    val OTHER_CATEGORY = ReportCategory("Other", "report.category.other", "other")

    /** `Other` needs the reporter's own words; the fixed categories send an empty text. */
    fun canSubmitReport(category: ReportCategory?, text: String): Boolean = when {
        category == null -> false
        category.id == OTHER_CATEGORY.id -> text.isNotBlank()
        else -> true
    }

    /**
     * The server needs a non-empty `text`: details prefixed with the English name when the pick
     * is folded into `other` (e.g. "Child Abuse: x"), else the English name alone.
     */
    fun reportText(category: ReportCategory, text: String): String {
        val prefix = if (category.api == "other" && category.id != OTHER_CATEGORY.id) category.id else ""
        val details = if (category.id == OTHER_CATEGORY.id) text.trim() else ""
        return listOf(prefix, details).filter { it.isNotEmpty() }.joinToString(": ").ifEmpty { category.id }
    }

    /**
     * Web `canLeaveRoom` (F10): a room listed in `defaultRooms` can be left only when it is
     * `removable`; any other room can. JIDs compare bare and lowercased.
     */
    fun canLeaveRoom(jid: String?, defaultRooms: List<Room>?): Boolean {
        val bare = jid?.substringBefore('/')?.lowercase()?.takeIf { it.isNotBlank() } ?: return true
        val entry = defaultRooms.orEmpty().firstOrNull { it.jid.substringBefore('/').lowercase() == bare } ?: return true
        return entry.removable == true
    }

    fun isModerator(room: Room?): Boolean = room?.role?.lowercase() == "moderator"

    /** Report is offered to everyone but the room's moderators (web F14). */
    fun canReport(room: Room?): Boolean = !isModerator(room)

    /** [canReport], unless the host switched reports off (`features.report = false`). */
    fun showReport(room: Room?, config: ChatConfig?): Boolean = canReport(room) && config?.features?.report != false

    /** Someone already in this 1:1 chat, whichever form of the username either side uses. */
    fun privateRoomWith(rooms: List<Room>, peer: String, e2ee: Boolean = false): Room? {
        val key = BlockedUsers.keyOf(peer)
        if (key.isEmpty()) return null
        val self = BlockedUsers.keyOf(UserStore.currentUser.value?.xmppUsername)
        return rooms.firstOrNull { room ->
            room.type == RoomType.PRIVATE && room.e2ee == e2ee &&
                room.members.orEmpty().any { BlockedUsers.keyOf(it.xmppUsername) == key && key != self }
        }
    }

    /** The picture is changed by the owner side of a chat; a plain participant only looks (RN `canEditIcon`). */
    fun canEditIcon(room: Room, config: ChatConfig?): Boolean =
        config?.disableChatInfo?.disableIconEdit != true && config?.disableRoomConfig != true &&
            room.type != RoomType.PRIVATE && !room.role.isNullOrBlank() && room.role !in setOf("participant", "none", "visitor")

    /** A moderator removes anyone but themselves, in any chat that is not 1:1. */
    fun canRemoveMember(room: Room, member: RoomMember, selfXmppUsername: String?): Boolean =
        isModerator(room) && room.type != RoomType.PRIVATE && !member.xmppUsername.isNullOrBlank() &&
            member.xmppUsername.substringBefore('@') != selfXmppUsername.orEmpty().substringBefore('@')

    /** What a member is called: first and last name, else the display name, else null. */
    fun memberName(member: RoomMember): String? =
        "${member.firstName.orEmpty()} ${member.lastName.orEmpty()}".trim().ifEmpty { member.name.orEmpty().trim() }.ifEmpty { null }

    /** People count under a chat's name: a 1:1 chat never shows more than two. */
    fun memberCount(room: Room, loaded: Int = 0): Int {
        val count = maxOf(room.usersCnt, room.members?.size ?: 0, loaded)
        return if (room.type == RoomType.PRIVATE) minOf(count, 2) else count
    }

    /** Badge text; null when there is nothing unread. */
    fun unreadLabel(room: Room): String? = when {
        room.unreadMessages <= 0 -> null
        room.unreadCapped -> "${room.unreadMessages}+"
        else -> room.unreadMessages.toString()
    }

    /** Delete chat and edit name/description: moderators of non-private rooms (web F14/F15). */
    fun canManageRoom(room: Room?, roomConfigDisabled: Boolean): Boolean =
        isModerator(room) && room?.type != RoomType.PRIVATE && !roomConfigDisabled

    /** Peer of a 1:1 room (web F21): the member that is not me. */
    fun privatePeer(room: Room?, selfXmppUsername: String?): com.ethora.chat.core.models.RoomMember? {
        if (room?.type != RoomType.PRIVATE) return null
        val self = selfXmppUsername.orEmpty().substringBefore('@')
        return room.members.orEmpty().firstOrNull {
            val local = it.xmppUsername.orEmpty().substringBefore('@')
            local.isNotEmpty() && local != self
        }
    }

    /** Room avatar: its icon, else for a 1:1 room the peer's photo (web F21). */
    fun roomAvatar(room: Room?, selfXmppUsername: String?): String? =
        room?.icon?.takeIf { it.isNotBlank() && it != "none" }
            ?: privatePeer(room, selfXmppUsername)?.profileImage?.takeIf { it.isNotBlank() }

    /** Only a moderator of a group chat adds or removes members (web ChatProfileModal). */
    fun canManageMembers(room: Room): Boolean =
        room.role == "moderator" && room.type == RoomType.GROUP

    /** The xmppUsername to invite, or null when the input is not a usable user id. */
    fun normalizeMemberInput(raw: String): String? =
        raw.trim().takeIf { it.length >= 3 && it.none { c -> c.isWhitespace() } }

    /** Bare names (JID localparts) of the rooms the user is already in. */
    fun joinedNames(rooms: List<Room>): Set<String> = rooms.map { it.jid.substringBefore("@") }.toSet()

    /** Filter on the title and description of the chats loaded so far (case-insensitive). */
    fun filterPublicChats(items: List<PublicChat>, filter: String): List<PublicChat> {
        val needle = filter.trim().lowercase()
        if (needle.isEmpty()) return items
        return items.filter { it.title.lowercase().contains(needle) || it.description.lowercase().contains(needle) }
    }

    /** Appends a page, skipping chats already listed; the first page replaces the list. */
    fun mergePublicChats(existing: List<PublicChat>, page: PublicChatsPage, offset: Int): List<PublicChat> {
        if (offset == 0) return page.items
        val seen = existing.mapTo(HashSet()) { it.name }
        return existing + page.items.filter { it.name !in seen }
    }

    fun hasMorePublicChats(nextOffset: Int, total: Int): Boolean = nextOffset < total

    fun publicChatInitial(chat: PublicChat): String =
        (chat.title.ifBlank { chat.name }).trim().take(1).uppercase().ifEmpty { "#" }
}

package com.ethora.chat.core.store

import com.ethora.chat.core.models.Room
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

package com.ethora.chat.core.e2ee

/**
 * Who an encrypted message is encrypted for. The room list embeds only a page of a big room's
 * members, and a message encrypted for part of the room is unreadable for the rest.
 */
internal class RoomRoster(
    private val ttlMs: Long = 60_000L,
    private val now: () -> Long = System::currentTimeMillis,
    private val fetch: suspend (roomJid: String) -> Answer
) {
    /** [total]: how many members the server counts now, null when it does not say. */
    class Answer(val accounts: List<String>, val total: Int?)

    class UnknownMembersException(message: String) : Exception("$MEMBERS_UNKNOWN: $message")

    private class Entry(val at: Long, val expected: Int, val accounts: List<String>)

    private val cache = java.util.concurrent.ConcurrentHashMap<String, Entry>()

    /** @throws UnknownMembersException when not every member is known: the message must not go out. */
    suspend fun resolve(roomJid: String, known: List<String>, expected: Int): List<String> {
        if (isComplete(known, expected)) return known
        // Another count than last time: somebody came or left.
        cache[roomJid]?.takeIf { now() - it.at < ttlMs && it.expected == expected }?.let { return it.accounts }
        val answer = try {
            fetch(roomJid)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            throw UnknownMembersException(e.message ?: e.javaClass.simpleName)
        }
        val found = answer.accounts.distinct()
        if (found.isEmpty()) throw UnknownMembersException("no members returned")
        val accounts = if (found.size < known.size) known else found
        // The room list's count may be old, the one in the answer is not.
        val needed = answer.total ?: expected
        if (accounts.size < needed) throw UnknownMembersException("${accounts.size} of $needed members returned")
        cache[roomJid] = Entry(now(), expected, accounts)
        return accounts
    }

    fun clear() = cache.clear()

    companion object {
        const val MEMBERS_UNKNOWN = "omemo_members_unknown"

        fun isComplete(known: List<String>, expected: Int): Boolean = known.isNotEmpty() && known.size >= expected
    }
}

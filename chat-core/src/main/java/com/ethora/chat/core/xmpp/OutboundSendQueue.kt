package com.ethora.chat.core.xmpp

/**
 * Text sends made while there is no live stream (RN `networking/outboundQueue.ts`).
 * Process-wide on purpose: the client instance itself may be replaced while a send waits.
 * An item that outlives its window is handed back as expired exactly once, so a message is
 * either replayed or marked failed, never both.
 */
object OutboundSendQueue {
    /** RN: a 10 s send watchdog, extended once while offline. */
    const val TTL_MS = 20_000L

    class Item(
        val id: String,
        val roomJid: String,
        val enqueuedAt: Long,
        val ttlMs: Long = TTL_MS,
        /** Replays the original send on a live client. Returns the message id, or null when it failed. */
        val send: suspend (XMPPClient) -> String?
    )

    private val items = ArrayDeque<Item>()

    /** Adds [item]; an entry with the same id is replaced in place (a retry keeps its position). */
    @Synchronized
    fun enqueue(item: Item) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) items[index] = item else items.addLast(item)
    }

    /** Puts back an item whose replay hit a dropped stream, ahead of everything newer. */
    @Synchronized
    fun requeueFirst(item: Item) {
        items.removeAll { it.id == item.id }
        items.addFirst(item)
    }

    /** Next item in FIFO order that is still inside its window. Expired ones stay for [takeExpired]. */
    @Synchronized
    fun poll(now: Long): Item? {
        val index = items.indexOfFirst { now - it.enqueuedAt < it.ttlMs }
        return if (index < 0) null else items.removeAt(index)
    }

    /** Removes and returns the item [id] when its window has passed. */
    @Synchronized
    fun takeExpired(id: String, now: Long): Item? {
        val index = items.indexOfFirst { it.id == id && now - it.enqueuedAt >= it.ttlMs }
        return if (index < 0) null else items.removeAt(index)
    }

    @Synchronized
    fun remove(id: String) {
        items.removeAll { it.id == id }
    }

    @Synchronized
    fun clear() = items.clear()

    @Synchronized
    fun size(): Int = items.size
}

package com.ethora.chat.core.i18n

import com.ethora.chat.core.models.MessageTranslation
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Outcome of one on-demand translation IQ (web `requestTranslation.xmpp.ts`). */
sealed interface TranslationRequestResult {
    data class Done(val translations: Map<String, MessageTranslation>) : TranslationRequestResult
    /** The server does not run mod_translate in `on_demand` mode: stop asking this session. */
    object Unsupported : TranslationRequestResult
    data class Failed(val reason: String) : TranslationRequestResult
}

/**
 * Session scheduler for on-demand translations (web `utils/onDemandTranslation.ts`, T3):
 * key `room|archiveId|lang`, numeric archive ids only, at most [MAX_CONCURRENT] in flight, the
 * rest FIFO; a key in flight is shared; a failed key is not asked again unless forced; once the
 * server says `unsupported`, nothing more is asked this session. A queued request whose holders
 * all gave up is dropped; a forced (clicked) one always runs.
 */
object OnDemandTranslation {
    const val MAX_CONCURRENT = 4
    const val ON_DEMAND_DWELL_MS = 700L
    private val NUMERIC_ID = Regex("^\\d+$")

    /** Sends the IQ; set by the XMPP client when it connects. */
    @Volatile
    var requester: (suspend (roomJid: String, archiveId: String, lang: String) -> TranslationRequestResult)? = null

    private class Entry(
        val key: String,
        val run: suspend () -> TranslationRequestResult,
        val result: CompletableDeferred<TranslationRequestResult> = CompletableDeferred(),
        var holders: Int = 0,
        var pinned: Boolean = false,
        var started: Boolean = false
    )

    private val lock = Any()
    private val entries = HashMap<String, Entry>()
    private val queue = ArrayDeque<Entry>()
    private val failed = HashSet<String>()
    private var running = 0
    @Volatile
    private var unsupported = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun isAvailable(): Boolean = requester != null && !unsupported

    fun canRequest(archiveId: String?): Boolean = isAvailable() && archiveId != null && NUMERIC_ID.matches(archiveId)

    fun key(roomJid: String, archiveId: String, lang: String) = "$roomJid|$archiveId|$lang"

    /**
     * Asks for [archiveId] in [lang]. [onStart] runs when the request is queued (mark pending),
     * [onSettle] with the translations (null on failure). Returns a cancel handle for the
     * caller's hold; cancelling never stops a request already sent.
     */
    fun request(
        roomJid: String,
        archiveId: String,
        lang: String,
        force: Boolean = false,
        onStart: () -> Unit = {},
        onSettle: (Map<String, MessageTranslation>?) -> Unit = {}
    ): (() -> Unit)? {
        val send = requester ?: return null
        if (unsupported || !NUMERIC_ID.matches(archiveId)) return null
        val key = key(roomJid, archiveId, lang)
        val entry: Entry
        synchronized(lock) {
            if (!force && key in failed) return null
            val existing = entries[key]
            if (existing != null) {
                entry = existing
            } else {
                entry = Entry(key, { send(roomJid, archiveId, lang) })
                entries[key] = entry
                queue.addLast(entry)
                onStart()
            }
            entry.holders++
            if (force) entry.pinned = true
        }
        scope.launch {
            val result = entry.result.await()
            onSettle((result as? TranslationRequestResult.Done)?.translations)
        }
        pump()
        var released = false
        return {
            synchronized(lock) {
                if (!released) {
                    released = true
                    entry.holders--
                    if (entry.holders <= 0 && !entry.pinned && !entry.started) {
                        queue.remove(entry)
                        entries.remove(entry.key)
                        entry.result.complete(TranslationRequestResult.Failed("cancelled"))
                    }
                }
            }
        }
    }

    private fun pump() {
        while (true) {
            val next = synchronized(lock) {
                if (running >= MAX_CONCURRENT || queue.isEmpty()) null
                else queue.removeFirst().also { it.started = true; running++ }
            } ?: return
            scope.launch {
                val result = try {
                    next.run()
                } catch (e: Exception) {
                    TranslationRequestResult.Failed(e.message ?: "error")
                }
                synchronized(lock) {
                    running--
                    entries.remove(next.key)
                    when (result) {
                        is TranslationRequestResult.Unsupported -> unsupported = true
                        is TranslationRequestResult.Failed -> failed.add(next.key)
                        is TranslationRequestResult.Done -> failed.remove(next.key)
                    }
                }
                next.result.complete(result)
                pump()
            }
        }
    }

    /** Logout / tests. */
    fun reset() {
        synchronized(lock) {
            entries.clear()
            queue.clear()
            failed.clear()
            running = 0
            unsupported = false
        }
    }
}

package com.ethora.chat.core.call.booking

import android.content.Context
import android.content.SharedPreferences
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.models.createRoomFromApi
import com.ethora.chat.core.models.ApiRoom
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Opening a scheduled call by slug: deep links, held links and the reminder push
 * (RN `booking/openScheduledCall`, `pendingScheduledCall.ts`). Opening never starts media:
 * it shows the pre-join sheet; only "Join call" there places the call.
 */
object ScheduledCallOpener {
    sealed interface PreJoin {
        val slug: String
        data class Loading(override val slug: String) : PreJoin
        data class Failed(override val slug: String, val reason: String) : PreJoin
        data class Ready(override val slug: String, val details: ScheduledCallDetails, val roomJid: String) : PreJoin
    }

    enum class Outcome { OPENING, PENDING }

    const val PENDING_TTL_MS = 1_800_000L
    private const val PREFS = "ethora_booking"
    private const val KEY_PENDING = "ethora_pending_scheduled_call"

    private val _preJoin = MutableStateFlow<PreJoin?>(null)
    val preJoin: StateFlow<PreJoin?> = _preJoin.asStateFlow()

    /** Rooms to bring on screen (the chat root selects them). */
    private val _openRoom = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val openRoom: SharedFlow<String> = _openRoom.asSharedFlow()

    @Volatile private var hosts: List<String>? = null
    @Volatile private var schemes: List<String>? = null
    @Volatile private var prefs: SharedPreferences? = null
    @Volatile private var pending: Pair<String, Long>? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /** Callable before the chat is mounted. */
    fun configureScheduledCallLinks(hosts: List<String>? = null, schemes: List<String>? = null) {
        this.hosts = hosts
        this.schemes = schemes
    }

    /** Restores a held link once per process; a link that arrived meanwhile wins. */
    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (pending == null) {
            val raw = prefs?.getString(KEY_PENDING, null) ?: return
            runCatching {
                val o = com.google.gson.JsonParser.parseString(raw).asJsonObject
                pending = o.get("slug").asString to o.get("at").asLong
            }
        }
    }

    fun parseScheduledCallLink(url: String): String? {
        val config = ChatStore.getConfig()?.scheduledCalls
        return ScheduledCallRules.parseLink(url, hosts ?: config?.hosts, schemes ?: config?.schemes)
    }

    /** Parse + open; false for any other URL so host routing continues. */
    fun handleScheduledCallUrl(url: String): Boolean {
        val slug = parseScheduledCallLink(url) ?: return false
        openScheduledCall(slug)
        return true
    }

    /** Reminder push tap; check it before the generic room-open handling. */
    fun handleScheduledCallPush(data: Map<String, String?>): Boolean {
        val slug = ScheduledCallRules.slugFromPush(data) ?: return false
        openScheduledCall(slug)
        return true
    }

    private fun isReady(): Boolean {
        if (UserStore.token.value.isNullOrBlank() || ChatStore.getConfig() == null) return false
        val status = com.ethora.chat.core.store.ConnectionStore.state.value.status
        return status == com.ethora.chat.core.store.ChatConnectionStatus.ONLINE
    }

    fun openScheduledCall(slug: String, now: Long = System.currentTimeMillis()): Outcome {
        if (!ScheduledCallRules.isValidSlug(slug)) return Outcome.PENDING
        if (!isReady()) {
            pending = slug to now
            prefs?.edit()?.putString(KEY_PENDING, """{"slug":"$slug","at":$now}""")?.apply()
            return Outcome.PENDING
        }
        resolve(slug)
        return Outcome.OPENING
    }

    /** Re-check a held link (call on every user / connection change). */
    fun tryOpenPending(now: Long = System.currentTimeMillis()) {
        val (slug, at) = pending ?: return
        if (now - at > PENDING_TTL_MS) {
            clearPending()
            return
        }
        if (!isReady()) return
        clearPending()
        resolve(slug)
    }

    private fun clearPending() {
        pending = null
        prefs?.edit()?.remove(KEY_PENDING)?.apply()
    }

    fun dismissPreJoin() {
        _preJoin.value = null
    }

    /** Shows an already loaded call (Join on an invite card). */
    fun showReady(details: ScheduledCallDetails) {
        val jid = roomJidOf(details)
        _preJoin.value = PreJoin.Ready(details.call.slug, details, jid)
    }

    private fun roomJidOf(details: ScheduledCallDetails): String =
        details.chatJid ?: "${details.chatName ?: details.call.chatName}@${ChatStore.getEffectiveConference()}"

    private fun resolve(slug: String) {
        _preJoin.value = PreJoin.Loading(slug)
        scope.launch {
            val details = try {
                ScheduledCallsAPIHelper.getScheduledCall(slug)
            } catch (e: ScheduledCallApiError) {
                fail(slug, if (e.reason == "not-a-member" || e.reason == "not-found") e.reason else "network")
                return@launch
            } catch (e: Exception) {
                fail(slug, "network")
                return@launch
            }
            if (details.call.status == "cancelled") {
                fail(slug, "cancelled")
                return@launch
            }
            val jid = roomJidOf(details)
            if (RoomStore.getRoomByJid(jid) == null) {
                val type = when (details.chatType) {
                    "private" -> RoomType.PRIVATE
                    "group" -> RoomType.GROUP
                    else -> RoomType.PUBLIC
                }
                RoomStore.addRoom(
                    createRoomFromApi(
                        ApiRoom(name = jid.substringBefore('@'), type = type, title = details.chatTitle ?: details.chatName),
                        jid.substringAfter('@')
                    )
                )
            }
            _openRoom.tryEmit(jid)
            _preJoin.value = PreJoin.Ready(slug, details, jid)
        }
    }

    private fun fail(slug: String, reason: String) {
        _preJoin.value = PreJoin.Failed(slug, reason)
        try {
            ChatStore.getConfig()?.scheduledCalls?.onOpenError?.invoke(slug, reason)
        } catch (e: Exception) {
            android.util.Log.w("ScheduledCallOpener", "onOpenError threw", e)
        }
    }
}

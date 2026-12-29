package com.ethora.chat.core.call

import com.ethora.chat.core.networking.CallsAPIHelper
import com.ethora.chat.core.store.ChatStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** What the user did with an incoming-call push (RN `CallPushIntent`). */
enum class CallPushIntent { RING, ANSWER, DECLINE }

/**
 * Applies an incoming-call push (RN `incomingCallFromPush.ts`). A tap on the notification only
 * RINGS the in-app screen; the call is answered or declined by the matching button alone.
 *
 * A push that starts the app arrives before the chat is configured: it is held until the config
 * is there, inside the call's answer window.
 */
object CallPushActions {
    internal data class Held(val data: Map<String, String?>, val intent: CallPushIntent, val answerUntil: Long)

    private val scope by lazy { CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()) }
    private var held: Held? = null
    private var waiting: Job? = null

    /** Returns false only when [data] is not an incoming-call push. */
    fun handle(
        data: Map<String, String?>,
        intent: CallPushIntent = CallPushIntent.RING,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        if (!CallPush.isCallPush(data)) return false
        val until = CallPush.answerUntil(CallPush.parse(data), now)
            ?: (now + CallTiming.CALL_RING_TIMEOUT_MS - CallTiming.CALL_ANSWER_BUFFER_MS)
        if (intent != CallPushIntent.DECLINE && ChatStore.getConfig() == null) {
            if (until > now) hold(Held(data, intent, until))
            return true
        }
        apply(data, intent, now)
        return true
    }

    /** A repeated ring of the same call keeps the Answer the user already tapped. */
    internal fun merge(queued: Held?, next: Held): Held {
        val callId = CallPush.parse(next.data).callId
        if (queued == null || callId == null || CallPush.parse(queued.data).callId != callId) return next
        return next.copy(
            intent = if (next.intent == CallPushIntent.RING) queued.intent else next.intent,
            answerUntil = minOf(queued.answerUntil, next.answerUntil)
        )
    }

    @Synchronized
    private fun hold(next: Held) {
        held = merge(held, next)
        if (waiting?.isActive == true) return
        waiting = scope.launch {
            ChatStore.config.filterNotNull().first()
            val ready = synchronized(this@CallPushActions) { held.also { held = null } } ?: return@launch
            val now = System.currentTimeMillis()
            if (now < ready.answerUntil) apply(ready.data, ready.intent, now)
        }
    }

    private fun apply(data: Map<String, String?>, intent: CallPushIntent, now: Long) {
        val parsed = CallPush.parse(data)
        if (!isCurrent(parsed)) {
            if (intent == CallPushIntent.DECLINE) {
                declineUnseen(parsed)
                return
            }
            CallSignaling.ringFromPush(data, now = now)
        }
        val call = CallStore.snapshot()
        if (call.phase != CallPhase.RINGING_INCOMING || !isCurrent(parsed)) return
        when (intent) {
            CallPushIntent.RING -> Unit
            CallPushIntent.ANSWER -> CallService.acceptIncoming()
            CallPushIntent.DECLINE -> CallService.declineIncoming(null)
        }
    }

    /** The push is about the call on screen (the live stanza may have come first). */
    private fun isCurrent(parsed: ParsedCallPush): Boolean {
        val call = CallStore.snapshot()
        if (call.phase == CallPhase.IDLE || call.phase == CallPhase.ERROR) return false
        return if (parsed.callId != null && call.callId != null) parsed.callId == call.callId
        else parsed.roomBareName != null && parsed.roomBareName == call.roomBareName
    }

    /** Declined while nothing rings in the app: the server tells the caller (1:1 only). */
    private fun declineUnseen(parsed: ParsedCallPush) {
        synchronized(this) {
            if (parsed.callId != null && held?.let { CallPush.parse(it.data).callId } == parsed.callId) held = null
        }
        if (!parsed.isGroup) CallsAPIHelper.reportCallState(CallsAPIHelper.CallStateReport.DECLINE, parsed.callId)
        HandledCalls.mark(parsed.callId, parsed.roomBareName)
    }

    internal fun resetForTests() = synchronized(this) {
        waiting?.cancel()
        waiting = null
        held = null
    }
}

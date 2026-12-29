package com.ethora.chat.ui.call

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ethora.chat.core.call.CallPush
import com.ethora.chat.core.call.CallPushText
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallPushActions
import com.ethora.chat.core.call.CallPushIntent
import com.ethora.chat.core.call.CallSignaling
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.call.CallTiming
import com.ethora.chat.core.call.HandledCalls
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import kotlinx.coroutines.launch

/**
 * The incoming-call notification for a call push that arrives while the app is not in front
 * (or not running): ring tone, full-screen intent, and "Accept" / "Decline" actions.
 *
 * The host's messaging service calls [show] with the push `data`. A tap (or the full-screen
 * intent) opens the app and only RINGS there; "Accept" opens it and answers. Both come back
 * through [handleLaunchIntent]. "Decline" tells the server without opening the app. The
 * notification goes as soon as the call stops ringing on this device.
 */
object IncomingCallNotifier {
    const val EXTRA_ANSWER = "ethora_call_answer"
    const val EXTRA_DATA = "ethora_call_data"
    internal const val EXTRA_EXPAND = "ethora_call_expand"
    private const val CHANNEL_ID = "ethora_incoming_call"
    private const val NOTIFICATION_ID = 7422

    /** The call the notification is about. */
    private data class Shown(val callId: String?, val room: String?)

    @Volatile
    private var shown: Shown? = null

    @Volatile
    private var watchedBy: Context? = null

    /** Takes the notification down when its call is answered, declined, cancelled or over. */
    @Synchronized
    private fun watch(app: Context) {
        if (watchedBy != null) return
        watchedBy = app
        CallSignaling.onCallOver = { callId, room ->
            val current = shown
            if (current != null && isSameCall(current.callId, current.room, callId, room)) cancel(app)
        }
        CallUi.scope.launch {
            var ringing = false
            CallStore.state.collect { call ->
                val now = call.phase == CallPhase.RINGING_INCOMING
                if (ringing && !now) cancel(app)
                ringing = now
            }
        }
    }

    /** By call id when both sides know it, else by room. */
    internal fun isSameCall(callId: String?, room: String?, otherId: String?, otherRoom: String?): Boolean =
        if (!callId.isNullOrBlank() && !otherId.isNullOrBlank()) callId == otherId
        else !room.isNullOrBlank() && room == otherRoom

    /** Shows the notification. Returns false when the payload is not a call push. */
    fun show(context: Context, data: Map<String, String>): Boolean {
        if (!CallPush.isCallPush(data)) return false
        val app = context.applicationContext
        ensureChannel(app)
        val now = System.currentTimeMillis()
        val payload = HashMap(data)
        // A push without a deadline gets one from its arrival, so a later Answer keeps the original window.
        if (payload["expiresAt"].isNullOrBlank()) payload["expiresAt"] = (now + CallTiming.CALL_RING_TIMEOUT_MS).toString()
        val parsed = CallPush.parse(payload)
        if (HandledCalls.isHandled(parsed.callId, parsed.roomBareName, now)) return false
        val answerUntil = CallPush.answerUntil(parsed, now) ?: (now + CallTiming.CALL_RING_TIMEOUT_MS - CallTiming.CALL_ANSWER_BUFFER_MS)
        // Too late to answer: an expired call never rings.
        if (answerUntil <= now) return false

        val ringIntent = launchIntent(app, payload, answer = false, code = 9) ?: return false
        val answerIntent = launchIntent(app, payload, answer = true, code = 10) ?: return false
        val decline = Intent(app, IncomingCallActionReceiver::class.java).apply {
            action = IncomingCallActionReceiver.ACTION_DECLINE
            putExtra(EXTRA_DATA, payload)
        }
        val declineIntent = PendingIntent.getBroadcast(
            app, 11, decline, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(CallPushText.title(parsed))
            .setContentText(CallPushText.body(parsed))
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setTimeoutAfter(answerUntil - now)
            .setContentIntent(ringIntent)
            .setFullScreenIntent(ringIntent, true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, ChatToasts.tr("call.action.decline"), declineIntent)
            .addAction(android.R.drawable.sym_action_call, ChatToasts.tr("call.action.accept"), answerIntent)
            .build()
        shown = Shown(parsed.callId, parsed.roomBareName)
        watch(app)
        return try {
            NotificationManagerCompat.from(app).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted.
            false
        }
    }

    private fun launchIntent(app: Context, payload: HashMap<String, String>, answer: Boolean, code: Int): PendingIntent? {
        val intent = app.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ANSWER, answer)
            putExtra(EXTRA_DATA, payload)
        } ?: return null
        return PendingIntent.getActivity(app, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(context: Context) {
        shown = null
        NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
    }

    /**
     * Call from the activity's `onCreate` / `onNewIntent`. When the intent came from a call
     * notification, rings (a tap) or answers ("Accept") the call, opens the running one, and
     * returns true. A push that started the app waits until the chat is configured.
     */
    fun handleLaunchIntent(context: Context, intent: Intent?): Boolean {
        if (intent?.getBooleanExtra(EXTRA_EXPAND, false) == true) {
            intent.removeExtra(EXTRA_EXPAND)
            CallUi.setMinimized(false)
            return true
        }
        if (intent?.hasExtra(EXTRA_DATA) != true) return false
        @Suppress("UNCHECKED_CAST", "DEPRECATION")
        val data = intent.getSerializableExtra(EXTRA_DATA) as? Map<String, String> ?: return false
        val answer = intent.getBooleanExtra(EXTRA_ANSWER, false)
        // Consumed: a recreated activity gets the same intent again.
        intent.removeExtra(EXTRA_ANSWER)
        intent.removeExtra(EXTRA_DATA)
        // After a tap the notification keeps sounding until the call is answered or gone.
        if (answer) cancel(context)
        val handled = CallPushActions.handle(data, if (answer) CallPushIntent.ANSWER else CallPushIntent.RING)
        if (!answer && ChatStore.getConfig() != null && CallStore.snapshot().phase != CallPhase.RINGING_INCOMING) cancel(context)
        return handled
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        // Created again each time: the name follows the app language, the rest stays as the user set it.
        val channel = NotificationChannel(CHANNEL_ID, ChatToasts.tr("call.incoming"), NotificationManager.IMPORTANCE_HIGH).apply {
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }
}

/** "Decline" tap on the incoming-call notification. */
class IncomingCallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_DECLINE) return
        @Suppress("UNCHECKED_CAST", "DEPRECATION")
        val data = intent.getSerializableExtra(IncomingCallNotifier.EXTRA_DATA) as? Map<String, String>
        IncomingCallNotifier.cancel(context)
        if (data != null) CallPushActions.handle(data, CallPushIntent.DECLINE)
    }

    companion object {
        const val ACTION_DECLINE = "com.ethora.chat.call.DECLINE"
    }
}

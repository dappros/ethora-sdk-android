package com.ethora.chat.ui.call

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallState
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.store.ChatToasts
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Keeps the process (and the microphone and camera) alive while a call is on, and shows the
 * ongoing-call notification: the running time, "Hang up", mute and camera buttons, and a tap to
 * return to the call (RN `useOngoingCallNotification`).
 *
 * Started by [CallOverlayHost] when the media session begins, stopped from the call release
 * hook, so it never outlives the call. It follows the call by itself: the screen may be gone.
 */
class CallForegroundService : Service() {
    private var following: Job? = null

    /** What the notification shows; compared, so it is posted again only when one of these changed. */
    internal data class Content(
        val name: String?,
        val video: Boolean,
        val since: Long?,
        val connected: Boolean,
        val micOn: Boolean,
        val cameraOn: Boolean
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_HANGUP -> {
                CallService.hangUp(null)
                finish()
                return START_NOT_STICKY
            }
            ACTION_MIC -> CallMedia.toggleMic()
            ACTION_CAMERA -> CallMedia.toggleCamera()
        }
        if (CallStore.snapshot().phase == CallPhase.IDLE) {
            // The call ended before the service was up, or a button of a notification that outlived it.
            finish()
            return START_NOT_STICKY
        }
        val type = foregroundTypes(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && type == 0) {
            // Android 14 refuses a microphone/camera service without the matching permission.
            startPending = false
            stopSelf()
            return START_NOT_STICKY
        }
        if (!enterForeground()) {
            // Not allowed to start from here (background start restriction): the call goes on without it.
            stopSelf()
            return START_NOT_STICKY
        }
        if (following == null) {
            following = CallUi.scope.launch {
                combine(CallStore.state, CallMedia.snapshot) { call, media -> call to media }
                    .distinctUntilChanged { a, b ->
                        a.first.phase == b.first.phase && contentOf(a.first, a.second) == contentOf(b.first, b.second)
                    }
                    .collect { (call, media) ->
                        if (call.phase == CallPhase.IDLE) {
                            // Also covers a call that ended while this start was still on its way.
                            stopForegroundAndSelf()
                        } else {
                            getSystemService(NotificationManager::class.java)
                                ?.notify(NOTIFICATION_ID, buildNotification(this@CallForegroundService, contentOf(call, media)))
                        }
                    }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        following?.cancel()
        following = null
        super.onDestroy()
        getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
    }

    /** Shows the notification the system demands after `startForegroundService`. */
    private fun enterForeground(): Boolean = try {
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID,
            buildNotification(this, contentOf(CallStore.snapshot(), CallMedia.snapshot.value)), foregroundTypes(this)
        )
        true
    } catch (e: Exception) {
        false
    } finally {
        startPending = false
    }

    /** Stops; a start still owed its notification gets it first, or the system kills the app. */
    private fun finish() {
        if (startPending) enterForeground()
        stopForegroundAndSelf()
    }

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val ACTION_HANGUP = "com.ethora.chat.call.HANGUP"
        internal const val ACTION_MIC = "com.ethora.chat.call.MIC"
        internal const val ACTION_CAMERA = "com.ethora.chat.call.CAMERA"
        private const val NOTIFICATION_ID = 7421
        private const val CHANNEL_ID = "ethora_ongoing_call"

        @Volatile
        private var appContext: Context? = null
        private var hookRegistered = false

        /**
         * `startForegroundService` was called and `startForeground` not yet. Stopping the service in
         * between crashes the app, so [stop] leaves it to [onStartCommand].
         */
        @Volatile
        internal var startPending = false

        internal fun contentOf(call: CallState, media: CallMediaSnapshot) = Content(
            name = call.roomName?.takeIf { it.isNotBlank() } ?: media.remoteName,
            video = call.kind == CallKind.VIDEO,
            since = call.connectedAt,
            connected = media.connected,
            micOn = media.micOn,
            cameraOn = media.cameraOn
        )

        /** The service types the granted permissions allow (a type without its permission is refused on Android 14). */
        internal fun foregroundTypes(context: Context): Int {
            var type = 0
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (granted(context, Manifest.permission.RECORD_AUDIO)) type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                if (granted(context, Manifest.permission.CAMERA)) type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            }
            return type
        }

        private fun granted(context: Context, permission: String) =
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

        /** Starts (or refreshes) the service for the active call. */
        fun start(context: Context) {
            // The call ended before its screen got here: nothing to keep alive.
            if (CallStore.snapshot().phase == CallPhase.IDLE) return
            val app = context.applicationContext
            appContext = app
            synchronized(this) {
                if (!hookRegistered) {
                    hookRegistered = true
                    CallStore.addReleaseHook { appContext?.let { stop(it) } }
                }
            }
            // On Android 14 a microphone/camera service needs the permission first; without it the call has no service.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && foregroundTypes(app) == 0) return
            startPending = true
            try {
                ContextCompat.startForegroundService(app, Intent(app, CallForegroundService::class.java))
            } catch (_: Exception) {
                startPending = false
                // Background start restriction: the call goes on without the notification.
            }
        }

        fun stop(context: Context) {
            if (startPending) return
            context.applicationContext.stopService(Intent(context.applicationContext, CallForegroundService::class.java))
        }

        private fun action(context: Context, code: Int, name: String): PendingIntent = PendingIntent.getService(
            context, code,
            Intent(context, CallForegroundService::class.java).setAction(name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        internal fun buildNotification(context: Context, content: Content): Notification {
            ensureChannel(context)
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(IncomingCallNotifier.EXTRA_EXPAND, true)
            }
            val open = launch?.let {
                PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            }
            val text = when {
                content.since != null -> if (content.video) "call.notification.ongoingVideo" else "call.notification.ongoing"
                content.connected -> "call.status.waitingForPeer"
                else -> "call.status.connecting"
            }
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_phone_call)
                .setContentTitle(content.name ?: ChatToasts.tr("call.unknownCaller"))
                .setContentText(ChatToasts.tr(text))
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(open)
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    ChatToasts.tr("call.action.hangUp"),
                    action(context, 1, ACTION_HANGUP)
                )
                .addAction(
                    android.R.drawable.ic_btn_speak_now,
                    ChatToasts.tr(if (content.micOn) "call.notification.mute" else "call.notification.unmute"),
                    action(context, 2, ACTION_MIC)
                )
            if (content.video) {
                builder.addAction(
                    android.R.drawable.ic_menu_camera,
                    ChatToasts.tr(if (content.cameraOn) "call.notification.cameraOff" else "call.notification.cameraOn"),
                    action(context, 3, ACTION_CAMERA)
                )
            }
            content.since?.let { builder.setWhen(it).setUsesChronometer(true).setShowWhen(true) }
            return builder.build()
        }

        private fun ensureChannel(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            // Created again each time: the name follows the app language, the rest stays as the user set it.
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, ChatToasts.tr("call.notification.ongoing"), NotificationManager.IMPORTANCE_LOW)
                    .apply { setShowBadge(false) }
            )
        }
    }
}

package com.ethora.chat.ui.notifications

import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ethora.chat.core.push.PushKeyStore
import com.ethora.chat.core.push.PushNotificationManager
import com.ethora.chat.core.push.SealedPush
import com.ethora.chat.core.store.ChatToasts

/** Shows the notification of an encrypted message push (RN `push/encryptedNotifications.ts`). */
internal object EncryptedPushNotifier {
    private const val EXTRA_ROOM = "ethora_push_room"
    private const val CHANNEL_MESSAGES = "ethora_messages"
    private const val CHANNEL_REACTIONS = "ethora_reactions"
    private const val NOTIFICATION_ID = 7430

    data class Texts(val title: String, val body: String)

    /** Title and text of the notification; a push that did not open gets a neutral one. */
    fun textsOf(result: SealedPush.Result, isReaction: Boolean = false): Texts {
        val placeholder = if (isReaction) "New reaction" else ChatToasts.tr("notification.newMessage")
        val content = (result as? SealedPush.Result.Opened)?.content ?: return Texts(placeholder, "")
        val title = listOf(content.title, content.sender, content.chat).firstOrNull { it.isNotBlank() } ?: placeholder
        return Texts(title, content.body)
    }

    fun show(context: Context, data: Map<String, String?>): Boolean {
        val envelope = SealedPush.envelopeOf(data) ?: return false
        if (isAppOnScreen()) return true
        val app = context.applicationContext
        val texts = textsOf(SealedPush.open(envelope, PushKeyStore.load(app)), envelope.isReaction)
        val channel = if (envelope.isReaction) CHANNEL_REACTIONS else CHANNEL_MESSAGES
        app.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(
                channel,
                if (envelope.isReaction) "Reactions" else ChatToasts.tr("tabs.chats"),
                if (envelope.isReaction) NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_HIGH
            )
        )
        val tag = envelope.notificationTag
        val open = app.packageManager.getLaunchIntentForPackage(app.packageName)?.let { launch ->
            launch.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            launch.putExtra(EXTRA_ROOM, envelope.jid)
            PendingIntent.getActivity(
                app, tag.hashCode(), launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val notification = NotificationCompat.Builder(app, channel)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(texts.title)
            .setContentText(texts.body.ifEmpty { null })
            .setStyle(NotificationCompat.BigTextStyle().bigText(texts.body))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(if (envelope.isReaction) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setSilent(envelope.isReaction)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        try {
            NotificationManagerCompat.from(app).notify(tag, NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted.
        }
        return true
    }

    private fun isAppOnScreen(): Boolean {
        val info = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(info)
        return info.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    fun handleLaunchIntent(intent: Intent?): Boolean {
        val room = intent?.getStringExtra(EXTRA_ROOM)?.takeIf { it.isNotBlank() } ?: return false
        intent.removeExtra(EXTRA_ROOM)
        PushNotificationManager.setPendingNotificationJid(room)
        return true
    }
}

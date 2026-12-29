package com.ethora.chat.core.service

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.PendingMediaSendStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What to do with the socket once no screen of the app is visible. */
internal object BackgroundRule {
    enum class Action { KEEP, WAIT, SUSPEND }

    /** [processVisible]: the system still counts the app as visible, through a screen we do not know of. */
    fun decide(keepAlive: Boolean, callActive: Boolean, uploading: Boolean, processVisible: Boolean = false): Action = when {
        keepAlive -> Action.KEEP
        callActive || uploading || processVisible -> Action.WAIT
        else -> Action.SUSPEND
    }
}

/**
 * Closes the XMPP stream while the app is in the background, so the server sends pushes instead of
 * writing into a socket the system froze, and reopens it at once on return. Also reconnects when
 * the network changes. Works for the whole process, whatever screen the host shows.
 */
object AppVisibility {
    private const val TAG = "AppVisibility"

    /** Longer than an activity takes to be recreated on rotation, or to hand over to the next one. */
    private const val BACKGROUND_DELAY_MS = 1_000L
    private const val RECHECK_MS = 2_000L

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val started = HashSet<Int>()
    private var backgroundJob: Job? = null
    private var installed = false
    private var lastNetwork: Network? = null

    @Synchronized
    fun install(context: Context) {
        // Its onStart may be over already, and the callbacks below will never report it.
        startedActivity(context)?.let { started.add(System.identityHashCode(it)) }
        if (installed) return
        val app = context.applicationContext as? Application ?: return
        installed = true
        app.registerActivityLifecycleCallbacks(callbacks)
        watchNetwork(app)
    }

    private fun startedActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) {
                val state = (current as? LifecycleOwner)?.lifecycle?.currentState
                return current.takeIf { state?.isAtLeast(Lifecycle.State.STARTED) == true }
            }
            current = current.baseContext
        }
        return null
    }

    /** What the system thinks, for a screen that started before [install] and was not passed to it. */
    private fun isProcessVisible(): Boolean = runCatching {
        val state = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(state)
        state.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND ||
            state.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE
    }.getOrDefault(false)

    private val callbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityStarted(activity: Activity) = onStarted(System.identityHashCode(activity))
        override fun onActivityStopped(activity: Activity) = onStopped(System.identityHashCode(activity))
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityResumed(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
    }

    @Synchronized
    private fun onStarted(id: Int) {
        started.add(id)
        backgroundJob?.cancel()
        backgroundJob = null
        LogoutService.peekXMPPClient()?.resume()
    }

    @Synchronized
    private fun onStopped(id: Int) {
        // An activity that started before install() is unknown here: its stop still counts.
        started.remove(id)
        if (started.isNotEmpty()) return
        backgroundJob?.cancel()
        backgroundJob = scope.launch {
            delay(BACKGROUND_DELAY_MS)
            suspendWhenIdle()
        }
    }

    private suspend fun suspendWhenIdle() {
        while (true) {
            val action = BackgroundRule.decide(
                keepAlive = ChatStore.getConfig()?.xmppSettings?.keepAliveInBackground == true,
                callActive = CallStore.snapshot().phase.let { it != CallPhase.IDLE && it != CallPhase.ERROR },
                uploading = PendingMediaSendQueue.items.value.any {
                    it.status == PendingMediaSendStatus.UPLOADING || it.status == PendingMediaSendStatus.READY_TO_SEND
                },
                processVisible = isProcessVisible()
            )
            when (action) {
                BackgroundRule.Action.KEEP -> return
                BackgroundRule.Action.WAIT -> delay(RECHECK_MS)
                BackgroundRule.Action.SUSPEND -> {
                    synchronized(this) {
                        if (started.isEmpty()) LogoutService.peekXMPPClient()?.suspendForBackground()
                    }
                    return
                }
            }
        }
    }

    private fun watchNetwork(app: Application) {
        runCatching {
            val manager = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            manager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val previous = lastNetwork
                    lastNetwork = network
                    val client = LogoutService.peekXMPPClient() ?: return
                    when {
                        // Registration reports the current network: nothing changed.
                        previous == network && client.isFullyConnected() -> Unit
                        previous == null && (client.isFullyConnected() || client.checkConnecting()) -> Unit
                        else -> client.forceReconnect("network available")
                    }
                }
            })
        }.onFailure { Log.w(TAG, "Network changes are not watched: ${it.message}") }
    }
}

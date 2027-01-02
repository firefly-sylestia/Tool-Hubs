package com.sylestia.toolhubs.widgetmaker.widget

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object MusicSessionBridge {
    fun activeController(context: Context): MediaController? = try {
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        val listener = ComponentName(context, MusicSessionNotificationListener::class.java)
        manager.getActiveSessions(listener)
            .sortedByDescending { it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING }
            .firstOrNull()
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalStateException) {
        null
    }

    fun playPause(context: Context) {
        val controller = activeController(context) ?: return
        if (controller.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING) controller.transportControls.pause()
        else controller.transportControls.play()
    }
    fun previous(context: Context) { activeController(context)?.transportControls?.skipToPrevious() }
    fun next(context: Context) { activeController(context)?.transportControls?.skipToNext() }
}

class MusicSessionNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() = refreshWidgets()
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refreshWidgets()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refreshWidgets()

    private fun refreshWidgets() {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { WidgetMakerWidget().updateAll(this@MusicSessionNotificationListener) }
        }
    }
}

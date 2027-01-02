package com.sylestia.toolhubs.widgetmaker.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll

class PlayPauseAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.playPause(context)
        WidgetMakerWidget().updateAll(context)
    }
}
class PreviousTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.previous(context)
        WidgetMakerWidget().updateAll(context)
    }
}
class NextTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.next(context)
        WidgetMakerWidget().updateAll(context)
    }
}

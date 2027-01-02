package com.sylestia.toolhubs.widgetmaker.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.update

class PlayPauseAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.playPause(context)
        WidgetMakerWidget().update(context, glanceId)
    }
}
class PreviousTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.previous(context)
        WidgetMakerWidget().update(context, glanceId)
    }
}
class NextTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicSessionBridge.next(context)
        WidgetMakerWidget().update(context, glanceId)
    }
}

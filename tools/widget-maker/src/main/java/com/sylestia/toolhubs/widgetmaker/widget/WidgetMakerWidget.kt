package com.sylestia.toolhubs.widgetmaker.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sylestia.toolhubs.widgetmaker.data.WidgetStore
import com.sylestia.toolhubs.widgetmaker.model.WidgetBlock

private val Ink = ColorProvider(Color(0xFFF5F5F5))
private val Muted = ColorProvider(Color(0xFF999999))
private val DeckSurface = ColorProvider(Color(0xFF191919))

class WidgetMakerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blocks = WidgetStore.read(context)
        provideContent {
            val music = blocks.firstOrNull { it.type == "music-player" }
            if (music != null) MusicPlayerContent(context, music.text)
            else Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(Color(0xFF171F28)))
                    .padding(16.dp)
            ) {
                blocks.forEachIndexed { index, block ->
                    RenderWidgetBlock(block, index)
                    if (index != blocks.lastIndex) Spacer(GlanceModifier.height(8.dp))
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun MusicPlayerContent(context: Context, config: String) {
    val controller = MusicSessionBridge.activeController(context)
    val metadata = controller?.metadata
    val title = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() } ?: "NOT PLAYING"
    val artist = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() } ?: "Play music on your phone"
    val app = controller?.packageName?.substringAfterLast('.')?.replaceFirstChar { it.uppercase() } ?: "PHONE PLAYER"
    val playing = controller?.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
    val name = config.substringBefore('|').ifBlank { "CASCADE MUSIC PLAYER" }

    Column(GlanceModifier.fillMaxSize().background(ColorProvider(Color(0xFF101010))).padding(9.dp)) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = GlanceModifier.defaultWeight().background(DeckSurface).padding(12.dp)) {
                Text(name.uppercase(), style = TextStyle(color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.height(5.dp))
                Text(title, style = TextStyle(color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                Spacer(GlanceModifier.height(3.dp))
                Text(artist, style = TextStyle(color = Muted, fontSize = 11.sp), maxLines = 1)
                Spacer(GlanceModifier.height(5.dp))
                Text(if (playing) "PLAYING · $app" else "READY · $app", style = TextStyle(color = Muted, fontSize = 8.sp))
            }
            Spacer(GlanceModifier.padding(4.dp))
            Column(modifier = GlanceModifier.background(DeckSurface).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ⅱ◀", modifier = GlanceModifier.clickable(actionRunCallback<PreviousTrackAction>()), style = TextStyle(color = Ink, fontSize = 13.sp))
                Spacer(GlanceModifier.height(10.dp))
                Text(if (playing) "Ⅱ" else "▶", modifier = GlanceModifier.clickable(actionRunCallback<PlayPauseAction>()), style = TextStyle(color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.height(10.dp))
                Text("▶Ⅱ", modifier = GlanceModifier.clickable(actionRunCallback<NextTrackAction>()), style = TextStyle(color = Ink, fontSize = 13.sp))
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun RenderWidgetBlock(block: WidgetBlock, index: Int) {
    when (block.type) {
        "spacer" -> Spacer(GlanceModifier.height(10.dp))
        "container" -> Column { block.children.forEachIndexed { childIndex, child -> RenderWidgetBlock(child, childIndex) } }
        "progress", "ring" -> Text(block.text.ifBlank { "Progress" }, style = TextStyle(color = ColorProvider(Color(0xFF9BE5CC)), fontSize = 13.sp))
        "button" -> Text("●  " + block.text, style = TextStyle(color = ColorProvider(Color(0xFF9BE5CC)), fontSize = 14.sp, fontWeight = FontWeight.Medium))
        "list" -> Column {
            if (block.text.isNotBlank()) Text(block.text, style = TextStyle(color = ColorProvider(Color(0xFF9BE5CC)), fontSize = 13.sp))
            block.children.forEachIndexed { childIndex, child -> RenderWidgetBlock(child, childIndex) }
        }
        else -> Text(block.text, style = TextStyle(
            color = ColorProvider(if (index == 0) Color(0xFF9BE5CC) else Color(0xFFE7EEF2)),
            fontSize = if (index == 0) 13.sp else 16.sp,
            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
        ))
    }
}

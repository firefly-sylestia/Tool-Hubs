package com.sylestia.toolhubs.widgetmaker.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sylestia.toolhubs.widgetmaker.data.WidgetStore

class WidgetMakerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blocks = WidgetStore.read(context)
        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(Color(0xFF171F28)))
                    .padding(16.dp)
            ) {
                blocks.forEachIndexed { index, block ->
                    when (block.type) {
                        "spacer" -> Spacer(GlanceModifier.height(10.dp))
                        "progress", "ring" -> Text(
                            text = block.text.ifBlank { "Progress block · coming soon" },
                            style = TextStyle(color = ColorProvider(Color(0xFF9BE5CC)), fontSize = 13.sp)
                        )
                        "button" -> Text(
                            text = "●  " + block.text,
                            style = TextStyle(color = ColorProvider(Color(0xFF9BE5CC)), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        )
                        else -> Text(
                            text = block.text,
                            style = TextStyle(
                                color = ColorProvider(if (index == 0) Color(0xFF9BE5CC) else Color(0xFFE7EEF2)),
                                fontSize = if (index == 0) 13.sp else 16.sp,
                                fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                    if (index != blocks.lastIndex) Spacer(GlanceModifier.height(8.dp))
                }
            }
        }
    }
}
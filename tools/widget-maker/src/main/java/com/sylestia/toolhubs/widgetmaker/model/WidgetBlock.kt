package com.sylestia.toolhubs.widgetmaker.model

data class WidgetBlock(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: String = "text",
    val text: String = "New text block",
    val children: List<WidgetBlock> = emptyList()
)

object WidgetBlockTypes {
    val all = listOf("text", "image", "button", "progress", "ring", "list", "spacer", "container", "music-player")
}

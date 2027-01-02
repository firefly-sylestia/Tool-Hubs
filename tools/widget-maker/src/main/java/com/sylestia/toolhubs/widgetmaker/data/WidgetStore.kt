package com.sylestia.toolhubs.widgetmaker.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sylestia.toolhubs.widgetmaker.model.WidgetBlock

object WidgetStore {
    private const val PREFS = "widget_maker"
    private const val KEY_BLOCKS = "active_blocks"
    private val gson = Gson()

    fun read(context: Context): List<WidgetBlock> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_BLOCKS, null) ?: return starterBlocks()
        return runCatching {
            gson.fromJson<List<WidgetBlock>>(raw, object : TypeToken<List<WidgetBlock>>() {}.type)
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: starterBlocks()
    }

    fun save(context: Context, blocks: List<WidgetBlock>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BLOCKS, gson.toJson(blocks)).apply()
    }

    private fun starterBlocks() = listOf(
        WidgetBlock(type = "text", text = "YOUR SPACE, YOUR WIDGET"),
        WidgetBlock(type = "text", text = "Start with a block. Make it yours.")
    )
}

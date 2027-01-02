package com.sylestia.toolhubs.fancy.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class ClipStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<ClipItem> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<ClipItem>>() {}.type
            val items: List<ClipItem>? = gson.fromJson(raw, type)
            items.orEmpty()
        }.getOrDefault(emptyList()).sortedByDescending { it.createdAt }
    }

    fun save(items: List<ClipItem>) {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply()
        pruneImages(items)
    }

    fun imageDir(): File = File(appContext.filesDir, IMAGE_DIR).apply { mkdirs() }

    private fun pruneImages(items: List<ClipItem>) {
        val keep = items.mapNotNull { it.imagePath }.toSet()
        val files = File(appContext.filesDir, IMAGE_DIR).listFiles() ?: return
        files.forEach { file ->
            if (file.absolutePath !in keep) {
                runCatching { file.delete() }
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "fancy_clips"
        const val KEY_ITEMS = "items"
        const val IMAGE_DIR = "clip_images"
    }
}

package com.sylestia.toolhubs.contacts.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Local, durable home of the Graveyard.
 *
 * Deleted contacts must outlive a restart and must stay usable even if the contacts permission is
 * later revoked, so the whole list is kept as JSON in private SharedPreferences instead of in the
 * system provider.
 */
class GraveyardStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<GraveyardEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<GraveyardEntry>>() {}.type
            val entries: List<GraveyardEntry>? = gson.fromJson(raw, type)
            entries.orEmpty()
        }.getOrDefault(emptyList()).sortedByDescending { it.deletedAt }
    }

    fun save(entries: List<GraveyardEntry>) {
        prefs.edit().putString(KEY_ENTRIES, gson.toJson(entries)).apply()
    }

    private companion object {
        const val PREFS_NAME = "contacts_graveyard"
        const val KEY_ENTRIES = "entries"
    }
}

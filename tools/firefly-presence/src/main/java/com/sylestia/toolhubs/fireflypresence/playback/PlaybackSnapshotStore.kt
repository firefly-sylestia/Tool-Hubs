package com.sylestia.toolhubs.fireflypresence.playback

import android.content.Context

data class PlaybackSnapshot(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    val sessionPresent: Boolean = false
) {
    val hasTrack: Boolean get() = title.isNotBlank() || artist.isNotBlank()
    val spotifySearchQuery: String
        get() = listOf(title, artist).filter(String::isNotBlank).joinToString(" ")
}

class PlaybackSnapshotStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun read() = PlaybackSnapshot(
        title = preferences.getString(KEY_TITLE, "").orEmpty(),
        artist = preferences.getString(KEY_ARTIST, "").orEmpty(),
        album = preferences.getString(KEY_ALBUM, "").orEmpty(),
        durationMs = preferences.getLong(KEY_DURATION, 0L),
        isPlaying = preferences.getBoolean(KEY_PLAYING, false),
        sessionPresent = preferences.getBoolean(KEY_SESSION, false)
    )

    fun save(title: String, artist: String, album: String, durationMs: Long, isPlaying: Boolean, sessionPresent: Boolean) {
        preferences.edit()
            .putString(KEY_TITLE, title)
            .putString(KEY_ARTIST, artist)
            .putString(KEY_ALBUM, album)
            .putLong(KEY_DURATION, durationMs)
            .putBoolean(KEY_PLAYING, isPlaying)
            .putBoolean(KEY_SESSION, sessionPresent)
            .apply()
    }

    fun clear() { preferences.edit().clear().apply() }

    companion object {
        private const val PREFERENCES = "firefly_playback"
        private const val KEY_TITLE = "title"
        private const val KEY_ARTIST = "artist"
        private const val KEY_ALBUM = "album"
        private const val KEY_DURATION = "duration"
        private const val KEY_PLAYING = "playing"
        private const val KEY_SESSION = "session"
    }
}

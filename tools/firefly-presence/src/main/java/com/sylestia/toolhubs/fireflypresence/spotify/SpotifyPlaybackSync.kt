package com.sylestia.toolhubs.fireflypresence.spotify

import android.content.Context

data class SpotifyPlaybackSnapshot(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    val sessionPresent: Boolean = false,
    val message: String = "Amazon Music is the source. Play a track there; Firefly detects it independently of Spotify."
) {
    val hasTrack: Boolean get() = title.isNotBlank() || artist.isNotBlank()
}

/** Reads Spotify metadata published by Android's active media session. No Spotify Web API required. */
class SpotifyMediaSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun read(): SpotifyPlaybackSnapshot {
        val present = prefs.getBoolean(KEY_SESSION, false)
        val title = prefs.getString(KEY_TITLE, "").orEmpty()
        val artist = prefs.getString(KEY_ARTIST, "").orEmpty()
        val playing = prefs.getBoolean(KEY_PLAYING, false)
        val message = when {
            !present -> "No Spotify media session yet. Amazon Music detection continues independently."
            title.isBlank() -> "Spotify session detected; waiting for track details."
            playing -> "Spotify track detected · playing"
            else -> "Spotify track detected · paused"
        }
        return SpotifyPlaybackSnapshot(
            title = title,
            artist = artist,
            album = prefs.getString(KEY_ALBUM, "").orEmpty(),
            durationMs = prefs.getLong(KEY_DURATION, 0L),
            isPlaying = playing,
            sessionPresent = present,
            message = message
        )
    }

    fun save(title: String, artist: String, album: String, durationMs: Long, isPlaying: Boolean, sessionPresent: Boolean) {
        prefs.edit().putString(KEY_TITLE, title).putString(KEY_ARTIST, artist)
            .putString(KEY_ALBUM, album).putLong(KEY_DURATION, durationMs)
            .putBoolean(KEY_PLAYING, isPlaying).putBoolean(KEY_SESSION, sessionPresent).apply()
    }

    companion object {
        private const val PREFERENCES = "firefly_spotify_media_session"
        private const val KEY_TITLE = "title"
        private const val KEY_ARTIST = "artist"
        private const val KEY_ALBUM = "album"
        private const val KEY_DURATION = "duration"
        private const val KEY_PLAYING = "playing"
        private const val KEY_SESSION = "session"
    }
}

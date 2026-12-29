package com.sylestia.toolhubs.fireflypresence.spotify

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.sylestia.toolhubs.fireflypresence.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

data class SpotifyPlaybackSnapshot(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    val checkedAtElapsedMs: Long = 0L,
    val message: String = "Sign in to Spotify to start live listening sync."
) {
    val hasTrack: Boolean get() = title.isNotBlank()
    fun currentPosition(): Long =
        (progressMs + if (isPlaying && checkedAtElapsedMs > 0L) SystemClock.elapsedRealtime() - checkedAtElapsedMs else 0L)
            .coerceIn(0L, durationMs.coerceAtLeast(progressMs))
}

/** Reads Spotify's confirmed currently-playing state; it never starts playback itself. */
object SpotifyPlaybackSync {
    private val running = AtomicBoolean(false)
    private val main = Handler(Looper.getMainLooper())

    fun start(context: Context, onUpdate: (SpotifyPlaybackSnapshot) -> Unit) {
        if (!running.compareAndSet(false, true)) return
        val app = context.applicationContext
        Thread {
            while (running.get()) {
                val result = fetch(app)
                main.post { if (running.get()) onUpdate(result) }
                try { Thread.sleep(4000L) } catch (_: InterruptedException) { break }
            }
        }.apply { name = "Firefly-Spotify-Sync"; isDaemon = true }.start()
    }

    fun stop() { running.set(false) }

    private fun fetch(context: Context): SpotifyPlaybackSnapshot {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank()) return SpotifyPlaybackSnapshot(message = "Add the Spotify Client ID to enable live sync.")
        val token = SpotifyTokenStore.accessToken(context, clientId)
            ?: return SpotifyPlaybackSnapshot(message = "Spotify is not connected. Sign in to enable live sync.")
        val connection = (URL("https://api.spotify.com/v1/me/player/currently-playing").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val status = connection.responseCode
            if (status == 204) return SpotifyPlaybackSnapshot(message = "Spotify is connected. Nothing is currently playing.")
            if (status == 401) return SpotifyPlaybackSnapshot(message = "Spotify session expired. Sign in again to resume live sync.")
            if (status == 403) return SpotifyPlaybackSnapshot(message = "Spotify denied playback status access. Check the granted playback scopes and app access.")
            if (status !in 200..299) return SpotifyPlaybackSnapshot(message = "Spotify playback check failed (HTTP $status).")
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val item = json.optJSONObject("item") ?: return SpotifyPlaybackSnapshot(message = "Spotify is connected. No track details are available.")
            val artists = item.optJSONArray("artists")
            val artist = (0 until (artists?.length() ?: 0)).mapNotNull { artists?.optJSONObject(it)?.optString("name") }
                .filter { it.isNotBlank() }.joinToString(", ")
            SpotifyPlaybackSnapshot(
                title = item.optString("name"),
                artist = artist,
                album = item.optJSONObject("album")?.optString("name").orEmpty(),
                progressMs = json.optLong("progress_ms", 0L),
                durationMs = item.optLong("duration_ms", 0L),
                isPlaying = json.optBoolean("is_playing", false),
                checkedAtElapsedMs = SystemClock.elapsedRealtime(),
                message = if (json.optBoolean("is_playing", false)) "Spotify playback confirmed · syncing position" else "Spotify track detected · paused"
            )
        } catch (error: Exception) {
            SpotifyPlaybackSnapshot(message = "Could not read Spotify playback: ${error.message ?: "network error"}")
        } finally {
            connection.disconnect()
        }
    }
}

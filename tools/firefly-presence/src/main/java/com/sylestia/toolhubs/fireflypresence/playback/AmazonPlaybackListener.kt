package com.sylestia.toolhubs.fireflypresence.playback

import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyMediaSessionStore

/** Observes Amazon Music's public Android media-session metadata. */
class AmazonPlaybackListener : NotificationListenerService() {
    private var sessionManager: MediaSessionManager? = null
    private val callbacks = mutableMapOf<MediaController, MediaController.Callback>()

    private val sessionsChanged = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindAmazonSessions(controllers.orEmpty())
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        sessionManager = getSystemService(MediaSessionManager::class.java)
        sessionManager?.addOnActiveSessionsChangedListener(
            sessionsChanged,
            ComponentName(this, AmazonPlaybackListener::class.java)
        )
        refreshSessions()
    }

    override fun onListenerDisconnected() {
        sessionManager?.removeOnActiveSessionsChangedListener(sessionsChanged)
        callbacks.forEach { (controller, callback) -> controller.unregisterCallback(callback) }
        callbacks.clear()
        sessionManager = null
        super.onListenerDisconnected()
    }

    private fun refreshSessions() {
        val component = ComponentName(this, AmazonPlaybackListener::class.java)
        val active = runCatching { sessionManager?.getActiveSessions(component).orEmpty() }.getOrDefault(emptyList())
        bindAmazonSessions(active)
    }

    private fun bindAmazonSessions(controllers: List<MediaController>) {
        callbacks.forEach { (controller, callback) -> controller.unregisterCallback(callback) }
        callbacks.clear()
        controllers.filter { it.packageName == AMAZON_MUSIC_PACKAGE || it.packageName == SPOTIFY_PACKAGE }.forEach { controller ->
            val callback = object : MediaController.Callback() {
                override fun onMetadataChanged(metadata: MediaMetadata?) = publish(controller)
                override fun onPlaybackStateChanged(state: PlaybackState?) = publish(controller)
                override fun onSessionDestroyed() = publish(controller, sessionEnded = true)
            }
            callbacks[controller] = callback
            controller.registerCallback(callback)
            publish(controller)
        }
        if (controllers.none { it.packageName == AMAZON_MUSIC_PACKAGE }) PlaybackSnapshotStore(this).clear()
        if (controllers.none { it.packageName == SPOTIFY_PACKAGE }) SpotifyMediaSessionStore(this).save("", "", "", 0L, false, false)
    }

    private fun publish(controller: MediaController, sessionEnded: Boolean = false) {
        val metadata = controller.metadata
        val state = controller.playbackState?.state
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val playing = !sessionEnded && state == PlaybackState.STATE_PLAYING
        val present = !sessionEnded
        if (controller.packageName == SPOTIFY_PACKAGE) {
            SpotifyMediaSessionStore(this).save(title, artist, album, duration, playing, present)
        } else if (controller.packageName == AMAZON_MUSIC_PACKAGE) {
            PlaybackSnapshotStore(this).save(title, artist, album, duration, playing, present)
        }
    }

    companion object {
        const val AMAZON_MUSIC_PACKAGE = "com.amazon.mp3"
        const val SPOTIFY_PACKAGE = "com.spotify.music"
    }
}

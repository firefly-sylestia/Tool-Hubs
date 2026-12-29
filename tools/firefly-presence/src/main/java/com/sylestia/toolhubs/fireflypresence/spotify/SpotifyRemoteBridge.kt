package com.sylestia.toolhubs.fireflypresence.spotify

import android.content.Context
import com.sylestia.toolhubs.fireflypresence.BuildConfig
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote

/** Short-lived controller for the Spotify app's own background playback service. */
object SpotifyRemoteBridge {
    private const val REDIRECT_URI = "com.sylestia.toolhubs.fireflypresence://callback"
    private var remote: SpotifyAppRemote? = null

    fun authorize(context: Context, onResult: (String) -> Unit) {
        connect(context, true, onConnected = {
            onResult("Spotify remote control authorized.")
            disconnect()
        }, onFailure = { error ->
            onResult("Spotify connection failed: ${error.message ?: error.javaClass.simpleName}")
        })
    }

    /**
     * Call once a confirmed Spotify track URI is available. Free accounts are checked before
     * attempting an on-demand track; the bridge never substitutes a shuffled playlist.
     */
    fun playTrack(context: Context, trackUri: String, onResult: (String) -> Unit) {
        if (!trackUri.startsWith("spotify:track:")) {
            onResult("A valid Spotify track URI is required.")
            return
        }
        connect(context, false, onConnected = { appRemote ->
            appRemote.userApi.capabilities.setResultCallback { capabilities ->
                if (!capabilities.canPlayOnDemand) {
                    onResult("This account cannot play an exact track on demand. Spotify Free may restrict this action.")
                    disconnect()
                    return@setResultCallback
                }
                appRemote.playerApi.play(trackUri)
                    .setResultCallback {
                        appRemote.playerApi.getPlayerState()
                            .setResultCallback { state ->
                                onResult(if (state.track.uri == trackUri && !state.isPaused) "Verified: Spotify is playing the matched track." else "Spotify accepted the command, but the requested track is not verified.")
                                disconnect()
                            }
                            .setErrorCallback {
                                onResult("Spotify accepted the command, but playback could not be verified.")
                                disconnect()
                            }
                    }
                    .setErrorCallback { error ->
                        onResult("Spotify rejected playback: ${error.message ?: "unknown error"}")
                        disconnect()
                    }
            }.setErrorCallback { error ->
                onResult("Could not read Spotify playback capability: ${error.message ?: "unknown error"}")
                disconnect()
            }
        }, onFailure = { error ->
            onResult("Spotify is not connected: ${error.message ?: error.javaClass.simpleName}")
        })
    }

    private fun connect(context: Context, showAuthView: Boolean, onConnected: (SpotifyAppRemote) -> Unit, onFailure: (Throwable) -> Unit) {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank()) {
            onFailure(IllegalStateException("Spotify Client ID is missing"))
            return
        }
        val params = ConnectionParams.Builder(clientId).setRedirectUri(REDIRECT_URI).showAuthView(showAuthView).build()
        SpotifyAppRemote.connect(context.applicationContext, params, object : Connector.ConnectionListener {
            override fun onConnected(appRemote: SpotifyAppRemote) {
                remote = appRemote
                onConnected.invoke(appRemote)
            }
            override fun onFailure(error: Throwable) {
                remote = null
                onFailure.invoke(error)
            }
        })
    }

    fun disconnect() {
        SpotifyAppRemote.disconnect(remote)
        remote = null
    }
}

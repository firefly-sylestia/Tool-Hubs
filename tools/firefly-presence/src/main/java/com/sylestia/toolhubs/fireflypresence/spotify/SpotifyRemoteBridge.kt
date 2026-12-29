package com.sylestia.toolhubs.fireflypresence.spotify

import android.app.Activity
import android.content.Intent
import com.sylestia.toolhubs.fireflypresence.BuildConfig
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.sdk.android.auth.AuthorizationClient
import com.spotify.sdk.android.auth.AuthorizationRequest
import com.spotify.sdk.android.auth.AuthorizationResponse

/**
 * Spotify's official Auth Library handles the user-facing sign-in/consent flow.
 * App Remote then connects to Spotify's installed playback service.
 */
object SpotifyRemoteBridge {
    private const val REDIRECT_URI = "com.sylestia.toolhubs.fireflypresence://callback"
    private const val AUTH_REQUEST_CODE = 0x51F1
    private var remote: SpotifyAppRemote? = null
    private var pendingResult: ((String) -> Unit)? = null

    fun authorize(activity: Activity, onResult: (String) -> Unit) {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank()) {
            onResult("Spotify Client ID is missing from this build.")
            return
        }
        pendingResult = onResult
        val request = AuthorizationRequest.Builder(
            clientId,
            AuthorizationResponse.Type.TOKEN,
            REDIRECT_URI
        )
            .setScopes(arrayOf("app-remote-control"))
            .setShowDialog(false)
            .build()
        try {
            AuthorizationClient.openLoginActivity(activity, AUTH_REQUEST_CODE, request)
        } catch (error: Exception) {
            pendingResult = null
            onResult("Could not start Spotify sign-in: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    fun handleAuthorizationResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != AUTH_REQUEST_CODE) return false
        val callback = pendingResult
        pendingResult = null
        val response = AuthorizationClient.getResponse(resultCode, data)
        val error = response.error
        if (!error.isNullOrBlank()) {
            callback?.invoke("Spotify sign-in was not completed: $error")
            return true
        }
        if (response.accessToken.isNullOrBlank()) {
            callback?.invoke("Spotify did not return an authorization token. Please try again.")
            return true
        }
        connect(showAuthView = false, onConnected = {
            callback?.invoke("Spotify connected successfully. Your account is authorized.")
        }, onFailure = { failure ->
            callback?.invoke("Spotify sign-in succeeded, but App Remote could not connect: ${failure.message ?: failure.javaClass.simpleName}. Make sure the Spotify app is installed and open.")
        })
        return true
    }

    /** Call once a confirmed Spotify track URI is available. */
    fun playTrack(context: android.content.Context, trackUri: String, onResult: (String) -> Unit) {
        if (!trackUri.startsWith("spotify:track:")) {
            onResult("A valid Spotify track URI is required.")
            return
        }
        connect(showAuthView = false, onConnected = { appRemote ->
            appRemote.userApi.capabilities.setResultCallback { capabilities ->
                if (!capabilities.canPlayOnDemand) {
                    onResult("This Spotify Free account cannot play an exact track on demand.")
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

    private fun connect(
        showAuthView: Boolean,
        onConnected: (SpotifyAppRemote) -> Unit,
        onFailure: (Throwable) -> Unit
    ) {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank()) {
            onFailure(IllegalStateException("Spotify Client ID is missing"))
            return
        }
        val params = ConnectionParams.Builder(clientId)
            .setRedirectUri(REDIRECT_URI)
            .showAuthView(showAuthView)
            .build()
        val context = appContext
        if (context == null) {
            onFailure(IllegalStateException("Spotify bridge has not been initialized"))
            return
        }
        SpotifyAppRemote.connect(
            // App Remote needs the Spotify app installed; Activity is not required here.
            context,
            params,
            object : Connector.ConnectionListener {
                override fun onConnected(appRemote: SpotifyAppRemote) {
                    remote = appRemote
                    onConnected.invoke(appRemote)
                }
                override fun onFailure(error: Throwable) {
                    remote = null
                    onFailure.invoke(error)
                }
            }
        )
    }

    @Volatile
    private var appContext: android.content.Context? = null

    fun initialize(context: android.content.Context) {
        appContext = context.applicationContext
    }

    fun disconnect() {
        SpotifyAppRemote.disconnect(remote)
        remote = null
    }
}

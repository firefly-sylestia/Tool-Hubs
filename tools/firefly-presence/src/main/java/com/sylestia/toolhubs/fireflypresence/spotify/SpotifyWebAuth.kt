package com.sylestia.toolhubs.fireflypresence.spotify

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import com.sylestia.toolhubs.fireflypresence.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID

/**
 * Spotify Authorization Code + PKCE in a Chrome Custom Tab.
 * Credentials are entered only on accounts.spotify.com, never in Firefly.
 */
object SpotifyWebAuth {
    const val REDIRECT_URI = "com.sylestia.toolhubs.fireflypresence://callback"
    private var expectedState: String? = null
    private var codeVerifier: String? = null
    private var resultCallback: ((String) -> Unit)? = null

    fun start(activity: Activity, onResult: (String) -> Unit) {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank()) {
            onResult("Spotify Client ID is missing from this build.")
            return
        }
        val verifierBytes = ByteArray(48).also { SecureRandom().nextBytes(it) }
        val verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(verifierBytes)
        val challengeBytes = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(challengeBytes)
        val state = UUID.randomUUID().toString().replace("-", "")
        codeVerifier = verifier
        expectedState = state
        resultCallback = onResult

        val scopes = "app-remote-control user-read-currently-playing user-read-playback-state"
        val url = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", scopes)
            .appendQueryParameter("state", state)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .build()

        try {
            // Resolve a browser that explicitly supports Custom Tabs and pin the
            // intent to it. Without this, Android may fall back to a full external
            // browser activity, which looks like leaving Firefly.
            val customTabsPackage = CustomTabsClient.getPackageName(activity, null)
                ?: throw IllegalStateException("No browser with Custom Tabs support is installed. Install or update Chrome, then try again.")
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .also { it.intent.setPackage(customTabsPackage) }
                .launchUrl(activity, url)
            onResult("Spotify sign-in opened in an in-app browser tab. Complete approval and return to Firefly.")
        } catch (error: Exception) {
            expectedState = null
            codeVerifier = null
            resultCallback = null
            onResult("Could not open Spotify sign-in: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    fun handleRedirect(context: Context, uri: Uri?, onComplete: (String) -> Unit): Boolean {
        if (uri == null || uri.scheme != "com.sylestia.toolhubs.fireflypresence" || uri.host != "callback") return false
        val expected = expectedState
        val verifier = codeVerifier
        val state = uri.getQueryParameter("state")
        val code = uri.getQueryParameter("code")
        val oauthError = uri.getQueryParameter("error")
        expectedState = null
        codeVerifier = null
        resultCallback = null

        if (expected.isNullOrBlank() || state != expected) {
            onComplete("Spotify sign-in could not be verified. Please start again.")
            return true
        }
        if (!oauthError.isNullOrBlank()) {
            onComplete("Spotify authorization was declined: $oauthError")
            return true
        }
        if (code.isNullOrBlank() || verifier.isNullOrBlank()) {
            onComplete("Spotify did not return an authorization code. Please try again.")
            return true
        }

        Thread {
            val message = try {
                val tokens = exchangeCode(code, verifier)
                SpotifyTokenStore.save(context.applicationContext, tokens)
                "Spotify account authorized successfully. Secure token storage is active; live playback sync is starting."
            } catch (error: Exception) {
                "Spotify authorization returned, but token exchange failed: ${error.message ?: error.javaClass.simpleName}"
            }
            onComplete(message)
        }.start()
        return true
    }

    private fun exchangeCode(code: String, verifier: String): JSONObject {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        val body = listOf(
            "client_id" to clientId,
            "grant_type" to "authorization_code",
            "code" to code,
            "redirect_uri" to REDIRECT_URI,
            "code_verifier" to verifier
        ).joinToString("&") { (key, value) ->
            "${enc(key)}=${enc(value)}"
        }
        val connection = (URL("https://accounts.spotify.com/api/token").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            if (status !in 200..299) {
                val description = runCatching { JSONObject(response).optString("error_description") }.getOrNull()
                throw IllegalStateException(description?.takeIf { it.isNotBlank() } ?: "Spotify token endpoint returned HTTP $status")
            }
            val json = JSONObject(response)
            if (json.optString("access_token").isBlank()) throw IllegalStateException("Spotify returned no access token")
            return json
        } finally {
            connection.disconnect()
        }
    }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")
}

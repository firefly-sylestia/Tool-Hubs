package com.sylestia.toolhubs.fireflypresence.spotify

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Keystore-backed storage for Spotify PKCE tokens. */
object SpotifyTokenStore {
    private const val PREFS = "spotify_secure_session"
    private const val KEY_BLOB = "encrypted_tokens"
    private const val KEY_ALIAS = "firefly_presence_spotify_tokens"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    @Synchronized
    fun save(context: Context, tokenResponse: JSONObject) {
        val previous = read(context)
        val refresh = tokenResponse.optString("refresh_token").ifBlank {
            previous?.optString("refresh_token").orEmpty()
        }
        val payload = JSONObject()
            .put("access_token", tokenResponse.getString("access_token"))
            .put("refresh_token", refresh)
            .put("expires_at", System.currentTimeMillis() + tokenResponse.optLong("expires_in", 3600L) * 1000L)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(payload.toString().toByteArray(Charsets.UTF_8))
        val packed = cipher.iv + encrypted
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BLOB, Base64.encodeToString(packed, Base64.NO_WRAP))
            .commit()
    }

    @Synchronized
    fun accessToken(context: Context, clientId: String): String? {
        val payload = read(context) ?: return null
        val current = payload.optString("access_token")
        if (current.isBlank()) return null
        if (payload.optLong("expires_at") > System.currentTimeMillis() + 60_000L) return current
        val refresh = payload.optString("refresh_token")
        if (refresh.isBlank()) return current
        val body = listOf("client_id" to clientId, "grant_type" to "refresh_token", "refresh_token" to refresh)
            .joinToString("&") { "${enc(it.first)}=${enc(it.second)}" }
        val connection = (URL("https://accounts.spotify.com/api/token").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        return try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (connection.responseCode !in 200..299) return null
            val response = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            save(context, response)
            response.optString("access_token").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_BLOB).apply()
    }

    private fun read(context: Context): JSONObject? = runCatching {
        val packed = Base64.decode(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_BLOB, null), Base64.NO_WRAP)
        val iv = packed.copyOfRange(0, 12)
        val encrypted = packed.copyOfRange(12, packed.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
    }.getOrNull()

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun enc(value: String) = URLEncoder.encode(value, "UTF-8")
}

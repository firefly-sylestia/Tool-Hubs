package com.sylestia.toolhubs.fireflypresence.shizuku

class ShizukuMediaControlService : IShizukuMediaControl.Stub() {
    override fun resumeSpotify(): String {
        return try {
            val dump = Runtime.getRuntime().exec(arrayOf("dumpsys", "media_session"))
                .inputStream.bufferedReader().use { it.readText() }
            if (!dump.contains("com.spotify.music", ignoreCase = true)) {
                return "No Spotify media session found. Open Spotify once and try again."
            }
            val process = Runtime.getRuntime().exec(arrayOf("input", "keyevent", "126"))
            val exit = process.waitFor()
            if (exit == 0) "Play command sent through Shizuku. Check whether Spotify resumed."
            else "Android rejected the media Play command (exit $exit)."
        } catch (error: Exception) {
            "Shizuku command failed: ${error.message ?: error.javaClass.simpleName}"
        }
    }
}

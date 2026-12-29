package com.sylestia.toolhubs.fireflypresence.shizuku

class ShizukuMediaControlService : IShizukuMediaControl.Stub() {
    override fun resumeSpotify(): String {
        return try {
            // A media key cannot create a Spotify session. Launch Spotify first.
            val launch = runCommand("monkey", "-p", SPOTIFY_PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
            if (launch.exitCode != 0) return "Could not launch Spotify: ${launch.output.ifBlank { "monkey exited ${launch.exitCode}" }}"
            Thread.sleep(1800)
            val sessions = runCommand("dumpsys", "media_session")
            if (sessions.exitCode != 0 || !sessions.output.contains(SPOTIFY_PACKAGE, ignoreCase = true)) {
                return "Spotify opened, but Android has not published its media session yet. Start a song in Spotify once, then retry."
            }
            val play = runCommand("input", "keyevent", "KEYCODE_MEDIA_PLAY")
            if (play.exitCode != 0) {
                val fallback = runCommand("input", "keyevent", "126")
                if (fallback.exitCode != 0) return "Spotify session found, but Android rejected Play: ${play.output.ifBlank { fallback.output }}"
            }
            Thread.sleep(900)
            val after = runCommand("dumpsys", "media_session").output
            val spotifySection = after.substringAfter(SPOTIFY_PACKAGE, "").take(5000)
            if (spotifySection.contains("state=3") || spotifySection.contains("PLAYING", ignoreCase = true)) {
                "Spotify playback appears to have resumed."
            } else {
                "Play was sent after launching Spotify, but playback could not be verified. Android may have routed the media key to Amazon Music or another active session."
            }
        } catch (error: Exception) {
            "Shizuku resume failed: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    private fun runCommand(vararg command: String): CommandResult {
        val process = Runtime.getRuntime().exec(command)
        val stdout = process.inputStream.bufferedReader().use { it.readText() }
        val stderr = process.errorStream.bufferedReader().use { it.readText() }
        val exit = process.waitFor()
        return CommandResult(exit, listOf(stdout, stderr).filter { it.isNotBlank() }.joinToString("\n").trim())
    }

    private data class CommandResult(val exitCode: Int, val output: String)

    companion object {
        private const val SPOTIFY_PACKAGE = "com.spotify.music"
    }
}
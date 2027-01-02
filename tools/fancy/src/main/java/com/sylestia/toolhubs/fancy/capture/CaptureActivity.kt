package com.sylestia.toolhubs.fancy.capture

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import com.sylestia.toolhubs.fancy.data.ClipStore
import com.sylestia.toolhubs.fancy.data.ClipboardCapture

/**
 * Invisible one-shot activity used by the Quick Settings tile.
 * Android only lets the focused app read the clipboard, so the tile opens this
 * transparent window for a moment, grabs the clipboard and closes again.
 */
class CaptureActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContext = applicationContext
        Thread {
            val message = runCatching {
                val store = ClipStore(appContext)
                val incoming = ClipboardCapture.captureCurrent(appContext)
                if (incoming == null) {
                    "Nothing on the clipboard to save"
                } else {
                    val current = store.load()
                    val existing = current.firstOrNull { ClipboardCapture.sameContent(it, incoming) }
                    if (existing != null && existing.id == current.firstOrNull()?.id) {
                        "Already at the top of Fancy"
                    } else {
                        val merged = incoming.copy(
                            id = existing?.id ?: incoming.id,
                            pinned = existing?.pinned ?: incoming.pinned,
                            createdAt = System.currentTimeMillis(),
                        )
                        val next = (current.filterNot { it.id == merged.id } + merged)
                            .sortedByDescending { it.createdAt }
                        store.save(next)
                        "Saved to Fancy"
                    }
                }
            }.getOrDefault("Could not read the clipboard")
            runOnUiThread {
                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
                finish()
            }
        }.start()
    }
}

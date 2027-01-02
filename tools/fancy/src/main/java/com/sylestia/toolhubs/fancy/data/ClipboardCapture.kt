package com.sylestia.toolhubs.fancy.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

object ClipboardCapture {
    private val urlRegex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)

    fun captureCurrent(context: Context): ClipItem? {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = runCatching { manager.primaryClip }.getOrNull() ?: return null
        return captureClip(context, clip)
    }

    fun captureClip(context: Context, clip: ClipData): ClipItem? {
        for (index in 0 until clip.itemCount) {
            val item = clip.getItemAt(index)
            val text = item.text?.toString()?.trim().orEmpty()
            val uri = item.uri
            if (uri != null) {
                // Ignore copies that Fancy itself made; they are already in the history.
                if (uri.authority == "${context.packageName}.files") continue
                val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
                if (mime == null || mime.startsWith("image/")) {
                    val saved = saveImage(context, uri)
                    if (saved != null) {
                        return ClipItem(kind = ClipKind.IMAGE, text = text, imagePath = saved)
                    }
                }
            }
            if (text.isNotEmpty()) return fromText(text)
        }
        return null
    }

    fun fromText(raw: String): ClipItem {
        val text = raw.trim()
        val match = urlRegex.find(text)?.value
        return if (match != null) {
            ClipItem(kind = ClipKind.LINK, text = text, link = match)
        } else {
            ClipItem(kind = ClipKind.TEXT, text = text)
        }
    }

    fun saveImage(context: Context, uri: Uri): String? = runCatching {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return null
        val dir = File(context.filesDir, "clip_images").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        val ok = file.outputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)
        }
        bitmap.recycle()
        if (ok) file.absolutePath else {
            file.delete()
            null
        }
    }.getOrNull()

    fun sameContent(a: ClipItem, b: ClipItem): Boolean =
        a.kind == b.kind && a.text == b.text && a.link == b.link && a.imagePath == b.imagePath
}

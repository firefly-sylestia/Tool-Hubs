package com.sylestia.toolhubs.fancy.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.sylestia.toolhubs.fancy.data.ClipItem
import com.sylestia.toolhubs.fancy.data.ClipKind
import java.io.File

object ClipActions {

    fun displayText(item: ClipItem): String {
        val link = item.link
        return if (item.kind == ClipKind.LINK && link != null && !item.text.contains(link)) {
            "${item.text}\n$link".trim()
        } else {
            item.text
        }
    }

    fun openLink(context: Context, link: String): Boolean {
        val uri = runCatching { Uri.parse(link) }.getOrNull() ?: return false
        return start(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun copy(context: Context, item: ClipItem): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        return runCatching {
            when (item.kind) {
                ClipKind.IMAGE -> {
                    val path = item.imagePath ?: return false
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", File(path))
                    clipboard.setPrimaryClip(ClipData.newUri(context.contentResolver, "Fancy photo", uri))
                }

                else -> clipboard.setPrimaryClip(ClipData.newPlainText("Fancy clip", displayText(item)))
            }
            true
        }.getOrDefault(false)
    }

    fun share(context: Context, item: ClipItem): Boolean {
        val send = when (item.kind) {
            ClipKind.IMAGE -> {
                val path = item.imagePath ?: return false
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", File(path))
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }

            else -> Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, displayText(item))
            }
        }
        return start(context, Intent.createChooser(send, "Share clip"))
    }

    fun addToNote(context: Context, item: ClipItem): Boolean {
        if (item.kind == ClipKind.IMAGE) return share(context, item)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Fancy clip")
            putExtra(Intent.EXTRA_TEXT, displayText(item))
        }
        return start(context, Intent.createChooser(send, "Add to note"))
    }

    private fun start(context: Context, intent: Intent): Boolean = runCatching {
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.isSuccess
}

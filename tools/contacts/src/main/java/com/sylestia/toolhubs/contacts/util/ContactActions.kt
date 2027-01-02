package com.sylestia.toolhubs.contacts.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.sylestia.toolhubs.contacts.data.ContactEmail
import com.sylestia.toolhubs.contacts.data.ContactPhone

/** Intents behind every contact action. Each call returns false when no app can handle it. */
object ContactActions {

    fun dial(context: Context, number: String): Boolean =
        start(context, Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)))

    fun message(context: Context, number: String): Boolean =
        start(context, Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number))))

    fun email(context: Context, address: String): Boolean =
        start(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(address))))

    fun whatsapp(context: Context, number: String): Boolean {
        val digits = whatsappDigits(number)
        if (digits.isEmpty()) return false
        return start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits")))
    }

    fun share(context: Context, name: String, phones: List<ContactPhone>, emails: List<ContactEmail>): Boolean {
        val card = buildString {
            appendLine("BEGIN:VCARD")
            appendLine("VERSION:3.0")
            appendLine("FN:$name")
            phones.forEach { appendLine("TEL;TYPE=CELL:${it.number}") }
            emails.forEach { appendLine("EMAIL:${it.address}") }
            append("END:VCARD")
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, name)
            putExtra(Intent.EXTRA_TEXT, card)
        }
        return start(context, Intent.createChooser(send, "Share contact"))
    }

    fun copy(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        runCatching { clipboard.setPrimaryClip(ClipData.newPlainText(label, text)) }
    }

    private fun whatsappDigits(number: String): String {
        val digits = number.filter { it.isDigit() }
        return when {
            digits.startsWith("00") -> digits.drop(2)
            else -> digits.trimStart('0')
        }
    }

    private fun start(context: Context, intent: Intent): Boolean = runCatching {
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.isSuccess
}

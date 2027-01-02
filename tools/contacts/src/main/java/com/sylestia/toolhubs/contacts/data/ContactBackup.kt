package com.sylestia.toolhubs.contacts.data

import com.google.gson.Gson

/**
 * Contacts backup file. Exports the main contact list and the Graveyard, so a restore brings back
 * both the phone's contacts and the people waiting in the Graveyard.
 */
data class ContactBackup(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val contacts: List<Contact> = emptyList(),
    val graveyard: List<GraveyardEntry> = emptyList(),
) {
    companion object {
        private val gson = Gson()

        fun encode(backup: ContactBackup): String = gson.toJson(backup)

        fun decode(json: String): ContactBackup =
            gson.fromJson(json, ContactBackup::class.java) ?: error("Invalid backup file")
    }
}

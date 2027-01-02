package com.sylestia.toolhubs.contacts.data

import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Phone
import java.util.UUID

data class ContactPhone(
    val number: String,
    val type: Int = Phone.TYPE_MOBILE,
    val label: String = "Mobile",
)

data class ContactEmail(
    val address: String,
    val type: Int = Email.TYPE_HOME,
    val label: String = "Home",
)

data class Contact(
    val id: Long,
    val name: String,
    val phones: List<ContactPhone> = emptyList(),
    val emails: List<ContactEmail> = emptyList(),
    val company: String = "",
    val starred: Boolean = false,
) {
    val primaryNumber: String? get() = phones.firstOrNull()?.number
    val primaryEmail: String? get() = emails.firstOrNull()?.address
}

/** The editable shape of a contact, shared by the editor and Graveyard restores. */
data class ContactDraft(
    val name: String,
    val phones: List<ContactPhone> = emptyList(),
    val emails: List<ContactEmail> = emptyList(),
    val company: String = "",
    val starred: Boolean = false,
)

/**
 * A contact that was deleted from the main list. The Graveyard keeps its own copy of every field so
 * the person can still be called, messaged, shared, restored or deleted for good without touching
 * the system contacts provider.
 */
data class GraveyardEntry(
    val entryId: String = UUID.randomUUID().toString(),
    val name: String,
    val phones: List<ContactPhone> = emptyList(),
    val emails: List<ContactEmail> = emptyList(),
    val company: String = "",
    val starred: Boolean = false,
    val deletedAt: Long = System.currentTimeMillis(),
) {
    fun toDraft(): ContactDraft = ContactDraft(
        name = name,
        phones = phones,
        emails = emails,
        company = company,
        starred = starred,
    )

    companion object {
        fun fromContact(contact: Contact): GraveyardEntry = GraveyardEntry(
            entryId = UUID.randomUUID().toString(),
            name = contact.name,
            phones = contact.phones,
            emails = contact.emails,
            company = contact.company,
            starred = contact.starred,
            deletedAt = System.currentTimeMillis(),
        )
    }
}

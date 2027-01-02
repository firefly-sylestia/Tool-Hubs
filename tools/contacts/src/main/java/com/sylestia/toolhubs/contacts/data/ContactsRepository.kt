package com.sylestia.toolhubs.contacts.data

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Organization
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.StructuredName
import androidx.core.content.ContextCompat
import java.util.Locale

/** Reads and writes the phone's real contacts through ContactsContract. */
object ContactsRepository {

    fun hasReadPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasWritePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun loadContacts(context: Context, favouritesOnly: Boolean = false): List<Contact> {
        val resolver = context.contentResolver
        val resources = context.resources

        val phonesByContact = mutableMapOf<Long, MutableList<ContactPhone>>()
        resolver.query(
            Phone.CONTENT_URI,
            arrayOf(ContactsContract.Data.CONTACT_ID, Phone.NUMBER, Phone.TYPE),
            null,
            null,
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val numberIndex = cursor.getColumnIndexOrThrow(Phone.NUMBER)
            val typeIndex = cursor.getColumnIndexOrThrow(Phone.TYPE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val number = cursor.getString(numberIndex)?.trim().orEmpty()
                if (number.isEmpty()) continue
                val type = cursor.getInt(typeIndex)
                val list = phonesByContact.getOrPut(id) { mutableListOf() }
                if (list.none { it.number == number }) {
                    val label = Phone.getTypeLabel(resources, type, "").toString()
                    list.add(ContactPhone(number = number, type = type, label = label))
                }
            }
        }

        val emailsByContact = mutableMapOf<Long, MutableList<ContactEmail>>()
        resolver.query(
            Email.CONTENT_URI,
            arrayOf(ContactsContract.Data.CONTACT_ID, Email.ADDRESS, Email.TYPE),
            null,
            null,
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val addressIndex = cursor.getColumnIndexOrThrow(Email.ADDRESS)
            val typeIndex = cursor.getColumnIndexOrThrow(Email.TYPE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val address = cursor.getString(addressIndex)?.trim().orEmpty()
                if (address.isEmpty()) continue
                val type = cursor.getInt(typeIndex)
                val list = emailsByContact.getOrPut(id) { mutableListOf() }
                if (list.none { it.address == address }) {
                    val label = Email.getTypeLabel(resources, type, "").toString()
                    list.add(ContactEmail(address = address, type = type, label = label))
                }
            }
        }

        val companyByContact = mutableMapOf<Long, String>()
        resolver.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.Data.CONTACT_ID, Organization.COMPANY),
            "${ContactsContract.Data.MIMETYPE}=?",
            arrayOf(Organization.CONTENT_ITEM_TYPE),
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val companyIndex = cursor.getColumnIndexOrThrow(Organization.COMPANY)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val company = cursor.getString(companyIndex)?.trim().orEmpty()
                if (company.isNotEmpty() && companyByContact[id].isNullOrEmpty()) {
                    companyByContact[id] = company
                }
            }
        }

        val contacts = ArrayList<Contact>()
        resolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                ContactsContract.Contacts.STARRED,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val starredIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.STARRED)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val starred = cursor.getInt(starredIndex) != 0
                if (favouritesOnly && !starred) continue
                val name = cursor.getString(nameIndex)?.trim().orEmpty().ifBlank { "Unnamed" }
                contacts.add(
                    Contact(
                        id = id,
                        name = name,
                        phones = phonesByContact[id].orEmpty().toList(),
                        emails = emailsByContact[id].orEmpty().toList(),
                        company = companyByContact[id].orEmpty(),
                        starred = starred,
                    )
                )
            }
        }

        val locale = Locale.getDefault()
        return contacts.sortedWith(compareBy({ it.name.lowercase(locale) }, { it.name }))
    }

    fun insertContact(context: Context, draft: ContactDraft): Long {
        val ops = ArrayList<ContentProviderOperation>()
        val rawIndex = ops.size
        ops.add(
            ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null as String?)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null as String?)
                .build()
        )
        appendData(ops, rawContactId = null, rawBackReference = rawIndex, draft = draft)
        val results = context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
        val rawId = results.getOrNull(rawIndex)?.uri?.lastPathSegment?.toLongOrNull() ?: return 0L
        val contactId = findContactId(context.contentResolver, rawId) ?: 0L
        if (contactId != 0L) setStarred(context, contactId, draft.starred)
        return contactId
    }

    /** Returns the contact's (possibly new) id. */
    fun updateContact(context: Context, contactId: Long, draft: ContactDraft): Long {
        val resolver = context.contentResolver
        val rawId = findRawContactId(resolver, contactId)
        if (rawId == null) {
            val newId = insertContact(context, draft)
            if (newId != 0L) deleteContact(context, contactId)
            return newId
        }
        val ops = ArrayList<ContentProviderOperation>()
        ops.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI)
                .withSelection("${ContactsContract.Data.RAW_CONTACT_ID}=?", arrayOf(rawId.toString()))
                .build()
        )
        appendData(ops, rawContactId = rawId, rawBackReference = null, draft = draft)
        resolver.applyBatch(ContactsContract.AUTHORITY, ops)
        setStarred(context, contactId, draft.starred)
        return contactId
    }

    fun deleteContact(context: Context, contactId: Long): Boolean = runCatching {
        val deleted = context.contentResolver.delete(
            ContactsContract.RawContacts.CONTENT_URI,
            "${ContactsContract.RawContacts.CONTACT_ID}=?",
            arrayOf(contactId.toString()),
        )
        deleted > 0
    }.getOrDefault(false)

    fun setStarred(context: Context, contactId: Long, starred: Boolean) {
        val values = ContentValues().apply {
            put(ContactsContract.Contacts.STARRED, if (starred) 1 else 0)
        }
        context.contentResolver.update(
            ContactsContract.Contacts.CONTENT_URI,
            values,
            "${ContactsContract.Contacts._ID}=?",
            arrayOf(contactId.toString()),
        )
    }

    private fun findContactId(resolver: ContentResolver, rawId: Long): Long? {
        resolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            arrayOf(ContactsContract.RawContacts.CONTACT_ID),
            "${ContactsContract.RawContacts._ID}=?",
            arrayOf(rawId.toString()),
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) return cursor.getLong(0)
        }
        return null
    }

    private fun findRawContactId(resolver: ContentResolver, contactId: Long): Long? {
        resolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            arrayOf(ContactsContract.RawContacts._ID, ContactsContract.RawContacts.ACCOUNT_TYPE),
            "${ContactsContract.RawContacts.CONTACT_ID}=?",
            arrayOf(contactId.toString()),
            null,
        )?.use { cursor ->
            var fallback: Long? = null
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val accountType = cursor.getString(1)
                if (fallback == null) fallback = id
                // Prefer the local, account-less raw contact this app created over a synced one.
                if (accountType == null) return id
            }
            return fallback
        }
        return null
    }

    private fun appendData(
        ops: MutableList<ContentProviderOperation>,
        rawContactId: Long?,
        rawBackReference: Int?,
        draft: ContactDraft,
    ) {
        fun add(mimeType: String, configure: ContentProviderOperation.Builder.() -> Unit) {
            val builder = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValue(ContactsContract.Data.MIMETYPE, mimeType)
            if (rawContactId != null) {
                builder.withValue(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
            } else if (rawBackReference != null) {
                builder.withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawBackReference)
            }
            builder.configure()
            ops.add(builder.build())
        }

        val parts = draft.name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val given = parts.firstOrNull().orEmpty()
        val family = if (parts.size > 1) parts.drop(1).joinToString(" ") else ""
        add(StructuredName.CONTENT_ITEM_TYPE) {
            withValue(StructuredName.GIVEN_NAME, given)
            withValue(StructuredName.FAMILY_NAME, family)
            withValue(StructuredName.DISPLAY_NAME, draft.name.trim())
        }
        draft.phones.forEach { phone ->
            add(Phone.CONTENT_ITEM_TYPE) {
                withValue(Phone.NUMBER, phone.number)
                withValue(Phone.TYPE, phone.type)
            }
        }
        draft.emails.forEach { email ->
            add(Email.CONTENT_ITEM_TYPE) {
                withValue(Email.ADDRESS, email.address)
                withValue(Email.TYPE, email.type)
            }
        }
        if (draft.company.isNotBlank()) {
            add(Organization.CONTENT_ITEM_TYPE) {
                withValue(Organization.COMPANY, draft.company.trim())
                withValue(Organization.TYPE, Organization.TYPE_WORK)
            }
        }
    }
}

package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.contacts.data.Contact

private sealed interface PeopleRow {
    data class Header(val letter: String) : PeopleRow
    data class Person(val contact: Contact) : PeopleRow
}

@Composable
fun PeopleScreen(
    contacts: List<Contact>,
    loading: Boolean,
    hasPermission: Boolean,
    favouritesOnly: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenContact: (Contact) -> Unit,
    onAddContact: () -> Unit,
    onCopy: (String) -> Unit,
    onFeedback: (String) -> Unit,
) {
    val palette = LocalContactsPalette.current
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }

    val contactList = contacts.toList()
    val source = remember(contactList, favouritesOnly) {
        if (favouritesOnly) contactList.filter { it.starred } else contactList
    }
    val trimmedQuery = query.trim()
    val filtered = remember(source, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            source
        } else {
            source.filter { contact ->
                contact.name.contains(trimmedQuery, ignoreCase = true) ||
                    contact.phones.any { it.number.contains(trimmedQuery, ignoreCase = true) } ||
                    contact.emails.any { it.address.contains(trimmedQuery, ignoreCase = true) }
            }
        }
    }
    val rows = remember(filtered, trimmedQuery) {
        buildList {
            var lastLetter = ""
            filtered.forEach { contact ->
                if (trimmedQuery.isEmpty()) {
                    val first = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
                    val letter = if (first[0].isLetter()) first else "#"
                    if (letter != lastLetter) {
                        lastLetter = letter
                        add(PeopleRow.Header(letter))
                    }
                }
                add(PeopleRow.Person(contact))
            }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp)) {
            ScreenHeader(
                title = if (favouritesOnly) "Favourites" else "Contacts",
                subtitle = when {
                    !hasPermission -> "Allow access to see the people on this phone"
                    favouritesOnly -> if (source.isEmpty()) "No favourites yet" else "${source.size} favourite${if (source.size == 1) "" else "s"}"
                    else -> if (contacts.isEmpty()) "No contacts yet" else "${contacts.size} contact${if (contacts.size == 1) "" else "s"}"
                },
                trailing = {
                    if (hasPermission) {
                        GlassCircle(onClick = onAddContact, tint = palette.sky, size = 46.dp) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = "Add contact", modifier = Modifier.size(22.dp))
                        }
                    }
                },
            )
            if (hasPermission) {
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    placeholder = {
                        Text(if (favouritesOnly) "Search favourites" else "Search name or number", fontSize = 14.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink,
                        focusedContainerColor = palette.glass,
                        unfocusedContainerColor = palette.glass,
                        cursorColor = palette.sky,
                        focusedBorderColor = palette.sky,
                        unfocusedBorderColor = palette.rim.copy(alpha = 0.65f),
                        focusedPlaceholderColor = palette.inkFaint,
                        unfocusedPlaceholderColor = palette.inkFaint,
                        focusedLeadingIconColor = palette.inkSoft,
                        unfocusedLeadingIconColor = palette.inkSoft,
                        focusedTrailingIconColor = palette.inkSoft,
                        unfocusedTrailingIconColor = palette.inkSoft,
                    ),
                )
            }
        }

        if (!hasPermission) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape).background(palette.sky.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.People, contentDescription = null, tint = palette.sky, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("See your contacts", color = palette.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Contacts needs access to show the people on this phone, and to add, edit or move them to the Graveyard. Nothing leaves your phone.",
                        color = palette.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(18.dp))
                    GlassPill(onClick = onRequestPermission, tint = palette.sky, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.People, contentDescription = null, modifier = Modifier.size(19.dp))
                        Text("Allow access", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassPill(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                        Text("Open app settings", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else if (loading && contacts.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = palette.sky)
            }
        } else if (rows.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                    Box(
                        Modifier.size(54.dp).clip(CircleShape).background(palette.sky.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (favouritesOnly) Icons.Rounded.Star else Icons.Rounded.People,
                            contentDescription = null,
                            tint = palette.sky,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        when {
                            trimmedQuery.isNotEmpty() -> "No matches"
                            favouritesOnly -> "No favourites yet"
                            else -> "No contacts yet"
                        },
                        color = palette.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        when {
                            trimmedQuery.isNotEmpty() -> "Nothing matches \"$trimmedQuery\". Try another name or number."
                            favouritesOnly -> "Open a contact and tap the star to keep it here."
                            else -> "Tap the add button to create your first contact."
                        },
                        color = palette.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = rows,
                    key = { row ->
                        when (row) {
                            is PeopleRow.Header -> "header_${row.letter}"
                            is PeopleRow.Person -> "person_${row.contact.id}"
                        }
                    },
                ) { row ->
                    when (row) {
                        is PeopleRow.Header -> Text(
                            row.letter,
                            color = palette.sky,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 2.dp),
                        )

                        is PeopleRow.Person -> ContactRow(
                            contact = row.contact,
                            onClick = { onOpenContact(row.contact) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val number = row.contact.primaryNumber
                                if (number != null) {
                                    onCopy(number)
                                } else {
                                    onFeedback("${row.contact.name} has no phone number to copy")
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRow(
    contact: Contact,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    GlassRow(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        onLongClick = onLongClick,
        onClickLabel = "Open ${contact.name}",
        onLongClickLabel = "Copy phone number",
    ) {
        ContactAvatar(contact.name, size = 46.dp)
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(
                contact.name,
                color = palette.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val detail = contact.primaryNumber
                ?: contact.primaryEmail
                ?: contact.company.takeIf { it.isNotBlank() }
                ?: "No phone number"
            Text(
                detail,
                color = palette.inkSoft,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (contact.starred) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Rounded.Star, contentDescription = "Favourite", tint = palette.lemon, modifier = Modifier.size(20.dp))
        }
    }
}

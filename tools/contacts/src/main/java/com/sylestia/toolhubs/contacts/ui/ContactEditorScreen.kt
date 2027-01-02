package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.contacts.data.Contact
import com.sylestia.toolhubs.contacts.data.ContactDraft
import com.sylestia.toolhubs.contacts.data.ContactEmail
import com.sylestia.toolhubs.contacts.data.ContactPhone

@Composable
fun ContactEditorScreen(
    contact: Contact?,
    onBack: () -> Unit,
    onSave: (ContactDraft) -> Unit,
) {
    val palette = LocalContactsPalette.current
    val editing = contact != null
    var name by remember(contact) { mutableStateOf(contact?.name.orEmpty()) }
    var company by remember(contact) { mutableStateOf(contact?.company.orEmpty()) }
    var starred by remember(contact) { mutableStateOf(contact?.starred ?: false) }
    val phones = remember(contact) {
        mutableStateListOf<ContactPhone>().apply {
            val existing = contact?.phones.orEmpty()
            if (existing.isEmpty()) add(ContactPhone(number = "")) else addAll(existing)
        }
    }
    val emails = remember(contact) {
        mutableStateListOf<ContactEmail>().apply {
            val existing = contact?.emails.orEmpty()
            if (existing.isEmpty()) add(ContactEmail(address = "")) else addAll(existing)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassCircle(onClick = onBack, size = 44.dp) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(
                if (editing) "Edit contact" else "New contact",
                color = palette.ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassCard(Modifier.fillMaxWidth(), accent = palette.sky, contentPadding = PaddingValues(20.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ContactAvatar(name.ifBlank { "New Contact" }, size = 84.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        name.ifBlank { "New contact" },
                        color = palette.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            GlassField(value = name, onValueChange = { name = it }, label = "Name")
            GlassField(value = company, onValueChange = { company = it }, label = "Company (optional)")

            Text(
                "PHONE",
                color = palette.inkSoft,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
            )
            phones.forEachIndexed { index, phone ->
                val trailing: (@Composable () -> Unit)? = if (phones.size > 1) {
                    { RemoveCellButton(onClick = { phones.removeAt(index) }) }
                } else {
                    null
                }
                GlassField(
                    value = phone.number,
                    onValueChange = { phones[index] = phone.copy(number = it) },
                    label = if (phones.size > 1) "Phone ${index + 1}" else "Phone",
                    keyboardType = KeyboardType.Phone,
                    trailing = trailing,
                )
            }
            GlassPill(
                onClick = { phones.add(ContactPhone(number = "")) },
                height = 42.dp,
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.align(Alignment.Start),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Text("Add phone", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            Text(
                "EMAIL",
                color = palette.inkSoft,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
            )
            emails.forEachIndexed { index, email ->
                val trailing: (@Composable () -> Unit)? = if (emails.size > 1) {
                    { RemoveCellButton(onClick = { emails.removeAt(index) }) }
                } else {
                    null
                }
                GlassField(
                    value = email.address,
                    onValueChange = { emails[index] = email.copy(address = it) },
                    label = if (emails.size > 1) "Email ${index + 1}" else "Email",
                    keyboardType = KeyboardType.Email,
                    trailing = trailing,
                )
            }
            GlassPill(
                onClick = { emails.add(ContactEmail(address = "")) },
                height = 42.dp,
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.align(Alignment.Start),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Text("Add email", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.lemon, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Favourite", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Show this contact in Favourites", color = palette.inkSoft, fontSize = 12.sp)
                    }
                    Switch(
                        checked = starred,
                        onCheckedChange = { starred = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.sky,
                            uncheckedThumbColor = palette.inkSoft,
                            uncheckedTrackColor = palette.glass,
                            uncheckedBorderColor = palette.rim,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(2.dp))
            GlassPill(
                onClick = {
                    onSave(
                        ContactDraft(
                            name = name.trim(),
                            phones = phones.map { it.copy(number = it.number.trim()) }.filter { it.number.isNotEmpty() },
                            emails = emails.map { it.copy(address = it.address.trim()) }.filter { it.address.isNotEmpty() },
                            company = company.trim(),
                            starred = starred,
                        )
                    )
                },
                tint = palette.sky,
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(19.dp))
                Text(if (editing) "Save changes" else "Save contact", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RemoveCellButton(onClick: () -> Unit) {
    val palette = LocalContactsPalette.current
    IconButton(onClick = onClick) {
        Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = palette.tomato, modifier = Modifier.size(18.dp))
    }
}

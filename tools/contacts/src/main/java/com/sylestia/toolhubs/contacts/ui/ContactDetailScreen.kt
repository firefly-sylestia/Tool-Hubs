package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.contacts.data.Contact
import com.sylestia.toolhubs.contacts.util.ContactActions
import kotlinx.coroutines.delay

@Composable
fun ContactDetailScreen(
    contact: Contact?,
    loading: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: () -> Unit,
    onCopy: (String) -> Unit,
    onFeedback: (String) -> Unit,
) {
    val palette = LocalContactsPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showActions by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var copiedValue by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedValue) {
        if (copiedValue != null) {
            delay(1400)
            copiedValue = null
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleButton(onClick = onBack, size = 42.dp) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            if (contact != null) {
                CircleButton(onClick = onToggleStar, size = 42.dp) {
                    MorphIcon(
                        unselected = Icons.Rounded.StarBorder,
                        selected = Icons.Rounded.Star,
                        selectedState = contact.starred,
                        contentDescription = if (contact.starred) "Remove from favourites" else "Add to favourites",
                        tint = if (contact.starred) palette.yellow else palette.ink,
                        size = 20.dp,
                    )
                }
                Spacer(Modifier.width(9.dp))
                CircleButton(onClick = onEdit, size = 42.dp) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit contact", modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(9.dp))
                CircleButton(onClick = { showActions = true }, size = 42.dp) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More actions", modifier = Modifier.size(20.dp))
                }
            }
        }

        if (contact == null) {
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (loading) {
                    CircularProgressIndicator(color = palette.accent, modifier = Modifier.padding(top = 60.dp))
                } else {
                    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                        Text("Contact not found", color = palette.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "This contact is no longer in your main list. Check the Graveyard to find it again.",
                            color = palette.inkSoft,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        Spacer(Modifier.height(16.dp))
                        CapsuleButton(onClick = onBack, tint = palette.accent, modifier = Modifier.fillMaxWidth()) {
                            Text("Back to contacts", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            val primaryNumber = contact.primaryNumber
            val primaryEmail = contact.primaryEmail
            val copy: (String) -> Unit = { value ->
                onCopy(value)
                copiedValue = value
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Avatar(contact.name, size = 88.dp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                contact.name,
                                color = palette.ink,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (contact.company.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    contact.company,
                                    color = palette.inkSoft,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (contact.starred) {
                                Spacer(Modifier.height(10.dp))
                                StatusPill("Favourite", palette.yellow)
                            }
                        }
                    }
                }

                item {
                    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            QuickAction(
                                icon = Icons.Rounded.Phone,
                                label = "Call",
                                tint = palette.accent,
                                enabled = primaryNumber != null,
                                onClick = {
                                    primaryNumber?.let { number ->
                                        if (!ContactActions.dial(context, number)) onFeedback("No phone app found")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            QuickAction(
                                icon = Icons.Rounded.Chat,
                                label = "WhatsApp",
                                tint = palette.green,
                                enabled = primaryNumber != null,
                                onClick = {
                                    primaryNumber?.let { number ->
                                        if (!ContactActions.whatsapp(context, number)) onFeedback("WhatsApp is not available")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            QuickAction(
                                icon = Icons.Rounded.Message,
                                label = "Message",
                                tint = palette.orange,
                                enabled = primaryNumber != null,
                                onClick = {
                                    primaryNumber?.let { number ->
                                        if (!ContactActions.message(context, number)) onFeedback("No messaging app found")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            QuickAction(
                                icon = Icons.Rounded.Share,
                                label = "Share",
                                tint = palette.indigo,
                                onClick = {
                                    if (!ContactActions.share(context, contact.name, contact.phones, contact.emails)) {
                                        onFeedback("No app can share this contact")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (contact.phones.isNotEmpty()) {
                    item { SectionLabel("Phone") }
                    item {
                        SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                            contact.phones.forEachIndexed { index, phone ->
                                InfoRow(
                                    icon = Icons.Rounded.Phone,
                                    tint = palette.accent,
                                    label = phone.label,
                                    value = phone.number,
                                    onClick = {
                                        if (!ContactActions.dial(context, phone.number)) onFeedback("No phone app found")
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        copy(phone.number)
                                    },
                                    onClickLabel = "Call ${contact.name}",
                                    onLongClickLabel = "Copy phone number",
                                    trailing = {
                                        CopyIconButton(
                                            copied = copiedValue == phone.number,
                                            onClick = { copy(phone.number) },
                                        )
                                    },
                                )
                                if (index != contact.phones.lastIndex) RowDivider(start = 58.dp)
                            }
                        }
                    }
                }

                if (contact.emails.isNotEmpty()) {
                    item { SectionLabel("Email") }
                    item {
                        SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                            contact.emails.forEachIndexed { index, email ->
                                InfoRow(
                                    icon = Icons.Rounded.Email,
                                    tint = palette.purple,
                                    label = email.label,
                                    value = email.address,
                                    onClick = {
                                        if (!ContactActions.email(context, email.address)) onFeedback("No email app found")
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        copy(email.address)
                                    },
                                    onClickLabel = "Email ${contact.name}",
                                    onLongClickLabel = "Copy email address",
                                    trailing = {
                                        CopyIconButton(
                                            copied = copiedValue == email.address,
                                            onClick = { copy(email.address) },
                                        )
                                    },
                                )
                                if (index != contact.emails.lastIndex) RowDivider(start = 58.dp)
                            }
                        }
                    }
                }

                if (contact.company.isNotBlank()) {
                    item { SectionLabel("Work") }
                    item {
                        SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                            InfoRow(
                                icon = Icons.Rounded.Work,
                                tint = palette.orange,
                                label = "Company",
                                value = contact.company,
                                onClick = { copy(contact.company) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    copy(contact.company)
                                },
                                onClickLabel = "Copy company",
                                onLongClickLabel = "Copy company",
                                trailing = {
                                    CopyIconButton(
                                        copied = copiedValue == contact.company,
                                        onClick = { copy(contact.company) },
                                    )
                                },
                            )
                        }
                    }
                }

                item {
                    CapsuleButton(
                        onClick = { confirmDelete = true },
                        tint = palette.destructive,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(19.dp))
                        Text("Move to Graveyard", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (showActions) {
                val actions = buildList {
                    if (primaryNumber != null) {
                        add(
                            SheetAction(Icons.Rounded.Phone, "Call $primaryNumber", palette.accent) {
                                if (!ContactActions.dial(context, primaryNumber)) onFeedback("No phone app found")
                            }
                        )
                        add(
                            SheetAction(Icons.Rounded.Chat, "WhatsApp $primaryNumber", palette.green) {
                                if (!ContactActions.whatsapp(context, primaryNumber)) onFeedback("WhatsApp is not available")
                            }
                        )
                        add(
                            SheetAction(Icons.Rounded.Message, "Message $primaryNumber", palette.orange) {
                                if (!ContactActions.message(context, primaryNumber)) onFeedback("No messaging app found")
                            }
                        )
                        add(
                            SheetAction(Icons.Rounded.ContentCopy, "Copy number", palette.accent) {
                                copy(primaryNumber)
                            }
                        )
                    }
                    if (primaryEmail != null) {
                        add(
                            SheetAction(Icons.Rounded.Email, "Email $primaryEmail", palette.purple) {
                                if (!ContactActions.email(context, primaryEmail)) onFeedback("No email app found")
                            }
                        )
                        add(
                            SheetAction(Icons.Rounded.ContentCopy, "Copy email", palette.accent) {
                                copy(primaryEmail)
                            }
                        )
                    }
                    add(
                        SheetAction(Icons.Rounded.Share, "Share contact", palette.indigo) {
                            if (!ContactActions.share(context, contact.name, contact.phones, contact.emails)) {
                                onFeedback("No app can share this contact")
                            }
                        }
                    )
                    add(
                        SheetAction(Icons.Rounded.Edit, "Edit contact", palette.accent) {
                            onEdit()
                        }
                    )
                    add(
                        SheetAction(Icons.Rounded.DeleteForever, "Move to Graveyard", palette.destructive) {
                            confirmDelete = true
                        }
                    )
                }
                ActionSheet(title = contact.name, actions = actions, onDismiss = { showActions = false })
            }

            if (confirmDelete) {
                ConfirmDialog(
                    title = "Move ${contact.name} to the Graveyard?",
                    message = "This removes the contact from your main contacts. It stays in the Graveyard, where you can still call, WhatsApp, share or restore it.",
                    confirmLabel = "Move to Graveyard",
                    destructive = true,
                    onConfirm = onDelete,
                    onDismiss = { confirmDelete = false },
                )
            }
        }
    }
}

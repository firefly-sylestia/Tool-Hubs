package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.contacts.data.GraveyardEntry
import com.sylestia.toolhubs.contacts.util.ContactActions
import kotlinx.coroutines.delay

@Composable
fun GraveyardDetailScreen(
    entry: GraveyardEntry,
    onBack: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    onCopy: (String) -> Unit,
    onFeedback: (String) -> Unit,
) {
    val palette = LocalContactsPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var confirmDelete by remember { mutableStateOf(false) }
    var copiedValue by remember { mutableStateOf<String?>(null) }
    val primaryNumber = entry.phones.firstOrNull()?.number
    val copy: (String) -> Unit = { value ->
        onCopy(value)
        copiedValue = value
    }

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
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.purple.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = palette.purple, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text("IN THE GRAVEYARD", color = palette.purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(entry.name, size = 88.dp, graveyard = true)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            entry.name,
                            color = palette.ink,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (entry.company.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                entry.company,
                                color = palette.inkSoft,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Moved here ${formatGraveDate(entry.deletedAt)}",
                            color = palette.inkFaint,
                            fontSize = 12.sp,
                        )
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
                            icon = Icons.Rounded.Share,
                            label = "Share",
                            tint = palette.indigo,
                            onClick = {
                                if (!ContactActions.share(context, entry.name, entry.phones, entry.emails)) {
                                    onFeedback("No app can share this contact")
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                        QuickAction(
                            icon = Icons.Rounded.ContentCopy,
                            label = "Copy",
                            tint = palette.accent,
                            enabled = primaryNumber != null,
                            onClick = {
                                primaryNumber?.let { copy(it) } ?: onFeedback("${entry.name} has no phone number to copy")
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (entry.phones.isNotEmpty()) {
                item { SectionLabel("Phone") }
                item {
                    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                        entry.phones.forEachIndexed { index, phone ->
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
                                onClickLabel = "Call ${entry.name}",
                                onLongClickLabel = "Copy phone number",
                                trailing = {
                                    CopyIconButton(
                                        copied = copiedValue == phone.number,
                                        onClick = { copy(phone.number) },
                                    )
                                },
                            )
                            if (index != entry.phones.lastIndex) RowDivider(start = 58.dp)
                        }
                    }
                }
            }

            if (entry.emails.isNotEmpty()) {
                item { SectionLabel("Email") }
                item {
                    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                        entry.emails.forEachIndexed { index, email ->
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
                                onClickLabel = "Email ${entry.name}",
                                onLongClickLabel = "Copy email address",
                                trailing = {
                                    CopyIconButton(
                                        copied = copiedValue == email.address,
                                        onClick = { copy(email.address) },
                                    )
                                },
                            )
                            if (index != entry.emails.lastIndex) RowDivider(start = 58.dp)
                        }
                    }
                }
            }

            item {
                CapsuleButton(onClick = onRestore, tint = palette.success, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(19.dp))
                    Text("Restore to Contacts", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            item {
                CapsuleButton(
                    onClick = { confirmDelete = true },
                    tint = palette.destructive,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(19.dp))
                    Text("Delete forever", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete ${entry.name} forever?",
            message = "This cannot be undone. The contact will be removed from the Graveyard and will not come back to your contacts.",
            confirmLabel = "Delete forever",
            destructive = true,
            onConfirm = onDeleteForever,
            onDismiss = { confirmDelete = false },
        )
    }
}

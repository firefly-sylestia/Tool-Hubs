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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.Icon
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
import com.sylestia.toolhubs.contacts.data.GraveyardEntry
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val graveDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

internal fun formatGraveDate(millis: Long): String =
    graveDateFormat.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

@Composable
fun GraveyardScreen(
    entries: List<GraveyardEntry>,
    onOpen: (GraveyardEntry) -> Unit,
    onCopy: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onEmptyGraveyard: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    val haptic = LocalHapticFeedback.current
    var confirmEmpty by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            ScreenHeader(
                title = "Graveyard",
                subtitle = when (entries.size) {
                    0 -> "Deleted contacts rest here"
                    1 -> "1 departed contact, kept until you let go"
                    else -> "${entries.size} departed contacts, kept until you let go"
                },
            )
        }

        if (entries.isEmpty()) {
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                    Box(
                        Modifier.size(58.dp).clip(CircleShape).background(palette.grape.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = palette.grape, modifier = Modifier.size(27.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("The Graveyard is empty", color = palette.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Contacts you remove from the main list are kept here with their numbers and emails. You can still call, WhatsApp or share them, restore them, or delete them for good.",
                        color = palette.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = entries, key = { it.entryId }) { entry ->
                    val number = entry.phones.firstOrNull()?.number
                    GlassRow(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpen(entry) },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (number != null) {
                                onCopy(number)
                            } else {
                                onFeedback("${entry.name} has no phone number to copy")
                            }
                        },
                        onClickLabel = "Open ${entry.name}",
                        onLongClickLabel = "Copy phone number",
                    ) {
                        ContactAvatar(entry.name, size = 46.dp, graveyard = true)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.name,
                                color = palette.ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                number ?: entry.emails.firstOrNull()?.address ?: "No phone number",
                                color = palette.inkSoft,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Moved here ${formatGraveDate(entry.deletedAt)}",
                                color = palette.inkFaint,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(20.dp))
                    }
                }
                item {
                    GlassPill(
                        onClick = { confirmEmpty = true },
                        tint = palette.tomato,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(19.dp))
                        Text("Empty the Graveyard", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (confirmEmpty) {
        ConfirmDialog(
            title = "Empty the Graveyard?",
            message = "All ${entries.size} contacts kept here will be deleted forever. This cannot be undone.",
            confirmLabel = "Empty it",
            destructive = true,
            onConfirm = onEmptyGraveyard,
            onDismiss = { confirmEmpty = false },
        )
    }
}

package com.sylestia.toolhubs.fancy.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.fancy.BuildConfig

@Composable
fun FancySettingsScreen(
    autoCapture: Boolean,
    clipCount: Int,
    pinnedCount: Int,
    onToggleAutoCapture: (Boolean) -> Unit,
    onCaptureNow: () -> Unit,
    onDeleteUnpinned: () -> Unit,
    onDeleteAll: () -> Unit,
    onShowIntro: () -> Unit,
) {
    val palette = LocalFancyPalette.current
    var confirmDeleteUnpinned by remember { mutableStateOf(false) }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp)) {
            ScreenTitle(
                title = "Settings",
                subtitle = "Capture, storage and app info",
            )
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 4.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionLabel("Capture")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.ContentPaste,
                    tint = palette.accent,
                    title = "Auto capture on open",
                    subtitle = "Save the clipboard each time you open Fancy",
                    trailing = {
                        Switch(
                            checked = autoCapture,
                            onCheckedChange = onToggleAutoCapture,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = palette.success,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = palette.fill,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                        )
                    },
                )
                RowDivider(start = 46.dp)
                SettingsRow(
                    icon = Icons.Rounded.History,
                    tint = palette.teal,
                    title = "Save clipboard now",
                    subtitle = "Grab what is on the clipboard this moment",
                    onClick = onCaptureNow,
                )
                RowDivider(start = 46.dp)
                SettingsRow(
                    icon = Icons.Rounded.PushPin,
                    tint = palette.indigo,
                    title = "Saved clips",
                    subtitle = "$clipCount clip${if (clipCount == 1) "" else "s"} in Fancy, $pinnedCount pinned",
                )
            }

            SectionLabel("Permissions")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.success, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("No extra permissions needed", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Fancy never asks for storage, contacts or location. Its photos live in Fancy's private app storage.",
                            color = palette.inkSoft,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                RowDivider()
                Spacer(Modifier.height(2.dp))
                CheckRow(
                    icon = Icons.Rounded.ContentPaste,
                    tint = palette.accent,
                    title = "Clipboard capture",
                    description = "Reads the clipboard only while Fancy is open or when you tap the Fancy tile.",
                    status = "Allowed",
                    statusColor = palette.success,
                )
                RowDivider()
                CheckRow(
                    icon = Icons.Rounded.Share,
                    tint = palette.indigo,
                    title = "Share target",
                    description = "Other apps can share text and photos straight into Fancy.",
                    status = "Allowed",
                    statusColor = palette.success,
                )
                RowDivider()
                CheckRow(
                    icon = Icons.Rounded.Tune,
                    tint = palette.warning,
                    title = "Quick Settings tile",
                    description = "Open Quick Settings, tap Edit, then drag Fancy into your tiles to capture from any app.",
                    status = "Setup",
                    statusColor = palette.warning,
                )
            }

            SectionLabel("Storage")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.DeleteForever,
                    tint = palette.warning,
                    title = "Delete unpinned clips",
                    subtitle = "Keep pinned clips and remove the rest",
                    titleColor = palette.ink,
                    onClick = { confirmDeleteUnpinned = true },
                )
                RowDivider(start = 46.dp)
                SettingsRow(
                    icon = Icons.Rounded.DeleteForever,
                    tint = palette.destructive,
                    title = "Delete all clips",
                    subtitle = "Remove every clip, including pinned ones",
                    titleColor = palette.destructive,
                    onClick = { confirmDeleteAll = true },
                )
            }

            SectionLabel("About")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    tint = palette.purple,
                    title = "Replay intro",
                    subtitle = "See how Fancy works again",
                    onClick = onShowIntro,
                )
                RowDivider(start = 46.dp)
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    tint = palette.accent,
                    title = "Fancy",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                )
            }
        }
    }

    if (confirmDeleteUnpinned) {
        ConfirmDialog(
            title = "Delete unpinned clips?",
            message = "Every clip that is not pinned will be removed. Pinned clips stay exactly where they are.",
            confirmLabel = "Delete unpinned",
            destructive = true,
            onConfirm = onDeleteUnpinned,
            onDismiss = { confirmDeleteUnpinned = false },
        )
    }
    if (confirmDeleteAll) {
        ConfirmDialog(
            title = "Delete all clips?",
            message = "Every clip, including pinned photos and links, will be removed from Fancy. This cannot be undone.",
            confirmLabel = "Delete all",
            destructive = true,
            onConfirm = onDeleteAll,
            onDismiss = { confirmDeleteAll = false },
        )
    }
}

@Composable
private fun CheckRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String,
    status: String,
    statusColor: Color,
) {
    val palette = LocalFancyPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                StatusPill(status, statusColor)
            }
            Spacer(Modifier.height(3.dp))
            Text(description, color = palette.inkSoft, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

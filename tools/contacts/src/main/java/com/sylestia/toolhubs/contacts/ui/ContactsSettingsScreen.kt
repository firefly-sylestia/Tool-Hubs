package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.contacts.BuildConfig

@Composable
fun ContactsSettingsScreen(
    hasRead: Boolean,
    hasWrite: Boolean,
    contactCount: Int,
    graveyardCount: Int,
    onRequestPermissions: () -> Unit,
    onOpenSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onShowIntro: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp)) {
            ScreenTitle("Settings", "Permissions, backup and about")
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SectionLabel("Permissions")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                PermissionRow(
                    title = "Contacts access",
                    description = "Read the people on this phone to show them in Contacts and Favourites.",
                    granted = hasRead,
                    onAllow = onRequestPermissions,
                    onOpenSettings = onOpenSettings,
                )
                RowDivider()
                PermissionRow(
                    title = "Edit contacts",
                    description = "Add, edit and star contacts, move them to the Graveyard, restore them and import a backup.",
                    granted = hasWrite,
                    onAllow = onRequestPermissions,
                    onOpenSettings = onOpenSettings,
                )
            }

            SectionLabel("Backup")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.CloudUpload,
                    tint = palette.accent,
                    title = "Export backup",
                    subtitle = "Save $contactCount contact${if (contactCount == 1) "" else "s"} and $graveyardCount Graveyard entr${if (graveyardCount == 1) "y" else "ies"} to a JSON file",
                    onClick = onExportBackup,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Rounded.CloudDownload,
                    tint = palette.purple,
                    title = "Import backup",
                    subtitle = "Add contacts and Graveyard entries from a backup file",
                    onClick = onImportBackup,
                )
            }

            SectionLabel("About")
            SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    tint = palette.orange,
                    title = "Replay intro",
                    subtitle = "See the welcome tour again",
                    onClick = onShowIntro,
                )
                RowDivider()
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Version",
                        color = palette.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(BuildConfig.VERSION_NAME, color = palette.inkSoft, fontSize = 14.sp)
                }
            }
        }
    }
}

package com.sylestia.toolhubs.fireflypresence

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.designsystem.ToolHubsTheme
import com.sylestia.toolhubs.fireflypresence.playback.AmazonPlaybackListener
import com.sylestia.toolhubs.fireflypresence.playback.PlaybackSnapshot
import com.sylestia.toolhubs.fireflypresence.playback.PlaybackSnapshotStore
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyRemoteBridge
import com.sylestia.toolhubs.ui.HubBackdrop
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ToolHubsTheme { FireflyPresenceApp() } }
    }
    override fun onStop() {
        SpotifyRemoteBridge.disconnect()
        super.onStop()
    }
}

@Composable
private fun FireflyPresenceApp() {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(PlaybackSnapshot()) }
    var hasListenerAccess by remember { mutableStateOf(hasNotificationListenerAccess(context)) }
    var spotifyStatus by remember { mutableStateOf("Not connected") }

    LaunchedEffect(Unit) {
        while (true) {
            snapshot = PlaybackSnapshotStore(context).read()
            hasListenerAccess = hasNotificationListenerAccess(context)
            delay(1_000)
        }
    }

    HubBackdrop {
        Surface(color = Color.Transparent, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("FIREFLY PRESENCE", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                    Text("Let your listening\ntravel with you.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                    Text("A bridge between the music you play and the music you want to keep track of.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Icon(Icons.Rounded.Sensors, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("AMAZON MUSIC", style = MaterialTheme.typography.labelLarge, letterSpacing = 1.2.sp)
                        }
                        if (snapshot.hasTrack) {
                            Text(snapshot.title.ifBlank { "Unknown track" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Text(snapshot.artist.ifBlank { "Artist unavailable" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (snapshot.album.isNotBlank()) Text(snapshot.album, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text(if (snapshot.isPlaying) "Playback detected" else "Session found · not currently playing", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelMedium)
                            OutlinedButton(onClick = { openSpotifySearch(context, snapshot.spotifySearchQuery) }, modifier = Modifier.fillMaxWidth(), enabled = snapshot.spotifySearchQuery.isNotBlank()) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null)
                                Text("Find this track on Spotify")
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                            }
                        } else {
                            Text("Waiting for a track", style = MaterialTheme.typography.titleLarge)
                            Text(if (hasListenerAccess) "Play something in Amazon Music. Firefly will read its active media-session details here." else "Give Firefly notification access to detect Amazon Music's media session.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("DETECTION ACCESS", style = MaterialTheme.typography.labelLarge, letterSpacing = 1.2.sp)
                        }
                        Text(if (hasListenerAccess) "Connected to Android media sessions" else "Notification access is not enabled", fontWeight = FontWeight.Medium)
                        Text("Android requires this user-granted permission before an app can inspect active media sessions. Firefly only reads metadata such as title, artist and album.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (hasListenerAccess) "Manage notification access" else "Enable detection")
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SPOTIFY REMOTE", style = MaterialTheme.typography.labelLarge, letterSpacing = 1.2.sp)
                        Text(spotifyStatus, fontWeight = FontWeight.Medium)
                        Text("Authorize Firefly once. It can then send supported commands to the installed Spotify app without opening its player screen. Exact-track playback depends on your account's on-demand capability.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { SpotifyRemoteBridge.authorize(context) { spotifyStatus = it } }, modifier = Modifier.fillMaxWidth(), enabled = BuildConfig.SPOTIFY_CLIENT_ID.isNotBlank()) {
                            Text("Connect to Spotify")
                        }
                        if (BuildConfig.SPOTIFY_CLIENT_ID.isBlank()) Text("Spotify developer Client ID is not configured in this build.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Amazon detection runs through Android's media-session listener. Spotify remote connections are short-lived and are released after an operation, allowing Spotify to continue playback in its own background service. Automatic track matching is the next milestone.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun hasNotificationListenerAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
    val component = ComponentName(context, AmazonPlaybackListener::class.java).flattenToString()
    return enabled.split(':').any { it.equals(component, ignoreCase = true) }
}

private fun openSpotifySearch(context: Context, query: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/${Uri.encode(query)}")))
}

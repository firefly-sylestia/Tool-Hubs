package com.sylestia.toolhubs.fireflypresence

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.designsystem.ToolHubsTheme
import com.sylestia.toolhubs.fireflypresence.playback.AmazonPlaybackListener
import com.sylestia.toolhubs.fireflypresence.playback.PlaybackSnapshot
import com.sylestia.toolhubs.fireflypresence.playback.PlaybackSnapshotStore
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyWebAuth
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyRemoteBridge
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyMediaSessionStore
import com.sylestia.toolhubs.fireflypresence.spotify.SpotifyPlaybackSnapshot
import com.sylestia.toolhubs.fireflypresence.shizuku.ShizukuSpotifyAssist
import kotlinx.coroutines.delay

private val Ink = Color(0xFFF4F7FA)
private val Muted = Color(0xFFB6C2CF)
private val Panel = Color(0xFF151F2B)
private val PanelSoft = Color(0xFF101923)
private val Accent = Color(0xFF68E2C4)
private object SpotifyConnectionStatus { var value by mutableStateOf<String?>(null) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SpotifyRemoteBridge.initialize(applicationContext)
        setContent { ToolHubsTheme { FireflyPresenceApp() } }
        SpotifyWebAuth.handleRedirect(this, intent?.data) { message ->
            runOnUiThread { SpotifyConnectionStatus.value = message }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SpotifyWebAuth.handleRedirect(this, intent.data) { message ->
            runOnUiThread { SpotifyConnectionStatus.value = message }
        }
    }

    // Spotify's built-in authorization opens the Spotify app temporarily. Do not
    // disconnect from onStop(): Android calls it during that hand-off, which can
    // cancel the very authorization flow we are trying to complete.
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        SpotifyRemoteBridge.handleAuthorizationResult(requestCode, resultCode, data)
    }

    override fun onDestroy() {
        if (isFinishing) SpotifyRemoteBridge.disconnect()
        super.onDestroy()
    }
}

@Composable
private fun FireflyPresenceApp() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var snapshot by remember { mutableStateOf(PlaybackSnapshot()) }
    var hasListenerAccess by remember { mutableStateOf(hasNotificationListenerAccess(context)) }
    var spotifyStatus by remember { mutableStateOf("Not connected") }
    var spotifyPlayback by remember { mutableStateOf(SpotifyPlaybackSnapshot()) }
    var playbackClock by remember { mutableLongStateOf(0L) }
    var shizukuStatus by remember { mutableStateOf("Checking Shizuku…") }
    var shizukuConnection by remember { mutableStateOf(ShizukuSpotifyAssist.connectionState()) }
    var showAdvanced by remember { mutableStateOf(false) }
    LaunchedEffect(SpotifyConnectionStatus.value) { SpotifyConnectionStatus.value?.let { spotifyStatus = it; SpotifyConnectionStatus.value = null } }

    LaunchedEffect(Unit) {
        while (true) {
            playbackClock = android.os.SystemClock.elapsedRealtime()
            snapshot = PlaybackSnapshotStore(context).read()
            spotifyPlayback = SpotifyMediaSessionStore(context).read()
            hasListenerAccess = hasNotificationListenerAccess(context)
            shizukuConnection = ShizukuSpotifyAssist.connectionState()
            delay(900)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF080D14), Color(0xFF101D29), Color(0xFF0A151D))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("TOOL HUBS  /  MUSIC BRIDGE", color = Accent, fontSize = 11.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
                Text("Firefly Presence", color = Ink, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                Text("Amazon first. Spotify hand-off second.", color = Muted, fontSize = 15.sp)
            }

            Surface(
                color = Panel,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, tint = Accent)
                        Text("AMAZON MUSIC", color = Accent, fontSize = 12.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        StatusPill(if (snapshot.isPlaying) "PLAYING" else if (snapshot.hasTrack) "PAUSED" else "WAITING", snapshot.isPlaying)
                    }
                    if (snapshot.hasTrack) {
                        Text(snapshot.title.ifBlank { "Unknown track" }, color = Ink, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold)
                        Text(snapshot.artist.ifBlank { "Artist unavailable" }, color = Muted, fontSize = 15.sp)
                        if (snapshot.album.isNotBlank()) Text(snapshot.album, color = Muted, fontSize = 13.sp)
                        OutlinedButton(
                            onClick = { openSpotifySearch(context, snapshot.spotifySearchQuery) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = snapshot.spotifySearchQuery.isNotBlank(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Find this track in Spotify")
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        }
                    } else {
                        Text("Waiting for a track", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (hasListenerAccess) "Start a song in Amazon Music. Firefly will pick up its title and artist in the background."
                            else "Enable notification access below, then play a song in Amazon Music.",
                            color = Muted,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            if (!hasListenerAccess) {
            Surface(color = PanelSoft, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Accent)
                        Text("BACKGROUND DETECTION", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        if (hasListenerAccess) "Permission enabled" else "Permission needed",
                        color = if (hasListenerAccess) Accent else Color(0xFFFFC477),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Android lets Firefly read active media-session metadata after you grant this access. It does not read audio or record sound.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(
                        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF06251F))
                    ) {
                        Text(if (hasListenerAccess) "Manage detection access" else "Enable detection")
                    }
                }
            }

            }

            if (!shizukuConnection.ready) {
                Surface(color = PanelSoft, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("SHIZUKU", color = Accent, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            StatusPill(if (shizukuConnection.running) "PERMISSION NEEDED" else "OFFLINE", false)
                        }
                        Text(shizukuConnection.label, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (shizukuConnection.running) "The Shizuku service is reachable. Firefly still needs its own permission grant."
                            else "Start Shizuku using Wireless Debugging. This status updates automatically when its service connects.",
                            color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                        Button(onClick = {
                            if (shizukuConnection.running) {
                                ShizukuSpotifyAssist.requestAccess(context) { message ->
                                    shizukuStatus = message
                                    shizukuConnection = ShizukuSpotifyAssist.connectionState()
                                }
                            } else {
                                val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                                if (launch != null) context.startActivity(launch)
                                else shizukuStatus = "Install Shizuku, then start it with Wireless Debugging."
                            }
                        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF06251F))) {
                            Text(if (shizukuConnection.running) "Grant Firefly permission" else "Open Shizuku")
                        }
                        if (shizukuStatus.isNotBlank() && shizukuStatus != "Checking Shizuku…") {
                            Text(shizukuStatus, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }

            TextButton(onClick = { showAdvanced = !showAdvanced }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showAdvanced) "Hide connection options" else "Connection & account options", color = Muted)
            }

            if (showAdvanced) {
            Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SPOTIFY WEB", color = Accent, fontSize = 12.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Text("Works without a developer account", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Search Spotify's public web catalogue and open the result in Spotify. No Client ID, OAuth setup or Premium subscription is needed for this manual hand-off.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Button(
                        onClick = {
                            val query = if (snapshot.hasTrack) snapshot.spotifySearchQuery else ""
                            openSpotifySearch(context, query)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF06251F))
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (snapshot.hasTrack) "Search current track on Spotify" else "Open Spotify Web")
                    }
                }
            }

            Surface(color = PanelSoft, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SPOTIFY APP REMOTE", color = Accent, fontSize = 12.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Text(spotifyStatus, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Register this exact Redirect URI in your Spotify Developer Dashboard:", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                    Text(SpotifyWebAuth.REDIRECT_URI, color = Ink, fontSize = 12.sp, lineHeight = 17.sp)
                    OutlinedButton(onClick = { clipboard.setText(AnnotatedString(SpotifyWebAuth.REDIRECT_URI)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)) { Text("Copy redirect URI") }
                    Text(
                        "Sign in through Spotify Accounts in a secure in-app browser tab. Your password is entered only on Spotify, and Firefly never sees it. This authorizes your Spotify account; App Remote playback still has its own installed-app connection requirement.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    if (BuildConfig.SPOTIFY_CLIENT_ID.isNotBlank()) {
                        Button(
                            onClick = {
                                spotifyStatus = "Opening secure Spotify sign-in…"
                                SpotifyWebAuth.start(context as MainActivity) { spotifyStatus = it }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1ED760), contentColor = Color(0xFF06210F))
                        ) { Text("Sign in inside Firefly") }
                    } else {
                        Text("Not configured yet · Spotify Web search above still works.", color = Color(0xFFFFC477), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        OutlinedButton(
                            onClick = { openDeveloperDashboard(context) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                        ) {
                            Text("Open Spotify Developer Dashboard")
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        }
                        Text("You only need to create an app and copy its Client ID into the local Gradle property. Steps are in the setup guide below.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }


            }

            Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("SPOTIFY LISTENING SYNC", color = Accent, fontSize = 12.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Text(spotifyPlayback.message, color = if (spotifyPlayback.isPlaying) Accent else Muted, fontSize = 13.sp, lineHeight = 18.sp)
                    if (spotifyPlayback.hasTrack) {
                        Text(spotifyPlayback.title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(spotifyPlayback.artist, color = Muted, fontSize = 14.sp)
                        if (spotifyPlayback.album.isNotBlank()) Text(spotifyPlayback.album, color = Muted, fontSize = 12.sp)
                        Text(if (spotifyPlayback.isPlaying) "Now playing on Spotify" else "Paused on Spotify", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("Detected directly from Spotify's Android media session using notification access. No Spotify Web API playback permission or Premium plan is needed.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                    if (shizukuConnection.ready) {
                    Divider(color = Color(0xFF263543))
                        Text("SHIZUKU BACKGROUND ASSIST", color = Accent, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                        Text(shizukuStatus, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                        Button(onClick = {
                            shizukuStatus = "Checking Shizuku and Spotify session…"
                            ShizukuSpotifyAssist.resume(context) { result -> shizukuStatus = result }
                        }, enabled = !spotifyPlayback.isPlaying, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF06251F), disabledContainerColor = Color(0xFF27313C), disabledContentColor = Muted)
                        ) { Text("Resume Spotify in background") }
                        Text(if (!spotifyPlayback.sessionPresent) "Firefly will open Spotify first, then request resume. Android may still route the media key to another active player."
                            else if (spotifyPlayback.isPlaying) "Spotify is already playing."
                            else "Uses Shizuku to launch Spotify, wait for its media session, then send Play. Android may route media keys to the most recently active session.",
                            color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }

            Text(
                "Spotify Free can use manual search and the installed Spotify app. Starting an exact track remotely, Web API playback commands and the Web Playback SDK have Premium-related restrictions. Firefly never marks a song synced unless Spotify confirms playback.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatusPill(label: String, active: Boolean) {
    Surface(color = if (active) Color(0xFF17483E) else Color(0xFF27313C), shape = RoundedCornerShape(50)) {
        Text(label, color = if (active) Accent else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

private fun hasNotificationListenerAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
    val component = ComponentName(context, AmazonPlaybackListener::class.java).flattenToString()
    return enabled.split(':').any { it.equals(component, ignoreCase = true) }
}

private fun openSpotifySearch(context: Context, query: String) {
    if (query.isBlank()) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/")))
        return
    }
    val spotifyIntent = Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:${Uri.encode(query)}")).apply {
        setPackage("com.spotify.music")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(spotifyIntent) }.onFailure {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/${Uri.encode(query)}")))
    }
}

private fun openDeveloperDashboard(context: Context) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.spotify.com/dashboard")))
}

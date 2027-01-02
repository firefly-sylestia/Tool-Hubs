package com.sylestia.toolhubs.fancy.ui

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.sylestia.toolhubs.fancy.data.ClipItem
import com.sylestia.toolhubs.fancy.data.ClipKind
import com.sylestia.toolhubs.fancy.data.ClipStore
import com.sylestia.toolhubs.fancy.data.ClipboardCapture
import com.sylestia.toolhubs.fancy.util.ClipActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun sortClips(list: List<ClipItem>): List<ClipItem> =
    list.sortedWith(compareByDescending<ClipItem> { it.pinned }.thenByDescending { it.createdAt })

@Composable
fun FancyApp(
    resumeTick: Int,
    shareToken: Int = 0,
    shareText: String? = null,
    shareUri: String? = null,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val palette = rememberFancyPalette()
    val store = remember { ClipStore(appContext) }
    val prefs = remember { appContext.getSharedPreferences("fancy_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    val clips = remember { mutableStateListOf<ClipItem>() }
    var tab by remember { mutableIntStateOf(0) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var copiedId by remember { mutableStateOf<String?>(null) }
    var introSeen by remember { mutableStateOf(prefs.getBoolean("intro_seen", false)) }
    var autoCapture by remember { mutableStateOf(prefs.getBoolean("auto_capture", true)) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(message)
        }
    }

    fun persist(next: List<ClipItem>) {
        val sorted = sortClips(next)
        clips.clear()
        clips.addAll(sorted)
        scope.launch(Dispatchers.IO) { store.save(sorted) }
    }

    fun storeIncoming(incoming: ClipItem, announce: Boolean = true): Boolean {
        val current = clips.toList()
        val ordered = sortClips(current)
        val top = ordered.firstOrNull { !it.pinned } ?: ordered.firstOrNull()
        val existing = current.firstOrNull { ClipboardCapture.sameContent(it, incoming) }
        if (existing != null && (existing.pinned || existing.id == top?.id)) return false
        val merged = incoming.copy(
            id = existing?.id ?: incoming.id,
            pinned = existing?.pinned ?: false,
            createdAt = System.currentTimeMillis(),
        )
        persist(current.filterNot { it.id == merged.id } + merged)
        if (announce && existing == null) {
            showMessage(
                when (merged.kind) {
                    ClipKind.LINK -> "Link saved to Fancy"
                    ClipKind.IMAGE -> "Photo saved to Fancy"
                    ClipKind.TEXT -> "Copied text saved to Fancy"
                }
            )
        }
        return true
    }

    fun captureNow(manual: Boolean = false) {
        scope.launch {
            val incoming = withContext(Dispatchers.IO) { ClipboardCapture.captureCurrent(appContext) }
            if (incoming == null) {
                if (manual) showMessage("Nothing to save from the clipboard yet")
                return@launch
            }
            val saved = storeIncoming(incoming)
            if (manual && !saved) showMessage("That clip is already in Fancy")
        }
    }

    fun copyItem(item: ClipItem) {
        if (ClipActions.copy(appContext, item)) {
            showMessage(if (item.kind == ClipKind.IMAGE) "Photo copied to clipboard" else "Copied to clipboard")
        } else {
            showMessage("Could not copy this clip")
        }
    }

    fun shareItem(item: ClipItem) {
        if (!ClipActions.share(appContext, item)) showMessage("No app can share this clip")
    }

    fun noteItem(item: ClipItem) {
        if (!ClipActions.addToNote(appContext, item)) showMessage("No note app found")
    }

    fun openLink(link: String) {
        if (!ClipActions.openLink(appContext, link)) showMessage("No browser found for this link")
    }

    fun togglePin(item: ClipItem) {
        val next = clips.map { clip ->
            if (clip.id == item.id) clip.copy(pinned = !clip.pinned) else clip
        }
        persist(next)
        showMessage(if (item.pinned) "Unpinned" else "Pinned to the top")
    }

    fun deleteClip(item: ClipItem) {
        persist(clips.filterNot { it.id == item.id })
        if (selectedId == item.id) selectedId = null
        showMessage("Clip deleted")
    }

    fun deleteUnpinned() {
        persist(clips.filter { it.pinned })
        selectedId = null
        showMessage("Unpinned clips deleted")
    }

    fun deleteAll() {
        persist(emptyList())
        selectedId = null
        showMessage("All clips deleted")
    }

    // Load saved clips and catch whatever is on the clipboard the first time Fancy opens.
    LaunchedEffect(Unit) {
        clips.clear()
        clips.addAll(store.load())
        if (introSeen && autoCapture) captureNow()
    }

    // Capture again each time the app comes back to the foreground.
    LaunchedEffect(resumeTick) {
        if (resumeTick > 0 && introSeen && autoCapture) captureNow()
    }

    // While Fancy is open, new copies show up straight away.
    DisposableEffect(autoCapture) {
        if (!autoCapture) {
            onDispose { }
        } else {
            val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val listener = ClipboardManager.OnPrimaryClipChangedListener {
                scope.launch {
                    val clip = runCatching { manager?.primaryClip }.getOrNull() ?: return@launch
                    val incoming = withContext(Dispatchers.IO) { ClipboardCapture.captureClip(appContext, clip) } ?: return@launch
                    storeIncoming(incoming)
                }
            }
            manager?.addPrimaryClipChangedListener(listener)
            onDispose { manager?.removePrimaryClipChangedListener(listener) }
        }
    }

    // Content shared into Fancy from other apps.
    LaunchedEffect(shareToken) {
        if (shareToken == 0) return@LaunchedEffect
        val uriText = shareUri
        if (uriText != null) {
            val saved = withContext(Dispatchers.IO) {
                val path = ClipboardCapture.saveImage(appContext, Uri.parse(uriText))
                if (path != null) ClipItem(kind = ClipKind.IMAGE, text = shareText.orEmpty().trim(), imagePath = path) else null
            }
            if (saved != null) {
                storeIncoming(saved, announce = false)
                showMessage("Photo saved to Fancy")
                tab = 0
            } else {
                showMessage("Could not save that photo")
            }
        } else {
            val text = shareText?.trim().orEmpty()
            if (text.isNotEmpty()) {
                storeIncoming(ClipboardCapture.fromText(text), announce = false)
                showMessage("Saved to Fancy")
                tab = 0
            }
        }
    }

    LaunchedEffect(copiedId) {
        if (copiedId != null) {
            kotlinx.coroutines.delay(1300)
            copiedId = null
        }
    }

    LaunchedEffect(selectedId, clips.size) {
        if (selectedId != null && clips.none { it.id == selectedId }) selectedId = null
    }

    BackHandler(enabled = selectedId != null || tab != 0) {
        when {
            selectedId != null -> selectedId = null
            tab != 0 -> tab = 0
        }
    }

    CompositionLocalProvider(LocalFancyPalette provides palette) {
        AppBackground(Modifier.fillMaxSize()) {
            if (!introSeen) {
                FancyIntroScreen(
                    onFinish = {
                        prefs.edit().putBoolean("intro_seen", true).apply()
                        introSeen = true
                        captureNow()
                    },
                )
                return@AppBackground
            }
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHost) },
                bottomBar = {
                    TabBar(
                        items = listOf(
                            TabItem(Icons.Rounded.History, Icons.Rounded.History, "History"),
                            TabItem(Icons.Rounded.Pin, Icons.Rounded.PushPin, "Pinned"),
                            TabItem(Icons.Rounded.Settings, Icons.Rounded.Settings, "Settings"),
                        ),
                        selectedIndex = tab,
                        onSelect = { tab = it },
                    )
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (tab) {
                        0, 1 -> HistoryScreen(
                            clips = clips,
                            pinnedOnly = tab == 1,
                            onOpen = { selectedId = it.id },
                            onCopy = { item ->
                                copiedId = item.id
                                copyItem(item)
                            },
                            onShare = { shareItem(it) },
                            onNote = { noteItem(it) },
                            onTogglePin = { togglePin(it) },
                            onDelete = { deleteClip(it) },
                            onOpenLink = { openLink(it) },
                            onCaptureNow = { captureNow(manual = true) },
                        )

                        else -> FancySettingsScreen(
                            autoCapture = autoCapture,
                            clipCount = clips.size,
                            pinnedCount = clips.count { it.pinned },
                            onToggleAutoCapture = { enabled ->
                                autoCapture = enabled
                                prefs.edit().putBoolean("auto_capture", enabled).apply()
                                showMessage(if (enabled) "Auto capture on" else "Auto capture off")
                            },
                            onCaptureNow = { captureNow(manual = true) },
                            onDeleteUnpinned = { deleteUnpinned() },
                            onDeleteAll = { deleteAll() },
                            onShowIntro = {
                                prefs.edit().putBoolean("intro_seen", false).apply()
                                introSeen = false
                            },
                        )
                    }
                }
            }

            val selected = selectedId?.let { id -> clips.firstOrNull { it.id == id } }
            if (selected != null) {
                ClipDetailSheet(
                    item = selected,
                    copied = copiedId == selected.id,
                    onCopy = {
                        copiedId = selected.id
                        copyItem(selected)
                    },
                    onShare = { shareItem(selected) },
                    onNote = { noteItem(selected) },
                    onTogglePin = { togglePin(selected) },
                    onDelete = {
                        deleteClip(selected)
                        selectedId = null
                    },
                    onOpenLink = { openLink(it) },
                    onDismiss = { selectedId = null },
                )
            }
        }
    }
}

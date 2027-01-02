package com.sylestia.toolhubs.contacts.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.sylestia.toolhubs.contacts.data.Contact
import com.sylestia.toolhubs.contacts.data.ContactDraft
import com.sylestia.toolhubs.contacts.data.ContactsRepository
import com.sylestia.toolhubs.contacts.data.GraveyardEntry
import com.sylestia.toolhubs.contacts.data.GraveyardStore
import com.sylestia.toolhubs.contacts.util.ContactActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface AppScreen {
    data object Home : AppScreen
    data class Detail(val contactId: Long) : AppScreen
    data class Edit(val contactId: Long?) : AppScreen
    data class GraveDetail(val entryId: String) : AppScreen
}

@Composable
fun ContactsApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val palette = rememberContactsPalette()
    val store = remember { GraveyardStore(appContext) }
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    val contacts = remember { mutableStateListOf<Contact>() }
    val graveyard = remember { mutableStateListOf<GraveyardEntry>() }
    var loading by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var hasRead by remember { mutableStateOf(ContactsRepository.hasReadPermission(appContext)) }
    var pendingWrite by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(message)
        }
    }

    fun reloadGraveyard() {
        graveyard.clear()
        graveyard.addAll(store.load())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        hasRead = ContactsRepository.hasReadPermission(appContext)
        refreshKey++
        if (ContactsRepository.hasWritePermission(appContext)) {
            val action = pendingWrite
            pendingWrite = null
            action?.invoke()
        }
    }

    fun requestPermissions() {
        permissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS))
    }

    fun ensureWrite(action: () -> Unit) {
        if (ContactsRepository.hasWritePermission(appContext)) {
            action()
        } else {
            pendingWrite = action
            permissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CONTACTS))
        }
    }

    fun copyText(text: String) {
        ContactActions.copy(appContext, "Copied", text)
        showMessage("Copied $text")
    }

    fun restoreEntry(entryId: String) {
        val entry = graveyard.firstOrNull { it.entryId == entryId } ?: return
        ensureWrite {
            scope.launch {
                val newId = runCatching {
                    withContext(Dispatchers.IO) { ContactsRepository.insertContact(appContext, entry.toDraft()) }
                }.getOrNull()
                if (newId != null && newId != 0L) {
                    store.save(store.load().filterNot { it.entryId == entryId })
                    reloadGraveyard()
                    refreshKey++
                    showMessage("${entry.name} restored to Contacts")
                } else {
                    showMessage("Could not restore ${entry.name}.")
                }
            }
        }
    }

    fun deleteContact(contact: Contact) {
        ensureWrite {
            scope.launch {
                val entry = GraveyardEntry.fromContact(contact)
                val deleted = withContext(Dispatchers.IO) { ContactsRepository.deleteContact(appContext, contact.id) }
                if (!deleted) {
                    showMessage("Could not delete ${contact.name}.")
                    return@launch
                }
                store.save(store.load() + entry)
                reloadGraveyard()
                refreshKey++
                if (screen is AppScreen.Detail) screen = AppScreen.Home
                val result = snackbarHost.showSnackbar(
                    message = "${contact.name} moved to the Graveyard",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) restoreEntry(entry.entryId)
            }
        }
    }

    fun saveContact(existingId: Long?, draft: ContactDraft) {
        ensureWrite {
            scope.launch {
                val savedId = runCatching {
                    withContext(Dispatchers.IO) {
                        if (existingId == null) {
                            ContactsRepository.insertContact(appContext, draft)
                        } else {
                            ContactsRepository.updateContact(appContext, existingId, draft)
                        }
                    }
                }.getOrNull()
                if (savedId != null && savedId != 0L) {
                    loading = true
                    refreshKey++
                    screen = AppScreen.Detail(savedId)
                    showMessage(if (existingId == null) "Contact added" else "Contact updated")
                } else {
                    showMessage("Could not save contact.")
                }
            }
        }
    }

    fun toggleStar(contact: Contact) {
        ensureWrite {
            scope.launch {
                val ok = runCatching {
                    withContext(Dispatchers.IO) {
                        ContactsRepository.setStarred(appContext, contact.id, !contact.starred)
                    }
                }.isSuccess
                if (ok) {
                    refreshKey++
                    showMessage(if (contact.starred) "Removed from favourites" else "Added to favourites")
                } else {
                    showMessage("Could not update favourite.")
                }
            }
        }
    }

    fun deleteForever(entryId: String) {
        val entry = graveyard.firstOrNull { it.entryId == entryId } ?: return
        store.save(store.load().filterNot { it.entryId == entryId })
        reloadGraveyard()
        if (screen is AppScreen.GraveDetail) screen = AppScreen.Home
        showMessage("${entry.name} is gone for good")
    }

    fun emptyGraveyard() {
        store.save(emptyList())
        reloadGraveyard()
        showMessage("The Graveyard is empty")
    }

    LaunchedEffect(refreshKey, hasRead) {
        reloadGraveyard()
        val read = ContactsRepository.hasReadPermission(appContext)
        if (hasRead != read) hasRead = read
        if (!read) {
            contacts.clear()
            loading = false
            return@LaunchedEffect
        }
        loading = true
        val loadedContacts = runCatching {
            withContext(Dispatchers.IO) { ContactsRepository.loadContacts(appContext) }
        }.getOrNull()
        contacts.clear()
        if (loadedContacts != null) {
            contacts.addAll(loadedContacts)
        } else {
            showMessage("Could not read contacts.")
        }
        loading = false
    }

    BackHandler(enabled = screen != AppScreen.Home) {
        screen = when (val current = screen) {
            is AppScreen.Edit -> if (current.contactId != null) AppScreen.Detail(current.contactId) else AppScreen.Home
            else -> AppScreen.Home
        }
    }

    CompositionLocalProvider(LocalContactsPalette provides palette) {
        Box(Modifier.fillMaxSize()) {
            GlassWall(Modifier.fillMaxSize())
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHost) },
                bottomBar = {
                    if (screen == AppScreen.Home) {
                        GlassBottomNav(
                            items = listOf(
                                GlassNavItem(Icons.Rounded.People, "Contacts"),
                                GlassNavItem(Icons.Rounded.Star, "Favourites"),
                                GlassNavItem(Icons.Rounded.DeleteForever, "Graveyard"),
                            ),
                            selectedIndex = tab,
                            onSelect = { tab = it },
                        )
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (val current = screen) {
                        AppScreen.Home -> when (tab) {
                            0, 1 -> PeopleScreen(
                                contacts = contacts,
                                loading = loading,
                                hasPermission = hasRead,
                                favouritesOnly = tab == 1,
                                onRequestPermission = { requestPermissions() },
                                onOpenSettings = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.parse("package:${context.packageName}"),
                                            )
                                        )
                                    }
                                },
                                onOpenContact = { screen = AppScreen.Detail(it.id) },
                                onAddContact = { ensureWrite { screen = AppScreen.Edit(null) } },
                                onCopy = { copyText(it) },
                                onFeedback = { showMessage(it) },
                            )

                            else -> GraveyardScreen(
                                entries = graveyard,
                                onOpen = { screen = AppScreen.GraveDetail(it.entryId) },
                                onCopy = { copyText(it) },
                                onFeedback = { showMessage(it) },
                                onEmptyGraveyard = { emptyGraveyard() },
                            )
                        }

                        is AppScreen.Detail -> {
                            val contact = contacts.firstOrNull { it.id == current.contactId }
                            ContactDetailScreen(
                                contact = contact,
                                loading = loading,
                                onBack = { screen = AppScreen.Home },
                                onEdit = { screen = AppScreen.Edit(current.contactId) },
                                onToggleStar = { contact?.let { toggleStar(it) } },
                                onDelete = { contact?.let { deleteContact(it) } },
                                onCopy = { copyText(it) },
                                onFeedback = { showMessage(it) },
                            )
                        }

                        is AppScreen.Edit -> {
                            val contact = current.contactId?.let { id -> contacts.firstOrNull { it.id == id } }
                            ContactEditorScreen(
                                contact = contact,
                                onBack = {
                                    screen = if (current.contactId != null) {
                                        AppScreen.Detail(current.contactId)
                                    } else {
                                        AppScreen.Home
                                    }
                                },
                                onSave = { draft -> saveContact(current.contactId, draft) },
                            )
                        }

                        is AppScreen.GraveDetail -> {
                            val entry = graveyard.firstOrNull { it.entryId == current.entryId }
                            if (entry != null) {
                                GraveyardDetailScreen(
                                    entry = entry,
                                    onBack = { screen = AppScreen.Home },
                                    onRestore = { restoreEntry(entry.entryId) },
                                    onDeleteForever = { deleteForever(entry.entryId) },
                                    onCopy = { copyText(it) },
                                    onFeedback = { showMessage(it) },
                                )
                            } else {
                                LaunchedEffect(Unit) { screen = AppScreen.Home }
                            }
                        }
                    }
                }
            }
        }
    }
}

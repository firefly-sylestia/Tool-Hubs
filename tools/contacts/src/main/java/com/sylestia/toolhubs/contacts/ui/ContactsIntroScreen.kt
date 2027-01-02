package com.sylestia.toolhubs.contacts.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.runtime.Composable

@Composable
fun ContactsIntroScreen(onFinish: () -> Unit) {
    val palette = LocalContactsPalette.current
    IntroPager(
        pages = listOf(
            IntroPage(
                icon = Icons.Rounded.People,
                tint = palette.accent,
                title = "Your people, tidy",
                body = "Contacts reads the people on this phone and keeps them in one clean list with search and favourites.",
            ),
            IntroPage(
                icon = Icons.Rounded.Swipe,
                tint = palette.indigo,
                title = "Swipe to do more",
                body = "Swipe left on a contact to move it to the Graveyard. Swipe right to favourite it. Hold any number to copy it.",
            ),
            IntroPage(
                icon = Icons.Rounded.DeleteForever,
                tint = palette.purple,
                title = "A Graveyard, not a bin",
                body = "Deleted contacts wait in the Graveyard with every action. Call, message, share, restore or delete them for good.",
            ),
        ),
        finishLabel = "Open Contacts",
        onFinish = onFinish,
    )
}

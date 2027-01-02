package com.sylestia.toolhubs.fancy.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable

@Composable
fun FancyIntroScreen(onFinish: () -> Unit) {
    val palette = LocalFancyPalette.current
    val pages = listOf(
        IntroPage(
            icon = Icons.Rounded.ContentPaste,
            tint = palette.accent,
            title = "Every copy, kept",
            body = "Fancy remembers what you copy, so you can find it and paste it again whenever you need it.",
        ),
        IntroPage(
            icon = Icons.Rounded.Link,
            tint = palette.indigo,
            title = "Links stay one tap away",
            body = "Copied links are spotted automatically. Tap to open them, share them, or add them to a note.",
        ),
        IntroPage(
            icon = Icons.Rounded.Image,
            tint = palette.purple,
            title = "Pin photos and text",
            body = "Copy a photo and Fancy keeps it safe on your phone. Pin the clips you use most so they stay at the top.",
        ),
        IntroPage(
            icon = Icons.Rounded.Share,
            tint = palette.orange,
            title = "Share, note, capture",
            body = "Send a clip to any app, add it to your notes, or add the Fancy tile to Quick Settings to capture from anywhere.",
        ),
    )
    IntroPager(pages = pages, finishLabel = "Start using Fancy", onFinish = onFinish)
}

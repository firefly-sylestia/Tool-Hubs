package com.sylestia.toolhubs.fancy.data

import java.util.UUID

enum class ClipKind { TEXT, LINK, IMAGE }

data class ClipItem(
    val id: String = UUID.randomUUID().toString(),
    val kind: ClipKind = ClipKind.TEXT,
    val text: String = "",
    val link: String? = null,
    val imagePath: String? = null,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

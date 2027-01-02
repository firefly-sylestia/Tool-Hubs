package com.sylestia.toolhubs.fancy.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sylestia.toolhubs.fancy.data.ClipItem
import com.sylestia.toolhubs.fancy.data.ClipKind
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun relativeTime(millis: Long): String {
    val diff = (System.currentTimeMillis() - millis).coerceAtLeast(0)
    val minutes = diff / 60_000
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 60 * 24 -> "${minutes / 60}h ago"
        minutes < 60 * 24 * 2 -> "Yesterday"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))
    }
}

private fun ClipItem.typeTint(palette: FancyPalette): Color = when (kind) {
    ClipKind.LINK -> palette.accent
    ClipKind.IMAGE -> palette.purple
    ClipKind.TEXT -> palette.teal
}

private fun ClipItem.typeIcon(): ImageVector = when (kind) {
    ClipKind.LINK -> Icons.Rounded.Link
    ClipKind.IMAGE -> Icons.Rounded.Photo
    ClipKind.TEXT -> Icons.Rounded.Notes
}

private fun ClipItem.typeLabel(): String = when (kind) {
    ClipKind.LINK -> "Link"
    ClipKind.IMAGE -> "Photo"
    ClipKind.TEXT -> "Text"
}

@Composable
fun HistoryScreen(
    clips: List<ClipItem>,
    pinnedOnly: Boolean,
    onOpen: (ClipItem) -> Unit,
    onCopy: (ClipItem) -> Unit,
    onShare: (ClipItem) -> Unit,
    onNote: (ClipItem) -> Unit,
    onTogglePin: (ClipItem) -> Unit,
    onDelete: (ClipItem) -> Unit,
    onOpenLink: (String) -> Unit,
    onCaptureNow: () -> Unit,
) {
    val palette = LocalFancyPalette.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableIntStateOf(0) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedId) {
        if (copiedId != null) {
            delay(1300)
            copiedId = null
        }
    }

    val trimmedQuery = query.trim()
    val pinnedTotal = clips.count { it.pinned }
    val filtered = clips.filter { clip ->
        (!pinnedOnly || clip.pinned) &&
            when (filter) {
                1 -> clip.kind == ClipKind.LINK
                2 -> clip.kind == ClipKind.IMAGE
                else -> true
            } &&
            (trimmedQuery.isEmpty() || clip.text.contains(trimmedQuery, ignoreCase = true) ||
                (clip.link?.contains(trimmedQuery, ignoreCase = true) == true))
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp)) {
            ScreenTitle(
                title = if (pinnedOnly) "Pinned" else "Fancy",
                subtitle = when {
                    pinnedOnly -> if (pinnedTotal == 0) "Clips you pin stay within reach" else "$pinnedTotal pinned clip${if (pinnedTotal == 1) "" else "s"} kept within reach"
                    clips.isEmpty() -> "Copy something and it lands here"
                    else -> "${clips.size} clip${if (clips.size == 1) "" else "s"} saved on this phone"
                },
                trailing = {
                    CircleButton(onClick = onCaptureNow, fill = palette.accent, size = 44.dp) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = "Save clipboard now", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                },
            )
            Spacer(Modifier.height(12.dp))
            AppField(
                value = query,
                onValueChange = { query = it },
                placeholder = if (pinnedOnly) "Search pinned clips" else "Search clips and links",
                leading = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.inkSoft, modifier = Modifier.size(20.dp))
                },
                trailing = {
                    if (query.isNotEmpty()) {
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { query = "" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.inkSoft, modifier = Modifier.size(18.dp))
                        }
                    }
                },
            )
            if (!pinnedOnly) {
                Spacer(Modifier.height(10.dp))
                Segmented(
                    options = listOf("All", "Links", "Photos"),
                    selectedIndex = filter,
                    onSelect = { filter = it },
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                EmptyState(
                    pinnedOnly = pinnedOnly,
                    hasQuery = trimmedQuery.isNotEmpty(),
                    query = trimmedQuery,
                    hasPinned = pinnedTotal > 0,
                    onCaptureNow = onCaptureNow,
                )
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = filtered, key = { it.id }) { item ->
                    SwipeActionRow(
                        modifier = Modifier.fillMaxWidth(),
                        onSwipeLeft = SwipeAction(
                            icon = Icons.Rounded.DeleteForever,
                            label = "Delete",
                            color = palette.destructive,
                            onTrigger = { onDelete(item) },
                        ),
                        onSwipeRight = SwipeAction(
                            icon = if (item.pinned) Icons.Rounded.Pin else Icons.Rounded.PushPin,
                            label = if (item.pinned) "Unpin" else "Pin",
                            color = palette.accent,
                            onTrigger = { onTogglePin(item) },
                        ),
                    ) {
                        ClipCard(
                            item = item,
                            copied = copiedId == item.id,
                            onOpen = { onOpen(item) },
                            onCopy = {
                                copiedId = item.id
                                onCopy(item)
                            },
                            onShare = { onShare(item) },
                            onNote = { onNote(item) },
                            onTogglePin = { onTogglePin(item) },
                            onOpenLink = onOpenLink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    pinnedOnly: Boolean,
    hasQuery: Boolean,
    query: String,
    hasPinned: Boolean,
    onCaptureNow: () -> Unit,
) {
    val palette = LocalFancyPalette.current
    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                when {
                    hasQuery -> Icons.Rounded.Search
                    pinnedOnly -> Icons.Rounded.PushPin
                    else -> Icons.Rounded.ContentPaste
                },
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            when {
                hasQuery -> "No matching clips"
                pinnedOnly && hasPinned -> "No pinned clips match this filter"
                pinnedOnly -> "No pinned clips yet"
                else -> "Nothing here yet"
            },
            color = palette.ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            when {
                hasQuery -> "Nothing matches \"$query\". Try another word or clear the search."
                pinnedOnly && hasPinned -> "Try the All filter or clear your search to see your pinned clips."
                pinnedOnly -> "Swipe any clip to the right or tap Pin on a clip to keep it in this tab."
                else -> "Copy text, links or photos like you normally do. Fancy saves the clipboard when you open it, when you tap the Quick Settings tile, or when you share into Fancy."
            },
            color = palette.inkSoft,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
        if (!pinnedOnly) {
            Spacer(Modifier.height(16.dp))
            CapsuleButton(onClick = onCaptureNow, tint = palette.accent, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(19.dp))
                Text("Save clipboard now", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.inkSoft, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Tip: add the Fancy tile in Quick Settings to catch a copy without leaving the app you are in.",
                    color = palette.inkSoft,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ClipCard(
    item: ClipItem,
    copied: Boolean,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onNote: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val palette = LocalFancyPalette.current
    val tint = item.typeTint(palette)
    SoftCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(item.typeIcon(), contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(9.dp))
            Text(
                item.typeLabel().uppercase(),
                color = tint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            if (item.pinned) {
                Spacer(Modifier.width(7.dp))
                StatusPill("Pinned", palette.accent)
            }
            Spacer(Modifier.weight(1f))
            Text(
                relativeTime(item.createdAt),
                color = palette.inkFaint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(10.dp))
        when (item.kind) {
            ClipKind.IMAGE -> {
                val bitmap = remember(item.imagePath) {
                    item.imagePath?.let { path -> runCatching { BitmapFactory.decodeFile(path) }.getOrNull() }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Clipboard photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.fill),
                    )
                } else {
                    Box(
                        Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(14.dp)).background(palette.fill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Photo, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(28.dp))
                    }
                }
                val caption = item.text.takeIf { it.isNotBlank() }
                if (caption != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        caption,
                        color = palette.ink,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            ClipKind.LINK -> {
                val body = item.text.takeIf { it.isNotBlank() && it != item.link }
                if (body != null) {
                    Text(
                        body,
                        color = palette.ink,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                item.link?.let { link ->
                    LinkChip(link = link, onClick = { onOpenLink(link) })
                }
            }

            ClipKind.TEXT -> Text(
                item.text,
                color = palette.ink,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ClipFooterAction(
                icon = Icons.Rounded.ContentCopy,
                selectedIcon = Icons.Rounded.Check,
                selected = copied,
                label = if (copied) "Copied" else "Copy",
                tint = if (copied) palette.success else palette.accent,
                onClick = onCopy,
                modifier = Modifier.weight(1f),
            )
            ClipFooterAction(
                icon = Icons.Rounded.Share,
                label = "Share",
                tint = palette.indigo,
                onClick = onShare,
                modifier = Modifier.weight(1f),
            )
            ClipFooterAction(
                icon = Icons.Rounded.Notes,
                label = "Note",
                tint = palette.orange,
                onClick = onNote,
                modifier = Modifier.weight(1f),
            )
            ClipFooterAction(
                icon = Icons.Rounded.Pin,
                selectedIcon = Icons.Rounded.PushPin,
                selected = item.pinned,
                label = if (item.pinned) "Unpin" else "Pin",
                tint = if (item.pinned) palette.accent else palette.inkSoft,
                onClick = onTogglePin,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ClipFooterAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: ImageVector? = null,
    selected: Boolean = false,
) {
    val palette = LocalFancyPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.92f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "clip_action_press",
    )
    Column(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(palette.fill.copy(alpha = 0.75f))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (selectedIcon != null) {
            MorphIcon(icon, selectedIcon, selected, contentDescription = label, tint = tint, size = 17.dp)
        } else {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LinkChip(link: String, onClick: () -> Unit) {
    val palette = LocalFancyPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.accent.copy(alpha = 0.11f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Link, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            link,
            color = palette.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Rounded.OpenInNew, contentDescription = "Open link", tint = palette.accent, modifier = Modifier.size(15.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipDetailSheet(
    item: ClipItem,
    copied: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onNote: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onOpenLink: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalFancyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tint = item.typeTint(palette)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheet,
        contentColor = palette.ink,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.inkFaint.copy(alpha = 0.5f))
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(item.typeIcon(), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.typeLabel(), color = palette.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("Saved ${relativeTime(item.createdAt)}", color = palette.inkSoft, fontSize = 12.sp, maxLines = 1)
                }
                if (item.pinned) {
                    StatusPill("Pinned", palette.accent)
                    Spacer(Modifier.width(8.dp))
                }
                CircleButton(onClick = onDismiss, size = 36.dp) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                when (item.kind) {
                    ClipKind.IMAGE -> {
                        val bitmap = remember(item.imagePath) {
                            item.imagePath?.let { path -> runCatching { BitmapFactory.decodeFile(path) }.getOrNull() }
                        }
                        if (bitmap != null) {
                            val ratio = (bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1).toFloat()).coerceIn(0.65f, 1.8f)
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Clipboard photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ratio)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.fill),
                            )
                        } else {
                            Box(
                                Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(18.dp)).background(palette.fill),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Photo, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(30.dp))
                            }
                        }
                        val caption = item.text.takeIf { it.isNotBlank() }
                        if (caption != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(caption, color = palette.ink, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }

                    ClipKind.LINK -> {
                        val body = item.text.takeIf { it.isNotBlank() && it != item.link }
                        if (body != null) {
                            Text(body, color = palette.ink, fontSize = 15.sp, lineHeight = 22.sp)
                            Spacer(Modifier.height(10.dp))
                        }
                        item.link?.let { link ->
                            LinkChip(link = link, onClick = { onOpenLink(link) })
                        }
                    }

                    ClipKind.TEXT -> Text(item.text, color = palette.ink, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                DetailAction(
                    icon = Icons.Rounded.ContentCopy,
                    selectedIcon = Icons.Rounded.Check,
                    selected = copied,
                    label = if (copied) "Copied" else "Copy",
                    tint = if (copied) palette.success else palette.accent,
                    onClick = onCopy,
                    modifier = Modifier.weight(1f),
                )
                DetailAction(
                    icon = Icons.Rounded.Share,
                    label = "Share",
                    tint = palette.indigo,
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                )
                DetailAction(
                    icon = Icons.Rounded.Notes,
                    label = "Note",
                    tint = palette.orange,
                    onClick = onNote,
                    modifier = Modifier.weight(1f),
                )
                DetailAction(
                    icon = Icons.Rounded.Pin,
                    selectedIcon = Icons.Rounded.PushPin,
                    selected = item.pinned,
                    label = if (item.pinned) "Unpin" else "Pin",
                    tint = if (item.pinned) palette.accent else palette.inkSoft,
                    onClick = onTogglePin,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            CapsuleButton(onClick = onDelete, tint = palette.destructive, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(19.dp))
                Text("Delete clip", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DetailAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: ImageVector? = null,
    selected: Boolean = false,
) {
    val palette = LocalFancyPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "detail_action_press",
    )
    Column(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(palette.fill)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (selectedIcon != null) {
            MorphIcon(icon, selectedIcon, selected, contentDescription = label, tint = tint, size = 20.dp)
        } else {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

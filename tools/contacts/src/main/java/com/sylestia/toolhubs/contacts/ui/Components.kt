package com.sylestia.toolhubs.contacts.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Solid grouped canvas. No gradients, no texture. */
@Composable
fun AppBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val palette = LocalContactsPalette.current
    Box(modifier.fillMaxSize().background(palette.background), content = content)
}

/** Elevated solid card: its edge comes from the fill contrast and the soft shadow. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevation: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.985f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "card_press",
    )
    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onClickLabel = onClickLabel,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onClick = onClick ?: {},
        )
    } else {
        Modifier
    }
    Column(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .clip(shape)
            .background(palette.surface)
            .then(clickModifier)
            .padding(contentPadding),
        content = content,
    )
}

/** Elevated solid list row. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SoftRow(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    elevation: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.985f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 620f),
        label = "row_press",
    )
    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onClickLabel = onClickLabel,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onClick = onClick ?: {},
        )
    } else {
        Modifier
    }
    Row(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .clip(shape)
            .background(palette.surface)
            .then(clickModifier)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Solid capsule button: filled accent for primary actions, soft fill for secondary ones. */
@Composable
fun CapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "pill_press",
    )
    val shape = RoundedCornerShape(50)
    val fill = if (tint != null && enabled) tint else palette.fill
    val foreground = when {
        !enabled -> palette.inkFaint
        tint != null -> Color.White
        else -> palette.ink
    }
    CompositionLocalProvider(LocalContentColor provides foreground) {
        Row(
            modifier
                .graphicsLayer {
                    alpha = if (enabled) 1f else 0.5f
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    if (tint != null && enabled) 10.dp else 3.dp,
                    shape,
                    clip = false,
                    ambientColor = if (tint != null && enabled) tint.copy(alpha = 0.35f) else palette.shadow,
                    spotColor = palette.shadow,
                )
                .clip(shape)
                .background(fill)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
                .height(height)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** Round icon button. [fill] set makes it a solid tinted button; otherwise it is a soft surface button. */
@Composable
fun CircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    fill: Color? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.92f else 1f,
        spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "circle_press",
    )
    val background = if (fill != null && enabled) fill else palette.fill
    val foreground = when {
        !enabled -> palette.inkFaint
        fill != null -> Color.White
        else -> palette.ink
    }
    CompositionLocalProvider(LocalContentColor provides foreground) {
        Box(
            modifier
                .graphicsLayer {
                    alpha = if (enabled) 1f else 0.5f
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    if (fill != null && enabled) 9.dp else 3.dp,
                    CircleShape,
                    clip = false,
                    ambientColor = if (fill != null && enabled) fill.copy(alpha = 0.35f) else palette.shadow,
                    spotColor = palette.shadow,
                )
                .size(size)
                .clip(CircleShape)
                .background(background)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** iOS-style segmented control. */
@Composable
fun Segmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContactsPalette.current
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.fill)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(if (selected) palette.surface else Color.Transparent, tween(200), label = "seg_bg")
            val fg by animateColorAsState(if (selected) palette.ink else palette.inkSoft, tween(200), label = "seg_fg")
            Box(
                Modifier
                    .weight(1f)
                    .height(34.dp)
                    .then(
                        if (selected) {
                            Modifier.shadow(2.dp, RoundedCornerShape(9.dp), clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
                        } else {
                            Modifier
                        }
                    )
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = fg, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

/** Icon that morphs between two states with a spring pop. */
@Composable
fun MorphIcon(
    unselected: ImageVector,
    selected: ImageVector,
    selectedState: Boolean,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    AnimatedContent(
        targetState = selectedState,
        modifier = modifier.size(size),
        transitionSpec = {
            (
                fadeIn(tween(160)) +
                    scaleIn(initialScale = 0.55f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f))
                ) togetherWith (
                fadeOut(tween(110)) +
                    scaleOut(targetScale = 0.55f, animationSpec = tween(110))
                )
        },
        label = "morph_icon",
    ) { chosen ->
        Icon(
            imageVector = if (chosen) selected else unselected,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

data class SwipeAction(
    val icon: ImageVector,
    val label: String,
    val color: Color,
    val onTrigger: () -> Unit,
)

/**
 * Row wrapper with swipe actions. Swiping left reveals the trailing action, swiping right reveals the
 * leading one. A haptic tick fires when the action arms, and the row springs back if it is not taken.
 */
@Composable
fun SwipeActionRow(
    modifier: Modifier = Modifier,
    onSwipeLeft: SwipeAction? = null,
    onSwipeRight: SwipeAction? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    content: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val threshold = with(density) { 88.dp.toPx() }
    var offset by remember { mutableFloatStateOf(0f) }
    var armed by remember { mutableStateOf(false) }
    val progress = (abs(offset) / threshold).coerceIn(0f, 1f)
    Box(modifier) {
        if (offset < 0f && onSwipeLeft != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(onSwipeLeft.color)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                SwipeIndicator(onSwipeLeft, progress)
            }
        }
        if (offset > 0f && onSwipeRight != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(onSwipeRight.color)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                SwipeIndicator(onSwipeRight, progress)
            }
        }
        Box(
            Modifier
                .graphicsLayer { translationX = offset }
                .pointerInput(onSwipeLeft, onSwipeRight) {
                    detectHorizontalDragGestures(
                        onDragStart = { armed = false },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val maxDrag = size.width * 0.55f
                            val proposed = (offset + dragAmount).coerceIn(-maxDrag, maxDrag)
                            offset = when {
                                proposed < 0f && onSwipeLeft == null -> 0f
                                proposed > 0f && onSwipeRight == null -> 0f
                                else -> proposed
                            }
                            val nowArmed = (offset <= -threshold && onSwipeLeft != null) ||
                                (offset >= threshold && onSwipeRight != null)
                            if (nowArmed && !armed) {
                                armed = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else if (!nowArmed) {
                                armed = false
                            }
                        },
                        onDragEnd = {
                            val settled = offset
                            val triggerLeft = settled <= -threshold && onSwipeLeft != null
                            val triggerRight = settled >= threshold && onSwipeRight != null
                            armed = false
                            scope.launch {
                                val anim = Animatable(settled)
                                anim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f)) { offset = value }
                            }
                            if (triggerLeft) onSwipeLeft?.onTrigger?.invoke()
                            if (triggerRight) onSwipeRight?.onTrigger?.invoke()
                        },
                        onDragCancel = {
                            armed = false
                            scope.launch {
                                val anim = Animatable(offset)
                                anim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f)) { offset = value }
                            }
                        },
                    )
                },
        ) {
            content()
        }
    }
}

@Composable
private fun SwipeIndicator(action: SwipeAction, progress: Float) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            alpha = progress
            val s = 0.8f + 0.2f * progress
            scaleX = s
            scaleY = s
        },
    ) {
        Icon(action.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(action.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

data class TabItem(val icon: ImageVector, val selectedIcon: ImageVector, val label: String)

/** Bottom tab bar with a moving soft highlight and icons that morph between outline and filled. */
@Composable
fun TabBar(items: List<TabItem>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val palette = LocalContactsPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, RectangleShape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .background(palette.surface)
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val tint by animateColorAsState(if (selected) palette.accent else palette.inkSoft, tween(200), label = "tab_tint")
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(index) }
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .width(50.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.accent.copy(alpha = 0.13f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    MorphIcon(item.icon, item.selectedIcon, selected, item.label, tint, size = 22.dp)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    item.label,
                    color = tint,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Large iOS-style page heading. */
@Composable
fun ScreenTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalContactsPalette.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = palette.ink,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = palette.inkSoft,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = trailing,
        )
    }
}

/** Solid-colour initials avatar. */
@Composable
fun Avatar(name: String, size: Dp = 46.dp, graveyard: Boolean = false) {
    val palette = LocalContactsPalette.current
    val initials = remember(name) { initialsOf(name) }
    val color = remember(name, graveyard, palette.dark) {
        if (graveyard) {
            palette.inkFaint
        } else {
            val colors = listOf(
                palette.accent,
                palette.indigo,
                palette.purple,
                palette.pink,
                palette.orange,
                palette.green,
                palette.teal,
                palette.destructive,
            )
            colors[(name.hashCode() and Int.MAX_VALUE) % colors.size]
        }
    }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = (size.value * 0.36f).sp)
    }
}

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    return parts.take(2).map { it.first().uppercaseChar() }.joinToString("")
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = LocalContactsPalette.current
    Text(
        text.uppercase(),
        modifier = modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp),
        color = palette.inkSoft,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
    )
}

/** Filled text field with no outline; the soft fill gives it its edge. */
@Composable
fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalContactsPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        label = if (label != null) {
            { Text(label, fontSize = 13.sp) }
        } else null,
        placeholder = if (placeholder != null) {
            { Text(placeholder, fontSize = 15.sp) }
        } else null,
        leadingIcon = leading,
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.ink,
            unfocusedTextColor = palette.ink,
            focusedContainerColor = palette.fill,
            unfocusedContainerColor = palette.fill,
            cursorColor = palette.accent,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            errorBorderColor = Color.Transparent,
            focusedLabelColor = palette.accent,
            unfocusedLabelColor = palette.inkSoft,
            focusedPlaceholderColor = palette.inkFaint,
            unfocusedPlaceholderColor = palette.inkFaint,
            focusedLeadingIconColor = palette.accent,
            unfocusedLeadingIconColor = palette.inkSoft,
            focusedTrailingIconColor = palette.inkSoft,
            unfocusedTrailingIconColor = palette.inkSoft,
        ),
    )
}

/** Copy button that morphs from the copy glyph to a check mark once used. */
@Composable
fun CopyIconButton(copied: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalContactsPalette.current
    Box(
        modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (copied) palette.accent.copy(alpha = 0.14f) else palette.fill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MorphIcon(
            Icons.Rounded.ContentCopy,
            Icons.Rounded.Check,
            copied,
            "Copy",
            if (copied) palette.accent else palette.inkSoft,
            size = 17.dp,
        )
    }
}

/** Tap for the main action, hold to copy, with an optional trailing control. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InfoRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickLabel: String,
    onLongClickLabel: String,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = onClickLabel,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = palette.inkSoft, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(
                value,
                color = palette.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}

@Composable
fun RowDivider(modifier: Modifier = Modifier, start: Dp = 0.dp) {
    val palette = LocalContactsPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = start)
            .height(0.7.dp)
            .background(palette.hairline)
    )
}

data class SheetAction(
    val icon: ImageVector,
    val label: String,
    val tint: Color? = null,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionSheet(title: String, actions: List<SheetAction>, onDismiss: () -> Unit) {
    val palette = LocalContactsPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                title,
                color = palette.ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 10.dp),
            )
            actions.forEach { action ->
                val accent = action.tint ?: palette.accent
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            action.onClick()
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(action.icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Text(
                        action.label,
                        color = if (accent == palette.destructive) palette.destructive else palette.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.sheet,
        titleContentColor = palette.ink,
        textContentColor = palette.inkSoft,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 19.sp) },
        text = { Text(message, fontSize = 14.sp, lineHeight = 20.sp) },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm()
                    onDismiss()
                }
            ) {
                Text(
                    confirmLabel,
                    color = if (destructive) palette.destructive else palette.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.inkSoft, fontWeight = FontWeight.Medium)
            }
        },
    )
}

@Composable
fun QuickAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.92f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "quick_press",
    )
    Column(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = if (enabled) 0.14f else 0.07f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (enabled) tint else palette.inkFaint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            label,
            color = if (enabled) palette.ink else palette.inkFaint,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Settings row with a coloured icon tile and a trailing chevron or control. */
@Composable
fun SettingsRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String? = null,
    titleColor: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalContactsPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 4.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = titleColor ?: palette.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) {
                Text(subtitle, color = palette.inkSoft, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (onClick != null) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text.uppercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, maxLines = 1)
    }
}

/** Permission row with live status, an Allow button and a link to the app's system settings. */
@Composable
fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    onAllow: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (granted) palette.success else palette.warning,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            StatusPill(if (granted) "Allowed" else "Needed", if (granted) palette.success else palette.warning)
        }
        Spacer(Modifier.height(4.dp))
        Text(description, color = palette.inkSoft, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(start = 30.dp))
        if (!granted) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.padding(start = 30.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CapsuleButton(
                    onClick = onAllow,
                    tint = palette.accent,
                    height = 36.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Text("Allow", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                CapsuleButton(
                    onClick = onOpenSettings,
                    height = 36.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Text("App settings", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

data class IntroPage(val icon: ImageVector, val tint: Color, val title: String, val body: String)

/** Swipeable onboarding pager with animated dots and solid capsule buttons. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IntroPager(
    pages: List<IntroPage>,
    finishLabel: String,
    onFinish: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val current = pagerState.currentPage
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Text(
                "Skip",
                color = palette.inkSoft,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onFinish)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { pageIndex ->
            val page = pages[pageIndex]
            Column(
                Modifier.fillMaxSize().padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier
                        .size(112.dp)
                        .shadow(10.dp, CircleShape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
                        .clip(CircleShape)
                        .background(palette.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(84.dp).clip(CircleShape).background(page.tint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(page.icon, contentDescription = null, tint = page.tint, modifier = Modifier.size(42.dp))
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    page.title,
                    color = palette.ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.4).sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    page.body,
                    color = palette.inkSoft,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            pages.indices.forEach { index ->
                val selected = index == current
                val width by animateDpAsState(if (selected) 24.dp else 8.dp, spring(dampingRatio = 0.7f, stiffness = 500f), label = "dot_width")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .width(width)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.accent else palette.inkFaint.copy(alpha = 0.45f))
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (current > 0) {
                CapsuleButton(
                    onClick = { scope.launch { pagerState.animateScrollToPage(current - 1) } },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Back", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            CapsuleButton(
                onClick = {
                    if (current < pages.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(current + 1) }
                    } else {
                        onFinish()
                    }
                },
                tint = palette.accent,
                modifier = Modifier.weight(1f),
            ) {
                Text(if (current == pages.lastIndex) finishLabel else "Next", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

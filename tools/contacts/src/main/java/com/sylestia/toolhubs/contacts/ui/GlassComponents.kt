package com.sylestia.toolhubs.contacts.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ------------------------------------------------------------------------------------------------
 * Liquid glass, after Artefact's Clear theme.
 *
 * Artefact's glass bends the screen behind it with Kyant's backdrop library; this project does not
 * ship that library, so the same look is built from the shared Compose primitives: a translucent
 * vertical wash, a bright top rim, a hairline edge, soft candy shadows and springy press scaling.
 * ---------------------------------------------------------------------------------------------- */

/** The aurora wall every screen stands on. */
@Composable
fun GlassWall(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val palette = LocalContactsPalette.current
    Box(modifier.background(palette.wallBottom)) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(palette.wallTop, palette.wallMid, palette.wallBottom)))
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(listOf(palette.bloomA, Color.Transparent)),
                radius = w * 0.82f,
                center = Offset(w * 0.12f, h * 0.08f),
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(palette.bloomB, Color.Transparent)),
                radius = w * 0.72f,
                center = Offset(w * 0.94f, h * 0.34f),
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(palette.bloomC, Color.Transparent)),
                radius = w * 0.76f,
                center = Offset(w * 0.2f, h * 0.94f),
            )
        }
        content()
    }
}

/** A frosted panel: the building block for cards and grouped lists. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.985f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "glass_card_press",
    )
    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onLongClick = onLongClick,
            onClick = onClick ?: {},
        )
    } else {
        Modifier
    }
    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (palette.dark) 14.dp else 10.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.glassTop, palette.glass)))
            .border(1.dp, Brush.verticalGradient(listOf(palette.rim, palette.rim.copy(alpha = 0.16f))), shape)
            .then(clickModifier)
    ) {
        if (accent != null) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(0f, 0f),
                )
            }
        }
        Column(Modifier.padding(contentPadding), content = content)
    }
}

/** A single frosted row, used for contacts, phone numbers and Graveyard entries. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassRow(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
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
        if (pressed) 0.982f else 1f,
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
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (palette.dark) 10.dp else 6.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.glassTop, palette.glass)))
            .border(1.dp, Brush.verticalGradient(listOf(palette.rim, palette.rim.copy(alpha = 0.16f))), shape)
            .then(clickModifier)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Capsule button. [tint] makes the vivid Candy pill; no tint leaves it as natural glass. */
@Composable
fun GlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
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
    val fill = if (tint != null && enabled) {
        Brush.verticalGradient(listOf(lerp(tint, Color.White, 0.22f), tint, lerp(tint, Color.Black, 0.14f)))
    } else {
        Brush.verticalGradient(listOf(palette.glassTop, palette.glass))
    }
    val foreground = when {
        !enabled -> palette.inkFaint
        tint != null -> Color.White
        else -> palette.ink
    }
    val edge = if (tint != null) Color.White.copy(alpha = 0.38f) else palette.rim.copy(alpha = 0.72f)
    val shadowTint = if (tint != null) tint.copy(alpha = 0.45f) else palette.shadow
    CompositionLocalProvider(LocalContentColor provides foreground) {
        Row(
            modifier
                .graphicsLayer {
                    alpha = if (enabled) 1f else 0.6f
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(if (tint != null) 12.dp else 6.dp, shape, clip = false, ambientColor = shadowTint, spotColor = palette.shadow)
                .clip(shape)
                .background(fill)
                .border(1.dp, edge, shape)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
                .height(height)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** Round glass button for icon actions. */
@Composable
fun GlassCircle(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    tint: Color? = null,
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
    val fill = if (tint != null && enabled) {
        Brush.verticalGradient(listOf(lerp(tint, Color.White, 0.22f), tint, lerp(tint, Color.Black, 0.14f)))
    } else {
        Brush.verticalGradient(listOf(palette.glassTop, palette.glass))
    }
    val foreground = when {
        !enabled -> palette.inkFaint
        tint != null -> Color.White
        else -> palette.ink
    }
    CompositionLocalProvider(LocalContentColor provides foreground) {
        Box(
            modifier
                .graphicsLayer {
                    alpha = if (enabled) 1f else 0.55f
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(if (tint != null) 10.dp else 5.dp, CircleShape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
                .size(size)
                .clip(CircleShape)
                .background(fill)
                .border(
                    1.dp,
                    if (tint != null) Color.White.copy(alpha = 0.38f) else palette.rim.copy(alpha = 0.72f),
                    CircleShape,
                )
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** Small capsule chip for filters and labels. */
@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val palette = LocalContactsPalette.current
    GlassPill(
        onClick = onClick,
        modifier = modifier,
        tint = if (selected) palette.sky else null,
        height = 40.dp,
        contentPadding = PaddingValues(horizontal = 15.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Quick action tile on the contact and Graveyard detail screens. */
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
        if (pressed) 0.94f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "quick_press",
    )
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .graphicsLayer {
                alpha = if (enabled) 1f else 0.45f
                scaleX = scale
                scaleY = scale
            }
            .shadow(if (palette.dark) 10.dp else 6.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.glassTop, palette.glass)))
            .border(1.dp, palette.rim.copy(alpha = 0.55f), shape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(tint.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(7.dp))
        Text(
            label,
            color = palette.ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Bottom navigation bar with an expanding selected tab. */
data class GlassNavItem(val icon: ImageVector, val label: String)

@Composable
fun GlassBottomNav(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalContactsPalette.current
    val shape = RoundedCornerShape(34.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(18.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(palette.glassTop, palette.glassStrong)))
                .border(1.dp, palette.rim.copy(alpha = 0.6f), shape)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val background by animateColorAsState(
                    if (selected) palette.sky.copy(alpha = 0.20f) else Color.Transparent,
                    tween(220),
                    label = "nav_bg",
                )
                val foreground by animateColorAsState(
                    if (selected) palette.sky else palette.inkSoft,
                    tween(220),
                    label = "nav_fg",
                )
                Row(
                    Modifier
                        .weight(if (selected) 1.4f else 0.85f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .background(background)
                        .clickable { onSelect(index) }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(item.icon, contentDescription = item.label, tint = foreground, modifier = Modifier.size(22.dp))
                    if (selected) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            item.label,
                            color = foreground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** Large One UI-style page heading with optional trailing glass buttons. */
@Composable
fun ScreenHeader(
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
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp,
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

/** Round initials avatar, pastel in life and ash-coloured in the Graveyard. */
@Composable
fun ContactAvatar(name: String, size: Dp = 46.dp, graveyard: Boolean = false) {
    val palette = LocalContactsPalette.current
    val initials = remember(name) { initialsOf(name) }
    val colors: Pair<Color, Color> = remember(name, graveyard, palette.dark) {
        if (graveyard) {
            palette.inkSoft.copy(alpha = 0.55f) to palette.inkFaint.copy(alpha = 0.65f)
        } else {
            val pairs = listOf(
                palette.sky to palette.grape,
                palette.mint to palette.sky,
                palette.pink to palette.tangerine,
                palette.lime to palette.mint,
                palette.grape to palette.pink,
                palette.tangerine to palette.lemon,
            )
            pairs[(name.hashCode() and Int.MAX_VALUE) % pairs.size]
        }
    }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.first, colors.second)))
            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp,
        )
    }
}

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    return parts.take(2).map { it.first().uppercaseChar() }.joinToString("")
}

/** Text field on glass, used for search and the editor. */
@Composable
fun GlassField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalContactsPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        shape = RoundedCornerShape(20.dp),
        label = if (label != null) {
            { Text(label, fontSize = 13.sp) }
        } else null,
        placeholder = if (placeholder != null) {
            { Text(placeholder, fontSize = 14.sp) }
        } else null,
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.ink,
            unfocusedTextColor = palette.ink,
            focusedContainerColor = palette.glass,
            unfocusedContainerColor = palette.glass,
            cursorColor = palette.sky,
            focusedBorderColor = palette.sky,
            unfocusedBorderColor = palette.rim.copy(alpha = 0.65f),
            focusedLabelColor = palette.sky,
            unfocusedLabelColor = palette.inkSoft,
            focusedPlaceholderColor = palette.inkFaint,
            unfocusedPlaceholderColor = palette.inkFaint,
            focusedLeadingIconColor = palette.inkSoft,
            unfocusedLeadingIconColor = palette.inkSoft,
            focusedTrailingIconColor = palette.inkSoft,
            unfocusedTrailingIconColor = palette.inkSoft,
        ),
    )
}

/** Uppercase section label above grouped glass cards. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = LocalContactsPalette.current
    Text(
        text.uppercase(),
        modifier = modifier.padding(start = 8.dp, top = 6.dp, bottom = 2.dp),
        color = palette.inkSoft,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
    )
}

/** A phone, email or company line: tap for the main action, hold to copy. */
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
    trailingIcon: ImageVector? = null,
) {
    val palette = LocalContactsPalette.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = onClickLabel,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = palette.inkSoft, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(
                value,
                color = palette.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingIcon != null) {
            Icon(trailingIcon, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun RowDivider(modifier: Modifier = Modifier) {
    val palette = LocalContactsPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = 58.dp, end = 10.dp)
            .height(1.dp)
            .background(palette.rim.copy(alpha = 0.35f))
    )
}

/** One line in a bottom action sheet. */
data class SheetAction(
    val icon: ImageVector,
    val label: String,
    val tint: Color? = null,
    val onClick: () -> Unit,
)

/** Glass bottom sheet that unfolds from the bottom edge, after Artefact's menu vocabulary. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassActionSheet(
    title: String,
    actions: List<SheetAction>,
    onDismiss: () -> Unit,
) {
    val palette = LocalContactsPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheet,
        contentColor = palette.ink,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.rim)
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp)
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
                val accent = action.tint ?: palette.sky
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            action.onClick()
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(action.icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        action.label,
                        color = if (accent == palette.tomato) palette.tomato else palette.ink,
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

/** Glass-styled Material confirmation dialog for moves to and from the Graveyard. */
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
        shape = RoundedCornerShape(28.dp),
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
                    color = if (destructive) palette.tomato else palette.sky,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.inkSoft, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

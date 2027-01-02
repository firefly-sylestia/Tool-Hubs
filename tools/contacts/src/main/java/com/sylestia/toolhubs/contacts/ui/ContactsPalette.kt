package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Contacts' clean iOS-style colour system.
 *
 * Surfaces use solid fills and soft elevation shadows only: no gradients, no strokes, no coloured
 * borders. Contrast between the grouped background, the card surface and the soft shadow gives every
 * row and button its edge.
 */
@Immutable
data class ContactsPalette(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val fill: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val accent: Color,
    val destructive: Color,
    val success: Color,
    val warning: Color,
    val yellow: Color,
    val purple: Color,
    val pink: Color,
    val teal: Color,
    val indigo: Color,
    val orange: Color,
    val green: Color,
    val hairline: Color,
    val shadow: Color,
    val sheet: Color,
)

val LightContactsPalette = ContactsPalette(
    dark = false,
    background = Color(0xFFF2F2F7),
    surface = Color(0xFFFFFFFF),
    fill = Color(0xFFE9E9EF),
    ink = Color(0xFF1C1C1E),
    inkSoft = Color(0xFF6E6E73),
    inkFaint = Color(0xFFAEAEB2),
    accent = Color(0xFF007AFF),
    destructive = Color(0xFFFF3B30),
    success = Color(0xFF34C759),
    warning = Color(0xFFFF9500),
    yellow = Color(0xFFFFB300),
    purple = Color(0xFFAF52DE),
    pink = Color(0xFFFF2D55),
    teal = Color(0xFF30B0C7),
    indigo = Color(0xFF5856D6),
    orange = Color(0xFFFF9500),
    green = Color(0xFF34C759),
    hairline = Color(0xFF3C3C43).copy(alpha = 0.12f),
    shadow = Color.Black.copy(alpha = 0.12f),
    sheet = Color(0xFFFFFFFF),
)

val DarkContactsPalette = ContactsPalette(
    dark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    fill = Color(0xFF2C2C2E),
    ink = Color(0xFFFFFFFF),
    inkSoft = Color(0xFFA1A1A6),
    inkFaint = Color(0xFF636366),
    accent = Color(0xFF0A84FF),
    destructive = Color(0xFFFF453A),
    success = Color(0xFF30D158),
    warning = Color(0xFFFF9F0A),
    yellow = Color(0xFFFFD60A),
    purple = Color(0xFFBF5AF2),
    pink = Color(0xFFFF375F),
    teal = Color(0xFF64D2FF),
    indigo = Color(0xFF5E5CE6),
    orange = Color(0xFFFF9F0A),
    green = Color(0xFF30D158),
    hairline = Color.White.copy(alpha = 0.10f),
    shadow = Color.Black.copy(alpha = 0.55f),
    sheet = Color(0xFF1C1C1E),
)

val LocalContactsPalette = staticCompositionLocalOf { LightContactsPalette }

@Composable
fun rememberContactsPalette(): ContactsPalette =
    if (isSystemInDarkTheme()) DarkContactsPalette else LightContactsPalette

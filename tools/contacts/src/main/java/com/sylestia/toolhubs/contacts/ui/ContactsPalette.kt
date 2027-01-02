package com.sylestia.toolhubs.contacts.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Contacts' liquid-glass tokens, taken from Artefact's Clear theme: a soft aurora wall, milky glass
 * with a bright rim in daylight, deep midnight glass at night, and the same Candy accents in both.
 */
@Immutable
data class ContactsPalette(
    val dark: Boolean,
    val wallTop: Color,
    val wallMid: Color,
    val wallBottom: Color,
    val bloomA: Color,
    val bloomB: Color,
    val bloomC: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val glassTop: Color,
    val glass: Color,
    val glassStrong: Color,
    val rim: Color,
    val shadow: Color,
    val sheet: Color,
    val sky: Color,
    val tomato: Color,
    val lemon: Color,
    val mint: Color,
    val grape: Color,
    val pink: Color,
    val tangerine: Color,
    val lime: Color,
)

private val InkLight = Color(0xFF172033)
private val InkDark = Color(0xFFEEF1FF)

val LightContactsPalette = ContactsPalette(
    dark = false,
    wallTop = Color(0xFF9AB4DC),
    wallMid = Color(0xFFB3C5E8),
    wallBottom = Color(0xFFA8BEE3),
    bloomA = Color(0xFFCDF2F3).copy(alpha = 0.58f),
    bloomB = Color(0xFFD9C3F4).copy(alpha = 0.52f),
    bloomC = Color(0xFFF7BEDD).copy(alpha = 0.34f),
    ink = InkLight,
    inkSoft = InkLight.copy(alpha = 0.66f),
    inkFaint = InkLight.copy(alpha = 0.42f),
    glassTop = Color.White.copy(alpha = 0.42f),
    glass = Color.White.copy(alpha = 0.22f),
    glassStrong = Color(0xFFF3F6FC).copy(alpha = 0.88f),
    rim = Color.White.copy(alpha = 0.72f),
    shadow = Color(0xFF1A2A4A).copy(alpha = 0.35f),
    sheet = Color(0xFFF3F6FC),
    sky = Color(0xFF0A84FF),
    tomato = Color(0xFFFF5B4F),
    lemon = Color(0xFFFFB300),
    mint = Color(0xFF00BFB3),
    grape = Color(0xFF5E5CE6),
    pink = Color(0xFFFF4F8B),
    tangerine = Color(0xFFFF9F0A),
    lime = Color(0xFF34C759),
)

val DarkContactsPalette = ContactsPalette(
    dark = true,
    wallTop = Color(0xFF0A0B1E),
    wallMid = Color(0xFF14123A),
    wallBottom = Color(0xFF0B1030),
    bloomA = Color(0xFF1E6FD9).copy(alpha = 0.44f),
    bloomB = Color(0xFF7C3AED).copy(alpha = 0.48f),
    bloomC = Color(0xFFD62C86).copy(alpha = 0.24f),
    ink = InkDark,
    inkSoft = InkDark.copy(alpha = 0.66f),
    inkFaint = InkDark.copy(alpha = 0.44f),
    glassTop = Color(0xFFC9D2FF).copy(alpha = 0.18f),
    glass = Color(0xFFC9D2FF).copy(alpha = 0.07f),
    glassStrong = Color(0xFF1A1B3C).copy(alpha = 0.92f),
    rim = Color.White.copy(alpha = 0.26f),
    shadow = Color.Black.copy(alpha = 0.5f),
    sheet = Color(0xFF171836),
    sky = Color(0xFF0A84FF),
    tomato = Color(0xFFFF5B4F),
    lemon = Color(0xFFFFC21A),
    mint = Color(0xFF00BFB3),
    grape = Color(0xFF5E5CE6),
    pink = Color(0xFFFF4F8B),
    tangerine = Color(0xFFFF9F0A),
    lime = Color(0xFF34C759),
)

val LocalContactsPalette = staticCompositionLocalOf { LightContactsPalette }

@Composable
fun rememberContactsPalette(): ContactsPalette =
    if (isSystemInDarkTheme()) DarkContactsPalette else LightContactsPalette

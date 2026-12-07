package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.data.local.AccentPreset
import com.example.data.local.GlassStyle

fun lightSchemeForPreset(preset: AccentPreset, glassStyle: GlassStyle): ColorScheme {
    val primary = if (glassStyle == GlassStyle.IOS_CUPERTINO) Color(0xFF007AFF) else Color(preset.primaryHex)
    val secondary = if (glassStyle == GlassStyle.IOS_CUPERTINO) Color(0xFF34C759) else Color(preset.secondaryHex)
    val isIos = glassStyle == GlassStyle.IOS_CUPERTINO

    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = lerp(primary, Color.White, 0.85f),
        onPrimaryContainer = lerp(primary, Color.Black, 0.58f),
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = lerp(secondary, Color.White, 0.86f),
        onSecondaryContainer = lerp(secondary, Color.Black, 0.58f),
        tertiary = Color(0xFF5856D6),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFEAEAFD),
        onTertiaryContainer = Color(0xFF1F1D6B),
        background = if (isIos) Color(0xFFF2F2F7) else Color(0xFFF6F8FB),
        onBackground = Color(0xFF111418),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111418),
        surfaceVariant = if (isIos) Color(0xFFE5E5EA) else Color(0xFFECEFF4),
        onSurfaceVariant = Color(0xFF3F4550),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = if (isIos) Color(0xFFFFFFFF) else Color(0xFFF7F9FC),
        surfaceContainer = if (isIos) Color(0xFFF2F2F7) else Color(0xFFEEF2F7),
        surfaceContainerHigh = if (isIos) Color(0xFFFFFFFF) else Color(0xFFE6ECF4),
        surfaceContainerHighest = if (isIos) Color(0xFFE5E5EA) else Color(0xFFDCE3EE),
        outline = Color(0xFF6B7280),
        outlineVariant = if (isIos) Color(0xFFD1D1D6) else Color(0xFFC4C9D4),
        error = Color(0xFFD92D20),
        onError = Color.White
    )
}

fun darkSchemeForPreset(preset: AccentPreset, glassStyle: GlassStyle): ColorScheme {
    val basePrimary = if (glassStyle == GlassStyle.IOS_CUPERTINO) Color(0xFF0A84FF) else Color(preset.primaryHex)
    val primary = if (glassStyle == GlassStyle.IOS_CUPERTINO) Color(0xFF0A84FF) else lerp(basePrimary, Color.White, 0.36f)
    val baseSecondary = if (glassStyle == GlassStyle.IOS_CUPERTINO) Color(0xFF30D158) else Color(preset.secondaryHex)
    val secondary = lerp(baseSecondary, Color.White, 0.35f)
    val isIos = glassStyle == GlassStyle.IOS_CUPERTINO

    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF041428),
        primaryContainer = lerp(basePrimary, Color.Black, 0.45f),
        onPrimaryContainer = Color(0xFFEBF4FF),
        secondary = secondary,
        onSecondary = Color(0xFF042214),
        secondaryContainer = lerp(baseSecondary, Color.Black, 0.45f),
        onSecondaryContainer = Color(0xFFE8FFF2),
        tertiary = Color(0xFFB8B6FF),
        onTertiary = Color(0xFF1A1858),
        tertiaryContainer = Color(0xFF2D2B6E),
        onTertiaryContainer = Color(0xFFECEBFF),
        background = if (isIos) Color(0xFF000000) else Color(0xFF0E1117),
        onBackground = Color(0xFFF2F4F8),
        surface = if (isIos) Color(0xFF1C1C1E) else Color(0xFF151922),
        onSurface = Color(0xFFF2F4F8),
        surfaceVariant = if (isIos) Color(0xFF2C2C2E) else Color(0xFF232936),
        onSurfaceVariant = Color(0xFFC5CBD6),
        surfaceContainerLowest = if (isIos) Color(0xFF000000) else Color(0xFF090C11),
        surfaceContainerLow = if (isIos) Color(0xFF1C1C1E) else Color(0xFF171B24),
        surfaceContainer = if (isIos) Color(0xFF1C1C1E) else Color(0xFF1D222D),
        surfaceContainerHigh = if (isIos) Color(0xFF2C2C2E) else Color(0xFF252B38),
        surfaceContainerHighest = if (isIos) Color(0xFF3A3A3C) else Color(0xFF303747),
        outline = Color(0xFF8E95A3),
        outlineVariant = if (isIos) Color(0xFF38383A) else Color(0xFF424957),
        error = Color(0xFFFF6B6B),
        onError = Color(0xFF4F0005)
    )
}

package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.AppSettings
import com.example.data.local.GlassStyle
import com.example.data.local.ThemeMode

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun BayganTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val useSysDynamic = settings.useDynamicColor &&
        settings.glassStyle != GlassStyle.IOS_CUPERTINO &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = if (useSysDynamic) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) darkSchemeForPreset(settings.accentPreset, settings.glassStyle)
        else lightSchemeForPreset(settings.accentPreset, settings.glassStyle)
    }

    val effectiveCorner = if (settings.glassStyle == GlassStyle.IOS_CUPERTINO) {
        settings.cornerRadiusDp.coerceAtMost(18f).dp
    } else {
        settings.cornerRadiusDp.dp
    }

    val shapes = Shapes(
        small = RoundedCornerShape((effectiveCorner * 0.55f).coerceAtLeast(8.dp)),
        medium = RoundedCornerShape((effectiveCorner * 0.8f).coerceAtLeast(12.dp)),
        large = RoundedCornerShape(effectiveCorner),
        extraLarge = RoundedCornerShape((effectiveCorner * 1.25f).coerceAtLeast(18.dp))
    )

    val layoutDirection = if (settings.language == AppLanguage.ENGLISH_LTR) {
        LayoutDirection.Ltr
    } else {
        LayoutDirection.Rtl
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides stringsFor(settings.language),
        LocalAppSettings provides settings,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyFor(settings.fontOption),
            shapes = shapes,
            content = content
        )
    }
}

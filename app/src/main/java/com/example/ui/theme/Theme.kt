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
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.AppSettings
import com.example.data.local.ThemeMode
import com.example.engine.ColorEngine
import com.example.engine.DeviceCapabilities
import com.example.engine.PerformanceMonitor
import com.example.engine.UiStylePreset
import com.example.engine.UltimateProfile

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalUltimateProfile = staticCompositionLocalOf { UltimateProfile() }
val LocalDeviceCapabilities = staticCompositionLocalOf {
    DeviceCapabilities(
        apiLevel = Build.VERSION.SDK_INT,
        supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        supportsAgslShaders = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        displayRefreshRateHz = 60f,
        memoryClassMb = 256,
        isLowRamDevice = false,
        gpuRendererLabel = "Android"
    )
}

@Composable
fun BayganTheme(
    settings: AppSettings = AppSettings(),
    ultimateProfile: UltimateProfile = UltimateProfile(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when {
        ultimateProfile.colors.scheduleDayNight -> {
            ColorEngine.isScheduledNightNow(
                ultimateProfile.colors.nightStartHour,
                ultimateProfile.colors.nightEndHour
            )
        }
        ultimateProfile.themeMode == ThemeMode.DARK -> true
        ultimateProfile.themeMode == ThemeMode.LIGHT -> false
        else -> systemDark
    }

    val context = LocalContext.current
    val capabilities = remember(context) { PerformanceMonitor.probeCapabilities(context) }

    val useSysDynamic = ultimateProfile.activeStylePreset == UiStylePreset.MATERIAL_YOU &&
        !ultimateProfile.colors.useCustomColors &&
        ultimateProfile.colors.useDynamicWallpaperColors &&
        !ultimateProfile.colors.amoledPureBlack &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = if (useSysDynamic) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) darkSchemeForProfile(ultimateProfile)
        else lightSchemeForProfile(ultimateProfile)
    }

    val effectiveCorner = ultimateProfile.layout.cornerRadiusDp.coerceIn(0f, 36f).dp
    val shapes = Shapes(
        small = RoundedCornerShape((effectiveCorner * 0.50f).coerceAtLeast(0.dp)),
        medium = RoundedCornerShape((effectiveCorner * 0.78f).coerceAtLeast(0.dp)),
        large = RoundedCornerShape(effectiveCorner),
        extraLarge = RoundedCornerShape((effectiveCorner * 1.25f).coerceAtLeast(0.dp))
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
        LocalIsDarkTheme provides darkTheme,
        LocalUltimateProfile provides ultimateProfile,
        LocalDeviceCapabilities provides capabilities
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyForEngine(ultimateProfile.typography, colorScheme.primary),
            shapes = shapes,
            content = content
        )
    }
}

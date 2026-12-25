package com.example.design.core

import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.engine.DeviceCapabilities
import com.example.engine.PerformanceEngineConfig
import com.example.engine.PerformanceProfile
import com.kyant.backdrop.Backdrop

/**
 * Honest runtime graphics capability tier — never advertises simulated effects as optical.
 */
enum class RendererTier(
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val supportsRealRefraction: Boolean,
    val supportsRealBlur: Boolean,
    val supportsRealChromaticAberration: Boolean
) {
    REAL_OPTICAL_AGSL_BACKDROP(
        "رندر اپتیکی واقعی (AGSL + Backdrop)",
        "Real Optical (AGSL + Backdrop)",
        "شکست نور، اعوجاج لنز، مات‌شدگی و پراکندگی RGB واقعی روی پیکسل‌های پس‌زمینه",
        "Genuine pixel refraction, lens distortion, blur & RGB chromatic dispersion",
        supportsRealRefraction = true,
        supportsRealBlur = true,
        supportsRealChromaticAberration = true
    ),
    RENDER_EFFECT_BLUR_BACKDROP(
        "مات‌شدگی سخت‌افزاری (RenderEffect)",
        "Hardware Blur (RenderEffect)",
        "مات‌شدگی واقعی پس‌زمینه با RenderEffect؛ شکست نور AGSL نیازمند اندروید ۱۳+",
        "Real RenderEffect backdrop blur; AGSL refraction requires Android 13+",
        supportsRealRefraction = false,
        supportsRealBlur = true,
        supportsRealChromaticAberration = false
    ),
    COMPAT_FROSTED_FALLBACK(
        "حالت سازگار مات (Fallback)",
        "Compatibility Frosted Fallback",
        "حالت سبک و امن برای دستگاه‌های قدیمی‌تر یا ذخیره باتری",
        "Lightweight frosted surface fallback for older APIs or battery saver",
        supportsRealRefraction = false,
        supportsRealBlur = false,
        supportsRealChromaticAberration = false
    )
}

/**
 * Shared live Backdrop capture provided by DynamicAppBackdrop / SandboxPreview.
 * Foreground cards, switches, sliders, and floating docks sample real pixels from this layer.
 */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * Current honest optical renderer tier probed from real Android SDK & user performance profile.
 */
val LocalRendererTier = staticCompositionLocalOf {
    probeRendererTier(
        apiLevel = Build.VERSION.SDK_INT,
        agslEnabled = true,
        profile = PerformanceProfile.BALANCED
    )
}

fun probeRendererTier(
    capabilities: DeviceCapabilities,
    perf: PerformanceEngineConfig
): RendererTier = probeRendererTier(
    apiLevel = capabilities.apiLevel,
    agslEnabled = perf.agslShadersEnabled,
    profile = perf.profile
)

fun probeRendererTier(
    apiLevel: Int,
    agslEnabled: Boolean,
    profile: PerformanceProfile
): RendererTier {
    if (profile == PerformanceProfile.BATTERY_SAVER || profile == PerformanceProfile.LOW) {
        return RendererTier.COMPAT_FROSTED_FALLBACK
    }
    return when {
        apiLevel >= Build.VERSION_CODES.TIRAMISU && agslEnabled ->
            RendererTier.REAL_OPTICAL_AGSL_BACKDROP
        apiLevel >= Build.VERSION_CODES.S ->
            RendererTier.RENDER_EFFECT_BLUR_BACKDROP
        else ->
            RendererTier.COMPAT_FROSTED_FALLBACK
    }
}

package com.example.engine

import com.example.data.local.AppFontOption
import com.example.data.local.IconVisualStyle
import com.example.data.local.ThemeMode

/**
 * Full visual specification for each of the 38 independent UI Style Presets.
 */
data class StylePresetSpec(
    val preset: UiStylePreset,
    val defaultThemeMode: ThemeMode,
    val lightPrimary: Long,
    val lightSecondary: Long,
    val lightTertiary: Long,
    val lightBg: Long,
    val lightSurface: Long,
    val lightText: Long,
    val darkPrimary: Long,
    val darkSecondary: Long,
    val darkTertiary: Long,
    val darkBg: Long,
    val darkSurface: Long,
    val darkText: Long,
    val materialKind: SurfaceMaterialKind,
    val cornerRadiusDp: Float,
    val borderWidthDp: Float,
    val borderOpacity: Float,
    val elevationDp: Float,
    val grainIntensity: Float,
    val shadowIntensity: Float,
    val glassEnabled: Boolean,
    val glassOpacity: Float,
    val blurIntensity: Float,
    val refraction: Float,
    val chromaticAberration: Float,
    val specular: Float,
    val frost: Float,
    val shaderBackdrop: ShaderBackdropPreset,
    val motionPreset: MotionPreset,
    val fontOption: AppFontOption,
    val iconPack: IconPackKind,
    val iconStyle: IconVisualStyle,
    val buttonVariant: ButtonVariant,
    val cardVariant: CardVariant,
    val navBarVariant: NavBarVariant,
    val amoledBlack: Boolean = false,
    val shimmer: Boolean = false,
    val animatedBorder: Boolean = false,
    val glowPulse: Boolean = false,
    val tilt3D: Boolean = false
)

object ThemePresets {

    private val allSpecs: Map<UiStylePreset, StylePresetSpec> = listOf(
        // 1. Liquid Glass
        StylePresetSpec(
            UiStylePreset.LIQUID_GLASS, ThemeMode.AUTO,
            0xFF007AFF, 0xFF0EA5E9, 0xFF8B5CF6, 0xFFEAF2FF, 0xFFFFFFFF, 0xFF0F172A,
            0xFF60A5FA, 0xFF38BDF8, 0xFFA78BFA, 0xFF060B16, 0xFF141E30, 0xFFF8FAFC,
            SurfaceMaterialKind.LIQUID_GLASS, 24f, 1.4f, 0.72f, 8f, 0.04f, 0.40f,
            glassEnabled = true, glassOpacity = 0.72f, blurIntensity = 22f, refraction = 0.65f,
            chromaticAberration = 0.36f, specular = 0.88f, frost = 0.22f,
            ShaderBackdropPreset.LIQUID_WAVES, MotionPreset.LIQUID_MOTION,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true
        ),
        // 2. Crystal Glass
        StylePresetSpec(
            UiStylePreset.CRYSTAL_GLASS, ThemeMode.LIGHT,
            0xFF0284C7, 0xFF06B6D4, 0xFF6366F1, 0xFFF0F9FF, 0xFFFFFFFF, 0xFF0C1A2A,
            0xFF38BDF8, 0xFF22D3EE, 0xFF818CF8, 0xFF050C18, 0xFF0F1D32, 0xFFF0F9FF,
            SurfaceMaterialKind.CRYSTAL, 16f, 1.3f, 0.85f, 6f, 0.0f, 0.32f,
            glassEnabled = true, glassOpacity = 0.64f, blurIntensity = 18f, refraction = 0.78f,
            chromaticAberration = 0.45f, specular = 0.96f, frost = 0.12f,
            ShaderBackdropPreset.LIGHT_RAYS, MotionPreset.SCALE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 3. Frosted Glass
        StylePresetSpec(
            UiStylePreset.FROSTED_GLASS, ThemeMode.AUTO,
            0xFF2563EB, 0xFF0D9488, 0xFF7C3AED, 0xFFEDF2F9, 0xFFF8FAFC, 0xFF0F172A,
            0xFF93C5FD, 0xFF5EEAD4, 0xFFC4B5FD, 0xFF0B1220, 0xFF1E293B, 0xFFF8FAFC,
            SurfaceMaterialKind.FROSTED, 22f, 1.1f, 0.58f, 4f, 0.12f, 0.28f,
            glassEnabled = true, glassOpacity = 0.84f, blurIntensity = 28f, refraction = 0.25f,
            chromaticAberration = 0.10f, specular = 0.45f, frost = 0.78f,
            ShaderBackdropPreset.AURORA, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.TONAL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 4. Glassmorphism
        StylePresetSpec(
            UiStylePreset.GLASSMORPHISM, ThemeMode.DARK,
            0xFF6366F1, 0xFFEC4899, 0xFF06B6D4, 0xFFEEE8FF, 0xFFFFFFFF, 0xFF1E1B4B,
            0xFFA5B4FC, 0xFFF472B6, 0xFF22D3EE, 0xFF0E0A24, 0xFF1D1840, 0xFFF8FAFC,
            SurfaceMaterialKind.GLASSMORPHISM, 22f, 1.2f, 0.65f, 8f, 0.08f, 0.42f,
            glassEnabled = true, glassOpacity = 0.62f, blurIntensity = 24f, refraction = 0.42f,
            chromaticAberration = 0.22f, specular = 0.70f, frost = 0.40f,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT, MotionPreset.FLOATING,
            AppFontOption.CAIRO, IconPackKind.TWO_TONE, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GRADIENT_BORDER, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 5. Neumorphism
        StylePresetSpec(
            UiStylePreset.NEUMORPHISM, ThemeMode.LIGHT,
            0xFF4F46E5, 0xFF0EA5E9, 0xFF8B5CF6, 0xFFE6ECF2, 0xFFE6ECF2, 0xFF1E293B,
            0xFF818CF8, 0xFF38BDF8, 0xFFA78BFA, 0xFF1E242E, 0xFF1E242E, 0xFFE2E8F0,
            SurfaceMaterialKind.NEUMORPHISM, 20f, 0.6f, 0.30f, 8f, 0.0f, 0.65f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.55f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SPRING,
            AppFontOption.RUBIK, IconPackKind.ROUNDED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.TONAL, CardVariant.ELEVATED, NavBarVariant.MINIMAL_FLAT
        ),
        // 6. Soft UI
        StylePresetSpec(
            UiStylePreset.SOFT_UI, ThemeMode.LIGHT,
            0xFF007AFF, 0xFF34C759, 0xFFFF9500, 0xFFF2F2F7, 0xFFFFFFFF, 0xFF111114,
            0xFF0A84FF, 0xFF30D158, 0xFFFF9F0A, 0xFF0C0C0E, 0xFF1C1C1E, 0xFFF2F2F7,
            SurfaceMaterialKind.SOFT_UI, 24f, 0.6f, 0.35f, 3f, 0.0f, 0.18f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 8f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.25f, frost = 0.1f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.ELEVATED, NavBarVariant.MATERIAL_BAR
        ),
        // 7. Fluent Design
        StylePresetSpec(
            UiStylePreset.FLUENT_DESIGN, ThemeMode.AUTO,
            0xFF0067C0, 0xFF0078D4, 0xFF8764B8, 0xFFF3F3F3, 0xFFFFFFFF, 0xFF1A1A1A,
            0xFF60CDFF, 0xFF4CC2FF, 0xFFC5B4E3, 0xFF1B1B1B, 0xFF282828, 0xFFFFFFFF,
            SurfaceMaterialKind.MICA_ALT, 12f, 0.9f, 0.50f, 4f, 0.08f, 0.28f,
            glassEnabled = true, glassOpacity = 0.86f, blurIntensity = 20f, refraction = 0.15f,
            chromaticAberration = 0f, specular = 0.35f, frost = 0.45f,
            ShaderBackdropPreset.FLOATING_ORBS, MotionPreset.SLIDE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.OUTLINED, NavBarVariant.MATERIAL_BAR
        ),
        // 8. Acrylic
        StylePresetSpec(
            UiStylePreset.ACRYLIC, ThemeMode.AUTO,
            0xFF0E7490, 0xFF2563EB, 0xFF6366F1, 0xFFEEF4F8, 0xFFFFFFFF, 0xFF0F172A,
            0xFF22D3EE, 0xFF60A5FA, 0xFFA5B4FC, 0xFF0C141E, 0xFF162231, 0xFFF1F5F9,
            SurfaceMaterialKind.ACRYLIC, 14f, 1.0f, 0.55f, 4f, 0.45f, 0.30f,
            glassEnabled = true, glassOpacity = 0.80f, blurIntensity = 24f, refraction = 0.18f,
            chromaticAberration = 0.08f, specular = 0.42f, frost = 0.62f,
            ShaderBackdropPreset.NOISE, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.TONAL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 9. Mica
        StylePresetSpec(
            UiStylePreset.MICA, ThemeMode.AUTO,
            0xFF1D4ED8, 0xFF0F766E, 0xFF6D28D9, 0xFFF0F4FA, 0xFFFBFDFE, 0xFF0F172A,
            0xFF7CA7F9, 0xFF5EEAD4, 0xFFC4B5FD, 0xFF141820, 0xFF1F2430, 0xFFF3F4F6,
            SurfaceMaterialKind.MICA, 16f, 0.8f, 0.45f, 2f, 0.05f, 0.18f,
            glassEnabled = true, glassOpacity = 0.92f, blurIntensity = 12f, refraction = 0.0f,
            chromaticAberration = 0f, specular = 0.22f, frost = 0.35f,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.FLAT_TONAL, NavBarVariant.MATERIAL_BAR
        ),
        // 10. Material 3
        StylePresetSpec(
            UiStylePreset.MATERIAL_3, ThemeMode.AUTO,
            0xFF6750A4, 0xFF625B71, 0xFF7D5260, 0xFFFEF7FF, 0xFFF3EDF7, 0xFF1D1B20,
            0xFFD0BCFF, 0xFFCCC2DC, 0xFFEFB8C8, 0xFF141218, 0xFF211F26, 0xFFE6E0E9,
            SurfaceMaterialKind.STANDARD, 20f, 0.7f, 0.40f, 2f, 0f, 0.18f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.FILLED, CardVariant.FLAT_TONAL, NavBarVariant.MATERIAL_BAR
        ),
        // 11. Material You
        StylePresetSpec(
            UiStylePreset.MATERIAL_YOU, ThemeMode.AUTO,
            0xFF1A73E8, 0xFF00897B, 0xFF5856D6, 0xFFF6F8FB, 0xFFFFFFFF, 0xFF111418,
            0xFF8AB4F8, 0xFF4DB6AC, 0xFFB8B6FF, 0xFF0E1117, 0xFF171B24, 0xFFF2F4F8,
            SurfaceMaterialKind.STANDARD, 22f, 0.8f, 0.42f, 2f, 0f, 0.20f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.FILLED, CardVariant.ELEVATED, NavBarVariant.MATERIAL_BAR
        ),
        // 12. Minimal
        StylePresetSpec(
            UiStylePreset.MINIMAL, ThemeMode.LIGHT,
            0xFF111827, 0xFF4B5563, 0xFF6B7280, 0xFFFAFAFA, 0xFFFFFFFF, 0xFF09090B,
            0xFFF9FAFB, 0xFF9CA3AF, 0xFFD1D5DB, 0xFF0A0A0A, 0xFF141414, 0xFFFAFAFA,
            SurfaceMaterialKind.STANDARD, 10f, 0.75f, 0.65f, 0f, 0f, 0f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.MINIMAL_FLAT
        ),
        // 13. Modern
        StylePresetSpec(
            UiStylePreset.MODERN, ThemeMode.AUTO,
            0xFF2563EB, 0xFF10B981, 0xFFF59E0B, 0xFFF8FAFC, 0xFFFFFFFF, 0xFF0F172A,
            0xFF60A5FA, 0xFF34D399, 0xFFFBBF24, 0xFF0B1120, 0xFF111827, 0xFFF8FAFC,
            SurfaceMaterialKind.STANDARD, 16f, 1.0f, 0.45f, 3f, 0f, 0.22f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.2f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SLIDE,
            AppFontOption.RUBIK, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.FILLED, CardVariant.ELEVATED, NavBarVariant.MATERIAL_BAR
        ),
        // 14. Monochrome
        StylePresetSpec(
            UiStylePreset.MONOCHROME, ThemeMode.DARK,
            0xFF000000, 0xFF404040, 0xFF737373, 0xFFFFFFFF, 0xFFF4F4F5, 0xFF000000,
            0xFFFFFFFF, 0xFFA3A3A3, 0xFF737373, 0xFF0A0A0A, 0xFF171717, 0xFFFFFFFF,
            SurfaceMaterialKind.STANDARD, 12f, 1.1f, 0.70f, 0f, 0.14f, 0.0f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.FILM_GRAIN, MotionPreset.FADE,
            AppFontOption.NOTO_NASKH, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.MINIMAL_FLAT
        ),
        // 15. AMOLED
        StylePresetSpec(
            UiStylePreset.AMOLED, ThemeMode.DARK,
            0xFF007AFF, 0xFF34C759, 0xFFAF52DE, 0xFF000000, 0xFF080808, 0xFFFFFFFF,
            0xFF38BDF8, 0xFF4ADE80, 0xFFC084FC, 0xFF000000, 0xFF09090B, 0xFFFFFFFF,
            SurfaceMaterialKind.AMOLED_OUTLINE, 18f, 1.0f, 0.65f, 0f, 0f, 0f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.25f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.MINIMAL_FLAT,
            amoledBlack = true
        ),
        // 16. Cyberpunk
        StylePresetSpec(
            UiStylePreset.CYBERPUNK, ThemeMode.DARK,
            0xFFD90077, 0xFF00B8D9, 0xFFF5D000, 0xFFFFF5FA, 0xFFFFFFFF, 0xFF1A0010,
            0xFFFF2A85, 0xFF00F0FF, 0xFFFCEE0A, 0xFF090314, 0xFF150A28, 0xFFFEF08A,
            SurfaceMaterialKind.HUD_FRAME, 4f, 1.6f, 0.90f, 4f, 0.16f, 0.55f,
            glassEnabled = false, glassOpacity = 0.90f, blurIntensity = 8f, refraction = 0.3f,
            chromaticAberration = 0.45f, specular = 0.7f, frost = 0.1f,
            ShaderBackdropPreset.RETRO_SYNTHWAVE, MotionPreset.GLOW,
            AppFontOption.SPACE_GROTESK, IconPackKind.MINIMAL, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, NavBarVariant.HUD_DOCK,
            animatedBorder = true, glowPulse = true
        ),
        // 17. Sci-Fi
        StylePresetSpec(
            UiStylePreset.SCI_FI, ThemeMode.DARK,
            0xFF0369A1, 0xFF0EA5E9, 0xFF14B8A6, 0xFFEAF6FF, 0xFFFFFFFF, 0xFF082F49,
            0xFF22D3EE, 0xFF38BDF8, 0xFF2DD4BF, 0xFF030A16, 0xFF0A192F, 0xFFE0F2FE,
            SurfaceMaterialKind.HUD_FRAME, 8f, 1.3f, 0.85f, 3f, 0.06f, 0.35f,
            glassEnabled = true, glassOpacity = 0.82f, blurIntensity = 12f, refraction = 0.25f,
            chromaticAberration = 0.15f, specular = 0.65f, frost = 0.2f,
            ShaderBackdropPreset.CIRCUIT_BOARD, MotionPreset.SLIDE,
            AppFontOption.SPACE_GROTESK, IconPackKind.OUTLINED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.OUTLINED, CardVariant.GRADIENT_BORDER, NavBarVariant.HUD_DOCK,
            animatedBorder = true
        ),
        // 18. Futuristic
        StylePresetSpec(
            UiStylePreset.FUTURISTIC, ThemeMode.DARK,
            0xFF4F46E5, 0xFF06B6D4, 0xFFA855F7, 0xFFEEF2FF, 0xFFFFFFFF, 0xFF1E1B4B,
            0xFF818CF8, 0xFF22D3EE, 0xFFC084FC, 0xFF070918, 0xFF111633, 0xFFF8FAFC,
            SurfaceMaterialKind.LIQUID_GLASS, 26f, 1.3f, 0.78f, 6f, 0.05f, 0.45f,
            glassEnabled = true, glassOpacity = 0.76f, blurIntensity = 20f, refraction = 0.55f,
            chromaticAberration = 0.30f, specular = 0.82f, frost = 0.28f,
            ShaderBackdropPreset.PARTICLE_NETWORK, MotionPreset.MORPH,
            AppFontOption.PLUS_JAKARTA, IconPackKind.ANIMATED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GRADIENT_BORDER, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true, tilt3D = true
        ),
        // 19. Neon
        StylePresetSpec(
            UiStylePreset.NEON, ThemeMode.DARK,
            0xFF7C3AED, 0xFFEC4899, 0xFF10B981, 0xFFFAF5FF, 0xFFFFFFFF, 0xFF2E1065,
            0xFFC084FC, 0xFFF472B6, 0xFF34D399, 0xFF06040D, 0xFF110C1F, 0xFFFDF4FF,
            SurfaceMaterialKind.AMOLED_OUTLINE, 18f, 1.6f, 0.95f, 6f, 0f, 0.60f,
            glassEnabled = false, glassOpacity = 0.92f, blurIntensity = 8f, refraction = 0f,
            chromaticAberration = 0.2f, specular = 0.75f, frost = 0f,
            ShaderBackdropPreset.PLASMA, MotionPreset.GLOW,
            AppFontOption.RUBIK, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, NavBarVariant.FLOATING_GLASS_PILL,
            animatedBorder = true, glowPulse = true, amoledBlack = true
        ),
        // 20. Gaming
        StylePresetSpec(
            UiStylePreset.GAMING, ThemeMode.DARK,
            0xFFDC2626, 0xFF2563EB, 0xFFF59E0B, 0xFFFEF2F2, 0xFFFFFFFF, 0xFF450A0A,
            0xFFEF4444, 0xFF3B82F6, 0xFFFBBF24, 0xFF090B10, 0xFF141822, 0xFFF8FAFC,
            SurfaceMaterialKind.HUD_FRAME, 10f, 1.5f, 0.88f, 6f, 0.1f, 0.50f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0.15f, specular = 0.6f, frost = 0f,
            ShaderBackdropPreset.ANIMATED_GRID, MotionPreset.BOUNCE,
            AppFontOption.LALEZAR, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, NavBarVariant.HUD_DOCK,
            animatedBorder = true
        ),
        // 21. HUD
        StylePresetSpec(
            UiStylePreset.HUD, ThemeMode.DARK,
            0xFF059669, 0xFF0284C7, 0xFFF59E0B, 0xFFECFDF5, 0xFFFFFFFF, 0xFF064E3B,
            0xFF10B981, 0xFF38BDF8, 0xFFFBBF24, 0xFF040A0B, 0xFF0A1618, 0xFFD1FAE5,
            SurfaceMaterialKind.HUD_FRAME, 4f, 1.3f, 0.90f, 0f, 0.08f, 0.2f,
            glassEnabled = true, glassOpacity = 0.84f, blurIntensity = 6f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.45f, frost = 0.1f,
            ShaderBackdropPreset.ANIMATED_GRID, MotionPreset.REVEAL,
            AppFontOption.JETBRAINS_MONO, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.HUD_DOCK
        ),
        // 22. Holographic
        StylePresetSpec(
            UiStylePreset.HOLOGRAPHIC, ThemeMode.DARK,
            0xFF8B5CF6, 0xFF06B6D4, 0xFFEC4899, 0xFFF5F3FF, 0xFFFFFFFF, 0xFF1E1B4B,
            0xFFC4B5FD, 0xFF67E8F9, 0xFFF9A8D4, 0xFF0C0E1A, 0xFF191D34, 0xFFF8FAFC,
            SurfaceMaterialKind.HOLOGRAPHIC, 22f, 1.5f, 0.88f, 8f, 0.05f, 0.40f,
            glassEnabled = true, glassOpacity = 0.72f, blurIntensity = 20f, refraction = 0.72f,
            chromaticAberration = 0.72f, specular = 0.92f, frost = 0.20f,
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE, MotionPreset.SHIMMER,
            AppFontOption.PLUS_JAKARTA, IconPackKind.TWO_TONE, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GRADIENT_BORDER, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true, animatedBorder = true
        ),
        // 23. Retro
        StylePresetSpec(
            UiStylePreset.RETRO, ThemeMode.LIGHT,
            0xFFD97706, 0xFF0D9488, 0xFFE11D48, 0xFFFEF3C7, 0xFFFFFBEB, 0xFF451A03,
            0xFFF59E0B, 0xFF2DD4BF, 0xFFFB7185, 0xFF1F1610, 0xFF2D2016, 0xFFFEF3C7,
            SurfaceMaterialKind.NEO_BRUTALIST, 10f, 1.6f, 0.85f, 4f, 0.22f, 0.55f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.1f, frost = 0f,
            ShaderBackdropPreset.FILM_GRAIN, MotionPreset.SLIDE,
            AppFontOption.CAIRO, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.BRUTALIST, CardVariant.NEO_OFFSET, NavBarVariant.MATERIAL_BAR
        ),
        // 24. Pixel Art
        StylePresetSpec(
            UiStylePreset.PIXEL_ART, ThemeMode.DARK,
            0xFF22C55E, 0xFF3B82F6, 0xFFEAB308, 0xFFF0FDF4, 0xFFFFFFFF, 0xFF052E16,
            0xFF4ADE80, 0xFF60A5FA, 0xFFFACC15, 0xFF11131A, 0xFF1E2230, 0xFFF8FAFC,
            SurfaceMaterialKind.PIXEL_FRAME, 0f, 2.5f, 1.0f, 0f, 0.15f, 0.75f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.ANIMATED_GRID, MotionPreset.FLIP,
            AppFontOption.JETBRAINS_MONO, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.BRUTALIST, CardVariant.NEO_OFFSET, NavBarVariant.HUD_DOCK
        ),
        // 25. Brutalism
        StylePresetSpec(
            UiStylePreset.BRUTALISM, ThemeMode.LIGHT,
            0xFF000000, 0xFFEF4444, 0xFF2563EB, 0xFFFFFFFF, 0xFFF4F4F0, 0xFF000000,
            0xFFFFFFFF, 0xFFFB7185, 0xFF60A5FA, 0xFF000000, 0xFF141414, 0xFFFFFFFF,
            SurfaceMaterialKind.BRUTALIST, 0f, 2.4f, 1.0f, 0f, 0f, 0.90f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.NONE,
            AppFontOption.LALEZAR, IconPackKind.FILLED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.BRUTALIST, CardVariant.NEO_OFFSET, NavBarVariant.MINIMAL_FLAT
        ),
        // 26. Neo-Brutalism
        StylePresetSpec(
            UiStylePreset.NEO_BRUTALISM, ThemeMode.LIGHT,
            0xFF7C3AED, 0xFF10B981, 0xFFFACC15, 0xFFFEF9C3, 0xFFFFFFFF, 0xFF09090B,
            0xFFA78BFA, 0xFF34D399, 0xFFFDE047, 0xFF12101B, 0xFF1F1A30, 0xFFFEF9C3,
            SurfaceMaterialKind.NEO_BRUTALIST, 12f, 2.2f, 1.0f, 2f, 0f, 0.95f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0f, frost = 0f,
            ShaderBackdropPreset.ANIMATED_GEOMETRIC_SHAPES, MotionPreset.BOUNCE,
            AppFontOption.RUBIK, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.BRUTALIST, CardVariant.NEO_OFFSET, NavBarVariant.MATERIAL_BAR
        ),
        // 27. Bento UI
        StylePresetSpec(
            UiStylePreset.BENTO_UI, ThemeMode.AUTO,
            0xFF0F172A, 0xFF2563EB, 0xFF10B981, 0xFFF1F5F9, 0xFFFFFFFF, 0xFF0F172A,
            0xFFF8FAFC, 0xFF60A5FA, 0xFF34D399, 0xFF090D14, 0xFF141B26, 0xFFF8FAFC,
            SurfaceMaterialKind.STANDARD, 24f, 0.9f, 0.55f, 1f, 0f, 0.14f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.2f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.DYNAMIC_LAYOUT,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.FLAT_TONAL, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 28. Claymorphism
        StylePresetSpec(
            UiStylePreset.CLAYMORPHISM, ThemeMode.LIGHT,
            0xFF6366F1, 0xFFF43F5E, 0xFF10B981, 0xFFEEF2FF, 0xFFFFFFFF, 0xFF1E1B4B,
            0xFF818CF8, 0xFFFB7185, 0xFF34D399, 0xFF1B1932, 0xFF28254A, 0xFFF5F3FF,
            SurfaceMaterialKind.CLAY, 28f, 1.5f, 0.65f, 10f, 0f, 0.55f,
            glassEnabled = false, glassOpacity = 0.98f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.72f, frost = 0f,
            ShaderBackdropPreset.ORGANIC_SHAPES, MotionPreset.ELASTIC,
            AppFontOption.RUBIK, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.ELEVATED, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 29. Carbon Fiber
        StylePresetSpec(
            UiStylePreset.CARBON_FIBER, ThemeMode.DARK,
            0xFFDC2626, 0xFF64748B, 0xFF38BDF8, 0xFFECEFF4, 0xFFFFFFFF, 0xFF0F172A,
            0xFFEF4444, 0xFF94A3B8, 0xFF38BDF8, 0xFF0B0D10, 0xFF171B21, 0xFFF1F5F9,
            SurfaceMaterialKind.CARBON_FIBER, 14f, 1.2f, 0.70f, 6f, 0.35f, 0.50f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.55f, frost = 0f,
            ShaderBackdropPreset.METALLIC_SURFACE, MotionPreset.SCALE,
            AppFontOption.SPACE_GROTESK, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.OUTLINED, NavBarVariant.HUD_DOCK
        ),
        // 30. Metallic
        StylePresetSpec(
            UiStylePreset.METALLIC, ThemeMode.DARK,
            0xFF475569, 0xFF0EA5E9, 0xFF94A3B8, 0xFFE2E8F0, 0xFFF8FAFC, 0xFF0F172A,
            0xFFCBD5E1, 0xFF38BDF8, 0xFF94A3B8, 0xFF111317, 0xFF23272F, 0xFFF8FAFC,
            SurfaceMaterialKind.METALLIC, 16f, 1.2f, 0.78f, 6f, 0.18f, 0.42f,
            glassEnabled = false, glassOpacity = 0.94f, blurIntensity = 6f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.85f, frost = 0.15f,
            ShaderBackdropPreset.METALLIC_SURFACE, MotionPreset.SHIMMER,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.ELEVATED, NavBarVariant.MATERIAL_BAR,
            shimmer = true
        ),
        // 31. Luxury
        StylePresetSpec(
            UiStylePreset.LUXURY, ThemeMode.DARK,
            0xFF9A6B16, 0xFF1E293B, 0xFFB45309, 0xFFFAF7F0, 0xFFFFFFFF, 0xFF1C1917,
            0xFFD4AF37, 0xFFF5E6B8, 0xFFB45309, 0xFF0B0A08, 0xFF171510, 0xFFFAF6EB,
            SurfaceMaterialKind.METALLIC, 18f, 1.1f, 0.75f, 8f, 0.08f, 0.45f,
            glassEnabled = true, glassOpacity = 0.88f, blurIntensity = 12f, refraction = 0.15f,
            chromaticAberration = 0f, specular = 0.78f, frost = 0.15f,
            ShaderBackdropPreset.STAR_FIELD, MotionPreset.FADE,
            AppFontOption.NOTO_NASKH, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.GRADIENT_BORDER, NavBarVariant.MINIMAL_FLAT,
            shimmer = true
        ),
        // 32. Mesh Gradient
        StylePresetSpec(
            UiStylePreset.MESH_GRADIENT, ThemeMode.AUTO,
            0xFF7C3AED, 0xFFEC4899, 0xFF06B6D4, 0xFFF5F0FF, 0xFFFFFFFF, 0xFF1E1B4B,
            0xFFA78BFA, 0xFFF472B6, 0xFF22D3EE, 0xFF0C0A1A, 0xFF1B1732, 0xFFF8FAFC,
            SurfaceMaterialKind.GLASSMORPHISM, 24f, 1.1f, 0.62f, 5f, 0.05f, 0.30f,
            glassEnabled = true, glassOpacity = 0.74f, blurIntensity = 20f, refraction = 0.32f,
            chromaticAberration = 0.18f, specular = 0.58f, frost = 0.35f,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT, MotionPreset.ANIMATED_GRADIENT,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 33. Aurora
        StylePresetSpec(
            UiStylePreset.AURORA, ThemeMode.DARK,
            0xFF059669, 0xFF7C3AED, 0xFF0284C7, 0xFFECFDF5, 0xFFFFFFFF, 0xFF064E3B,
            0xFF34D399, 0xFFA78BFA, 0xFF38BDF8, 0xFF050B14, 0xFF0E1B2A, 0xFFECFDF5,
            SurfaceMaterialKind.LIQUID_GLASS, 22f, 1.2f, 0.62f, 6f, 0.04f, 0.36f,
            glassEnabled = true, glassOpacity = 0.76f, blurIntensity = 22f, refraction = 0.42f,
            chromaticAberration = 0.22f, specular = 0.68f, frost = 0.32f,
            ShaderBackdropPreset.AURORA, MotionPreset.WAVE,
            AppFontOption.VAZIRMATN, IconPackKind.TWO_TONE, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 34. Ocean
        StylePresetSpec(
            UiStylePreset.OCEAN, ThemeMode.AUTO,
            0xFF0284C7, 0xFF0D9488, 0xFF1D4ED8, 0xFFE6F4FA, 0xFFFFFFFF, 0xFF082F49,
            0xFF38BDF8, 0xFF2DD4BF, 0xFF60A5FA, 0xFF04111F, 0xFF0C2238, 0xFFE0F2FE,
            SurfaceMaterialKind.LIQUID_GLASS, 24f, 1.2f, 0.60f, 5f, 0.04f, 0.32f,
            glassEnabled = true, glassOpacity = 0.78f, blurIntensity = 20f, refraction = 0.50f,
            chromaticAberration = 0.16f, specular = 0.72f, frost = 0.25f,
            ShaderBackdropPreset.WATER_RIPPLE, MotionPreset.WAVE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL
        ),
        // 35. Nature
        StylePresetSpec(
            UiStylePreset.NATURE, ThemeMode.LIGHT,
            0xFF2F6F4E, 0xFF7A8B5E, 0xFFB07D4F, 0xFFF3F6F1, 0xFFFCFDFA, 0xFF1A291F,
            0xFF81C784, 0xFFAED581, 0xFFD4A373, 0xFF0F1711, 0xFF18241B, 0xFFECF3EC,
            SurfaceMaterialKind.MICA, 20f, 0.9f, 0.45f, 2f, 0.10f, 0.18f,
            glassEnabled = false, glassOpacity = 0.94f, blurIntensity = 8f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.18f, frost = 0.2f,
            ShaderBackdropPreset.ORGANIC_SHAPES, MotionPreset.FLOATING,
            AppFontOption.NOTO_NASKH, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.TONAL, CardVariant.FLAT_TONAL, NavBarVariant.MATERIAL_BAR
        ),
        // 36. Cinematic
        StylePresetSpec(
            UiStylePreset.CINEMATIC, ThemeMode.DARK,
            0xFF0F766E, 0xFFD97706, 0xFFBE123C, 0xFFF7F5F2, 0xFFFFFFFF, 0xFF1C1917,
            0xFF2DD4BF, 0xFFF59E0B, 0xFFFB7185, 0xFF0A0A0D, 0xFF15161D, 0xFFF5F5F4,
            SurfaceMaterialKind.FROSTED, 14f, 1.0f, 0.55f, 6f, 0.24f, 0.48f,
            glassEnabled = true, glassOpacity = 0.84f, blurIntensity = 18f, refraction = 0.20f,
            chromaticAberration = 0.12f, specular = 0.45f, frost = 0.30f,
            ShaderBackdropPreset.NEBULA, MotionPreset.ZOOM,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.ELEVATED, NavBarVariant.MINIMAL_FLAT
        ),
        // 37. Industrial
        StylePresetSpec(
            UiStylePreset.INDUSTRIAL, ThemeMode.DARK,
            0xFFEA580C, 0xFF475569, 0xFF64748B, 0xFFE5E7EB, 0xFFF9FAFB, 0xFF111827,
            0xFFF97316, 0xFF94A3B8, 0xFFCBD5E1, 0xFF111315, 0xFF1D2126, 0xFFF3F4F6,
            SurfaceMaterialKind.METALLIC, 6f, 1.4f, 0.78f, 2f, 0.25f, 0.35f,
            glassEnabled = false, glassOpacity = 1.0f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.35f, frost = 0f,
            ShaderBackdropPreset.CIRCUIT_BOARD, MotionPreset.SLIDE,
            AppFontOption.JETBRAINS_MONO, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.OUTLINED, NavBarVariant.HUD_DOCK
        ),
        // 38. Terminal Style
        StylePresetSpec(
            UiStylePreset.TERMINAL_STYLE, ThemeMode.DARK,
            0xFF15803D, 0xFF065F46, 0xFF16A34A, 0xFFF0FDF4, 0xFFFFFFFF, 0xFF052E16,
            0xFF22C55E, 0xFF4ADE80, 0xFF86EFAC, 0xFF020804, 0xFF07130A, 0xFF4ADE80,
            SurfaceMaterialKind.TERMINAL, 4f, 1.2f, 0.85f, 0f, 0.14f, 0.1f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.1f, frost = 0f,
            ShaderBackdropPreset.DIGITAL_RAIN, MotionPreset.KINETIC_TYPOGRAPHY,
            AppFontOption.JETBRAINS_MONO, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.HUD_DOCK,
            amoledBlack = true
        )
    ).associateBy { it.preset }

    fun specFor(preset: UiStylePreset): StylePresetSpec =
        allSpecs[preset] ?: allSpecs.getValue(UiStylePreset.MATERIAL_YOU)

    /**
     * Builds a complete UltimateProfile from one of the 38 independent style presets while
     * optionally preserving user preferences such as haptics, accessibility, or custom fonts.
     */
    fun applyPreset(
        base: UltimateProfile,
        preset: UiStylePreset,
        preserveThemeMode: Boolean = false
    ): UltimateProfile {
        val spec = specFor(preset)
        return base.copy(
            activeStylePreset = preset,
            themeMode = if (preserveThemeMode) base.themeMode else spec.defaultThemeMode,
            colors = base.colors.copy(
                useCustomColors = false,
                primaryHex = spec.darkPrimary,
                secondaryHex = spec.darkSecondary,
                accentHex = spec.darkTertiary,
                amoledPureBlack = spec.amoledBlack,
                gradientStops = listOf(spec.darkPrimary, spec.darkSecondary, spec.darkTertiary)
            ),
            material = base.material.copy(
                kind = spec.materialKind,
                elevationDp = spec.elevationDp,
                borderWidthDp = spec.borderWidthDp,
                borderOpacity = spec.borderOpacity,
                grainIntensity = spec.grainIntensity,
                shadowIntensity = spec.shadowIntensity,
                specularHighlight = spec.specular
            ),
            liquidGlass = base.liquidGlass.copy(
                enabled = spec.glassEnabled,
                opacity = spec.glassOpacity,
                blurIntensity = spec.blurIntensity,
                refractionStrength = spec.refraction,
                chromaticAberration = spec.chromaticAberration,
                specularIntensity = spec.specular,
                frostAmount = spec.frost
            ),
            animation = base.animation.copy(
                primaryPreset = spec.motionPreset,
                pageEnter = spec.motionPreset,
                shimmerEnabled = spec.shimmer,
                animatedBorderEnabled = spec.animatedBorder,
                glowPulseEnabled = spec.glowPulse,
                tilt3DEnabled = spec.tilt3D
            ),
            typography = base.typography.copy(
                fontOption = spec.fontOption
            ),
            layout = base.layout.copy(
                cornerRadiusDp = spec.cornerRadiusDp
            ),
            shader = base.shader.copy(
                backdropPreset = spec.shaderBackdrop,
                primaryShaderHex = spec.darkPrimary,
                secondaryShaderHex = spec.darkSecondary,
                tertiaryShaderHex = spec.darkTertiary
            ),
            components = base.components.copy(
                buttonVariant = spec.buttonVariant,
                cardVariant = spec.cardVariant,
                navBarVariant = spec.navBarVariant,
                controlCornerDp = (spec.cornerRadiusDp * 0.8f).coerceIn(0f, 28f)
            ),
            icons = base.icons.copy(
                packKind = spec.iconPack,
                visualStyle = spec.iconStyle
            )
        )
    }

    fun categories(): List<Pair<String, String>> = listOf(
        "همه" to "All",
        "شیشه‌ای" to "Glass",
        "نرم" to "Soft",
        "مدرن" to "Modern",
        "تیره" to "Dark",
        "علمی‌تخیلی" to "Sci-Fi",
        "هنری" to "Artistic",
        "صنعتی" to "Industrial",
        "طبیعت" to "Nature"
    )
}

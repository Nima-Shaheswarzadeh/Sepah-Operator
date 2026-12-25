package com.example.engine

import com.example.data.local.AppFontOption
import com.example.data.local.IconVisualStyle
import com.example.data.local.ThemeMode

/**
 * Full visual specification for each of the 13 curated UI Style Presets.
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
    val homeLayoutKind: HomeLayoutKind = HomeLayoutKind.LIST,
    val amoledBlack: Boolean = false,
    val shimmer: Boolean = false,
    val animatedBorder: Boolean = false,
    val glowPulse: Boolean = false,
    val defaultWallpaper: BuiltInWallpaper = BuiltInWallpaper.NONE,
    val defaultTexture: SurfaceTextureKind = SurfaceTextureKind.NONE
)

object ThemePresets {

    private val allSpecs: Map<UiStylePreset, StylePresetSpec> = listOf(
        // 1. شیشه مایع (Liquid Glass)
        StylePresetSpec(
            UiStylePreset.LIQUID_GLASS, ThemeMode.AUTO,
            0xFF007AFF, 0xFF0EA5E9, 0xFF8B5CF6, 0xFFEAF2FF, 0xFFFFFFFF, 0xFF0F172A,
            0xFF60A5FA, 0xFF38BDF8, 0xFFA78BFA, 0xFF070C17, 0xFF141E30, 0xFFF8FAFC,
            SurfaceMaterialKind.LIQUID_GLASS, 24f, 1.3f, 0.72f, 8f, 0.0f, 0.38f,
            glassEnabled = true, glassOpacity = 0.74f, blurIntensity = 22f, refraction = 0.68f,
            chromaticAberration = 0.40f, specular = 0.88f, frost = 0.22f,
            ShaderBackdropPreset.AURORA, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true,
            defaultWallpaper = BuiltInWallpaper.LIQUID_AURORA
        ),
        // 2. کریستالی (Crystal)
        StylePresetSpec(
            UiStylePreset.CRYSTAL, ThemeMode.LIGHT,
            0xFF0284C7, 0xFF06B6D4, 0xFF6366F1, 0xFFF0F9FF, 0xFFFFFFFF, 0xFF0C1A2A,
            0xFF38BDF8, 0xFF22D3EE, 0xFF818CF8, 0xFF050C18, 0xFF0F1D32, 0xFFF0F9FF,
            SurfaceMaterialKind.CRYSTAL, 16f, 1.25f, 0.85f, 7f, 0.0f, 0.32f,
            glassEnabled = true, glassOpacity = 0.66f, blurIntensity = 18f, refraction = 0.80f,
            chromaticAberration = 0.48f, specular = 0.96f, frost = 0.10f,
            ShaderBackdropPreset.LIGHT_RAYS, MotionPreset.SCALE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            defaultWallpaper = BuiltInWallpaper.CRYSTAL_PRISM,
            defaultTexture = SurfaceTextureKind.IRIDESCENT_FOIL
        ),
        // 3. شیشه بخار مات یخ‌زده (Frosted Ice Glass)
        StylePresetSpec(
            UiStylePreset.FROSTED_GLASS, ThemeMode.AUTO,
            0xFF3B82F6, 0xFF64748B, 0xFF94A3B8, 0xFFEFF4FA, 0xFFF8FAFF, 0xFF1E293B,
            0xFF93C5FD, 0xFF94A3B8, 0xFFCBD5E1, 0xFF0F172A, 0xFF1E293B, 0xFFF1F5F9,
            SurfaceMaterialKind.FROSTED, 22f, 1.1f, 0.56f, 5f, 0.08f, 0.28f,
            glassEnabled = true, glassOpacity = 0.86f, blurIntensity = 26f, refraction = 0.24f,
            chromaticAberration = 0.10f, specular = 0.50f, frost = 0.78f,
            ShaderBackdropPreset.FLOATING_ORBS, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.TONAL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            defaultWallpaper = BuiltInWallpaper.SUNSET_GLASS,
            defaultTexture = SurfaceTextureKind.FROSTED_MARBLE
        ),
        // 4. فلوئنت ویندوز ۱۱ (Fluent Windows 11)
        StylePresetSpec(
            UiStylePreset.FLUENT_DESIGN, ThemeMode.AUTO,
            0xFF0067C0, 0xFF0078D4, 0xFF5C2D91, 0xFFF3F3F3, 0xFFFFFFFF, 0xFF1B1B1B,
            0xFF60CDFF, 0xFF4CC2FF, 0xFFB4A0FF, 0xFF1C1C1C, 0xFF282828, 0xFFF5F5F5,
            SurfaceMaterialKind.MICA, 12f, 0.9f, 0.45f, 3f, 0.06f, 0.24f,
            glassEnabled = false, glassOpacity = 0.92f, blurIntensity = 16f, refraction = 0.12f,
            chromaticAberration = 0.04f, specular = 0.36f, frost = 0.35f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SLIDE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.OUTLINED, NavBarVariant.MATERIAL_BAR
        ),
        // 5. اکریلیک بافت‌دار (Textured Acrylic)
        StylePresetSpec(
            UiStylePreset.ACRYLIC, ThemeMode.AUTO,
            0xFF2563EB, 0xFF0D9488, 0xFF6366F1, 0xFFEDF2F7, 0xFFFFFFFF, 0xFF0F172A,
            0xFF60A5FA, 0xFF2DD4BF, 0xFF818CF8, 0xFF0F131B, 0xFF1B2230, 0xFFF1F5F9,
            SurfaceMaterialKind.ACRYLIC, 16f, 1.0f, 0.52f, 4f, 0.42f, 0.26f,
            glassEnabled = false, glassOpacity = 0.84f, blurIntensity = 22f, refraction = 0.18f,
            chromaticAberration = 0.08f, specular = 0.42f, frost = 0.48f,
            ShaderBackdropPreset.NOISE, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.TONAL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            defaultWallpaper = BuiltInWallpaper.OBSIDIAN_SILK,
            defaultTexture = SurfaceTextureKind.FROSTED_MARBLE
        ),
        // 6. متریال یو (Material You — Default)
        StylePresetSpec(
            UiStylePreset.MATERIAL_YOU, ThemeMode.AUTO,
            0xFF1A73E8, 0xFF00897B, 0xFF5856D6, 0xFFF6F8FB, 0xFFFFFFFF, 0xFF111418,
            0xFF8AB4F8, 0xFF80CBC4, 0xFFB8B6FF, 0xFF0E1117, 0xFF181D27, 0xFFF2F4F8,
            SurfaceMaterialKind.STANDARD, 20f, 0.8f, 0.40f, 2f, 0.0f, 0.18f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.10f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.FILLED, CardVariant.ELEVATED, NavBarVariant.MATERIAL_BAR
        ),
        // 7. بنتو (Bento)
        StylePresetSpec(
            UiStylePreset.BENTO_UI, ThemeMode.AUTO,
            0xFF0F172A, 0xFF2563EB, 0xFF10B981, 0xFFF1F5F9, 0xFFFFFFFF, 0xFF0F172A,
            0xFF60A5FA, 0xFF34D399, 0xFFFBBF24, 0xFF0A0D12, 0xFF141922, 0xFFF8FAFC,
            SurfaceMaterialKind.BENTO, 22f, 1.2f, 0.55f, 2f, 0.0f, 0.18f,
            glassEnabled = false, glassOpacity = 0.96f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.25f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.STAGGER,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.OUTLINED, NavBarVariant.FLOATING_GLASS_PILL,
            homeLayoutKind = HomeLayoutKind.BENTO
        ),
        // 8. تیتانیوم (Titanium)
        StylePresetSpec(
            UiStylePreset.TITANIUM, ThemeMode.DARK,
            0xFF475569, 0xFF64748B, 0xFF0EA5E9, 0xFFE2E8F0, 0xFFF1F5F9, 0xFF0F172A,
            0xFFD4D4D8, 0xFFA1A1AA, 0xFF38BDF8, 0xFF141619, 0xFF22262C, 0xFFF4F4F5,
            SurfaceMaterialKind.TITANIUM, 14f, 1.2f, 0.65f, 6f, 0.14f, 0.42f,
            glassEnabled = false, glassOpacity = 0.95f, blurIntensity = 4f, refraction = 0.08f,
            chromaticAberration = 0.0f, specular = 0.72f, frost = 0.05f,
            ShaderBackdropPreset.METALLIC_SURFACE, MotionPreset.SLIDE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.FILLED, CardVariant.OUTLINED, NavBarVariant.HUD_DOCK,
            defaultWallpaper = BuiltInWallpaper.OBSIDIAN_SILK,
            defaultTexture = SurfaceTextureKind.BRUSHED_TITANIUM
        ),
        // 9. نولل (NullUi — zero-noise hairline obsidian minimalism)
        StylePresetSpec(
            UiStylePreset.NULL_UI, ThemeMode.DARK,
            0xFF111111, 0xFF52525B, 0xFF0A0A0A, 0xFFFAFAFA, 0xFFFFFFFF, 0xFF09090B,
            0xFFE4E4E7, 0xFFA1A1AA, 0xFF71717A, 0xFF000000, 0xFF0B0B0D, 0xFFFAFAFA,
            SurfaceMaterialKind.NULL_MINIMAL, 10f, 0.85f, 0.72f, 0f, 0.0f, 0.0f,
            glassEnabled = false, glassOpacity = 0.98f, blurIntensity = 0f, refraction = 0f,
            chromaticAberration = 0f, specular = 0.08f, frost = 0f,
            ShaderBackdropPreset.SYSTEM_CLEAN, MotionPreset.FADE,
            AppFontOption.VAZIRMATN, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, NavBarVariant.MINIMAL_FLAT,
            amoledBlack = true
        ),
        // 10. Glass HQ (screenshot: milky silver board, dark & crystal glass cards, rainbow prism corners, spring physics)
        StylePresetSpec(
            UiStylePreset.GLASS_HQ, ThemeMode.LIGHT,
            0xFF18181B, 0xFF06B6D4, 0xFFEC4899, 0xFFE5EAF0, 0xFFF8FAFC, 0xFF0F172A,
            0xFFE2E8F0, 0xFF22D3EE, 0xFFF472B6, 0xFF0E1118, 0xFF1A202C, 0xFFF8FAFC,
            SurfaceMaterialKind.GLASS_HQ_PRISM, 22f, 1.5f, 0.82f, 9f, 0.03f, 0.34f,
            glassEnabled = true, glassOpacity = 0.72f, blurIntensity = 20f, refraction = 0.76f,
            chromaticAberration = 0.82f, specular = 0.92f, frost = 0.25f,
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true,
            defaultWallpaper = BuiltInWallpaper.MILKY_STUDIO,
            defaultTexture = SurfaceTextureKind.IRIDESCENT_FOIL
        ),
        // 11. LiquidGL (screenshot: refractive optical blue lens floating over vibrant fluid blue waves)
        StylePresetSpec(
            UiStylePreset.LIQUID_GL, ThemeMode.LIGHT,
            0xFF0B5CFF, 0xFF00B4D8, 0xFF60A5FA, 0xFFD9EBFF, 0xFFFFFFFF, 0xFF071A38,
            0xFF3B82F6, 0xFF38BDF8, 0xFF93C5FD, 0xFF031026, 0xFF0D254D, 0xFFF0F7FF,
            SurfaceMaterialKind.LIQUID_GL_LENS, 28f, 1.6f, 0.86f, 10f, 0.0f, 0.42f,
            glassEnabled = true, glassOpacity = 0.62f, blurIntensity = 24f, refraction = 0.92f,
            chromaticAberration = 0.56f, specular = 0.96f, frost = 0.14f,
            ShaderBackdropPreset.LIQUID_WAVES, MotionPreset.LIQUID_MOTION,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.GLASS, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true,
            defaultWallpaper = BuiltInWallpaper.AZURE_WAVES
        ),
        // 12. Vitro (screenshot: deep electric blue/cyan/purple shader glassmorphism dashboard slabs)
        StylePresetSpec(
            UiStylePreset.VITRO, ThemeMode.DARK,
            0xFF2563EB, 0xFF06B6D4, 0xFFA855F7, 0xFFE8EDFF, 0xFFFFFFFF, 0xFF0B1120,
            0xFF38BDF8, 0xFF60A5FA, 0xFFC084FC, 0xFF06081F, 0xFF101942, 0xFFF5F8FF,
            SurfaceMaterialKind.VITRO_SHADER, 22f, 1.4f, 0.78f, 10f, 0.04f, 0.45f,
            glassEnabled = true, glassOpacity = 0.68f, blurIntensity = 24f, refraction = 0.72f,
            chromaticAberration = 0.62f, specular = 0.88f, frost = 0.22f,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT, MotionPreset.SCALE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, NavBarVariant.FLOATING_GLASS_PILL,
            animatedBorder = true,
            defaultWallpaper = BuiltInWallpaper.VITRO_CYBER,
            defaultTexture = SurfaceTextureKind.CARBON_WEAVE
        ),
        // 13. Android Liquid Glass (screenshot: real translucent pill buttons & tab bar with refraction height/amount/dispersion)
        StylePresetSpec(
            UiStylePreset.ANDROID_LIQUID_GLASS, ThemeMode.AUTO,
            0xFF007AFF, 0xFF34C759, 0xFF5856D6, 0xFFE6EEF8, 0xFFFFFFFF, 0xFF0E1624,
            0xFF5AC8FA, 0xFF30D158, 0xFFBF5AF2, 0xFF080D16, 0xFF141E2F, 0xFFF5F9FF,
            SurfaceMaterialKind.ANDROID_LIQUID_OPTICS, 26f, 1.35f, 0.84f, 8f, 0.0f, 0.36f,
            glassEnabled = true, glassOpacity = 0.64f, blurIntensity = 22f, refraction = 0.86f,
            chromaticAberration = 0.68f, specular = 0.94f, frost = 0.16f,
            ShaderBackdropPreset.WATER_RIPPLE, MotionPreset.SPRING,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL,
            ButtonVariant.PILL, CardVariant.GLASS, NavBarVariant.FLOATING_GLASS_PILL,
            shimmer = true,
            defaultWallpaper = BuiltInWallpaper.EMERALD_GLASS
        )
    ).associateBy { it.preset }

    fun specFor(preset: UiStylePreset): StylePresetSpec =
        allSpecs[preset] ?: allSpecs.getValue(UiStylePreset.MATERIAL_YOU)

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
                specularHighlight = spec.specular,
                surfaceTexture = spec.defaultTexture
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
                glowPulseEnabled = spec.glowPulse
            ),
            typography = base.typography.copy(
                fontOption = spec.fontOption
            ),
            layout = base.layout.copy(
                cornerRadiusDp = spec.cornerRadiusDp,
                homeLayoutKind = spec.homeLayoutKind
            ),
            shader = base.shader.copy(
                backdropPreset = spec.shaderBackdrop,
                primaryShaderHex = spec.darkPrimary,
                secondaryShaderHex = spec.darkSecondary,
                tertiaryShaderHex = spec.darkTertiary,
                builtInWallpaper = spec.defaultWallpaper
            ),
            components = base.components.copy(
                buttonVariant = spec.buttonVariant,
                cardVariant = spec.cardVariant,
                navBarVariant = spec.navBarVariant,
                controlCornerDp = (spec.cornerRadiusDp * 0.85f).coerceIn(6f, 30f)
            ),
            icons = base.icons.copy(
                packKind = spec.iconPack,
                visualStyle = spec.iconStyle
            )
        )
    }
}

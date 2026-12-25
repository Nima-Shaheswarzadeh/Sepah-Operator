package com.example

import com.example.engine.AccessibilityEngineConfig
import com.example.engine.ColorEngine
import com.example.engine.DeviceCapabilities
import com.example.engine.MotionPreset
import com.example.engine.PerformanceEngineConfig
import com.example.engine.PerformanceMonitor
import com.example.engine.PerformanceProfile
import com.example.engine.ShaderBackdropPreset
import com.example.engine.SurfaceMaterialKind
import com.example.engine.ThemePresets
import com.example.engine.UiStylePreset
import com.example.engine.UltimateProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineUnitTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun all13StylePresetsHaveValidSpecsAndApplyCleanly() {
        assertEquals(13, UiStylePreset.entries.size)
        assertEquals("کریستالی", UiStylePreset.CRYSTAL.titleFa)
        val base = UltimateProfile()
        for (preset in UiStylePreset.entries) {
            val spec = ThemePresets.specFor(preset)
            assertEquals(preset, spec.preset)
            val applied = ThemePresets.applyPreset(base, preset)
            assertEquals(preset, applied.activeStylePreset)
            assertEquals(spec.materialKind, applied.material.kind)
            assertEquals(spec.shaderBackdrop, applied.shader.backdropPreset)
            assertEquals(spec.motionPreset, applied.animation.primaryPreset)
        }
    }

    @Test
    fun requiredCountsForMaterialsShadersAndMotion() {
        assertEquals(14, SurfaceMaterialKind.entries.size)
        assertEquals(26, ShaderBackdropPreset.entries.size)
        assertEquals(33, MotionPreset.entries.size)
        assertEquals(9, com.example.engine.BuiltInWallpaper.entries.size)
        assertEquals(5, com.example.engine.SurfaceTextureKind.entries.size)
        com.example.engine.BuiltInWallpaper.entries.forEach { wp ->
            if (wp != com.example.engine.BuiltInWallpaper.NONE) {
                assertNotNull("Wallpaper $wp missing drawable", wp.drawableRes)
            }
        }
        com.example.engine.SurfaceTextureKind.entries.forEach { tex ->
            if (tex != com.example.engine.SurfaceTextureKind.NONE) {
                assertNotNull("Texture $tex missing drawable", tex.drawableRes)
            }
        }
    }

    @Test
    fun colorEngineConversionsAndWcagContrastWork() {
        val sample = 0xFF1A73E8L
        assertEquals("#1A73E8", ColorEngine.toHexString(sample))
        assertEquals(sample, ColorEngine.parseHexColor("#1A73E8"))
        val (r, g, b) = ColorEngine.toRgb(sample)
        assertEquals(sample, ColorEngine.fromRgb(r, g, b))

        val (h, s, v) = ColorEngine.toHsv(sample)
        val fromHsv = ColorEngine.fromHsv(h, s, v)
        val (r2, g2, b2) = ColorEngine.toRgb(fromHsv)
        assertTrue(kotlin.math.abs(r - r2) <= 2)
        assertTrue(kotlin.math.abs(g - g2) <= 2)
        assertTrue(kotlin.math.abs(b - b2) <= 2)

        val (hh, hs, hl) = ColorEngine.toHsl(sample)
        assertNotNull(ColorEngine.fromHsl(hh, hs, hl))

        val bwRatio = ColorEngine.contrastRatio(0xFF000000L, 0xFFFFFFFFL)
        assertTrue("Black/white contrast should be ~21:1, got $bwRatio", bwRatio > 20.5f)
        val sameRatio = ColorEngine.contrastRatio(0xFF777777L, 0xFF777777L)
        assertEquals(1.0f, sameRatio, 0.01f)
    }

    @Test
    fun ultimateProfileJsonRoundtripPreservesState() {
        val profile = ThemePresets.applyPreset(UltimateProfile(), UiStylePreset.VITRO).copy(
            schemaVersion = 1,
            colors = UltimateProfile().colors.copy(useCustomColors = true, primaryHex = 0xFFFF0080L, amoledPureBlack = true)
        )
        val encoded = json.encodeToString(profile)
        val decoded = json.decodeFromString<UltimateProfile>(encoded)
        assertEquals(profile.activeStylePreset, decoded.activeStylePreset)
        assertEquals(profile.colors.primaryHex, decoded.colors.primaryHex)
        assertTrue(decoded.colors.amoledPureBlack)
        assertEquals(profile.material.kind, decoded.material.kind)
    }

    @Test
    fun performanceMonitorEnforcesLimitsAndFlags() {
        val capsApi34 = DeviceCapabilities(34, true, true, 120f, 512, false, "Test")
        val capsApi30 = DeviceCapabilities(30, false, false, 60f, 256, true, "Old")

        assertTrue(PerformanceMonitor.shouldRunAgsl(PerformanceEngineConfig(PerformanceProfile.BALANCED, agslShadersEnabled = true), capsApi34))
        assertFalse(PerformanceMonitor.shouldRunAgsl(PerformanceEngineConfig(PerformanceProfile.BATTERY_SAVER, agslShadersEnabled = true), capsApi34))
        assertFalse(PerformanceMonitor.shouldRunAgsl(PerformanceEngineConfig(PerformanceProfile.ULTRA, agslShadersEnabled = true), capsApi30))

        assertEquals(8, PerformanceMonitor.effectiveParticleLimit(PerformanceEngineConfig(PerformanceProfile.BATTERY_SAVER), 60, false))
        assertEquals(16, PerformanceMonitor.effectiveParticleLimit(PerformanceEngineConfig(PerformanceProfile.ADAPTIVE), 60, true))

        assertFalse(
            PerformanceMonitor.shouldAnimateContinuously(
                PerformanceEngineConfig(pauseWhenBackgrounded = true),
                AccessibilityEngineConfig(reducedMotion = false),
                isForeground = false
            )
        )
        assertFalse(
            PerformanceMonitor.shouldAnimateContinuously(
                PerformanceEngineConfig(),
                AccessibilityEngineConfig(reducedMotion = true),
                isForeground = true
            )
        )
    }

    @Test
    fun smartDesignAssistantDetectsLowContrast() {
        val badProfile = UltimateProfile().copy(
            colors = UltimateProfile().colors.copy(
                useCustomColors = true,
                backgroundHex = 0xFF888888L,
                textHex = 0xFF999999L
            )
        )
        val issues = ColorEngine.analyzeDesign(badProfile, isDark = false, apiLevel = 34, isLowRam = false)
        assertTrue(issues.any { it.isWarning })
    }

    @Test
    fun designEngine2CatalogCountsAndMigrations() {
        assertEquals(20, com.example.design.tokens.DesignFamily.entries.size)
        assertEquals(8, com.example.design.tokens.SwitchVariant.entries.size)
        assertEquals(8, com.example.design.tokens.SliderVariant.entries.size)
        assertEquals(8, com.example.design.tokens.NavDockVariant.entries.size)
        assertEquals(5, com.example.design.tokens.ShapeGrammar.entries.size)
        assertEquals(3, com.example.design.tokens.StudioLevel.entries.size)

        val base = UltimateProfile()
        for (fam in com.example.design.tokens.DesignFamily.entries) {
            val spec = com.example.design.tokens.DesignFamilies.specFor(fam)
            assertEquals(fam, spec.family)
            val applied = com.example.design.tokens.DesignFamilies.applyFamily(base, fam)
            assertEquals(fam, applied.designFamily)
            assertEquals(spec.switchVariant, applied.components.switchVariant)
            assertEquals(spec.sliderVariant, applied.components.sliderVariant)
            assertEquals(spec.navDockVariant, applied.components.navDockVariant)
            assertEquals(spec.shapeGrammar, applied.components.shapeGrammar)
        }

        // Verify migration from all 13 legacy presets
        for (preset in UiStylePreset.entries) {
            val migrated = com.example.design.tokens.DesignFamilies.migrateFromPreset(preset)
            assertNotNull(migrated)
        }

        // Honest RendererTier capability probe
        assertEquals(
            com.example.design.core.RendererTier.REAL_OPTICAL_AGSL_BACKDROP,
            com.example.design.core.probeRendererTier(34, true, PerformanceProfile.BALANCED)
        )
        assertEquals(
            com.example.design.core.RendererTier.RENDER_EFFECT_BLUR_BACKDROP,
            com.example.design.core.probeRendererTier(31, true, PerformanceProfile.BALANCED)
        )
        assertEquals(
            com.example.design.core.RendererTier.COMPAT_FROSTED_FALLBACK,
            com.example.design.core.probeRendererTier(29, true, PerformanceProfile.BALANCED)
        )
        assertEquals(
            com.example.design.core.RendererTier.COMPAT_FROSTED_FALLBACK,
            com.example.design.core.probeRendererTier(35, true, PerformanceProfile.BATTERY_SAVER)
        )
    }

    @Test
    fun v22VisualAssetsAndDistinctShadersPreserved() {
        val agslPresets = ShaderBackdropPreset.entries.filter { it.usesAgslOnApi33 }
        assertTrue("Expected >= 10 AGSL shaders, found ${agslPresets.size}", agslPresets.size >= 10)
        assertEquals(9, com.example.engine.BuiltInWallpaper.entries.size)
        assertEquals(5, com.example.engine.SurfaceTextureKind.entries.size)
        assertTrue(UltimateProfile().shader.wallpaperKenBurns)
    }
}

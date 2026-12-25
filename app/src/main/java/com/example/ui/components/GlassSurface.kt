package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.IconVisualStyle
import com.example.engine.AgslShaders
import com.example.engine.PerformanceMonitor
import com.example.engine.ShaderBackdropHost
import com.example.engine.SurfaceMaterialKind
import com.example.engine.bayganAnimatedBeam
import com.example.engine.bayganMagneticTouch
import com.example.engine.bayganShimmerOverlay
import com.example.engine.bayganTilt3D
import com.example.engine.rememberDeviceTilt
import com.example.engine.rememberProceduralNoiseBrush
import com.example.ui.theme.LocalDeviceCapabilities
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DynamicAppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val profile = LocalUltimateProfile.current
    val capabilities = LocalDeviceCapabilities.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize()) {
        ShaderBackdropHost(
            profile = profile,
            capabilities = capabilities,
            isDark = isDark,
            modifier = Modifier.fillMaxSize()
        )
        CompositionLocalProvider(LocalContentColor provides colors.onBackground) {
            content()
        }
    }
}

/**
 * Central Baygan surface renderer covering all 20 SurfaceMaterialKind recipes including:
 * Liquid Glass (real API 33+ AGSL RuntimeShader optics + Canvas fallback), Crystal, Frosted,
 * Glassmorphism, Neumorphism, Soft UI, Acrylic noise grain, Mica, Mica Alt, Claymorphism,
 * Brutalist, Neo-Brutalist hard offset, Carbon Fiber weave, Metallic brushed aluminum,
 * Holographic prism rim, HUD corner brackets, Terminal phosphor frame, AMOLED outline, and Pixel 0dp.
 */
@Composable
fun BayganSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val profile = LocalUltimateProfile.current
    val capabilities = LocalDeviceCapabilities.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme

    val mat = profile.material
    val glass = profile.liquidGlass
    val anim = profile.animation
    val cornerDp = when (mat.kind) {
        SurfaceMaterialKind.PIXEL_FRAME -> 0f
        SurfaceMaterialKind.BRUTALIST -> profile.layout.cornerRadiusDp.coerceAtMost(4f)
        SurfaceMaterialKind.NEO_BRUTALIST -> profile.layout.cornerRadiusDp.coerceAtMost(10f)
        SurfaceMaterialKind.HUD_FRAME, SurfaceMaterialKind.TERMINAL -> profile.layout.cornerRadiusDp.coerceAtMost(8f)
        else -> profile.layout.cornerRadiusDp.coerceIn(0f, 36f)
    }
    val resolvedShape = shape ?: RoundedCornerShape(cornerDp.dp)

    val interactionMod = modifier
        .bayganTilt3D(anim.tilt3DEnabled && !profile.accessibility.reducedMotion)
        .bayganMagneticTouch(anim.magneticEnabled && onClick != null && !profile.accessibility.reducedMotion)
        .bayganShimmerOverlay(anim.shimmerEnabled && !profile.accessibility.reducedMotion)
        .bayganAnimatedBeam(
            enabled = anim.animatedBorderEnabled && !profile.accessibility.reducedMotion,
            primary = colors.primary,
            secondary = colors.tertiary
        )

    // Fast native path for standard Material 3 / Clean cards
    if (mat.kind == SurfaceMaterialKind.STANDARD && !glass.enabled) {
        val bg = if (elevated) colors.surfaceContainerHigh else colors.surfaceContainerLow
        Surface(
            modifier = interactionMod
                .clip(resolvedShape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = resolvedShape,
            color = bg,
            contentColor = colors.onSurface,
            tonalElevation = if (elevated) 3.dp else 1.dp,
            shadowElevation = if (elevated) mat.elevationDp.dp else 0.dp,
            border = BorderStroke(
                width = mat.borderWidthDp.coerceAtLeast(0.4f).dp,
                color = colors.outlineVariant.copy(alpha = mat.borderOpacity.coerceIn(0.15f, 0.9f))
            )
        ) {
            Box(content = content)
        }
        return
    }

    val resolvedContentColor = colors.onSurface
    val baseSurface = colors.surface
    val alpha = glass.opacity.coerceIn(0.38f, 0.96f)
    val useNoise = mat.kind == SurfaceMaterialKind.ACRYLIC || mat.grainIntensity > 0.25f
    val noiseBrush = if (useNoise) rememberProceduralNoiseBrush(isDark, mat.grainIntensity.coerceAtLeast(0.18f), 42) else null

    val useLiquidOverlay = (glass.enabled && glass.applyToCards) ||
        mat.kind == SurfaceMaterialKind.LIQUID_GLASS ||
        mat.kind == SurfaceMaterialKind.CRYSTAL

    val tilt by rememberDeviceTilt(
        enabled = useLiquidOverlay && glass.gyroscopeReactive && !profile.accessibility.reducedMotion &&
            capabilities.supportsAgslShaders
    )

    val runAgslGlass = useLiquidOverlay &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        PerformanceMonitor.shouldRunAgsl(profile.performance, capabilities)

    val fillBrush: Brush
    val borderBrush: Brush
    val borderWidth: Dp
    val shadowElev: Dp

    when (mat.kind) {
        SurfaceMaterialKind.LIQUID_GLASS, SurfaceMaterialKind.CRYSTAL -> {
            val tint = Color(glass.glassTintHex)
            val topTint = lerp(if (isDark) Color(0xFF1F2B42) else Color.White, tint, glass.tintAmount)
            val midTint = lerp(baseSurface, colors.primaryContainer, if (isDark) 0.22f else 0.14f)
            val botTint = lerp(baseSurface, tint, glass.tintAmount * 0.6f)
            fillBrush = Brush.linearGradient(
                listOf(
                    topTint.copy(alpha = (alpha * 0.80f).coerceIn(0.38f, 0.88f)),
                    midTint.copy(alpha = (alpha * 0.62f).coerceIn(0.32f, 0.78f)),
                    botTint.copy(alpha = (alpha * 0.76f).coerceIn(0.36f, 0.85f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = (if (isDark) 0.60f else 0.96f) * glass.edgeLighting.coerceIn(0.4f, 1f)),
                    colors.primary.copy(alpha = 0.48f),
                    colors.tertiary.copy(alpha = 0.35f * glass.chromaticAberration.coerceAtLeast(0.4f)),
                    Color.White.copy(alpha = if (isDark) 0.30f else 0.78f)
                )
            )
            borderWidth = mat.borderWidthDp.coerceIn(0.8f, 2.4f).dp
            shadowElev = if (elevated) (mat.elevationDp + 4f).dp else mat.elevationDp.dp
        }

        SurfaceMaterialKind.FROSTED, SurfaceMaterialKind.GLASSMORPHISM -> {
            val mistCore = if (isDark) lerp(baseSurface, Color(0xFF28344B), 0.35f) else Color(0xFFF9FBFF)
            val mistEdge = lerp(mistCore, colors.primaryContainer, 0.18f)
            fillBrush = Brush.verticalGradient(
                listOf(
                    mistCore.copy(alpha = (alpha + glass.frostAmount * 0.25f).coerceIn(0.55f, 0.93f)),
                    mistEdge.copy(alpha = (alpha + glass.frostAmount * 0.18f).coerceIn(0.50f, 0.90f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.38f else 0.90f),
                    colors.primary.copy(alpha = 0.28f)
                )
            )
            borderWidth = mat.borderWidthDp.coerceAtLeast(0.8f).dp
            shadowElev = if (elevated) 7.dp else 3.dp
        }

        SurfaceMaterialKind.NEUMORPHISM, SurfaceMaterialKind.SOFT_UI, SurfaceMaterialKind.CLAY -> {
            val top = lerp(colors.background, Color.White, if (isDark) 0.08f else 0.55f)
            val bot = lerp(colors.background, Color.Black, if (isDark) 0.12f else 0.04f)
            fillBrush = Brush.linearGradient(listOf(top, bot))
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.14f else 0.85f),
                    colors.outlineVariant.copy(alpha = 0.35f)
                )
            )
            borderWidth = if (mat.kind == SurfaceMaterialKind.CLAY) 1.5.dp else 1.0.dp
            shadowElev = if (elevated) 10.dp else 6.dp
        }

        SurfaceMaterialKind.ACRYLIC, SurfaceMaterialKind.MICA, SurfaceMaterialKind.MICA_ALT -> {
            val tintMix = if (mat.kind == SurfaceMaterialKind.MICA_ALT) colors.tertiaryContainer else colors.primaryContainer
            val tinted = lerp(baseSurface, tintMix, if (isDark) 0.22f else 0.14f)
            fillBrush = Brush.verticalGradient(
                listOf(tinted.copy(alpha = (alpha + 0.12f).coerceAtMost(0.96f)), baseSurface.copy(alpha = alpha.coerceAtLeast(0.75f)))
            )
            borderBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.24f else 0.82f),
                    colors.outlineVariant.copy(alpha = 0.42f)
                )
            )
            borderWidth = mat.borderWidthDp.coerceAtLeast(0.8f).dp
            shadowElev = if (elevated) 5.dp else 1.dp
        }

        SurfaceMaterialKind.BRUTALIST, SurfaceMaterialKind.NEO_BRUTALIST, SurfaceMaterialKind.PIXEL_FRAME -> {
            val blockBg = if (elevated) lerp(baseSurface, colors.primaryContainer, 0.25f) else baseSurface
            fillBrush = Brush.verticalGradient(listOf(blockBg, blockBg))
            val ink = if (mat.kind == SurfaceMaterialKind.PIXEL_FRAME) colors.primary else colors.onBackground
            borderBrush = Brush.verticalGradient(listOf(ink, ink))
            borderWidth = mat.borderWidthDp.coerceIn(2.0f, 3.5f).dp
            shadowElev = 0.dp
        }

        SurfaceMaterialKind.CARBON_FIBER -> {
            fillBrush = Brush.linearGradient(listOf(Color(0xFF14161B), Color(0xFF1F232A), Color(0xFF101216)))
            borderBrush = Brush.linearGradient(listOf(colors.primary.copy(alpha = 0.55f), Color.White.copy(alpha = 0.18f)))
            borderWidth = 1.dp
            shadowElev = if (elevated) 6.dp else 2.dp
        }

        SurfaceMaterialKind.METALLIC -> {
            fillBrush = Brush.linearGradient(
                listOf(
                    lerp(baseSurface, Color.White, if (isDark) 0.10f else 0.35f),
                    lerp(baseSurface, Color.Black, if (isDark) 0.08f else 0.08f),
                    lerp(baseSurface, Color.White, if (isDark) 0.06f else 0.25f)
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = if (isDark) 0.45f else 0.90f), colors.outline.copy(alpha = 0.45f))
            )
            borderWidth = 1.1.dp
            shadowElev = if (elevated) 6.dp else 2.dp
        }

        SurfaceMaterialKind.HOLOGRAPHIC -> {
            fillBrush = Brush.linearGradient(
                listOf(
                    baseSurface.copy(alpha = 0.80f),
                    lerp(baseSurface, colors.primaryContainer, 0.22f).copy(alpha = 0.72f),
                    lerp(baseSurface, colors.tertiaryContainer, 0.22f).copy(alpha = 0.80f)
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(Color(0xFF00F5D4), Color(0xFFFF79C6), Color(0xFF818CF8), Color(0xFF38BDF8))
            )
            borderWidth = 1.5.dp
            shadowElev = if (elevated) 8.dp else 3.dp
        }

        SurfaceMaterialKind.HUD_FRAME, SurfaceMaterialKind.TERMINAL, SurfaceMaterialKind.AMOLED_OUTLINE -> {
            val bg = if (mat.kind == SurfaceMaterialKind.TERMINAL) Color(0xFF051109) else baseSurface.copy(alpha = 0.92f)
            fillBrush = Brush.verticalGradient(listOf(bg, bg))
            borderBrush = Brush.linearGradient(
                listOf(colors.primary.copy(alpha = 0.75f), colors.secondary.copy(alpha = 0.45f))
            )
            borderWidth = 1.1.dp
            shadowElev = 0.dp
        }

        SurfaceMaterialKind.STANDARD -> {
            fillBrush = Brush.verticalGradient(listOf(baseSurface, baseSurface))
            borderBrush = Brush.verticalGradient(listOf(colors.outlineVariant, colors.outlineVariant))
            borderWidth = 0.8.dp
            shadowElev = 1.dp
        }
    }

    val hardOffset = mat.kind == SurfaceMaterialKind.NEO_BRUTALIST
    val hudBrackets = mat.kind == SurfaceMaterialKind.HUD_FRAME
    val carbonWeave = mat.kind == SurfaceMaterialKind.CARBON_FIBER

    val neoShadowMod = if (hardOffset) {
        Modifier.drawWithCache {
            val ox = 4.dp.toPx()
            val oy = 4.dp.toPx()
            val cr = CornerRadius(cornerDp.dp.toPx(), cornerDp.dp.toPx())
            val ink = colors.onBackground
            onDrawBehind {
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(ox, oy),
                    size = size,
                    cornerRadius = cr
                )
            }
        }
    } else Modifier

    Box(
        modifier = interactionMod
            .then(neoShadowMod)
            .let { if (shadowElev > 0.dp) it.shadow(shadowElev, resolvedShape, ambientColor = colors.primary.copy(alpha = mat.shadowIntensity), spotColor = colors.primary.copy(alpha = mat.shadowIntensity)) else it }
            .clip(resolvedShape)
            .background(fillBrush, resolvedShape)
                .drawWithCache {
                    val rPx = cornerDp.dp.toPx()
                    val topSheen = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = (if (isDark) 0.14f else 0.45f) * mat.specularHighlight), Color.Transparent),
                        0f, size.height * 0.38f
                    )
                    onDrawBehind {
                        if (noiseBrush != null) drawRect(brush = noiseBrush)
                        if (carbonWeave) {
                            val step = 12.dp.toPx()
                            var x = -size.height
                            while (x < size.width + size.height) {
                                drawLine(Color.White.copy(alpha = 0.045f), Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 3f)
                                x += step
                            }
                        }
                        if (mat.specularHighlight > 0.15f && !carbonWeave && mat.kind != SurfaceMaterialKind.TERMINAL) {
                            drawRoundRect(topSheen, cornerRadius = CornerRadius(rPx, rPx), size = Size(size.width, size.height * 0.42f))
                        }
                        if (hudBrackets) {
                            val b = 14.dp.toPx()
                            val stroke = 2.dp.toPx()
                            val c = colors.primary
                            // 4 tactical corner brackets
                            drawLine(c, Offset(2f, 2f), Offset(b, 2f), stroke)
                            drawLine(c, Offset(2f, 2f), Offset(2f, b), stroke)
                            drawLine(c, Offset(size.width - b, 2f), Offset(size.width - 2f, 2f), stroke)
                            drawLine(c, Offset(size.width - 2f, 2f), Offset(size.width - 2f, b), stroke)
                            drawLine(c, Offset(2f, size.height - 2f), Offset(b, size.height - 2f), stroke)
                            drawLine(c, Offset(2f, size.height - b), Offset(2f, size.height - 2f), stroke)
                            drawLine(c, Offset(size.width - b, size.height - 2f), Offset(size.width - 2f, size.height - 2f), stroke)
                            drawLine(c, Offset(size.width - 2f, size.height - b), Offset(size.width - 2f, size.height - 2f), stroke)
                        }
                    }
                }
                .border(borderWidth, borderBrush, resolvedShape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        ) {
            if (runAgslGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val overlayShader = remember { AgslShaders.createLiquidGlassOverlay() }
                if (overlayShader != null) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        overlayShader.setFloatUniform("uResolution", size.width, size.height)
                        overlayShader.setFloatUniform("uTime", 0.8f)
                        overlayShader.setFloatUniform("uLightAngle", glass.lightAngleDeg)
                        overlayShader.setFloatUniform("uSpecular", glass.specularIntensity)
                        overlayShader.setFloatUniform("uChromatic", glass.chromaticAberration)
                        overlayShader.setFloatUniform("uRefraction", glass.refractionStrength)
                        overlayShader.setFloatUniform("uTilt", tilt.x, tilt.y)
                        overlayShader.setColorUniform("uTint", Color(glass.glassTintHex).toArgb())
                        drawRect(brush = ShaderBrush(overlayShader))
                    }
                }
            }
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
}

@Composable
fun BayganSectionIcon(
    icon: ImageVector,
    badgeColor: Color,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 32.dp
) {
    val profile = LocalUltimateProfile.current
    val isDark = LocalIsDarkTheme.current
    val iconCfg = profile.icons
    val effectiveSize = if (sizeDp == 32.dp) iconCfg.sizeDp.coerceIn(24f, 44f).dp else sizeDp
    val tintOverride = iconCfg.customTintHex?.let { Color(it) }

    when (iconCfg.visualStyle) {
        IconVisualStyle.HIDDEN -> Unit
        IconVisualStyle.IOS_COLORFUL -> {
            val bg = tintOverride ?: badgeColor
            Box(
                modifier = modifier
                    .size(effectiveSize)
                    .clip(RoundedCornerShape(effectiveSize * 0.28f))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(effectiveSize * 0.58f)
                )
            }
        }
        IconVisualStyle.WIN11_MONOCHROME -> {
            Box(
                modifier = modifier
                    .size(effectiveSize)
                    .clip(RoundedCornerShape(effectiveSize * 0.28f))
                    .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tintOverride ?: MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(effectiveSize * 0.56f)
                )
            }
        }
    }
}

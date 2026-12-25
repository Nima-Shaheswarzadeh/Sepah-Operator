package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.IconVisualStyle
import com.example.design.core.LocalAppBackdrop
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.core.probeRendererTier
import com.example.design.renderer.liquidglass.bayganRealBackdropGlass
import com.example.engine.ShaderBackdropHost
import com.example.engine.SurfaceMaterialKind
import com.example.engine.SurfaceTextureKind
import com.example.engine.UltimateProfile
import com.example.engine.bayganAnimatedBeam
import com.example.engine.bayganMagneticTouch
import com.example.engine.bayganShimmerOverlay
import com.example.engine.rememberProceduralNoiseBrush
import com.example.ui.theme.LocalDeviceCapabilities
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun DynamicAppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val profile = LocalUltimateProfile.current
    val capabilities = LocalDeviceCapabilities.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val layerBackdrop = rememberLayerBackdrop()
    val rendererTier = probeRendererTier(capabilities, profile.performance)

    Box(modifier = modifier.fillMaxSize()) {
        // Capture ONLY the underlying wallpaper + animated shader layer to avoid recursive draw loops.
        ShaderBackdropHost(
            profile = profile,
            capabilities = capabilities,
            isDark = isDark,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(layerBackdrop)
        )
        CompositionLocalProvider(
            LocalContentColor provides colors.onBackground,
            LocalAppBackdrop provides layerBackdrop,
            LocalRendererTier provides rendererTier
        ) {
            content()
        }
    }
}

/**
 * 100% Crash-free, GPU-accelerated central surface renderer covering all 13 curated styles:
 * Liquid Glass, Crystal (کریستالی), Frosted Ice, Fluent Windows 11 (Mica), Textured Acrylic,
 * Material You, Bento, Titanium, NullUi, Glass HQ (rainbow prism corners), LiquidGL (blue lens),
 * Vitro (electric glowing shader glass), and Android Liquid Glass (refractive optical pill).
 *
 * Uses crisp Compose drawWithCache layered optics (no unsafe RuntimeShader inside LazyColumn items).
 */
@Composable
fun BayganSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    overrideProfile: UltimateProfile? = null,
    overrideIsDark: Boolean? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val profile = overrideProfile ?: LocalUltimateProfile.current
    val isDark = overrideIsDark ?: LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme

    val mat = profile.material
    val glass = profile.liquidGlass
    val anim = profile.animation
    val cornerDp = when (mat.kind) {
        SurfaceMaterialKind.NULL_MINIMAL -> profile.layout.cornerRadiusDp.coerceIn(6f, 14f)
        SurfaceMaterialKind.MICA -> profile.layout.cornerRadiusDp.coerceIn(8f, 16f)
        SurfaceMaterialKind.TITANIUM -> profile.layout.cornerRadiusDp.coerceIn(8f, 18f)
        else -> profile.layout.cornerRadiusDp.coerceIn(0f, 34f)
    }
    val resolvedShape = shape ?: RoundedCornerShape(cornerDp.dp)

    val interactionMod = modifier
        .bayganMagneticTouch(anim.magneticEnabled && onClick != null && !profile.accessibility.reducedMotion && overrideProfile == null)
        .bayganShimmerOverlay(
            enabled = (anim.shimmerEnabled || mat.kind in setOf(
                SurfaceMaterialKind.LIQUID_GLASS,
                SurfaceMaterialKind.GLASS_HQ_PRISM,
                SurfaceMaterialKind.LIQUID_GL_LENS,
                SurfaceMaterialKind.ANDROID_LIQUID_OPTICS
            )) && !profile.accessibility.reducedMotion && overrideProfile == null,
            alpha = if (mat.kind == SurfaceMaterialKind.GLASS_HQ_PRISM) 0.16f else 0.10f
        )
        .bayganAnimatedBeam(
            enabled = anim.animatedBorderEnabled && !profile.accessibility.reducedMotion && overrideProfile == null,
            primary = colors.primary,
            secondary = colors.tertiary
        )

    // Clean Material You native surface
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
            shadowElevation = if (elevated) mat.elevationDp.coerceAtLeast(0f).dp else 0.dp,
            border = BorderStroke(
                width = mat.borderWidthDp.coerceAtLeast(0.5f).dp,
                color = colors.outlineVariant.copy(alpha = mat.borderOpacity.coerceIn(0.18f, 0.9f))
            )
        ) {
            Box(content = content)
        }
        return
    }

    val resolvedContentColor = colors.onSurface
    val baseSurface = colors.surface
    val alpha = glass.opacity.coerceIn(0.42f, 0.96f)
    val useNoise = mat.kind == SurfaceMaterialKind.ACRYLIC || mat.grainIntensity > 0.25f
    val noiseBrush = if (useNoise) {
        rememberProceduralNoiseBrush(isDark, mat.grainIntensity.coerceAtLeast(0.22f), seed = 42)
    } else null

    val dispersion = glass.chromaticAberration.coerceIn(0f, 1f)
    val refraction = glass.refractionStrength.coerceIn(0f, 1f)
    val specular = glass.specularIntensity.coerceIn(0f, 1f)

    val fillBrush: Brush
    val borderBrush: Brush
    val borderWidth: Dp
    val shadowElev: Dp

    when (mat.kind) {
        SurfaceMaterialKind.LIQUID_GLASS,
        SurfaceMaterialKind.ANDROID_LIQUID_OPTICS -> {
            val top = if (isDark) Color(0xFF1F2D46) else Color(0xFFFFFFFF)
            val mid = lerp(baseSurface, colors.primaryContainer, if (isDark) 0.24f else 0.16f)
            val bot = lerp(baseSurface, colors.secondaryContainer, if (isDark) 0.18f else 0.12f)
            fillBrush = Brush.linearGradient(
                listOf(
                    top.copy(alpha = (alpha * 0.80f).coerceIn(0.45f, 0.88f)),
                    mid.copy(alpha = (alpha * 0.62f).coerceIn(0.38f, 0.78f)),
                    bot.copy(alpha = (alpha * 0.76f).coerceIn(0.44f, 0.84f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.72f else 0.96f),
                    colors.primary.copy(alpha = 0.42f + dispersion * 0.28f),
                    Color(0xFF22D3EE).copy(alpha = 0.28f + dispersion * 0.30f),
                    Color.White.copy(alpha = if (isDark) 0.38f else 0.82f)
                )
            )
            borderWidth = mat.borderWidthDp.coerceIn(1.0f, 2.0f).dp
            shadowElev = if (elevated) 8.dp else 4.dp
        }

        SurfaceMaterialKind.CRYSTAL -> {
            val top = if (isDark) Color(0xFF162C47) else Color(0xFFFFFFFF)
            val bot = if (isDark) Color(0xFF0C1A2D) else Color(0xFFEAF7FF)
            fillBrush = Brush.linearGradient(
                listOf(
                    top.copy(alpha = (alpha * 0.76f).coerceIn(0.42f, 0.86f)),
                    bot.copy(alpha = (alpha * 0.58f).coerceIn(0.36f, 0.76f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.88f else 1.0f),
                    Color(0xFF38BDF8).copy(alpha = 0.68f),
                    Color.White.copy(alpha = if (isDark) 0.46f else 0.86f)
                )
            )
            borderWidth = 1.4.dp
            shadowElev = if (elevated) 8.dp else 4.dp
        }

        SurfaceMaterialKind.FROSTED,
        SurfaceMaterialKind.GLASSMORPHISM -> {
            val core = if (isDark) Color(0xFF1E2A3F) else Color(0xFFF6F9FF)
            val edge = lerp(core, colors.surfaceVariant, if (isDark) 0.35f else 0.26f)
            fillBrush = Brush.verticalGradient(
                listOf(
                    core.copy(alpha = (alpha + glass.frostAmount * 0.14f).coerceIn(0.68f, 0.94f)),
                    edge.copy(alpha = (alpha + glass.frostAmount * 0.10f).coerceIn(0.62f, 0.91f))
                )
            )
            borderBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.42f else 0.92f),
                    Color.White.copy(alpha = if (isDark) 0.16f else 0.50f)
                )
            )
            borderWidth = 1.1.dp
            shadowElev = if (elevated) 6.dp else 2.dp
        }

        SurfaceMaterialKind.ACRYLIC,
        SurfaceMaterialKind.MICA -> {
            val tint = lerp(baseSurface, colors.primaryContainer, if (isDark) 0.18f else 0.12f)
            fillBrush = Brush.verticalGradient(
                listOf(
                    tint.copy(alpha = (alpha + 0.08f).coerceAtMost(0.95f)),
                    baseSurface.copy(alpha = alpha.coerceAtLeast(0.78f))
                )
            )
            borderBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.24f else 0.82f),
                    colors.outlineVariant.copy(alpha = 0.46f)
                )
            )
            borderWidth = 0.95.dp
            shadowElev = if (elevated) 5.dp else 1.dp
        }

        SurfaceMaterialKind.BENTO -> {
            val bg = if (elevated) lerp(baseSurface, colors.primaryContainer, 0.14f) else baseSurface
            fillBrush = Brush.verticalGradient(listOf(bg, bg))
            borderBrush = Brush.verticalGradient(
                listOf(colors.outlineVariant.copy(alpha = 0.72f), colors.outlineVariant.copy(alpha = 0.48f))
            )
            borderWidth = 1.2.dp
            shadowElev = if (elevated) 3.dp else 0.dp
        }

        SurfaceMaterialKind.TITANIUM -> {
            val hi = if (isDark) Color(0xFF343A44) else Color(0xFFF3F6FA)
            val mid = if (isDark) Color(0xFF23272E) else Color(0xFFDDE4EE)
            val lo = if (isDark) Color(0xFF1A1D23) else Color(0xFFCBD4E1)
            fillBrush = Brush.linearGradient(listOf(hi, mid, lo))
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.42f else 0.95f),
                    colors.outline.copy(alpha = 0.55f),
                    Color.White.copy(alpha = if (isDark) 0.18f else 0.65f)
                )
            )
            borderWidth = 1.2.dp
            shadowElev = if (elevated) 7.dp else 3.dp
        }

        SurfaceMaterialKind.NULL_MINIMAL -> {
            val bg = if (isDark) Color(0xFF0A0A0D) else Color(0xFFFFFFFF)
            fillBrush = Brush.verticalGradient(listOf(bg, bg))
            val hair = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
            borderBrush = Brush.verticalGradient(listOf(hair, hair))
            borderWidth = 0.8.dp
            shadowElev = 0.dp
        }

        SurfaceMaterialKind.GLASS_HQ_PRISM -> {
            val top = if (isDark) Color(0xFF1F2636) else Color(0xFFFFFFFF)
            val mid = if (isDark) Color(0xFF141A26) else Color(0xFFF2F5FA)
            fillBrush = Brush.linearGradient(
                listOf(
                    top.copy(alpha = (alpha * 0.82f).coerceIn(0.50f, 0.90f)),
                    mid.copy(alpha = (alpha * 0.72f).coerceIn(0.45f, 0.85f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.75f else 0.98f),
                    Color(0xFF22D3EE).copy(alpha = 0.55f + dispersion * 0.35f),
                    Color(0xFFEC4899).copy(alpha = 0.45f + dispersion * 0.35f),
                    Color(0xFF818CF8).copy(alpha = 0.55f)
                )
            )
            borderWidth = 1.5.dp
            shadowElev = if (elevated) 9.dp else 4.dp
        }

        SurfaceMaterialKind.LIQUID_GL_LENS -> {
            val top = if (isDark) Color(0xFF173664) else Color(0xFFFFFFFF)
            val mid = if (isDark) Color(0xFF0F264A) else Color(0xFFEAF4FF)
            val bot = if (isDark) Color(0xFF0A1B38) else Color(0xFFD7ECFF)
            fillBrush = Brush.linearGradient(
                listOf(
                    top.copy(alpha = (alpha * 0.72f).coerceIn(0.40f, 0.82f)),
                    mid.copy(alpha = (alpha * 0.58f).coerceIn(0.34f, 0.76f)),
                    bot.copy(alpha = (alpha * 0.72f).coerceIn(0.40f, 0.84f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.86f else 1.0f),
                    Color(0xFF60A5FA).copy(alpha = 0.76f),
                    Color(0xFF38BDF8).copy(alpha = 0.58f),
                    Color.White.copy(alpha = if (isDark) 0.48f else 0.88f)
                )
            )
            borderWidth = 1.6.dp
            shadowElev = if (elevated) 10.dp else 5.dp
        }

        SurfaceMaterialKind.VITRO_SHADER -> {
            val top = if (isDark) Color(0xFF1B2B63) else Color(0xFFF3F6FF)
            val bot = if (isDark) Color(0xFF0E163B) else Color(0xFFE6E9FF)
            fillBrush = Brush.linearGradient(
                listOf(
                    top.copy(alpha = (alpha * 0.80f).coerceIn(0.48f, 0.90f)),
                    bot.copy(alpha = (alpha * 0.76f).coerceIn(0.45f, 0.88f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.85f),
                    Color(0xFF818CF8).copy(alpha = 0.75f),
                    Color(0xFFC084FC).copy(alpha = 0.70f)
                )
            )
            borderWidth = 1.4.dp
            shadowElev = if (elevated) 10.dp else 5.dp
        }

        SurfaceMaterialKind.STANDARD -> {
            fillBrush = Brush.verticalGradient(listOf(baseSurface, baseSurface))
            borderBrush = Brush.verticalGradient(listOf(colors.outlineVariant, colors.outlineVariant))
            borderWidth = 0.8.dp
            shadowElev = 1.dp
        }
    }

    val isGlassPrism = mat.kind == SurfaceMaterialKind.GLASS_HQ_PRISM
    val isLens = mat.kind == SurfaceMaterialKind.LIQUID_GL_LENS || mat.kind == SurfaceMaterialKind.ANDROID_LIQUID_OPTICS
    val isVitro = mat.kind == SurfaceMaterialKind.VITRO_SHADER
    val isTitanium = mat.kind == SurfaceMaterialKind.TITANIUM
    val isFrosted = mat.kind == SurfaceMaterialKind.FROSTED
    val isCrystal = mat.kind == SurfaceMaterialKind.CRYSTAL || mat.kind == SurfaceMaterialKind.LIQUID_GLASS
    val isOpticalGlass = mat.kind in setOf(
        SurfaceMaterialKind.LIQUID_GLASS,
        SurfaceMaterialKind.CRYSTAL,
        SurfaceMaterialKind.FROSTED,
        SurfaceMaterialKind.GLASSMORPHISM,
        SurfaceMaterialKind.ACRYLIC,
        SurfaceMaterialKind.GLASS_HQ_PRISM,
        SurfaceMaterialKind.LIQUID_GL_LENS,
        SurfaceMaterialKind.VITRO_SHADER,
        SurfaceMaterialKind.ANDROID_LIQUID_OPTICS
    )
    val liveBackdrop = LocalAppBackdrop.current
    val rendererTier = LocalRendererTier.current
    val useRealBackdrop = isOpticalGlass &&
        glass.enabled &&
        liveBackdrop != null &&
        rendererTier != RendererTier.COMPAT_FROSTED_FALLBACK &&
        overrideProfile == null

    val opticalModifier = if (useRealBackdrop) {
        Modifier.bayganRealBackdropGlass(
            shape = resolvedShape,
            config = glass,
            isDark = isDark,
            tintColor = baseSurface,
            explicitBackdrop = liveBackdrop,
            explicitTier = rendererTier,
            elevatedShadow = elevated
        )
    } else {
        Modifier
    }

    Box(
        modifier = interactionMod
            .let {
                if (!useRealBackdrop && shadowElev > 0.dp) {
                    it.shadow(
                        elevation = shadowElev,
                        shape = resolvedShape,
                        ambientColor = colors.primary.copy(alpha = (mat.shadowIntensity * 0.65f).coerceIn(0.05f, 0.45f)),
                        spotColor = colors.primary.copy(alpha = (mat.shadowIntensity * 0.55f).coerceIn(0.05f, 0.40f))
                    )
                } else it
            }
            .then(opticalModifier)
            .clip(resolvedShape)
            .then(
                if (useRealBackdrop) Modifier
                else Modifier.background(fillBrush, resolvedShape)
            )
            .drawWithCache {
                val rPx = cornerDp.dp.toPx()
                val topSheen = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = (if (isDark) 0.16f else 0.54f) * specular),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = (size.height * 0.40f).coerceAtLeast(1f)
                )
                val prismCornerTL = if (isGlassPrism) {
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF22D3EE).copy(alpha = 0.34f * dispersion),
                            Color(0xFFEC4899).copy(alpha = 0.18f * dispersion),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.18f),
                        radius = (size.maxDimension * 0.48f).coerceAtLeast(1f)
                    )
                } else null
                val prismCornerBR = if (isGlassPrism) {
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF8B5CF6).copy(alpha = 0.28f * dispersion),
                            Color(0xFF38BDF8).copy(alpha = 0.14f * dispersion),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.84f),
                        radius = (size.maxDimension * 0.45f).coerceAtLeast(1f)
                    )
                } else null
                val lensArc = if (isLens || isCrystal) {
                    Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = (if (isDark) 0.18f else 0.58f) * refraction.coerceAtLeast(0.35f)),
                            colors.primary.copy(alpha = 0.10f * refraction),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.08f),
                        radius = (size.maxDimension * 0.62f).coerceAtLeast(1f)
                    )
                } else null
                val vitroGlow = if (isVitro) {
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = if (isDark) 0.24f else 0.14f),
                            Color(0xFFA855F7).copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.18f),
                        radius = (size.maxDimension * 0.65f).coerceAtLeast(1f)
                    )
                } else null
                val frostCloud = if (isFrosted) {
                    Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark) 0.11f else 0.52f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.72f, size.height * 0.22f),
                        radius = (size.maxDimension * 0.62f).coerceAtLeast(1f)
                    )
                } else null

                onDrawBehind {
                    if (size.width < 1f || size.height < 1f) return@onDrawBehind
                    if (noiseBrush != null) drawRect(brush = noiseBrush)
                    if (prismCornerTL != null) drawRect(brush = prismCornerTL)
                    if (prismCornerBR != null) drawRect(brush = prismCornerBR)
                    if (lensArc != null) drawRect(brush = lensArc)
                    if (vitroGlow != null) drawRect(brush = vitroGlow)
                    if (frostCloud != null) drawRect(brush = frostCloud)
                    if (isTitanium) {
                        var y = 0f
                        val step = 5.dp.toPx().coerceAtLeast(3f)
                        while (y < size.height) {
                            drawLine(
                                color = Color.White.copy(alpha = if (isDark) 0.032f else 0.06f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                            y += step
                        }
                    }
                    if (mat.kind != SurfaceMaterialKind.NULL_MINIMAL && mat.kind != SurfaceMaterialKind.BENTO) {
                        drawRoundRect(
                            brush = topSheen,
                            cornerRadius = CornerRadius(rPx, rPx),
                            size = Size(size.width, size.height * 0.44f)
                        )
                    }
                    if (isLens || isCrystal || isGlassPrism) {
                        // Crisp inner Fresnel highlight rim
                        drawRoundRect(
                            color = Color.White.copy(alpha = if (isDark) 0.18f else 0.62f),
                            topLeft = Offset(2f, 2f),
                            size = Size((size.width - 4f).coerceAtLeast(1f), (size.height - 4f).coerceAtLeast(1f)),
                            cornerRadius = CornerRadius((rPx - 2f).coerceAtLeast(0f), (rPx - 2f).coerceAtLeast(0f)),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
            .border(borderWidth, borderBrush, resolvedShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        val texRes = mat.surfaceTexture.drawableRes
        if (texRes != null && mat.surfaceTexture != SurfaceTextureKind.NONE) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(texRes) else null
            AsyncImage(
                model = texRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alpha = mat.textureOpacity.coerceIn(0.05f, 0.44f) *
                    (if (isDark && mat.surfaceTexture == SurfaceTextureKind.FROSTED_MARBLE) 0.55f else 1f),
                modifier = Modifier.matchParentSize()
            )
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

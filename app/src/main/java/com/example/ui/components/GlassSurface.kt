package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BackgroundStyle
import com.example.data.local.GlassStyle
import com.example.data.local.IconVisualStyle
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalIsDarkTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates a compact 64x64 deterministic noise tile once in memory for silky-smooth Acrylic grain
 * without any per-frame circle loops.
 */
@Composable
private fun rememberAcrylicNoiseBrush(isDark: Boolean): ShaderBrush {
    return remember(isDark) {
        val size = 64
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rng = Random(42)
        val pixels = IntArray(size * size)
        val baseRgb = if (isDark) 0xFFFFFF else 0x0F172A
        for (i in pixels.indices) {
            val alpha = rng.nextInt(0, if (isDark) 16 else 11)
            pixels[i] = (alpha shl 24) or baseRgb
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
}

@Composable
fun DynamicAppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val settings = LocalAppSettings.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val speedMult = settings.animationSpeed.durationMultiplier

    val isAnimated = settings.backgroundStyle in setOf(
        BackgroundStyle.AURORA_MESH,
        BackgroundStyle.ANIMATED_WAVES,
        BackgroundStyle.ANIMATED_PARTICLES,
        BackgroundStyle.ANIMATED_AURORA_PULSE
    )

    val phase: Float = if (isAnimated) {
        val infiniteTransition = rememberInfiniteTransition(label = "backdrop_motion")
        val duration = (14000 * speedMult).toInt().coerceAtLeast(4500)
        val animated by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        animated
    } else {
        0f
    }

    val pulse: Float = if (settings.backgroundStyle == BackgroundStyle.ANIMATED_AURORA_PULSE) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse_motion")
        val duration = (4600 * speedMult).toInt().coerceAtLeast(1800)
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.80f,
            targetValue = 1.22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        animated
    } else {
        1f
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (settings.backgroundStyle) {
            BackgroundStyle.SYSTEM_CLEAN -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                )
            }

            BackgroundStyle.AURORA_MESH -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val base = if (isDark) Color(0xFF070B12) else Color(0xFFF0F4FF)
                    drawRect(color = base)
                    val cx1 = size.width * (0.24f + 0.14f * cos(phase))
                    val cy1 = size.height * (0.18f + 0.09f * sin(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = if (isDark) 0.42f else 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(cx1, cy1),
                            radius = size.maxDimension * 0.62f
                        ),
                        radius = size.maxDimension * 0.62f,
                        center = Offset(cx1, cy1)
                    )
                    val cx2 = size.width * (0.80f - 0.14f * sin(phase))
                    val cy2 = size.height * (0.76f + 0.10f * cos(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.secondary.copy(alpha = if (isDark) 0.36f else 0.25f),
                                Color.Transparent
                            ),
                            center = Offset(cx2, cy2),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(cx2, cy2)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.tertiary.copy(alpha = if (isDark) 0.26f else 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.48f),
                            radius = size.maxDimension * 0.50f
                        ),
                        radius = size.maxDimension * 0.50f,
                        center = Offset(size.width * 0.5f, size.height * 0.48f)
                    )
                }
            }

            BackgroundStyle.OCEAN_GRADIENT -> {
                val top = if (isDark) Color(0xFF061326) else Color(0xFFD8EEFF)
                val mid = if (isDark) Color(0xFF0D253F) else Color(0xFFE6FAFF)
                val bottom = if (isDark) Color(0xFF0A1428) else Color(0xFFE9EEFF)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(top, mid, bottom)))
                )
            }

            BackgroundStyle.WARM_SAND -> {
                val top = if (isDark) Color(0xFF1F1612) else Color(0xFFFFF3E8)
                val mid = if (isDark) Color(0xFF19151C) else Color(0xFFFDF0F6)
                val bottom = if (isDark) Color(0xFF111015) else Color(0xFFF3F4F8)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(top, mid, bottom)))
                )
            }

            BackgroundStyle.MIDNIGHT_NEON -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val bg = if (isDark) Color(0xFF050811) else Color(0xFFEAF0FF)
                            val b1 = Brush.radialGradient(
                                listOf(
                                    Color(0xFF0EA5E9).copy(alpha = if (isDark) 0.34f else 0.24f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.85f, size.height * 0.16f),
                                radius = size.maxDimension * 0.58f
                            )
                            val b2 = Brush.radialGradient(
                                listOf(
                                    Color(0xFFA855F7).copy(alpha = if (isDark) 0.30f else 0.20f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.16f, size.height * 0.82f),
                                radius = size.maxDimension * 0.58f
                            )
                            onDrawBehind {
                                drawRect(color = bg)
                                drawRect(brush = b1)
                                drawRect(brush = b2)
                            }
                        }
                )
            }

            BackgroundStyle.HERO_ART -> {
                val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.blurIntensity > 1f) {
                    Modifier.graphicsLayer {
                        val r = (settings.blurIntensity * 1.1f).coerceAtLeast(1f)
                        renderEffect = RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }
                } else {
                    Modifier
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_banner_1796585468255),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurMod)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                colors.background.copy(alpha = if (isDark) 0.72f else 0.62f)
                            )
                    )
                }
            }

            BackgroundStyle.ANIMATED_WAVES -> {
                val wavePath = remember { Path() }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = if (isDark) Color(0xFF080D16) else Color(0xFFF3F7FF))
                    val waveColors = listOf(
                        colors.primary.copy(alpha = if (isDark) 0.26f else 0.17f),
                        colors.secondary.copy(alpha = if (isDark) 0.22f else 0.14f),
                        colors.tertiary.copy(alpha = if (isDark) 0.18f else 0.11f)
                    )
                    waveColors.forEachIndexed { idx, waveColor ->
                        val baseHeight = size.height * (0.56f + idx * 0.12f)
                        val amp = 24f + idx * 12f
                        wavePath.reset()
                        wavePath.moveTo(0f, size.height)
                        wavePath.lineTo(0f, baseHeight)
                        var x = 0f
                        val step = 36f
                        while (x <= size.width + step) {
                            val angle = (x / size.width) * 2.1f * PI.toFloat() + phase + idx * 1.3f
                            wavePath.lineTo(x, baseHeight + sin(angle) * amp)
                            x += step
                        }
                        wavePath.lineTo(size.width, size.height)
                        wavePath.close()
                        drawPath(path = wavePath, color = waveColor)
                    }
                }
            }

            BackgroundStyle.ANIMATED_PARTICLES -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = if (isDark) Color(0xFF080B13) else Color(0xFFF2F6FF))
                    for (i in 0 until 7) {
                        val speedFactor = 0.7f + (i % 3) * 0.35f
                        val t = phase * speedFactor + i * 0.9f
                        val cx = size.width * ((0.14f + (i * 0.21f) % 0.76f) + 0.08f * cos(t))
                        val cy = size.height * ((0.14f + (i * 0.24f) % 0.74f) + 0.08f * sin(t * 0.9f))
                        val radius = size.minDimension * (0.11f + (i % 3) * 0.05f)
                        val orbColor = when (i % 3) {
                            0 -> colors.primary
                            1 -> colors.secondary
                            else -> colors.tertiary
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbColor.copy(alpha = if (isDark) 0.28f else 0.19f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = radius
                            ),
                            radius = radius,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            BackgroundStyle.ANIMATED_AURORA_PULSE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = if (isDark) Color(0xFF070A12) else Color(0xFFF4F7FF))
                    val center1 = Offset(
                        size.width * (0.5f + 0.16f * cos(phase)),
                        size.height * (0.28f + 0.08f * sin(phase))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = if (isDark) 0.30f else 0.20f),
                                Color.Transparent
                            ),
                            center = center1,
                            radius = size.maxDimension * 0.45f * pulse
                        ),
                        radius = size.maxDimension * 0.45f * pulse,
                        center = center1
                    )
                    for (ring in 1..2) {
                        drawCircle(
                            color = colors.primary.copy(alpha = (if (isDark) 0.16f else 0.10f) / ring),
                            radius = size.minDimension * (0.24f * ring * pulse),
                            center = center1,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    val center2 = Offset(
                        size.width * (0.45f - 0.15f * sin(phase)),
                        size.height * (0.76f - 0.06f * cos(phase))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.secondary.copy(alpha = if (isDark) 0.26f else 0.16f),
                                Color.Transparent
                            ),
                            center = center2,
                            radius = size.maxDimension * 0.42f * (2f - pulse * 0.6f)
                        ),
                        radius = size.maxDimension * 0.42f * (2f - pulse * 0.6f),
                        center = center2
                    )
                }
            }
        }

        CompositionLocalProvider(LocalContentColor provides colors.onBackground) {
            content()
        }
    }
}

@Composable
fun BayganSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(LocalAppSettings.current.cornerRadiusDp.dp),
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val settings = LocalAppSettings.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val style = settings.glassStyle
    val alpha = settings.glassOpacity.coerceIn(0.45f, 0.96f)

    if (style == GlassStyle.GOOGLE_SYSTEM) {
        val bg = if (elevated) colors.surfaceContainerHigh else colors.surfaceContainerLow
        val border = BorderStroke(
            width = 0.8.dp,
            color = colors.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.55f)
        )
        Surface(
            modifier = modifier
                .clip(shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = shape,
            color = bg,
            contentColor = colors.onSurface,
            tonalElevation = if (elevated) 3.dp else 1.dp,
            shadowElevation = if (elevated) 2.dp else 0.dp,
            border = border
        ) {
            Box(content = content)
        }
        return
    }

    if (style == GlassStyle.IOS_CUPERTINO) {
        val iosShape = RoundedCornerShape(settings.cornerRadiusDp.coerceAtMost(18f).dp)
        val iosBg = if (isDark) {
            if (elevated) Color(0xFF242426) else Color(0xFF1C1C1E)
        } else {
            Color(0xFFFFFFFF)
        }
        val iosBorder = if (isDark) Color(0xFF38383A) else Color(0xFFE5E5EA)
        val iosContent = if (isDark) Color(0xFFF2F2F7) else Color(0xFF111114)
        Surface(
            modifier = modifier
                .clip(iosShape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = iosShape,
            color = iosBg,
            contentColor = iosContent,
            tonalElevation = 0.dp,
            shadowElevation = if (!isDark && elevated) 2.dp else 0.dp,
            border = BorderStroke(0.6.dp, iosBorder)
        ) {
            CompositionLocalProvider(LocalContentColor provides iosContent) {
                Box(content = content)
            }
        }
        return
    }

    val resolvedContentColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val baseSurface = if (isDark) Color(0xFF141B29) else Color(0xFFFFFFFF)
    val acrylicNoiseBrush = if (style == GlassStyle.ACRYLIC) rememberAcrylicNoiseBrush(isDark) else null

    val fillBrush: Brush
    val borderBrush: Brush
    val borderWidth: Dp
    val shadowElev: Dp

    when (style) {
        GlassStyle.LIQUID_GLASS -> {
            // Apple Liquid Glass inspired: crystalline translucency + specular caustic rim + lens depth
            val glassTop = if (isDark) Color(0xFF23304A) else Color(0xFFFFFFFF)
            val glassMid = lerp(baseSurface, colors.primaryContainer, if (isDark) 0.20f else 0.14f)
            val glassBottom = if (isDark) Color(0xFF111827) else Color(0xFFF4F8FF)
            fillBrush = Brush.linearGradient(
                colors = listOf(
                    glassTop.copy(alpha = (alpha * 0.78f).coerceIn(0.45f, 0.85f)),
                    glassMid.copy(alpha = (alpha * 0.64f).coerceIn(0.38f, 0.78f)),
                    glassBottom.copy(alpha = (alpha * 0.74f).coerceIn(0.42f, 0.82f))
                )
            )
            borderBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.62f else 0.95f),
                    colors.primary.copy(alpha = if (isDark) 0.45f else 0.32f),
                    colors.tertiary.copy(alpha = if (isDark) 0.30f else 0.22f),
                    Color.White.copy(alpha = if (isDark) 0.35f else 0.78f)
                )
            )
            borderWidth = 1.4.dp
            shadowElev = if (elevated) 10.dp else 4.dp
        }

        GlassStyle.STEAMED_GLASS -> {
            // Frosted misty glass with soft warm/cool fog clouds and pearlescent diffuse border
            val mistCore = if (isDark) Color(0xFF242E40) else Color(0xFFF7FAFF)
            val mistEdge = lerp(mistCore, colors.surfaceVariant, if (isDark) 0.32f else 0.25f)
            fillBrush = Brush.verticalGradient(
                colors = listOf(
                    mistCore.copy(alpha = (alpha + 0.12f).coerceIn(0.68f, 0.92f)),
                    mistEdge.copy(alpha = (alpha + 0.08f).coerceIn(0.62f, 0.90f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.34f else 0.90f),
                    Color.White.copy(alpha = if (isDark) 0.14f else 0.50f)
                )
            )
            borderWidth = 1.1.dp
            shadowElev = if (elevated) 6.dp else 2.dp
        }

        GlassStyle.BLUR -> {
            // Clean ultra-smooth frosted blur with crisp top specular light catch
            val topTint = if (isDark) Color(0xFF1F283B) else Color(0xFFFFFFFF)
            val botTint = if (isDark) Color(0xFF151C2B) else Color(0xFFF5F8FF)
            fillBrush = Brush.verticalGradient(
                listOf(
                    topTint.copy(alpha = (alpha * 0.80f).coerceIn(0.45f, 0.88f)),
                    botTint.copy(alpha = (alpha * 0.68f).coerceIn(0.38f, 0.82f))
                )
            )
            borderBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.36f else 0.85f),
                    colors.outlineVariant.copy(alpha = if (isDark) 0.26f else 0.40f)
                )
            )
            borderWidth = 1.dp
            shadowElev = if (elevated) 6.dp else 2.dp
        }

        GlassStyle.ACRYLIC -> {
            // Fluent Design Acrylic: tinted frost + cached tiled BitmapShader micro-grain
            val tinted = lerp(baseSurface, colors.primaryContainer, if (isDark) 0.20f else 0.14f)
            fillBrush = Brush.linearGradient(
                listOf(
                    tinted.copy(alpha = (alpha * 0.86f).coerceIn(0.54f, 0.92f)),
                    baseSurface.copy(alpha = (alpha * 0.80f).coerceIn(0.48f, 0.88f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.32f else 0.85f),
                    colors.primary.copy(alpha = 0.30f)
                )
            )
            borderWidth = 1.dp
            shadowElev = if (elevated) 5.dp else 1.dp
        }

        GlassStyle.MICA -> {
            val ambient = lerp(baseSurface, colors.primary, if (isDark) 0.14f else 0.07f)
            fillBrush = Brush.verticalGradient(
                listOf(
                    ambient.copy(alpha = (alpha + 0.16f).coerceAtMost(0.96f)),
                    lerp(ambient, baseSurface, 0.35f).copy(alpha = (alpha + 0.12f).coerceAtMost(0.95f))
                )
            )
            borderBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.16f else 0.72f),
                    colors.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.45f)
                )
            )
            borderWidth = 0.8.dp
            shadowElev = if (elevated) 4.dp else 1.dp
        }

        GlassStyle.MICA_ALT -> {
            val deepAmbient = lerp(baseSurface, colors.tertiaryContainer, if (isDark) 0.28f else 0.18f)
            fillBrush = Brush.linearGradient(
                listOf(
                    deepAmbient.copy(alpha = (alpha + 0.16f).coerceAtMost(0.97f)),
                    lerp(deepAmbient, colors.secondaryContainer, 0.24f).copy(alpha = (alpha + 0.12f).coerceAtMost(0.95f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    colors.primary.copy(alpha = 0.38f),
                    colors.outlineVariant.copy(alpha = 0.28f)
                )
            )
            borderWidth = 1.dp
            shadowElev = if (elevated) 5.dp else 2.dp
        }

        GlassStyle.GOOGLE_SYSTEM, GlassStyle.IOS_CUPERTINO -> {
            fillBrush = Brush.verticalGradient(listOf(baseSurface, baseSurface))
            borderBrush = Brush.verticalGradient(listOf(colors.outlineVariant, colors.outlineVariant))
            borderWidth = 1.dp
            shadowElev = 0.dp
        }
    }

    val cornerPx = settings.cornerRadiusDp

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElev,
                shape = shape,
                ambientColor = colors.primary.copy(alpha = 0.22f),
                spotColor = colors.primary.copy(alpha = 0.18f)
            )
            .clip(shape)
            .background(fillBrush, shape)
            .drawWithCache {
                val rPx = cornerPx.dp.toPx()
                val topSheenBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.12f else 0.48f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.36f
                )
                val liquidPrism = if (style == GlassStyle.LIQUID_GLASS) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.16f else 0.55f),
                            colors.primary.copy(alpha = if (isDark) 0.08f else 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.16f, size.height * 0.10f),
                        radius = size.maxDimension * 0.60f
                    )
                } else null
                val steamCloud1 = if (style == GlassStyle.STEAMED_GLASS) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.11f else 0.52f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.78f, size.height * 0.24f),
                        radius = size.maxDimension * 0.62f
                    )
                } else null
                val steamCloud2 = if (style == GlassStyle.STEAMED_GLASS) {
                    Brush.radialGradient(
                        colors = listOf(
                            colors.primary.copy(alpha = if (isDark) 0.09f else 0.07f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.22f, size.height * 0.80f),
                        radius = size.maxDimension * 0.52f
                    )
                } else null

                onDrawBehind {
                    if (acrylicNoiseBrush != null) {
                        drawRect(brush = acrylicNoiseBrush)
                    }
                    if (liquidPrism != null) {
                        drawRect(brush = liquidPrism)
                    }
                    if (steamCloud1 != null) {
                        drawRect(brush = steamCloud1)
                    }
                    if (steamCloud2 != null) {
                        drawRect(brush = steamCloud2)
                    }
                    // Subtle top-half optical sheen
                    drawRoundRect(
                        brush = topSheenBrush,
                        cornerRadius = CornerRadius(rPx, rPx),
                        size = Size(size.width, size.height * 0.42f)
                    )
                }
            }
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
            content()
        }
    }
}

/**
 * Renders either an iOS-style colorful rounded-square badge, a Windows 11 clean monochrome icon,
 * or nothing when IconVisualStyle.HIDDEN is selected.
 */
@Composable
fun BayganSectionIcon(
    icon: ImageVector,
    badgeColor: Color,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 32.dp
) {
    val iconStyle = LocalAppSettings.current.iconStyle
    val isDark = LocalIsDarkTheme.current
    when (iconStyle) {
        IconVisualStyle.HIDDEN -> Unit
        IconVisualStyle.IOS_COLORFUL -> {
            Box(
                modifier = modifier
                    .size(sizeDp)
                    .clip(RoundedCornerShape((sizeDp * 0.28f)))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(sizeDp * 0.58f)
                )
            }
        }
        IconVisualStyle.WIN11_MONOCHROME -> {
            Box(
                modifier = modifier
                    .size(sizeDp)
                    .clip(RoundedCornerShape((sizeDp * 0.28f)))
                    .background(
                        if (isDark) Color.White.copy(alpha = 0.08f)
                        else Color.Black.copy(alpha = 0.05f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(sizeDp * 0.56f)
                )
            }
        }
    }
}

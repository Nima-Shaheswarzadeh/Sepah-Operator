package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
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
        val duration = (12000 * speedMult).toInt().coerceAtLeast(3500)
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
        val duration = (4200 * speedMult).toInt().coerceAtLeast(1500)
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.75f,
            targetValue = 1.25f,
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
                    drawRect(color = colors.background)
                    val cx1 = size.width * (0.25f + 0.14f * cos(phase))
                    val cy1 = size.height * (0.20f + 0.10f * sin(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = if (isDark) 0.28f else 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(cx1, cy1),
                            radius = size.maxDimension * 0.62f
                        ),
                        radius = size.maxDimension * 0.62f,
                        center = Offset(cx1, cy1)
                    )
                    val cx2 = size.width * (0.78f - 0.15f * sin(phase))
                    val cy2 = size.height * (0.74f + 0.12f * cos(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.secondary.copy(alpha = if (isDark) 0.25f else 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(cx2, cy2),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(cx2, cy2)
                    )
                }
            }

            BackgroundStyle.OCEAN_GRADIENT -> {
                val top = if (isDark) Color(0xFF0A192F) else Color(0xFFE0F2FE)
                val mid = if (isDark) Color(0xFF112240) else Color(0xFFF0FDF4)
                val bottom = if (isDark) Color(0xFF0F172A) else Color(0xFFEEF2FF)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(top, mid, bottom)))
                )
            }

            BackgroundStyle.WARM_SAND -> {
                val top = if (isDark) Color(0xFF211A15) else Color(0xFFFFF8F1)
                val mid = if (isDark) Color(0xFF1A181D) else Color(0xFFFDF2F8)
                val bottom = if (isDark) Color(0xFF131217) else Color(0xFFF3F4F6)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(top, mid, bottom)))
                )
            }

            BackgroundStyle.MIDNIGHT_NEON -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = if (isDark) Color(0xFF070B14) else Color(0xFFEEF3FF))
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color(0xFF38BDF8).copy(alpha = if (isDark) 0.22f else 0.15f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color(0xFFA855F7).copy(alpha = if (isDark) 0.20f else 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.82f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                }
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
                    // Strong adaptive scrim so all foreground text stays sharp & legible
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                colors.background.copy(alpha = if (isDark) 0.80f else 0.72f)
                            )
                    )
                }
            }

            BackgroundStyle.ANIMATED_WAVES -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = colors.background)
                    val waveColors = listOf(
                        colors.primary.copy(alpha = if (isDark) 0.18f else 0.12f),
                        colors.secondary.copy(alpha = if (isDark) 0.15f else 0.10f),
                        colors.tertiary.copy(alpha = if (isDark) 0.12f else 0.08f)
                    )
                    waveColors.forEachIndexed { idx, waveColor ->
                        val baseHeight = size.height * (0.58f + idx * 0.12f)
                        val amp = 26f + idx * 14f
                        val path = Path().apply {
                            moveTo(0f, size.height)
                            lineTo(0f, baseHeight)
                            var x = 0f
                            val step = 28f
                            while (x <= size.width + step) {
                                val angle = (x / size.width) * 2.2f * PI.toFloat() + phase + idx * 1.3f
                                val y = baseHeight + sin(angle) * amp
                                lineTo(x, y)
                                x += step
                            }
                            lineTo(size.width, size.height)
                            close()
                        }
                        drawPath(path = path, color = waveColor)
                    }
                }
            }

            BackgroundStyle.ANIMATED_PARTICLES -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = colors.background)
                    val orbCount = 9
                    for (i in 0 until orbCount) {
                        val speedFactor = 0.7f + (i % 3) * 0.4f
                        val t = phase * speedFactor + i * 0.85f
                        val cx = size.width * ((0.12f + (i * 0.19f) % 0.80f) + 0.08f * cos(t))
                        val cy = size.height * ((0.14f + (i * 0.23f) % 0.76f) + 0.09f * sin(t * 0.9f))
                        val radius = size.minDimension * (0.09f + (i % 4) * 0.045f)
                        val orbColor = when (i % 3) {
                            0 -> colors.primary
                            1 -> colors.secondary
                            else -> colors.tertiary
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbColor.copy(alpha = if (isDark) 0.22f else 0.14f),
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
                    drawRect(color = colors.background)
                    val center1 = Offset(
                        size.width * (0.5f + 0.18f * cos(phase)),
                        size.height * (0.28f + 0.08f * sin(phase))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = if (isDark) 0.24f else 0.15f),
                                Color.Transparent
                            ),
                            center = center1,
                            radius = size.maxDimension * 0.45f * pulse
                        ),
                        radius = size.maxDimension * 0.45f * pulse,
                        center = center1
                    )
                    for (ring in 1..3) {
                        drawCircle(
                            color = colors.primary.copy(alpha = (if (isDark) 0.12f else 0.08f) / ring),
                            radius = size.minDimension * (0.22f * ring * pulse),
                            center = center1,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    val center2 = Offset(
                        size.width * (0.45f - 0.16f * sin(phase)),
                        size.height * (0.76f - 0.06f * cos(phase))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.secondary.copy(alpha = if (isDark) 0.20f else 0.12f),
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

    // Glassmorphic styles: force crisp legible base surfaces matching isDark
    val baseSurface = if (isDark) Color(0xFF1B212E) else Color(0xFFFFFFFF)
    val resolvedContentColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

    val fillBrush: Brush
    val borderBrush: Brush
    val borderWidth: Dp

    when (style) {
        GlassStyle.BLUR -> {
            fillBrush = Brush.verticalGradient(
                listOf(
                    baseSurface.copy(alpha = (alpha * 0.90f).coerceIn(0.45f, 0.92f)),
                    baseSurface.copy(alpha = (alpha * 0.80f).coerceIn(0.40f, 0.88f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.72f),
                    colors.outlineVariant.copy(alpha = 0.35f)
                )
            )
            borderWidth = 1.dp
        }

        GlassStyle.ACRYLIC -> {
            val tinted = lerp(baseSurface, colors.primaryContainer, 0.14f)
            fillBrush = Brush.linearGradient(
                listOf(
                    tinted.copy(alpha = (alpha * 0.92f).coerceIn(0.55f, 0.95f)),
                    baseSurface.copy(alpha = (alpha * 0.86f).coerceIn(0.50f, 0.92f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.25f else 0.80f),
                    colors.primary.copy(alpha = 0.28f)
                )
            )
            borderWidth = 1.1.dp
        }

        GlassStyle.MICA -> {
            val ambient = lerp(baseSurface, colors.primary, if (isDark) 0.12f else 0.06f)
            fillBrush = Brush.verticalGradient(
                listOf(
                    ambient.copy(alpha = (alpha + 0.16f).coerceAtMost(0.97f)),
                    ambient.copy(alpha = (alpha + 0.12f).coerceAtMost(0.95f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    colors.outlineVariant.copy(alpha = 0.45f),
                    colors.outlineVariant.copy(alpha = 0.25f)
                )
            )
            borderWidth = 0.8.dp
        }

        GlassStyle.MICA_ALT -> {
            val deepAmbient = lerp(baseSurface, colors.tertiaryContainer, if (isDark) 0.22f else 0.16f)
            fillBrush = Brush.linearGradient(
                listOf(
                    deepAmbient.copy(alpha = (alpha + 0.16f).coerceAtMost(0.97f)),
                    lerp(deepAmbient, colors.secondaryContainer, 0.18f).copy(alpha = (alpha + 0.12f).coerceAtMost(0.95f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    colors.primary.copy(alpha = 0.32f),
                    colors.outlineVariant.copy(alpha = 0.25f)
                )
            )
            borderWidth = 1.dp
        }

        GlassStyle.LIQUID_GLASS -> {
            val tint1 = if (isDark) Color(0xFF1F2A3E) else Color(0xFFFFFFFF)
            val tint2 = lerp(baseSurface, colors.primaryContainer, 0.18f)
            fillBrush = Brush.linearGradient(
                colors = listOf(
                    tint1.copy(alpha = (alpha * 0.84f).coerceIn(0.48f, 0.88f)),
                    tint2.copy(alpha = (alpha * 0.72f).coerceIn(0.42f, 0.82f)),
                    tint1.copy(alpha = (alpha * 0.80f).coerceIn(0.46f, 0.86f))
                )
            )
            borderBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.45f else 0.92f),
                    colors.primary.copy(alpha = 0.40f),
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.65f)
                )
            )
            borderWidth = 1.4.dp
        }

        GlassStyle.STEAMED_GLASS -> {
            val frost = if (isDark) Color(0xFF232D3F) else Color(0xFFF6FAFF)
            fillBrush = Brush.radialGradient(
                colors = listOf(
                    frost.copy(alpha = (alpha + 0.18f).coerceIn(0.68f, 0.96f)),
                    lerp(frost, colors.surfaceVariant, 0.22f).copy(alpha = (alpha + 0.12f).coerceIn(0.62f, 0.94f))
                )
            )
            borderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.28f else 0.88f),
                    Color.White.copy(alpha = if (isDark) 0.12f else 0.45f)
                )
            )
            borderWidth = 1.2.dp
        }

        GlassStyle.GOOGLE_SYSTEM, GlassStyle.IOS_CUPERTINO -> {
            fillBrush = Brush.verticalGradient(listOf(baseSurface, baseSurface))
            borderBrush = Brush.verticalGradient(listOf(colors.outlineVariant, colors.outlineVariant))
            borderWidth = 1.dp
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush, shape)
            .drawBehind {
                if (style == GlassStyle.ACRYLIC) {
                    val step = 14f
                    val dotColor = if (isDark) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.025f)
                    var x = 6f
                    while (x < size.width) {
                        var y = 6f
                        while (y < size.height) {
                            drawCircle(color = dotColor, radius = 0.9f, center = Offset(x, y))
                            y += step
                        }
                        x += step
                    }
                } else if (style == GlassStyle.LIQUID_GLASS) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.09f else 0.30f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.08f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                } else if (style == GlassStyle.STEAMED_GLASS) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.07f else 0.25f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.78f, size.height * 0.24f),
                            radius = size.maxDimension * 0.65f
                        )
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

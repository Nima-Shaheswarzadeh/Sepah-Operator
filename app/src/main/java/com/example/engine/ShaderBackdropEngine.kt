package com.example.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RenderEffect
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Downsampled local background image decoder (safe for low-RAM devices, zero storage permission).
 */
@Composable
fun rememberDecodedBackdropBitmap(pathOrUri: String?): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(pathOrUri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pathOrUri) {
        if (pathOrUri.isNullOrBlank()) {
            bitmap = null
            return@LaunchedEffect
        }
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                if (pathOrUri.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                } else {
                    BitmapFactory.decodeFile(pathOrUri, bounds)
                }
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                var sample = 1
                while (maxDim / sample > 1280) sample *= 2
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                if (pathOrUri.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    }
                } else if (File(pathOrUri).exists()) {
                    BitmapFactory.decodeFile(pathOrUri, opts)
                } else {
                    null
                }
            }.getOrNull()
        }
    }
    return bitmap
}

/**
 * Cached 64x64 procedural noise ShaderBrush for Noise, Film Grain, and Acrylic micro-texture.
 */
@Composable
fun rememberProceduralNoiseBrush(isDark: Boolean, intensity: Float, seed: Int = 73): ShaderBrush {
    val bucket = (intensity * 10).toInt().coerceIn(1, 10)
    return remember(isDark, bucket, seed) {
        val sz = 64
        val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
        val rng = Random(seed)
        val pixels = IntArray(sz * sz)
        val rgb = if (isDark) 0xFFFFFF else 0x0F172A
        val maxA = ((if (isDark) 28 else 18) * (bucket / 10f)).toInt().coerceIn(4, 38)
        for (i in pixels.indices) {
            val a = rng.nextInt(0, maxA)
            pixels[i] = (a shl 24) or rgb
        }
        bmp.setPixels(pixels, 0, sz, 0, 0, sz, sz)
        ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
}

/**
 * Renders all 26 ShaderBackdropPreset modes using real Android 13+ AGSL RuntimeShaders when
 * available and enabled, with smooth hardware Canvas fallbacks on API 24-32 & Battery Saver.
 */
@Composable
fun ShaderBackdropHost(
    profile: UltimateProfile,
    capabilities: DeviceCapabilities,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shaderCfg = profile.shader
    val isForeground by PerformanceMonitor.isAppInForeground.collectAsStateWithLifecycle()

    val hasBuiltInWallpaper = shaderCfg.builtInWallpaper != BuiltInWallpaper.NONE &&
        shaderCfg.builtInWallpaper.drawableRes != null
    val canAnimate = PerformanceMonitor.shouldAnimateContinuously(
        perf = profile.performance,
        accessibility = profile.accessibility,
        isForeground = isForeground
    )
    val animateShader = canAnimate &&
        shaderCfg.backdropPreset != ShaderBackdropPreset.SYSTEM_CLEAN &&
        shaderCfg.backdropPreset != ShaderBackdropPreset.LOCAL_IMAGE
    val animateWallpaper = canAnimate && hasBuiltInWallpaper && shaderCfg.wallpaperKenBurns
    val animateContinuously = animateShader || animateWallpaper

    val tilt by rememberDeviceTilt(
        enabled = animateContinuously && shaderCfg.motionReactive &&
            profile.performance.profile != PerformanceProfile.LOW
    )

    var touchNorm by remember { mutableStateOf(Offset(0.5f, 0.35f)) }

    val timePhase: Float = if (animateContinuously) {
        val transition = rememberInfiniteTransition(label = "shader_engine_clock")
        val duration = (12000f / shaderCfg.speed.coerceIn(0.25f, 3.0f)).toInt().coerceIn(3200, 36000)
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shader_phase"
        )
        animated
    } else {
        0.6f
    }

    val cBg = if (profile.colors.amoledPureBlack && isDark) Color.Black else colors.background
    val c1 = if (shaderCfg.useCustomColors) Color(shaderCfg.primaryShaderHex) else colors.primary
    val c2 = if (shaderCfg.useCustomColors) Color(shaderCfg.secondaryShaderHex) else colors.secondary
    val c3 = if (shaderCfg.useCustomColors) Color(shaderCfg.tertiaryShaderHex) else colors.tertiary

    val touchModifier = if (shaderCfg.touchReactive) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (size.width > 0 && size.height > 0) {
                    touchNorm = Offset(
                        (down.position.x / size.width).coerceIn(0f, 1f),
                        (down.position.y / size.height).coerceIn(0f, 1f)
                    )
                }
            }
        }
    } else Modifier

    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && shaderCfg.blur > 1f &&
        profile.performance.profile != PerformanceProfile.BATTERY_SAVER
    ) {
        Modifier.graphicsLayer {
            val r = shaderCfg.blur.coerceIn(1f, 36f)
            renderEffect = RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP).asComposeRenderEffect()
        }
    } else Modifier

    val kenBurnsScale = if (hasBuiltInWallpaper && shaderCfg.wallpaperKenBurns && animateContinuously) {
        1.04f + 0.08f * (0.5f + 0.5f * sin(timePhase * 0.5f))
    } else 1.02f
    val kenBurnsX = if (hasBuiltInWallpaper && shaderCfg.wallpaperKenBurns && animateContinuously) {
        14f * cos(timePhase * 0.5f)
    } else 0f
    val kenBurnsY = if (hasBuiltInWallpaper && shaderCfg.wallpaperKenBurns && animateContinuously) {
        10f * sin(timePhase * 0.5f)
    } else 0f

    Box(modifier = modifier.fillMaxSize().then(touchModifier)) {
        // 0. Solid base behind everything
        Box(modifier = Modifier.fillMaxSize().background(cBg))

        // 1. User Local Image mode (via zero-permission PickVisualMedia)
        if (shaderCfg.backdropPreset == ShaderBackdropPreset.LOCAL_IMAGE) {
            val bmp = rememberDecodedBackdropBitmap(shaderCfg.localImageUri)
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurMod)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cBg.copy(alpha = (1f - shaderCfg.intensity * 0.55f).coerceIn(0.32f, 0.85f)))
                )
            }
            return@Box
        }

        // 1b. Bundled high-resolution wallpaper with optional live Ken Burns motion
        val wallpaperRes = shaderCfg.builtInWallpaper.drawableRes
        if (wallpaperRes != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(wallpaperRes) else null
            AsyncImage(
                model = wallpaperRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = kenBurnsScale
                        scaleY = kenBurnsScale
                        translationX = kenBurnsX + tilt.x * 16f
                        translationY = kenBurnsY + tilt.y * 16f
                    }
                    .then(blurMod)
            )
            // Soft adaptive scrim for rock-solid text legibility over rich artwork
            val scrimAlpha = (1f - shaderCfg.wallpaperOpacity).coerceIn(0.08f, 0.72f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cBg.copy(alpha = scrimAlpha))
            )
        }

        // 2. Clean System backdrop (no shader overlay)
        if (shaderCfg.backdropPreset == ShaderBackdropPreset.SYSTEM_CLEAN) {
            return@Box
        }

        val shaderOverlayAlpha = if (hasBuiltInWallpaper) 0.44f else 1f

        // 3. Real AGSL RuntimeShader path on Android 13+ (API 33+)
        val useAgsl = shaderCfg.backdropPreset.usesAgslOnApi33 &&
            PerformanceMonitor.shouldRunAgsl(profile.performance, capabilities)

        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val runtimeShader = remember(shaderCfg.backdropPreset) {
                AgslShaders.createBackdropShader(shaderCfg.backdropPreset)
            }
            if (runtimeShader != null) {
                val pal1 = when (shaderCfg.backdropPreset) {
                    ShaderBackdropPreset.FIRE -> Color(0xFFFF4500)
                    ShaderBackdropPreset.RETRO_SYNTHWAVE -> Color(0xFFFF0080)
                    ShaderBackdropPreset.HOLOGRAPHIC_SURFACE -> Color(0xFF00F5D4)
                    ShaderBackdropPreset.NEBULA -> Color(0xFF7C3AED)
                    else -> c1
                }
                val pal2 = when (shaderCfg.backdropPreset) {
                    ShaderBackdropPreset.FIRE -> Color(0xFFFFB703)
                    ShaderBackdropPreset.RETRO_SYNTHWAVE -> Color(0xFF00E5FF)
                    ShaderBackdropPreset.HOLOGRAPHIC_SURFACE -> Color(0xFFFF79C6)
                    ShaderBackdropPreset.NEBULA -> Color(0xFFEC4899)
                    else -> c2
                }
                val pal3 = when (shaderCfg.backdropPreset) {
                    ShaderBackdropPreset.FIRE -> Color(0xFF9D0208)
                    ShaderBackdropPreset.RETRO_SYNTHWAVE -> Color(0xFF7B2CBF)
                    else -> c3
                }
                val shaderBrush = remember(runtimeShader) { ShaderBrush(runtimeShader) }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = shaderOverlayAlpha }
                        .then(blurMod)
                ) {
                    if (size.width < 2f || size.height < 2f) return@Canvas
                    val drawn = runCatching {
                        runtimeShader.setFloatUniform("uResolution", size.width, size.height)
                        runtimeShader.setFloatUniform("uTime", timePhase * 1.4f)
                        runtimeShader.setFloatUniform("uIntensity", shaderCfg.intensity.coerceIn(0.15f, 1.0f))
                        runtimeShader.setFloatUniform("uGlow", shaderCfg.glow.coerceIn(0f, 1.0f))
                        if (shaderCfg.backdropPreset != ShaderBackdropPreset.WATER_RIPPLE &&
                            shaderCfg.backdropPreset != ShaderBackdropPreset.LIQUID_WAVES
                        ) {
                            runtimeShader.setFloatUniform("uTilt", tilt.x, tilt.y)
                        }
                        if (shaderCfg.backdropPreset != ShaderBackdropPreset.PLASMA &&
                            shaderCfg.backdropPreset != ShaderBackdropPreset.HOLOGRAPHIC_SURFACE &&
                            shaderCfg.backdropPreset != ShaderBackdropPreset.RETRO_SYNTHWAVE
                        ) {
                            runtimeShader.setFloatUniform("uTouch", touchNorm.x, touchNorm.y)
                        }
                        runtimeShader.setFloatUniform("uBg", cBg.red, cBg.green, cBg.blue)
                        runtimeShader.setFloatUniform("uC1", pal1.red, pal1.green, pal1.blue)
                        runtimeShader.setFloatUniform("uC2", pal2.red, pal2.green, pal2.blue)
                        if (shaderCfg.backdropPreset != ShaderBackdropPreset.WATER_RIPPLE &&
                            shaderCfg.backdropPreset != ShaderBackdropPreset.LIQUID_WAVES
                        ) {
                            runtimeShader.setFloatUniform("uC3", pal3.red, pal3.green, pal3.blue)
                        }
                        drawRect(brush = shaderBrush)
                    }.isSuccess
                    if (!drawn) {
                        drawRect(
                            Brush.linearGradient(listOf(cBg, pal1.copy(alpha = 0.28f), pal2.copy(alpha = 0.22f)))
                        )
                    }
                }
                return@Box
            }
        }

        // 4. GPU-friendly Canvas procedural renderers (all 24 remaining + API 24-32 fallback)
        val particleLimit = PerformanceMonitor.effectiveParticleLimit(
            profile.performance,
            shaderCfg.particleCount,
            capabilities.isLowRamDevice
        )
        val noiseBrush = if (shaderCfg.backdropPreset == ShaderBackdropPreset.NOISE ||
            shaderCfg.backdropPreset == ShaderBackdropPreset.FILM_GRAIN
        ) {
            rememberProceduralNoiseBrush(
                isDark = isDark,
                intensity = shaderCfg.intensity,
                seed = if (shaderCfg.backdropPreset == ShaderBackdropPreset.FILM_GRAIN) 99 else 41
            )
        } else null

        val wavePath = remember { Path() }
        val rngPoints = remember(particleLimit) {
            val r = Random(2025)
            List(particleLimit.coerceAtLeast(8)) {
                Triple(r.nextFloat(), r.nextFloat(), 0.35f + r.nextFloat() * 0.65f)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = shaderOverlayAlpha }
                .then(blurMod)
        ) {
            val w = size.width
            val h = size.height
            val shiftX = tilt.x * 28f
            val shiftY = tilt.y * 28f
            val amp = shaderCfg.intensity.coerceIn(0.2f, 1f)
            val glowAlpha = shaderCfg.glow.coerceIn(0f, 1f)

            if (!hasBuiltInWallpaper) {
                drawRect(color = cBg)
            }

            when (shaderCfg.backdropPreset) {
                ShaderBackdropPreset.AURORA,
                ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT,
                ShaderBackdropPreset.NEBULA,
                ShaderBackdropPreset.SMOKE -> {
                    val base = if (shaderCfg.backdropPreset == ShaderBackdropPreset.NEBULA && isDark) Color(0xFF070316) else cBg
                    drawRect(base)
                    val cx1 = w * (0.25f + 0.16f * cos(timePhase)) + shiftX
                    val cy1 = h * (0.20f + 0.10f * sin(timePhase)) + shiftY
                    drawCircle(
                        Brush.radialGradient(
                            listOf(c1.copy(alpha = (if (isDark) 0.45f else 0.30f) * amp), Color.Transparent),
                            Offset(cx1, cy1), size.maxDimension * 0.62f
                        ), size.maxDimension * 0.62f, Offset(cx1, cy1)
                    )
                    val cx2 = w * (0.78f - 0.14f * sin(timePhase)) - shiftX
                    val cy2 = h * (0.76f + 0.10f * cos(timePhase)) - shiftY
                    drawCircle(
                        Brush.radialGradient(
                            listOf(c2.copy(alpha = (if (isDark) 0.40f else 0.26f) * amp), Color.Transparent),
                            Offset(cx2, cy2), size.maxDimension * 0.58f
                        ), size.maxDimension * 0.58f, Offset(cx2, cy2)
                    )
                    val cx3 = w * (touchNorm.x * 0.5f + 0.25f)
                    val cy3 = h * (touchNorm.y * 0.5f + 0.25f)
                    drawCircle(
                        Brush.radialGradient(
                            listOf(c3.copy(alpha = (if (isDark) 0.32f else 0.22f) * amp), Color.Transparent),
                            Offset(cx3, cy3), size.maxDimension * 0.48f
                        ), size.maxDimension * 0.48f, Offset(cx3, cy3)
                    )
                }

                ShaderBackdropPreset.LIQUID_WAVES -> {
                    listOf(c1, c2, c3).forEachIndexed { idx, col ->
                        val baseH = h * (0.50f + idx * 0.14f)
                        val wAmp = (28f + idx * 14f) * amp
                        wavePath.reset()
                        wavePath.moveTo(0f, h)
                        wavePath.lineTo(0f, baseH)
                        var x = 0f
                        while (x <= w + 40f) {
                            val a = (x / w) * 2.2f * PI.toFloat() + timePhase + idx * 1.4f
                            wavePath.lineTo(x, baseH + sin(a) * wAmp + shiftY * 0.4f)
                            x += 40f
                        }
                        wavePath.lineTo(w, h)
                        wavePath.close()
                        drawPath(wavePath, col.copy(alpha = (if (isDark) 0.28f else 0.18f) * amp))
                    }
                }

                ShaderBackdropPreset.PLASMA, ShaderBackdropPreset.HOLOGRAPHIC_SURFACE -> {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(
                                c1.copy(alpha = 0.28f * amp),
                                c2.copy(alpha = 0.24f * amp),
                                c3.copy(alpha = 0.28f * amp)
                            ),
                            start = Offset(w * (0.5f + 0.5f * cos(timePhase)), 0f),
                            end = Offset(w * (0.5f - 0.5f * cos(timePhase)), h)
                        )
                    )
                    drawCircle(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.16f * glowAlpha), Color.Transparent),
                            Offset(w * touchNorm.x, h * touchNorm.y), size.minDimension * 0.55f
                        ), size.minDimension * 0.55f, Offset(w * touchNorm.x, h * touchNorm.y)
                    )
                }

                ShaderBackdropPreset.FIRE -> {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                cBg,
                                Color(0xFF9D0208).copy(alpha = 0.35f * amp),
                                Color(0xFFFF6B00).copy(alpha = 0.42f * amp)
                            )
                        )
                    )
                    for (i in 0 until 5) {
                        val fx = w * (0.14f + i * 0.18f) + sin(timePhase * 2f + i) * 24f
                        val fy = h * (0.78f - 0.12f * absSin(timePhase + i * 0.8f))
                        drawCircle(
                            Brush.radialGradient(
                                listOf(Color(0xFFFFBA08).copy(alpha = 0.30f * amp), Color.Transparent),
                                Offset(fx, fy), size.minDimension * 0.32f
                            ), size.minDimension * 0.32f, Offset(fx, fy)
                        )
                    }
                }

                ShaderBackdropPreset.WATER_RIPPLE -> {
                    val center = Offset(w * touchNorm.x, h * touchNorm.y)
                    for (ring in 1..5) {
                        val phaseR = ((timePhase / (2f * PI.toFloat())) + ring * 0.2f) % 1f
                        drawCircle(
                            color = c1.copy(alpha = (1f - phaseR) * 0.35f * amp),
                            radius = size.maxDimension * 0.65f * phaseR,
                            center = center,
                            style = Stroke(width = (3.dp.toPx() * (1f - phaseR * 0.5f)))
                        )
                    }
                }

                ShaderBackdropPreset.GALAXY, ShaderBackdropPreset.STAR_FIELD -> {
                    if (isDark) drawRect(Color(0xFF04060E))
                    if (shaderCfg.backdropPreset == ShaderBackdropPreset.GALAXY) {
                        drawCircle(
                            Brush.radialGradient(
                                listOf(c1.copy(alpha = 0.32f * amp), c3.copy(alpha = 0.18f * amp), Color.Transparent),
                                Offset(w * 0.5f + shiftX, h * 0.42f + shiftY), size.maxDimension * 0.58f
                            ), size.maxDimension * 0.58f, Offset(w * 0.5f + shiftX, h * 0.42f + shiftY)
                        )
                    }
                    rngPoints.forEachIndexed { idx, (px, py, z) ->
                        val sx = ((px + timePhase * 0.015f * z) % 1f) * w + shiftX * z * 0.6f
                        val sy = py * h + shiftY * z * 0.6f
                        val twinkle = 0.4f + 0.6f * absSin(timePhase * 2f + idx)
                        drawCircle(
                            color = (if (isDark) Color.White else c1).copy(alpha = twinkle * 0.65f * amp),
                            radius = (1.2f + z * 2.2f).dp.toPx(),
                            center = Offset(sx, sy)
                        )
                    }
                }

                ShaderBackdropPreset.PARTICLE_NETWORK -> {
                    val pts = rngPoints.take(18).mapIndexed { i, (px, py, z) ->
                        Offset(
                            w * (px + 0.06f * sin(timePhase + i * 0.9f)) + shiftX * z * 0.5f,
                            h * (py + 0.05f * cos(timePhase * 0.9f + i)) + shiftY * z * 0.5f
                        )
                    }
                    val maxDist = size.minDimension * 0.30f
                    for (i in pts.indices) {
                        for (j in i + 1 until pts.size) {
                            val dist = (pts[i] - pts[j]).getDistance()
                            if (dist < maxDist) {
                                val lineAlpha = (1f - dist / maxDist) * 0.28f * amp
                                drawLine(c1.copy(alpha = lineAlpha), pts[i], pts[j], strokeWidth = 1.dp.toPx())
                            }
                        }
                        drawCircle(c2.copy(alpha = 0.65f * amp), 3.dp.toPx(), pts[i])
                    }
                }

                ShaderBackdropPreset.DIGITAL_RAIN -> {
                    val cols = 18
                    val colW = w / cols
                    for (i in 0 until cols) {
                        val speed = 0.6f + (i % 5) * 0.24f
                        val headY = (((timePhase / (2f * PI.toFloat())) * speed + i * 0.19f) % 1.25f) * h
                        drawLine(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, c1.copy(alpha = 0.45f * amp), c2.copy(alpha = 0.80f * amp)),
                                startY = headY - h * 0.28f,
                                endY = headY
                            ),
                            start = Offset(i * colW + colW * 0.5f, (headY - h * 0.28f).coerceAtLeast(0f)),
                            end = Offset(i * colW + colW * 0.5f, headY.coerceAtMost(h)),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }

                ShaderBackdropPreset.CIRCUIT_BOARD, ShaderBackdropPreset.ANIMATED_GRID -> {
                    val step = (44.dp.toPx()).coerceAtLeast(36f)
                    val offset = (timePhase / (2f * PI.toFloat())) * step
                    val gridCol = c1.copy(alpha = 0.16f * amp)
                    var x = -step + offset
                    while (x < w + step) {
                        drawLine(gridCol, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                        x += step
                    }
                    var y = -step + offset
                    while (y < h + step) {
                        drawLine(gridCol, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        y += step
                    }
                    if (shaderCfg.backdropPreset == ShaderBackdropPreset.CIRCUIT_BOARD) {
                        rngPoints.take(14).forEachIndexed { idx, (px, py, _) ->
                            val nx = (px * w / step).toInt() * step + offset
                            val ny = (py * h / step).toInt() * step + offset
                            drawCircle(
                                (if (idx % 2 == 0) c1 else c2).copy(alpha = 0.55f * amp),
                                3.5.dp.toPx(), Offset(nx, ny)
                            )
                        }
                    }
                }

                ShaderBackdropPreset.NOISE, ShaderBackdropPreset.FILM_GRAIN -> {
                    drawRect(
                        Brush.verticalGradient(listOf(cBg, lerp(cBg, c1, 0.08f * amp)))
                    )
                    if (noiseBrush != null) drawRect(brush = noiseBrush)
                }

                ShaderBackdropPreset.LIGHT_RAYS -> {
                    val origin = Offset(w * 0.2f + shiftX, -h * 0.1f)
                    for (i in 0 until 6) {
                        val xEnd = w * (0.1f + i * 0.22f + 0.06f * sin(timePhase + i))
                        drawLine(
                            Brush.linearGradient(
                                listOf(c1.copy(alpha = 0.22f * amp * glowAlpha), Color.Transparent),
                                origin, Offset(xEnd, h)
                            ),
                            origin, Offset(xEnd, h), strokeWidth = 52.dp.toPx()
                        )
                    }
                }

                ShaderBackdropPreset.ANIMATED_GEOMETRIC_SHAPES -> {
                    for (i in 0 until 6) {
                        val gx = w * (0.15f + (i * 0.17f) % 0.78f) + shiftX * 0.4f
                        val gy = h * (0.12f + (i * 0.21f) % 0.78f) + sin(timePhase + i) * 20f
                        val sz = (48f + (i % 3) * 24f).dp.toPx()
                        val col = listOf(c1, c2, c3)[i % 3].copy(alpha = 0.16f * amp)
                        drawRect(col, Offset(gx - sz / 2f, gy - sz / 2f), Size(sz, sz), style = Stroke(2.dp.toPx()))
                    }
                }

                ShaderBackdropPreset.ORGANIC_SHAPES, ShaderBackdropPreset.FLOATING_ORBS -> {
                    for (i in 0 until 7) {
                        val t = timePhase * (0.7f + (i % 3) * 0.3f) + i * 0.9f
                        val cx = w * ((0.14f + (i * 0.22f) % 0.76f) + 0.08f * cos(t)) + shiftX * 0.6f
                        val cy = h * ((0.16f + (i * 0.23f) % 0.72f) + 0.08f * sin(t * 0.9f)) + shiftY * 0.6f
                        val rad = size.minDimension * (0.14f + (i % 3) * 0.06f)
                        val orbCol = listOf(c1, c2, c3)[i % 3]
                        drawCircle(
                            Brush.radialGradient(
                                listOf(orbCol.copy(alpha = (if (isDark) 0.30f else 0.20f) * amp), Color.Transparent),
                                Offset(cx, cy), rad
                            ), rad, Offset(cx, cy)
                        )
                    }
                }

                ShaderBackdropPreset.RETRO_SYNTHWAVE -> {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A0533), Color(0xFF5A189A).copy(alpha = 0.7f), Color(0xFFFF006E).copy(alpha = 0.45f))
                        )
                    )
                    val horizon = h * 0.56f
                    drawCircle(
                        Brush.verticalGradient(listOf(Color(0xFFFFBE0B), Color(0xFFFF006E))),
                        size.minDimension * 0.20f, Offset(w * 0.5f, horizon - 40f)
                    )
                    for (i in 1..8) {
                        val t = i / 8f
                        val y = horizon + (h - horizon) * (t * t)
                        drawLine(Color(0xFF00E5FF).copy(alpha = 0.35f * amp), Offset(0f, y), Offset(w, y), 1.5f)
                    }
                }

                ShaderBackdropPreset.METALLIC_SURFACE -> {
                    drawRect(
                        Brush.linearGradient(
                            listOf(
                                if (isDark) Color(0xFF1C1F26) else Color(0xFFDCE2EB),
                                if (isDark) Color(0xFF333945) else Color(0xFFF8FAFC),
                                if (isDark) Color(0xFF12151C) else Color(0xFFC5CDD9)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        )
                    )
                    val sheenX = w * (0.2f + 0.6f * absSin(timePhase * 0.5f))
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.14f * amp), Color.Transparent),
                            startX = sheenX - w * 0.22f,
                            endX = sheenX + w * 0.22f
                        )
                    )
                }

                ShaderBackdropPreset.ABSTRACT_3D -> {
                    for (i in 0 until 5) {
                        val cx = w * (0.2f + i * 0.15f) + shiftX * (i - 2) * 0.3f
                        val cy = h * (0.35f + 0.18f * sin(timePhase + i * 1.1f)) + shiftY * 0.4f
                        val rad = size.minDimension * (0.16f + (i % 2) * 0.08f)
                        drawCircle(
                            Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.35f * amp), listOf(c1, c2, c3)[i % 3].copy(alpha = 0.45f * amp), Color.Transparent),
                                Offset(cx - rad * 0.25f, cy - rad * 0.25f), rad
                            ), rad, Offset(cx, cy)
                        )
                    }
                }

                ShaderBackdropPreset.SYSTEM_CLEAN, ShaderBackdropPreset.LOCAL_IMAGE -> Unit
            }
        }
    }
}

private fun absSin(v: Float): Float = kotlin.math.abs(sin(v))

/**
 * Lightweight, 100% crash-free live animated thumbnail preview for any ShaderBackdropPreset.
 * Designed for galleries inside Appearance & Animations without spawning AGSL shaders per tile.
 */
@Composable
fun AnimatedShaderPreviewTile(
    preset: ShaderBackdropPreset,
    isDark: Boolean,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "preview_${preset.name}")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_phase_${preset.name}"
    )

    val points = remember(preset) {
        val r = Random(preset.ordinal * 31 + 17)
        List(14) { Triple(r.nextFloat(), r.nextFloat(), 0.35f + r.nextFloat() * 0.65f) }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w < 2f || h < 2f) return@Canvas
        val bg = if (isDark) Color(0xFF0A0F1F) else Color(0xFF142038)
        drawRect(bg)

        when (preset) {
            ShaderBackdropPreset.SYSTEM_CLEAN -> {
                drawRect(if (isDark) Color(0xFF141821) else Color(0xFFEAF0F8))
            }
            ShaderBackdropPreset.AURORA,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT,
            ShaderBackdropPreset.NEBULA -> {
                val cA = if (preset == ShaderBackdropPreset.NEBULA) Color(0xFF7C3AED) else primary
                val cB = if (preset == ShaderBackdropPreset.NEBULA) Color(0xFFEC4899) else secondary
                val cC = if (preset == ShaderBackdropPreset.NEBULA) Color(0xFF38BDF8) else tertiary
                drawCircle(
                    Brush.radialGradient(listOf(cA.copy(0.85f), Color.Transparent), Offset(w * (0.28f + 0.18f * cos(phase)), h * (0.35f + 0.16f * sin(phase))), w * 0.68f),
                    w * 0.68f, Offset(w * (0.28f + 0.18f * cos(phase)), h * (0.35f + 0.16f * sin(phase)))
                )
                drawCircle(
                    Brush.radialGradient(listOf(cB.copy(0.80f), Color.Transparent), Offset(w * (0.72f - 0.16f * sin(phase)), h * (0.62f - 0.16f * cos(phase))), w * 0.65f),
                    w * 0.65f, Offset(w * (0.72f - 0.16f * sin(phase)), h * (0.62f - 0.16f * cos(phase)))
                )
                drawCircle(
                    Brush.radialGradient(listOf(cC.copy(0.55f), Color.Transparent), Offset(w * 0.5f, h * (0.22f + 0.25f * absSin(phase))), w * 0.50f),
                    w * 0.50f, Offset(w * 0.5f, h * (0.22f + 0.25f * absSin(phase)))
                )
            }
            ShaderBackdropPreset.LIQUID_WAVES,
            ShaderBackdropPreset.WATER_RIPPLE -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF0A2463), Color(0xFF1E88E5))))
                for (i in 0..2) {
                    val path = Path()
                    val yBase = h * (0.34f + i * 0.22f)
                    path.moveTo(0f, h)
                    path.lineTo(0f, yBase)
                    val steps = 16
                    for (s in 0..steps) {
                        val x = w * s / steps
                        val y = yBase + sin(s * 0.6f + phase + i * 1.4f) * (h * 0.11f)
                        path.lineTo(x, y)
                    }
                    path.lineTo(w, h)
                    path.close()
                    drawPath(path, listOf(Color(0xFF38BDF8), Color(0xFF60A5FA), Color(0xFF93C5FD))[i].copy(alpha = 0.48f))
                }
            }
            ShaderBackdropPreset.FIRE -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1E0804), Color(0xFF5A1103))))
                for (i in 0..3) {
                    val cx = w * (0.22f + i * 0.19f + 0.06f * sin(phase + i))
                    val cy = h * (0.78f - 0.18f * absSin(phase * 1.4f + i))
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0xFFFFD166).copy(0.90f), Color(0xFFFF4500).copy(0.65f), Color.Transparent), Offset(cx, cy), w * 0.34f),
                        w * 0.34f, Offset(cx, cy)
                    )
                }
            }
            ShaderBackdropPreset.PLASMA,
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE -> {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF00F5D4), Color(0xFF6366F1), Color(0xFFFF79C6), Color(0xFF38BDF8)),
                        start = Offset(w * sin(phase) * 0.4f, 0f),
                        end = Offset(w * (0.8f + 0.2f * cos(phase)), h)
                    )
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color.White.copy(0.42f), Color.Transparent), Offset(w * (0.5f + 0.3f * cos(phase)), h * 0.45f), w * 0.45f),
                    w * 0.45f, Offset(w * (0.5f + 0.3f * cos(phase)), h * 0.45f)
                )
            }
            ShaderBackdropPreset.RETRO_SYNTHWAVE -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF14002E), Color(0xFF4A005F), Color(0xFFFF0080))))
                val sunR = size.minDimension * 0.28f
                drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF2A85))), sunR, Offset(w * 0.5f, h * 0.42f))
                val horizon = h * 0.58f
                val drift = (phase / (2f * PI.toFloat())) * (h * 0.14f)
                for (i in 0..4) {
                    val y = horizon + ((i * h * 0.14f + drift) % (h * 0.44f))
                    drawLine(Color(0xFF00F5FF).copy(0.75f), Offset(0f, y), Offset(w, y), 1.5f)
                }
            }
            ShaderBackdropPreset.DIGITAL_RAIN -> {
                drawRect(Color(0xFF040D08))
                for (i in 0 until 9) {
                    val x = w * (i + 0.5f) / 9f
                    val y = ((phase / (2f * PI.toFloat()) + i * 0.17f) % 1f) * (h * 1.4f) - h * 0.2f
                    drawLine(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF22C55E), Color(0xFFBBF7D0)), y - h * 0.32f, y),
                        Offset(x, y - h * 0.32f), Offset(x, y), strokeWidth = 2.6f
                    )
                }
            }
            ShaderBackdropPreset.GALAXY,
            ShaderBackdropPreset.STAR_FIELD -> {
                drawRect(Color(0xFF050714))
                points.forEachIndexed { idx, (px, py, sp) ->
                    val tw = 0.35f + 0.65f * absSin(phase * 1.6f + idx)
                    val x = ((px + (phase / (2f * PI.toFloat())) * 0.12f * sp) % 1f) * w
                    drawCircle(Color.White.copy(alpha = tw), radius = 1.5f + sp * 2.2f, center = Offset(x, py * h))
                }
            }
            ShaderBackdropPreset.PARTICLE_NETWORK -> {
                drawRect(Color(0xFF0A1024))
                val coords = points.take(8).mapIndexed { i, (px, py, _) ->
                    Offset(w * (px + 0.08f * sin(phase + i)).coerceIn(0.08f, 0.92f), h * (py + 0.08f * cos(phase + i * 1.2f)).coerceIn(0.1f, 0.9f))
                }
                for (i in coords.indices) {
                    for (j in i + 1 until coords.size) {
                        if ((coords[i] - coords[j]).getDistance() < size.minDimension * 0.58f) {
                            drawLine(primary.copy(alpha = 0.45f), coords[i], coords[j], 1.2f)
                        }
                    }
                    drawCircle(secondary, 3.5f, coords[i])
                }
            }
            ShaderBackdropPreset.FLOATING_ORBS,
            ShaderBackdropPreset.ABSTRACT_3D -> {
                listOf(primary, secondary, tertiary).forEachIndexed { i, col ->
                    val cx = w * (0.28f + i * 0.22f + 0.09f * cos(phase + i))
                    val cy = h * (0.35f + 0.24f * sin(phase + i * 1.5f))
                    val r = size.minDimension * (0.20f + (i % 2) * 0.07f)
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(0.75f), col.copy(0.85f), col.copy(0.15f)), Offset(cx - r * 0.3f, cy - r * 0.3f), r), r, Offset(cx, cy))
                }
            }
            ShaderBackdropPreset.LIGHT_RAYS -> {
                drawRect(Color(0xFF0B1426))
                for (i in 0..3) {
                    val x = w * (0.15f + i * 0.24f + 0.08f * sin(phase + i))
                    drawLine(Brush.verticalGradient(listOf(primary.copy(0.65f), Color.Transparent), 0f, h), Offset(x - 16f, 0f), Offset(x + 28f, h), strokeWidth = 18f)
                }
            }
            ShaderBackdropPreset.CIRCUIT_BOARD,
            ShaderBackdropPreset.ANIMATED_GRID -> {
                drawRect(Color(0xFF06101B))
                val step = (size.minDimension / 5f).coerceAtLeast(10f)
                var gx = 0f
                while (gx <= w) {
                    drawLine(Color(0xFF38BDF8).copy(0.28f), Offset(gx, 0f), Offset(gx, h), 1f)
                    gx += step
                }
                var gy = (phase / (2f * PI.toFloat())) * step
                while (gy <= h) {
                    drawLine(Color(0xFF38BDF8).copy(0.32f), Offset(0f, gy), Offset(w, gy), 1f)
                    gy += step
                }
                drawCircle(Color(0xFF22D3EE), 4f, Offset(w * absSin(phase), h * 0.5f))
            }
            ShaderBackdropPreset.METALLIC_SURFACE -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF1E222B), Color(0xFF525A6A), Color(0xFF141820))))
                val sx = w * absSin(phase * 0.6f)
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(0.36f), Color.Transparent), sx - w * 0.22f, sx + w * 0.22f))
            }
            ShaderBackdropPreset.SMOKE -> {
                drawRect(Color(0xFF111319))
                for (i in 0..3) {
                    val cx = w * (0.25f + i * 0.16f)
                    val cy = h * (0.68f - 0.35f * absSin(phase * 0.7f + i * 0.8f))
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(0.24f), Color.Transparent), Offset(cx, cy), w * 0.42f), w * 0.42f, Offset(cx, cy))
                }
            }
            ShaderBackdropPreset.ORGANIC_SHAPES,
            ShaderBackdropPreset.ANIMATED_GEOMETRIC_SHAPES -> {
                drawRect(Color(0xFF0E162A))
                drawCircle(primary.copy(0.65f), size.minDimension * 0.28f, Offset(w * 0.36f, h * (0.45f + 0.14f * sin(phase))))
                drawCircle(secondary.copy(0.60f), size.minDimension * 0.22f, Offset(w * 0.68f, h * (0.55f - 0.14f * cos(phase))))
            }
            else -> {
                drawRect(
                    Brush.linearGradient(
                        listOf(primary.copy(0.65f), secondary.copy(0.55f), tertiary.copy(0.50f)),
                        start = Offset(0f, h * absSin(phase) * 0.4f),
                        end = Offset(w, h)
                    )
                )
            }
        }
    }
}

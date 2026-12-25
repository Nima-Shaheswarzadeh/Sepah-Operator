package com.example.engine

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.cos
import kotlin.math.sin

/**
 * Central Motion Engine covering all 33 MotionPresets, configurable physics parameters
 * (mass, stiffness, damping, friction, easing, amplitude), and interactive effect modifiers.
 */
object MotionEngine {

    fun easingFor(option: EasingCurveOption): Easing = when (option) {
        EasingCurveOption.FAST_OUT_SLOW_IN -> FastOutSlowInEasing
        EasingCurveOption.LINEAR -> LinearEasing
        EasingCurveOption.EASE_IN -> FastOutLinearInEasing
        EasingCurveOption.EASE_OUT -> LinearOutSlowInEasing
        EasingCurveOption.OVERSHOOT -> CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    }

    private fun durationMs(cfg: AnimationEngineConfig, factor: Float = 1f): Int =
        (cfg.durationMs * cfg.speedMultiplier * factor).toInt().coerceIn(50, 1200)

    fun contentTransform(
        cfg: AnimationEngineConfig,
        preset: MotionPreset = cfg.primaryPreset,
        isRtl: Boolean = true,
        reducedMotion: Boolean = false
    ): ContentTransform {
        if (reducedMotion || preset == MotionPreset.NONE) {
            return EnterTransition.None togetherWith ExitTransition.None
        }
        val d = durationMs(cfg)
        val easing = easingFor(cfg.easingCurve)
        val dir = if (isRtl) -1 else 1
        val damping = cfg.damping.coerceIn(0.35f, 1.0f)
        val stiffness = cfg.stiffness.coerceIn(100f, 900f)

        return when (preset) {
            MotionPreset.SPRING, MotionPreset.BOUNCE, MotionPreset.ELASTIC -> (
                fadeIn(tween(d, easing = easing)) + scaleIn(
                    initialScale = if (preset == MotionPreset.ELASTIC) 0.88f else 0.94f,
                    animationSpec = spring(
                        dampingRatio = if (preset == MotionPreset.BOUNCE) 0.55f else damping,
                        stiffness = stiffness
                    )
                )
                ) togetherWith (fadeOut(tween(d / 2)) + scaleOut(targetScale = 0.96f, animationSpec = tween(d / 2)))

            MotionPreset.SLIDE, MotionPreset.PARALLAX, MotionPreset.SCROLL_ANIMATION -> (
                slideInHorizontally(tween(d, easing = easing)) { (it / 4) * dir } + fadeIn(tween(d))
                ) togetherWith (
                slideOutHorizontally(tween(d, easing = easing)) { (-it / 5) * dir } + fadeOut(tween(d / 2))
                )

            MotionPreset.SCALE, MotionPreset.ZOOM, MotionPreset.HERO_TRANSITION, MotionPreset.SHARED_ELEMENT -> (
                scaleIn(
                    initialScale = if (preset == MotionPreset.ZOOM) 0.84f else 0.92f,
                    animationSpec = tween(d, easing = easing)
                ) + fadeIn(tween(d))
                ) togetherWith (
                scaleOut(targetScale = 1.05f, animationSpec = tween(d / 2)) + fadeOut(tween(d / 2))
                )

            MotionPreset.STAGGER, MotionPreset.FLOATING, MotionPreset.WAVE, MotionPreset.DYNAMIC_LAYOUT -> (
                slideInVertically(tween(d, easing = easing)) { it / 5 } + fadeIn(tween(d))
                ) togetherWith (
                slideOutVertically(tween(d / 2)) { -it / 8 } + fadeOut(tween(d / 2))
                )

            MotionPreset.ROTATION, MotionPreset.FLIP, MotionPreset.MORPH, MotionPreset.LIQUID_MOTION -> (
                expandVertically(tween(d, easing = easing)) + scaleIn(
                    initialScale = 0.93f,
                    animationSpec = spring(dampingRatio = damping, stiffness = stiffness)
                ) + fadeIn(tween(d))
                ) togetherWith (
                shrinkVertically(tween(d / 2)) + fadeOut(tween(d / 2))
                )

            else -> fadeIn(tween(d, easing = easing)) togetherWith fadeOut(tween(d / 2))
        }
    }

    fun enterTransition(
        cfg: AnimationEngineConfig,
        preset: MotionPreset = cfg.pageEnter,
        reducedMotion: Boolean = false
    ): EnterTransition {
        if (reducedMotion || preset == MotionPreset.NONE) return EnterTransition.None
        val d = durationMs(cfg)
        val easing = easingFor(cfg.easingCurve)
        return when (preset) {
            MotionPreset.SLIDE, MotionPreset.PARALLAX -> slideInHorizontally(tween(d, easing = easing)) { it / 4 } + fadeIn(tween(d))
            MotionPreset.SCALE, MotionPreset.ZOOM, MotionPreset.HERO_TRANSITION -> scaleIn(initialScale = 0.92f, animationSpec = tween(d, easing = easing)) + fadeIn(tween(d))
            MotionPreset.STAGGER, MotionPreset.WAVE, MotionPreset.FLOATING -> slideInVertically(tween(d, easing = easing)) { it / 4 } + expandVertically(tween(d)) + fadeIn(tween(d))
            MotionPreset.SPRING, MotionPreset.BOUNCE, MotionPreset.ELASTIC -> fadeIn(tween(d)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = cfg.damping.coerceIn(0.45f, 1f), stiffness = cfg.stiffness.coerceIn(120f, 900f))
            )
            else -> fadeIn(tween(d, easing = easing))
        }
    }

    fun exitTransition(
        cfg: AnimationEngineConfig,
        preset: MotionPreset = cfg.pageExit,
        reducedMotion: Boolean = false
    ): ExitTransition {
        if (reducedMotion || preset == MotionPreset.NONE) return ExitTransition.None
        val d = durationMs(cfg, 0.78f)
        return when (preset) {
            MotionPreset.SLIDE, MotionPreset.PARALLAX -> slideOutHorizontally(tween(d)) { -it / 5 } + fadeOut(tween(d))
            MotionPreset.SCALE, MotionPreset.ZOOM -> scaleOut(targetScale = 0.95f, animationSpec = tween(d)) + fadeOut(tween(d))
            MotionPreset.STAGGER, MotionPreset.WAVE -> shrinkVertically(tween(d)) + fadeOut(tween(d))
            else -> fadeOut(tween(d))
        }
    }
}

/**
 * Interactive press bounce / magnetic scale micro-interaction.
 */
fun Modifier.bayganMagneticTouch(enabled: Boolean): Modifier = composed {
    if (!enabled) return@composed this
    var pressed by remember { mutableStateOf(false) }
    this
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }
            )
        }
        .graphicsLayer {
            val s = if (pressed) 0.965f else 1f
            scaleX = s
            scaleY = s
        }
}

/**
 * Real device tilt 3D perspective effect for cards when Tilt 3D is enabled.
 */
fun Modifier.bayganTilt3D(enabled: Boolean, strengthDeg: Float = 4.5f): Modifier = composed {
    if (!enabled) return@composed this
    val tilt by rememberDeviceTilt(enabled = true)
    this.graphicsLayer {
        cameraDistance = 14f * density
        rotationY = tilt.x * strengthDeg
        rotationX = -tilt.y * strengthDeg
    }
}

/**
 * Subtle sweeping shimmer sheen overlay.
 */
fun Modifier.bayganShimmerOverlay(enabled: Boolean, alpha: Float = 0.14f): Modifier = composed {
    if (!enabled) return@composed this
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val shift by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    this.drawWithContent {
        drawContent()
        val x = size.width * shift
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = alpha), Color.Transparent),
                start = Offset(x - size.width * 0.25f, 0f),
                end = Offset(x + size.width * 0.25f, size.height)
            )
        )
    }
}

/**
 * Rotating border beam highlight inspired by Magic UI Border Beam / Android Liquid Glass rims.
 */
fun Modifier.bayganAnimatedBeam(
    enabled: Boolean,
    primary: Color,
    secondary: Color
): Modifier = composed {
    if (!enabled) return@composed this
    val infinite = rememberInfiniteTransition(label = "border_beam")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beam_angle"
    )
    this.drawWithContent {
        drawContent()
        val cx = size.width * 0.5f + cos(angle) * size.width * 0.48f
        val cy = size.height * 0.5f + sin(angle) * size.height * 0.48f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primary.copy(alpha = 0.22f), secondary.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(cx, cy),
                radius = size.maxDimension * 0.45f
            ),
            radius = size.maxDimension * 0.45f,
            center = Offset(cx, cy)
        )
    }
}

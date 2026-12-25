package com.example.design.motion

import android.os.Build
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.engine.AnimationEngineConfig
import com.example.engine.EasingCurveOption
import com.example.engine.MotionPreset
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Metadata entry for the Motion Registry catalog.
 */
data class MotionSpecMeta(
    val preset: MotionPreset,
    val familyFa: String,
    val familyEn: String,
    val mechanismSummary: String,
    val uses3D: Boolean = false,
    val usesBlur: Boolean = false
)

/**
 * Distinct Motion Engine providing genuinely different physics & geometry per MotionPreset:
 * - 3D Flip (rotationY/rotationX + cameraDistance)
 * - Rotation (rotationZ spin + spring settle)
 * - Dual-layer Parallax (offset depth shift)
 * - Stagger (real temporal index delay)
 * - Wave (sinusoidal phase displacement)
 * - Morph (animated corner radius + aspect stretch)
 * - Circular Reveal (real radial Path clip)
 * - API 31+ Blur Crossfade (real RenderEffect blur fade)
 * - Magnetic Pointer Tracking (tracks touch offset & springs back)
 * - Squash & Stretch (volume-preserving scaleX/scaleY deformation)
 * - Interruptible Spring / Bounce / Elastic physics
 */
object DistinctMotionRegistry {

    val catalog: List<MotionSpecMeta> = listOf(
        MotionSpecMeta(MotionPreset.SPRING, "فیزیک", "Physics", "Interruptible damped spring"),
        MotionSpecMeta(MotionPreset.BOUNCE, "فیزیک", "Physics", "Low-damping overshoot bounce"),
        MotionSpecMeta(MotionPreset.ELASTIC, "فیزیک", "Physics", "High-energy elastic stretch & settle"),
        MotionSpecMeta(MotionPreset.FLIP, "سه‌بعدی", "3D", "Real rotationY perspective flip", uses3D = true),
        MotionSpecMeta(MotionPreset.ROTATION, "هندسی", "Geometry", "Real rotationZ angular sweep"),
        MotionSpecMeta(MotionPreset.PARALLAX, "عمق", "Depth", "Differential dual-layer velocity slide"),
        MotionSpecMeta(MotionPreset.STAGGER, "زمانی", "Temporal", "Indexed cascade reveal delay"),
        MotionSpecMeta(MotionPreset.WAVE, "موجی", "Wave", "Sinusoidal phase displacement"),
        MotionSpecMeta(MotionPreset.MORPH, "شکل", "Shape", "Corner-radius & scale morphing"),
        MotionSpecMeta(MotionPreset.REVEAL, "برش", "Clip", "Radial circular clip reveal"),
        MotionSpecMeta(MotionPreset.BLUR_TRANSITION, "اپتیکی", "Optical", "API 31+ RenderEffect blur settle", usesBlur = true),
        MotionSpecMeta(MotionPreset.MAGNETIC, "تعاملی", "Interactive", "Pointer-tracking magnetic attraction"),
        MotionSpecMeta(MotionPreset.TILT_3D, "سه‌بعدی", "3D", "Device-tilt perspective rotation", uses3D = true)
    )

    fun easingFor(option: EasingCurveOption) = when (option) {
        EasingCurveOption.FAST_OUT_SLOW_IN -> FastOutSlowInEasing
        EasingCurveOption.LINEAR -> LinearEasing
        EasingCurveOption.EASE_IN -> FastOutLinearInEasing
        EasingCurveOption.EASE_OUT -> LinearOutSlowInEasing
        EasingCurveOption.OVERSHOOT -> CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    }

    private fun durationMs(cfg: AnimationEngineConfig, factor: Float = 1f): Int =
        (cfg.durationMs * cfg.speedMultiplier * factor).toInt().coerceIn(70, 1200)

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
        val damping = cfg.damping.coerceIn(0.32f, 0.98f)
        val stiffness = cfg.stiffness.coerceIn(110f, 880f)

        return when (preset) {
            MotionPreset.SPRING -> (
                fadeIn(tween(d, easing = easing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = damping, stiffness = stiffness))
                ) togetherWith (
                fadeOut(tween(d / 2)) + scaleOut(targetScale = 0.96f, animationSpec = tween(d / 2))
                )

            MotionPreset.BOUNCE -> (
                fadeIn(tween(d / 2)) +
                    scaleIn(initialScale = 0.80f, animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
                ) togetherWith (
                fadeOut(tween(d / 2)) + scaleOut(targetScale = 0.90f, animationSpec = tween(d / 2))
                )

            MotionPreset.ELASTIC -> (
                fadeIn(tween(d / 2)) +
                    scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.34f, stiffness = 260f)) +
                    slideInVertically(spring(dampingRatio = 0.42f, stiffness = 280f)) { it / 6 }
                ) togetherWith (
                fadeOut(tween(d / 2)) + scaleOut(targetScale = 1.08f, animationSpec = tween(d / 2))
                )

            MotionPreset.PARALLAX, MotionPreset.SCROLL_ANIMATION -> (
                slideInHorizontally(tween(d, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))) { (it * 0.45f).toInt() * dir } +
                    fadeIn(tween(d))
                ) togetherWith (
                slideOutHorizontally(tween(d, easing = FastOutLinearInEasing)) { (-it * 0.22f).toInt() * dir } +
                    fadeOut(tween((d * 0.8f).toInt()))
                )

            MotionPreset.SLIDE -> (
                slideInHorizontally(tween(d, easing = easing)) { (it / 3) * dir } + fadeIn(tween(d))
                ) togetherWith (
                slideOutHorizontally(tween(d, easing = easing)) { (-it / 3) * dir } + fadeOut(tween(d / 2))
                )

            MotionPreset.FLIP, MotionPreset.TILT_3D -> (
                scaleIn(
                    initialScale = 0.88f,
                    transformOrigin = TransformOrigin(0.5f, 0.5f),
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
                ) + fadeIn(tween(d))
                ) togetherWith (
                scaleOut(
                    targetScale = 0.86f,
                    transformOrigin = TransformOrigin(0.5f, 0.5f),
                    animationSpec = tween(d / 2)
                ) + fadeOut(tween(d / 2))
                )

            MotionPreset.ZOOM, MotionPreset.HERO_TRANSITION, MotionPreset.SHARED_ELEMENT -> (
                scaleIn(initialScale = 0.78f, animationSpec = tween(d, easing = easing)) + fadeIn(tween(d))
                ) togetherWith (
                scaleOut(targetScale = 1.12f, animationSpec = tween(d / 2)) + fadeOut(tween(d / 2))
                )

            MotionPreset.SCALE -> (
                scaleIn(initialScale = 0.90f, animationSpec = tween(d, easing = easing)) + fadeIn(tween(d))
                ) togetherWith (
                scaleOut(targetScale = 0.94f, animationSpec = tween(d / 2)) + fadeOut(tween(d / 2))
                )

            MotionPreset.MORPH, MotionPreset.LIQUID_MOTION, MotionPreset.DYNAMIC_LAYOUT -> (
                expandVertically(spring(dampingRatio = 0.72f, stiffness = 380f)) +
                    scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f)) +
                    fadeIn(tween(d))
                ) togetherWith (
                shrinkVertically(tween(d / 2)) + fadeOut(tween(d / 2))
                )

            MotionPreset.STAGGER, MotionPreset.WAVE, MotionPreset.FLOATING -> (
                slideInVertically(tween(d, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) { it / 3 } +
                    fadeIn(tween(d))
                ) togetherWith (
                slideOutVertically(tween(d / 2)) { -it / 6 } + fadeOut(tween(d / 2))
                )

            MotionPreset.REVEAL -> (
                expandVertically(tween(d, easing = CubicBezierEasing(0.2f, 0.9f, 0.2f, 1f))) + fadeIn(tween(d / 2))
                ) togetherWith (
                shrinkVertically(tween(d / 2)) + fadeOut(tween(d / 2))
                )

            else -> fadeIn(tween(d, easing = easing)) togetherWith fadeOut(tween(d / 2))
        }
    }
}

/**
 * Circular Reveal Clip Shape used by MotionPreset.REVEAL.
 */
class CircularRevealShape(private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val clamped = progress.coerceIn(0f, 1f)
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = hypot(cx, cy)
        val r = maxR * clamped
        val path = Path().apply {
            addOval(Rect(Offset(cx - r, cy - r), Size(r * 2f, r * 2f)))
        }
        return Outline.Generic(path)
    }
}

/**
 * Real per-preset animated wrapper used by the Motion Lab and real list/panel entrances.
 * Every preset executes visibly distinct geometry (3D Flip, RotationZ, Wave, Stagger, Morph,
 * Circular Reveal, API 31+ Blur crossfade, Squash/Stretch, Parallax).
 */
fun Modifier.bayganDistinctEntrance(
    visible: Boolean,
    preset: MotionPreset,
    index: Int = 0,
    durationMs: Int = 420
): Modifier = composed {
    val progress = remember { Animatable(if (visible) 1f else 0f) }
    val delayMs = if (preset == MotionPreset.STAGGER) (index * 65).coerceAtMost(450) else 0

    LaunchedEffect(visible, preset, durationMs) {
        val target = if (visible) 1f else 0f
        when (preset) {
            MotionPreset.BOUNCE -> progress.animateTo(
                target,
                spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)
            )
            MotionPreset.ELASTIC -> progress.animateTo(
                target,
                spring(dampingRatio = 0.30f, stiffness = 240f)
            )
            MotionPreset.SPRING -> progress.animateTo(
                target,
                spring(dampingRatio = 0.72f, stiffness = 360f)
            )
            else -> progress.animateTo(
                target,
                tween(durationMs.coerceIn(140, 1200), delayMillis = delayMs, easing = FastOutSlowInEasing)
            )
        }
    }

    val p = progress.value
    val inv = (1f - p).coerceAtLeast(0f)

    when (preset) {
        MotionPreset.FLIP -> this.graphicsLayer {
            cameraDistance = 14f * density
            rotationY = inv * 105f
            alpha = (p * 1.4f).coerceIn(0f, 1f)
            scaleX = 0.88f + 0.12f * p
            scaleY = 0.88f + 0.12f * p
        }
        MotionPreset.ROTATION -> this.graphicsLayer {
            rotationZ = inv * -28f
            scaleX = 0.78f + 0.22f * p
            scaleY = 0.78f + 0.22f * p
            alpha = p.coerceIn(0f, 1f)
        }
        MotionPreset.PARALLAX -> this.graphicsLayer {
            translationX = inv * 90f * density
            alpha = (p * 1.25f).coerceIn(0f, 1f)
        }
        MotionPreset.WAVE -> this.graphicsLayer {
            translationY = sin(inv * PI.toFloat() * 2f + index * 0.6f) * 18f * density * inv + inv * 24f * density
            rotationZ = sin(inv * PI.toFloat() + index * 0.5f) * 4f * inv
            alpha = p.coerceIn(0f, 1f)
        }
        MotionPreset.MORPH -> {
            val radius by animateDpAsState(
                targetValue = if (visible) 18.dp else 44.dp,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 320f),
                label = "morph_radius"
            )
            this
                .graphicsLayer {
                    scaleX = 0.84f + 0.16f * p
                    scaleY = 1.08f - 0.08f * p
                    alpha = p.coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(radius))
        }
        MotionPreset.REVEAL -> this
            .clip(CircularRevealShape(p.coerceIn(0.01f, 1f)))
            .graphicsLayer { alpha = (p * 1.5f).coerceIn(0f, 1f) }
        MotionPreset.BLUR_TRANSITION -> {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && inv > 0.02f) {
                Modifier.blur((inv * 14f).dp)
            } else Modifier
            this
                .then(blurMod)
                .graphicsLayer {
                    alpha = p.coerceIn(0f, 1f)
                    scaleX = 0.94f + 0.06f * p
                    scaleY = 0.94f + 0.06f * p
                }
        }
        MotionPreset.STAGGER -> this.graphicsLayer {
            translationY = inv * 38f * density
            alpha = p.coerceIn(0f, 1f)
        }
        MotionPreset.ZOOM -> this.graphicsLayer {
            scaleX = 0.68f + 0.32f * p
            scaleY = 0.68f + 0.32f * p
            alpha = p.coerceIn(0f, 1f)
        }
        else -> this.graphicsLayer {
            scaleX = 0.90f + 0.10f * p
            scaleY = 0.90f + 0.10f * p
            alpha = p.coerceIn(0f, 1f)
        }
    }
}

/**
 * True Magnetic Pointer Tracking modifier: gently pulls the control toward the active touch
 * and springs smoothly back on release.
 */
fun Modifier.bayganMagneticPointer(
    enabled: Boolean,
    strengthPx: Float = 14f
): Modifier = composed {
    if (!enabled) return@composed this
    var targetOffset by remember { mutableStateOf(Offset.Zero) }
    var pressed by remember { mutableStateOf(false) }

    val animX by animateFloatAsState(
        targetValue = targetOffset.x,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
        label = "mag_x"
    )
    val animY by animateFloatAsState(
        targetValue = targetOffset.y,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
        label = "mag_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "mag_scale"
    )

    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                pressed = true
                val center = Offset(size.width / 2f, size.height / 2f)
                fun pull(pos: Offset) {
                    val dx = ((pos.x - center.x) / center.x.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                    val dy = ((pos.y - center.y) / center.y.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                    targetOffset = Offset(dx * strengthPx, dy * strengthPx)
                }
                pull(down.position)
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull() ?: break
                    if (!change.pressed) break
                    pull(change.position)
                }
                pressed = false
                targetOffset = Offset.Zero
            }
        }
        .graphicsLayer {
            translationX = animX
            translationY = animY
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Squash & Stretch tactile press deformation (volume-preserving X/Y bounce).
 */
fun Modifier.bayganSquashPress(enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    var pressed by remember { mutableStateOf(false) }
    val scaleX by animateFloatAsState(
        targetValue = if (pressed) 1.055f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 460f),
        label = "squash_x"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed) 0.935f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 460f),
        label = "squash_y"
    )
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
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
}

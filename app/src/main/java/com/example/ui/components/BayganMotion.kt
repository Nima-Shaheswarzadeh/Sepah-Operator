package com.example.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.local.AnimationSpeed
import com.example.data.local.AnimationStyle

fun scaledDuration(baseMs: Int, speed: AnimationSpeed): Int =
    (baseMs * speed.durationMultiplier).toInt().coerceAtLeast(50)

fun bayganContentTransform(
    style: AnimationStyle,
    speed: AnimationSpeed,
    isRtl: Boolean = true
): ContentTransform {
    if (style == AnimationStyle.NONE) {
        return EnterTransition.None togetherWith ExitTransition.None
    }
    val d = scaledDuration(220, speed)
    val dir = if (isRtl) -1 else 1
    return when (style) {
        AnimationStyle.SPRING_BOUNCE -> (
            fadeIn(tween(d)) + scaleIn(
                initialScale = 0.95f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            ) togetherWith (fadeOut(tween(d / 2)) + scaleOut(targetScale = 0.97f, animationSpec = tween(d / 2)))

        AnimationStyle.SMOOTH_FADE ->
            fadeIn(tween(d)) togetherWith fadeOut(tween(d))

        AnimationStyle.SLIDE_HORIZONTAL -> (
            slideInHorizontally(tween(d)) { fullWidth -> (fullWidth / 5) * dir } + fadeIn(tween(d))
            ) togetherWith (
            slideOutHorizontally(tween(d)) { fullWidth -> (-fullWidth / 6) * dir } + fadeOut(tween(d / 2))
            )

        AnimationStyle.SCALE_ZOOM -> (
            scaleIn(initialScale = 0.92f, animationSpec = tween(d)) + fadeIn(tween(d))
            ) togetherWith (
            scaleOut(targetScale = 1.04f, animationSpec = tween(d / 2)) + fadeOut(tween(d / 2))
            )

        AnimationStyle.STAGGERED_WAVE -> (
            slideInVertically(tween(d)) { it / 6 } + fadeIn(tween(d))
            ) togetherWith (
            slideOutVertically(tween(d / 2)) { -it / 8 } + fadeOut(tween(d / 2))
            )

        AnimationStyle.NONE -> EnterTransition.None togetherWith ExitTransition.None
    }
}

fun bayganEnterTransition(style: AnimationStyle, speed: AnimationSpeed): EnterTransition {
    if (style == AnimationStyle.NONE) return EnterTransition.None
    val d = scaledDuration(210, speed)
    return when (style) {
        AnimationStyle.SPRING_BOUNCE -> fadeIn(tween(d)) + slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) { it / 6 }
        AnimationStyle.SMOOTH_FADE -> fadeIn(tween(d))
        AnimationStyle.SLIDE_HORIZONTAL -> slideInHorizontally(tween(d)) { it / 5 } + fadeIn(tween(d))
        AnimationStyle.SCALE_ZOOM -> scaleIn(initialScale = 0.94f, animationSpec = tween(d)) + fadeIn(tween(d))
        AnimationStyle.STAGGERED_WAVE -> slideInVertically(tween(d)) { it / 4 } + expandVertically(tween(d)) + fadeIn(tween(d))
        AnimationStyle.NONE -> EnterTransition.None
    }
}

fun bayganExitTransition(style: AnimationStyle, speed: AnimationSpeed): ExitTransition {
    if (style == AnimationStyle.NONE) return ExitTransition.None
    val d = scaledDuration(170, speed)
    return when (style) {
        AnimationStyle.SPRING_BOUNCE, AnimationStyle.SMOOTH_FADE -> fadeOut(tween(d))
        AnimationStyle.SLIDE_HORIZONTAL -> slideOutHorizontally(tween(d)) { -it / 6 } + fadeOut(tween(d))
        AnimationStyle.SCALE_ZOOM -> scaleOut(targetScale = 0.96f, animationSpec = tween(d)) + fadeOut(tween(d))
        AnimationStyle.STAGGERED_WAVE -> shrinkVertically(tween(d)) + fadeOut(tween(d))
        AnimationStyle.NONE -> ExitTransition.None
    }
}

/**
 * Lightweight zero-delay wrapper so scrolling in LazyColumn/LazyVerticalGrid remains 60/120fps smooth
 * without spawning per-item coroutine delays.
 */
@Composable
fun BayganAnimatedItem(
    @Suppress("UNUSED_PARAMETER") index: Int,
    @Suppress("UNUSED_PARAMETER") style: AnimationStyle,
    @Suppress("UNUSED_PARAMETER") speed: AnimationSpeed,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

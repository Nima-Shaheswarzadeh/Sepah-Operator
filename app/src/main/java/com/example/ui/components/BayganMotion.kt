package com.example.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.local.AnimationSpeed
import com.example.data.local.AnimationStyle
import com.example.engine.AnimationEngineConfig
import com.example.engine.MotionEngine
import com.example.engine.toMotionPreset
import com.example.engine.toSpeedMultiplier

fun scaledDuration(baseMs: Int, speed: AnimationSpeed): Int =
    (baseMs * speed.durationMultiplier).toInt().coerceAtLeast(50)

fun bayganContentTransform(
    style: AnimationStyle,
    speed: AnimationSpeed,
    isRtl: Boolean = true
): ContentTransform {
    val cfg = AnimationEngineConfig(
        primaryPreset = style.toMotionPreset(),
        speedMultiplier = speed.toSpeedMultiplier()
    )
    return MotionEngine.contentTransform(cfg = cfg, isRtl = isRtl)
}

fun bayganEnterTransition(style: AnimationStyle, speed: AnimationSpeed): EnterTransition {
    val cfg = AnimationEngineConfig(
        primaryPreset = style.toMotionPreset(),
        pageEnter = style.toMotionPreset(),
        speedMultiplier = speed.toSpeedMultiplier()
    )
    return MotionEngine.enterTransition(cfg = cfg)
}

fun bayganExitTransition(style: AnimationStyle, speed: AnimationSpeed): ExitTransition {
    val cfg = AnimationEngineConfig(
        primaryPreset = style.toMotionPreset(),
        pageExit = style.toMotionPreset(),
        speedMultiplier = speed.toSpeedMultiplier()
    )
    return MotionEngine.exitTransition(cfg = cfg)
}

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

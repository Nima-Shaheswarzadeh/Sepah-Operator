package com.example.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.design.core.LocalAppBackdrop
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.renderer.liquidglass.bayganRealBackdropGlass
import com.example.design.tokens.SliderVariant
import com.example.engine.LiquidGlassConfig
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile
import com.kyant.backdrop.Backdrop
import kotlin.math.roundToInt

/**
 * Component Registry: 8 genuinely distinct Slider variants wired to UltimateProfile.
 */
@Composable
fun BayganSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    variant: SliderVariant = LocalUltimateProfile.current.components.sliderVariant,
    steps: Int = 8,
    explicitBackdrop: Backdrop? = null
) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val backdrop = explicitBackdrop ?: LocalAppBackdrop.current
    val tier = LocalRendererTier.current
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun updateFromFraction(f: Float) {
        onValueChange(valueRange.start + f.coerceIn(0f, 1f) * span)
    }

    when (variant) {
        SliderVariant.MATERIAL -> Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = modifier.fillMaxWidth()
        )

        SliderVariant.DISCRETE_STEP -> Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps.coerceAtLeast(2),
            colors = SliderDefaults.colors(
                thumbColor = colors.primary,
                activeTrackColor = colors.primary,
                activeTickColor = colors.onPrimary,
                inactiveTickColor = colors.onSurfaceVariant.copy(alpha = 0.4f)
            ),
            modifier = modifier.fillMaxWidth()
        )

        SliderVariant.SEGMENTED -> {
            val count = steps.coerceIn(5, 12)
            val activeCount = (fraction * count).roundToInt().coerceIn(0, count)
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .pointerInput(valueRange, count) {
                        detectTapGestures { pos ->
                            updateFromFraction(pos.x / size.width.coerceAtLeast(1))
                        }
                    }
                    .pointerInput(valueRange, count) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            updateFromFraction(change.position.x / size.width.coerceAtLeast(1))
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(count) { idx ->
                    val filled = idx < activeCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (filled) 18.dp else 12.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (filled) colors.primary else colors.surfaceVariant.copy(0.75f))
                    )
                }
            }
        }

        SliderVariant.MINIMAL -> {
            CustomTrackSlider(
                fraction = fraction,
                onFraction = ::updateFromFraction,
                modifier = modifier,
                trackHeight = 3.dp,
                thumbWidth = 14.dp,
                thumbHeight = 14.dp,
                trackBrush = Brush.horizontalGradient(listOf(colors.primary, colors.primary)),
                inactiveColor = colors.outlineVariant,
                thumbModifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.primary)
            )
        }

        SliderVariant.CAPSULE -> {
            BoxWithConstraints(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .pointerInput(valueRange) {
                        detectTapGestures { pos -> updateFromFraction(pos.x / size.width.coerceAtLeast(1)) }
                    }
                    .pointerInput(valueRange) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            updateFromFraction(change.position.x / size.width.coerceAtLeast(1))
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant.copy(alpha = 0.72f))
                        .border(1.dp, colors.outlineVariant.copy(0.5f), CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.06f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
            }
        }

        SliderVariant.GRADIENT -> {
            CustomTrackSlider(
                fraction = fraction,
                onFraction = ::updateFromFraction,
                modifier = modifier,
                trackHeight = 10.dp,
                thumbWidth = 22.dp,
                thumbHeight = 22.dp,
                trackBrush = Brush.horizontalGradient(listOf(colors.primary, colors.secondary, colors.tertiary)),
                inactiveColor = colors.surfaceVariant.copy(0.65f),
                thumbModifier = Modifier
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.5.dp, colors.primary, CircleShape)
            )
        }

        SliderVariant.LIQUID_GLASS, SliderVariant.LENS_THUMB -> {
            val isLens = variant == SliderVariant.LENS_THUMB
            val glassThumb = if (backdrop != null && tier != RendererTier.COMPAT_FROSTED_FALLBACK) {
                Modifier.bayganRealBackdropGlass(
                    shape = CircleShape,
                    config = LiquidGlassConfig(
                        enabled = true,
                        blurIntensity = if (isLens) 10f else 18f,
                        opacity = if (isLens) 0.30f else 0.50f,
                        refractionStrength = if (isLens) 0.90f else 0.45f,
                        lensEffect = if (isLens) 0.92f else 0.35f,
                        thicknessDp = if (isLens) 12f else 8f,
                        chromaticAberration = if (isLens) 0.65f else 0.25f,
                        specularIntensity = 0.96f
                    ),
                    isDark = isDark,
                    tintColor = Color.White,
                    explicitBackdrop = backdrop,
                    explicitTier = tier,
                    elevatedShadow = true
                )
            } else {
                Modifier
                    .shadow(6.dp, CircleShape)
                    .background(Color.White.copy(alpha = 0.88f), CircleShape)
            }

            CustomTrackSlider(
                fraction = fraction,
                onFraction = ::updateFromFraction,
                modifier = modifier,
                trackHeight = if (isLens) 10.dp else 14.dp,
                thumbWidth = if (isLens) 36.dp else 28.dp,
                thumbHeight = if (isLens) 26.dp else 28.dp,
                trackBrush = Brush.horizontalGradient(
                    listOf(colors.primary.copy(alpha = 0.9f), Color(0xFF38BDF8))
                ),
                inactiveColor = colors.surface.copy(alpha = if (isDark) 0.28f else 0.55f),
                thumbModifier = glassThumb.border(1.2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
            )
        }
    }
}

@Composable
private fun CustomTrackSlider(
    fraction: Float,
    onFraction: (Float) -> Unit,
    modifier: Modifier,
    trackHeight: androidx.compose.ui.unit.Dp,
    thumbWidth: androidx.compose.ui.unit.Dp,
    thumbHeight: androidx.compose.ui.unit.Dp,
    trackBrush: Brush,
    inactiveColor: Color,
    thumbModifier: Modifier
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pointerInput(Unit) {
                detectTapGestures { pos -> onFraction(pos.x / size.width.coerceAtLeast(1)) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onFraction(change.position.x / size.width.coerceAtLeast(1))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val travel = (maxWidth - thumbWidth).coerceAtLeast(1.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(inactiveColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.01f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(trackBrush)
            )
        }
        Box(
            modifier = Modifier
                .offset(x = travel * fraction)
                .size(width = thumbWidth, height = thumbHeight)
                .then(thumbModifier)
        )
    }
}

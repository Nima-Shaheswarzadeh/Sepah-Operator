package com.example.design.renderer.liquidglass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.design.core.LocalAppBackdrop
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.engine.LiquidGlassConfig
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/**
 * REAL optical Liquid Glass modifier powered by io.github.kyant0:backdrop (AndroidLiquidGlass / ZedSecure engine).
 *
 * - On API 33+ (REAL_OPTICAL_AGSL_BACKDROP):
 *   Captures live underlying pixels, applies vibrancy(), real RenderEffect blur(),
 *   and real AGSL lens() refraction with depth curvature and RGB chromatic aberration!
 * - On API 31–32 (RENDER_EFFECT_BLUR_BACKDROP):
 *   Applies real RenderEffect blur() + vibrancy() + directional highlights.
 * - On API 24–30 or Battery Saver:
 *   Cleanly returns the original modifier so the caller renders its lightweight frosted fallback.
 */
@Composable
fun Modifier.bayganRealBackdropGlass(
    shape: Shape,
    config: LiquidGlassConfig,
    isDark: Boolean,
    tintColor: Color,
    explicitBackdrop: Backdrop? = null,
    explicitTier: RendererTier? = null,
    surfaceAlphaOverride: Float? = null,
    elevatedShadow: Boolean = true
): Modifier {
    val backdrop = explicitBackdrop ?: LocalAppBackdrop.current ?: return this
    val tier = explicitTier ?: LocalRendererTier.current
    if (tier == RendererTier.COMPAT_FROSTED_FALLBACK) return this

    val blurPx = config.blurIntensity.coerceIn(0f, 36f)
    val refractionHeightDp = (config.thicknessDp.coerceIn(2f, 28f) * (0.4f + config.lensEffect.coerceIn(0f, 1f) * 0.9f))
    val refractionAmountDp = (config.refractionStrength.coerceIn(0f, 1f) * 32f * config.curvature.coerceIn(0.2f, 1.2f))
    val useChromatic = config.chromaticAberration > 0.08f
    val frostTint = (surfaceAlphaOverride ?: config.opacity.coerceIn(0.20f, 0.94f))
    val effectiveTintAlpha = if (isDark) {
        (frostTint * 0.56f + config.frostAmount * 0.14f).coerceIn(0.14f, 0.86f)
    } else {
        (frostTint * 0.62f + config.frostAmount * 0.16f).coerceIn(0.18f, 0.90f)
    }
    val highlightAlpha = (config.specularIntensity.coerceIn(0.1f, 1f) * config.edgeLighting.coerceIn(0.2f, 1f)).coerceIn(0.1f, 0.95f)
    val shadowAlpha = (config.outerShadow.coerceIn(0f, 1f) * 0.35f).coerceIn(0f, 0.36f)

    return runCatching {
        this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                if (blurPx > 0.5f) {
                    blur(blurPx.dp.toPx())
                }
                if (tier == RendererTier.REAL_OPTICAL_AGSL_BACKDROP && refractionAmountDp > 0.5f) {
                    lens(
                        refractionHeight = refractionHeightDp.dp.toPx(),
                        refractionAmount = refractionAmountDp.dp.toPx(),
                        depthEffect = true,
                        chromaticAberration = useChromatic
                    )
                }
            },
            highlight = {
                Highlight.Default.copy(
                    width = Dp(config.edgeReflection.coerceIn(0.3f, 1.2f) * 1.1f),
                    alpha = highlightAlpha
                )
            },
            shadow = if (elevatedShadow && shadowAlpha > 0.02f) {
                {
                    Shadow.Default.copy(
                        radius = (config.thicknessDp * 1.2f).coerceIn(6f, 24f).dp,
                        alpha = shadowAlpha
                    )
                }
            } else null,
            innerShadow = if (config.innerShadow > 0.05f) {
                {
                    InnerShadow.Default.copy(
                        alpha = (config.innerShadow * 0.35f).coerceIn(0f, 0.35f)
                    )
                }
            } else null,
            onDrawSurface = {
                drawRect(tintColor.copy(alpha = effectiveTintAlpha))
                if (config.tintAmount > 0.02f) {
                    drawRect(Color(config.glassTintHex).copy(alpha = (config.tintAmount * 0.24f).coerceIn(0f, 0.28f)))
                }
            }
        )
    }.getOrDefault(this)
}

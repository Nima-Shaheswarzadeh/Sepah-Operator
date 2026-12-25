package com.example.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.design.core.LocalAppBackdrop
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.renderer.liquidglass.bayganRealBackdropGlass
import com.example.design.tokens.SwitchVariant
import com.example.engine.HapticEngine
import com.example.engine.LiquidGlassConfig
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile
import com.kyant.backdrop.Backdrop

/**
 * Component Registry: 8 genuinely distinct Switch variants wired to UltimateProfile.
 */
@Composable
fun BayganSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    variant: SwitchVariant = LocalUltimateProfile.current.components.switchVariant,
    enabled: Boolean = true,
    isEnglish: Boolean = false,
    explicitBackdrop: Backdrop? = null
) {
    val profile = LocalUltimateProfile.current
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val backdrop = explicitBackdrop ?: LocalAppBackdrop.current
    val tier = LocalRendererTier.current

    val toggle: () -> Unit = {
        if (enabled) {
            HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAP)
            onCheckedChange(!checked)
        }
    }

    when (variant) {
        SwitchVariant.NATIVE_MATERIAL -> Switch(
            checked = checked,
            onCheckedChange = {
                HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAP)
                onCheckedChange(it)
            },
            enabled = enabled,
            modifier = modifier
        )

        SwitchVariant.SEGMENTED_TOGGLE -> {
            Row(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.72f))
                    .border(1.dp, colors.outlineVariant.copy(0.6f), RoundedCornerShape(12.dp))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(false to (if (isEnglish) "OFF" else "خاموش"), true to (if (isEnglish) "ON" else "روشن")).forEach { (valState, label) ->
                    val active = checked == valState
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) (if (valState) colors.primary else colors.outline.copy(0.45f)) else Color.Transparent)
                            .clickable(enabled = enabled, role = Role.Switch) {
                                if (checked != valState) toggle()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.onPrimary else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        SwitchVariant.MINIMAL_TOGGLE -> {
            val thumbOffset by animateDpAsState(if (checked) 24.dp else 2.dp, tween(180), label = "min_sw")
            val trackColor by animateColorAsState(
                if (checked) colors.primary else colors.outline.copy(alpha = 0.35f),
                tween(180),
                label = "min_sw_track"
            )
            Box(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .width(46.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.4.dp, trackColor, RoundedCornerShape(4.dp))
                    .clickable(enabled = enabled, role = Role.Switch, onClick = toggle)
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .size(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(trackColor)
                )
            }
        }

        SwitchVariant.CAPSULE_TOGGLE -> {
            val thumbOffset by animateDpAsState(if (checked) 26.dp else 3.dp, tween(210), label = "cap_sw")
            val trackColor by animateColorAsState(
                if (checked) colors.primary else colors.surfaceVariant,
                tween(200),
                label = "cap_sw_c"
            )
            Box(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .width(56.dp)
                    .height(30.dp)
                    .clip(CircleShape)
                    .background(trackColor)
                    .border(1.dp, if (checked) colors.primary else colors.outlineVariant, CircleShape)
                    .clickable(enabled = enabled, role = Role.Switch, onClick = toggle),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .size(24.dp)
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }

        SwitchVariant.SQUASH_TOGGLE -> {
            val thumbOffset by animateDpAsState(
                targetValue = if (checked) 28.dp else 3.dp,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                label = "sq_sw_x"
            )
            val stretchX by animateFloatAsState(
                targetValue = if (checked) 1.0f else 1.0f,
                animationSpec = spring(dampingRatio = 0.38f, stiffness = 360f),
                label = "sq_sw_sx"
            )
            val trackColor by animateColorAsState(
                if (checked) colors.primary else colors.surfaceContainerHighest,
                spring(stiffness = 380f),
                label = "sq_sw_c"
            )
            Box(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .width(60.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(trackColor)
                    .clickable(enabled = enabled, role = Role.Switch, onClick = toggle),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .width(28.dp)
                        .height(26.dp)
                        .graphicsLayer { scaleX = stretchX }
                        .shadow(3.dp, RoundedCornerShape(13.dp))
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White)
                )
            }
        }

        SwitchVariant.SPRING_TOGGLE -> {
            val thumbOffset by animateDpAsState(
                targetValue = if (checked) 27.dp else 3.dp,
                animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
                label = "spr_sw"
            )
            val trackColor by animateColorAsState(
                if (checked) colors.secondary else colors.surfaceVariant,
                spring(stiffness = 320f),
                label = "spr_sw_c"
            )
            Box(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .width(58.dp)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(trackColor)
                    .border(1.2.dp, if (checked) colors.secondary else colors.outlineVariant, CircleShape)
                    .clickable(enabled = enabled, role = Role.Switch, onClick = toggle),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .size(26.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, colors.primary.copy(0.25f), CircleShape)
                )
            }
        }

        SwitchVariant.GLASS_TOGGLE, SwitchVariant.LIQUID_LENS_SWITCH -> {
            val isLens = variant == SwitchVariant.LIQUID_LENS_SWITCH
            val thumbOffset by animateDpAsState(
                targetValue = if (checked) (if (isLens) 28.dp else 26.dp) else 2.dp,
                animationSpec = spring(dampingRatio = 0.58f, stiffness = 360f),
                label = "glass_sw"
            )
            val trackTint by animateColorAsState(
                if (checked) colors.primary.copy(alpha = 0.42f) else colors.surface.copy(alpha = if (isDark) 0.28f else 0.52f),
                tween(200),
                label = "glass_sw_t"
            )
            val glassMod = if (backdrop != null && tier != RendererTier.COMPAT_FROSTED_FALLBACK) {
                Modifier.bayganRealBackdropGlass(
                    shape = CircleShape,
                    config = LiquidGlassConfig(
                        enabled = true,
                        blurIntensity = if (isLens) 12f else 18f,
                        opacity = if (isLens) 0.35f else 0.55f,
                        refractionStrength = if (isLens) 0.85f else 0.35f,
                        lensEffect = if (isLens) 0.90f else 0.25f,
                        thicknessDp = if (isLens) 10f else 6f,
                        chromaticAberration = if (isLens) 0.60f else 0.15f,
                        specularIntensity = 0.92f
                    ),
                    isDark = isDark,
                    tintColor = Color.White,
                    explicitBackdrop = backdrop,
                    explicitTier = tier,
                    elevatedShadow = true
                )
            } else {
                Modifier
                    .shadow(4.dp, CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color.White.copy(0.95f), colors.primaryContainer.copy(0.65f))),
                        CircleShape
                    )
            }

            Box(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .width(if (isLens) 64.dp else 58.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(trackTint)
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.55f else 0.92f),
                                colors.primary.copy(alpha = if (checked) 0.80f else 0.25f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        enabled = enabled,
                        role = Role.Switch,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = toggle
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .width(if (isLens) 32.dp else 28.dp)
                        .fillMaxHeight(0.84f)
                        .then(glassMod)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = if (isDark) 0.65f else 0.95f),
                            CircleShape
                        )
                )
            }
        }
    }
}

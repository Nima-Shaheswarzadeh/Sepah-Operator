package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.AnimatedShaderPreviewTile
import com.example.engine.MotionPreset
import com.example.engine.ShaderBackdropPreset
import com.example.engine.UltimateProfile
import com.example.engine.bayganAnimatedBeam
import com.example.engine.bayganMagneticTouch
import com.example.engine.bayganShimmerOverlay
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalIsDarkTheme
import com.example.util.toPersianDigits
import kotlin.math.sin

private val AnimatedShowcaseShaders = listOf(
    ShaderBackdropPreset.AURORA,
    ShaderBackdropPreset.LIQUID_WAVES,
    ShaderBackdropPreset.NEBULA,
    ShaderBackdropPreset.WATER_RIPPLE,
    ShaderBackdropPreset.HOLOGRAPHIC_SURFACE,
    ShaderBackdropPreset.RETRO_SYNTHWAVE,
    ShaderBackdropPreset.GALAXY,
    ShaderBackdropPreset.STAR_FIELD,
    ShaderBackdropPreset.PARTICLE_NETWORK,
    ShaderBackdropPreset.DIGITAL_RAIN,
    ShaderBackdropPreset.FIRE,
    ShaderBackdropPreset.SMOKE,
    ShaderBackdropPreset.PLASMA,
    ShaderBackdropPreset.LIGHT_RAYS,
    ShaderBackdropPreset.FLOATING_ORBS,
    ShaderBackdropPreset.CIRCUIT_BOARD,
    ShaderBackdropPreset.ANIMATED_GRID,
    ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT,
    ShaderBackdropPreset.METALLIC_SURFACE,
    ShaderBackdropPreset.ABSTRACT_3D,
    ShaderBackdropPreset.ORGANIC_SHAPES,
    ShaderBackdropPreset.ANIMATED_GEOMETRIC_SHAPES,
    ShaderBackdropPreset.SYSTEM_CLEAN
)

/**
 * Rich animated effects & shader gallery with live running previews inside Settings -> Animations.
 */
fun LazyListScope.animatedEffectsGallerySection(
    activeProfile: UltimateProfile,
    onUpdateProfile: (UltimateProfile) -> Unit,
    isEnglish: Boolean,
    density: Float
) {
    // 1. Live Interactive Micro-Effects (with mini animated preview boxes)
    item(key = "anim_micro_effects_card") {
        val anim = activeProfile.animation
        BayganSurface(elevated = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isEnglish) "Live Micro-Effects & Surface Motion" else "افکت‌های متحرک کارت‌ها و تعامل (زنده)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                MicroEffectPreviewRow(
                    title = if (isEnglish) "Glass Shimmer Sweep" else "درخشش شیشه‌ای عبوری",
                    subtitle = if (isEnglish) "Diagonal light glaze gliding over cards" else "نور براق مورب روی کارت‌ها",
                    checked = anim.shimmerEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(shimmerEnabled = it))) },
                    previewType = MicroPreviewType.SHIMMER
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.35f))

                MicroEffectPreviewRow(
                    title = if (isEnglish) "Animated Border Beam" else "حاشیه نورانی متحرک",
                    subtitle = if (isEnglish) "Luminous beam orbiting card edges" else "پرتو نوری چرخان دور لبه‌ها",
                    checked = anim.animatedBorderEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(animatedBorderEnabled = it))) },
                    previewType = MicroPreviewType.BEAM
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.35f))

                MicroEffectPreviewRow(
                    title = if (isEnglish) "Ambient Glow Pulse" else "هاله نوری تپنده",
                    subtitle = if (isEnglish) "Soft breathing halo behind surfaces" else "نور تنفسی آرام پشت سطوح",
                    checked = anim.glowPulseEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(glowPulseEnabled = it))) },
                    previewType = MicroPreviewType.GLOW_PULSE
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.35f))

                MicroEffectPreviewRow(
                    title = if (isEnglish) "3D Gyroscope Tilt" else "شیب سه‌بعدی تعاملی",
                    subtitle = if (isEnglish) "Subtle depth angle response" else "عمق و زاویه پویا در کارت‌ها",
                    checked = anim.tilt3DEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(tilt3DEnabled = it))) },
                    previewType = MicroPreviewType.TILT_3D
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.35f))

                MicroEffectPreviewRow(
                    title = if (isEnglish) "Magnetic Touch Press" else "لمس مغناطیسی نرم",
                    subtitle = if (isEnglish) "Springy tactile press feedback" else "واکنش فنری و نرم هنگام لمس",
                    checked = anim.magneticEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(magneticEnabled = it))) },
                    previewType = MicroPreviewType.MAGNETIC
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.35f))

                MicroEffectPreviewRow(
                    title = if (isEnglish) "Interactive Spotlight" else "نورافکن تعاملی",
                    subtitle = if (isEnglish) "Soft moving sheen beam across surface" else "هاله نور متحرک روی پس‌زمینه",
                    checked = anim.spotlightEnabled,
                    onToggle = { onUpdateProfile(activeProfile.copy(animation = anim.copy(spotlightEnabled = it))) },
                    previewType = MicroPreviewType.SPOTLIGHT
                )
            }
        }
    }

    // 2. Advanced Motion Preset Picker + Live Stage
    item(key = "anim_motion_presets_card") {
        val anim = activeProfile.animation
        BayganSurface {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.MotionPhotosOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = if (isEnglish) "Motion Style Library (33)" else "مجموعه سبک‌های حرکتی (۳۳ مدل)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MotionPreset.entries, key = { "motion_${it.name}" }) { preset ->
                        FilterChip(
                            selected = anim.primaryPreset == preset,
                            onClick = {
                                onUpdateProfile(activeProfile.copy(animation = anim.copy(primaryPreset = preset, pageEnter = preset)))
                            },
                            label = { Text(if (isEnglish) preset.titleEn else preset.titleFa, maxLines = 1) },
                            modifier = Modifier.testTag("motion_preset_${preset.name}")
                        )
                    }
                }

                Text(
                    text = if (isEnglish) "Shader & Effect Speed: ${String.format("%.1f", activeProfile.shader.speed)}x"
                    else "سرعت افکت‌های متحرک پس‌زمینه: ${toPersianDigits(String.format("%.1f", activeProfile.shader.speed))}×",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = activeProfile.shader.speed,
                    onValueChange = { onUpdateProfile(activeProfile.copy(shader = activeProfile.shader.copy(speed = it))) },
                    valueRange = 0.35f..2.5f
                )
            }
        }
    }

    // 3. Full 2-Column Live Animated Shader Backdrop Gallery
    item(key = "anim_shader_gallery_header") {
        Column(modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)) {
            Text(
                text = if (isEnglish) "Live Animated Backdrop Effects (${AnimatedShowcaseShaders.size})"
                else "افکت‌های متحرک پس‌زمینه با پیش‌نمایش زنده (${toPersianDigits(AnimatedShowcaseShaders.size.toString())} افکت)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isEnglish) "Tap any live tile to apply immediately — blends beautifully with wallpapers"
                else "روی هر کارت زنده بزنید تا بلافاصله روی کل برنامه اعمال شود",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    val chunked = AnimatedShowcaseShaders.chunked(2)
    items(chunked.size, key = { "shader_row_$it" }) { rowIdx ->
        val pair = chunked[rowIdx]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pair.forEach { shaderPreset ->
                AnimatedShaderChoiceCard(
                    preset = shaderPreset,
                    selected = activeProfile.shader.backdropPreset == shaderPreset,
                    isEnglish = isEnglish,
                    onClick = {
                        onUpdateProfile(
                            activeProfile.copy(shader = activeProfile.shader.copy(backdropPreset = shaderPreset))
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

private enum class MicroPreviewType {
    SHIMMER, BEAM, GLOW_PULSE, TILT_3D, MAGNETIC, SPOTLIGHT
}

@Composable
private fun MicroEffectPreviewRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    previewType: MicroPreviewType
) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "micro_${previewType.name}")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micro_pulse_${previewType.name}"
    )
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "micro_spin_${previewType.name}"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onToggle(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live mini preview box
        Box(
            modifier = Modifier
                .size(width = 62.dp, height = 42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.65f))
                .then(
                    when (previewType) {
                        MicroPreviewType.SHIMMER -> Modifier.bayganShimmerOverlay(enabled = true, alpha = 0.36f)
                        MicroPreviewType.BEAM -> Modifier.bayganAnimatedBeam(enabled = true, primary = colors.primary, secondary = colors.tertiary)
                        MicroPreviewType.MAGNETIC -> Modifier
                            .graphicsLayer {
                                val s = 0.90f + 0.12f * pulse
                                scaleX = s
                                scaleY = s
                            }
                            .bayganMagneticTouch(true)
                        MicroPreviewType.TILT_3D -> Modifier.graphicsLayer {
                            rotationY = sin(spin * Math.PI / 180.0).toFloat() * 18f
                            rotationX = 6f * (pulse - 0.5f)
                            cameraDistance = 10f * density
                        }
                        MicroPreviewType.GLOW_PULSE -> Modifier.shadow(
                            elevation = (2f + pulse * 10f).dp,
                            shape = RoundedCornerShape(10.dp),
                            ambientColor = colors.primary,
                            spotColor = colors.tertiary
                        )
                        MicroPreviewType.SPOTLIGHT -> Modifier
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (checked) colors.primary.copy(alpha = 0.85f) else colors.outlineVariant.copy(0.55f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (previewType == MicroPreviewType.GLOW_PULSE) {
                Box(
                    Modifier
                        .size((14f + pulse * 12f).dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(colors.primary.copy(0.85f), Color.Transparent)))
                )
            } else if (previewType == MicroPreviewType.SPOTLIGHT) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(colors.primary.copy(0.55f), Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(x = 15f + pulse * 130f, y = 45f),
                                radius = 75f
                            )
                        )
                )
            } else if (previewType == MicroPreviewType.MAGNETIC) {
                Icon(Icons.Default.TouchApp, null, tint = colors.primary, modifier = Modifier.size(18.dp))
            } else {
                Box(
                    Modifier
                        .size(width = 30.dp, height = 8.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(colors.primary.copy(alpha = 0.45f))
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
fun AnimatedShaderChoiceCard(
    preset: ShaderBackdropPreset,
    selected: Boolean,
    isEnglish: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.primaryContainer.copy(0.55f) else colors.surface.copy(0.75f))
            .border(
                width = if (selected) 2.dp else 0.8.dp,
                color = if (selected) colors.primary else colors.outlineVariant.copy(0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("shader_choice_${preset.name}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            AnimatedShaderPreviewTile(
                preset = preset,
                isDark = isDark,
                primary = colors.primary,
                secondary = colors.secondary,
                tertiary = colors.tertiary,
                modifier = Modifier.fillMaxSize()
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isEnglish) preset.titleEn else preset.titleFa,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                BayganStatusBadge(if (isEnglish) "On" else "فعال", Color(0xFF16A34A))
            }
        }
    }
}

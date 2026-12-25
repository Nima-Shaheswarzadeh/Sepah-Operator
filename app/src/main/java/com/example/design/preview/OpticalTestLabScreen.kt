package com.example.design.preview

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.design.components.BayganSlider
import com.example.design.components.BayganSwitch
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.renderer.liquidglass.bayganRealBackdropGlass
import com.example.design.tokens.SliderVariant
import com.example.design.tokens.SwitchVariant
import com.example.engine.LiquidGlassConfig
import com.example.engine.UltimateProfile
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIsDarkTheme
import com.example.util.toPersianDigits
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Mandatory Optical Test Lab verifying genuine Liquid Glass pixel capture, refraction,
 * lens curvature, blur, and RGB chromatic aberration over a high-contrast calibration stage.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpticalTestLabScreen(
    activeProfile: UltimateProfile,
    onSaveGlassConfig: (LiquidGlassConfig) -> Unit,
    onNavigateBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.isEnglish
    val isDark = LocalIsDarkTheme.current
    val tier = LocalRendererTier.current
    val labBackdrop = rememberLayerBackdrop()

    var glassCfg by remember(activeProfile.liquidGlass) {
        mutableStateOf(
            activeProfile.liquidGlass.copy(
                enabled = true,
                refractionStrength = activeProfile.liquidGlass.refractionStrength.coerceAtLeast(0.65f),
                lensEffect = activeProfile.liquidGlass.lensEffect.coerceAtLeast(0.70f),
                chromaticAberration = activeProfile.liquidGlass.chromaticAberration.coerceAtLeast(0.45f)
            )
        )
    }

    var lensOffsetX by remember { mutableFloatStateOf(0f) }
    var lensOffsetY by remember { mutableFloatStateOf(0f) }
    var sampleSwitch by remember { mutableStateOf(true) }
    var sampleSlider by remember { mutableFloatStateOf(0.58f) }

    val infinite = rememberInfiniteTransition(label = "lab_orbs")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "lab_phase"
    )

    fun num(n: Int): String = if (isEnglish) n.toString() else toPersianDigits(n.toString())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("optical_lab_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = if (isEnglish) "Back" else "بازگشت"
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            if (isEnglish) "Optical Test Lab" else "آزمایشگاه اپتیک شیشه مایع",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest capability tier status card
            BayganSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEnglish) "Active Rendering Pipeline" else "موتور رندر فعال دستگاه",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        BayganStatusBadge(
                            text = when (tier) {
                                RendererTier.REAL_OPTICAL_AGSL_BACKDROP -> "AGSL 33+"
                                RendererTier.RENDER_EFFECT_BLUR_BACKDROP -> "RenderEffect 31+"
                                RendererTier.COMPAT_FROSTED_FALLBACK -> "Fallback"
                            },
                            color = when (tier) {
                                RendererTier.REAL_OPTICAL_AGSL_BACKDROP -> Color(0xFF16A34A)
                                RendererTier.RENDER_EFFECT_BLUR_BACKDROP -> Color(0xFF0EA5E9)
                                RendererTier.COMPAT_FROSTED_FALLBACK -> Color(0xFFF59E0B)
                            }
                        )
                    }
                    Text(
                        text = if (isEnglish) tier.summaryEn else tier.summaryFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // High-Contrast Optical Calibration Stage with Draggable Real Liquid Glass Lens
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            ) {
                // Captured backdrop calibration canvas (Checkerboard + Diagonal Lines + Rainbow Bars + Orbs)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(labBackdrop)
                ) {
                    val cell = 24.dp.toPx()
                    val cols = (size.width / cell).toInt() + 1
                    val rows = (size.height / cell).toInt() + 1
                    val darkTile = if (isDark) Color(0xFF141824) else Color(0xFFE2E8F0)
                    val lightTile = if (isDark) Color(0xFF283148) else Color(0xFFFFFFFF)

                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            drawRect(
                                color = if ((r + c) % 2 == 0) lightTile else darkTile,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell, cell)
                            )
                        }
                    }

                    // Rainbow spectrum bars (proves chromatic dispersion visibly!)
                    val rainbow = listOf(
                        Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEAB308),
                        Color(0xFF22C55E), Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFFA855F7)
                    )
                    val barH = 14.dp.toPx()
                    val barY = size.height * 0.14f
                    val barW = size.width / rainbow.size
                    rainbow.forEachIndexed { i, col ->
                        drawRect(col, topLeft = Offset(i * barW, barY), size = Size(barW + 1f, barH))
                    }

                    // Sharp diagonal calibration lines (proves straight-line lens bending!)
                    var x = -size.height
                    val step = 36.dp.toPx()
                    while (x < size.width + size.height) {
                        drawLine(
                            color = if (isDark) Color(0xFF38BDF8).copy(0.65f) else Color(0xFF0F172A).copy(0.42f),
                            start = Offset(x, 0f),
                            end = Offset(x + size.height, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                        x += step
                    }

                    // Moving luminous orbs
                    val orb1 = Offset(size.width * (0.28f + 0.16f * cos(phase)), size.height * (0.58f + 0.14f * sin(phase)))
                    val orb2 = Offset(size.width * (0.72f + 0.15f * sin(phase)), size.height * (0.52f + 0.16f * cos(phase)))
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0xFFEC4899), Color.Transparent), center = orb1, radius = 92.dp.toPx()),
                        radius = 92.dp.toPx(),
                        center = orb1
                    )
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0xFF22D3EE), Color.Transparent), center = orb2, radius = 100.dp.toPx()),
                        radius = 100.dp.toPx(),
                        center = orb2
                    )
                }

                // Draggable REAL Liquid Glass Lens Card
                val lensShape = RoundedCornerShape((glassCfg.curvature * 32f + 12f).coerceIn(14f, 44f).dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(lensOffsetX.roundToInt(), lensOffsetY.roundToInt()) }
                        .width(236.dp)
                        .height(142.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                lensOffsetX = (lensOffsetX + dragAmount.x).coerceIn(-140f, 140f)
                                lensOffsetY = (lensOffsetY + dragAmount.y).coerceIn(-120f, 120f)
                            }
                        }
                        .bayganRealBackdropGlass(
                            shape = lensShape,
                            config = glassCfg,
                            isDark = isDark,
                            tintColor = if (isDark) Color(0xFF101828) else Color.White,
                            explicitBackdrop = labBackdrop,
                            explicitTier = tier,
                            elevatedShadow = true
                        )
                        .border(
                            1.2.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.90f),
                                    Color(glassCfg.glassTintHex).copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.45f)
                                )
                            ),
                            lensShape
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isEnglish) "Drag Optical Lens" else "این لنز را جابه‌جا کنید",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F172A)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BayganSwitch(
                                checked = sampleSwitch,
                                onCheckedChange = { sampleSwitch = it },
                                variant = SwitchVariant.LIQUID_LENS_SWITCH,
                                explicitBackdrop = labBackdrop
                            )
                            Text(
                                text = "n=${"%.2f".format(glassCfg.refractiveIndex)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White.copy(0.85f) else Color(0xFF1E293B)
                            )
                        }
                        BayganSlider(
                            value = sampleSlider,
                            onValueChange = { sampleSlider = it },
                            variant = SliderVariant.LENS_THUMB,
                            explicitBackdrop = labBackdrop,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Live Optical Parameter Controls
            BayganSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LabSlider(
                        label = if (isEnglish) "Refraction Strength: ${(glassCfg.refractionStrength * 100).toInt()}%" else "شدت شکست نور: ${num((glassCfg.refractionStrength * 100).toInt())}٪",
                        value = glassCfg.refractionStrength,
                        range = 0f..1f
                    ) { glassCfg = glassCfg.copy(refractionStrength = it) }

                    LabSlider(
                        label = if (isEnglish) "Lens Depth Effect: ${(glassCfg.lensEffect * 100).toInt()}%" else "عمق لنز اپتیکی: ${num((glassCfg.lensEffect * 100).toInt())}٪",
                        value = glassCfg.lensEffect,
                        range = 0f..1f
                    ) { glassCfg = glassCfg.copy(lensEffect = it) }

                    LabSlider(
                        label = if (isEnglish) "Backdrop Blur: ${glassCfg.blurIntensity.toInt()}dp" else "شدت مات‌شدگی (Blur): ${num(glassCfg.blurIntensity.toInt())}dp",
                        value = glassCfg.blurIntensity,
                        range = 0f..36f
                    ) { glassCfg = glassCfg.copy(blurIntensity = it) }

                    LabSlider(
                        label = if (isEnglish) "Dispersion / RGB Aberration: ${(glassCfg.chromaticAberration * 100).toInt()}%" else "پراکندگی رنگی (RGB): ${num((glassCfg.chromaticAberration * 100).toInt())}٪",
                        value = glassCfg.chromaticAberration,
                        range = 0f..1f
                    ) { glassCfg = glassCfg.copy(chromaticAberration = it) }

                    LabSlider(
                        label = if (isEnglish) "Glass Thickness: ${glassCfg.thicknessDp.toInt()}dp" else "ضخامت شیشه: ${num(glassCfg.thicknessDp.toInt())}dp",
                        value = glassCfg.thicknessDp,
                        range = 2f..28f
                    ) { glassCfg = glassCfg.copy(thicknessDp = it) }

                    LabSlider(
                        label = if (isEnglish) "Frost Diffusion: ${(glassCfg.frostAmount * 100).toInt()}%" else "بخار مات (Frost): ${num((glassCfg.frostAmount * 100).toInt())}٪",
                        value = glassCfg.frostAmount,
                        range = 0f..1f
                    ) { glassCfg = glassCfg.copy(frostAmount = it) }

                    LabSlider(
                        label = if (isEnglish) "Opacity: ${(glassCfg.opacity * 100).toInt()}%" else "شفافیت سطح: ${num((glassCfg.opacity * 100).toInt())}٪",
                        value = glassCfg.opacity,
                        range = 0.20f..0.94f
                    ) { glassCfg = glassCfg.copy(opacity = it) }

                    LabSlider(
                        label = if (isEnglish) "Specular Highlight: ${(glassCfg.specularIntensity * 100).toInt()}%" else "درخشش لبه نوری: ${num((glassCfg.specularIntensity * 100).toInt())}٪",
                        value = glassCfg.specularIntensity,
                        range = 0f..1f
                    ) { glassCfg = glassCfg.copy(specularIntensity = it) }

                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            onSaveGlassConfig(glassCfg)
                            onNavigateBack()
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("optical_lab_apply")
                    ) {
                        Icon(Icons.Default.Check, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isEnglish) "Apply Optics to Active Theme" else "ذخیره و اعمال تنظیمات اپتیکی",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onValueChange, valueRange = range)
}

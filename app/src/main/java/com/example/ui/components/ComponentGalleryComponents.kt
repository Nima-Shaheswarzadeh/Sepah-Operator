package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.ButtonVariant
import com.example.engine.ColorEngine
import com.example.engine.HapticEngine
import com.example.engine.ThemePresets
import com.example.engine.UltimateProfile
import com.example.engine.bayganMagneticTouch
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile

/**
 * Unified button supporting all 7 ButtonVariant styles from ComponentEngineConfig.
 */
@Composable
fun BayganStyledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = LocalUltimateProfile.current.components.buttonVariant,
    enabled: Boolean = true
) {
    val profile = LocalUltimateProfile.current
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val corner = when (variant) {
        ButtonVariant.PILL -> 50.dp
        ButtonVariant.BRUTALIST -> 2.dp
        else -> profile.components.controlCornerDp.coerceIn(0f, 32f).dp
    }
    val shape = RoundedCornerShape(corner)
    val height = profile.components.buttonHeightDp.coerceIn(48f, 58f).dp
    val handleClick = {
        HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAP)
        onClick()
    }

    val baseMod = modifier
        .heightIn(min = height)
        .bayganMagneticTouch(profile.animation.magneticEnabled && !profile.accessibility.reducedMotion)

    when (variant) {
        ButtonVariant.FILLED, ButtonVariant.PILL -> Button(
            onClick = handleClick,
            enabled = enabled,
            shape = shape,
            modifier = baseMod
        ) { Text(text, fontWeight = FontWeight.Bold, maxLines = 1) }

        ButtonVariant.TONAL -> Button(
            onClick = handleClick,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer
            ),
            modifier = baseMod
        ) { Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1) }

        ButtonVariant.OUTLINED -> OutlinedButton(
            onClick = handleClick,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(1.2.dp, colors.primary),
            modifier = baseMod
        ) { Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1) }

        ButtonVariant.GLASS -> Box(
            modifier = baseMod
                .clip(shape)
                .background(colors.primary.copy(alpha = 0.22f))
                .border(1.1.dp, Brush.linearGradient(listOf(Color.White.copy(0.65f), colors.primary)), shape)
                .clickable(enabled = enabled, onClick = handleClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = colors.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
        }

        ButtonVariant.NEON_GLOW -> Box(
            modifier = baseMod
                .shadow(10.dp, shape, ambientColor = colors.primary, spotColor = colors.primary)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(colors.primary, colors.tertiary)))
                .border(1.2.dp, Color.White.copy(alpha = 0.55f), shape)
                .clickable(enabled = enabled, onClick = handleClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = colors.onPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
        }

        ButtonVariant.BRUTALIST -> Box(
            modifier = baseMod
                .clip(shape)
                .background(colors.primary)
                .border(2.5.dp, colors.onBackground, shape)
                .clickable(enabled = enabled, onClick = handleClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = colors.onPrimary, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
fun BayganSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.6f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) colors.surface else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) colors.primary else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BayganSkeletonLoader(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val infinite = rememberInfiniteTransition(label = "skeleton")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.80f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "sk_alpha"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.surfaceVariant.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.surfaceVariant.copy(alpha = alpha * 0.8f))
        )
    }
}

@Composable
fun BayganStatusBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.16f))
            .border(0.8.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/**
 * Interactive HEX / RGB / HSL / HSV color picker with live WCAG 2.1 contrast auditing.
 */
@Composable
fun AdvancedColorPicker(
    title: String,
    colorHex: Long,
    referenceBgHex: Long,
    isEnglish: Boolean,
    onColorChange: (Long) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=HSV, 1=RGB, 2=HSL, 3=HEX
    var hexDraft by remember(colorHex) { mutableStateOf(ColorEngine.toHexString(colorHex)) }

    val (r, g, b) = ColorEngine.toRgb(colorHex)
    val (hsvH, hsvS, hsvV) = ColorEngine.toHsv(colorHex)
    val (hslH, hslS, hslL) = ColorEngine.toHsl(colorHex)
    val ratio = ColorEngine.contrastRatio(colorHex, referenceBgHex)
    val ratioColor = when {
        ratio >= 4.5f -> Color(0xFF16A34A)
        ratio >= 3.0f -> Color(0xFFF59E0B)
        else -> Color(0xFFDC2626)
    }

    BayganSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    )
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(ColorEngine.toHexString(colorHex), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                BayganStatusBadge(
                    text = "${"%.1f".format(ratio)}:1 ${ColorEngine.contrastLabel(ratio, isEnglish)}",
                    color = ratioColor
                )
            }

            BayganSegmentedControl(
                options = listOf("HSV", "RGB", "HSL", "HEX"),
                selectedIndex = mode,
                onSelect = { mode = it }
            )

            when (mode) {
                0 -> {
                    LabeledSlider("H", hsvH, 0f..360f, "${hsvH.toInt()}°") { onColorChange(ColorEngine.fromHsv(it, hsvS, hsvV)) }
                    LabeledSlider("S", hsvS, 0f..1f, "${(hsvS * 100).toInt()}%") { onColorChange(ColorEngine.fromHsv(hsvH, it, hsvV)) }
                    LabeledSlider("V", hsvV, 0f..1f, "${(hsvV * 100).toInt()}%") { onColorChange(ColorEngine.fromHsv(hsvH, hsvS, it)) }
                }
                1 -> {
                    LabeledSlider("R", r.toFloat(), 0f..255f, "$r") { onColorChange(ColorEngine.fromRgb(it.toInt(), g, b)) }
                    LabeledSlider("G", g.toFloat(), 0f..255f, "$g") { onColorChange(ColorEngine.fromRgb(r, it.toInt(), b)) }
                    LabeledSlider("B", b.toFloat(), 0f..255f, "$b") { onColorChange(ColorEngine.fromRgb(r, g, it.toInt())) }
                }
                2 -> {
                    LabeledSlider("H", hslH, 0f..360f, "${hslH.toInt()}°") { onColorChange(ColorEngine.fromHsl(it, hslS, hslL)) }
                    LabeledSlider("S", hslS, 0f..1f, "${(hslS * 100).toInt()}%") { onColorChange(ColorEngine.fromHsl(hslH, it, hslL)) }
                    LabeledSlider("L", hslL, 0f..1f, "${(hslL * 100).toInt()}%") { onColorChange(ColorEngine.fromHsl(hslH, hslS, it)) }
                }
                3 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = hexDraft,
                            onValueChange = { raw ->
                                hexDraft = raw.take(9)
                                ColorEngine.parseHexColor(raw)?.let(onColorChange)
                            },
                            label = { Text("HEX (#RRGGBB)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick harmonious swatches from current color
            val harmony = ColorEngine.harmoniousPalette(colorHex)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isEnglish) "Quick hues:" else "پیشنهاد هماهنگ:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(0xFF007AFFL, 0xFF7C3AEDL, 0xFF10B981L, 0xFFF59E0BL, 0xFFEF4444L, harmony[1], harmony[2]).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(swatch))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .clickable { onColorChange(swatch) }
                    )
                }
            }
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Text(valueLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onValueChange, valueRange = range)
    }
}

/**
 * Interactive Before/After theme comparator card.
 */
@Composable
fun ThemeComparisonCard(
    previousProfile: UltimateProfile,
    currentProfile: UltimateProfile,
    isEnglish: Boolean
) {
    val isDark = LocalIsDarkTheme.current
    val prevSpec = ThemePresets.specFor(previousProfile.activeStylePreset)
    val currSpec = ThemePresets.specFor(currentProfile.activeStylePreset)

    BayganSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (isEnglish) "Before / After Comparison" else "مقایسه قبل و بعد استایل",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniCompareTile(
                    label = if (isEnglish) "Before" else "قبل",
                    presetName = if (isEnglish) previousProfile.activeStylePreset.titleEn else previousProfile.activeStylePreset.titleFa,
                    primary = Color(if (isDark) prevSpec.darkPrimary else prevSpec.lightPrimary),
                    bg = Color(if (isDark) prevSpec.darkBg else prevSpec.lightBg),
                    surface = Color(if (isDark) prevSpec.darkSurface else prevSpec.lightSurface),
                    textCol = Color(if (isDark) prevSpec.darkText else prevSpec.lightText),
                    corner = prevSpec.cornerRadiusDp.dp,
                    modifier = Modifier.weight(1f)
                )
                MiniCompareTile(
                    label = if (isEnglish) "Active" else "فعلی",
                    presetName = if (isEnglish) currentProfile.activeStylePreset.titleEn else currentProfile.activeStylePreset.titleFa,
                    primary = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.background,
                    surface = MaterialTheme.colorScheme.surface,
                    textCol = MaterialTheme.colorScheme.onSurface,
                    corner = currentProfile.layout.cornerRadiusDp.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniCompareTile(
    label: String,
    presetName: String,
    primary: Color,
    bg: Color,
    surface: Color,
    textCol: Color,
    corner: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = primary, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(corner.coerceAtMost(14.dp)))
                .background(surface)
                .padding(8.dp)
        ) {
            Text(presetName, style = MaterialTheme.typography.labelMedium, color = textCol, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(8.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(primary)
        )
    }
}

/**
 * Interactive Component Gallery demonstrating live styling across real UI elements.
 */
@Composable
fun ComponentGalleryShowcase(isEnglish: Boolean) {
    var sampleSwitch by remember { mutableStateOf(true) }
    var sampleSlider by remember { mutableFloatStateOf(0.62f) }
    var sampleText by remember { mutableStateOf(if (isEnglish) "Sample Baygan input" else "متن نمونه در فیلد ورودی") }
    var chipIdx by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Buttons" else "دکمه‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BayganStyledButton(if (isEnglish) "Primary" else "اصلی", onClick = {}, modifier = Modifier.weight(1f))
                    BayganStyledButton(if (isEnglish) "Glass" else "شیشه‌ای", onClick = {}, variant = ButtonVariant.GLASS, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BayganStyledButton(if (isEnglish) "Neon" else "نئون", onClick = {}, variant = ButtonVariant.NEON_GLOW, modifier = Modifier.weight(1f))
                    BayganStyledButton(if (isEnglish) "Brutal" else "بروتالیستی", onClick = {}, variant = ButtonVariant.BRUTALIST, modifier = Modifier.weight(1f))
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Inputs, Chips & Toggles" else "ورودی‌ها، چیپ‌ها و کلیدها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = sampleText,
                    onValueChange = { sampleText = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        if (isEnglish) "All" else "همه",
                        if (isEnglish) "Plates" else "پلاک",
                        if (isEnglish) "Geo" else "موقعیت"
                    ).forEachIndexed { idx, lbl ->
                        FilterChip(
                            selected = chipIdx == idx,
                            onClick = { chipIdx = idx },
                            label = { Text(lbl) },
                            leadingIcon = if (chipIdx == idx) ({ Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }) else null
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isEnglish) "Live Toggle" else "کلید فعال‌سازی", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = sampleSwitch, onCheckedChange = { sampleSwitch = it })
                }
                Slider(value = sampleSlider, onValueChange = { sampleSlider = it })
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Badges, Avatars, Progress & Skeleton" else "نشان‌ها، آواتار، پیشرفت و اسکلتون", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                    BayganSectionIcon(Icons.Default.Palette, Color(0xFF007AFF), sizeDp = 34.dp)
                    BayganSectionIcon(Icons.Default.Notifications, Color(0xFFFF9500), sizeDp = 34.dp)
                    BayganSectionIcon(Icons.Default.Star, Color(0xFF34C759), sizeDp = 34.dp)
                    Spacer(Modifier.weight(1f))
                    BayganStatusBadge(if (isEnglish) "Active" else "فعال", Color(0xFF16A34A))
                    BayganStatusBadge("AGSL", MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(progress = { sampleSlider }, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    LinearProgressIndicator(progress = { sampleSlider }, modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50.dp)))
                }
                BayganSkeletonLoader()
            }
        }
    }
}

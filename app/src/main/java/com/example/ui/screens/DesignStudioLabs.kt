package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppFontOption
import com.example.data.local.IconVisualStyle
import com.example.data.local.LibraryCardStyle
import com.example.data.local.UiDensity
import com.example.engine.ButtonVariant
import com.example.engine.CardVariant
import com.example.engine.ColorBlindAssist
import com.example.engine.ColorEngine
import com.example.engine.DeviceCapabilities
import com.example.engine.HapticEngine
import com.example.engine.HapticStyle
import com.example.engine.HomeBlockId
import com.example.engine.HomeLayoutKind
import com.example.engine.IconPackKind
import com.example.engine.NavBarVariant
import com.example.engine.NavPlacement
import com.example.engine.PerformanceProfile
import com.example.engine.SavedThemePreset
import com.example.engine.TextAlignOption
import com.example.engine.UltimateProfile
import com.example.engine.rememberRealPerfMetrics
import com.example.ui.components.BayganSegmentedControl
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.components.ComponentGalleryShowcase
import com.example.ui.components.LabeledSlider
import com.example.ui.components.ThemeComparisonCard
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.fontFamilyFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypographyEnginePanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit,
    onImportCustomFont: () -> Unit
) {
    val t = profile.typography
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Live Type Preview" else "پیش‌نمایش زنده فونت و متن", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                val previewModifier = if (t.gradientTextEnabled) {
                    Modifier.background(
                        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.tertiaryContainer)),
                        RoundedCornerShape(12.dp)
                    ).padding(12.dp)
                } else Modifier.padding(4.dp)
                Column(modifier = Modifier.fillMaxWidth().then(previewModifier)) {
                    Text(
                        if (isEnglish) "Baygan Design Studio — 1234567890" else "استودیوی طراحی بایگان — ۰۱۲۳۴۵۶۷۸۹",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        if (isEnglish) "Crisp Persian RTL & English LTR typography engine."
                        else "نمایش دقیق و خوانای متون فارسی راست‌چین و انگلیسی چپ‌چین.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (t.customFontName != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BayganStatusBadge("Custom: ${t.customFontName}", MaterialTheme.colorScheme.primary)
                        OutlinedButton(onClick = { onUpdate(profile.copy(typography = t.copy(customFontName = null, customFontPath = null))) }) {
                            Text(if (isEnglish) "Clear" else "حذف")
                        }
                    }
                }
                OutlinedButton(onClick = onImportCustomFont, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Default.FontDownload, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEnglish) "Import Custom Font (.TTF / .OTF)" else "وارد کردن فونت دلخواه (.TTF / .OTF)")
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Bundled Fonts (9)" else "فونت‌های داخلی برنامه (۹ فونت)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppFontOption.entries.forEach { font ->
                        FilterChip(
                            selected = t.customFontPath == null && t.fontOption == font,
                            onClick = { onUpdate(profile.copy(typography = t.copy(fontOption = font, customFontName = null, customFontPath = null))) },
                            label = { Text(if (isEnglish) font.titleEn else font.titleFa, fontFamily = fontFamilyFor(font), maxLines = 1) }
                        )
                    }
                }
                LabeledSlider(if (isEnglish) "Text Scale" else "مقیاس متن", t.textScale, 0.85f..1.35f, "${(t.textScale * 100).toInt()}%") {
                    onUpdate(profile.copy(typography = t.copy(textScale = it)))
                }
                LabeledSlider(if (isEnglish) "Weight Offset" else "ضخامت فونت", t.weightOffset.toFloat(), -1f..2f, "${t.weightOffset}") {
                    onUpdate(profile.copy(typography = t.copy(weightOffset = it.toInt())))
                }
                LabeledSlider(if (isEnglish) "Letter Spacing" else "فاصله حروف", t.letterSpacingSp, -0.5f..2.0f, "${"%.1f".format(t.letterSpacingSp)}sp") {
                    onUpdate(profile.copy(typography = t.copy(letterSpacingSp = it)))
                }
                LabeledSlider(if (isEnglish) "Line Height" else "فاصله خطوط", t.lineHeightScale, 0.90f..1.35f, "${"%.2f".format(t.lineHeightScale)}x") {
                    onUpdate(profile.copy(typography = t.copy(lineHeightScale = it)))
                }
                BayganSegmentedControl(
                    options = TextAlignOption.entries.map { if (isEnglish) it.titleEn else it.titleFa },
                    selectedIndex = TextAlignOption.entries.indexOf(t.alignment),
                    onSelect = { onUpdate(profile.copy(typography = t.copy(alignment = TextAlignOption.entries[it]))) }
                )
                EngineToggleRow(if (isEnglish) "Heading Shadow" else "سایه روی تیترها", t.textShadowEnabled) {
                    onUpdate(profile.copy(typography = t.copy(textShadowEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "Neon Text Glow" else "هاله نورانی روی تیترها", t.textGlowEnabled) {
                    onUpdate(profile.copy(typography = t.copy(textGlowEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "Gradient Headline Accent" else "کادر گرادیانی برای متن پیش‌نمایش", t.gradientTextEnabled) {
                    onUpdate(profile.copy(typography = t.copy(gradientTextEnabled = it)))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayoutEnginePanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit
) {
    val l = profile.layout
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Spacing, Density & Radius" else "فشردگی، فاصله و گردی گوشه‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BayganSegmentedControl(
                    options = UiDensity.entries.map { if (isEnglish) it.titleEn else it.titleFa },
                    selectedIndex = UiDensity.entries.indexOf(l.density),
                    onSelect = { onUpdate(profile.copy(layout = l.copy(density = UiDensity.entries[it]))) }
                )
                LabeledSlider(if (isEnglish) "Corner Radius" else "گردی گوشه‌ها", l.cornerRadiusDp, 0f..34f, "${l.cornerRadiusDp.toInt()}dp") {
                    onUpdate(profile.copy(layout = l.copy(cornerRadiusDp = it)))
                }
                LabeledSlider(if (isEnglish) "Component Spacing" else "فاصله بین بخش‌ها", l.componentSpacingDp, 4f..22f, "${l.componentSpacingDp.toInt()}dp") {
                    onUpdate(profile.copy(layout = l.copy(componentSpacingDp = it)))
                }
                LabeledSlider(if (isEnglish) "Card Size Scale" else "مقیاس کارت‌ها", l.cardSizeScale, 0.85f..1.25f, "${(l.cardSizeScale * 100).toInt()}%") {
                    onUpdate(profile.copy(layout = l.copy(cardSizeScale = it)))
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Navigation & Home Layout" else "چیدمان ناوبری و صفحه خانه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HomeLayoutKind.entries.forEach { kind ->
                        FilterChip(
                            selected = l.homeLayoutKind == kind,
                            onClick = { onUpdate(profile.copy(layout = l.copy(homeLayoutKind = kind))) },
                            label = { Text(if (isEnglish) kind.titleEn else kind.titleFa) }
                        )
                    }
                }
                BayganSegmentedControl(
                    options = NavPlacement.entries.map { if (isEnglish) it.titleEn else it.titleFa },
                    selectedIndex = NavPlacement.entries.indexOf(l.navPlacement),
                    onSelect = { onUpdate(profile.copy(layout = l.copy(navPlacement = NavPlacement.entries[it]))) }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LibraryCardStyle.entries.forEach { cardStyle ->
                        FilterChip(
                            selected = l.libraryCardStyle == cardStyle,
                            onClick = { onUpdate(profile.copy(layout = l.copy(libraryCardStyle = cardStyle))) },
                            label = { Text(if (isEnglish) cardStyle.titleEn else cardStyle.titleFa) }
                        )
                    }
                }
                EngineToggleRow(if (isEnglish) "One-Handed Reach Mode" else "حالت کاربری یک‌دستی", l.oneHandedMode) {
                    onUpdate(profile.copy(layout = l.copy(oneHandedMode = it)))
                }
                EngineToggleRow(if (isEnglish) "Show Hero Banner Art" else "نمایش تصویر پس‌زمینه کارت خانه", l.showHeroBannerImage) {
                    onUpdate(profile.copy(layout = l.copy(showHeroBannerImage = it)))
                }
                EngineToggleRow(if (isEnglish) "Show Quick Stats Row" else "نمایش آمار سریع", l.showQuickStats) {
                    onUpdate(profile.copy(layout = l.copy(showQuickStats = it)))
                }
                EngineToggleRow(if (isEnglish) "Show Recent Plates" else "نمایش پلاک در لیست اخیر", l.showRecentPlates) {
                    onUpdate(profile.copy(layout = l.copy(showRecentPlates = it)))
                }
            }
        }

        // Reorderable Home Blocks
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Home Block Order" else "ترتیب بخش‌های صفحه خانه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                val order = l.homeBlockOrder.ifEmpty { listOf(HomeBlockId.HERO, HomeBlockId.QUICK_STATS, HomeBlockId.RECENT_RECORDS) }
                order.forEachIndexed { idx, block ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${idx + 1}. ${if (isEnglish) block.titleEn else block.titleFa}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        IconButton(
                            enabled = idx > 0,
                            onClick = {
                                val next = order.toMutableList()
                                val tmp = next[idx - 1]; next[idx - 1] = next[idx]; next[idx] = tmp
                                onUpdate(profile.copy(layout = l.copy(homeBlockOrder = next)))
                            }
                        ) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up") }
                        IconButton(
                            enabled = idx < order.lastIndex,
                            onClick = {
                                val next = order.toMutableList()
                                val tmp = next[idx + 1]; next[idx + 1] = next[idx]; next[idx] = tmp
                                onUpdate(profile.copy(layout = l.copy(homeBlockOrder = next)))
                            }
                        ) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentsIconsHapticsPanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit
) {
    val view = LocalView.current
    val c = profile.components
    val ic = profile.icons
    val h = profile.haptics

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Buttons, Cards & NavBar" else "استایل دکمه‌ها، کارت‌ها و نوار ناوبری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ButtonVariant.entries.forEach { v ->
                        FilterChip(
                            selected = c.buttonVariant == v,
                            onClick = { onUpdate(profile.copy(components = c.copy(buttonVariant = v))) },
                            label = { Text(if (isEnglish) v.titleEn else v.titleFa) }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CardVariant.entries.forEach { v ->
                        FilterChip(
                            selected = c.cardVariant == v,
                            onClick = { onUpdate(profile.copy(components = c.copy(cardVariant = v))) },
                            label = { Text(if (isEnglish) v.titleEn else v.titleFa) }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NavBarVariant.entries.forEach { v ->
                        FilterChip(
                            selected = c.navBarVariant == v,
                            onClick = { onUpdate(profile.copy(components = c.copy(navBarVariant = v))) },
                            label = { Text(if (isEnglish) v.titleEn else v.titleFa) }
                        )
                    }
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Icon Engine" else "موتور آیکون‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BayganSegmentedControl(
                    options = IconVisualStyle.entries.map { if (isEnglish) it.titleEn else it.titleFa },
                    selectedIndex = IconVisualStyle.entries.indexOf(ic.visualStyle),
                    onSelect = { onUpdate(profile.copy(icons = ic.copy(visualStyle = IconVisualStyle.entries[it]))) }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconPackKind.entries.forEach { pack ->
                        FilterChip(
                            selected = ic.packKind == pack,
                            onClick = { onUpdate(profile.copy(icons = ic.copy(packKind = pack))) },
                            label = { Text(if (isEnglish) pack.titleEn else pack.titleFa) }
                        )
                    }
                }
                LabeledSlider(if (isEnglish) "Icon Size" else "اندازه آیکون", ic.sizeDp, 24f..44f, "${ic.sizeDp.toInt()}dp") {
                    onUpdate(profile.copy(icons = ic.copy(sizeDp = it)))
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEnglish) "Haptic Engine" else "لرزش و بازخورد لمسی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { HapticEngine.perform(view, h, HapticEngine.HapticEvent.SUCCESS) }) {
                        Icon(Icons.Default.Vibration, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Test" else "تست")
                    }
                }
                EngineToggleRow(if (isEnglish) "Enable Haptics" else "فعال‌سازی بازخورد لمسی", h.enabled) {
                    onUpdate(profile.copy(haptics = h.copy(enabled = it)))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HapticStyle.entries.forEach { style ->
                        FilterChip(
                            selected = h.tapFeedback == style,
                            onClick = {
                                val next = h.copy(tapFeedback = style)
                                onUpdate(profile.copy(haptics = next))
                                HapticEngine.perform(view, next, HapticEngine.HapticEvent.TAP)
                            },
                            label = { Text(if (isEnglish) style.titleEn else style.titleFa) }
                        )
                    }
                }
            }
        }

        ComponentGalleryShowcase(isEnglish = isEnglish)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccessibilityPerfTelemetryPanel(
    profile: UltimateProfile,
    capabilities: DeviceCapabilities,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit
) {
    val acc = profile.accessibility
    val perf = profile.performance
    val liveMetrics by rememberRealPerfMetrics(active = true)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Real Hardware Telemetry
        BayganSurface(elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Real-Time Device Telemetry" else "پایش واقعی سخت‌افزار و عملکرد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(capabilities.gpuRendererLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryStat("FPS", liveMetrics.measuredFps?.toString() ?: "—", Modifier.weight(1f))
                    TelemetryStat(if (isEnglish) "Frame" else "فریم", liveMetrics.frameTimeMs?.let { "${"%.1f".format(it)}ms" } ?: "—", Modifier.weight(1f))
                    TelemetryStat("Heap", "${liveMetrics.heapUsedMb}/${liveMetrics.heapMaxMb}MB", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BayganStatusBadge(
                        text = if (capabilities.supportsAgslShaders) "AGSL Ready" else "Canvas Fallback",
                        color = if (capabilities.supportsAgslShaders) Color(0xFF16A34A) else Color(0xFFF59E0B)
                    )
                    BayganStatusBadge(text = "${capabilities.displayRefreshRateHz.toInt()}Hz", color = MaterialTheme.colorScheme.primary)
                    if (liveMetrics.jankFrameCount > 0) {
                        BayganStatusBadge("Jank: ${liveMetrics.jankFrameCount}", Color(0xFFDC2626))
                    }
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Performance Engine (7 Profiles)" else "موتور عملکرد و مصرف باتری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PerformanceProfile.entries.forEach { p ->
                        FilterChip(
                            selected = perf.profile == p,
                            onClick = { onUpdate(profile.copy(performance = perf.copy(profile = p))) },
                            label = { Text(if (isEnglish) p.titleEn else p.titleFa) }
                        )
                    }
                }
                EngineToggleRow(if (isEnglish) "AGSL Shaders (API 33+)" else "استفاده از شیدرهای سخت‌افزاری AGSL", perf.agslShadersEnabled) {
                    onUpdate(profile.copy(performance = perf.copy(agslShadersEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "Pause Effects in Background" else "توقف انیمیشن‌ها در پس‌زمینه", perf.pauseWhenBackgrounded) {
                    onUpdate(profile.copy(performance = perf.copy(pauseWhenBackgrounded = it)))
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Accessibility Engine" else "دسترس‌پذیری و خوانایی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                EngineToggleRow(if (isEnglish) "Reduced Motion" else "کاهش حرکت و انیمیشن", acc.reducedMotion) {
                    onUpdate(profile.copy(accessibility = acc.copy(reducedMotion = it)))
                }
                EngineToggleRow(if (isEnglish) "High Contrast Boost" else "افزایش هوشمند کنتراست متن", acc.highContrastBoost) {
                    onUpdate(profile.copy(accessibility = acc.copy(highContrastBoost = it)))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColorBlindAssist.entries.forEach { cb ->
                        FilterChip(
                            selected = acc.colorBlindAssist == cb,
                            onClick = { onUpdate(profile.copy(accessibility = acc.copy(colorBlindAssist = cb))) },
                            label = { Text(if (isEnglish) cb.titleEn else cb.titleFa) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PresetsManagerAndAssistantPanel(
    profile: UltimateProfile,
    previousProfile: UltimateProfile,
    savedPresets: List<SavedThemePreset>,
    capabilities: DeviceCapabilities,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit,
    onSavePreset: (String, String) -> Unit,
    onApplySavedPreset: (SavedThemePreset) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeletePreset: (String) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onShareJson: () -> Unit,
    onResetDefault: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var presetName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }

    val auditItems = remember(profile, isDark, capabilities) {
        ColorEngine.analyzeDesign(profile, isDark, capabilities.apiLevel, capabilities.isLowRamDevice)
    }

    val filtered = remember(savedPresets, search, favoritesOnly) {
        savedPresets.filter {
            (!favoritesOnly || it.isFavorite) &&
                (search.isBlank() || it.name.contains(search, ignoreCase = true) || it.category.contains(search, ignoreCase = true))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ThemeComparisonCard(previousProfile = previousProfile, currentProfile = profile, isEnglish = isEnglish)

        // Smart Design Assistant (100% local rule-based audit)
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                    Text(if (isEnglish) "Smart Design Assistant (Local)" else "دستیار هوشمند طراحی (محلی)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                auditItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (item.isWarning) Color(0xFFF59E0B).copy(0.14f) else Color(0xFF16A34A).copy(0.12f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isEnglish) item.titleEn else item.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(if (isEnglish) item.detailEn else item.detailFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUpdate(ColorEngine.randomizeAestheticProfile(profile)) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Casino, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEnglish) "Random Theme" else "تم تصادفی")
                    }
                    OutlinedButton(
                        onClick = onResetDefault,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEnglish) "Reset" else "بازنشانی")
                    }
                }
            }
        }

        // Save & JSON Import/Export/Share
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Save & Share Presets (JSON)" else "ذخیره و اشتراک‌گذاری تم‌ها (JSON)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = presetName,
                        onValueChange = { presetName = it },
                        label = { Text(if (isEnglish) "Preset name" else "نام پروفایل طراحی") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSavePreset(presetName.ifBlank { profile.activeStylePreset.titleFa }, "سفارشی")
                            presetName = ""
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Save, null)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                        Icon(Icons.Default.Upload, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Export" else "خروجی", maxLines = 1)
                    }
                    OutlinedButton(onClick = onImportJson, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                        Icon(Icons.Default.Download, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Import" else "ورودی", maxLines = 1)
                    }
                    OutlinedButton(onClick = onShareJson, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                        Icon(Icons.Default.Share, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Share" else "ارسال", maxLines = 1)
                    }
                }
            }
        }

        // Saved presets list
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEnglish) "Saved Presets (${savedPresets.size})" else "تم‌های ذخیره‌شده (${savedPresets.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text(if (isEnglish) "Favorites" else "علاقه‌مندی") }
                    )
                }
                if (savedPresets.size > 2) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text(if (isEnglish) "Filter saved presets..." else "فیلتر تم‌ها...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (filtered.isEmpty()) {
                    Text(
                        if (isEnglish) "No saved presets yet. Save your current design above!"
                        else "هنوز تمی ذخیره نکرده‌اید. طراحی فعلی خود را بالا ذخیره کنید!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    filtered.forEach { saved ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .clickable { onApplySavedPreset(saved) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(saved.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(if (isEnglish) saved.profile.activeStylePreset.titleEn else saved.profile.activeStylePreset.titleFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onToggleFavorite(saved.id) }) {
                                Icon(if (saved.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (saved.isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeletePreset(saved.id) }) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

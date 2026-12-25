package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ThemeMode
import com.example.engine.EasingCurveOption
import com.example.engine.MotionEngine
import com.example.engine.MotionPreset
import com.example.engine.ShaderBackdropPreset
import com.example.engine.SurfaceMaterialKind
import com.example.engine.ThemePresets
import com.example.engine.UiStylePreset
import com.example.engine.UltimateProfile
import com.example.ui.components.AdvancedColorPicker
import com.example.ui.components.BayganSegmentedControl
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.components.LabeledSlider
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay

@Composable
fun PresetsGalleryPanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onSelectPreset: (UiStylePreset) -> Unit
) {
    var selectedCat by remember { mutableStateOf("همه") }
    var search by remember { mutableStateOf("") }
    val categories = remember { ThemePresets.categories() }
    val isDark = LocalIsDarkTheme.current

    val filtered = remember(selectedCat, search) {
        UiStylePreset.entries.filter { p ->
            val catOk = selectedCat == "همه" || p.categoryFa == selectedCat
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || p.titleFa.contains(q) || p.titleEn.lowercase().contains(q) ||
                p.descriptionFa.contains(q) || p.descriptionEn.lowercase().contains(q)
            catOk && qOk
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text(if (isEnglish) "Search 38 UI styles..." else "جستجو در ۳۸ سبک ظاهری...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { (fa, en) ->
                FilterChip(
                    selected = selectedCat == fa,
                    onClick = { selectedCat = fa },
                    label = { Text(if (isEnglish) en else fa) }
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { preset ->
                        val spec = ThemePresets.specFor(preset)
                        val active = profile.activeStylePreset == preset
                        val pColor = Color(if (isDark) spec.darkPrimary else spec.lightPrimary)
                        val sColor = Color(if (isDark) spec.darkSecondary else spec.lightSecondary)
                        val bg = Color(if (isDark) spec.darkBg else spec.lightBg)
                        val fg = Color(if (isDark) spec.darkText else spec.lightText)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 104.dp)
                                .clip(RoundedCornerShape(spec.cornerRadiusDp.coerceIn(2f, 20f).dp))
                                .background(bg)
                                .border(
                                    width = if (active) 2.2.dp else 1.dp,
                                    brush = if (active) Brush.linearGradient(listOf(pColor, sColor))
                                    else Brush.linearGradient(listOf(pColor.copy(0.35f), sColor.copy(0.25f))),
                                    shape = RoundedCornerShape(spec.cornerRadiusDp.coerceIn(2f, 20f).dp)
                                )
                                .clickable { onSelectPreset(preset) }
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(pColor))
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(sColor))
                                    }
                                    if (active) Icon(Icons.Default.Check, null, tint = pColor, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    if (isEnglish) preset.titleEn else preset.titleFa,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (isEnglish) preset.descriptionEn else preset.descriptionFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.72f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ColorsEnginePanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit,
    onPickImageForPalette: () -> Unit
) {
    val c = profile.colors
    val isDark = LocalIsDarkTheme.current
    val refBg = if (c.useCustomColors) c.backgroundHex else {
        val spec = ThemePresets.specFor(profile.activeStylePreset)
        if (isDark) spec.darkBg else spec.lightBg
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEnglish) "Theme Mode & Scheduling" else "حالت روشنایی و زمان‌بندی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BayganSegmentedControl(
                    options = ThemeMode.entries.map { if (isEnglish) it.titleEn else it.titleFa },
                    selectedIndex = ThemeMode.entries.indexOf(profile.themeMode),
                    onSelect = { onUpdate(profile.copy(themeMode = ThemeMode.entries[it])) }
                )
                EngineToggleRow(
                    title = if (isEnglish) "Use Custom Colors" else "فعال‌سازی رنگ‌های سفارشی",
                    checked = c.useCustomColors
                ) { onUpdate(profile.copy(colors = c.copy(useCustomColors = it))) }
                EngineToggleRow(
                    title = if (isEnglish) "AMOLED Pure Black (#000000)" else "مشکی مطلق AMOLED (ذخیره باتری)",
                    checked = c.amoledPureBlack
                ) { onUpdate(profile.copy(colors = c.copy(amoledPureBlack = it))) }
                EngineToggleRow(
                    title = if (isEnglish) "Dynamic Wallpaper Colors (Android 12+)" else "رنگ پویای تصویر زمینه (Material You)",
                    checked = c.useDynamicWallpaperColors
                ) { onUpdate(profile.copy(colors = c.copy(useDynamicWallpaperColors = it))) }
                EngineToggleRow(
                    title = if (isEnglish) "Schedule Auto Day/Night" else "تغییر خودکار روز/شب بر اساس ساعت",
                    checked = c.scheduleDayNight
                ) { onUpdate(profile.copy(colors = c.copy(scheduleDayNight = it))) }
                if (c.scheduleDayNight) {
                    LabeledSlider(
                        label = if (isEnglish) "Night Start Hour" else "ساعت شروع شب",
                        value = c.nightStartHour.toFloat(), range = 17f..23f,
                        valueLabel = "${c.nightStartHour}:00"
                    ) { onUpdate(profile.copy(colors = c.copy(nightStartHour = it.toInt()))) }
                    LabeledSlider(
                        label = if (isEnglish) "Morning End Hour" else "ساعت شروع روز",
                        value = c.nightEndHour.toFloat(), range = 4f..9f,
                        valueLabel = "${c.nightEndHour}:00"
                    ) { onUpdate(profile.copy(colors = c.copy(nightEndHour = it.toInt()))) }
                }
                OutlinedButton(onClick = onPickImageForPalette, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEnglish) "Extract Palette from Photo" else "استخراج هوشمند رنگ از تصویر")
                }
            }
        }

        AdvancedColorPicker(
            title = if (isEnglish) "Primary Color" else "رنگ اصلی (Primary)",
            colorHex = c.primaryHex, referenceBgHex = refBg, isEnglish = isEnglish
        ) { onUpdate(profile.copy(colors = c.copy(useCustomColors = true, primaryHex = it))) }

        AdvancedColorPicker(
            title = if (isEnglish) "Secondary Color" else "رنگ فرعی (Secondary)",
            colorHex = c.secondaryHex, referenceBgHex = refBg, isEnglish = isEnglish
        ) { onUpdate(profile.copy(colors = c.copy(useCustomColors = true, secondaryHex = it))) }

        AdvancedColorPicker(
            title = if (isEnglish) "Accent / Tertiary Color" else "رنگ تاکیدی (Accent)",
            colorHex = c.accentHex, referenceBgHex = refBg, isEnglish = isEnglish
        ) { onUpdate(profile.copy(colors = c.copy(useCustomColors = true, accentHex = it))) }

        AdvancedColorPicker(
            title = if (isEnglish) "Surface Color" else "رنگ کارت و سطح (Surface)",
            colorHex = c.surfaceHex, referenceBgHex = c.textHex, isEnglish = isEnglish
        ) { onUpdate(profile.copy(colors = c.copy(useCustomColors = true, surfaceHex = it))) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidGlassAndMaterialPanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    supportsAgsl: Boolean,
    onUpdate: (UltimateProfile) -> Unit
) {
    val g = profile.liquidGlass
    val m = profile.material

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEnglish) "Surface Material (20 Kinds)" else "جنس سطح و متریال (۲۰ مدل)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    BayganStatusBadge(if (supportsAgsl) "AGSL API 33+" else "Canvas Mode", MaterialTheme.colorScheme.primary)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SurfaceMaterialKind.entries.forEach { kind ->
                        FilterChip(
                            selected = m.kind == kind,
                            onClick = { onUpdate(profile.copy(material = m.copy(kind = kind))) },
                            label = { Text(kind.name.replace('_', ' '), maxLines = 1) }
                        )
                    }
                }
                LabeledSlider(if (isEnglish) "Elevation" else "عمق سایه", m.elevationDp, 0f..16f, "${m.elevationDp.toInt()}dp") {
                    onUpdate(profile.copy(material = m.copy(elevationDp = it)))
                }
                LabeledSlider(if (isEnglish) "Border Width" else "ضخامت کادر", m.borderWidthDp, 0f..3.5f, "${"%.1f".format(m.borderWidthDp)}dp") {
                    onUpdate(profile.copy(material = m.copy(borderWidthDp = it)))
                }
                LabeledSlider(if (isEnglish) "Grain / Acrylic Noise" else "شدت بافت دانه‌ای اکریلیک", m.grainIntensity, 0f..1f, "${(m.grainIntensity * 100).toInt()}%") {
                    onUpdate(profile.copy(material = m.copy(grainIntensity = it)))
                }
                LabeledSlider(if (isEnglish) "Specular Highlight" else "درخشش بازتاب سطح", m.specularHighlight, 0f..1f, "${(m.specularHighlight * 100).toInt()}%") {
                    onUpdate(profile.copy(material = m.copy(specularHighlight = it)))
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Liquid Glass Optics Engine" else "موتور اپتیک شیشه مایع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                EngineToggleRow(if (isEnglish) "Enable Liquid Glass Overlay" else "فعال‌سازی لایه شیشه مایع AGSL", g.enabled) {
                    onUpdate(profile.copy(liquidGlass = g.copy(enabled = it)))
                }
                LabeledSlider(if (isEnglish) "Refraction Strength" else "قدرت شکست نور", g.refractionStrength, 0f..1f, "${(g.refractionStrength * 100).toInt()}%") {
                    onUpdate(profile.copy(liquidGlass = g.copy(refractionStrength = it)))
                }
                LabeledSlider(if (isEnglish) "Refractive Index (IOR)" else "ضریب شکست اپتیکی", g.refractiveIndex, 1.0f..2.2f, "${"%.2f".format(g.refractiveIndex)}") {
                    onUpdate(profile.copy(liquidGlass = g.copy(refractiveIndex = it)))
                }
                LabeledSlider(if (isEnglish) "Opacity" else "شفافیت", g.opacity, 0.35f..0.96f, "${(g.opacity * 100).toInt()}%") {
                    onUpdate(profile.copy(liquidGlass = g.copy(opacity = it)))
                }
                LabeledSlider(if (isEnglish) "Blur Intensity" else "شدت محوشدگی (Blur)", g.blurIntensity, 0f..32f, "${g.blurIntensity.toInt()}") {
                    onUpdate(profile.copy(liquidGlass = g.copy(blurIntensity = it)))
                }
                LabeledSlider(if (isEnglish) "Chromatic Aberration" else "انحراف رنگی منشوری", g.chromaticAberration, 0f..1f, "${(g.chromaticAberration * 100).toInt()}%") {
                    onUpdate(profile.copy(liquidGlass = g.copy(chromaticAberration = it)))
                }
                LabeledSlider(if (isEnglish) "Specular Intensity" else "شدت بازتاب نور", g.specularIntensity, 0f..1f, "${(g.specularIntensity * 100).toInt()}%") {
                    onUpdate(profile.copy(liquidGlass = g.copy(specularIntensity = it)))
                }
                LabeledSlider(if (isEnglish) "Frost Amount" else "مقدار مه‌آلودگی (Frost)", g.frostAmount, 0f..1f, "${(g.frostAmount * 100).toInt()}%") {
                    onUpdate(profile.copy(liquidGlass = g.copy(frostAmount = it)))
                }
                LabeledSlider(if (isEnglish) "Light Angle" else "زاویه تابش نور", g.lightAngleDeg, 0f..360f, "${g.lightAngleDeg.toInt()}°") {
                    onUpdate(profile.copy(liquidGlass = g.copy(lightAngleDeg = it)))
                }
                EngineToggleRow(if (isEnglish) "Gyroscope-Reactive Highlights" else "واکنش بازتاب به حرکت گوشی (سنسور)", g.gyroscopeReactive) {
                    onUpdate(profile.copy(liquidGlass = g.copy(gyroscopeReactive = it)))
                }
                EngineToggleRow(if (isEnglish) "Apply to Navigation Bar" else "اعمال روی نوار ناوبری", g.applyToNavBar) {
                    onUpdate(profile.copy(liquidGlass = g.copy(applyToNavBar = it)))
                }
                EngineToggleRow(if (isEnglish) "Apply to Buttons" else "اعمال روی دکمه‌ها", g.applyToButtons) {
                    onUpdate(profile.copy(liquidGlass = g.copy(applyToButtons = it)))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShaderBackdropPanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    supportsAgsl: Boolean,
    onUpdate: (UltimateProfile) -> Unit,
    onPickLocalBackground: () -> Unit
) {
    val s = profile.shader
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Shader & Animated Backdrops (26)" else "شیدرها و پس‌زمینه‌های زنده (۲۶ مدل)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ShaderBackdropPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = s.backdropPreset == preset,
                            onClick = { onUpdate(profile.copy(shader = s.copy(backdropPreset = preset))) },
                            label = {
                                Text(
                                    (if (isEnglish) preset.titleEn else preset.titleFa) +
                                        if (preset.usesAgslOnApi33 && supportsAgsl) " ⚡" else "",
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
                OutlinedButton(onClick = onPickLocalBackground, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEnglish) "Choose Custom Wallpaper from Gallery" else "انتخاب تصویر پس‌زمینه از گالری")
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledSlider(if (isEnglish) "Shader Speed" else "سرعت حرکت شیدر", s.speed, 0.25f..3.0f, "${"%.2f".format(s.speed)}x") {
                    onUpdate(profile.copy(shader = s.copy(speed = it)))
                }
                LabeledSlider(if (isEnglish) "Intensity" else "شدت جلوه", s.intensity, 0.15f..1.0f, "${(s.intensity * 100).toInt()}%") {
                    onUpdate(profile.copy(shader = s.copy(intensity = it)))
                }
                LabeledSlider(if (isEnglish) "Glow" else "درخشش (Glow)", s.glow, 0f..1.0f, "${(s.glow * 100).toInt()}%") {
                    onUpdate(profile.copy(shader = s.copy(glow = it)))
                }
                LabeledSlider(if (isEnglish) "Backdrop Blur" else "محوشدگی پس‌زمینه", s.blur, 0f..32f, "${s.blur.toInt()}") {
                    onUpdate(profile.copy(shader = s.copy(blur = it)))
                }
                LabeledSlider(if (isEnglish) "Particle Count" else "تعداد ذرات", s.particleCount.toFloat(), 6f..80f, "${s.particleCount}") {
                    onUpdate(profile.copy(shader = s.copy(particleCount = it.toInt())))
                }
                EngineToggleRow(if (isEnglish) "Touch Reactive" else "واکنش به لمس", s.touchReactive) {
                    onUpdate(profile.copy(shader = s.copy(touchReactive = it)))
                }
                EngineToggleRow(if (isEnglish) "Tilt / Motion Reactive" else "واکنش به چرخش گوشی", s.motionReactive) {
                    onUpdate(profile.copy(shader = s.copy(motionReactive = it)))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotionPhysicsPanel(
    profile: UltimateProfile,
    isEnglish: Boolean,
    onUpdate: (UltimateProfile) -> Unit
) {
    val a = profile.animation
    var demoStep by remember { mutableIntStateOf(0) }
    LaunchedEffect(a.primaryPreset, a.speedMultiplier, a.damping) {
        while (true) {
            delay(1800)
            demoStep = (demoStep + 1) % 3
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Interactive live motion preview stage
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEnglish) "Live Motion Stage" else "صحنه پیش‌نمایش انیمیشن", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { demoStep = (demoStep + 1) % 3 }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Replay" else "تست")
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = demoStep,
                        transitionSpec = { MotionEngine.contentTransform(a, isRtl = !isEnglish, reducedMotion = profile.accessibility.reducedMotion) },
                        label = "motion_stage"
                    ) { step ->
                        val label = when (step) {
                            0 -> if (isEnglish) "Home Menu" else "صفحه خانه"
                            1 -> if (isEnglish) "Library Archive" else "کتابخانه پرونده‌ها"
                            else -> if (isEnglish) "Design Studio" else "استودیوی طراحی"
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Motion Presets (33)" else "انواع انیمیشن و افکت حرکتی (۳۳ مدل)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MotionPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = a.primaryPreset == preset,
                            onClick = { onUpdate(profile.copy(animation = a.copy(primaryPreset = preset, pageEnter = preset))) },
                            label = { Text(if (isEnglish) preset.titleEn else preset.titleFa, maxLines = 1) }
                        )
                    }
                }
            }
        }

        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEnglish) "Physics & Curves" else "فیزیک حرکت و منحنی سرعت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LabeledSlider(if (isEnglish) "Duration" else "زمان انیمیشن", a.durationMs.toFloat(), 80f..600f, "${a.durationMs}ms") {
                    onUpdate(profile.copy(animation = a.copy(durationMs = it.toInt())))
                }
                LabeledSlider(if (isEnglish) "Speed Multiplier" else "ضریب سرعت", a.speedMultiplier, 0.4f..2.0f, "${"%.2f".format(a.speedMultiplier)}x") {
                    onUpdate(profile.copy(animation = a.copy(speedMultiplier = it)))
                }
                LabeledSlider(if (isEnglish) "Spring Stiffness" else "سختی فنر", a.stiffness, 120f..850f, "${a.stiffness.toInt()}") {
                    onUpdate(profile.copy(animation = a.copy(stiffness = it)))
                }
                LabeledSlider(if (isEnglish) "Spring Damping" else "میرایی (Damping)", a.damping, 0.4f..1.0f, "${"%.2f".format(a.damping)}") {
                    onUpdate(profile.copy(animation = a.copy(damping = it)))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EasingCurveOption.entries.forEach { curve ->
                        FilterChip(
                            selected = a.easingCurve == curve,
                            onClick = { onUpdate(profile.copy(animation = a.copy(easingCurve = curve))) },
                            label = { Text(if (isEnglish) curve.titleEn else curve.titleFa) }
                        )
                    }
                }
                EngineToggleRow(if (isEnglish) "Shimmer Sheen" else "درخشش عبوری (Shimmer)", a.shimmerEnabled) {
                    onUpdate(profile.copy(animation = a.copy(shimmerEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "Animated Border Beam" else "پرتو نوری دور کارت‌ها", a.animatedBorderEnabled) {
                    onUpdate(profile.copy(animation = a.copy(animatedBorderEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "3D Gyroscope Tilt" else "شیب سه‌بعدی با چرخش گوشی", a.tilt3DEnabled) {
                    onUpdate(profile.copy(animation = a.copy(tilt3DEnabled = it)))
                }
                EngineToggleRow(if (isEnglish) "Magnetic Touch Press" else "فشردگی لمسی مغناطیسی", a.magneticEnabled) {
                    onUpdate(profile.copy(animation = a.copy(magneticEnabled = it)))
                }
            }
        }
    }
}

@Composable
fun EngineToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onCheckedChange(!checked) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

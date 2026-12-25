package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.IconVisualStyle
import com.example.data.local.ThemeMode
import com.example.data.local.UiDensity
import com.example.design.studio.designStudio2Section
import com.example.design.tokens.StudioLevel
import com.example.engine.AnimatedShaderPreviewTile
import com.example.engine.BuiltInWallpaper
import com.example.engine.NavBarVariant
import com.example.engine.ShaderBackdropPreset
import com.example.engine.SurfaceMaterialKind
import com.example.engine.SurfaceTextureKind
import com.example.engine.ThemePresets
import com.example.engine.UiStylePreset
import com.example.engine.UltimateProfile
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.theme.LocalIsDarkTheme
import com.example.util.toPersianDigits

/**
 * Unified "ظاهر رابط کاربری" (Appearance) section inside Settings.
 * Contains:
 * 1. Live Interactive Preview (header, card, plate badge, button, and matching bottom navbar)
 * 2. Explicit "اعمال" (Apply) button to commit the draft preset across the whole app
 * 3. Selectable list of the EXACT 13 requested styles
 * 4. Essential optical sliders (Opacity, Blur, Refraction, Dispersion, Corner Radius),
 *    Theme Mode, UI Density, Icon Style, and Reset button.
 */
fun LazyListScope.appearanceSettingsSection(
    activeProfile: UltimateProfile,
    draftPreset: UiStylePreset,
    onSelectDraftPreset: (UiStylePreset) -> Unit,
    onApplyDraftPreset: (UiStylePreset) -> Unit,
    onUpdateProfile: (UltimateProfile) -> Unit,
    onResetDefaults: () -> Unit,
    isEnglish: Boolean,
    density: Float,
    studioLevel: StudioLevel = StudioLevel.ADVANCED,
    onSelectStudioLevel: (StudioLevel) -> Unit = {},
    onOpenOpticalLab: () -> Unit = {},
    onOpenSandboxPreview: () -> Unit = {}
) {
    val draftSpec = ThemePresets.specFor(draftPreset)
    val isDraftActive = activeProfile.activeStylePreset == draftPreset

    // 0. Design Studio 2.0 (20 families, 8x switches/sliders/docks, Optical Lab & Real Sandbox)
    designStudio2Section(
        activeProfile = activeProfile,
        studioLevel = studioLevel,
        onSelectStudioLevel = onSelectStudioLevel,
        onUpdateProfile = onUpdateProfile,
        onOpenOpticalLab = onOpenOpticalLab,
        onOpenSandboxPreview = onOpenSandboxPreview,
        isEnglish = isEnglish,
        density = density
    )

    // 1. Live Preview + Apply Button
    item(key = "appearance_live_preview") {
        AppearanceLivePreviewCard(
            activeProfile = activeProfile,
            draftPreset = draftPreset,
            isDraftActive = isDraftActive,
            isEnglish = isEnglish,
            density = density,
            onApply = { onApplyDraftPreset(draftPreset) }
        )
    }

    // 2. Exact 13-style List
    item(key = "appearance_styles_header") {
        Text(
            text = if (isEnglish) "Interface Effects & Themes (13)" else "انتخاب افکت و تم رابط کاربری (۱۳ مورد)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)
        )
    }

    items(UiStylePreset.entries, key = { "style_item_${it.name}" }) { preset ->
        val spec = ThemePresets.specFor(preset)
        val isDark = LocalIsDarkTheme.current
        val selected = draftPreset == preset
        val active = activeProfile.activeStylePreset == preset
        val c1 = Color(if (isDark) spec.darkPrimary else spec.lightPrimary)
        val c2 = Color(if (isDark) spec.darkSecondary else spec.lightSecondary)
        val c3 = Color(if (isDark) spec.darkTertiary else spec.lightTertiary)

        BayganSurface(
            elevated = selected,
            onClick = { onSelectDraftPreset(preset) },
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (selected) 2.dp else 0.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(activeProfile.layout.cornerRadiusDp.coerceIn(6f, 34f).dp)
                )
                .testTag("appearance_preset_${preset.name}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (14 * density).dp, vertical = (12 * density).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mini swatch tile
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(if (isDark) spec.darkBg else spec.lightBg),
                                    c1.copy(alpha = 0.72f),
                                    c2.copy(alpha = 0.60f)
                                )
                            )
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), c3.copy(alpha = 0.65f))),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(c1)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isEnglish) preset.titleEn else preset.titleFa,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (active) {
                            BayganStatusBadge(
                                text = if (isEnglish) "Active" else "فعال",
                                color = Color(0xFF16A34A)
                            )
                        } else if (selected) {
                            BayganStatusBadge(
                                text = if (isEnglish) "Preview" else "پیش‌نمایش",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = if (isEnglish) preset.descriptionEn else preset.descriptionFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Inline mini dots palette
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(c1))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(c2))
                }
            }
        }
    }

    // 2b. High-Resolution Wallpapers Gallery (8 bespoke bundled artworks + Ken Burns motion)
    item(key = "appearance_wallpapers_gallery") {
        val sh = activeProfile.shader
        val num: (Int) -> String = { if (isEnglish) it.toString() else toPersianDigits(it.toString()) }
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Wallpapers & Art (8 HD)" else "تصاویر و پس‌زمینه‌های اختصاصی (۸ مدل HD)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    BayganStatusBadge(
                        text = if (isEnglish) sh.builtInWallpaper.titleEn else sh.builtInWallpaper.titleFa,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BuiltInWallpaper.entries, key = { "wp_${it.name}" }) { wp ->
                        val selected = sh.builtInWallpaper == wp
                        val res = wp.drawableRes
                        Column(
                            modifier = Modifier
                                .width(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(0.55f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateProfile(activeProfile.copy(shader = sh.copy(builtInWallpaper = wp)))
                                }
                                .testTag("wallpaper_${wp.name}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(124.dp)
                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (res != null) {
                                    val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
                                    AsyncImage(
                                        model = res,
                                        contentDescription = if (isEnglish) wp.titleEn else wp.titleFa,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(124.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(124.dp)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                            Text(
                                text = if (isEnglish) wp.titleEn else wp.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (sh.builtInWallpaper != BuiltInWallpaper.NONE) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEnglish) "Live Ken Burns Motion" else "حرکت زنده و تنفسی روی تصویر",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = sh.wallpaperKenBurns,
                            onCheckedChange = { onUpdateProfile(activeProfile.copy(shader = sh.copy(wallpaperKenBurns = it))) }
                        )
                    }
                    Text(
                        if (isEnglish) "Wallpaper Visibility: ${(sh.wallpaperOpacity * 100).toInt()}%"
                        else "وضوح تصویر پس‌زمینه: ${num((sh.wallpaperOpacity * 100).toInt())}٪",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = sh.wallpaperOpacity,
                        onValueChange = { onUpdateProfile(activeProfile.copy(shader = sh.copy(wallpaperOpacity = it))) },
                        valueRange = 0.28f..0.95f
                    )
                }
            }
        }
    }

    // 2c. Real Macro Surface Textures Gallery (4 PBR-style macro textures)
    item(key = "appearance_textures_gallery") {
        val mat = activeProfile.material
        val num: (Int) -> String = { if (isEnglish) it.toString() else toPersianDigits(it.toString()) }
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEnglish) "Card Surface Textures (Macro)" else "تکسچر و بافت واقعی سطوح و کارت‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(SurfaceTextureKind.entries, key = { "tex_${it.name}" }) { tex ->
                        val selected = mat.surfaceTexture == tex
                        val res = tex.drawableRes
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(0.55f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateProfile(activeProfile.copy(material = mat.copy(surfaceTexture = tex)))
                                }
                                .testTag("texture_${tex.name}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (res != null) {
                                    val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
                                    AsyncImage(
                                        model = res,
                                        contentDescription = if (isEnglish) tex.titleEn else tex.titleFa,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(64.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(64.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                            Text(
                                text = if (isEnglish) tex.titleEn else tex.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                if (mat.surfaceTexture != SurfaceTextureKind.NONE) {
                    Text(
                        if (isEnglish) "Texture Depth: ${(mat.textureOpacity * 100).toInt()}%"
                        else "شدت بافت روی کارت‌ها: ${num((mat.textureOpacity * 100).toInt())}٪",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = mat.textureOpacity,
                        onValueChange = { onUpdateProfile(activeProfile.copy(material = mat.copy(textureOpacity = it))) },
                        valueRange = 0.06f..0.44f
                    )
                }
            }
        }
    }

    // 2d. Quick Live Animated Shaders Strip (blends right on top of wallpapers!)
    item(key = "appearance_live_shaders_strip") {
        val quickShaders = listOf(
            ShaderBackdropPreset.SYSTEM_CLEAN,
            ShaderBackdropPreset.AURORA,
            ShaderBackdropPreset.LIQUID_WAVES,
            ShaderBackdropPreset.WATER_RIPPLE,
            ShaderBackdropPreset.NEBULA,
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE,
            ShaderBackdropPreset.RETRO_SYNTHWAVE,
            ShaderBackdropPreset.GALAXY,
            ShaderBackdropPreset.PARTICLE_NETWORK,
            ShaderBackdropPreset.DIGITAL_RAIN,
            ShaderBackdropPreset.FIRE,
            ShaderBackdropPreset.LIGHT_RAYS,
            ShaderBackdropPreset.FLOATING_ORBS
        )
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEnglish) "Live Animated Overlay Effects" else "افکت‌های متحرک پس‌زمینه (پیش‌نمایش زنده)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quickShaders, key = { "app_sh_${it.name}" }) { shPreset ->
                        AnimatedShaderChoiceCard(
                            preset = shPreset,
                            selected = activeProfile.shader.backdropPreset == shPreset,
                            isEnglish = isEnglish,
                            onClick = {
                                onUpdateProfile(activeProfile.copy(shader = activeProfile.shader.copy(backdropPreset = shPreset)))
                            },
                            modifier = Modifier.width(126.dp)
                        )
                    }
                }
            }
        }
    }

    // 3. Theme Mode, Density & Icon Style
    item(key = "appearance_mode_density") {
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy((10 * density).dp)
            ) {
                Text(
                    if (isEnglish) "Brightness Mode" else "حالت روشنایی",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeMode.entries) { mode ->
                        FilterChip(
                            selected = activeProfile.themeMode == mode,
                            onClick = { onUpdateProfile(activeProfile.copy(themeMode = mode)) },
                            label = { Text(if (isEnglish) mode.titleEn else mode.titleFa, maxLines = 1) },
                            modifier = Modifier.testTag("theme_mode_${mode.name}")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Text(
                    if (isEnglish) "UI Spacing Density" else "فشردگی و فاصله بخش‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(UiDensity.entries) { d ->
                        FilterChip(
                            selected = activeProfile.layout.density == d,
                            onClick = { onUpdateProfile(activeProfile.copy(layout = activeProfile.layout.copy(density = d))) },
                            label = { Text(if (isEnglish) d.titleEn else d.titleFa, maxLines = 1) },
                            modifier = Modifier.testTag("ui_density_${d.name}")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Text(
                    if (isEnglish) "Icon Style" else "سبک آیکون‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconVisualStyle.entries) { style ->
                        FilterChip(
                            selected = activeProfile.icons.visualStyle == style,
                            onClick = { onUpdateProfile(activeProfile.copy(icons = activeProfile.icons.copy(visualStyle = style))) },
                            label = { Text(if (isEnglish) style.titleEn else style.titleFa, maxLines = 1) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEnglish) "Dynamic Wallpaper Colors (Material You)" else "هماهنگی با رنگ تصویر زمینه گوشی",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = activeProfile.colors.useDynamicWallpaperColors,
                        onCheckedChange = {
                            onUpdateProfile(activeProfile.copy(colors = activeProfile.colors.copy(useDynamicWallpaperColors = it)))
                        }
                    )
                }
            }
        }
    }

    // 4. Optical fine-tuning sliders (Opacity, Blur, Refraction, Dispersion, Corner Radius)
    item(key = "appearance_optics_sliders") {
        val g = activeProfile.liquidGlass
        val num: (Int) -> String = { if (isEnglish) it.toString() else toPersianDigits(it.toString()) }
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    if (isEnglish) "Glass Optics & Geometry" else "تنظیم دقیق شفافیت، شکست نور و گوشه‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (isEnglish) "Opacity: ${(g.opacity * 100).toInt()}%" else "شفافیت شیشه: ${num((g.opacity * 100).toInt())}٪",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = g.opacity,
                    onValueChange = { onUpdateProfile(activeProfile.copy(liquidGlass = g.copy(opacity = it))) },
                    valueRange = 0.42f..0.96f
                )

                Text(
                    if (isEnglish) "Blur Intensity: ${g.blurIntensity.toInt()}" else "شدت مات‌شدگی (Blur): ${num(g.blurIntensity.toInt())}",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = g.blurIntensity,
                    onValueChange = { onUpdateProfile(activeProfile.copy(liquidGlass = g.copy(blurIntensity = it))) },
                    valueRange = 0f..32f
                )

                Text(
                    if (isEnglish) "Refraction Amount: ${(g.refractionStrength * 100).toInt()}%" else "میزان شکست نور: ${num((g.refractionStrength * 100).toInt())}٪",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = g.refractionStrength,
                    onValueChange = { onUpdateProfile(activeProfile.copy(liquidGlass = g.copy(refractionStrength = it))) },
                    valueRange = 0f..1f
                )

                Text(
                    if (isEnglish) "Dispersion / Prism Rim: ${(g.chromaticAberration * 100).toInt()}%" else "پراکندگی منشوری لبه: ${num((g.chromaticAberration * 100).toInt())}٪",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = g.chromaticAberration,
                    onValueChange = { onUpdateProfile(activeProfile.copy(liquidGlass = g.copy(chromaticAberration = it))) },
                    valueRange = 0f..1f
                )

                Text(
                    if (isEnglish) "Corner Radius: ${activeProfile.layout.cornerRadiusDp.toInt()}dp" else "گردی گوشه‌ها: ${num(activeProfile.layout.cornerRadiusDp.toInt())}dp",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = activeProfile.layout.cornerRadiusDp,
                    onValueChange = { onUpdateProfile(activeProfile.copy(layout = activeProfile.layout.copy(cornerRadiusDp = it))) },
                    valueRange = 6f..32f
                )

                if (draftSpec.preset != activeProfile.activeStylePreset) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { onApplyDraftPreset(draftPreset) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isEnglish) "Apply ${draftPreset.titleEn}" else "اعمال «${draftPreset.titleFa}»",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEnglish) "Reset to Material You Default" else "بازگشت به پیش‌فرض متریال یو")
                }
            }
        }
    }
}

@Composable
private fun AppearanceLivePreviewCard(
    activeProfile: UltimateProfile,
    draftPreset: UiStylePreset,
    isDraftActive: Boolean,
    isEnglish: Boolean,
    density: Float,
    onApply: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val spec = ThemePresets.specFor(draftPreset)
    val bg = Color(if (isDark) spec.darkBg else spec.lightBg)
    val surface = Color(if (isDark) spec.darkSurface else spec.lightSurface)
    val primary = Color(if (isDark) spec.darkPrimary else spec.lightPrimary)
    val secondary = Color(if (isDark) spec.darkSecondary else spec.lightSecondary)
    val tertiary = Color(if (isDark) spec.darkTertiary else spec.lightTertiary)
    val textCol = Color(if (isDark) spec.darkText else spec.lightText)
    val corner = spec.cornerRadiusDp.coerceIn(6f, 26f).dp

    val backdropBrush = when (spec.materialKind) {
        SurfaceMaterialKind.LIQUID_GL_LENS -> Brush.linearGradient(listOf(bg, primary.copy(0.45f), secondary.copy(0.40f)))
        SurfaceMaterialKind.VITRO_SHADER -> Brush.linearGradient(listOf(bg, Color(0xFF1E3A8A).copy(0.65f), Color(0xFF7E22CE).copy(0.48f)))
        SurfaceMaterialKind.GLASS_HQ_PRISM -> Brush.linearGradient(listOf(bg, Color(0xFF22D3EE).copy(0.28f), Color(0xFFEC4899).copy(0.24f)))
        SurfaceMaterialKind.ANDROID_LIQUID_OPTICS,
        SurfaceMaterialKind.LIQUID_GLASS,
        SurfaceMaterialKind.CRYSTAL -> Brush.linearGradient(listOf(bg, primary.copy(0.30f), tertiary.copy(0.24f)))
        SurfaceMaterialKind.TITANIUM -> Brush.linearGradient(listOf(bg, lerp(bg, Color.White, if (isDark) 0.14f else 0.35f)))
        else -> Brush.verticalGradient(listOf(bg, bg))
    }

    val cardBorderBrush = when (spec.materialKind) {
        SurfaceMaterialKind.GLASS_HQ_PRISM -> Brush.linearGradient(listOf(Color.White.copy(0.9f), Color(0xFF22D3EE), Color(0xFFEC4899)))
        SurfaceMaterialKind.VITRO_SHADER -> Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC)))
        SurfaceMaterialKind.LIQUID_GL_LENS,
        SurfaceMaterialKind.CRYSTAL,
        SurfaceMaterialKind.ANDROID_LIQUID_OPTICS,
        SurfaceMaterialKind.LIQUID_GLASS -> Brush.linearGradient(listOf(Color.White.copy(0.92f), primary.copy(0.75f), secondary.copy(0.55f)))
        SurfaceMaterialKind.NULL_MINIMAL -> Brush.verticalGradient(listOf(Color(if (isDark) 0xFF3F3F46 else 0xFFD4D4D8), Color(if (isDark) 0xFF27272A else 0xFFE4E4E7)))
        else -> Brush.verticalGradient(listOf(primary.copy(0.35f), textCol.copy(0.18f)))
    }

    BayganSurface(elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) "Live Preview: ${draftPreset.titleEn}" else "پیش‌نمایش زنده: ${draftPreset.titleFa}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEnglish) draftPreset.descriptionEn else draftPreset.descriptionFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isDraftActive) {
                    BayganStatusBadge(if (isEnglish) "Active" else "فعال", Color(0xFF16A34A))
                }
            }

            // Realistic mini Baygan screen preview (shows bundled wallpaper + shader glow + texture!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(backdropBrush)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.45f), RoundedCornerShape(18.dp))
            ) {
                val previewWpRes = spec.defaultWallpaper.drawableRes ?: activeProfile.shader.builtInWallpaper.drawableRes
                if (previewWpRes != null) {
                    val previewPainter = if (LocalInspectionMode.current) painterResource(previewWpRes) else null
                    AsyncImage(
                        model = previewWpRes,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        alpha = 0.72f,
                        modifier = Modifier.matchParentSize()
                    )
                }
                if (spec.shaderBackdrop != ShaderBackdropPreset.SYSTEM_CLEAN) {
                    AnimatedShaderPreviewTile(
                        preset = spec.shaderBackdrop,
                        isDark = isDark,
                        primary = primary,
                        secondary = secondary,
                        tertiary = tertiary,
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { alpha = if (previewWpRes != null) 0.42f else 1f }
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg.copy(alpha = if (previewWpRes != null) 0.28f else 0.18f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Mini top header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEnglish) "Baygan Archive" else "بایگان • کتابخانه",
                            style = MaterialTheme.typography.labelLarge,
                            color = textCol,
                            fontWeight = FontWeight.Bold
                        )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(primary.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isEnglish) "14 files" else "۱۴ پرونده",
                            style = MaterialTheme.typography.labelSmall,
                            color = textCol,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Mini card inside preview (shows real macro texture too!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (spec.elevationDp > 2f) 6.dp else 0.dp, RoundedCornerShape(corner), ambientColor = primary.copy(0.30f))
                        .clip(RoundedCornerShape(corner))
                        .background(surface.copy(alpha = spec.glassOpacity.coerceIn(0.62f, 0.96f)))
                        .border(spec.borderWidthDp.coerceIn(0.8f, 1.8f).dp, cardBorderBrush, RoundedCornerShape(corner))
                ) {
                    val texRes = spec.defaultTexture.drawableRes ?: activeProfile.material.surfaceTexture.drawableRes
                    if (texRes != null) {
                        val previewTexPainter = if (LocalInspectionMode.current) painterResource(texRes) else null
                        AsyncImage(
                            model = texRes,
                            contentDescription = null,
                            placeholder = previewTexPainter,
                            error = previewTexPainter,
                            contentScale = ContentScale.Crop,
                            alpha = 0.22f,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEnglish) "Sample Record Card" else "پرونده نمونه (پیش‌نمایش)",
                                style = MaterialTheme.typography.titleSmall,
                                color = textCol,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            MiniPlateBadge(label = "۱۲ ب ۳۴۵ - ۶۷", isMoto = false)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(if (spec.navBarVariant == NavBarVariant.HUD_DOCK) 6.dp else 50.dp))
                                .background(primary)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Open" else "مشاهده",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (spec.preset == UiStylePreset.TITANIUM && isDark) Color(0xFF09090B)
                                else if (spec.preset == UiStylePreset.NULL_UI && isDark) Color(0xFF09090B)
                                else if (spec.preset == UiStylePreset.GLASS_HQ && isDark) Color(0xFF09090B)
                                else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Mini Bottom Navigation Bar preview matching the style's NavBarVariant
                val barShape = when (spec.navBarVariant) {
                    NavBarVariant.FLOATING_GLASS_PILL -> RoundedCornerShape(50.dp)
                    NavBarVariant.HUD_DOCK -> RoundedCornerShape(6.dp)
                    else -> RoundedCornerShape(12.dp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(barShape)
                        .background(surface.copy(alpha = if (spec.glassEnabled) 0.78f else 0.96f))
                        .border(1.dp, cardBorderBrush, barShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Icons.Default.Home to (if (isEnglish) "Home" else "خانه"),
                        Icons.Default.FolderCopy to (if (isEnglish) "Library" else "کتابخانه"),
                        Icons.Default.MoreHoriz to (if (isEnglish) "Settings" else "تنظیمات")
                    ).forEachIndexed { idx, (icon, label) ->
                        val activeTab = idx == 0
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (activeTab) primary.copy(alpha = 0.20f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(icon, null, tint = if (activeTab) primary else textCol.copy(0.65f), modifier = Modifier.size(16.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (activeTab) textCol else textCol.copy(0.65f), maxLines = 1)
                        }
                    }
                }
            }
            }

            // Explicit Apply button
            Button(
                onClick = onApply,
                enabled = !isDraftActive,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("appearance_apply_button")
            ) {
                Icon(
                    imageVector = if (isDraftActive) Icons.Default.CheckCircle else Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isDraftActive && isEnglish -> "Applied (Currently Active)"
                        isDraftActive -> "این افکت هم‌اکنون فعال است"
                        isEnglish -> "Apply ${draftPreset.titleEn}"
                        else -> "اعمال افکت «${draftPreset.titleFa}»"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

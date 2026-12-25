package com.example.design.studio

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
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.design.components.BayganSlider
import com.example.design.components.BayganSwitch
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.tokens.DesignFamilies
import com.example.design.tokens.DesignFamily
import com.example.design.tokens.NavDockVariant
import com.example.design.tokens.ShapeGrammar
import com.example.design.tokens.SliderVariant
import com.example.design.tokens.StudioLevel
import com.example.design.tokens.SwitchVariant
import com.example.engine.UltimateProfile
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalIsDarkTheme

/**
 * Design Studio 2.0 section embedded directly inside Settings -> ظاهر رابط کاربری.
 * Provides:
 * - Honest RendererTier badge
 * - Quick Launch buttons for Optical Test Lab & Real Full-Screen Sandbox Preview
 * - Studio Level toggle (Basic / Advanced / Expert)
 * - 20 genuinely distinct Design Families gallery
 * - Live interactive selectors for 8 Switches, 8 Sliders, 8 NavDocks, and 5 ShapeGrammars
 */
fun LazyListScope.designStudio2Section(
    activeProfile: UltimateProfile,
    studioLevel: StudioLevel,
    onSelectStudioLevel: (StudioLevel) -> Unit,
    onUpdateProfile: (UltimateProfile) -> Unit,
    onOpenOpticalLab: () -> Unit,
    onOpenSandboxPreview: () -> Unit,
    isEnglish: Boolean,
    density: Float
) {
    // Honest capability banner + Optical Test Lab & Real Sandbox launch buttons
    item(key = "ds2_labs_launcher") {
        val tier = LocalRendererTier.current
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
                            if (isEnglish) "Baygan Design Engine 2.0" else "موتور گرافیکی بایگان ۲.۰",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isEnglish) tier.titleEn else tier.titleFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BayganStatusBadge(
                        text = when (tier) {
                            RendererTier.REAL_OPTICAL_AGSL_BACKDROP -> "AGSL 33+"
                            RendererTier.RENDER_EFFECT_BLUR_BACKDROP -> "Blur 31+"
                            RendererTier.COMPAT_FROSTED_FALLBACK -> "Compat"
                        },
                        color = when (tier) {
                            RendererTier.REAL_OPTICAL_AGSL_BACKDROP -> Color(0xFF16A34A)
                            RendererTier.RENDER_EFFECT_BLUR_BACKDROP -> Color(0xFF0EA5E9)
                            RendererTier.COMPAT_FROSTED_FALLBACK -> Color(0xFFF59E0B)
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenOpticalLab,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_optical_lab_btn")
                    ) {
                        Icon(Icons.Default.Science, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            if (isEnglish) "Optical Lab" else "آزمایشگاه شیشه",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenSandboxPreview,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_sandbox_btn")
                    ) {
                        Icon(Icons.Default.Preview, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            if (isEnglish) "Real Sandbox" else "پیش‌نمایش واقعی",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioLevel.entries, key = { "slvl_${it.name}" }) { level ->
                        FilterChip(
                            selected = studioLevel == level,
                            onClick = { onSelectStudioLevel(level) },
                            label = {
                                Text(
                                    if (isEnglish) level.titleEn else level.titleFa,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("studio_level_${level.name}")
                        )
                    }
                }
            }
        }
    }

    // 20 Distinct Design Families Gallery
    item(key = "ds2_families_gallery") {
        val isDark = LocalIsDarkTheme.current
        BayganSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEnglish) "20 Design Families (Independent Systems)" else "۲۰ خانواده طراحی کاملاً مستقل",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(DesignFamily.entries, key = { "fam_${it.name}" }) { fam ->
                        val spec = DesignFamilies.specFor(fam)
                        val selected = activeProfile.designFamily == fam
                        val c1 = Color(spec.primaryHex)
                        val c2 = Color(spec.secondaryHex)
                        val bg = Color(if (isDark) spec.darkBgHex else spec.lightBgHex)
                        val surf = Color(if (isDark) spec.darkSurfaceHex else spec.lightSurfaceHex)
                        val textCol = Color(if (isDark) spec.darkTextHex else spec.lightTextHex)
                        Column(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(bg)
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(0.6f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    val updated = DesignFamilies.applyFamily(activeProfile, fam, preserveThemeMode = false)
                                    onUpdateProfile(updated)
                                }
                                .padding(10.dp)
                                .testTag("design_family_${fam.name}"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(c1))
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(c2))
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier.size(18.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(spec.cornerRadiusDp.coerceIn(4f, 16f).dp))
                                    .background(surf)
                                    .border(
                                        0.8.dp,
                                        Brush.linearGradient(listOf(c1.copy(0.65f), c2.copy(0.45f))),
                                        RoundedCornerShape(spec.cornerRadiusDp.coerceIn(4f, 16f).dp)
                                    ),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = if (isEnglish) fam.categoryEn else fam.categoryFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textCol,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            Text(
                                text = if (isEnglish) fam.titleEn else fam.titleFa,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textCol,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEnglish) fam.summaryEn else fam.summaryFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = textCol.copy(alpha = 0.72f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Component Variants (Shown in Advanced & Expert studio levels)
    if (studioLevel != StudioLevel.BASIC) {
        item(key = "ds2_component_variants") {
            val comp = activeProfile.components
            var demoSwitch by remember { mutableStateOf(true) }
            var demoSlider by remember { mutableFloatStateOf(0.58f) }

            BayganSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding((14 * density).dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        if (isEnglish) "Component Registry (Live Variants)" else "کتابخانه کامپوننت‌های متمایز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Switch Variants (8)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEnglish) "Switch Style (8)" else "مدل کلید Switch (۸ مدل)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        BayganSwitch(
                            checked = demoSwitch,
                            onCheckedChange = { demoSwitch = it },
                            variant = comp.switchVariant,
                            isEnglish = isEnglish
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SwitchVariant.entries, key = { "swv_${it.name}" }) { sw ->
                            FilterChip(
                                selected = comp.switchVariant == sw,
                                onClick = {
                                    onUpdateProfile(activeProfile.copy(components = comp.copy(switchVariant = sw)))
                                },
                                label = { Text(if (isEnglish) sw.titleEn else sw.titleFa, maxLines = 1) },
                                modifier = Modifier.testTag("switch_variant_${sw.name}")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f))

                    // Slider Variants (8)
                    Text(
                        if (isEnglish) "Slider Style (8)" else "مدل اسلایدر (۸ مدل)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    BayganSlider(
                        value = demoSlider,
                        onValueChange = { demoSlider = it },
                        variant = comp.sliderVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SliderVariant.entries, key = { "slv_${it.name}" }) { sl ->
                            FilterChip(
                                selected = comp.sliderVariant == sl,
                                onClick = {
                                    onUpdateProfile(activeProfile.copy(components = comp.copy(sliderVariant = sl)))
                                },
                                label = { Text(if (isEnglish) sl.titleEn else sl.titleFa, maxLines = 1) },
                                modifier = Modifier.testTag("slider_variant_${sl.name}")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f))

                    // Navigation Bar / Dock Variants (8)
                    Text(
                        if (isEnglish) "Navigation Bar / Dock (8)" else "مدل نوار ناوبری / داک (۸ مدل)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NavDockVariant.entries, key = { "ndv_${it.name}" }) { nd ->
                            FilterChip(
                                selected = comp.navDockVariant == nd,
                                onClick = {
                                    onUpdateProfile(activeProfile.copy(components = comp.copy(navDockVariant = nd)))
                                },
                                label = { Text(if (isEnglish) nd.titleEn else nd.titleFa, maxLines = 1) },
                                modifier = Modifier.testTag("nav_dock_${nd.name}")
                            )
                        }
                    }

                    if (studioLevel == StudioLevel.EXPERT) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f))
                        Text(
                            if (isEnglish) "Shape Grammar (5)" else "هندسه گوشه‌ها (Shape Grammar)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShapeGrammar.entries, key = { "shg_${it.name}" }) { sg ->
                                FilterChip(
                                    selected = comp.shapeGrammar == sg,
                                    onClick = {
                                        onUpdateProfile(activeProfile.copy(components = comp.copy(shapeGrammar = sg)))
                                    },
                                    label = { Text(if (isEnglish) sg.titleEn else sg.titleFa, maxLines = 1) },
                                    modifier = Modifier.testTag("shape_grammar_${sg.name}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

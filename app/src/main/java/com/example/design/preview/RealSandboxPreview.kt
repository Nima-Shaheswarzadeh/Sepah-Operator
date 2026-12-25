package com.example.design.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.data.local.RecordEntity
import com.example.data.local.ThemeMode
import com.example.design.components.BayganNavItem
import com.example.design.components.BayganNavigationBar
import com.example.design.components.BayganSlider
import com.example.design.components.BayganSwitch
import com.example.design.motion.DistinctMotionRegistry
import com.example.design.motion.bayganDistinctEntrance
import com.example.design.motion.bayganMagneticPointer
import com.example.design.motion.bayganSquashPress
import com.example.design.tokens.DesignFamilies
import com.example.design.tokens.DesignFamily
import com.example.design.tokens.SliderVariant
import com.example.design.tokens.SwitchVariant
import com.example.engine.MotionPreset
import com.example.engine.UltimateProfile
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.components.DynamicAppBackdrop
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BayganTheme
import com.example.ui.theme.LocalAppStrings
import kotlinx.coroutines.delay

/**
 * Isolated Real Sandbox Preview rendering the ACTUAL HomeScreen, NavigationBar,
 * all 8 Switches, all 8 Sliders, and real DistinctMotionRegistry physics demos
 * using safe in-memory mock RecordEntity data — zero writes to Room DB.
 */
@Composable
fun RealSandboxPreviewScreen(
    originalProfile: UltimateProfile,
    settings: AppSettings,
    onApplyProfile: (UltimateProfile) -> Unit,
    onNavigateBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.isEnglish

    var draftProfile by remember(originalProfile) { mutableStateOf(originalProfile) }
    var compareOriginal by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Home, 1=Components Lab, 2=Motion Lab

    val previewProfile = if (compareOriginal) originalProfile else draftProfile

    val sampleRecords = remember(isEnglish) {
        listOf(
            RecordEntity(
                id = -101,
                firstName = if (isEnglish) "Sara" else "سارا",
                lastName = if (isEnglish) "Ahmadi" else "احمدی",
                carPlatePart1 = "24",
                carPlateLetter = "ب",
                carPlatePart2 = "618",
                carPlateCityCode = "11",
                autoCategory = if (isEnglish) "Vehicle" else "خودرو",
                latitude = 35.6892,
                longitude = 51.3890,
                locationLabel = if (isEnglish) "Central Square" else "میدان مرکزی"
            ),
            RecordEntity(
                id = -102,
                firstName = if (isEnglish) "Reza" else "رضا",
                lastName = if (isEnglish) "Karimi" else "کریمی",
                motoPlateTop = "412",
                motoPlateBottom = "88310",
                autoCategory = if (isEnglish) "Motorcycle" else "موتورسیکلت"
            ),
            RecordEntity(
                id = -103,
                firstName = if (isEnglish) "Sample" else "پرونده",
                lastName = if (isEnglish) "Record" else "نمونه اپراتور",
                mobileNumber = "09120000000",
                autoCategory = if (isEnglish) "Archive" else "بایگانی"
            )
        )
    }

    BayganTheme(settings = settings, ultimateProfile = previewProfile) {
        DynamicAppBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.testTag("sandbox_cancel")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = if (isEnglish) "Cancel" else "انصراف")
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (compareOriginal) {
                                            if (isEnglish) "Before (Active)" else "قبل (فعلی)"
                                        } else {
                                            if (isEnglish) "Live Sandbox: ${draftProfile.designFamily.titleEn}" else "پیش‌نمایش واقعی: ${draftProfile.designFamily.titleFa}"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isEnglish) "Sample data • Database untouched" else "داده نمونه • بدون تغییر در بایگانی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { compareOriginal = !compareOriginal },
                                    modifier = Modifier.testTag("sandbox_compare")
                                ) {
                                    Icon(
                                        Icons.Default.Compare,
                                        contentDescription = if (isEnglish) "Compare" else "مقایسه قبل/بعد",
                                        tint = if (compareOriginal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val nextMode = when (draftProfile.themeMode) {
                                            ThemeMode.DARK -> ThemeMode.LIGHT
                                            else -> ThemeMode.DARK
                                        }
                                        draftProfile = draftProfile.copy(themeMode = nextMode)
                                    },
                                    modifier = Modifier.testTag("sandbox_theme_toggle")
                                ) {
                                    Icon(
                                        if (previewProfile.themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = if (isEnglish) "Toggle Day/Night" else "تغییر شب/روز"
                                    )
                                }
                            }

                            // Quick Design Family switcher inside sandbox
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(DesignFamily.entries, key = { "sb_fam_${it.name}" }) { fam ->
                                    FilterChip(
                                        selected = draftProfile.designFamily == fam,
                                        onClick = {
                                            compareOriginal = false
                                            draftProfile = DesignFamilies.applyFamily(draftProfile, fam, preserveThemeMode = false)
                                        },
                                        label = {
                                            Text(
                                                if (isEnglish) fam.titleEn else fam.titleFa,
                                                maxLines = 1
                                            )
                                        }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { draftProfile = originalProfile; compareOriginal = false },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = if (isEnglish) "Reset" else "بازنشانی")
                                }
                                Button(
                                    onClick = {
                                        onApplyProfile(draftProfile)
                                        onNavigateBack()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("sandbox_apply")
                                ) {
                                    Icon(Icons.Default.Check, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isEnglish) "Apply Theme to App" else "اعمال استایل به کل برنامه",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    val items = remember(isEnglish) {
                        listOf(
                            BayganNavItem(
                                if (isEnglish) "Home" else "خانه واقعی",
                                Icons.Filled.Home, Icons.Outlined.Home, "sb_tab_home"
                            ),
                            BayganNavItem(
                                if (isEnglish) "Widgets" else "کامپوننت‌ها",
                                Icons.Filled.Widgets, Icons.Outlined.Widgets, "sb_tab_widgets"
                            ),
                            BayganNavItem(
                                if (isEnglish) "Motion" else "آزمایش حرکت",
                                Icons.Filled.Animation, Icons.Outlined.FolderCopy, "sb_tab_motion"
                            )
                        )
                    }
                    BayganNavigationBar(
                        items = items,
                        activeTab = activeTab,
                        onSelect = { activeTab = it },
                        variant = previewProfile.components.navDockVariant
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (activeTab) {
                        0 -> HomeScreen(
                            records = sampleRecords,
                            settings = settings,
                            onCreateRecord = {},
                            onOpenRecord = {},
                            onOpenLibrary = { activeTab = 1 }
                        )

                        1 -> SandboxComponentsLab(isEnglish = isEnglish)

                        else -> SandboxMotionLab(isEnglish = isEnglish)
                    }
                }
            }
        }
    }
}

@Composable
private fun SandboxComponentsLab(isEnglish: Boolean) {
    var swStates by remember { mutableStateOf(List(SwitchVariant.entries.size) { it % 2 == 0 }) }
    var slStates by remember { mutableStateOf(List(SliderVariant.entries.size) { 0.35f + (it * 0.08f) }) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BayganSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isEnglish) "All 8 Distinct Switches" else "گالری زنده ۸ کلید (Switch) متمایز",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SwitchVariant.entries.forEachIndexed { idx, variant ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isEnglish) variant.titleEn else variant.titleFa,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            BayganSwitch(
                                checked = swStates[idx],
                                onCheckedChange = { newVal ->
                                    swStates = swStates.toMutableList().apply { this[idx] = newVal }
                                },
                                variant = variant,
                                isEnglish = isEnglish
                            )
                        }
                    }
                }
            }
        }

        item {
            BayganSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isEnglish) "All 8 Distinct Sliders" else "گالری زنده ۸ اسلایدر متمایز",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SliderVariant.entries.forEachIndexed { idx, variant ->
                        Text(
                            if (isEnglish) variant.titleEn else variant.titleFa,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        BayganSlider(
                            value = slStates[idx],
                            onValueChange = { v ->
                                slStates = slStates.toMutableList().apply { this[idx] = v }
                            },
                            variant = variant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SandboxMotionLab(isEnglish: Boolean) {
    var selectedPreset by remember { mutableStateOf(MotionPreset.FLIP) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(selectedPreset) {
        visible = false
        delay(120)
        visible = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BayganSurface(elevated = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEnglish) "Real Distinct Motion Lab" else "آزمایشگاه واقعی فیزیک و انیمیشن",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        BayganStatusBadge(
                            if (isEnglish) selectedPreset.titleEn else selectedPreset.titleFa,
                            MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            repeat(3) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(88.dp)
                                        .bayganDistinctEntrance(
                                            visible = visible,
                                            preset = selectedPreset,
                                            index = idx,
                                            durationMs = 520
                                        )
                                        .bayganMagneticPointer(enabled = selectedPreset == MotionPreset.MAGNETIC)
                                        .bayganSquashPress(enabled = selectedPreset == MotionPreset.ELASTIC || selectedPreset == MotionPreset.BOUNCE)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            when (idx) {
                                                0 -> MaterialTheme.colorScheme.primary
                                                1 -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.tertiary
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${idx + 1}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { visible = !visible },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEnglish) "Replay Motion" else "پخش مجدد انیمیشن", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(DistinctMotionRegistry.catalog, key = { "ml_${it.preset.name}" }) { meta ->
            val selected = selectedPreset == meta.preset
            BayganSurface(
                elevated = selected,
                onClick = { selectedPreset = meta.preset },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (selected) 2.dp else 0.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isEnglish) meta.preset.titleEn else meta.preset.titleFa,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            meta.mechanismSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BayganStatusBadge(
                        if (isEnglish) meta.familyEn else meta.familyFa,
                        if (meta.uses3D) Color(0xFF7C3AED) else if (meta.usesBlur) Color(0xFF0EA5E9) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

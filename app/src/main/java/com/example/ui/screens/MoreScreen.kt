package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.AccentPreset
import com.example.data.local.AnimationSpeed
import com.example.data.local.AnimationStyle
import com.example.data.local.AppFontOption
import com.example.data.local.AppLanguage
import com.example.data.local.AppSettings
import com.example.data.local.BackgroundStyle
import com.example.data.local.EditorLayoutMode
import com.example.data.local.GlassStyle
import com.example.data.local.IconVisualStyle
import com.example.data.local.LibraryCardStyle
import com.example.data.local.LockMode
import com.example.data.local.ThemeMode
import com.example.security.SecurityHelper
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.components.bayganContentTransform
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.fontFamilyFor
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.launch

enum class MoreSubPage {
    MENU,
    OPERATOR,
    APPEARANCE,
    FONTS_AND_LANG,
    ANIMATIONS,
    LAYOUTS,
    SECURITY,
    ABOUT
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoreScreen(
    settings: AppSettings,
    viewModel: BayganViewModel,
    onOpenStats: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenSyncHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var currentPage by rememberSaveable { mutableStateOf(MoreSubPage.MENU) }
    var operatorDraft by remember(settings.operatorName) { mutableStateOf(settings.operatorName) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingLockMode by remember { mutableStateOf(LockMode.PIN) }
    var newPinInput by remember { mutableStateOf("") }

    BackHandler(enabled = currentPage != MoreSubPage.MENU) {
        currentPage = MoreSubPage.MENU
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    if (strings.isEnglish) "Set Numeric PIN (4-6 digits)" else "تنظیم رمز عبور (۴ تا ۶ رقم)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (strings.isEnglish) "Choose a 4 to 6 digit PIN for secure access:"
                        else "یک رمز عددی بین ۴ تا ۶ رقم برای ورود امن به برنامه تعیین کنید:"
                    )
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { raw ->
                            newPinInput = toEnglishDigits(raw).filter { it.isDigit() }.take(6)
                        },
                        label = { Text(if (strings.isEnglish) "Numeric PIN" else "رمز عددی") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hash = SecurityHelper.hashPin(newPinInput)
                        scope.launch {
                            viewModel.settingsRepository.updateLockSettings(pendingLockMode, hash)
                        }
                        newPinInput = ""
                        showPinDialog = false
                    },
                    enabled = newPinInput.length >= 4
                ) {
                    Text(if (strings.isEnglish) "Save PIN" else "ذخیره رمز")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    newPinInput = ""
                    showPinDialog = false
                }) { Text(if (strings.isEnglish) "Cancel" else "انصراف") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                bayganContentTransform(settings.animationStyle, settings.animationSpeed, !strings.isEnglish)
            },
            label = "more_drill_down",
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) { page ->
            if (page == MoreSubPage.MENU) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Section 1: Tools moved from main nav (Stats, Map, Operator Sync)
                    item {
                        SectionGroupTitle(if (strings.isEnglish) "Tools & Reports" else "ابزارها و گزارش‌ها")
                        BayganSurface(elevated = true) {
                            Column {
                                MoreMenuRow(
                                    title = strings.statsSection,
                                    subtitle = if (strings.isEnglish) "Charts, categories & operator stats" else "نمودارها و تفکیک پرونده‌ها",
                                    icon = Icons.Default.BarChart,
                                    badgeColor = Color(0xFF007AFF),
                                    onClick = onOpenStats,
                                    testTag = "more_stats_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.mapSection,
                                    subtitle = if (strings.isEnglish) "Interactive geo-points viewer" else "مشاهده موقعیت‌های ثبت‌شده روی نقشه",
                                    icon = Icons.Default.Map,
                                    badgeColor = Color(0xFFFF9500),
                                    onClick = onOpenMap,
                                    testTag = "more_map_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.syncSection,
                                    subtitle = if (strings.isEnglish) "Offline Bluetooth, Wi-Fi & bundle sync" else "اشتراک‌گذاری آفلاین بین گوشی‌ها",
                                    icon = Icons.Default.Groups,
                                    badgeColor = Color(0xFF34C759),
                                    onClick = onOpenSyncHub,
                                    testTag = "more_sync_row"
                                )
                            }
                        }
                    }

                    // Section 2: Categorized Settings
                    item {
                        SectionGroupTitle(if (strings.isEnglish) "Settings" else "تنظیمات بخش‌بندی‌شده")
                        BayganSurface {
                            Column {
                                MoreMenuRow(
                                    title = if (strings.isEnglish) "Operator Identity" else "نام و هویت اپراتور",
                                    subtitle = settings.operatorName,
                                    icon = Icons.Default.Badge,
                                    badgeColor = Color(0xFF5856D6),
                                    onClick = { currentPage = MoreSubPage.OPERATOR },
                                    testTag = "more_operator_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.appearanceSection,
                                    subtitle = if (strings.isEnglish) {
                                        "${settings.glassStyle.titleEn} • ${settings.themeMode.titleEn}"
                                    } else {
                                        "${settings.glassStyle.titleFa} • ${settings.themeMode.titleFa}"
                                    },
                                    icon = Icons.Default.Palette,
                                    badgeColor = Color(0xFFFF2D55),
                                    onClick = { currentPage = MoreSubPage.APPEARANCE },
                                    testTag = "more_appearance_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.fontsAndLangSection,
                                    subtitle = if (strings.isEnglish) settings.fontOption.titleEn else settings.fontOption.titleFa,
                                    icon = Icons.Default.FontDownload,
                                    badgeColor = Color(0xFF00C7BE),
                                    onClick = { currentPage = MoreSubPage.FONTS_AND_LANG },
                                    testTag = "more_fonts_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.animationSection,
                                    subtitle = if (strings.isEnglish) settings.animationStyle.titleEn else settings.animationStyle.titleFa,
                                    icon = Icons.Default.Animation,
                                    badgeColor = Color(0xFFAF52DE),
                                    onClick = { currentPage = MoreSubPage.ANIMATIONS },
                                    testTag = "more_animations_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.layoutSection,
                                    subtitle = if (strings.isEnglish) settings.editorLayoutMode.titleEn else settings.editorLayoutMode.titleFa,
                                    icon = Icons.Default.ViewQuilt,
                                    badgeColor = Color(0xFF30B0C7),
                                    onClick = { currentPage = MoreSubPage.LAYOUTS },
                                    testTag = "more_layouts_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.securitySection,
                                    subtitle = if (strings.isEnglish) settings.lockMode.titleEn else settings.lockMode.titleFa,
                                    icon = Icons.Default.Lock,
                                    badgeColor = Color(0xFF8E8E93),
                                    onClick = { currentPage = MoreSubPage.SECURITY },
                                    testTag = "more_security_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.aboutSection,
                                    subtitle = if (strings.isEnglish) "Developer & links" else "اطلاعات توسعه‌دهنده",
                                    icon = Icons.Default.Info,
                                    badgeColor = Color(0xFF64748B),
                                    onClick = { currentPage = MoreSubPage.ABOUT },
                                    testTag = "more_about_row"
                                )
                            }
                        }
                    }

                    // Discreet low-contrast footer at the very bottom
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (strings.isEnglish) "Built by Nima Shaheswarzadeh" else "ساخته شده توسط نیما شهسوارزاده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(0.55f)
                                .clickable { currentPage = MoreSubPage.ABOUT }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            } else {
                // Drill-down Sub-page container with back bar
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { currentPage = MoreSubPage.MENU },
                                modifier = Modifier.testTag("more_subpage_back")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = if (strings.isEnglish) "Back" else "بازگشت"
                                )
                            }
                            Text(
                                text = when (page) {
                                    MoreSubPage.OPERATOR -> if (strings.isEnglish) "Operator Identity" else "نام و هویت اپراتور"
                                    MoreSubPage.APPEARANCE -> strings.appearanceSection
                                    MoreSubPage.FONTS_AND_LANG -> strings.fontsAndLangSection
                                    MoreSubPage.ANIMATIONS -> strings.animationSection
                                    MoreSubPage.LAYOUTS -> strings.layoutSection
                                    MoreSubPage.SECURITY -> strings.securitySection
                                    MoreSubPage.ABOUT -> strings.aboutSection
                                    MoreSubPage.MENU -> ""
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    when (page) {
                        MoreSubPage.OPERATOR -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = if (strings.isEnglish) {
                                                "This name identifies records created on this phone during team sync."
                                            } else {
                                                "این نام برای شناسایی پرونده‌های ثبت‌شده توسط این گوشی هنگام همگام‌سازی گروهی استفاده می‌شود."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedTextField(
                                            value = operatorDraft,
                                            onValueChange = { operatorDraft = it },
                                            label = { Text(if (strings.isEnglish) "Operator Name" else "نام دستگاه یا اپراتور") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("operator_name_input")
                                        )
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    viewModel.settingsRepository.updateOperatorName(operatorDraft)
                                                }
                                                val toastMsg = if (strings.isEnglish) {
                                                    "Operator name saved"
                                                } else {
                                                    "نام اپراتور ذخیره شد"
                                                }
                                                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("save_operator_button")
                                        ) {
                                            Text(strings.save, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.APPEARANCE -> {
                            // Theme Mode & Accent
                            item {
                                BayganSurface {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Color & Brightness" else "حالت رنگ و روشنایی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ThemeMode.entries.forEach { mode ->
                                                FilterChip(
                                                    selected = settings.themeMode == mode,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateThemeMode(mode) } },
                                                    label = { Text(if (strings.isEnglish) mode.titleEn else mode.titleFa) },
                                                    modifier = Modifier.testTag("theme_mode_${mode.name}")
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                if (strings.isEnglish) "System Dynamic Color (Material You)" else "رنگ پویای سیستم اندروید",
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Switch(
                                                checked = settings.useDynamicColor,
                                                onCheckedChange = { scope.launch { viewModel.settingsRepository.updateDynamicColor(it) } }
                                            )
                                        }
                                        if (!settings.useDynamicColor || settings.glassStyle == GlassStyle.IOS_CUPERTINO) {
                                            Text(
                                                if (strings.isEnglish) "Accent Color:" else "رنگ اصلی دلخواه:",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                AccentPreset.entries.forEach { preset ->
                                                    val selected = settings.accentPreset == preset
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(preset.primaryHex))
                                                            .border(
                                                                width = if (selected) 3.dp else 1.dp,
                                                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.4f),
                                                                shape = CircleShape
                                                            )
                                                            .clickable {
                                                                scope.launch { viewModel.settingsRepository.updateAccentPreset(preset) }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (selected) {
                                                            Icon(Icons.Default.Check, contentDescription = preset.titleFa, tint = Color.White, modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Surface & Glass & iOS styles
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Style, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (strings.isEnglish) "Design Style & Glass Effects" else "سبک طراحی، iOS و افکت‌های شیشه‌ای",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        GlassStyle.entries.forEach { style ->
                                            val selected = settings.glassStyle == style
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable {
                                                        scope.launch { viewModel.settingsRepository.updateGlassStyle(style) }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                                    .testTag("glass_style_${style.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateGlassStyle(style) } }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Column {
                                                    Text(
                                                        if (strings.isEnglish) style.titleEn else style.titleFa,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        if (strings.isEnglish) style.subtitleEn else style.subtitleFa,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            if (strings.isEnglish) "Icon Style (iOS Colorful / Win11 Monochrome)" else "سبک آیکون کنار بخش‌ها",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconVisualStyle.entries.forEach { ic ->
                                                FilterChip(
                                                    selected = settings.iconStyle == ic,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateIconStyle(ic) } },
                                                    label = { Text(if (strings.isEnglish) ic.titleEn else ic.titleFa) },
                                                    modifier = Modifier.testTag("icon_style_${ic.name}")
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            if (strings.isEnglish) "Background (Static & Animated)" else "پس‌زمینه برنامه (ثابت و متحرک)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            BackgroundStyle.entries.forEach { bg ->
                                                FilterChip(
                                                    selected = settings.backgroundStyle == bg,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateBackgroundStyle(bg) } },
                                                    label = { Text(if (strings.isEnglish) bg.titleEn else bg.titleFa) },
                                                    modifier = Modifier.testTag("bg_style_${bg.name}")
                                                )
                                            }
                                        }

                                        Text(
                                            if (strings.isEnglish) "Glass Opacity: ${(settings.glassOpacity * 100).toInt()}%"
                                            else "شفافیت سطوح شیشه‌ای: ${toPersianDigits((settings.glassOpacity * 100).toInt().toString())}٪"
                                        )
                                        Slider(
                                            value = settings.glassOpacity,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateGlassOpacity(it) } },
                                            valueRange = 0.45f..0.96f
                                        )

                                        Text(
                                            if (strings.isEnglish) "Blur Intensity: ${settings.blurIntensity.toInt()}"
                                            else "شدت بلور پس‌زمینه: ${toPersianDigits(settings.blurIntensity.toInt().toString())}"
                                        )
                                        Slider(
                                            value = settings.blurIntensity,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateBlurIntensity(it) } },
                                            valueRange = 0f..32f
                                        )

                                        Text(
                                            if (strings.isEnglish) "Corner Radius: ${settings.cornerRadiusDp.toInt()}dp"
                                            else "گردی گوشه کارت‌ها: ${toPersianDigits(settings.cornerRadiusDp.toInt().toString())}dp"
                                        )
                                        Slider(
                                            value = settings.cornerRadiusDp,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateCornerRadius(it) } },
                                            valueRange = 8f..32f
                                        )

                                        OutlinedButton(
                                            onClick = { scope.launch { viewModel.settingsRepository.resetAppearanceDefaults() } },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (strings.isEnglish) "Reset to Google System Defaults" else "بازگشت به ظاهر پیش‌فرض سیستمی گوگل")
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.FONTS_AND_LANG -> {
                            item {
                                BayganSurface {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (strings.isEnglish) "App Language & Direction" else "زبان و جهت برنامه",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            AppLanguage.entries.forEach { lang ->
                                                FilterChip(
                                                    selected = settings.language == lang,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateLanguage(lang) } },
                                                    label = { Text(lang.titleFa) },
                                                    modifier = Modifier.testTag("lang_${lang.name}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Persian & English Fonts" else "انتخاب فونت فارسی و انگلیسی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        AppFontOption.entries.forEach { font ->
                                            val selected = settings.fontOption == font
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { scope.launch { viewModel.settingsRepository.updateFontOption(font) } }
                                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                                    .testTag("font_${font.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateFontOption(font) } }
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (strings.isEnglish) font.titleEn else font.titleFa,
                                                        fontFamily = fontFamilyFor(font),
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodyLarge
                                                    )
                                                    Text(
                                                        text = if (font.isPersianFriendly) "نمونه متن فارسی • ۱۲۳۴۵" else "Sample English Text • 12345",
                                                        fontFamily = fontFamilyFor(font),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.ANIMATIONS -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Transition & List Animation Style" else "نوع انیمیشن جابجایی و لیست‌ها",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        AnimationStyle.entries.forEach { anim ->
                                            val selected = settings.animationStyle == anim
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { scope.launch { viewModel.settingsRepository.updateAnimationStyle(anim) } }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .testTag("anim_style_${anim.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateAnimationStyle(anim) } }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (strings.isEnglish) anim.titleEn else anim.titleFa)
                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text(
                                            if (strings.isEnglish) "Animation Speed" else "سرعت اجرای انیمیشن‌ها",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            AnimationSpeed.entries.forEach { spd ->
                                                FilterChip(
                                                    selected = settings.animationSpeed == spd,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateAnimationSpeed(spd) } },
                                                    label = { Text(if (strings.isEnglish) spd.titleEn else spd.titleFa) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.LAYOUTS -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Record Editor Navigation Layout" else "نحوه دسترسی بخش‌های فرم ثبت پرونده",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        EditorLayoutMode.entries.forEach { mode ->
                                            val selected = settings.editorLayoutMode == mode
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { scope.launch { viewModel.settingsRepository.updateEditorLayoutMode(mode) } }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .testTag("editor_layout_${mode.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateEditorLayoutMode(mode) } }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (strings.isEnglish) mode.titleEn else mode.titleFa)
                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text(
                                            if (strings.isEnglish) "Default Library Card Style" else "نحوه نمایش پیش‌فرض کتابخانه",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            LibraryCardStyle.entries.forEach { cardStyle ->
                                                FilterChip(
                                                    selected = settings.libraryCardStyle == cardStyle,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateLibraryCardStyle(cardStyle) } },
                                                    label = { Text(if (strings.isEnglish) cardStyle.titleEn else cardStyle.titleFa) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.SECURITY -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "App Lock & Biometrics" else "امنیت و قفل ورود به برنامه",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LockMode.entries.forEach { mode ->
                                            val selected = settings.lockMode == mode
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        if (mode == LockMode.NONE) {
                                                            scope.launch { viewModel.settingsRepository.updateLockSettings(LockMode.NONE, "") }
                                                        } else {
                                                            pendingLockMode = mode
                                                            showPinDialog = true
                                                        }
                                                    }
                                                    .padding(vertical = 6.dp)
                                                    .testTag("lock_mode_${mode.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = {
                                                        if (mode == LockMode.NONE) {
                                                            scope.launch { viewModel.settingsRepository.updateLockSettings(LockMode.NONE, "") }
                                                        } else {
                                                            pendingLockMode = mode
                                                            showPinDialog = true
                                                        }
                                                    }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (strings.isEnglish) mode.titleEn else mode.titleFa, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.ABOUT -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = strings.appName,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (strings.isEnglish) {
                                                "Built by Nima Shaheswarzadeh"
                                            } else {
                                                "ساخته شده توسط نیما شهسوارزاده"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://nima-shaheswarzadeh.github.io/"))
                                                    )
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Language, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(if (strings.isEnglish) "Developer Website" else "وب‌سایت توسعه‌دهنده")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Nima-Shaheswarzadeh"))
                                                    )
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Code, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("GitHub: Nima-Shaheswarzadeh")
                                        }
                                    }
                                }
                            }
                        }

                        MoreSubPage.MENU -> Unit
                    }

                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SectionGroupTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
private fun SubtleRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Composable
private fun MoreMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BayganSectionIcon(icon = icon, badgeColor = badgeColor, sizeDp = 34.dp)
        if (com.example.ui.theme.LocalAppSettings.current.iconStyle != IconVisualStyle.HIDDEN) {
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

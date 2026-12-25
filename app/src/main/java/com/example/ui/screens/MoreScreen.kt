package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.data.local.UiDensity
import com.example.security.SecurityHelper
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.components.bayganContentTransform
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.fontFamilyFor
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.delay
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

@Composable
fun MoreScreen(
    settings: AppSettings,
    viewModel: BayganViewModel,
    onOpenStats: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenSyncHub: () -> Unit,
    onOpenDesignStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val density = settings.uiDensity.scale

    var currentPage by rememberSaveable { mutableStateOf(MoreSubPage.MENU) }
    var operatorDraft by remember(settings.operatorName) { mutableStateOf(settings.operatorName) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingLockMode by remember { mutableStateOf(LockMode.PIN) }
    var newPinInput by remember { mutableStateOf("") }
    var showBgDropdown by remember { mutableStateOf(false) }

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
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = (14 * density).dp),
                    verticalArrangement = Arrangement.spacedBy((10 * density).dp)
                ) {
                    item {
                        SectionGroupTitle(if (strings.isEnglish) "Tools & Reports" else "ابزارها و گزارش‌ها")
                        BayganSurface(elevated = true) {
                            Column {
                                MoreMenuRow(
                                    title = strings.statsSection,
                                    subtitle = if (strings.isEnglish) "Charts, categories & operator stats" else "نمودارها و تفکیک پرونده‌ها",
                                    icon = Icons.Default.BarChart,
                                    badgeColor = Color(0xFF007AFF),
                                    density = density,
                                    onClick = onOpenStats,
                                    testTag = "more_stats_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.mapSection,
                                    subtitle = if (strings.isEnglish) "Interactive geo-points viewer" else "مشاهده موقعیت‌های ثبت‌شده روی نقشه",
                                    icon = Icons.Default.Map,
                                    badgeColor = Color(0xFFFF9500),
                                    density = density,
                                    onClick = onOpenMap,
                                    testTag = "more_map_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.syncSection,
                                    subtitle = if (strings.isEnglish) "Offline Bluetooth, Wi-Fi & bundle sync" else "اشتراک‌گذاری آفلاین بین گوشی‌ها",
                                    icon = Icons.Default.Groups,
                                    badgeColor = Color(0xFF34C759),
                                    density = density,
                                    onClick = onOpenSyncHub,
                                    testTag = "more_sync_row"
                                )
                            }
                        }
                    }

                    item {
                        SectionGroupTitle(if (strings.isEnglish) "Settings" else "تنظیمات بخش‌بندی‌شده")
                        BayganSurface {
                            Column {
                                MoreMenuRow(
                                    title = if (strings.isEnglish) "Design Studio (38 Styles • Shaders • Glass)" else "استودیوی طراحی و شخصی‌سازی پیشرفته",
                                    subtitle = if (strings.isEnglish) "Themes, Liquid Glass, AGSL shaders, 33 animations, fonts & JSON presets" else "۳۸ استایل مستقل، شیشه مایع، ۲۶ شیدر، ۳۳ انیمیشن و پروفایل JSON",
                                    icon = Icons.Default.Palette,
                                    badgeColor = Color(0xFF7C3AED),
                                    density = density,
                                    onClick = onOpenDesignStudio,
                                    testTag = "more_design_studio_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = if (strings.isEnglish) "Operator Identity" else "نام و هویت اپراتور",
                                    subtitle = settings.operatorName,
                                    icon = Icons.Default.Badge,
                                    badgeColor = Color(0xFF5856D6),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.OPERATOR },
                                    testTag = "more_operator_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.appearanceSection,
                                    subtitle = if (strings.isEnglish) {
                                        "${settings.glassStyle.titleEn} • ${settings.uiDensity.titleEn}"
                                    } else {
                                        "${settings.glassStyle.titleFa} • ${settings.uiDensity.titleFa}"
                                    },
                                    icon = Icons.Default.Palette,
                                    badgeColor = Color(0xFFFF2D55),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.APPEARANCE },
                                    testTag = "more_appearance_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.fontsAndLangSection,
                                    subtitle = if (strings.isEnglish) settings.fontOption.titleEn else settings.fontOption.titleFa,
                                    icon = Icons.Default.FontDownload,
                                    badgeColor = Color(0xFF00C7BE),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.FONTS_AND_LANG },
                                    testTag = "more_fonts_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.animationSection,
                                    subtitle = if (strings.isEnglish) settings.animationStyle.titleEn else settings.animationStyle.titleFa,
                                    icon = Icons.Default.Animation,
                                    badgeColor = Color(0xFFAF52DE),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.ANIMATIONS },
                                    testTag = "more_animations_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.layoutSection,
                                    subtitle = if (strings.isEnglish) settings.editorLayoutMode.titleEn else settings.editorLayoutMode.titleFa,
                                    icon = Icons.Default.ViewQuilt,
                                    badgeColor = Color(0xFF30B0C7),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.LAYOUTS },
                                    testTag = "more_layouts_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.securitySection,
                                    subtitle = if (strings.isEnglish) settings.lockMode.titleEn else settings.lockMode.titleFa,
                                    icon = Icons.Default.Lock,
                                    badgeColor = Color(0xFF8E8E93),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.SECURITY },
                                    testTag = "more_security_row"
                                )
                                SubtleRowDivider()
                                MoreMenuRow(
                                    title = strings.aboutSection,
                                    subtitle = if (strings.isEnglish) "Developer & links" else "اطلاعات توسعه‌دهنده",
                                    icon = Icons.Default.Info,
                                    badgeColor = Color(0xFF64748B),
                                    density = density,
                                    onClick = { currentPage = MoreSubPage.ABOUT },
                                    testTag = "more_about_row"
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = (12 * density).dp),
                    verticalArrangement = Arrangement.spacedBy((11 * density).dp)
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
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((10 * density).dp)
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
                            // Theme, Accent, and UI Spacing Density — Single-Row Horizontal Strips
                            item {
                                BayganSurface {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((8 * density).dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Color & Brightness" else "حالت رنگ و روشنایی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(ThemeMode.entries) { mode ->
                                                FilterChip(
                                                    selected = settings.themeMode == mode,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateThemeMode(mode) } },
                                                    label = { Text(if (strings.isEnglish) mode.titleEn else mode.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("theme_mode_${mode.name}")
                                                )
                                            }
                                        }

                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.FormatLineSpacing,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (strings.isEnglish) "Layout Spacing & Density" else "تراکم و فاصله‌بندی بخش‌ها",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(UiDensity.entries) { itemDensity ->
                                                FilterChip(
                                                    selected = settings.uiDensity == itemDensity,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateUiDensity(itemDensity) } },
                                                    label = { Text(if (strings.isEnglish) itemDensity.titleEn else itemDensity.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("ui_density_${itemDensity.name}")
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
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                contentPadding = PaddingValues(vertical = 2.dp)
                                            ) {
                                                items(AccentPreset.entries) { preset ->
                                                    val selected = settings.accentPreset == preset
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(preset.primaryHex))
                                                            .border(
                                                                width = if (selected) 3.dp else 1.dp,
                                                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.45f),
                                                                shape = CircleShape
                                                            )
                                                            .clickable {
                                                                scope.launch { viewModel.settingsRepository.updateAccentPreset(preset) }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (selected) {
                                                            Icon(
                                                                Icons.Default.Check,
                                                                contentDescription = preset.titleFa,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Surface & Glass & iOS styles + Icon style + Background Dropdown
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((9 * density).dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Style, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (strings.isEnglish) "Glass Effects & Surface Style" else "سبک طراحی، iOS و افکت‌های شیشه‌ای",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Single-row horizontal scrollable cards for GlassStyle
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(GlassStyle.entries) { style ->
                                                val selected = settings.glassStyle == style
                                                Column(
                                                    modifier = Modifier
                                                        .width(142.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                            if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                                                        )
                                                        .border(
                                                            width = if (selected) 1.5.dp else 0.7.dp,
                                                            color = if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                                            shape = RoundedCornerShape(14.dp)
                                                        )
                                                        .clickable {
                                                            scope.launch { viewModel.settingsRepository.updateGlassStyle(style) }
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 9.dp)
                                                        .testTag("glass_style_${style.name}"),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(18.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    glassSwatchBrush(style, MaterialTheme.colorScheme.primary)
                                                                )
                                                                .border(0.8.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                                        )
                                                        if (selected) {
                                                            Icon(
                                                                Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = if (strings.isEnglish) style.titleEn else style.titleFa,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = if (strings.isEnglish) style.subtitleEn else style.subtitleFa,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            if (strings.isEnglish) "Icon Style (iOS / Win11)" else "سبک آیکون کنار بخش‌ها",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(IconVisualStyle.entries) { ic ->
                                                FilterChip(
                                                    selected = settings.iconStyle == ic,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateIconStyle(ic) } },
                                                    label = { Text(if (strings.isEnglish) ic.titleEn else ic.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("icon_style_${ic.name}")
                                                )
                                            }
                                        }

                                        // Background compact Dropdown selector (zero vertical bloat!)
                                        Text(
                                            if (strings.isEnglish) "Background (Static & Animated)" else "پس‌زمینه برنامه (ثابت و متحرک)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box {
                                            OutlinedButton(
                                                onClick = { showBgDropdown = true },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("bg_style_dropdown")
                                            ) {
                                                Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (strings.isEnglish) settings.backgroundStyle.titleEn else settings.backgroundStyle.titleFa,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                            }
                                            DropdownMenu(
                                                expanded = showBgDropdown,
                                                onDismissRequest = { showBgDropdown = false }
                                            ) {
                                                BackgroundStyle.entries.forEach { bg ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = if (strings.isEnglish) bg.titleEn else bg.titleFa,
                                                                fontWeight = if (settings.backgroundStyle == bg) FontWeight.Bold else FontWeight.Normal
                                                            )
                                                        },
                                                        trailingIcon = if (settings.backgroundStyle == bg) {
                                                            { Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                                        } else null,
                                                        onClick = {
                                                            showBgDropdown = false
                                                            scope.launch { viewModel.settingsRepository.updateBackgroundStyle(bg) }
                                                        },
                                                        modifier = Modifier.testTag("bg_style_${bg.name}")
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            if (strings.isEnglish) "Glass Opacity: ${(settings.glassOpacity * 100).toInt()}%"
                                            else "شفافیت سطوح شیشه‌ای: ${toPersianDigits((settings.glassOpacity * 100).toInt().toString())}٪",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Slider(
                                            value = settings.glassOpacity,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateGlassOpacity(it) } },
                                            valueRange = 0.45f..0.96f
                                        )

                                        Text(
                                            if (strings.isEnglish) "Blur Intensity: ${settings.blurIntensity.toInt()}"
                                            else "شدت بلور پس‌زمینه: ${toPersianDigits(settings.blurIntensity.toInt().toString())}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Slider(
                                            value = settings.blurIntensity,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateBlurIntensity(it) } },
                                            valueRange = 0f..32f
                                        )

                                        Text(
                                            if (strings.isEnglish) "Corner Radius: ${settings.cornerRadiusDp.toInt()}dp"
                                            else "گردی گوشه کارت‌ها: ${toPersianDigits(settings.cornerRadiusDp.toInt().toString())}dp",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Slider(
                                            value = settings.cornerRadiusDp,
                                            onValueChange = { scope.launch { viewModel.settingsRepository.updateCornerRadius(it) } },
                                            valueRange = 8f..32f
                                        )

                                        OutlinedButton(
                                            onClick = { scope.launch { viewModel.settingsRepository.resetAppearanceDefaults() } },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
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
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((8 * density).dp)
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
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(AppLanguage.entries) { lang ->
                                                FilterChip(
                                                    selected = settings.language == lang,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateLanguage(lang) } },
                                                    label = { Text(lang.titleFa, maxLines = 1) },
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
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((6 * density).dp)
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
                                                    .padding(horizontal = 10.dp, vertical = (7 * density).dp)
                                                    .testTag("font_${font.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateFontOption(font) } }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (strings.isEnglish) font.titleEn else font.titleFa,
                                                        fontFamily = fontFamilyFor(font),
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                    Text(
                                                        text = if (font.isPersianFriendly) "نمونه متن فارسی • ۱۲۳۴۵" else "Sample English Text • 12345",
                                                        fontFamily = fontFamilyFor(font),
                                                        style = MaterialTheme.typography.labelSmall,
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
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((8 * density).dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Transition Style" else "نوع انیمیشن جابجایی و لیست‌ها",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(AnimationStyle.entries) { anim ->
                                                FilterChip(
                                                    selected = settings.animationStyle == anim,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateAnimationStyle(anim) } },
                                                    label = { Text(if (strings.isEnglish) anim.titleEn else anim.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("anim_style_${anim.name}")
                                                )
                                            }
                                        }

                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )

                                        Text(
                                            if (strings.isEnglish) "Animation Speed" else "سرعت اجرای انیمیشن‌ها",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(AnimationSpeed.entries) { spd ->
                                                FilterChip(
                                                    selected = settings.animationSpeed == spd,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateAnimationSpeed(spd) } },
                                                    label = { Text(if (strings.isEnglish) spd.titleEn else spd.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("anim_speed_${spd.name}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Interactive Live Animation Preview Box (Mini menu -> Submenu loop)
                            item {
                                AnimationLivePreviewCard(
                                    settings = settings,
                                    isEnglish = strings.isEnglish,
                                    density = density
                                )
                            }
                        }

                        MoreSubPage.LAYOUTS -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((8 * density).dp)
                                    ) {
                                        Text(
                                            if (strings.isEnglish) "Record Editor Layout" else "طرح‌بندی بخش‌های فرم ثبت پرونده",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(EditorLayoutMode.entries) { mode ->
                                                FilterChip(
                                                    selected = settings.editorLayoutMode == mode,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateEditorLayoutMode(mode) } },
                                                    label = { Text(if (strings.isEnglish) mode.titleEn else mode.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("editor_layout_${mode.name}")
                                                )
                                            }
                                        }

                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )

                                        Text(
                                            if (strings.isEnglish) "Default Library Card Style" else "نحوه نمایش پیش‌فرض کتابخانه",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(LibraryCardStyle.entries) { cardStyle ->
                                                FilterChip(
                                                    selected = settings.libraryCardStyle == cardStyle,
                                                    onClick = { scope.launch { viewModel.settingsRepository.updateLibraryCardStyle(cardStyle) } },
                                                    label = { Text(if (strings.isEnglish) cardStyle.titleEn else cardStyle.titleFa, maxLines = 1) },
                                                    modifier = Modifier.testTag("library_style_${cardStyle.name}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Live Interactive Editor Layout Preview
                            item {
                                EditorLayoutLivePreviewCard(
                                    settings = settings,
                                    isEnglish = strings.isEnglish,
                                    density = density
                                )
                            }

                            // Live Library Card Style Preview
                            item {
                                LibraryStyleLivePreviewCard(
                                    settings = settings,
                                    isEnglish = strings.isEnglish,
                                    density = density
                                )
                            }
                        }

                        MoreSubPage.SECURITY -> {
                            item {
                                BayganSurface(elevated = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding((14 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((8 * density).dp)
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
                                                    .padding(vertical = (5 * density).dp)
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
                                            .padding((18 * density).dp),
                                        verticalArrangement = Arrangement.spacedBy((10 * density).dp),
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
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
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
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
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

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AnimationLivePreviewCard(
    settings: AppSettings,
    isEnglish: Boolean,
    density: Float
) {
    var previewScreen by remember { mutableIntStateOf(0) }
    var replayTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(settings.animationStyle, settings.animationSpeed, replayTick) {
        val holdMs = (1550f * settings.animationSpeed.durationMultiplier).toLong().coerceIn(900L, 2600L)
        while (true) {
            delay(holdMs)
            previewScreen = if (previewScreen == 0) 1 else 0
        }
    }

    BayganSurface(elevated = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((14 * density).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) "Live Transition Preview" else "پیش‌نمایش زنده انیمیشن",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish) "Mini menu moving between pages" else "نمایش جابجایی خودکار بین دو منو (قابل کلیک)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        previewScreen = if (previewScreen == 0) 1 else 0
                        replayTick++
                    },
                    modifier = Modifier.testTag("anim_preview_replay")
                ) {
                    Icon(
                        Icons.Default.Replay,
                        contentDescription = if (isEnglish) "Replay" else "تکرار پیش‌نمایش"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))
                    .border(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { previewScreen = if (previewScreen == 0) 1 else 0 }
                    .padding(10.dp)
                    .testTag("animation_live_preview_box")
            ) {
                AnimatedContent(
                    targetState = previewScreen,
                    transitionSpec = {
                        bayganContentTransform(settings.animationStyle, settings.animationSpeed, !isEnglish)
                    },
                    label = "anim_live_preview"
                ) { screenIdx ->
                    if (screenIdx == 0) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Main Mini Menu" else "منوی اصلی نمونه",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            listOf(
                                (if (isEnglish) "Identity & Contact" else "هویت و تماس") to Icons.Default.Person,
                                (if (isEnglish) "Vehicle Plates" else "پلاک خودرو و موتور") to Icons.Default.DirectionsCar,
                                (if (isEnglish) "Incident Location" else "موقعیت و توضیحات") to Icons.Default.LocationOn
                            ).forEach { (lbl, ic) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(ic, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(lbl, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEnglish) "Opened Sub-Menu" else "زیرمنوی بازشده",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isEnglish) "Sample Record #104" else "پرونده نمونه ۱۰۴ — علی رضایی",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isEnglish) "Mobile: 0912 345 6789 • Plate: 12 B 345 11" else "موبایل: ۰۹۱۲۳۴۵۶۷۸۹ • پلاک: ۱۲ ب ۳۴۵ | ۱۱",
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
    }
}

@Composable
private fun EditorLayoutLivePreviewCard(
    settings: AppSettings,
    isEnglish: Boolean,
    density: Float
) {
    val sectionTitles = if (isEnglish) {
        listOf("Identity", "Plates", "GPS", "Notes")
    } else {
        listOf("هویت", "پلاک", "موقعیت", "توضیحات")
    }
    var activeIdx by remember { mutableIntStateOf(0) }
    var expandedIdx by remember { mutableStateOf(setOf(0)) }
    var miniDrawerOpen by remember { mutableStateOf(true) }

    BayganSurface(elevated = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((14 * density).dp)
                .testTag("editor_layout_preview_box"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isEnglish) "Live Form Layout Preview" else "پیش‌نمایش زنده فرم ثبت پرونده",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                    .padding(10.dp)
            ) {
                when (settings.editorLayoutMode) {
                    EditorLayoutMode.ACCORDION -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sectionTitles.take(3).forEachIndexed { idx, title ->
                                val isOpen = idx in expandedIdx
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                        .clickable {
                                            expandedIdx = if (isOpen) expandedIdx - idx else expandedIdx + idx
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Icon(
                                            if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    AnimatedVisibility(visible = isOpen) {
                                        Text(
                                            text = if (isEnglish) "Sample fields for $title..." else "فیلدهای بخش $title در اینجا باز می‌شوند",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    EditorLayoutMode.MENU_SELECTOR -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                sectionTitles.take(2).forEachIndexed { idx, t ->
                                    MiniSelectorTile(t, activeIdx == idx, Modifier.weight(1f)) { activeIdx = idx }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                sectionTitles.drop(2).forEachIndexed { offset, t ->
                                    val idx = offset + 2
                                    MiniSelectorTile(t, activeIdx == idx, Modifier.weight(1f)) { activeIdx = idx }
                                }
                            }
                            MiniPreviewFieldBox(sectionTitles[activeIdx], isEnglish)
                        }
                    }

                    EditorLayoutMode.DRAWER -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (miniDrawerOpen) {
                                Column(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    sectionTitles.forEachIndexed { idx, t ->
                                        Text(
                                            text = t,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (activeIdx == idx) FontWeight.Bold else FontWeight.Normal,
                                            color = if (activeIdx == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { activeIdx = idx }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { miniDrawerOpen = !miniDrawerOpen }
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(sectionTitles[activeIdx], style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                                MiniPreviewFieldBox(sectionTitles[activeIdx], isEnglish)
                            }
                        }
                    }

                    EditorLayoutMode.TREE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sectionTitles.take(3).forEachIndexed { idx, title ->
                                val isOpen = idx in expandedIdx
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                                        .clickable { expandedIdx = if (isOpen) expandedIdx - idx else expandedIdx + idx }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.SubdirectoryArrowLeft, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Icon(if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                                if (isOpen) {
                                    Row(modifier = Modifier.padding(start = 18.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(34.dp)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        MiniPreviewFieldBox(title, isEnglish, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    EditorLayoutMode.TABS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                sectionTitles.forEachIndexed { idx, t ->
                                    val sel = activeIdx == idx
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                            .clickable { activeIdx = idx }
                                            .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = t,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            MiniPreviewFieldBox(sectionTitles[activeIdx], isEnglish)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryStyleLivePreviewCard(
    settings: AppSettings,
    isEnglish: Boolean,
    density: Float
) {
    BayganSurface(elevated = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((14 * density).dp)
                .testTag("library_style_preview_box"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isEnglish) "Live Library Card Preview" else "پیش‌نمایش زنده کارت کتابخانه",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            val pad = (11 * density).dp
            when (settings.libraryCardStyle) {
                LibraryCardStyle.FULL_CARD -> {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(pad),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (isEnglish) "Ali Rezaei" else "علی رضایی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (isEnglish) "Car Plate" else "خودرویی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = if (isEnglish) "ID: 0499370899 • 09121234567" else "کد ملی: ۰۴۹۹۳۷۰۸۹۹ • موبایل: ۰۹۱۲۱۲۳۴۵۶۷",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MiniPlateBadge("۱۲ ب ۳۴۵ | ۱۱", isMoto = false)
                        }
                    }
                }

                LibraryCardStyle.COMPACT -> {
                    Column(verticalArrangement = Arrangement.spacedBy((5 * density).dp)) {
                        listOf("علی رضایی" to "۰۹۱۲۱۲۳۴۵۶۷", "مریم محمدی" to "۰۹۳۵۹۸۷۶۵۴۳").forEach { (name, tel) ->
                            BayganSurface {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = (7 * density).dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text(tel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                LibraryCardStyle.GRID -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("علی رضایی" to "۱۲ ب ۳۴۵ | ۱۱", "مریم محمدی" to "۱۲۳ / ۴۵۶۷۸").forEachIndexed { idx, (name, plate) ->
                            BayganSurface(modifier = Modifier.weight(1f)) {
                                Column(
                                    modifier = Modifier.padding((10 * density).dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    MiniPlateBadge(plate, isMoto = idx == 1)
                                }
                            }
                        }
                    }
                }

                LibraryCardStyle.EXCEL_TABLE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(if (isEnglish) "Name" else "نام", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (isEnglish) "Mobile" else "موبایل", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (isEnglish) "Plate" else "پلاک", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text("علی رضایی", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                            Text("۰۹۱۲۱۲۳۴۵۶۷", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                            Text("۱۲ ب ۳۴۵ | ۱۱", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        }
                    }
                }

                LibraryCardStyle.PLATE_BADGE -> {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(pad),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                if (isEnglish) "Ali Rezaei" else "علی رضایی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniPlateBadge("۱۲ ب ۳۴۵ | ۱۱", isMoto = false)
                                MiniPlateBadge("۱۲۳ / ۴۵۶۷۸", isMoto = true)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSelectorTile(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniPreviewFieldBox(
    sectionName: String,
    isEnglish: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = if (isEnglish) "Active section: $sectionName" else "بخش فعال: $sectionName",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun glassSwatchBrush(style: GlassStyle, accent: Color): Brush {
    return when (style) {
        GlassStyle.LIQUID_GLASS -> Brush.linearGradient(listOf(Color.White, accent.copy(alpha = 0.65f), Color(0xFF0EA5E9)))
        GlassStyle.STEAMED_GLASS -> Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1)))
        GlassStyle.BLUR -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), accent.copy(alpha = 0.3f)))
        GlassStyle.ACRYLIC -> Brush.linearGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF64748B)))
        GlassStyle.MICA -> Brush.verticalGradient(listOf(accent.copy(alpha = 0.25f), Color(0xFFE2E8F0)))
        GlassStyle.MICA_ALT -> Brush.linearGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF334155)))
        GlassStyle.IOS_CUPERTINO -> Brush.verticalGradient(listOf(Color(0xFF007AFF), Color(0xFF34C759)))
        GlassStyle.GOOGLE_SYSTEM -> Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.7f)))
    }
}

@Composable
private fun SectionGroupTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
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
    density: Float,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = (11 * density).dp)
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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

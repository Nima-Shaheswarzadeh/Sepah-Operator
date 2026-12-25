package com.example.ui.screens

import android.graphics.BitmapFactory
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.ColorEngine
import com.example.engine.HapticEngine
import com.example.engine.MotionEngine
import com.example.engine.ShaderBackdropPreset
import com.example.engine.ThemePresets
import com.example.engine.UltimateProfile
import com.example.ui.components.BayganStatusBadge
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalDeviceCapabilities
import com.example.ui.theme.LocalUltimateProfile
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class StudioTab(
    val titleFa: String,
    val titleEn: String,
    val icon: ImageVector
)

private val studioTabs = listOf(
    StudioTab("استایل‌ها (۳۸)", "Presets (38)", Icons.Default.Style),
    StudioTab("رنگ‌ها", "Colors", Icons.Default.Palette),
    StudioTab("شیشه مایع", "Liquid Glass", Icons.Default.BlurOn),
    StudioTab("شیدرها (۲۶)", "Shaders (26)", Icons.Default.Wallpaper),
    StudioTab("انیمیشن (۳۳)", "Motion (33)", Icons.Default.Animation),
    StudioTab("فونت و متن", "Typography", Icons.Default.TextFields),
    StudioTab("چیدمان", "Layout", Icons.Default.DashboardCustomize),
    StudioTab("کامپوننت‌ها", "Components", Icons.Default.AutoAwesome),
    StudioTab("عملکرد و دسترس‌پذیری", "Perf & A11y", Icons.Default.Speed),
    StudioTab("پروفایل‌ها", "Presets & JSON", Icons.Default.Bookmarks)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignStudioScreen(
    viewModel: BayganViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val isEnglish = strings.isEnglish
    val profile = LocalUltimateProfile.current
    val capabilities = LocalDeviceCapabilities.current

    val savedPresets by viewModel.savedPresets.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var previousProfile by remember { mutableStateOf(profile) }

    val applyChange: (UltimateProfile) -> Unit = { next ->
        if (next.activeStylePreset != profile.activeStylePreset) {
            previousProfile = profile
        }
        viewModel.applyUltimateProfile(next)
    }

    // Zero-permission Photo Picker for local background image
    val pickBackgroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copiedPath = runCatching { viewModel.personalizationStore.copyLocalBackgroundImage(uri) }.getOrNull()
                if (copiedPath != null) {
                    applyChange(
                        profile.copy(
                            shader = profile.shader.copy(
                                backdropPreset = ShaderBackdropPreset.LOCAL_IMAGE,
                                localImageUri = copiedPath
                            )
                        )
                    )
                }
            }
        }
    }

    // Zero-permission Photo Picker for smart dominant palette extraction
    val pickPaletteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val palette = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val bmp = BitmapFactory.decodeStream(stream)
                            if (bmp != null) ColorEngine.extractPaletteFromBitmap(bmp) else null
                        }
                    }.getOrNull()
                }
                if (palette != null && palette.size >= 3) {
                    applyChange(
                        profile.copy(
                            colors = profile.colors.copy(
                                useCustomColors = true,
                                primaryHex = palette[0],
                                secondaryHex = palette[1],
                                accentHex = palette[2],
                                gradientStops = palette
                            ),
                            shader = profile.shader.copy(
                                useCustomColors = true,
                                primaryShaderHex = palette[0],
                                secondaryShaderHex = palette[1],
                                tertiaryShaderHex = palette[2]
                            )
                        )
                    )
                }
            }
        }
    }

    // Import custom font (.ttf/.otf) via SAF OpenDocument
    val importFontLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }
                runCatching { viewModel.personalizationStore.copyCustomFont(uri, name) }
                    .onSuccess { (label, path) ->
                        applyChange(
                            profile.copy(
                                typography = profile.typography.copy(
                                    customFontName = label,
                                    customFontPath = path
                                )
                            )
                        )
                    }
            }
        }
    }

    // Export JSON preset
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportThemeJsonToUri(uri)
    }

    // Import JSON preset
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importThemeJsonFromUri(uri)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Text(
                        text = if (isEnglish) "Design Studio" else "استودیوی طراحی",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("studio_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        enabled = canUndo,
                        onClick = {
                            HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAP)
                            viewModel.undoTheme()
                        },
                        modifier = Modifier.testTag("studio_undo_button")
                    ) { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo") }
                    IconButton(
                        enabled = canRedo,
                        onClick = {
                            HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAP)
                            viewModel.redoTheme()
                        },
                        modifier = Modifier.testTag("studio_redo_button")
                    ) { Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo") }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize().widthIn(max = 880.dp)
            ) {
                // Live mini preview bar reflecting the active engine instantly
                BayganSurface(
                    elevated = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (isEnglish) profile.activeStylePreset.titleEn else profile.activeStylePreset.titleFa,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile.material.kind.name.replace('_', ' ')} • ${if (isEnglish) profile.shader.backdropPreset.titleEn else profile.shader.backdropPreset.titleFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BayganStatusBadge(
                                text = if (capabilities.supportsAgslShaders) "AGSL" else "Canvas",
                                color = MaterialTheme.colorScheme.primary
                            )
                            BayganStatusBadge(
                                text = if (isEnglish) profile.animation.primaryPreset.titleEn else profile.animation.primaryPreset.titleFa.substringBefore(" ("),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Category tabs
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(studioTabs) { idx, tab ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = {
                                HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAB_SWITCH)
                                selectedTab = idx
                            },
                            leadingIcon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (isEnglish) tab.titleEn else tab.titleFa, maxLines = 1) },
                            modifier = Modifier.testTag("studio_tab_$idx")
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                MotionEngine.contentTransform(
                                    cfg = profile.animation,
                                    isRtl = !isEnglish,
                                    reducedMotion = profile.accessibility.reducedMotion
                                )
                            },
                            label = "studio_tab_content"
                        ) { tab ->
                            when (tab) {
                                0 -> PresetsGalleryPanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onSelectPreset = { preset ->
                                        HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.SUCCESS)
                                        applyChange(ThemePresets.applyPreset(profile, preset))
                                    }
                                )
                                1 -> ColorsEnginePanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange,
                                    onPickImageForPalette = {
                                        pickPaletteLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                )
                                2 -> LiquidGlassAndMaterialPanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    supportsAgsl = capabilities.supportsAgslShaders,
                                    onUpdate = applyChange
                                )
                                3 -> ShaderBackdropPanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    supportsAgsl = capabilities.supportsAgslShaders,
                                    onUpdate = applyChange,
                                    onPickLocalBackground = {
                                        pickBackgroundLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                )
                                4 -> MotionPhysicsPanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange
                                )
                                5 -> TypographyEnginePanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange,
                                    onImportCustomFont = { importFontLauncher.launch(arrayOf("font/*", "application/x-font-ttf", "application/octet-stream")) }
                                )
                                6 -> LayoutEnginePanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange
                                )
                                7 -> ComponentsIconsHapticsPanel(
                                    profile = profile,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange
                                )
                                8 -> AccessibilityPerfTelemetryPanel(
                                    profile = profile,
                                    capabilities = capabilities,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange
                                )
                                else -> PresetsManagerAndAssistantPanel(
                                    profile = profile,
                                    previousProfile = previousProfile,
                                    savedPresets = savedPresets,
                                    capabilities = capabilities,
                                    isEnglish = isEnglish,
                                    onUpdate = applyChange,
                                    onSavePreset = { name, cat -> viewModel.saveThemePreset(name, cat) },
                                    onApplySavedPreset = { saved -> applyChange(saved.profile) },
                                    onToggleFavorite = { id -> viewModel.toggleFavoritePreset(id) },
                                    onDeletePreset = { id -> viewModel.deleteSavedPreset(id) },
                                    onExportJson = { exportJsonLauncher.launch("baygan_theme_${profile.activeStylePreset.name.lowercase()}.json") },
                                    onImportJson = { importJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
                                    onShareJson = {
                                        scope.launch {
                                            runCatching {
                                                val intent = viewModel.createShareThemeIntent()
                                                context.startActivity(android.content.Intent.createChooser(intent, if (isEnglish) "Share Theme Preset" else "اشتراک‌گذاری تم بایگان"))
                                            }
                                        }
                                    },
                                    onResetDefault = {
                                        previousProfile = profile
                                        viewModel.applyUltimateProfile(UltimateProfile())
                                    }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(28.dp)) }
                }
            }
        }
    }
}

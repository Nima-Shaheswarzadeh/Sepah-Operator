package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AppSettings
import com.example.data.local.GlassStyle
import com.example.data.local.SettingsRepository
import com.example.design.tokens.DesignFamilies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

private val Context.ultimateProfileStore: DataStore<Preferences> by preferencesDataStore(
    name = "baygan_ultimate_engine"
)

private const val TAG = "PersonalizationStore"
private const val MAX_HISTORY = 25

/**
 * Versioned persistence layer for UltimateProfile (DataStore JSON), unlimited saved presets
 * (filesDir/baygan_presets.json), Undo/Redo stack, custom font copying, and JSON export/import/share.
 */
class PersonalizationStore(private val context: Context) {

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val profileKey = stringPreferencesKey("ultimate_profile_json")
    private val presetsFile: File by lazy { File(context.filesDir, "baygan_presets.json") }
    private val fontsDir: File by lazy { File(context.filesDir, "custom_fonts").apply { mkdirs() } }
    private val backgroundsDir: File by lazy { File(context.filesDir, "custom_backgrounds").apply { mkdirs() } }

    private val _savedPresets = MutableStateFlow<List<SavedThemePreset>>(emptyList())
    val savedPresets: StateFlow<List<SavedThemePreset>> = _savedPresets.asStateFlow()

    private val undoStack = ArrayDeque<UltimateProfile>()
    private val redoStack = ArrayDeque<UltimateProfile>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    val profileFlow: Flow<UltimateProfile> = context.ultimateProfileStore.data.map { prefs ->
        val raw = prefs[profileKey]
        if (raw.isNullOrBlank()) {
            migrateFromLegacySettings(null)
        } else {
            runCatching {
                val decoded = json.decodeFromString<UltimateProfile>(raw)
                migrateSchemaIfNeeded(decoded)
            }.getOrElse {
                Log.w(TAG, "Failed to decode UltimateProfile, falling back to default", it)
                UltimateProfile()
            }
        }
    }

    suspend fun loadSavedPresets() = withContext(Dispatchers.IO) {
        if (!presetsFile.exists()) {
            _savedPresets.value = emptyList()
            return@withContext
        }
        val decoded = runCatching {
            json.decodeFromString<List<SavedThemePreset>>(presetsFile.readText(Charsets.UTF_8))
        }.getOrElse {
            Log.w(TAG, "Could not parse saved presets", it)
            emptyList()
        }
        _savedPresets.value = decoded.sortedByDescending { it.isFavorite }.sortedByDescending { it.updatedAt }
    }

    suspend fun saveProfile(
        previous: UltimateProfile?,
        next: UltimateProfile,
        recordUndo: Boolean = true
    ) {
        if (recordUndo && previous != null && previous != next) {
            if (undoStack.size >= MAX_HISTORY) undoStack.removeFirst()
            undoStack.addLast(previous)
            redoStack.clear()
            emitHistoryFlags()
        }
        context.ultimateProfileStore.edit { prefs ->
            prefs[profileKey] = json.encodeToString(next)
        }
    }

    suspend fun undo(current: UltimateProfile): UltimateProfile? {
        if (undoStack.isEmpty()) return null
        val restored = undoStack.removeLast()
        redoStack.addLast(current)
        emitHistoryFlags()
        context.ultimateProfileStore.edit { prefs ->
            prefs[profileKey] = json.encodeToString(restored)
        }
        return restored
    }

    suspend fun redo(current: UltimateProfile): UltimateProfile? {
        if (redoStack.isEmpty()) return null
        val restored = redoStack.removeLast()
        undoStack.addLast(current)
        emitHistoryFlags()
        context.ultimateProfileStore.edit { prefs ->
            prefs[profileKey] = json.encodeToString(restored)
        }
        return restored
    }

    private fun emitHistoryFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    suspend fun seedIfMissing(legacy: AppSettings) {
        var needsWrite = false
        context.ultimateProfileStore.edit { prefs ->
            if (prefs[profileKey].isNullOrBlank()) {
                val migrated = migrateFromLegacySettings(legacy)
                prefs[profileKey] = json.encodeToString(migrated)
                needsWrite = true
            }
        }
        if (needsWrite) {
            Log.i(TAG, "Migrated legacy AppSettings to UltimateProfile v1")
        }
    }

    fun migrateFromLegacySettings(legacy: AppSettings?): UltimateProfile {
        if (legacy == null) return UltimateProfile()
        val preset = legacy.glassStyle.toPreset()
        val base = ThemePresets.applyPreset(UltimateProfile(), preset, preserveThemeMode = false)
        return base.copy(
            themeMode = legacy.themeMode,
            colors = base.colors.copy(
                useDynamicWallpaperColors = legacy.useDynamicColor,
                primaryHex = legacy.accentPreset.toPrimaryHex(),
                secondaryHex = legacy.accentPreset.secondaryHex
            ),
            liquidGlass = base.liquidGlass.copy(
                blurIntensity = legacy.blurIntensity,
                opacity = legacy.glassOpacity
            ),
            animation = base.animation.copy(
                primaryPreset = legacy.animationStyle.toMotionPreset(),
                pageEnter = legacy.animationStyle.toMotionPreset(),
                speedMultiplier = legacy.animationSpeed.toSpeedMultiplier()
            ),
            typography = base.typography.copy(
                fontOption = legacy.fontOption
            ),
            layout = base.layout.copy(
                density = legacy.uiDensity,
                cornerRadiusDp = legacy.cornerRadiusDp,
                editorLayoutMode = legacy.editorLayoutMode,
                libraryCardStyle = legacy.libraryCardStyle
            ),
            shader = base.shader.copy(
                backdropPreset = legacy.backgroundStyle.toShaderPreset()
            ),
            icons = base.icons.copy(
                visualStyle = legacy.iconStyle
            )
        )
    }

    private fun migrateSchemaIfNeeded(profile: UltimateProfile): UltimateProfile {
        if (profile.schemaVersion >= 2) return profile
        val migratedFamily = DesignFamilies.migrateFromPreset(profile.activeStylePreset)
        return profile.copy(
            schemaVersion = 2,
            designFamily = migratedFamily
        )
    }

    /**
     * Keep legacy SettingsRepository mirrored so existing sub-screens stay 100% consistent.
     */
    suspend fun mirrorToLegacyRepository(profile: UltimateProfile, repo: SettingsRepository) {
        repo.updateThemeMode(profile.themeMode)
        repo.updateDynamicColor(profile.colors.useDynamicWallpaperColors)
        repo.updateFontOption(profile.typography.fontOption)
        repo.updateUiDensity(profile.layout.density)
        repo.updateCornerRadius(profile.layout.cornerRadiusDp)
        repo.updateBlurIntensity(profile.liquidGlass.blurIntensity)
        repo.updateGlassOpacity(profile.liquidGlass.opacity)
        repo.updateIconStyle(profile.icons.visualStyle)
        repo.updateEditorLayoutMode(profile.layout.editorLayoutMode)
        repo.updateLibraryCardStyle(profile.layout.libraryCardStyle)
        repo.updateAnimationStyle(profile.animation.primaryPreset.toLegacyAnimationStyle())
        val mappedGlass = when (profile.material.kind) {
            SurfaceMaterialKind.LIQUID_GLASS,
            SurfaceMaterialKind.CRYSTAL,
            SurfaceMaterialKind.GLASS_HQ_PRISM,
            SurfaceMaterialKind.LIQUID_GL_LENS,
            SurfaceMaterialKind.VITRO_SHADER,
            SurfaceMaterialKind.ANDROID_LIQUID_OPTICS -> GlassStyle.LIQUID_GLASS
            SurfaceMaterialKind.FROSTED, SurfaceMaterialKind.GLASSMORPHISM -> GlassStyle.STEAMED_GLASS
            SurfaceMaterialKind.ACRYLIC -> GlassStyle.ACRYLIC
            SurfaceMaterialKind.MICA -> GlassStyle.MICA
            else -> GlassStyle.GOOGLE_SYSTEM
        }
        repo.updateGlassStyle(mappedGlass)
    }

    // --- Preset Manager (Unlimited local JSON presets) ---

    suspend fun savePreset(
        name: String,
        category: String,
        profile: UltimateProfile
    ): SavedThemePreset = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val preset = SavedThemePreset(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "تم سفارشی" },
            category = category.trim().ifBlank { "سفارشی" },
            createdAt = now,
            updatedAt = now,
            profile = profile
        )
        val updated = (_savedPresets.value + preset)
            .sortedWith(compareByDescending<SavedThemePreset> { it.isFavorite }.thenByDescending { it.updatedAt })
        persistPresets(updated)
        preset
    }

    suspend fun toggleFavorite(id: String) = withContext(Dispatchers.IO) {
        val updated = _savedPresets.value.map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite, updatedAt = System.currentTimeMillis()) else it
        }.sortedWith(compareByDescending<SavedThemePreset> { it.isFavorite }.thenByDescending { it.updatedAt })
        persistPresets(updated)
    }

    suspend fun renamePreset(id: String, newName: String) = withContext(Dispatchers.IO) {
        val clean = newName.trim()
        if (clean.isBlank()) return@withContext
        val updated = _savedPresets.value.map {
            if (it.id == id) it.copy(name = clean, updatedAt = System.currentTimeMillis()) else it
        }
        persistPresets(updated)
    }

    suspend fun deletePreset(id: String) = withContext(Dispatchers.IO) {
        persistPresets(_savedPresets.value.filterNot { it.id == id })
    }

    private fun persistPresets(list: List<SavedThemePreset>) {
        presetsFile.writeText(json.encodeToString(list), Charsets.UTF_8)
        _savedPresets.value = list
    }

    // --- JSON Export / Import / Share ---

    fun encodeProfileJson(profile: UltimateProfile): String = json.encodeToString(profile)

    fun decodeProfileJson(raw: String): UltimateProfile {
        val parsed = json.decodeFromString<UltimateProfile>(raw)
        return migrateSchemaIfNeeded(parsed)
    }

    suspend fun exportProfileToUri(uri: Uri, profile: UltimateProfile) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(encodeProfileJson(profile).toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open output stream")
    }

    suspend fun importProfileFromUri(uri: Uri): UltimateProfile = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
            it.readText()
        } ?: error("Cannot read selected JSON file")
        decodeProfileJson(text)
    }

    suspend fun createShareThemeIntent(profile: UltimateProfile, fileLabel: String = "baygan_theme"): Intent =
        withContext(Dispatchers.IO) {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = fileLabel.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "baygan_theme" }
            val outFile = File(exportDir, "${safeName}.json")
            outFile.writeText(encodeProfileJson(profile), Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Baygan Theme Preset")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

    // --- Local zero-permission copied assets (Fonts & Backgrounds) ---

    suspend fun copyCustomFont(uri: Uri, displayName: String?): Pair<String, String> = withContext(Dispatchers.IO) {
        val safeName = (displayName ?: "custom_font.ttf")
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .let { if (it.endsWith(".ttf", true) || it.endsWith(".otf", true)) it else "$it.ttf" }
        val target = File(fontsDir, safeName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Cannot open font file")
        val label = safeName.substringBeforeLast('.').replace('_', ' ')
        label to target.absolutePath
    }

    suspend fun copyLocalBackgroundImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val target = File(backgroundsDir, "user_backdrop_${System.currentTimeMillis()}.jpg")
        // Clean older background copies to conserve storage
        backgroundsDir.listFiles()?.forEach { old ->
            if (old.absolutePath != target.absolutePath) old.delete()
        }
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Cannot open image")
        target.absolutePath
    }
}

package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.export.ExcelExporter
import com.example.data.export.ExportFormat
import com.example.data.export.SpecCardRenderer
import com.example.data.local.AppDatabase
import com.example.data.local.AppLanguage
import com.example.data.local.AppSettings
import com.example.data.local.LockMode
import com.example.data.local.RecordEntity
import com.example.data.local.SettingsRepository
import com.example.data.location.LocationFetchResult
import com.example.data.location.LocationHelper
import com.example.data.repository.RecordRepository
import com.example.data.sync.LocalWifiNsdSyncManager
import com.example.data.sync.NearbySyncManager
import com.example.data.sync.P2pSyncUiState
import com.example.data.sync.SyncBundleExporter
import com.example.data.sync.SyncTransportMode
import com.example.engine.PersonalizationStore
import com.example.engine.SavedThemePreset
import com.example.engine.UltimateProfile
import com.example.security.SecurityHelper
import com.example.util.toEnglishDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "BayganViewModel"

class BayganViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val repository = RecordRepository(database.recordDao())
    val settingsRepository = SettingsRepository(application)
    val personalizationStore = PersonalizationStore(application)
    private val locationHelper = LocationHelper(application)
    private val excelExporter = ExcelExporter(application)
    private val specCardRenderer = SpecCardRenderer(application)
    private val syncBundleExporter = SyncBundleExporter(application, repository)
    private val nearbySyncManager = NearbySyncManager(application, repository, viewModelScope)
    private val localWifiNsdManager = LocalWifiNsdSyncManager(application, repository, viewModelScope)

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val ultimateProfile: StateFlow<UltimateProfile> = personalizationStore.profileFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UltimateProfile())

    val savedPresets: StateFlow<List<SavedThemePreset>> = personalizationStore.savedPresets
    val canUndo: StateFlow<Boolean> = personalizationStore.canUndo
    val canRedo: StateFlow<Boolean> = personalizationStore.canRedo

    val allRecords: StateFlow<List<RecordEntity>> = repository.allActiveRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _selectedOperator = MutableStateFlow<String?>(null)
    val selectedOperator: StateFlow<String?> = _selectedOperator.asStateFlow()

    private val _syncTransport = MutableStateFlow(SyncTransportMode.NEARBY_P2P)
    @Suppress("OPT_IN_USAGE")
    val p2pSyncState: StateFlow<P2pSyncUiState> = _syncTransport
        .flatMapLatest { mode ->
            when (mode) {
                SyncTransportMode.NEARBY_P2P -> nearbySyncManager.state
                SyncTransportMode.LOCAL_WIFI_NSD -> localWifiNsdManager.state
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), P2pSyncUiState())

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val initialSettings = settingsRepository.settingsFlow.first()
            _isUnlocked.value = initialSettings.lockMode == LockMode.NONE
            personalizationStore.seedIfMissing(initialSettings)
            personalizationStore.loadSavedPresets()
        }
    }

    private fun isEnglish(): Boolean = settings.value.language == AppLanguage.ENGLISH_LTR

    val filteredRecords: StateFlow<List<RecordEntity>> = combine(
        allRecords,
        _searchQuery,
        _selectedCategory,
        _selectedOperator
    ) { records, query, cat, op ->
        val normalizedQuery = toEnglishDigits(query.trim()).lowercase()
        records.filter { rec ->
            val catOk = cat == null || rec.autoCategory == cat
            val opOk = op == null || rec.operatorName == op
            val queryOk = if (normalizedQuery.isBlank()) {
                true
            } else {
                val blob = toEnglishDigits(rec.searchableBlob()).lowercase()
                normalizedQuery.split(" ").filter { it.isNotBlank() }.all { token ->
                    blob.contains(token)
                }
            }
            catOk && opOk && queryOk
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun verifyPin(pin: String): Boolean {
        return SecurityHelper.verifyPin(pin, settings.value.pinHash)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategory.value = category
    }

    fun setOperatorFilter(operator: String?) {
        _selectedOperator.value = operator
    }

    fun saveRecord(record: RecordEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val currentSettings = settings.value
            val prepared = if (record.id == 0L) {
                record.copy(operatorName = currentSettings.operatorName)
            } else {
                record
            }
            val savedId = repository.saveRecord(prepared, autoCategorize = true)
            _statusMessage.value = if (isEnglish()) {
                "Record saved on device"
            } else {
                "پرونده با موفقیت روی گوشی ذخیره شد"
            }
            onSaved(savedId)
        }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
            _statusMessage.value = if (isEnglish()) "Record deleted" else "پرونده حذف شد"
        }
    }

    suspend fun captureCurrentLocation(): LocationFetchResult = locationHelper.fetchLocation()

    // Export & Share
    fun exportToUri(uri: Uri, records: List<RecordEntity>, format: ExportFormat) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                excelExporter.exportToUri(uri, records, format, isEnglish())
                _statusMessage.value = if (isEnglish()) {
                    "${format.extension.uppercase()} file saved"
                } else {
                    "فایل ${format.extension.uppercase()} با موفقیت ذخیره شد"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Export failed", e)
                _statusMessage.value = if (isEnglish()) {
                    "Export failed: ${e.localizedMessage}"
                } else {
                    "خطا در ذخیره فایل: ${e.localizedMessage}"
                }
            }
        }
    }

    suspend fun createShareExportIntent(records: List<RecordEntity>, format: ExportFormat): Intent =
        withContext(Dispatchers.IO) {
            excelExporter.createShareIntent(records, format, isEnglish())
        }

    suspend fun createShareSpecCardIntent(record: RecordEntity): Intent =
        withContext(Dispatchers.IO) {
            specCardRenderer.createShareCardIntent(record)
        }

    // P2P Sync Controls
    fun selectSyncTransport(mode: SyncTransportMode) {
        stopAllSync()
        _syncTransport.value = mode
    }

    fun startSyncHosting() {
        val op = settings.value.operatorName
        when (_syncTransport.value) {
            SyncTransportMode.NEARBY_P2P -> nearbySyncManager.startHosting(op)
            SyncTransportMode.LOCAL_WIFI_NSD -> localWifiNsdManager.startHosting(op)
        }
    }

    fun startSyncDiscovery() {
        val op = settings.value.operatorName
        when (_syncTransport.value) {
            SyncTransportMode.NEARBY_P2P -> nearbySyncManager.startDiscovery(op)
            SyncTransportMode.LOCAL_WIFI_NSD -> localWifiNsdManager.startDiscovery(op)
        }
    }

    fun connectToSyncPeer(peerId: String) {
        when (_syncTransport.value) {
            SyncTransportMode.NEARBY_P2P -> nearbySyncManager.connectToPeer(peerId)
            SyncTransportMode.LOCAL_WIFI_NSD -> localWifiNsdManager.syncWithPeer(peerId)
        }
    }

    fun acceptPendingSyncPeer() = nearbySyncManager.acceptPendingConnection()
    fun rejectPendingSyncPeer() = nearbySyncManager.rejectPendingConnection()

    fun stopAllSync() {
        nearbySyncManager.stopAll()
        localWifiNsdManager.stopAll()
    }

    fun exportSyncBundleToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                syncBundleExporter.writeBundleToUri(uri, settings.value.operatorName)
                _statusMessage.value = if (isEnglish()) {
                    "Sync bundle saved"
                } else {
                    "بسته همگام‌سازی بایگان ذخیره شد"
                }
            } catch (e: Exception) {
                _statusMessage.value = if (isEnglish()) {
                    "Failed to save bundle: ${e.localizedMessage}"
                } else {
                    "خطا در ذخیره بسته همگام‌سازی: ${e.localizedMessage}"
                }
            }
        }
    }

    suspend fun createShareBundleIntent(): Intent = withContext(Dispatchers.IO) {
        syncBundleExporter.createShareIntent(settings.value.operatorName)
    }

    fun importSyncBundleFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (sender, stats) = syncBundleExporter.importBundleFromUri(uri)
                _statusMessage.value = if (isEnglish()) {
                    "Synced from $sender: ${stats.inserted} new, ${stats.updated} updated"
                } else {
                    "همگام‌سازی از $sender: ${stats.inserted} جدید، ${stats.updated} به‌روز"
                }
            } catch (e: Exception) {
                _statusMessage.value = if (isEnglish()) {
                    "Failed to read sync file: ${e.localizedMessage}"
                } else {
                    "خطا در خواندن فایل همگام‌سازی: ${e.localizedMessage}"
                }
            }
        }
    }

    // Ultimate Personalization Engine actions
    fun applyUltimateProfile(next: UltimateProfile, recordUndo: Boolean = true) {
        val prev = ultimateProfile.value
        viewModelScope.launch {
            personalizationStore.saveProfile(prev, next, recordUndo = recordUndo)
            personalizationStore.mirrorToLegacyRepository(next, settingsRepository)
        }
    }

    fun undoTheme() {
        val current = ultimateProfile.value
        viewModelScope.launch {
            val restored = personalizationStore.undo(current)
            if (restored != null) {
                personalizationStore.mirrorToLegacyRepository(restored, settingsRepository)
            }
        }
    }

    fun redoTheme() {
        val current = ultimateProfile.value
        viewModelScope.launch {
            val restored = personalizationStore.redo(current)
            if (restored != null) {
                personalizationStore.mirrorToLegacyRepository(restored, settingsRepository)
            }
        }
    }

    fun saveThemePreset(name: String, category: String) {
        viewModelScope.launch {
            personalizationStore.savePreset(name, category, ultimateProfile.value)
            _statusMessage.value = if (isEnglish()) "Theme preset saved" else "پروفایل طراحی ذخیره شد"
        }
    }

    fun toggleFavoritePreset(id: String) {
        viewModelScope.launch { personalizationStore.toggleFavorite(id) }
    }

    fun deleteSavedPreset(id: String) {
        viewModelScope.launch { personalizationStore.deletePreset(id) }
    }

    fun exportThemeJsonToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching { personalizationStore.exportProfileToUri(uri, ultimateProfile.value) }
                .onSuccess {
                    _statusMessage.value = if (isEnglish()) "Theme JSON exported" else "فایل JSON تم ذخیره شد"
                }
                .onFailure {
                    _statusMessage.value = if (isEnglish()) "Export failed: ${it.localizedMessage}" else "خطا در خروجی تم"
                }
        }
    }

    fun importThemeJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching { personalizationStore.importProfileFromUri(uri) }
                .onSuccess { imported ->
                    applyUltimateProfile(imported)
                    _statusMessage.value = if (isEnglish()) "Theme JSON applied" else "تم جدید اعمال شد"
                }
                .onFailure {
                    _statusMessage.value = if (isEnglish()) "Invalid JSON preset" else "فایل JSON نامعتبر است"
                }
        }
    }

    suspend fun createShareThemeIntent(): Intent =
        personalizationStore.createShareThemeIntent(ultimateProfile.value, ultimateProfile.value.activeStylePreset.name.lowercase())

    override fun onCleared() {
        super.onCleared()
        stopAllSync()
    }
}

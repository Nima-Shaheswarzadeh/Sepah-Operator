package com.example.data.sync

import com.example.data.local.RecordEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SyncRecordDto(
    val syncUuid: String,
    val operatorName: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val birthDateJalali: String? = null,
    val nationalCode: String? = null,
    val mobileNumber: String? = null,
    val carPlatePart1: String? = null,
    val carPlateLetter: String? = null,
    val carPlatePart2: String? = null,
    val carPlateCityCode: String? = null,
    val motoPlateTop: String? = null,
    val motoPlateBottom: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracy: Float? = null,
    val locationLabel: String? = null,
    val incidentTimestamp: Long? = null,
    val notes: String? = null,
    val autoCategory: String = "عمومی",
    val tags: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val isDeleted: Boolean = false
) {
    fun toEntity(): RecordEntity = RecordEntity(
        id = 0L,
        syncUuid = syncUuid,
        operatorName = operatorName,
        firstName = firstName,
        lastName = lastName,
        birthDateJalali = birthDateJalali,
        nationalCode = nationalCode,
        mobileNumber = mobileNumber,
        carPlatePart1 = carPlatePart1,
        carPlateLetter = carPlateLetter,
        carPlatePart2 = carPlatePart2,
        carPlateCityCode = carPlateCityCode,
        motoPlateTop = motoPlateTop,
        motoPlateBottom = motoPlateBottom,
        latitude = latitude,
        longitude = longitude,
        locationAccuracy = locationAccuracy,
        locationLabel = locationLabel,
        incidentTimestamp = incidentTimestamp,
        notes = notes,
        autoCategory = autoCategory,
        tags = tags,
        coverImageUri = null,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun RecordEntity.toSyncDto(): SyncRecordDto = SyncRecordDto(
    syncUuid = syncUuid,
    operatorName = operatorName,
    firstName = firstName,
    lastName = lastName,
    birthDateJalali = birthDateJalali,
    nationalCode = nationalCode,
    mobileNumber = mobileNumber,
    carPlatePart1 = carPlatePart1,
    carPlateLetter = carPlateLetter,
    carPlatePart2 = carPlatePart2,
    carPlateCityCode = carPlateCityCode,
    motoPlateTop = motoPlateTop,
    motoPlateBottom = motoPlateBottom,
    latitude = latitude,
    longitude = longitude,
    locationAccuracy = locationAccuracy,
    locationLabel = locationLabel,
    incidentTimestamp = incidentTimestamp,
    notes = notes,
    autoCategory = autoCategory,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isDeleted = isDeleted
)

@Serializable
data class SyncManifestItem(
    val syncUuid: String,
    val updatedAt: Long
)

@Serializable
enum class SyncPacketType {
    MANIFEST,
    REQUEST_RECORDS,
    RECORDS_BATCH,
    ACK_DONE
}

@Serializable
data class SyncPacket(
    val type: SyncPacketType,
    val senderName: String,
    val manifest: List<SyncManifestItem> = emptyList(),
    val requestedUuids: List<String> = emptyList(),
    val records: List<SyncRecordDto> = emptyList(),
    val mergedCount: Int = 0
)

@Serializable
data class SyncBundleFile(
    val exportedBy: String,
    val exportedAt: Long,
    val records: List<SyncRecordDto>
)

object SyncJson {
    val codec = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodePacket(packet: SyncPacket): ByteArray =
        codec.encodeToString(packet).toByteArray(Charsets.UTF_8)

    fun decodePacket(bytes: ByteArray): SyncPacket =
        codec.decodeFromString(bytes.toString(Charsets.UTF_8))

    fun encodeBundle(bundle: SyncBundleFile): String =
        codec.encodeToString(bundle)

    fun decodeBundle(text: String): SyncBundleFile =
        codec.decodeFromString(text)
}

enum class SyncTransportMode(val titleFa: String, val subtitleFa: String) {
    NEARBY_P2P("بلوتوث و وای‌فای دایرکت (بدون اینترنت)", "کشف خودکار دستگاه‌های نزدیک بدون نیاز به مودم"),
    LOCAL_WIFI_NSD("شبکه وای‌فای / هات‌اسپات مشترک", "همگام‌سازی پرسرعت در یک هات‌اسپات یا وای‌فای محلی")
}

enum class SyncRoleState {
    IDLE,
    HOSTING,
    DISCOVERING
}

data class DiscoveredPeer(
    val id: String,
    val name: String,
    val transport: SyncTransportMode,
    val isConnecting: Boolean = false
)

data class PendingPeerVerification(
    val peerId: String,
    val peerName: String,
    val authCode: String
)

data class ConnectedPeerStatus(
    val peerId: String,
    val peerName: String,
    val sentCount: Int = 0,
    val receivedInserted: Int = 0,
    val receivedUpdated: Int = 0,
    val completed: Boolean = false
)

data class P2pSyncUiState(
    val transportMode: SyncTransportMode = SyncTransportMode.NEARBY_P2P,
    val roleState: SyncRoleState = SyncRoleState.IDLE,
    val discoveredPeers: List<DiscoveredPeer> = emptyList(),
    val pendingVerification: PendingPeerVerification? = null,
    val connectedPeers: List<ConnectedPeerStatus> = emptyList(),
    val logs: List<String> = emptyList(),
    val errorMessage: String? = null
)

package com.example.data.sync

import android.content.Context
import android.util.Log
import com.example.data.repository.RecordRepository
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "NearbySyncManager"
private const val SERVICE_ID = "com.aistudio.baygan.sync"

class NearbySyncManager(
    context: Context,
    private val repository: RecordRepository,
    private val scope: CoroutineScope
) {
    private val client: ConnectionsClient = Nearby.getConnectionsClient(context.applicationContext)

    private val _state = MutableStateFlow(P2pSyncUiState())
    val state: StateFlow<P2pSyncUiState> = _state.asStateFlow()

    private var currentOperatorName: String = "اپراتور من"

    private fun appendLog(message: String) {
        _state.update { current ->
            current.copy(logs = (listOf(message) + current.logs).take(30))
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            scope.launch(Dispatchers.IO) {
                try {
                    val packet = SyncJson.decodePacket(bytes)
                    handleIncomingPacket(endpointId, packet)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to handle incoming payload", e)
                    appendLog("خطا در پردازش بسته دریافتی: ${e.localizedMessage ?: "نامشخص"}")
                }
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            _state.update { current ->
                current.copy(
                    pendingVerification = PendingPeerVerification(
                        peerId = endpointId,
                        peerName = info.endpointName,
                        authCode = info.authenticationDigits
                    )
                )
            }
            appendLog("درخواست اتصال از ${info.endpointName} (کد تایید: ${info.authenticationDigits})")
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> {
                    val peerName = _state.value.pendingVerification?.peerName
                        ?: _state.value.discoveredPeers.firstOrNull { it.id == endpointId }?.name
                        ?: "همکار"
                    _state.update { current ->
                        val updatedPeers = current.connectedPeers.filterNot { it.peerId == endpointId } +
                            ConnectedPeerStatus(peerId = endpointId, peerName = peerName)
                        current.copy(
                            pendingVerification = null,
                            connectedPeers = updatedPeers,
                            discoveredPeers = current.discoveredPeers.map {
                                if (it.id == endpointId) it.copy(isConnecting = false) else it
                            }
                        )
                    }
                    appendLog("متصل شد به $peerName؛ شروع همگام‌سازی تفاضلی...")
                    sendManifest(endpointId)
                }
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> {
                    _state.update { it.copy(pendingVerification = null) }
                    appendLog("اتصال رد شد.")
                }
                else -> {
                    _state.update {
                        it.copy(
                            pendingVerification = null,
                            errorMessage = "اتصال برقرار نشد (کد ${result.status.statusCode})"
                        )
                    }
                    appendLog("اتصال ناموفق با کد ${result.status.statusCode}")
                }
            }
        }

        override fun onDisconnected(endpointId: String) {
            appendLog("ارتباط با دستگاه پایان یافت.")
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            _state.update { current ->
                val exists = current.discoveredPeers.any { it.id == endpointId }
                if (exists) current else current.copy(
                    discoveredPeers = current.discoveredPeers + DiscoveredPeer(
                        id = endpointId,
                        name = info.endpointName,
                        transport = SyncTransportMode.NEARBY_P2P
                    )
                )
            }
            appendLog("دستگاه همکار پیدا شد: ${info.endpointName}")
        }

        override fun onEndpointLost(endpointId: String) {
            _state.update { current ->
                current.copy(discoveredPeers = current.discoveredPeers.filterNot { it.id == endpointId })
            }
        }
    }

    fun startHosting(operatorName: String) {
        stopAll()
        currentOperatorName = operatorName
        val options = AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        client.startAdvertising(
            operatorName,
            SERVICE_ID,
            connectionLifecycleCallback,
            options
        ).addOnSuccessListener {
            _state.update {
                it.copy(
                    roleState = SyncRoleState.HOSTING,
                    errorMessage = null
                )
            }
            appendLog("میزبانی جلسه همگام‌سازی گروهی با نام «$operatorName» فعال شد.")
        }.addOnFailureListener { e ->
            Log.e(TAG, "startAdvertising failed", e)
            _state.update {
                it.copy(
                    roleState = SyncRoleState.IDLE,
                    errorMessage = "امکان فعال‌سازی میزبانی وجود ندارد: ${e.localizedMessage ?: "بررسی بلوتوث و وای‌فای"}"
                )
            }
        }
    }

    fun startDiscovery(operatorName: String) {
        stopAll()
        currentOperatorName = operatorName
        val options = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        client.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            options
        ).addOnSuccessListener {
            _state.update {
                it.copy(
                    roleState = SyncRoleState.DISCOVERING,
                    errorMessage = null
                )
            }
            appendLog("جستجوی اپراتورهای نزدیک آغاز شد...")
        }.addOnFailureListener { e ->
            Log.e(TAG, "startDiscovery failed", e)
            _state.update {
                it.copy(
                    roleState = SyncRoleState.IDLE,
                    errorMessage = "خطا در جستجوی دستگاه‌های اطراف: ${e.localizedMessage ?: "نامشخص"}"
                )
            }
        }
    }

    fun connectToPeer(peerId: String) {
        _state.update { current ->
            current.copy(
                discoveredPeers = current.discoveredPeers.map {
                    if (it.id == peerId) it.copy(isConnecting = true) else it
                }
            )
        }
        client.requestConnection(currentOperatorName, peerId, connectionLifecycleCallback)
            .addOnFailureListener { e ->
                Log.e(TAG, "requestConnection failed", e)
                _state.update { current ->
                    current.copy(
                        errorMessage = "خطا در درخواست اتصال: ${e.localizedMessage}",
                        discoveredPeers = current.discoveredPeers.map {
                            if (it.id == peerId) it.copy(isConnecting = false) else it
                        }
                    )
                }
            }
    }

    fun acceptPendingConnection() {
        val pending = _state.value.pendingVerification ?: return
        client.acceptConnection(pending.peerId, payloadCallback)
    }

    fun rejectPendingConnection() {
        val pending = _state.value.pendingVerification ?: return
        client.rejectConnection(pending.peerId)
        _state.update { it.copy(pendingVerification = null) }
    }

    private fun sendManifest(endpointId: String) {
        scope.launch(Dispatchers.IO) {
            val all = repository.getAllForSync()
            val manifest = all.map { SyncManifestItem(it.syncUuid, it.updatedAt) }
            val packet = SyncPacket(
                type = SyncPacketType.MANIFEST,
                senderName = currentOperatorName,
                manifest = manifest
            )
            client.sendPayload(endpointId, Payload.fromBytes(SyncJson.encodePacket(packet)))
            appendLog("فهرست ${manifest.size} پرونده برای مقایسه ارسال شد.")
        }
    }

    private suspend fun handleIncomingPacket(endpointId: String, packet: SyncPacket) {
        when (packet.type) {
            SyncPacketType.MANIFEST -> {
                val localMap = repository.getAllForSync().associateBy { it.syncUuid }
                val needed = packet.manifest.filter { remoteItem ->
                    val local = localMap[remoteItem.syncUuid]
                    local == null || remoteItem.updatedAt > local.updatedAt
                }.map { it.syncUuid }

                if (needed.isNotEmpty()) {
                    val req = SyncPacket(
                        type = SyncPacketType.REQUEST_RECORDS,
                        senderName = currentOperatorName,
                        requestedUuids = needed
                    )
                    client.sendPayload(endpointId, Payload.fromBytes(SyncJson.encodePacket(req)))
                    appendLog("درخواست ${needed.size} پرونده جدید/به‌روز از ${packet.senderName}...")
                } else {
                    val ack = SyncPacket(
                        type = SyncPacketType.ACK_DONE,
                        senderName = currentOperatorName,
                        mergedCount = 0
                    )
                    client.sendPayload(endpointId, Payload.fromBytes(SyncJson.encodePacket(ack)))
                    markPeerCompleted(endpointId, inserted = 0, updated = 0)
                    appendLog("همه پرونده‌های ${packet.senderName} از قبل همگام بودند.")
                }
            }

            SyncPacketType.REQUEST_RECORDS -> {
                val wantedSet = packet.requestedUuids.toSet()
                val batch = repository.getAllForSync()
                    .filter { it.syncUuid in wantedSet }
                    .map { it.toSyncDto() }
                val reply = SyncPacket(
                    type = SyncPacketType.RECORDS_BATCH,
                    senderName = currentOperatorName,
                    records = batch
                )
                client.sendPayload(endpointId, Payload.fromBytes(SyncJson.encodePacket(reply)))
                _state.update { current ->
                    current.copy(
                        connectedPeers = current.connectedPeers.map { peer ->
                            if (peer.peerId == endpointId) peer.copy(sentCount = batch.size) else peer
                        }
                    )
                }
                appendLog("${batch.size} پرونده به ${packet.senderName} ارسال شد.")
            }

            SyncPacketType.RECORDS_BATCH -> {
                val entities = packet.records.map { it.toEntity() }
                val stats = repository.mergeRemoteRecords(entities)
                markPeerCompleted(endpointId, inserted = stats.inserted, updated = stats.updated)
                val ack = SyncPacket(
                    type = SyncPacketType.ACK_DONE,
                    senderName = currentOperatorName,
                    mergedCount = stats.inserted + stats.updated
                )
                client.sendPayload(endpointId, Payload.fromBytes(SyncJson.encodePacket(ack)))
                appendLog("ادغام از ${packet.senderName}: ${stats.inserted} جدید، ${stats.updated} به‌روزرسانی، ${stats.skipped} تکراری نادیده.")
            }

            SyncPacketType.ACK_DONE -> {
                _state.update { current ->
                    current.copy(
                        connectedPeers = current.connectedPeers.map { peer ->
                            if (peer.peerId == endpointId) peer.copy(completed = true) else peer
                        }
                    )
                }
                appendLog("${packet.senderName} دریافت ${packet.mergedCount} پرونده را تایید کرد.")
            }
        }
    }

    private fun markPeerCompleted(endpointId: String, inserted: Int, updated: Int) {
        _state.update { current ->
            current.copy(
                connectedPeers = current.connectedPeers.map { peer ->
                    if (peer.peerId == endpointId) {
                        peer.copy(
                            receivedInserted = peer.receivedInserted + inserted,
                            receivedUpdated = peer.receivedUpdated + updated,
                            completed = true
                        )
                    } else peer
                }
            )
        }
    }

    fun stopAll() {
        runCatching {
            client.stopAdvertising()
            client.stopDiscovery()
            client.stopAllEndpoints()
        }
        _state.update {
            it.copy(
                roleState = SyncRoleState.IDLE,
                discoveredPeers = emptyList(),
                pendingVerification = null
            )
        }
    }
}

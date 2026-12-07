package com.example.data.sync

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.example.data.repository.RecordRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

private const val TAG = "LocalWifiNsdSync"
private const val SERVICE_TYPE = "_baygan._tcp."

class LocalWifiNsdSyncManager(
    context: Context,
    private val repository: RecordRepository,
    private val scope: CoroutineScope
) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager

    private val _state = MutableStateFlow(
        P2pSyncUiState(transportMode = SyncTransportMode.LOCAL_WIFI_NSD)
    )
    val state: StateFlow<P2pSyncUiState> = _state.asStateFlow()

    private val resolvedPeers = mutableMapOf<String, Pair<InetAddress, Int>>()
    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private var regListener: NsdManager.RegistrationListener? = null
    private var discListener: NsdManager.DiscoveryListener? = null
    private var currentOperatorName = "اپراتور من"

    private fun appendLog(message: String) {
        _state.update { it.copy(logs = (listOf(message) + it.logs).take(30)) }
    }

    fun startHosting(operatorName: String) {
        stopAll()
        currentOperatorName = operatorName
        serverJob = scope.launch(Dispatchers.IO) {
            try {
                val ss = ServerSocket(0)
                serverSocket = ss
                registerNsdService(operatorName, ss.localPort)
                _state.update { it.copy(roleState = SyncRoleState.HOSTING, errorMessage = null) }
                appendLog("سرور محلی وای‌فای روی پورت ${ss.localPort} آماده است.")
                while (!ss.isClosed) {
                    val clientSocket = ss.accept()
                    launch(Dispatchers.IO) {
                        handleSocketSession(clientSocket, isInitiator = false)
                    }
                }
            } catch (e: Exception) {
                if (serverSocket?.isClosed == false) {
                    Log.e(TAG, "Server error", e)
                    _state.update { it.copy(errorMessage = "خطا در میزبانی وای‌فای: ${e.localizedMessage}") }
                }
            }
        }
    }

    private fun registerNsdService(operatorName: String, port: Int) {
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = "Baygan-$operatorName"
            serviceType = SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                appendLog("سرویس شبکه محلی با نام «${info.serviceName}» ثبت شد.")
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) {
                _state.update { it.copy(errorMessage = "ثبت سرویس شبکه ناموفق (کد $errorCode)") }
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) = Unit
        }
        regListener = listener
        nsdManager.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
    }

    fun startDiscovery(operatorName: String) {
        stopAll()
        currentOperatorName = operatorName
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {
                _state.update { it.copy(roleState = SyncRoleState.DISCOVERING, errorMessage = null) }
                appendLog("جستجو در شبکه وای‌فای / هات‌اسپات آغاز شد...")
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                if (!service.serviceType.contains("_baygan")) return
                if (service.serviceName == "Baygan-$currentOperatorName") return
                nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                    override fun onServiceResolved(info: NsdServiceInfo) {
                        val host = info.host ?: return
                        val peerId = "${host.hostAddress}:${info.port}"
                        resolvedPeers[peerId] = host to info.port
                        val displayName = info.serviceName.removePrefix("Baygan-")
                        _state.update { current ->
                            if (current.discoveredPeers.any { it.id == peerId }) current
                            else current.copy(
                                discoveredPeers = current.discoveredPeers + DiscoveredPeer(
                                    id = peerId,
                                    name = displayName,
                                    transport = SyncTransportMode.LOCAL_WIFI_NSD
                                )
                            )
                        }
                        appendLog("دستگاه هم‌شبکه پیدا شد: $displayName")
                    }
                })
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                val displayName = service.serviceName.removePrefix("Baygan-")
                _state.update { current ->
                    current.copy(discoveredPeers = current.discoveredPeers.filterNot { it.name == displayName })
                }
            }

            override fun onDiscoveryStopped(serviceType: String) = Unit
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                _state.update { it.copy(roleState = SyncRoleState.IDLE, errorMessage = "شروع جستجوی شبکه ناموفق ($errorCode)") }
            }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
        }
        discListener = listener
        nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
    }

    fun syncWithPeer(peerId: String) {
        val target = resolvedPeers[peerId] ?: return
        scope.launch(Dispatchers.IO) {
            try {
                _state.update { current ->
                    current.copy(
                        discoveredPeers = current.discoveredPeers.map {
                            if (it.id == peerId) it.copy(isConnecting = true) else it
                        }
                    )
                }
                val socket = Socket(target.first, target.second)
                handleSocketSession(socket, isInitiator = true)
            } catch (e: Exception) {
                Log.e(TAG, "Socket connect failed", e)
                _state.update { it.copy(errorMessage = "اتصال شبکه ناموفق: ${e.localizedMessage}") }
            } finally {
                _state.update { current ->
                    current.copy(
                        discoveredPeers = current.discoveredPeers.map {
                            if (it.id == peerId) it.copy(isConnecting = false) else it
                        }
                    )
                }
            }
        }
    }

    private suspend fun handleSocketSession(socket: Socket, isInitiator: Boolean) {
        socket.use { sock ->
            val input = DataInputStream(sock.getInputStream())
            val output = DataOutputStream(sock.getOutputStream())
            val peerId = sock.inetAddress.hostAddress ?: "wifi-peer"

            fun writePacket(packet: SyncPacket) {
                val bytes = SyncJson.encodePacket(packet)
                output.writeInt(bytes.size)
                output.write(bytes)
                output.flush()
            }

            fun readPacket(): SyncPacket {
                val len = input.readInt()
                val buf = ByteArray(len)
                input.readFully(buf)
                return SyncJson.decodePacket(buf)
            }

            // Exchange manifests symmetrically
            val myRecords = repository.getAllForSync()
            val myManifest = myRecords.map { SyncManifestItem(it.syncUuid, it.updatedAt) }
            val myManifestPacket = SyncPacket(
                type = SyncPacketType.MANIFEST,
                senderName = currentOperatorName,
                manifest = myManifest
            )

            val peerManifestPacket = if (isInitiator) {
                writePacket(myManifestPacket)
                readPacket()
            } else {
                val incoming = readPacket()
                writePacket(myManifestPacket)
                incoming
            }

            val peerName = peerManifestPacket.senderName
            _state.update { current ->
                current.copy(
                    connectedPeers = current.connectedPeers.filterNot { it.peerId == peerId } +
                        ConnectedPeerStatus(peerId = peerId, peerName = peerName)
                )
            }

            val localMap = myRecords.associateBy { it.syncUuid }
            val neededFromPeer = peerManifestPacket.manifest.filter { remote ->
                val local = localMap[remote.syncUuid]
                local == null || remote.updatedAt > local.updatedAt
            }.map { it.syncUuid }

            val reqPacket = SyncPacket(
                type = SyncPacketType.REQUEST_RECORDS,
                senderName = currentOperatorName,
                requestedUuids = neededFromPeer
            )

            val peerReqPacket = if (isInitiator) {
                writePacket(reqPacket)
                readPacket()
            } else {
                val incoming = readPacket()
                writePacket(reqPacket)
                incoming
            }

            val wantedByPeer = peerReqPacket.requestedUuids.toSet()
            val batchForPeer = myRecords.filter { it.syncUuid in wantedByPeer }.map { it.toSyncDto() }
            val batchPacket = SyncPacket(
                type = SyncPacketType.RECORDS_BATCH,
                senderName = currentOperatorName,
                records = batchForPeer
            )

            val peerBatchPacket = if (isInitiator) {
                writePacket(batchPacket)
                readPacket()
            } else {
                val incoming = readPacket()
                writePacket(batchPacket)
                incoming
            }

            val stats = repository.mergeRemoteRecords(peerBatchPacket.records.map { it.toEntity() })
            _state.update { current ->
                current.copy(
                    connectedPeers = current.connectedPeers.map { p ->
                        if (p.peerId == peerId) {
                            p.copy(
                                sentCount = batchForPeer.size,
                                receivedInserted = stats.inserted,
                                receivedUpdated = stats.updated,
                                completed = true
                            )
                        } else p
                    }
                )
            }
            appendLog("همگام‌سازی وای‌فای با $peerName کامل شد: ${batchForPeer.size} ارسال، ${stats.inserted} جدید، ${stats.updated} به‌روز.")
        }
    }

    fun stopAll() {
        regListener?.let { runCatching { nsdManager.unregisterService(it) } }
        discListener?.let { runCatching { nsdManager.stopServiceDiscovery(it) } }
        regListener = null
        discListener = null
        runCatching { serverSocket?.close() }
        serverSocket = null
        serverJob?.cancel()
        serverJob = null
        _state.update { it.copy(roleState = SyncRoleState.IDLE, discoveredPeers = emptyList()) }
    }
}

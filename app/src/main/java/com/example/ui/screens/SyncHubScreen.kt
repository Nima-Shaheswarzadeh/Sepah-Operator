package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppSettings
import com.example.data.sync.P2pSyncUiState
import com.example.data.sync.SyncRoleState
import com.example.data.sync.SyncTransportMode
import com.example.ui.components.BayganSurface
import com.example.util.toPersianDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyncHubScreen(
    syncState: P2pSyncUiState,
    settings: AppSettings,
    recordCount: Int,
    viewModel: BayganViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = settings.uiDensity.scale
    var pendingActionAfterPerm by remember { mutableStateOf<(() -> Unit)?>(null) }

    BackHandler {
        viewModel.stopAllSync()
        onNavigateBack()
    }

    val requiredPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_ADVERTISE)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) {
            pendingActionAfterPerm?.invoke()
        }
        pendingActionAfterPerm = null
    }

    fun runWithNearbyPermissions(action: () -> Unit) {
        val allGranted = requiredPermissions.all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            action()
        } else {
            pendingActionAfterPerm = action
            permissionLauncher.launch(requiredPermissions)
        }
    }

    val saveBundleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportSyncBundleToUri(uri)
    }

    val importBundleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importSyncBundleFromUri(uri)
    }

    // 4-digit verification dialog for Nearby Connections
    val pendingPeer = syncState.pendingVerification
    if (pendingPeer != null) {
        AlertDialog(
            onDismissRequest = { viewModel.rejectPendingSyncPeer() },
            title = { Text("تایید اتصال همگام‌سازی", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("دستگاه «${pendingPeer.peerName}» قصد همگام‌سازی پرونده‌ها را دارد.")
                    Text(
                        text = "کد امنیتی دو دستگاه: ${toPersianDigits(pendingPeer.authCode)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "پس از تایید، تنها پرونده‌های جدید یا به‌روز بین دو گوشی بدون تکرار مبادله می‌شوند.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.acceptPendingSyncPeer() }) {
                    Text("تایید و همگام‌سازی")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.rejectPendingSyncPeer() }) {
                    Text("رد اتصال")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("همگام‌سازی گروهی اپراتورها", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.stopAllSync()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .verticalScroll(rememberScrollState())
                    .padding((16 * density).dp),
                verticalArrangement = Arrangement.spacedBy((14 * density).dp)
            ) {
                // Header explainer card
                BayganSurface(elevated = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "تجمیع آفلاین پرونده‌های تیم",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "اپراتور فعلی: ${settings.operatorName} • ${toPersianDigits(recordCount.toString())} پرونده آماده اشتراک",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "وقتی همه اپراتورها دور هم جمع می‌شوند، بدون نیاز به اینترنت یکی از گوشی‌ها میزبان می‌شود و بقیه متصل می‌شوند. داده‌ها با شناسه یکتا بدون تکرار ادغام می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Transport Mode Switcher
                BayganSurface {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("روش ارتباط بی‌سیم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SyncTransportMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = syncState.transportMode == mode,
                                    onClick = { viewModel.selectSyncTransport(mode) },
                                    label = { Text(mode.titleFa) },
                                    leadingIcon = {
                                        Icon(
                                            if (mode == SyncTransportMode.NEARBY_P2P) Icons.Default.BluetoothSearching else Icons.Default.Wifi,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                        Text(
                            text = syncState.transportMode.subtitleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    runWithNearbyPermissions { viewModel.startSyncHosting() }
                                },
                                enabled = syncState.roleState != SyncRoleState.HOSTING,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_host_button")
                            ) {
                                Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("میزبانی جلسه")
                            }

                            FilledTonalButton(
                                onClick = {
                                    runWithNearbyPermissions { viewModel.startSyncDiscovery() }
                                },
                                enabled = syncState.roleState != SyncRoleState.DISCOVERING,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_discover_button")
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("جستجوی همکاران")
                            }
                        }

                        if (syncState.roleState != SyncRoleState.IDLE) {
                            OutlinedButton(
                                onClick = { viewModel.stopAllSync() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (syncState.roleState == SyncRoleState.HOSTING)
                                        "در حال میزبانی... (توقف)"
                                    else
                                        "در حال جستجوی دستگاه‌ها... (توقف)"
                                )
                            }
                        }

                        if (syncState.errorMessage != null) {
                            Text(
                                text = syncState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Discovered Peers
                if (syncState.discoveredPeers.isNotEmpty()) {
                    BayganSurface(elevated = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("اپراتورهای پیداشده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            syncState.discoveredPeers.forEach { peer ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(peer.name, fontWeight = FontWeight.Bold)
                                        Text(peer.transport.titleFa, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { viewModel.connectToSyncPeer(peer.id) },
                                        enabled = !peer.isConnecting
                                    ) {
                                        if (peer.isConnecting) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text("اتصال و همگام‌سازی")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Connected & Completed Peers Summary
                if (syncState.connectedPeers.isNotEmpty()) {
                    BayganSurface(elevated = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("نتیجه همگام‌سازی با همکاران", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            syncState.connectedPeers.forEach { peer ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(peer.peerName, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "ارسالی: ${toPersianDigits(peer.sentCount.toString())} • جدید دریافتی: ${toPersianDigits(peer.receivedInserted.toString())} • بروزرسانی: ${toPersianDigits(peer.receivedUpdated.toString())}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (peer.completed) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "تکمیل شد",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Offline .baygan Sync Bundle Fallback (100% reliable across cable / BT file / OTG)
                BayganSurface {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "بسته ادغام آفلاین (فایل .baygan)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "برای انتقال از طریق اشتراک‌گذاری بلوتوث سیستم، کابل یا فلش OTG و ادغام خودکار بدون تکرار.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    saveBundleLauncher.launch("baygan_sync_${System.currentTimeMillis()}.baygan")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ذخیره بسته")
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val intent = viewModel.createShareBundleIntent()
                                        context.startActivity(Intent.createChooser(intent, "ارسال بسته همگام‌سازی"))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ارسال بسته")
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                importBundleLauncher.launch(arrayOf("*/*"))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_sync_bundle_button")
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("دریافت و ادغام بسته همکار (.baygan)")
                        }
                    }
                }

                // Activity Log
                if (syncState.logs.isNotEmpty()) {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("گزارش لحظه‌ای نشست", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            syncState.logs.take(8).forEach { line ->
                                Text(
                                    text = "• $line",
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

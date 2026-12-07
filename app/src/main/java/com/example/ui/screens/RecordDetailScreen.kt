package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.export.ExportFormat
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalAppStrings
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordDetailScreen(
    recordId: Long,
    viewModel: BayganViewModel,
    showBackButton: Boolean = true,
    onNavigateBack: () -> Unit,
    onEditRecord: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    val strings = LocalAppStrings.current
    val density = LocalAppSettings.current.uiDensity.scale
    val record by viewModel.repository.observeRecord(recordId)
        .collectAsStateWithLifecycle(initialValue = null)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete && record != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (strings.isEnglish) "Delete Record" else "حذف پرونده") },
            text = {
                Text(
                    if (strings.isEnglish) "Are you sure you want to delete «${record!!.displayTitle()}»?"
                    else "آیا از حذف «${record!!.displayTitle()}» مطمئن هستید؟"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteRecord(recordId)
                    onDeleted()
                }) {
                    Text(
                        if (strings.isEnglish) "Delete" else "حذف",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(if (strings.isEnglish) "Cancel" else "انصراف")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Text(
                        if (strings.isEnglish) "Record Details" else "جزئیات پرونده",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = if (strings.isEnglish) "Back" else "بازگشت"
                            )
                        }
                    }
                },
                actions = {
                    if (record != null) {
                        IconButton(
                            onClick = { onEditRecord(recordId) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = if (strings.isEnglish) "Edit" else "ویرایش")
                        }
                        IconButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.testTag("detail_delete_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = if (strings.isEnglish) "Delete" else "حذف")
                        }
                    }
                }
            )
        }
    ) { padding ->
        val rec = record
        if (rec == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (strings.isEnglish) "No record selected" else "پرونده‌ای انتخاب نشده است",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding((16 * density).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy((14 * density).dp)
            ) {
                BayganSurface(elevated = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = rec.displayTitle(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { },
                                label = { Text(if (strings.isEnglish) "Category: ${rec.autoCategory}" else "دسته: ${rec.autoCategory}") }
                            )
                            AssistChip(
                                onClick = { },
                                label = { Text(if (strings.isEnglish) "Operator: ${rec.operatorName}" else "اپراتور: ${rec.operatorName}") }
                            )
                        }
                        Text(
                            text = "${if (strings.isEnglish) "Updated:" else "آخرین بروزرسانی:"} ${JalaliCalendar.formatDateTimePersian(rec.updatedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Identity section
                val identityFields = buildList {
                    if (!rec.firstName.isNullOrBlank()) add(strings.firstName to rec.firstName)
                    if (!rec.lastName.isNullOrBlank()) add(strings.lastName to rec.lastName)
                    if (!rec.birthDateJalali.isNullOrBlank()) add(strings.birthDate to toPersianDigits(rec.birthDateJalali))
                    if (!rec.nationalCode.isNullOrBlank()) add(strings.nationalCode to toPersianDigits(rec.nationalCode))
                    if (!rec.mobileNumber.isNullOrBlank()) add(strings.mobileNumber to toPersianDigits(rec.mobileNumber))
                }
                if (identityFields.isNotEmpty()) {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(strings.identitySection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            identityFields.forEach { (k, v) ->
                                DetailRow(label = k, value = v)
                            }
                            if (!rec.mobileNumber.isNullOrBlank()) {
                                FilledTonalButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${rec.mobileNumber}"))
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (strings.isEnglish) "Call ${rec.mobileNumber}" else "تماس با ${toPersianDigits(rec.mobileNumber)}")
                                }
                            }
                        }
                    }
                }

                // Plates section
                if (rec.hasCarPlate() || rec.hasMotoPlate()) {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(strings.platesSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (rec.hasCarPlate()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${strings.carPlateBox}:", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    MiniPlateBadge(rec.formattedCarPlate(), isMoto = false)
                                }
                            }
                            if (rec.hasMotoPlate()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${strings.motoPlateBox}:", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    MiniPlateBadge(rec.formattedMotoPlate(), isMoto = true)
                                }
                            }
                        }
                    }
                }

                // Location section
                if (rec.hasLocation() || !rec.locationLabel.isNullOrBlank()) {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.locationSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            if (!rec.locationLabel.isNullOrBlank()) {
                                DetailRow(if (strings.isEnglish) "Place" else "عنوان محل", rec.locationLabel)
                            }
                            if (rec.hasLocation()) {
                                DetailRow(
                                    if (strings.isEnglish) "Coordinates" else "مختصات",
                                    "${"%.6f".format(rec.latitude)}, ${"%.6f".format(rec.longitude)}"
                                )
                                if (rec.incidentTimestamp != null) {
                                    DetailRow(
                                        if (strings.isEnglish) "Recorded at" else "زمان ثبت رویداد",
                                        JalaliCalendar.formatDateTimePersian(rec.incidentTimestamp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val geoUri = Uri.parse("geo:${rec.latitude},${rec.longitude}?q=${rec.latitude},${rec.longitude}")
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (strings.isEnglish) "Open in Maps" else "نمایش در برنامه نقشه")
                                }
                            }
                        }
                    }
                }

                // Notes section (clean text only)
                if (!rec.notes.isNullOrBlank()) {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(strings.notesSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(rec.notes, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                // Share Spec Card & Clean PDF Report buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                val intent = viewModel.createShareSpecCardIntent(rec)
                                context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        if (strings.isEnglish) "Share Spec Card" else "اشتراک‌گذاری کارت مشخصات"
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_spec_card_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (strings.isEnglish) "Card (PNG)" else "کارت (PNG)")
                    }

                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                val intent = viewModel.createShareExportIntent(listOf(rec), ExportFormat.PDF)
                                context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        if (strings.isEnglish) "Share PDF" else "اشتراک‌گذاری PDF"
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_record_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (strings.isEnglish) "Report (PDF)" else "خروجی PDF")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

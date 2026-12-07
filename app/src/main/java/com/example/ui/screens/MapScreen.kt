package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.RecordEntity
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalAppStrings
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    records: List<RecordEntity>,
    onOpenRecord: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val density = LocalAppSettings.current.uiDensity.scale
    val geoRecords = remember(records) { records.filter { it.hasLocation() } }
    var selectedGeoRecord by remember(geoRecords) { mutableStateOf(geoRecords.firstOrNull()) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text(strings.mapSection, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = if (strings.isEnglish) "Back" else "بازگشت"
                        )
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
                    .widthIn(max = 860.dp)
                    .verticalScroll(rememberScrollState())
                    .padding((16 * density).dp),
                verticalArrangement = Arrangement.spacedBy((14 * density).dp)
            ) {
                BayganSurface(elevated = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BayganSectionIcon(Icons.Default.LocationOn, Color(0xFFFF9500), sizeDp = 32.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            val countStr = if (strings.isEnglish) geoRecords.size.toString() else toPersianDigits(geoRecords.size.toString())
                            Text(
                                text = if (strings.isEnglish) "Recorded Points ($countStr)" else "نقاط جغرافیایی ثبت‌شده ($countStr)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (geoRecords.isEmpty()) {
                            Text(
                                text = if (strings.isEnglish) {
                                    "No records have GPS coordinates yet. Capture coordinates inside any record."
                                } else {
                                    "پرونده‌ای با مختصات جغرافیایی ثبت نشده است. داخل فرم پرونده می‌توانید موقعیت را ثبت کنید."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val primaryColor = MaterialTheme.colorScheme.primary
                            val secondaryColor = MaterialTheme.colorScheme.secondary
                            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

                            val minLat = geoRecords.minOf { it.latitude!! }
                            val maxLat = geoRecords.maxOf { it.latitude!! }
                            val minLng = geoRecords.minOf { it.longitude!! }
                            val maxLng = geoRecords.maxOf { it.longitude!! }
                            val latSpan = (maxLat - minLat).coerceAtLeast(0.002)
                            val lngSpan = (maxLng - minLng).coerceAtLeast(0.002)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(geoRecords) {
                                            detectTapGestures { tapOffset ->
                                                val pad = 28.dp.toPx()
                                                val usableW = (size.width - pad * 2).coerceAtLeast(1f)
                                                val usableH = (size.height - pad * 2).coerceAtLeast(1f)
                                                val nearest = geoRecords.minByOrNull { rec ->
                                                    val nx = pad + (((rec.longitude!! - minLng) / lngSpan).toFloat() * usableW)
                                                    val ny = pad + ((1f - ((rec.latitude!! - minLat) / latSpan).toFloat()) * usableH)
                                                    hypot(tapOffset.x - nx, tapOffset.y - ny)
                                                }
                                                if (nearest != null) selectedGeoRecord = nearest
                                            }
                                        }
                                ) {
                                    for (i in 1..4) {
                                        val x = size.width * (i / 5f)
                                        val y = size.height * (i / 5f)
                                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                                    }

                                    val pad = 28.dp.toPx()
                                    val usableW = (size.width - pad * 2).coerceAtLeast(1f)
                                    val usableH = (size.height - pad * 2).coerceAtLeast(1f)

                                    geoRecords.forEach { rec ->
                                        val x = if (geoRecords.size == 1) size.width / 2f
                                        else pad + (((rec.longitude!! - minLng) / lngSpan).toFloat() * usableW)
                                        val y = if (geoRecords.size == 1) size.height / 2f
                                        else pad + ((1f - ((rec.latitude!! - minLat) / latSpan).toFloat()) * usableH)

                                        val isSel = rec.id == selectedGeoRecord?.id
                                        if (isSel) {
                                            drawCircle(
                                                color = primaryColor.copy(alpha = 0.25f),
                                                radius = 22.dp.toPx(),
                                                center = Offset(x, y)
                                            )
                                        }
                                        drawCircle(
                                            color = if (isSel) primaryColor else secondaryColor,
                                            radius = if (isSel) 10.dp.toPx() else 7.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = if (isSel) 4.dp.toPx() else 2.5.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                    }
                                }
                            }

                            val sel = selectedGeoRecord
                            if (sel != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(sel.displayTitle(), fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${sel.locationLabel ?: if (strings.isEnglish) "Point" else "نقطه ثبت‌شده"} (${"%.5f".format(sel.latitude)}, ${"%.5f".format(sel.longitude)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = JalaliCalendar.formatDateTimePersian(sel.incidentTimestamp ?: sel.createdAt),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onOpenRecord(sel.id) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(if (strings.isEnglish) "Open Record" else "مشاهده پرونده")
                                        }
                                        Button(
                                            onClick = {
                                                val uri = Uri.parse("geo:${sel.latitude},${sel.longitude}?q=${sel.latitude},${sel.longitude}")
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (strings.isEnglish) "Google Maps" else "گوگل مپ")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

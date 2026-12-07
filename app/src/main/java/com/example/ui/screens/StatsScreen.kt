package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.RecordEntity
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalAppStrings
import com.example.util.toPersianDigits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    records: List<RecordEntity>,
    onNavigateBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val density = LocalAppSettings.current.uiDensity.scale
    fun num(n: Int): String = if (strings.isEnglish) n.toString() else toPersianDigits(n.toString())

    val categoryCounts = remember(records) {
        records.groupingBy { it.autoCategory }.eachCount().entries.sortedByDescending { it.value }
    }
    val operatorCounts = remember(records) {
        records.groupingBy { it.operatorName }.eachCount().entries.sortedByDescending { it.value }
    }

    val carCount = records.count { it.hasCarPlate() }
    val motoCount = records.count { it.hasMotoPlate() }
    val idCount = records.count { !it.firstName.isNullOrBlank() || !it.nationalCode.isNullOrBlank() }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text(strings.statsSection, fontWeight = FontWeight.Bold) },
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp),
                contentPadding = PaddingValues((16 * density).dp),
                verticalArrangement = Arrangement.spacedBy((14 * density).dp)
            ) {
                item {
                    BayganSurface(elevated = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BayganSectionIcon(Icons.Default.BarChart, Color(0xFF007AFF), sizeDp = 32.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (strings.isEnglish) "Archive Overview" else "نمای کلی آمار بایگانی",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniStatTile(if (strings.isEnglish) "Total" else "کل پرونده", num(records.size), Modifier.weight(1f))
                                MiniStatTile(if (strings.isEnglish) "Identity" else "هویتی", num(idCount), Modifier.weight(1f))
                                MiniStatTile(if (strings.isEnglish) "Car Plate" else "پلاک ماشین", num(carCount), Modifier.weight(1f))
                                MiniStatTile(if (strings.isEnglish) "Moto Plate" else "پلاک موتور", num(motoCount), Modifier.weight(1f))
                            }
                        }
                    }
                }

                item {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BayganSectionIcon(Icons.Default.PieChart, Color(0xFF34C759), sizeDp = 30.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isEnglish) "Category Breakdown" else "توزیع دسته‌بندی پرونده‌ها",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (categoryCounts.isEmpty()) {
                                Text(
                                    text = if (strings.isEnglish) "No records saved yet." else "هنوز پرونده‌ای ثبت نشده است.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                val total = records.size.coerceAtLeast(1).toFloat()
                                categoryCounts.forEach { (cat, count) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(cat, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                            Text(
                                                text = if (strings.isEnglish) "$count files" else "${num(count)} پرونده",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { count / total },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (operatorCounts.isNotEmpty()) {
                    item {
                        BayganSurface {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BayganSectionIcon(Icons.Default.Groups, Color(0xFFAF52DE), sizeDp = 30.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (strings.isEnglish) "Operator Contributions" else "سهم اپراتورها در ثبت و همگام‌سازی",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                operatorCounts.forEach { (op, cnt) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(op, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = if (strings.isEnglish) "$cnt files" else "${num(cnt)} پرونده",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
private fun MiniStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.RecordEntity
import com.example.ui.components.BayganAnimatedItem
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.theme.LocalAppStrings
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits

@Composable
fun HomeScreen(
    records: List<RecordEntity>,
    settings: AppSettings,
    onCreateRecord: () -> Unit,
    onOpenRecord: (Long) -> Unit,
    onOpenLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val density = settings.uiDensity.scale
    val totalCount = records.size
    val plateCount = records.count { it.hasCarPlate() || it.hasMotoPlate() }
    val locationCount = records.count { it.hasLocation() }

    fun num(n: Int): String = if (strings.isEnglish) n.toString() else toPersianDigits(n.toString())

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = (14 * density).dp),
            verticalArrangement = Arrangement.spacedBy((14 * density).dp)
        ) {
            // Hero summary card — ONLY + New Record CTA (no GPS button, no sync/AI tiles)
            item {
                BayganSurface(elevated = true) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_banner_1796585468255),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.14f)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding((18 * density).dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (strings.isEnglish) "Welcome to Baygan" else "خوش آمدید به بایگان",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (strings.isEnglish) {
                                            "Operator: ${settings.operatorName}"
                                        } else {
                                            "اپراتور فعال: ${settings.operatorName}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isEnglish) "${num(totalCount)} files" else "${num(totalCount)} پرونده",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatMiniPill(
                                    label = if (strings.isEnglish) "Total Files" else "کل پرونده‌ها",
                                    value = num(totalCount),
                                    icon = Icons.Default.Person,
                                    badgeColor = Color(0xFF007AFF),
                                    modifier = Modifier.weight(1f)
                                )
                                StatMiniPill(
                                    label = if (strings.isEnglish) "With Plates" else "دارای پلاک",
                                    value = num(plateCount),
                                    icon = Icons.Default.DirectionsCar,
                                    badgeColor = Color(0xFF34C759),
                                    modifier = Modifier.weight(1f)
                                )
                                StatMiniPill(
                                    label = if (strings.isEnglish) "Locations" else "موقعیت مکانی",
                                    value = num(locationCount),
                                    icon = Icons.Default.LocationOn,
                                    badgeColor = Color(0xFFFF9500),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = onCreateRecord,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("home_new_record_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.newRecord, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Recent Records Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (strings.isEnglish) "Recent Records" else "آخرین پرونده‌های ثبت‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (records.isNotEmpty()) {
                        TextButton(onClick = onOpenLibrary) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (strings.isEnglish) "Open Library" else "مشاهده کتابخانه")
                        }
                    }
                }
            }

            if (records.isEmpty()) {
                item {
                    BayganSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_archive_1796585468553),
                                contentDescription = if (strings.isEnglish) "Empty archive" else "بایگانی خالی",
                                modifier = Modifier
                                    .size(132.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (strings.isEnglish) "No records saved yet" else "هنوز پرونده‌ای ثبت نشده است",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.optionalGuide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(records.take(8), key = { _, it -> it.id }) { idx, rec ->
                    BayganAnimatedItem(
                        index = idx,
                        style = settings.animationStyle,
                        speed = settings.animationSpeed
                    ) {
                        BayganSurface(
                            onClick = { onOpenRecord(rec.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_recent_record_${rec.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding((14 * density).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val (icon, badgeColor) = when {
                                    rec.hasMotoPlate() && !rec.hasCarPlate() -> Icons.Default.TwoWheeler to Color(0xFF5856D6)
                                    rec.hasCarPlate() -> Icons.Default.DirectionsCar to Color(0xFF007AFF)
                                    rec.hasLocation() && rec.fullName().isBlank() -> Icons.Default.LocationOn to Color(0xFFFF9500)
                                    else -> Icons.Default.Person to Color(0xFF34C759)
                                }
                                BayganSectionIcon(
                                    icon = icon,
                                    badgeColor = badgeColor,
                                    sizeDp = 40.dp
                                )
                                if (settings.iconStyle != com.example.data.local.IconVisualStyle.HIDDEN) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.displayTitle(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${rec.autoCategory} • ${JalaliCalendar.formatDateTimePersian(rec.updatedAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (rec.hasCarPlate() || rec.hasMotoPlate()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (rec.hasCarPlate()) MiniPlateBadge(rec.formattedCarPlate(), isMoto = false)
                                            if (rec.hasMotoPlate()) MiniPlateBadge(rec.formattedMotoPlate(), isMoto = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun StatMiniPill(
    label: String,
    value: String,
    icon: ImageVector,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        BayganSectionIcon(
            icon = icon,
            badgeColor = badgeColor,
            sizeDp = 26.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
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
import com.example.data.local.IconVisualStyle
import com.example.data.local.RecordEntity
import com.example.engine.HomeBlockId
import com.example.engine.HomeLayoutKind
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganStyledButton
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalUltimateProfile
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
    val profile = LocalUltimateProfile.current
    val layout = profile.layout
    val density = layout.density.scale
    val cardScale = layout.cardSizeScale.coerceIn(0.85f, 1.25f)
    val totalCount = records.size
    val plateCount = records.count { it.hasCarPlate() || it.hasMotoPlate() }
    val locationCount = records.count { it.hasLocation() }

    fun num(n: Int): String = if (strings.isEnglish) n.toString() else toPersianDigits(n.toString())

    val blockOrder = layout.homeBlockOrder.ifEmpty {
        listOf(HomeBlockId.HERO, HomeBlockId.QUICK_STATS, HomeBlockId.RECENT_RECORDS)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = (if (layout.oneHandedMode) 56f else 14f * density).dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy((layout.componentSpacingDp * density).coerceIn(6f, 24f).dp)
        ) {
            blockOrder.forEach { blockId ->
                when (blockId) {
                    HomeBlockId.HERO -> item(key = "home_block_hero") {
                        BayganSurface(elevated = true) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (layout.showHeroBannerImage) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_home_banner_1796585468255),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .matchParentSize()
                                            .alpha(0.14f)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding((18 * density * cardScale).coerceIn(12f, 26f).dp)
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
                                                text = if (strings.isEnglish) "Operator: ${settings.operatorName}" else "اپراتور فعال: ${settings.operatorName}",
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

                                    Spacer(modifier = Modifier.height(14.dp))

                                    BayganStyledButton(
                                        text = "+ ${strings.newRecord}",
                                        onClick = onCreateRecord,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_new_record_button")
                                    )
                                }
                            }
                        }
                    }

                    HomeBlockId.QUICK_STATS -> if (layout.showQuickStats) {
                        item(key = "home_block_stats") {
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
                        }
                    }

                    HomeBlockId.RECENT_RECORDS -> {
                        item(key = "home_block_recent_header") {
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
                            item(key = "home_block_empty") {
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
                            val recent = records.take(8)
                            when (layout.homeLayoutKind) {
                                HomeLayoutKind.GRID -> {
                                    item(key = "home_recent_grid") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            recent.chunked(2).forEach { pair ->
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    pair.forEach { rec ->
                                                        HomeRecordCard(
                                                            rec = rec,
                                                            showPlates = layout.showRecentPlates,
                                                            density = density * cardScale,
                                                            iconStyle = profile.icons.visualStyle,
                                                            onClick = { onOpenRecord(rec.id) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }

                                HomeLayoutKind.BENTO -> {
                                    item(key = "home_recent_bento") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            recent.firstOrNull()?.let { lead ->
                                                HomeRecordCard(
                                                    rec = lead,
                                                    showPlates = layout.showRecentPlates,
                                                    density = density * cardScale * 1.08f,
                                                    iconStyle = profile.icons.visualStyle,
                                                    onClick = { onOpenRecord(lead.id) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            recent.drop(1).chunked(2).forEach { pair ->
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    pair.forEach { rec ->
                                                        HomeRecordCard(
                                                            rec = rec,
                                                            showPlates = layout.showRecentPlates,
                                                            density = density * cardScale * 0.94f,
                                                            iconStyle = profile.icons.visualStyle,
                                                            onClick = { onOpenRecord(rec.id) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }

                                HomeLayoutKind.LIST -> {
                                    item(key = "home_recent_list") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            recent.forEach { rec ->
                                                HomeRecordCard(
                                                    rec = rec,
                                                    showPlates = layout.showRecentPlates,
                                                    density = density * cardScale,
                                                    iconStyle = profile.icons.visualStyle,
                                                    onClick = { onOpenRecord(rec.id) },
                                                    modifier = Modifier.fillMaxWidth()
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
    }
}

@Composable
private fun HomeRecordCard(
    rec: RecordEntity,
    showPlates: Boolean,
    density: Float,
    iconStyle: IconVisualStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BayganSurface(
        onClick = onClick,
        modifier = modifier.testTag("home_recent_record_${rec.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding((13 * density).coerceIn(10f, 20f).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (icon, badgeColor) = when {
                rec.hasMotoPlate() && !rec.hasCarPlate() -> Icons.Default.TwoWheeler to Color(0xFF5856D6)
                rec.hasCarPlate() -> Icons.Default.DirectionsCar to Color(0xFF007AFF)
                rec.hasLocation() && rec.fullName().isBlank() -> Icons.Default.LocationOn to Color(0xFFFF9500)
                else -> Icons.Default.Person to Color(0xFF34C759)
            }
            BayganSectionIcon(icon = icon, badgeColor = badgeColor, sizeDp = 38.dp)
            if (iconStyle != IconVisualStyle.HIDDEN) Spacer(modifier = Modifier.width(10.dp))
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showPlates && (rec.hasCarPlate() || rec.hasMotoPlate())) {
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

@Composable
private fun StatMiniPill(
    label: String,
    value: String,
    icon: ImageVector,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    BayganSurface(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            BayganSectionIcon(icon = icon, badgeColor = badgeColor, sizeDp = 26.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.export.ExportFormat
import com.example.data.local.AppSettings
import com.example.data.local.LibraryCardStyle
import com.example.data.local.RecordEntity
import com.example.data.repository.HeuristicCategorizer
import com.example.ui.components.BayganAnimatedItem
import com.example.ui.components.BayganSurface
import com.example.ui.components.MiniPlateBadge
import com.example.ui.theme.LocalAppStrings
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    records: List<RecordEntity>,
    allRecords: List<RecordEntity>,
    settings: AppSettings,
    searchQuery: String,
    selectedCategory: String?,
    selectedOperator: String?,
    viewModel: BayganViewModel,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var showLayoutMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var chosenExportFormat by remember { mutableStateOf(ExportFormat.XLSX) }

    val density = settings.uiDensity.scale

    val saveXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.XLSX.mimeType)
    ) { uri ->
        if (uri != null) viewModel.exportToUri(uri, records, ExportFormat.XLSX)
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.CSV.mimeType)
    ) { uri ->
        if (uri != null) viewModel.exportToUri(uri, records, ExportFormat.CSV)
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType)
    ) { uri ->
        if (uri != null) viewModel.exportToUri(uri, records, ExportFormat.PDF)
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(strings.excelExport, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val countText = if (strings.isEnglish) records.size.toString() else toPersianDigits(records.size.toString())
                    Text(
                        text = if (strings.isEnglish) {
                            "$countText records ready for export. Choose format:"
                        } else {
                            "تعداد $countText پرونده آماده خروجی است. فرمت دلخواه را انتخاب کنید:"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    ExportFormat.entries.forEach { fmt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { chosenExportFormat = fmt }
                                .padding(vertical = 4.dp)
                                .testTag("export_format_${fmt.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = chosenExportFormat == fmt,
                                onClick = { chosenExportFormat = fmt }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (strings.isEnglish) fmt.titleEn else fmt.titleFa,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            val filename = "baygan_export_${System.currentTimeMillis()}.${chosenExportFormat.extension}"
                            when (chosenExportFormat) {
                                ExportFormat.XLSX -> saveXlsxLauncher.launch(filename)
                                ExportFormat.CSV -> saveCsvLauncher.launch(filename)
                                ExportFormat.PDF -> savePdfLauncher.launch(filename)
                            }
                        }
                    ) {
                        Text(if (strings.isEnglish) "Save File" else "ذخیره در فایل", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            showExportDialog = false
                            scope.launch {
                                val intent = viewModel.createShareExportIntent(records, chosenExportFormat)
                                context.startActivity(Intent.createChooser(intent, strings.excelExport))
                            }
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (strings.isEnglish) "Share" else "اشتراک‌گذاری")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(if (strings.isEnglish) "Close" else "بستن")
                }
            }
        )
    }

    val distinctOperators = remember(allRecords) {
        allRecords.map { it.operatorName }.distinct()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .padding(horizontal = 14.dp, vertical = (6 * density).dp),
            verticalArrangement = Arrangement.spacedBy((8 * density).dp)
        ) {
            // Compact slim search bar (44dp) with short placeholder text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = strings.searchHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.setSearchQuery("") },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = if (strings.isEnglish) "Clear" else "پاک کردن",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Compact single action row: Dropdown category/operator filter + Card view + Excel export
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Compact Category & Operator Filter Dropdown
                Box {
                    val activeFilterLabel = when {
                        selectedCategory != null -> selectedCategory
                        selectedOperator != null -> selectedOperator
                        else -> "${strings.allCategories} (${if (strings.isEnglish) allRecords.size else toPersianDigits(allRecords.size.toString())})"
                    }
                    OutlinedButton(
                        onClick = { showCategoryMenu = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("library_category_dropdown")
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeFilterLabel,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("${strings.allCategories} (${if (strings.isEnglish) allRecords.size else toPersianDigits(allRecords.size.toString())})", fontWeight = FontWeight.Bold) },
                            onClick = {
                                viewModel.setCategoryFilter(null)
                                viewModel.setOperatorFilter(null)
                                showCategoryMenu = false
                            }
                        )
                        HorizontalDivider()
                        HeuristicCategorizer.ALL_CATEGORIES.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    viewModel.setCategoryFilter(if (selectedCategory == cat) null else cat)
                                    showCategoryMenu = false
                                }
                            )
                        }
                        if (distinctOperators.size > 1) {
                            HorizontalDivider()
                            distinctOperators.forEach { op ->
                                DropdownMenuItem(
                                    text = { Text(if (strings.isEnglish) "Op: $op" else "اپراتور: $op") },
                                    onClick = {
                                        viewModel.setOperatorFilter(if (selectedOperator == op) null else op)
                                        showCategoryMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Card view switcher
                Box {
                    OutlinedButton(
                        onClick = { showLayoutMenu = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("library_view_mode_button")
                    ) {
                        Icon(Icons.Default.ViewAgenda, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (strings.isEnglish) settings.libraryCardStyle.titleEn else settings.libraryCardStyle.titleFa,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                    DropdownMenu(
                        expanded = showLayoutMenu,
                        onDismissRequest = { showLayoutMenu = false }
                    ) {
                        LibraryCardStyle.entries.forEach { style ->
                            DropdownMenuItem(
                                text = { Text(if (strings.isEnglish) style.titleEn else style.titleFa) },
                                onClick = {
                                    showLayoutMenu = false
                                    scope.launch { viewModel.settingsRepository.updateLibraryCardStyle(style) }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                FilledTonalButton(
                    onClick = { showExportDialog = true },
                    enabled = records.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("library_export_excel_button")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.excelExport, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }

            // Records display
            if (records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_archive_1796585468553),
                            contentDescription = if (strings.isEnglish) "Empty" else "پرونده‌ای یافت نشد",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (strings.isEnglish) "No matching records" else "پرونده‌ای با این مشخصات یافت نشد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                when (settings.libraryCardStyle) {
                    LibraryCardStyle.GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy((10 * density).dp),
                            horizontalArrangement = Arrangement.spacedBy((10 * density).dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            itemsIndexed(records, key = { _, it -> it.id }) { idx, rec ->
                                BayganAnimatedItem(idx, settings.animationStyle, settings.animationSpeed) {
                                    LibraryGridCard(rec = rec, density = density, onClick = { onOpenRecord(rec.id) })
                                }
                            }
                        }
                    }

                    LibraryCardStyle.EXCEL_TABLE -> {
                        ExcelTableView(
                            records = records,
                            density = density,
                            onOpenRecord = onOpenRecord,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy((10 * density).dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            itemsIndexed(records, key = { _, it -> it.id }) { idx, rec ->
                                BayganAnimatedItem(idx, settings.animationStyle, settings.animationSpeed) {
                                    when (settings.libraryCardStyle) {
                                        LibraryCardStyle.COMPACT -> LibraryCompactCard(rec, density, onClick = { onOpenRecord(rec.id) })
                                        LibraryCardStyle.PLATE_BADGE -> LibraryPlateBadgeCard(rec, density, onClick = { onOpenRecord(rec.id) })
                                        else -> LibraryFullCard(rec, density, onClick = { onOpenRecord(rec.id) })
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryFullCard(rec: RecordEntity, density: Float, onClick: () -> Unit) {
    BayganSurface(
        onClick = onClick,
        elevated = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("library_card_${rec.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((14 * density).dp),
            verticalArrangement = Arrangement.spacedBy((4 * density).dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rec.displayTitle(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rec.autoCategory,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val meta = listOfNotNull(
                rec.nationalCode?.let { "کد ملی: ${toPersianDigits(it)}" },
                rec.mobileNumber?.let { "موبایل: ${toPersianDigits(it)}" },
                rec.birthDateJalali?.let { "تولد: ${toPersianDigits(it)}" }
            ).joinToString(" • ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (rec.hasCarPlate() || rec.hasMotoPlate() || rec.hasLocation()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (rec.hasCarPlate()) MiniPlateBadge(rec.formattedCarPlate(), isMoto = false)
                    if (rec.hasMotoPlate()) MiniPlateBadge(rec.formattedMotoPlate(), isMoto = true)
                    if (rec.hasLocation()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = rec.locationLabel ?: "موقعیت ثبت‌شده",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            if (!rec.notes.isNullOrBlank()) {
                Text(
                    text = rec.notes,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LibraryCompactCard(rec: RecordEntity, density: Float, onClick: () -> Unit) {
    BayganSurface(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = (10 * density).dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rec.displayTitle(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${rec.autoCategory} • ${rec.operatorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!rec.mobileNumber.isNullOrBlank()) {
                Text(
                    text = toPersianDigits(rec.mobileNumber),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LibraryGridCard(rec: RecordEntity, density: Float, onClick: () -> Unit) {
    BayganSurface(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((12 * density).dp),
            verticalArrangement = Arrangement.spacedBy((6 * density).dp)
        ) {
            Text(
                text = rec.autoCategory,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = rec.displayTitle(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (rec.hasCarPlate()) MiniPlateBadge(rec.formattedCarPlate(), isMoto = false)
            if (rec.hasMotoPlate()) MiniPlateBadge(rec.formattedMotoPlate(), isMoto = true)
            Text(
                text = JalaliCalendar.formatDateTimePersian(rec.updatedAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LibraryPlateBadgeCard(rec: RecordEntity, density: Float, onClick: () -> Unit) {
    BayganSurface(onClick = onClick, elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding((14 * density).dp),
            verticalArrangement = Arrangement.spacedBy((8 * density).dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = rec.displayTitle(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rec.operatorName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (rec.hasCarPlate()) MiniPlateBadge(rec.formattedCarPlate(), isMoto = false)
                if (rec.hasMotoPlate()) MiniPlateBadge(rec.formattedMotoPlate(), isMoto = true)
                if (!rec.hasCarPlate() && !rec.hasMotoPlate()) {
                    Text(
                        text = "بدون پلاک ثبت‌شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ExcelTableView(
    records: List<RecordEntity>,
    density: Float,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val hScroll = rememberScrollState()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .horizontalScroll(hScroll)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 12.dp, vertical = (9 * density).dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TableCell("عنوان / نام", 140, bold = true)
            TableCell("کد ملی", 105, bold = true)
            TableCell("موبایل", 110, bold = true)
            TableCell("پلاک خودرو", 130, bold = true)
            TableCell("پلاک موتور", 105, bold = true)
            TableCell("دسته", 110, bold = true)
            TableCell("اپراتور", 110, bold = true)
        }
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(records, key = { _, it -> it.id }) { _, rec ->
                BayganSurface(
                    onClick = { onOpenRecord(rec.id) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(hScroll)
                            .padding(horizontal = 12.dp, vertical = (9 * density).dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TableCell(rec.displayTitle(), 140)
                        TableCell(rec.nationalCode?.let { toPersianDigits(it) } ?: "—", 105)
                        TableCell(rec.mobileNumber?.let { toPersianDigits(it) } ?: "—", 110)
                        TableCell(rec.formattedCarPlate().ifBlank { "—" }, 130)
                        TableCell(rec.formattedMotoPlate().ifBlank { "—" }, 105)
                        TableCell(rec.autoCategory, 110)
                        TableCell(rec.operatorName, 110)
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(text: String, widthDp: Int, bold: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(widthDp.dp)
    )
}

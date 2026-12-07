package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.EditorLayoutMode
import com.example.data.local.RecordEntity
import com.example.data.location.LocationFetchResult
import com.example.ui.components.BayganSectionIcon
import com.example.ui.components.BayganSurface
import com.example.ui.components.BirthDateBoxesInput
import com.example.ui.components.CarPlateEditorBox
import com.example.ui.components.MotoPlateEditorBox
import com.example.ui.components.bayganContentTransform
import com.example.ui.components.formatBirthDateParts
import com.example.ui.components.parseBirthDateParts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalAppStrings
import com.example.util.JalaliCalendar
import com.example.util.isValidIranianNationalCode
import com.example.util.toEnglishDigits
import com.example.viewmodel.BayganViewModel
import kotlinx.coroutines.launch

private data class EditorSectionMeta(
    val index: Int,
    val title: String,
    val icon: ImageVector,
    val badgeColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditorScreen(
    recordId: Long?,
    viewModel: BayganViewModel,
    onNavigateBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = LocalAppSettings.current
    val strings = LocalAppStrings.current
    val density = settings.uiDensity.scale

    var loaded by remember { mutableStateOf(recordId == null) }
    var existingRecord by remember { mutableStateOf<RecordEntity?>(null) }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf("") }
    var birthMonth by remember { mutableStateOf("") }
    var birthDay by remember { mutableStateOf("") }
    var nationalCode by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }

    var carPart1 by remember { mutableStateOf("") }
    var carLetter by remember { mutableStateOf("") }
    var carPart2 by remember { mutableStateOf("") }
    var carCity by remember { mutableStateOf("") }

    var motoTop by remember { mutableStateOf("") }
    var motoBottom by remember { mutableStateOf("") }

    var latitudeText by remember { mutableStateOf("") }
    var longitudeText by remember { mutableStateOf("") }
    var locationAccuracy by remember { mutableStateOf<Float?>(null) }
    var locationLabel by remember { mutableStateOf("") }
    var incidentTimestamp by remember { mutableStateOf<Long?>(null) }

    var notes by remember { mutableStateOf("") }

    var selectedSection by remember { mutableIntStateOf(0) }
    var expandedSections by remember { mutableStateOf(setOf(0)) }
    var fetchingLocation by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }
    var locationIsError by remember { mutableStateOf(false) }

    LaunchedEffect(recordId) {
        if (recordId != null && recordId > 0L) {
            val rec = viewModel.repository.getRecord(recordId)
            if (rec != null) {
                existingRecord = rec
                firstName = rec.firstName.orEmpty()
                lastName = rec.lastName.orEmpty()
                val (y, m, d) = parseBirthDateParts(rec.birthDateJalali.orEmpty())
                birthYear = y
                birthMonth = m
                birthDay = d
                nationalCode = rec.nationalCode.orEmpty()
                mobileNumber = rec.mobileNumber.orEmpty()
                carPart1 = rec.carPlatePart1.orEmpty()
                carLetter = rec.carPlateLetter.orEmpty()
                carPart2 = rec.carPlatePart2.orEmpty()
                carCity = rec.carPlateCityCode.orEmpty()
                motoTop = rec.motoPlateTop.orEmpty()
                motoBottom = rec.motoPlateBottom.orEmpty()
                latitudeText = rec.latitude?.toString().orEmpty()
                longitudeText = rec.longitude?.toString().orEmpty()
                locationAccuracy = rec.locationAccuracy
                locationLabel = rec.locationLabel.orEmpty()
                incidentTimestamp = rec.incidentTimestamp
                notes = rec.notes.orEmpty()
            }
            loaded = true
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    BackHandler {
        if (settings.editorLayoutMode == EditorLayoutMode.DRAWER && drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            onNavigateBack()
        }
    }

    fun fetchLocationNow() {
        scope.launch {
            fetchingLocation = true
            locationIsError = false
            locationStatus = if (strings.isEnglish) "Acquiring GPS location..." else "در حال دریافت موقعیت جغرافیایی..."
            when (val res = viewModel.captureCurrentLocation()) {
                is LocationFetchResult.Success -> {
                    val loc = res.location
                    latitudeText = "%.6f".format(loc.latitude)
                    longitudeText = "%.6f".format(loc.longitude)
                    locationAccuracy = loc.accuracy
                    if (!loc.label.isNullOrBlank()) locationLabel = loc.label
                    incidentTimestamp = System.currentTimeMillis()
                    locationIsError = false
                    locationStatus = if (strings.isEnglish) {
                        "Location captured (${JalaliCalendar.formatDateTimePersian(incidentTimestamp!!)})"
                    } else {
                        "موقعیت ثبت شد (${JalaliCalendar.formatDateTimePersian(incidentTimestamp!!)})"
                    }
                }
                is LocationFetchResult.Error -> {
                    locationIsError = true
                    locationStatus = if (strings.isEnglish) res.messageEn else res.messageFa
                }
            }
            fetchingLocation = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocationNow()
        } else {
            locationIsError = true
            locationStatus = if (strings.isEnglish) {
                "Location permission denied; manual entry still works."
            } else {
                "دسترسی موقعیت مکانی رد شد؛ امکان ورود دستی همچنان فعال است."
            }
        }
    }

    fun saveCurrentForm() {
        val base = existingRecord ?: RecordEntity(operatorName = viewModel.settings.value.operatorName)
        val lat = toEnglishDigits(latitudeText).trim().toDoubleOrNull()
        val lng = toEnglishDigits(longitudeText).trim().toDoubleOrNull()
        val formattedBirth = formatBirthDateParts(birthYear, birthMonth, birthDay)
        val updated = base.copy(
            firstName = firstName.trim().ifBlank { null },
            lastName = lastName.trim().ifBlank { null },
            birthDateJalali = formattedBirth.ifBlank { null },
            nationalCode = toEnglishDigits(nationalCode).trim().ifBlank { null },
            mobileNumber = toEnglishDigits(mobileNumber).trim().ifBlank { null },
            carPlatePart1 = toEnglishDigits(carPart1).trim().ifBlank { null },
            carPlateLetter = carLetter.trim().ifBlank { null },
            carPlatePart2 = toEnglishDigits(carPart2).trim().ifBlank { null },
            carPlateCityCode = toEnglishDigits(carCity).trim().ifBlank { null },
            motoPlateTop = toEnglishDigits(motoTop).trim().ifBlank { null },
            motoPlateBottom = toEnglishDigits(motoBottom).trim().ifBlank { null },
            latitude = lat,
            longitude = lng,
            locationAccuracy = locationAccuracy,
            locationLabel = locationLabel.trim().ifBlank { null },
            incidentTimestamp = incidentTimestamp ?: if (lat != null && lng != null) System.currentTimeMillis() else null,
            notes = notes.trim().ifBlank { null }
        )
        viewModel.saveRecord(updated) { savedId ->
            onSaved(savedId)
        }
    }

    val sections = remember(strings) {
        listOf(
            EditorSectionMeta(0, strings.identitySection, Icons.Default.Person, Color(0xFF007AFF)),
            EditorSectionMeta(1, strings.platesSection, Icons.Default.DirectionsCar, Color(0xFF34C759)),
            EditorSectionMeta(2, strings.locationSection, Icons.Default.LocationOn, Color(0xFFFF9500)),
            EditorSectionMeta(3, strings.notesSection, Icons.Default.Description, Color(0xFFAF52DE))
        )
    }

    @Composable
    fun RenderSectionBody(sectionIndex: Int) {
        when (sectionIndex) {
            0 -> BayganSurface {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((16 * density).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * density).dp)
                ) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text(strings.firstName) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_first_name")
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text(strings.lastName) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_last_name")
                    )
                    BirthDateBoxesInput(
                        year = birthYear,
                        month = birthMonth,
                        day = birthDay,
                        onDatePartsChange = { y, m, d ->
                            birthYear = y
                            birthMonth = m
                            birthDay = d
                        }
                    )
                    val cleanNational = toEnglishDigits(nationalCode).trim()
                    val showNationalHint = cleanNational.length == 10 && !isValidIranianNationalCode(cleanNational)
                    OutlinedTextField(
                        value = nationalCode,
                        onValueChange = { nationalCode = it.take(12) },
                        label = { Text(strings.nationalCode) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        supportingText = if (showNationalHint) {
                            {
                                Text(
                                    if (strings.isEnglish) "Advisory: Check digit does not match standard (saving allowed)"
                                    else "راهنما: رقم کنترلی کد ملی استاندارد نیست (ذخیره همچنان آزاد است)"
                                )
                            }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_national_code")
                    )
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it.take(15) },
                        label = { Text(strings.mobileNumber) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_mobile_number")
                    )
                }
            }

            1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BayganSurface {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BayganSectionIcon(Icons.Default.DirectionsCar, Color(0xFF007AFF), sizeDp = 30.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.carPlateBox, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        CarPlateEditorBox(
                            part1 = carPart1,
                            letter = carLetter,
                            part2 = carPart2,
                            cityCode = carCity,
                            onPart1Change = { carPart1 = it },
                            onLetterChange = { carLetter = it },
                            onPart2Change = { carPart2 = it },
                            onCityCodeChange = { carCity = it }
                        )
                    }
                }
                BayganSurface {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BayganSectionIcon(Icons.Default.TwoWheeler, Color(0xFF5856D6), sizeDp = 30.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.motoPlateBox, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        MotoPlateEditorBox(
                            top = motoTop,
                            bottom = motoBottom,
                            onTopChange = { motoTop = it },
                            onBottomChange = { motoBottom = it }
                        )
                    }
                }
            }

            2 -> BayganSurface {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val fine = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) {
                                fetchLocationNow()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        enabled = !fetchingLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("capture_gps_button")
                    ) {
                        if (fetchingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.MyLocation, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.autoGpsBtn)
                    }

                    if (locationStatus != null) {
                        Text(
                            text = locationStatus!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (locationIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = latitudeText,
                            onValueChange = { latitudeText = it },
                            label = { Text(if (strings.isEnglish) "Latitude" else "عرض جغرافیایی") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = longitudeText,
                            onValueChange = { longitudeText = it },
                            label = { Text(if (strings.isEnglish) "Longitude" else "طول جغرافیایی") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = locationLabel,
                        onValueChange = { locationLabel = it },
                        label = { Text(if (strings.isEnglish) "Place Name / Address" else "عنوان محل / آدرس") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val latVal = toEnglishDigits(latitudeText).toDoubleOrNull()
                    val lngVal = toEnglishDigits(longitudeText).toDoubleOrNull()
                    if (latVal != null && lngVal != null) {
                        FilledTonalButton(
                            onClick = {
                                val geoUri = Uri.parse("geo:$latVal,$lngVal?q=$latVal,$lngVal(${Uri.encode(locationLabel.ifBlank { "Location" })})")
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isEnglish) "View on Map" else "مشاهده روی نقشه")
                        }
                    }
                }
            }

            3 -> BayganSurface {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(strings.notesHint) },
                        minLines = 7,
                        maxLines = 18,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_notes")
                    )
                }
            }
        }
    }

    @Composable
    fun EditorScaffoldContent() {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Text(
                            text = if (existingRecord == null) {
                                strings.newRecord
                            } else {
                                if (strings.isEnglish) "Edit Record" else "ویرایش پرونده"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = if (strings.isEnglish) "Back" else "بازگشت"
                                )
                            }
                            if (settings.editorLayoutMode == EditorLayoutMode.DRAWER) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("editor_drawer_button")
                                ) {
                                    Icon(
                                        Icons.Default.Menu,
                                        contentDescription = if (strings.isEnglish) "Sections Menu" else "منوی بخش‌ها"
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Button(
                            onClick = { saveCurrentForm() },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("save_record_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.save, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        ) { padding ->
            if (!loaded) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (settings.editorLayoutMode == EditorLayoutMode.TABS) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedSection,
                        containerColor = Color.Transparent,
                        edgePadding = 12.dp
                    ) {
                        sections.forEach { sec ->
                            Tab(
                                selected = selectedSection == sec.index,
                                onClick = { selectedSection = sec.index },
                                text = { Text(sec.title) },
                                icon = { Icon(sec.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.testTag("editor_tab_${sec.index}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .verticalScroll(rememberScrollState())
                        .padding((16 * density).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * density).dp)
                ) {
                    // Single top guidance banner (only place mentioning optionality)
                    BayganSurface {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.optionalGuide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    when (settings.editorLayoutMode) {
                        EditorLayoutMode.ACCORDION -> {
                            sections.forEach { sec ->
                                val expanded = sec.index in expandedSections
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BayganSurface(
                                        elevated = expanded,
                                        onClick = {
                                            expandedSections = if (expanded) {
                                                expandedSections - sec.index
                                            } else {
                                                expandedSections + sec.index
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("editor_accordion_${sec.index}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            BayganSectionIcon(sec.icon, sec.badgeColor, sizeDp = 32.dp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = sec.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null
                                            )
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = expanded,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        RenderSectionBody(sec.index)
                                    }
                                }
                            }
                        }

                        EditorLayoutMode.MENU_SELECTOR -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (rowStart in sections.indices step 2) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (offset in 0..1) {
                                            val sec = sections[rowStart + offset]
                                            val isSelected = selectedSection == sec.index
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                    )
                                                    .border(
                                                        width = if (isSelected) 1.4.dp else 0.8.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                        shape = RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable { selectedSection = sec.index }
                                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                                    .testTag("editor_menu_${sec.index}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                BayganSectionIcon(sec.icon, sec.badgeColor, sizeDp = 28.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = sec.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            AnimatedContent(
                                targetState = selectedSection,
                                transitionSpec = {
                                    bayganContentTransform(settings.animationStyle, settings.animationSpeed, !strings.isEnglish)
                                },
                                label = "menu_section_switch"
                            ) { idx ->
                                RenderSectionBody(idx)
                            }
                        }

                        EditorLayoutMode.TREE -> {
                            sections.forEach { sec ->
                                val expanded = sec.index in expandedSections
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (expanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f)
                                            )
                                            .clickable {
                                                expandedSections = if (expanded) expandedSections - sec.index else expandedSections + sec.index
                                            }
                                            .padding(horizontal = 12.dp, vertical = 12.dp)
                                            .testTag("editor_tree_${sec.index}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.SubdirectoryArrowLeft,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        BayganSectionIcon(sec.icon, sec.badgeColor, sizeDp = 28.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = sec.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null
                                        )
                                    }
                                    AnimatedVisibility(visible = expanded) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = 14.dp)
                                                    .width(2.dp)
                                                    .height(220.dp)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                            )
                                            Box(modifier = Modifier.weight(1f)) {
                                                RenderSectionBody(sec.index)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EditorLayoutMode.DRAWER -> {
                            FilledTonalButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${sections[selectedSection].title} ▾")
                            }
                            AnimatedContent(
                                targetState = selectedSection,
                                transitionSpec = {
                                    bayganContentTransform(settings.animationStyle, settings.animationSpeed, !strings.isEnglish)
                                },
                                label = "drawer_section_switch"
                            ) { idx ->
                                RenderSectionBody(idx)
                            }
                        }

                        EditorLayoutMode.TABS -> {
                            AnimatedContent(
                                targetState = selectedSection,
                                transitionSpec = {
                                    bayganContentTransform(settings.animationStyle, settings.animationSpeed, !strings.isEnglish)
                                },
                                label = "tab_section_switch"
                            ) { idx ->
                                RenderSectionBody(idx)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (settings.editorLayoutMode == EditorLayoutMode.DRAWER) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Text(
                        text = if (strings.isEnglish) "Form Sections" else "بخش‌های فرم ثبت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                    sections.forEach { sec ->
                        NavigationDrawerItem(
                            selected = selectedSection == sec.index,
                            onClick = {
                                selectedSection = sec.index
                                scope.launch { drawerState.close() }
                            },
                            icon = { BayganSectionIcon(sec.icon, sec.badgeColor, sizeDp = 28.dp) },
                            label = { Text(sec.title) },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        ) {
            EditorScaffoldContent()
        }
    } else {
        EditorScaffoldContent()
    }
}

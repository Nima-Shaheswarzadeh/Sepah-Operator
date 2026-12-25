package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.LockMode
import com.example.design.components.BayganNavItem
import com.example.design.components.BayganNavigationBar
import com.example.design.preview.OpticalTestLabScreen
import com.example.design.preview.RealSandboxPreviewScreen
import com.example.engine.HapticEngine
import com.example.engine.MotionEngine
import com.example.engine.NavBarVariant
import com.example.engine.NavPlacement
import com.example.engine.PerformanceMonitor
import com.example.security.SecurityHelper
import com.example.ui.components.AppLockScreen
import com.example.ui.components.DynamicAppBackdrop
import com.example.ui.components.SplashIntroOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.RecordDetailScreen
import com.example.ui.screens.RecordEditorScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SyncHubScreen
import com.example.ui.theme.BayganTheme
import com.example.ui.theme.LocalAppStrings
import com.example.viewmodel.BayganViewModel
import kotlinx.serialization.Serializable

@Serializable
object MainTabsRoute

@Serializable
data class RecordEditorRoute(val recordId: Long? = null)

@Serializable
data class RecordDetailRoute(val recordId: Long)

@Serializable
object SyncHubRoute

@Serializable
object StatsRoute

@Serializable
object MapRoute

@Serializable
object OpticalTestLabRoute

@Serializable
object SandboxPreviewRoute

private data class NavTabItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : FragmentActivity() {

    override fun onResume() {
        super.onResume()
        PerformanceMonitor.setAppForeground(true)
    }

    override fun onPause() {
        super.onPause()
        PerformanceMonitor.setAppForeground(false)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val viewModel: BayganViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val ultimateProfile by viewModel.ultimateProfile.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            var showSplash by rememberSaveable { mutableStateOf(settings.showSplashAnimation) }

            BayganTheme(settings = settings, ultimateProfile = ultimateProfile) {
                DynamicAppBackdrop {
                    if (!isUnlocked && settings.lockMode != LockMode.NONE) {
                        val biometricAvailable = remember { SecurityHelper.isBiometricAvailable(this@MainActivity) }
                        AppLockScreen(
                            lockMode = settings.lockMode,
                            hasPin = settings.pinHash.isNotBlank(),
                            biometricAvailable = biometricAvailable,
                            onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                            onRequestBiometric = {
                                SecurityHelper.showBiometricPrompt(
                                    activity = this@MainActivity,
                                    onSuccess = { viewModel.unlockApp() },
                                    onError = { /* User can retry or use PIN */ }
                                )
                            },
                            onUnlocked = { viewModel.unlockApp() }
                        )
                    } else {
                        BayganAppRoot(
                            viewModel = viewModel,
                            widthSizeClass = windowSizeClass.widthSizeClass
                        )
                    }

                    SplashIntroOverlay(
                        visible = showSplash,
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BayganAppRoot(
    viewModel: BayganViewModel,
    widthSizeClass: WindowWidthSizeClass
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = LocalAppStrings.current
    val view = LocalView.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profile by viewModel.ultimateProfile.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val filteredRecords by viewModel.filteredRecords.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedOperator by viewModel.selectedOperator.collectAsStateWithLifecycle()
    val syncState by viewModel.p2pSyncState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var expandedSelectedRecordId by rememberSaveable { mutableStateOf<Long?>(null) }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTabItem(strings.tabLibrary, Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy, "nav_library"),
            NavTabItem(strings.tabMore, Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz, "nav_more")
        )
    }

    val reducedMotion = profile.accessibility.reducedMotion

    NavHost(
        navController = navController,
        startDestination = MainTabsRoute,
        enterTransition = { MotionEngine.enterTransition(profile.animation, reducedMotion = reducedMotion) },
        exitTransition = { MotionEngine.exitTransition(profile.animation, reducedMotion = reducedMotion) },
        popEnterTransition = { MotionEngine.enterTransition(profile.animation, reducedMotion = reducedMotion) },
        popExitTransition = { MotionEngine.exitTransition(profile.animation, reducedMotion = reducedMotion) }
    ) {
        composable<MainTabsRoute> {
            val useRail = when (profile.layout.navPlacement) {
                NavPlacement.SIDE_RAIL -> true
                NavPlacement.BOTTOM -> false
                NavPlacement.AUTO -> widthSizeClass != WindowWidthSizeClass.Compact
            }
            val isExpanded = widthSizeClass == WindowWidthSizeClass.Expanded

            val selectTab: (Int) -> Unit = { idx ->
                HapticEngine.perform(view, profile.haptics, HapticEngine.HapticEvent.TAB_SWITCH)
                activeTab = idx
            }

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            actionIconContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        title = {
                            Text(
                                text = navItems[activeTab].title,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        BayganNavigationBar(
                            items = navItems.map { BayganNavItem(it.title, it.selectedIcon, it.unselectedIcon, it.tag) },
                            activeTab = activeTab,
                            variant = profile.components.navDockVariant,
                            onSelect = selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = Color.Transparent) {
                            navItems.forEachIndexed { idx, item ->
                                NavigationRailItem(
                                    selected = activeTab == idx,
                                    onClick = { selectTab(idx) },
                                    icon = {
                                        Icon(
                                            if (activeTab == idx) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    },
                                    label = { Text(item.title) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                        VerticalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }

                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            MotionEngine.contentTransform(
                                cfg = profile.animation,
                                preset = profile.animation.tabSwitch,
                                isRtl = !strings.isEnglish,
                                reducedMotion = reducedMotion
                            )
                        },
                        label = "tab_switch",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) { tab ->
                        when (tab) {
                            0 -> HomeScreen(
                                records = allRecords,
                                settings = settings,
                                onCreateRecord = { navController.navigate(RecordEditorRoute(null)) },
                                onOpenRecord = { id -> navController.navigate(RecordDetailRoute(id)) },
                                onOpenLibrary = { selectTab(1) }
                            )

                            1 -> {
                                if (isExpanded) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            LibraryScreen(
                                                records = filteredRecords,
                                                allRecords = allRecords,
                                                settings = settings,
                                                searchQuery = searchQuery,
                                                selectedCategory = selectedCategory,
                                                selectedOperator = selectedOperator,
                                                viewModel = viewModel,
                                                onOpenRecord = { expandedSelectedRecordId = it }
                                            )
                                        }
                                        VerticalDivider(thickness = 0.8.dp)
                                        Box(modifier = Modifier.weight(1f)) {
                                            val detailId = expandedSelectedRecordId ?: filteredRecords.firstOrNull()?.id
                                            if (detailId != null) {
                                                RecordDetailScreen(
                                                    recordId = detailId,
                                                    viewModel = viewModel,
                                                    showBackButton = false,
                                                    onNavigateBack = {},
                                                    onEditRecord = { navController.navigate(RecordEditorRoute(it)) },
                                                    onDeleted = { expandedSelectedRecordId = null }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    LibraryScreen(
                                        records = filteredRecords,
                                        allRecords = allRecords,
                                        settings = settings,
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedCategory,
                                        selectedOperator = selectedOperator,
                                        viewModel = viewModel,
                                        onOpenRecord = { id -> navController.navigate(RecordDetailRoute(id)) }
                                    )
                                }
                            }

                            else -> MoreScreen(
                                settings = settings,
                                viewModel = viewModel,
                                onOpenStats = { navController.navigate(StatsRoute) },
                                onOpenMap = { navController.navigate(MapRoute) },
                                onOpenSyncHub = { navController.navigate(SyncHubRoute) },
                                onOpenOpticalLab = { navController.navigate(OpticalTestLabRoute) },
                                onOpenSandboxPreview = { navController.navigate(SandboxPreviewRoute) }
                            )
                        }
                    }
                }
            }
        }

        composable<RecordEditorRoute> { backStack ->
            val args = backStack.toRoute<RecordEditorRoute>()
            RecordEditorScreen(
                recordId = args.recordId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaved = { savedId ->
                    navController.popBackStack()
                    navController.navigate(RecordDetailRoute(savedId))
                }
            )
        }

        composable<RecordDetailRoute> { backStack ->
            val args = backStack.toRoute<RecordDetailRoute>()
            RecordDetailScreen(
                recordId = args.recordId,
                viewModel = viewModel,
                showBackButton = true,
                onNavigateBack = { navController.popBackStack() },
                onEditRecord = { id -> navController.navigate(RecordEditorRoute(id)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable<SyncHubRoute> {
            SyncHubScreen(
                syncState = syncState,
                settings = settings,
                recordCount = allRecords.size,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<StatsRoute> {
            StatsScreen(
                records = allRecords,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<MapRoute> {
            MapScreen(
                records = allRecords,
                onOpenRecord = { id -> navController.navigate(RecordDetailRoute(id)) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<OpticalTestLabRoute> {
            OpticalTestLabScreen(
                activeProfile = profile,
                onSaveGlassConfig = { updatedGlass ->
                    viewModel.applyUltimateProfile(profile.copy(liquidGlass = updatedGlass))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<SandboxPreviewRoute> {
            RealSandboxPreviewScreen(
                originalProfile = profile,
                settings = settings,
                onApplyProfile = { updated -> viewModel.applyUltimateProfile(updated) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun StyledBottomBar(
    items: List<NavTabItem>,
    activeTab: Int,
    variant: NavBarVariant,
    materialKind: com.example.engine.SurfaceMaterialKind,
    glassOpacity: Float,
    onSelect: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val opticalBorder = when (materialKind) {
        com.example.engine.SurfaceMaterialKind.GLASS_HQ_PRISM ->
            Brush.linearGradient(listOf(Color.White.copy(0.90f), Color(0xFF22D3EE).copy(0.85f), Color(0xFFEC4899).copy(0.80f)))
        com.example.engine.SurfaceMaterialKind.VITRO_SHADER ->
            Brush.linearGradient(listOf(Color(0xFF38BDF8).copy(0.90f), Color(0xFF818CF8).copy(0.80f), Color(0xFFC084FC).copy(0.85f)))
        com.example.engine.SurfaceMaterialKind.LIQUID_GL_LENS,
        com.example.engine.SurfaceMaterialKind.CRYSTAL,
        com.example.engine.SurfaceMaterialKind.ANDROID_LIQUID_OPTICS,
        com.example.engine.SurfaceMaterialKind.LIQUID_GLASS ->
            Brush.linearGradient(listOf(Color.White.copy(0.82f), colors.primary.copy(0.55f), colors.secondary.copy(0.45f)))
        com.example.engine.SurfaceMaterialKind.TITANIUM ->
            Brush.verticalGradient(listOf(Color.White.copy(0.45f), colors.outline.copy(0.65f)))
        com.example.engine.SurfaceMaterialKind.NULL_MINIMAL ->
            Brush.verticalGradient(listOf(colors.outlineVariant, colors.outlineVariant))
        else ->
            Brush.linearGradient(listOf(Color.White.copy(0.55f), colors.primary.copy(0.35f)))
    }
    when (variant) {
        NavBarVariant.FLOATING_GLASS_PILL -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(32.dp), ambientColor = colors.primary.copy(0.28f))
                        .clip(RoundedCornerShape(32.dp))
                        .background(colors.surface.copy(alpha = glassOpacity.coerceIn(0.68f, 0.95f)))
                        .border(
                            width = if (materialKind == com.example.engine.SurfaceMaterialKind.VITRO_SHADER ||
                                materialKind == com.example.engine.SurfaceMaterialKind.GLASS_HQ_PRISM) 1.4.dp else 1.dp,
                            brush = opticalBorder,
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { idx, item ->
                        val selected = idx == activeTab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (selected) colors.primaryContainer.copy(alpha = 0.85f) else Color.Transparent)
                                .clickable { onSelect(idx) }
                                .padding(vertical = 8.dp)
                                .testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                item.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        NavBarVariant.HUD_DOCK -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.surface.copy(alpha = 0.94f))
                        .border(1.2.dp, colors.primary.copy(0.75f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    items.forEachIndexed { idx, item ->
                        val selected = idx == activeTab
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (selected) colors.primary.copy(0.18f) else Color.Transparent)
                                .clickable { onSelect(idx) }
                                .padding(vertical = 10.dp)
                                .testTag(item.tag),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = if (selected) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        NavBarVariant.MINIMAL_FLAT -> {
            NavigationBar(
                containerColor = colors.surface.copy(alpha = if (materialKind == com.example.engine.SurfaceMaterialKind.NULL_MINIMAL) 1f else 0.94f),
                tonalElevation = 0.dp
            ) {
                items.forEachIndexed { idx, item ->
                    NavigationBarItem(
                        selected = activeTab == idx,
                        onClick = { onSelect(idx) },
                        icon = { Icon(if (activeTab == idx) item.selectedIcon else item.unselectedIcon, contentDescription = item.title) },
                        label = { Text(item.title, maxLines = 1) },
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }

        NavBarVariant.MATERIAL_BAR -> {
            NavigationBar(containerColor = colors.surfaceContainer.copy(alpha = 0.90f)) {
                items.forEachIndexed { idx, item ->
                    NavigationBarItem(
                        selected = activeTab == idx,
                        onClick = { onSelect(idx) },
                        icon = { Icon(if (activeTab == idx) item.selectedIcon else item.unselectedIcon, contentDescription = item.title) },
                        label = { Text(item.title, maxLines = 1) },
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }
    }
}

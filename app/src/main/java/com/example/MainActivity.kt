package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.local.GlassStyle
import com.example.data.local.LockMode
import com.example.security.SecurityHelper
import com.example.ui.components.AppLockScreen
import com.example.ui.components.DynamicAppBackdrop
import com.example.ui.components.SplashIntroOverlay
import com.example.ui.components.bayganContentTransform
import com.example.ui.components.bayganEnterTransition
import com.example.ui.components.bayganExitTransition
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

private data class NavTabItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : FragmentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val viewModel: BayganViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            var showSplash by rememberSaveable { mutableStateOf(settings.showSplashAnimation) }

            BayganTheme(settings = settings) {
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

    val settings by viewModel.settings.collectAsStateWithLifecycle()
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

    NavHost(
        navController = navController,
        startDestination = MainTabsRoute,
        enterTransition = { bayganEnterTransition(settings.animationStyle, settings.animationSpeed) },
        exitTransition = { bayganExitTransition(settings.animationStyle, settings.animationSpeed) },
        popEnterTransition = { bayganEnterTransition(settings.animationStyle, settings.animationSpeed) },
        popExitTransition = { bayganExitTransition(settings.animationStyle, settings.animationSpeed) }
    ) {
        composable<MainTabsRoute> {
            val useRail = widthSizeClass != WindowWidthSizeClass.Compact
            val isExpanded = widthSizeClass == WindowWidthSizeClass.Expanded

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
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
                        val barBg = when (settings.glassStyle) {
                            GlassStyle.IOS_CUPERTINO -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                            GlassStyle.GOOGLE_SYSTEM -> MaterialTheme.colorScheme.surfaceContainer
                            else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f)
                        }
                        NavigationBar(containerColor = barBg) {
                            navItems.forEachIndexed { idx, item ->
                                NavigationBarItem(
                                    selected = activeTab == idx,
                                    onClick = { activeTab = idx },
                                    icon = {
                                        Icon(
                                            if (activeTab == idx) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    },
                                    label = { Text(item.title, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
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
                                    onClick = { activeTab = idx },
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
                            bayganContentTransform(settings.animationStyle, settings.animationSpeed, !strings.isEnglish)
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
                                onOpenLibrary = { activeTab = 1 }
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
                                onOpenSyncHub = { navController.navigate(SyncHubRoute) }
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
    }
}

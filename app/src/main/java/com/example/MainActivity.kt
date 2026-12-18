package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AnalyzedOrder
import com.example.model.AppLanguage
import com.example.model.PlatformType
import com.example.ui.RiderViewModel
import com.example.ui.components.CompleteOrderDialog
import com.example.ui.components.ManualRideEntryDialog
import com.example.ui.screens.CompareOrdersScreen
import com.example.ui.screens.EarningsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveOrdersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.stringsFor
import com.example.ui.theme.RiderManagementTheme
import com.example.util.LaunchResult
import com.example.util.MapsLauncher
import com.example.util.PlatformLauncher
import com.example.util.ReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class RiderRoute(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : RiderRoute("home", Icons.Filled.Home, Icons.Outlined.Home)
    data object LiveOrders : RiderRoute(
        "live_orders",
        Icons.Filled.NotificationsActive,
        Icons.Outlined.NotificationsActive
    )
    data object CompareOrders : RiderRoute(
        "compare_orders",
        Icons.AutoMirrored.Filled.CompareArrows,
        Icons.AutoMirrored.Filled.CompareArrows
    )
    data object Earnings : RiderRoute(
        "earnings",
        Icons.Filled.AccountBalanceWallet,
        Icons.Outlined.AccountBalanceWallet
    )
    data object History : RiderRoute("history", Icons.Filled.History, Icons.Outlined.History)
    data object Settings : RiderRoute("settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RiderManagementRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderManagementRoot(
    viewModel: RiderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    var pendingMissingApp by remember { mutableStateOf<LaunchResult.AppNotInstalled?>(null) }
    var orderToComplete by remember { mutableStateOf<AnalyzedOrder?>(null) }
    var showManualRideDialog by remember { mutableStateOf(false) }
    var pendingExportOrders by remember { mutableStateOf<List<AnalyzedOrder>>(emptyList()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val postNotificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshSystemPermissions()
        scope.launch {
            snackbarHostState.showSnackbar(
                if (granted) strings.notifPermissionGranted else strings.notifPermissionBtn
            )
        }
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            ReportExporter.writePdfReport(pendingExportOrders, out)
                        }
                    }
                }
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) "PDF report saved successfully"
                    else "Failed to save PDF report"
                )
            }
        }
    }

    val createExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            ReportExporter.writeExcelXlsxReport(pendingExportOrders, out)
                        }
                    }
                }
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) "Excel (.xlsx) report saved successfully"
                    else "Failed to save Excel report"
                )
            }
        }
    }

    val requestPostNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            postNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshSystemPermissions()
        }
    }

    val handleOpenPlatform: (PlatformType) -> Unit = { platform ->
        when (val res = viewModel.openPlatform(platform)) {
            is LaunchResult.OpenedApp, is LaunchResult.OpenedDeepLink -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "${platform.displayName}: ${strings.manualAcceptReminder}"
                    )
                }
            }
            is LaunchResult.AppNotInstalled -> {
                pendingMissingApp = res
            }
        }
    }

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val bottomDestinations = remember(strings) {
        listOf(
            RiderRoute.Home to strings.navHome,
            RiderRoute.LiveOrders to strings.navLiveOrders,
            RiderRoute.CompareOrders to strings.navCompare,
            RiderRoute.Earnings to strings.navEarnings,
            RiderRoute.History to strings.navHistory
        )
    }

    val allRailDestinations = remember(bottomDestinations, strings) {
        bottomDestinations + (RiderRoute.Settings to strings.navSettings)
    }

    RiderManagementTheme(themeMode = state.themeMode) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        actions = {
                            TextButton(
                                onClick = {
                                    val nextLang = if (state.language == AppLanguage.ENGLISH) {
                                        AppLanguage.HINDI
                                    } else {
                                        AppLanguage.ENGLISH
                                    }
                                    viewModel.setLanguage(nextLang)
                                },
                                modifier = Modifier.testTag("top_language_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = strings.languageLabel,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (state.language == AppLanguage.ENGLISH) "हिन्दी" else "EN",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!useRail) {
                                IconButton(
                                    onClick = { navigateToRoute(RiderRoute.Settings.route) },
                                    modifier = Modifier.testTag("top_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = strings.navSettings
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            bottomDestinations.forEach { (dest, label) ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == dest.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(dest.route) },
                                    modifier = Modifier.testTag("nav_${dest.route}"),
                                    icon = {
                                        val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
                                        if (dest == RiderRoute.LiveOrders && state.liveOrders.isNotEmpty()) {
                                            BadgedBox(
                                                badge = {
                                                    Badge { Text(state.liveOrders.size.toString()) }
                                                }
                                            ) {
                                                Icon(icon, contentDescription = label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = label)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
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
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            allRailDestinations.forEach { (dest, label) ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == dest.route
                                } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(dest.route) },
                                    icon = {
                                        val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
                                        Icon(icon, contentDescription = label)
                                    },
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = RiderRoute.Home.route
                        ) {
                            composable(RiderRoute.Home.route) {
                                HomeScreen(
                                    state = state,
                                    strings = strings,
                                    onEnableNotificationAccess = {
                                        PlatformLauncher.openNotificationListenerSettings(context)
                                    },
                                    onRequestPostNotificationPermission = requestPostNotifications,
                                    onOpenPlatform = handleOpenPlatform,
                                    onOpenPlayStore = { pkg -> viewModel.openPlayStore(pkg) },
                                    onViewAllLiveOrders = {
                                        navigateToRoute(RiderRoute.LiveOrders.route)
                                    },
                                    onOpenSettings = {
                                        navigateToRoute(RiderRoute.Settings.route)
                                    },
                                    onNavigateRoute = { order ->
                                        MapsLauncher.openRoute(
                                            context,
                                            order.pickupLocation,
                                            order.dropLocation
                                        )
                                    },
                                    onNavigatePickup = { order ->
                                        order.pickupLocation?.let {
                                            MapsLauncher.navigateToLocation(context, it)
                                        }
                                    },
                                    onNavigateDrop = { order ->
                                        order.dropLocation?.let {
                                            MapsLauncher.navigateToLocation(context, it)
                                        }
                                    },
                                    onCompleteOrder = { order -> orderToComplete = order },
                                    onSkipOrder = { order -> viewModel.markOrderSkipped(order.id) }
                                )
                            }

                            composable(RiderRoute.LiveOrders.route) {
                                LiveOrdersScreen(
                                    state = state,
                                    strings = strings,
                                    onSortChanged = { viewModel.setSortOption(it) },
                                    onEnableNotificationAccess = {
                                        PlatformLauncher.openNotificationListenerSettings(context)
                                    },
                                    onOpenPlatform = handleOpenPlatform,
                                    onNavigateRoute = { order ->
                                        MapsLauncher.openRoute(
                                            context,
                                            order.pickupLocation,
                                            order.dropLocation
                                        )
                                    },
                                    onNavigatePickup = { order ->
                                        order.pickupLocation?.let {
                                            MapsLauncher.navigateToLocation(context, it)
                                        }
                                    },
                                    onNavigateDrop = { order ->
                                        order.dropLocation?.let {
                                            MapsLauncher.navigateToLocation(context, it)
                                        }
                                    },
                                    onCompleteOrder = { order -> orderToComplete = order },
                                    onSkipOrder = { order -> viewModel.markOrderSkipped(order.id) },
                                    onClearLiveOrders = { viewModel.clearLiveOrders() }
                                )
                            }

                            composable(RiderRoute.CompareOrders.route) {
                                CompareOrdersScreen(
                                    state = state,
                                    strings = strings,
                                    onSelectPair = { a, b -> viewModel.setComparePair(a, b) },
                                    onOpenPlatform = handleOpenPlatform
                                )
                            }

                            composable(RiderRoute.Earnings.route) {
                                EarningsScreen(
                                    state = state,
                                    strings = strings,
                                    onOpenManualRideDialog = { showManualRideDialog = true },
                                    onEditTargetsClick = {
                                        navigateToRoute(RiderRoute.Settings.route)
                                    }
                                )
                            }

                            composable(RiderRoute.History.route) {
                                HistoryScreen(
                                    state = state,
                                    strings = strings,
                                    onExportPdf = { orders ->
                                        pendingExportOrders = orders
                                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
                                            .format(Date())
                                        createPdfLauncher.launch("RiderReport_$stamp.pdf")
                                    },
                                    onExportExcel = { orders ->
                                        pendingExportOrders = orders
                                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
                                            .format(Date())
                                        createExcelLauncher.launch("RiderReport_$stamp.xlsx")
                                    },
                                    onSharePdf = { orders ->
                                        scope.launch {
                                            val shareIntent = withContext(Dispatchers.IO) {
                                                ReportExporter.shareExportedFile(context, orders, isPdf = true)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "Share PDF Report")
                                            )
                                        }
                                    },
                                    onShareExcel = { orders ->
                                        scope.launch {
                                            val shareIntent = withContext(Dispatchers.IO) {
                                                ReportExporter.shareExportedFile(context, orders, isPdf = false)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "Share Excel Report")
                                            )
                                        }
                                    },
                                    onDeleteOrder = { id -> viewModel.deleteOrder(id) }
                                )
                            }

                            composable(RiderRoute.Settings.route) {
                                SettingsScreen(
                                    state = state,
                                    strings = strings,
                                    onSaveVehicleConfig = { viewModel.saveVehicleConfig(it) },
                                    onSaveAlertConfig = { viewModel.saveAlertConfig(it) },
                                    onTestAlertSound = { viewModel.triggerTestGreenAlert() },
                                    onChangeLanguage = { viewModel.setLanguage(it) },
                                    onChangeThemeMode = { viewModel.setThemeMode(it) },
                                    onEnableNotificationAccess = {
                                        PlatformLauncher.openNotificationListenerSettings(context)
                                    },
                                    onRequestPostNotificationPermission = requestPostNotifications,
                                    onShowSavedMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Missing Platform App Fallback Dialog
        pendingMissingApp?.let { missing ->
            AlertDialog(
                onDismissRequest = { pendingMissingApp = null },
                title = { Text("${missing.platform.displayName} ${strings.notInstalled}") },
                text = { Text(strings.manualAcceptReminder) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.openPlayStore(missing.storePackage)
                            pendingMissingApp = null
                        }
                    ) {
                        Text(strings.installPlayStore)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingMissingApp = null }) {
                        Text(strings.skipOrder)
                    }
                }
            )
        }

        // Order Completion Dialog (allows filling missing fields on partial notifications)
        orderToComplete?.let { order ->
            CompleteOrderDialog(
                order = order,
                strings = strings,
                onDismiss = { orderToComplete = null },
                onConfirm = { payment, dist, mins ->
                    viewModel.markOrderCompleted(
                        orderId = order.id,
                        overridePayment = payment,
                        overrideDistanceKm = dist,
                        overrideMinutes = mins
                    )
                    orderToComplete = null
                }
            )
        }

        // Manual Completed Ride Entry Dialog
        if (showManualRideDialog) {
            ManualRideEntryDialog(
                strings = strings,
                onDismiss = { showManualRideDialog = false },
                onConfirm = { platform, payment, dist, mins, pickup, drop ->
                    viewModel.addManualCompletedRide(
                        platform = platform,
                        payment = payment,
                        totalDistanceKm = dist,
                        estimatedMinutes = mins,
                        pickupLocation = pickup,
                        dropLocation = drop
                    )
                    showManualRideDialog = false
                }
            )
        }
    }
}

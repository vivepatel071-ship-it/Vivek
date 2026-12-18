package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RiderManagementApp
import com.example.domain.ProfitCalculator
import com.example.model.AlertConfig
import com.example.model.AnalyzedOrder
import com.example.model.AppLanguage
import com.example.model.EarningsSummary
import com.example.model.LiveSortOption
import com.example.model.PlatformConnectionStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.model.ThemeMode
import com.example.model.VehicleConfig
import com.example.service.OrderAlertNotifier
import com.example.service.OrderMonitorForegroundService
import com.example.util.LaunchResult
import com.example.util.PlatformLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RiderUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val vehicleConfig: VehicleConfig = VehicleConfig(),
    val alertConfig: AlertConfig = AlertConfig(),
    val liveOrders: List<AnalyzedOrder> = emptyList(),
    val historyOrders: List<AnalyzedOrder> = emptyList(),
    val allOrders: List<AnalyzedOrder> = emptyList(),
    val earningsSummary: EarningsSummary = EarningsSummary(),
    val platformStatuses: List<PlatformConnectionStatus> = emptyList(),
    val notificationAccessEnabled: Boolean = false,
    val postNotificationsGranted: Boolean = true,
    val sortOption: LiveSortOption = LiveSortOption.BEST_PROFIT,
    val selectedCompareIds: Pair<Long?, Long?> = null to null
)

class RiderViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RiderManagementApp
    private val orderRepo = app.container.orderRepository
    private val prefsRepo = app.container.preferencesRepository

    private val notificationAccessFlow = MutableStateFlow(
        PlatformLauncher.isNotificationAccessEnabled(application)
    )
    private val postPermissionFlow = MutableStateFlow(
        PlatformLauncher.isPostNotificationsGranted(application)
    )
    private val sortOptionFlow = MutableStateFlow(LiveSortOption.BEST_PROFIT)
    private val compareIdsFlow = MutableStateFlow<Pair<Long?, Long?>>(null to null)
    private val refreshTickFlow = MutableStateFlow(0L)

    val uiState: StateFlow<RiderUiState> = combine(
        prefsRepo.appLanguage,
        prefsRepo.themeMode,
        prefsRepo.vehicleConfig,
        prefsRepo.alertConfig,
        orderRepo.liveOrders,
        orderRepo.historyOrders,
        orderRepo.allOrders,
        notificationAccessFlow,
        postPermissionFlow,
        sortOptionFlow,
        compareIdsFlow,
        refreshTickFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val language = values[0] as AppLanguage
        val themeMode = values[1] as ThemeMode
        val vehicleConfig = values[2] as VehicleConfig
        val alertConfig = values[3] as AlertConfig
        @Suppress("UNCHECKED_CAST")
        val rawLive = values[4] as List<AnalyzedOrder>
        @Suppress("UNCHECKED_CAST")
        val history = values[5] as List<AnalyzedOrder>
        @Suppress("UNCHECKED_CAST")
        val all = values[6] as List<AnalyzedOrder>
        val notifAccess = values[7] as Boolean
        val postGranted = values[8] as Boolean
        val sortOption = values[9] as LiveSortOption
        @Suppress("UNCHECKED_CAST")
        val compareIds = values[10] as Pair<Long?, Long?>

        val sortedLive = sortOrders(rawLive, sortOption)
        val summary = ProfitCalculator.computeEarningsSummary(all)
        val platformStatuses = PlatformType.entries.map { platform ->
            val pkg = PlatformLauncher.findInstalledPackage(application, platform)
            val platformOrders = all.filter { it.platform == platform }
            PlatformConnectionStatus(
                platform = platform,
                isInstalled = pkg != null,
                installedPackage = pkg,
                detectedOrderCount = platformOrders.size,
                lastDetectedMillis = platformOrders.maxOfOrNull { it.detectedAtMillis }
            )
        }

        RiderUiState(
            language = language,
            themeMode = themeMode,
            vehicleConfig = vehicleConfig,
            alertConfig = alertConfig,
            liveOrders = sortedLive,
            historyOrders = history,
            allOrders = all,
            earningsSummary = summary,
            platformStatuses = platformStatuses,
            notificationAccessEnabled = notifAccess,
            postNotificationsGranted = postGranted,
            sortOption = sortOption,
            selectedCompareIds = compareIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RiderUiState()
    )

    fun refreshSystemPermissions() {
        val ctx = getApplication<Application>()
        notificationAccessFlow.value = PlatformLauncher.isNotificationAccessEnabled(ctx)
        postPermissionFlow.value = PlatformLauncher.isPostNotificationsGranted(ctx)
        refreshTickFlow.value = System.currentTimeMillis()
    }

    fun setSortOption(option: LiveSortOption) {
        sortOptionFlow.value = option
    }

    fun setComparePair(firstId: Long?, secondId: Long?) {
        compareIdsFlow.value = firstId to secondId
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun saveVehicleConfig(config: VehicleConfig) {
        viewModelScope.launch {
            prefsRepo.saveVehicleConfig(config)
            orderRepo.recalculateLiveOrders()
        }
    }

    fun saveAlertConfig(config: AlertConfig) {
        viewModelScope.launch {
            prefsRepo.saveAlertConfig(config)
            val ctx = getApplication<Application>()
            if (config.backgroundMonitoringEnabled) {
                OrderMonitorForegroundService.start(ctx)
            } else {
                OrderMonitorForegroundService.stop(ctx)
            }
        }
    }

    fun triggerTestGreenAlert() {
        val ctx = getApplication<Application>()
        val state = uiState.value
        OrderAlertNotifier.triggerTestAlert(
            context = ctx,
            tier = RecommendationTier.GREEN,
            alertConfig = state.alertConfig,
            language = state.language
        )
    }

    fun openPlatform(platform: PlatformType): LaunchResult {
        return PlatformLauncher.openPlatformApp(getApplication(), platform)
    }

    fun openPlayStore(storePackage: String) {
        PlatformLauncher.openPlayStoreForPlatform(getApplication(), storePackage)
    }

    fun markOrderCompleted(
        orderId: Long,
        overridePayment: Double? = null,
        overrideDistanceKm: Double? = null,
        overrideMinutes: Int? = null
    ) {
        viewModelScope.launch {
            orderRepo.markOrderCompleted(
                orderId = orderId,
                overridePayment = overridePayment,
                overrideDistanceKm = overrideDistanceKm,
                overrideMinutes = overrideMinutes
            )
        }
    }

    fun markOrderSkipped(orderId: Long) {
        viewModelScope.launch {
            orderRepo.markOrderSkipped(orderId)
        }
    }

    fun addManualCompletedRide(
        platform: PlatformType,
        payment: Double,
        totalDistanceKm: Double,
        estimatedMinutes: Int,
        pickupLocation: String?,
        dropLocation: String?
    ) {
        viewModelScope.launch {
            orderRepo.addManualCompletedOrder(
                platform = platform,
                payment = payment,
                totalDistanceKm = totalDistanceKm,
                estimatedMinutes = estimatedMinutes,
                pickupLocation = pickupLocation,
                dropLocation = dropLocation
            )
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            orderRepo.deleteOrder(orderId)
        }
    }

    fun clearLiveOrders() {
        viewModelScope.launch {
            orderRepo.clearLiveOrders()
        }
    }

    private fun sortOrders(
        orders: List<AnalyzedOrder>,
        sortOption: LiveSortOption
    ): List<AnalyzedOrder> {
        return when (sortOption) {
            LiveSortOption.BEST_PROFIT -> orders.sortedWith(
                compareBy<AnalyzedOrder> { it.tier.sortWeight }
                    .thenByDescending { it.netProfit ?: Double.MIN_VALUE }
                    .thenByDescending { it.totalPayment ?: Double.MIN_VALUE }
                    .thenByDescending { it.detectedAtMillis }
            )
            LiveSortOption.HIGHEST_FARE -> orders.sortedWith(
                compareByDescending<AnalyzedOrder> { it.totalPayment ?: Double.MIN_VALUE }
                    .thenBy { it.tier.sortWeight }
            )
            LiveSortOption.SHORTEST_DISTANCE -> orders.sortedWith(
                compareBy<AnalyzedOrder> { it.totalDistanceKm ?: Double.MAX_VALUE }
                    .thenBy { it.tier.sortWeight }
            )
            LiveSortOption.NEWEST -> orders.sortedByDescending { it.detectedAtMillis }
        }
    }
}

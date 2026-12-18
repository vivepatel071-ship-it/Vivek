package com.example.data

import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.PreferencesRepository
import com.example.domain.ProfitCalculator
import com.example.model.AnalyzedOrder
import com.example.model.OrderStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.model.VehicleConfig
import com.example.service.ParsedOrderResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class OrderRepository(
    private val orderDao: OrderDao,
    private val preferencesRepository: PreferencesRepository
) {

    val liveOrders: Flow<List<AnalyzedOrder>> = combine(
        orderDao.observeLiveOrders(),
        preferencesRepository.vehicleConfig
    ) { entities, vehicleConfig ->
        entities.map { entity ->
            recomputeWithConfig(entity, vehicleConfig).toDomain()
        }
    }

    val historyOrders: Flow<List<AnalyzedOrder>> = orderDao.observeHistoryOrders()
        .map { list -> list.map { it.toDomain() } }

    val allOrders: Flow<List<AnalyzedOrder>> = orderDao.observeAllOrders()
        .map { list -> list.map { it.toDomain() } }

    suspend fun ingestParsedNotification(
        notificationKey: String,
        parsed: ParsedOrderResult,
        nowMillis: Long = System.currentTimeMillis()
    ): AnalyzedOrder? {
        // Deduplicate identical notifications arriving within 2 minutes
        val duplicate = orderDao.findRecentDuplicate(
            notificationKey = notificationKey,
            sinceMillis = nowMillis - 120_000L
        )
        if (duplicate != null) return null

        val vehicleConfig = preferencesRepository.getVehicleConfigOnce()
        val metrics = ProfitCalculator.calculate(
            totalPayment = parsed.totalPayment,
            totalDistanceKm = parsed.totalDistanceKm,
            estimatedMinutes = parsed.estimatedMinutes,
            vehicleConfig = vehicleConfig
        )

        val entity = OrderEntity(
            notificationKey = notificationKey,
            platform = parsed.platform.name,
            rawTitle = parsed.rawTitle,
            rawBody = parsed.rawBody,
            totalPayment = parsed.totalPayment,
            pickupDistanceKm = parsed.pickupDistanceKm,
            dropDistanceKm = parsed.dropDistanceKm,
            totalDistanceKm = parsed.totalDistanceKm,
            estimatedMinutes = parsed.estimatedMinutes,
            pickupLocation = parsed.pickupLocation,
            dropLocation = parsed.dropLocation,
            fuelCost = metrics.fuelCost,
            netProfit = metrics.netProfit,
            profitPerKm = metrics.profitPerKm,
            profitPerHour = metrics.profitPerHour,
            recommendationTier = metrics.tier.name,
            status = OrderStatus.LIVE.name,
            detectedAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )

        val id = orderDao.insertOrder(entity)
        return entity.copy(id = id).toDomain()
    }

    suspend fun markOrderCompleted(
        orderId: Long,
        overridePayment: Double? = null,
        overrideDistanceKm: Double? = null,
        overrideMinutes: Int? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val existing = orderDao.getOrderById(orderId) ?: return
        val config = preferencesRepository.getVehicleConfigOnce()
        val finalPayment = overridePayment ?: existing.totalPayment
        val finalDistance = overrideDistanceKm ?: existing.totalDistanceKm
        val finalMinutes = overrideMinutes ?: existing.estimatedMinutes
        val metrics = ProfitCalculator.calculate(finalPayment, finalDistance, finalMinutes, config)

        orderDao.updateOrder(
            existing.copy(
                totalPayment = finalPayment,
                totalDistanceKm = finalDistance,
                estimatedMinutes = finalMinutes,
                fuelCost = metrics.fuelCost,
                netProfit = metrics.netProfit,
                profitPerKm = metrics.profitPerKm,
                profitPerHour = metrics.profitPerHour,
                recommendationTier = metrics.tier.name,
                status = OrderStatus.COMPLETED.name,
                updatedAtMillis = nowMillis
            )
        )
    }

    suspend fun markOrderSkipped(orderId: Long, nowMillis: Long = System.currentTimeMillis()) {
        orderDao.updateStatus(orderId, OrderStatus.SKIPPED.name, nowMillis)
    }

    suspend fun addManualCompletedOrder(
        platform: PlatformType,
        payment: Double,
        totalDistanceKm: Double,
        estimatedMinutes: Int,
        pickupLocation: String?,
        dropLocation: String?,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val config = preferencesRepository.getVehicleConfigOnce()
        val metrics = ProfitCalculator.calculate(payment, totalDistanceKm, estimatedMinutes, config)
        val entity = OrderEntity(
            notificationKey = "manual_${nowMillis}_${platform.name}",
            platform = platform.name,
            rawTitle = "${platform.displayName} Completed Ride",
            rawBody = listOfNotNull(pickupLocation, dropLocation).joinToString(" -> "),
            totalPayment = payment,
            pickupDistanceKm = null,
            dropDistanceKm = totalDistanceKm,
            totalDistanceKm = totalDistanceKm,
            estimatedMinutes = estimatedMinutes,
            pickupLocation = pickupLocation?.takeIf { it.isNotBlank() },
            dropLocation = dropLocation?.takeIf { it.isNotBlank() },
            fuelCost = metrics.fuelCost,
            netProfit = metrics.netProfit,
            profitPerKm = metrics.profitPerKm,
            profitPerHour = metrics.profitPerHour,
            recommendationTier = metrics.tier.name,
            status = OrderStatus.COMPLETED.name,
            detectedAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        orderDao.insertOrder(entity)
    }

    suspend fun deleteOrder(orderId: Long) {
        orderDao.deleteById(orderId)
    }

    suspend fun clearLiveOrders() {
        orderDao.clearLiveOrders()
    }

    suspend fun recalculateLiveOrders() {
        val config = preferencesRepository.getVehicleConfigOnce()
        val live = orderDao.getLiveOrdersOnce()
        if (live.isNotEmpty()) {
            orderDao.updateOrders(live.map { recomputeWithConfig(it, config) })
        }
    }

    private fun recomputeWithConfig(entity: OrderEntity, config: VehicleConfig): OrderEntity {
        val metrics = ProfitCalculator.calculate(
            totalPayment = entity.totalPayment,
            totalDistanceKm = entity.totalDistanceKm,
            estimatedMinutes = entity.estimatedMinutes,
            vehicleConfig = config
        )
        return entity.copy(
            fuelCost = metrics.fuelCost,
            netProfit = metrics.netProfit,
            profitPerKm = metrics.profitPerKm,
            profitPerHour = metrics.profitPerHour,
            recommendationTier = metrics.tier.name
        )
    }
}

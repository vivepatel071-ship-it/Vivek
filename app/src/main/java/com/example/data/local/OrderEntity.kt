package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AnalyzedOrder
import com.example.model.OrderStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val notificationKey: String,
    val platform: String,
    val rawTitle: String,
    val rawBody: String,
    val totalPayment: Double?,
    val pickupDistanceKm: Double?,
    val dropDistanceKm: Double?,
    val totalDistanceKm: Double?,
    val estimatedMinutes: Int?,
    val pickupLocation: String?,
    val dropLocation: String?,
    val fuelCost: Double?,
    val netProfit: Double?,
    val profitPerKm: Double?,
    val profitPerHour: Double?,
    val recommendationTier: String,
    val status: String,
    val detectedAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): AnalyzedOrder = AnalyzedOrder(
        id = id,
        notificationKey = notificationKey,
        platform = PlatformType.fromString(platform),
        rawTitle = rawTitle,
        rawBody = rawBody,
        totalPayment = totalPayment,
        pickupDistanceKm = pickupDistanceKm,
        dropDistanceKm = dropDistanceKm,
        totalDistanceKm = totalDistanceKm,
        estimatedMinutes = estimatedMinutes,
        pickupLocation = pickupLocation,
        dropLocation = dropLocation,
        fuelCost = fuelCost,
        netProfit = netProfit,
        profitPerKm = profitPerKm,
        profitPerHour = profitPerHour,
        tier = RecommendationTier.fromString(recommendationTier),
        status = OrderStatus.fromString(status),
        detectedAtMillis = detectedAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

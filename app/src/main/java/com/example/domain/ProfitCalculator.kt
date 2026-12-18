package com.example.domain

import com.example.model.EarningsSummary
import com.example.model.OrderStatus
import com.example.model.PlatformBreakdown
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.model.VehicleConfig
import com.example.model.AnalyzedOrder
import java.util.Calendar
import kotlin.math.roundToInt

data class ProfitMetrics(
    val fuelCost: Double?,
    val netProfit: Double?,
    val profitPerKm: Double?,
    val profitPerHour: Double?,
    val tier: RecommendationTier
)

object ProfitCalculator {

    fun calculate(
        totalPayment: Double?,
        totalDistanceKm: Double?,
        estimatedMinutes: Int?,
        vehicleConfig: VehicleConfig
    ): ProfitMetrics {
        val fuelCost = totalDistanceKm?.let { dist ->
            round2(dist * vehicleConfig.costPerKm)
        }

        val netProfit = if (totalPayment != null && fuelCost != null) {
            round2(totalPayment - fuelCost)
        } else {
            null
        }

        val profitPerKm = if (netProfit != null && totalDistanceKm != null && totalDistanceKm > 0.0) {
            round2(netProfit / totalDistanceKm)
        } else {
            null
        }

        val profitPerHour = if (netProfit != null && estimatedMinutes != null && estimatedMinutes > 0) {
            round2(netProfit / (estimatedMinutes / 60.0))
        } else {
            null
        }

        val tier = evaluateTier(
            totalPayment = totalPayment,
            netProfit = netProfit,
            profitPerKm = profitPerKm,
            profitPerHour = profitPerHour,
            config = vehicleConfig
        )

        return ProfitMetrics(
            fuelCost = fuelCost,
            netProfit = netProfit,
            profitPerKm = profitPerKm,
            profitPerHour = profitPerHour,
            tier = tier
        )
    }

    private fun evaluateTier(
        totalPayment: Double?,
        netProfit: Double?,
        profitPerKm: Double?,
        profitPerHour: Double?,
        config: VehicleConfig
    ): RecommendationTier {
        // Loss-making or explicitly low profit
        if (netProfit != null && netProfit <= 0.0) return RecommendationTier.RED

        // If we have both profit/km and profit/hr metrics
        if (profitPerKm != null && profitPerHour != null) {
            val meetsKm = profitPerKm >= config.minProfitPerKm
            val meetsHr = profitPerHour >= config.minProfitPerHour
            return when {
                meetsKm && meetsHr -> RecommendationTier.GREEN
                profitPerKm >= config.minProfitPerKm * 0.7 ||
                    profitPerHour >= config.minProfitPerHour * 0.7 -> RecommendationTier.YELLOW
                else -> RecommendationTier.RED
            }
        }

        // If only profitPerKm is available
        if (profitPerKm != null) {
            return when {
                profitPerKm >= config.minProfitPerKm -> RecommendationTier.GREEN
                profitPerKm >= config.minProfitPerKm * 0.65 -> RecommendationTier.YELLOW
                else -> RecommendationTier.RED
            }
        }

        // If only profitPerHour is available
        if (profitPerHour != null) {
            return when {
                profitPerHour >= config.minProfitPerHour -> RecommendationTier.GREEN
                profitPerHour >= config.minProfitPerHour * 0.65 -> RecommendationTier.YELLOW
                else -> RecommendationTier.RED
            }
        }

        // Partial notification data with only fare
        if (totalPayment != null) {
            return when {
                totalPayment >= 120.0 -> RecommendationTier.GREEN
                totalPayment >= 45.0 -> RecommendationTier.YELLOW
                else -> RecommendationTier.RED
            }
        }

        return RecommendationTier.YELLOW
    }

    fun computeEarningsSummary(
        allOrders: List<AnalyzedOrder>,
        nowMillis: Long = System.currentTimeMillis()
    ): EarningsSummary {
        val completed = allOrders.filter { it.status == OrderStatus.COMPLETED }

        val startOfDay = startOfDayMillis(nowMillis)
        val startOfWeek = startOfWeekMillis(nowMillis)
        val startOfMonth = startOfMonthMillis(nowMillis)

        var todayGross = 0.0
        var weeklyGross = 0.0
        var monthlyGross = 0.0
        var totalKm = 0.0
        var totalFuel = 0.0
        var totalNet = 0.0

        val platformMap = PlatformType.entries.associateWith { mutableListOf<AnalyzedOrder>() }

        for (order in completed) {
            val gross = order.totalPayment ?: 0.0
            val dist = order.totalDistanceKm ?: 0.0
            val fuel = order.fuelCost ?: 0.0
            val net = order.netProfit ?: (gross - fuel)

            val ts = order.updatedAtMillis
            if (ts >= startOfDay) todayGross += gross
            if (ts >= startOfWeek) weeklyGross += gross
            if (ts >= startOfMonth) monthlyGross += gross

            totalKm += dist
            totalFuel += fuel
            totalNet += net
            platformMap[order.platform]?.add(order)
        }

        val breakdowns = PlatformType.entries.map { platform ->
            val list = platformMap[platform].orEmpty()
            PlatformBreakdown(
                platform = platform,
                completedCount = list.size,
                grossEarnings = round2(list.sumOf { it.totalPayment ?: 0.0 }),
                fuelExpense = round2(list.sumOf { it.fuelCost ?: 0.0 }),
                netProfit = round2(
                    list.sumOf { it.netProfit ?: ((it.totalPayment ?: 0.0) - (it.fuelCost ?: 0.0)) }
                ),
                totalKilometres = round2(list.sumOf { it.totalDistanceKm ?: 0.0 })
            )
        }

        return EarningsSummary(
            todayEarnings = round2(todayGross),
            weeklyEarnings = round2(weeklyGross),
            monthlyEarnings = round2(monthlyGross),
            totalCompletedOrders = completed.size,
            totalKilometres = round2(totalKm),
            totalFuelExpenses = round2(totalFuel),
            totalNetProfit = round2(totalNet),
            platformBreakdowns = breakdowns
        )
    }

    private fun startOfDayMillis(nowMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun startOfWeekMillis(nowMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun startOfMonthMillis(nowMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}

package com.example.model

enum class PlatformType(
    val displayName: String,
    val primaryPackages: List<String>,
    val deepLinkSchemes: List<String>,
    val storePackage: String
) {
    UBER(
        displayName = "Uber",
        primaryPackages = listOf("com.ubercab.driver", "com.ubercab", "com.ubercab.eats"),
        deepLinkSchemes = listOf("uberdriver://", "uber://"),
        storePackage = "com.ubercab.driver"
    ),
    RAPIDO(
        displayName = "Rapido",
        primaryPackages = listOf("com.rapido.rider", "com.rapido.captain", "com.rapido.driver"),
        deepLinkSchemes = listOf("rapido://"),
        storePackage = "com.rapido.rider"
    ),
    PORTER(
        displayName = "Porter",
        primaryPackages = listOf(
            "com.theporter.android.driverapp",
            "in.porter.driver",
            "com.theporter.android.customerapp"
        ),
        deepLinkSchemes = listOf("porter://"),
        storePackage = "com.theporter.android.driverapp"
    );

    companion object {
        fun fromString(value: String?): PlatformType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: UBER
        }
    }
}

enum class VehicleType(
    val defaultFuel: FuelType,
    val defaultMileage: Double,
    val defaultFuelPrice: Double
) {
    BIKE(FuelType.PETROL, 48.0, 105.0),
    SCOOTER(FuelType.PETROL, 42.0, 105.0),
    CAR(FuelType.CNG, 20.0, 88.0),
    EV(FuelType.ELECTRIC, 85.0, 12.0); // 85 km per full charge, ~₹12 per charge unit/cycle

    companion object {
        fun fromString(value: String?): VehicleType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: BIKE
        }
    }
}

enum class FuelType {
    PETROL,
    DIESEL,
    CNG,
    ELECTRIC;

    companion object {
        fun fromString(value: String?): FuelType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PETROL
        }
    }
}

enum class RecommendationTier(val sortWeight: Int) {
    GREEN(0),   // Best profitable order
    YELLOW(1),  // Average order
    RED(2);     // Low-profit or loss-making order

    companion object {
        fun fromString(value: String?): RecommendationTier {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: YELLOW
        }
    }
}

enum class OrderStatus {
    LIVE,
    COMPLETED,
    SKIPPED;

    companion object {
        fun fromString(value: String?): OrderStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: LIVE
        }
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    HINDI("hi");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromString(value: String?): ThemeMode {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
        }
    }
}

enum class LiveSortOption {
    BEST_PROFIT,
    HIGHEST_FARE,
    SHORTEST_DISTANCE,
    NEWEST
}

data class VehicleConfig(
    val vehicleType: VehicleType = VehicleType.BIKE,
    val fuelType: FuelType = FuelType.PETROL,
    val mileageKmPerUnit: Double = 48.0,
    val fuelPricePerUnit: Double = 105.0,
    val minProfitPerKm: Double = 8.0,
    val minProfitPerHour: Double = 150.0,
    val dailyTarget: Double = 1200.0,
    val weeklyTarget: Double = 7500.0,
    val monthlyTarget: Double = 30000.0
) {
    val costPerKm: Double
        get() {
            if (mileageKmPerUnit <= 0.0) return 0.0
            return fuelPricePerUnit / mileageKmPerUnit
        }
}

data class AlertConfig(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val alertOnGreen: Boolean = true,
    val alertOnYellow: Boolean = true,
    val alertOnRed: Boolean = false,
    val backgroundMonitoringEnabled: Boolean = false
)

data class AnalyzedOrder(
    val id: Long,
    val notificationKey: String,
    val platform: PlatformType,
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
    val tier: RecommendationTier,
    val status: OrderStatus,
    val detectedAtMillis: Long,
    val updatedAtMillis: Long
) {
    val isPartialData: Boolean
        get() = totalPayment == null || totalDistanceKm == null || estimatedMinutes == null
}

data class PlatformBreakdown(
    val platform: PlatformType,
    val completedCount: Int,
    val grossEarnings: Double,
    val fuelExpense: Double,
    val netProfit: Double,
    val totalKilometres: Double
)

data class EarningsSummary(
    val todayEarnings: Double = 0.0,
    val weeklyEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val totalCompletedOrders: Int = 0,
    val totalKilometres: Double = 0.0,
    val totalFuelExpenses: Double = 0.0,
    val totalNetProfit: Double = 0.0,
    val platformBreakdowns: List<PlatformBreakdown> = emptyList()
)

data class PlatformConnectionStatus(
    val platform: PlatformType,
    val isInstalled: Boolean,
    val installedPackage: String?,
    val detectedOrderCount: Int,
    val lastDetectedMillis: Long?
)

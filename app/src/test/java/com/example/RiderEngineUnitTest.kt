package com.example

import com.example.domain.ProfitCalculator
import com.example.model.AnalyzedOrder
import com.example.model.FuelType
import com.example.model.OrderStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.model.VehicleConfig
import com.example.model.VehicleType
import com.example.service.OrderNotificationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RiderEngineUnitTest {

    @Test
    fun `parses complete Rapido order notification accurately`() {
        val parsed = OrderNotificationParser.parse(
            packageName = "com.rapido.rider",
            title = "New Bike Ride Request - ₹165",
            body = "Pickup: 1.5 km • Drop: 6.5 km • Est 22 min\nPickup: Indiranagar Metro\nDrop: Koramangala 4th Block"
        )
        assertNotNull(parsed)
        assertEquals(PlatformType.RAPIDO, parsed!!.platform)
        assertEquals(165.0, parsed.totalPayment!!, 0.01)
        assertEquals(1.5, parsed.pickupDistanceKm!!, 0.01)
        assertEquals(6.5, parsed.dropDistanceKm!!, 0.01)
        assertEquals(8.0, parsed.totalDistanceKm!!, 0.01)
        assertEquals(22, parsed.estimatedMinutes)
        assertEquals("Indiranagar Metro", parsed.pickupLocation)
        assertEquals("Koramangala 4th Block", parsed.dropLocation)
    }

    @Test
    fun `parses partial Porter notification without inventing missing fields`() {
        val parsed = OrderNotificationParser.parse(
            packageName = "com.theporter.android.driverapp",
            title = "New Porter Delivery Order",
            body = "Estimated payout Rs. 240 • Pickup: BTM Layout"
        )
        assertNotNull(parsed)
        assertEquals(PlatformType.PORTER, parsed!!.platform)
        assertEquals(240.0, parsed.totalPayment!!, 0.01)
        assertNull(parsed.pickupDistanceKm)
        assertNull(parsed.totalDistanceKm)
        assertNull(parsed.estimatedMinutes)
        assertEquals("BTM Layout", parsed.pickupLocation)
    }

    @Test
    fun `ignores unrelated promotional notification`() {
        val parsed = OrderNotificationParser.parse(
            packageName = "com.ubercab.driver",
            title = "App update available",
            body = "Update now for smoother experience"
        )
        assertNull(parsed)
    }

    @Test
    fun `computes fuel expense net profit and GREEN YELLOW RED tiers`() {
        val bikeConfig = VehicleConfig(
            vehicleType = VehicleType.BIKE,
            fuelType = FuelType.PETROL,
            mileageKmPerUnit = 50.0,
            fuelPricePerUnit = 100.0, // ₹2/km
            minProfitPerKm = 10.0,
            minProfitPerHour = 180.0
        )

        val greenMetrics = ProfitCalculator.calculate(
            totalPayment = 180.0,
            totalDistanceKm = 10.0,
            estimatedMinutes = 30,
            vehicleConfig = bikeConfig
        )
        assertEquals(20.0, greenMetrics.fuelCost!!, 0.01)
        assertEquals(160.0, greenMetrics.netProfit!!, 0.01)
        assertEquals(16.0, greenMetrics.profitPerKm!!, 0.01)
        assertEquals(320.0, greenMetrics.profitPerHour!!, 0.01)
        assertEquals(RecommendationTier.GREEN, greenMetrics.tier)

        val redMetrics = ProfitCalculator.calculate(
            totalPayment = 25.0,
            totalDistanceKm = 15.0,
            estimatedMinutes = 45,
            vehicleConfig = bikeConfig
        )
        assertEquals(30.0, redMetrics.fuelCost!!, 0.01)
        assertEquals(-5.0, redMetrics.netProfit!!, 0.01)
        assertEquals(RecommendationTier.RED, redMetrics.tier)
    }

    @Test
    fun `computes earnings summary across platforms`() {
        val now = System.currentTimeMillis()
        val orders = listOf(
            AnalyzedOrder(
                id = 1,
                notificationKey = "k1",
                platform = PlatformType.UBER,
                rawTitle = "Uber",
                rawBody = "",
                totalPayment = 200.0,
                pickupDistanceKm = 1.0,
                dropDistanceKm = 9.0,
                totalDistanceKm = 10.0,
                estimatedMinutes = 25,
                pickupLocation = null,
                dropLocation = null,
                fuelCost = 20.0,
                netProfit = 180.0,
                profitPerKm = 18.0,
                profitPerHour = 432.0,
                tier = RecommendationTier.GREEN,
                status = OrderStatus.COMPLETED,
                detectedAtMillis = now,
                updatedAtMillis = now
            ),
            AnalyzedOrder(
                id = 2,
                notificationKey = "k2",
                platform = PlatformType.PORTER,
                rawTitle = "Porter",
                rawBody = "",
                totalPayment = 300.0,
                pickupDistanceKm = 2.0,
                dropDistanceKm = 10.0,
                totalDistanceKm = 12.0,
                estimatedMinutes = 40,
                pickupLocation = null,
                dropLocation = null,
                fuelCost = 24.0,
                netProfit = 276.0,
                profitPerKm = 23.0,
                profitPerHour = 414.0,
                tier = RecommendationTier.GREEN,
                status = OrderStatus.COMPLETED,
                detectedAtMillis = now,
                updatedAtMillis = now
            )
        )

        val summary = ProfitCalculator.computeEarningsSummary(orders, now)
        assertEquals(500.0, summary.todayEarnings, 0.01)
        assertEquals(2, summary.totalCompletedOrders)
        assertEquals(22.0, summary.totalKilometres, 0.01)
        assertEquals(44.0, summary.totalFuelExpenses, 0.01)
        assertEquals(456.0, summary.totalNetProfit, 0.01)
        assertTrue(summary.platformBreakdowns.any { it.platform == PlatformType.UBER && it.grossEarnings == 200.0 })
        assertTrue(summary.platformBreakdowns.any { it.platform == PlatformType.PORTER && it.grossEarnings == 300.0 })
    }

    @Test
    fun `excel xlsx exporter produces valid ooxml zip workbook`() {
        val now = System.currentTimeMillis()
        val orders = listOf(
            AnalyzedOrder(
                id = 10L,
                notificationKey = "xlsx_key",
                platform = PlatformType.RAPIDO,
                rawTitle = "Ride ₹150",
                rawBody = "6 km",
                totalPayment = 150.0,
                pickupDistanceKm = 1.0,
                dropDistanceKm = 5.0,
                totalDistanceKm = 6.0,
                estimatedMinutes = 20,
                pickupLocation = "HSR Layout",
                dropLocation = "Bellandur",
                fuelCost = 15.0,
                netProfit = 135.0,
                profitPerKm = 22.5,
                profitPerHour = 405.0,
                tier = RecommendationTier.GREEN,
                status = OrderStatus.COMPLETED,
                detectedAtMillis = now,
                updatedAtMillis = now
            )
        )
        val out = java.io.ByteArrayOutputStream()
        com.example.util.ReportExporter.writeExcelXlsxReport(orders, out)
        val bytes = out.toByteArray()
        assertTrue(bytes.size > 200)
        assertEquals("PK", String(bytes.copyOfRange(0, 2)))
    }
}

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.model.AnalyzedOrder
import com.example.model.OrderStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.util.ReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Rider Management`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Rider Management", context.getString(R.string.app_name))
    }

    @Test
    fun `pdf and excel report exporters produce valid files`() {
        val now = System.currentTimeMillis()
        val orders = listOf(
            AnalyzedOrder(
                id = 1L,
                notificationKey = "test_key",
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

        val pdfOut = ByteArrayOutputStream()
        ReportExporter.writePdfReport(orders, pdfOut)
        val pdfBytes = pdfOut.toByteArray()
        assertTrue("PDF should not be empty", pdfBytes.size > 100)
        assertEquals("%PDF", String(pdfBytes.copyOfRange(0, 4)))

        val xlsxOut = ByteArrayOutputStream()
        ReportExporter.writeExcelXlsxReport(orders, xlsxOut)
        val xlsxBytes = xlsxOut.toByteArray()
        assertTrue("XLSX should not be empty", xlsxBytes.size > 100)
        assertEquals("PK", String(xlsxBytes.copyOfRange(0, 2)))
    }

    @Test
    fun `dashboard navigates across screens and toggles Hindi language`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enable_notification_access_button").assertIsDisplayed()

        // Navigate to Live Orders
        composeRule.onNodeWithTag("nav_live_orders").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Live Order Radar").assertIsDisplayed()

        // Toggle language to Hindi
        composeRule.onNodeWithTag("top_language_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("लाइव ऑर्डर रडार").assertIsDisplayed()

        // Navigate to Settings
        composeRule.onNodeWithTag("top_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_vehicle_settings_button").assertIsDisplayed()
    }
}

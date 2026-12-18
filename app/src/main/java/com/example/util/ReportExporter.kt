package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.domain.ProfitCalculator
import com.example.model.AnalyzedOrder
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ReportExporter {

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val shortDateFormatter = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())

    fun writePdfReport(orders: List<AnalyzedOrder>, outputStream: OutputStream) {
        val document = PdfDocument()
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val margin = 32f

        val summary = ProfitCalculator.computeEarningsSummary(orders)

        val titlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 10f
            isAntiAlias = true
        }
        val headerBgPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            style = Paint.Style.FILL
        }
        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val rowTextPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 8.8f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 44f

        canvas.drawText("Rider Management - Order & Earnings Report", margin, y, titlePaint)
        y += 16f
        canvas.drawText(
            "Generated: ${dateFormatter.format(Date())}   |   Orders: ${orders.size}",
            margin,
            y,
            subtitlePaint
        )
        y += 18f
        canvas.drawText(
            "Completed: ${summary.totalCompletedOrders}  |  Gross: Rs ${summary.monthlyEarnings.toInt()}  |  Fuel: Rs ${summary.totalFuelExpenses.toInt()}  |  Net Profit: Rs ${summary.totalNetProfit.toInt()}  |  Distance: ${summary.totalKilometres} km",
            margin,
            y,
            subtitlePaint
        )
        y += 18f

        fun drawTableHeader(startY: Float): Float {
            canvas.drawRect(margin, startY, pageWidth - margin, startY + 22f, headerBgPaint)
            val ty = startY + 14.5f
            canvas.drawText("Date", margin + 6f, ty, headerTextPaint)
            canvas.drawText("Platform", margin + 88f, ty, headerTextPaint)
            canvas.drawText("Status", margin + 144f, ty, headerTextPaint)
            canvas.drawText("Fare", margin + 214f, ty, headerTextPaint)
            canvas.drawText("Dist(km)", margin + 272f, ty, headerTextPaint)
            canvas.drawText("Fuel", margin + 332f, ty, headerTextPaint)
            canvas.drawText("Profit", margin + 390f, ty, headerTextPaint)
            canvas.drawText("Tier", margin + 455f, ty, headerTextPaint)
            return startY + 28f
        }

        y = drawTableHeader(y)

        if (orders.isEmpty()) {
            canvas.drawText("No order history records available.", margin + 6f, y + 12f, rowTextPaint)
        } else {
            for (order in orders) {
                if (y > pageHeight - 48f) {
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    )
                    canvas = page.canvas
                    y = drawTableHeader(36f)
                }

                val dateStr = shortDateFormatter.format(Date(order.detectedAtMillis))
                val fareStr = order.totalPayment?.let { "Rs ${formatNum(it)}" } ?: "N/A"
                val distStr = order.totalDistanceKm?.let { "${formatNum(it)}" } ?: "N/A"
                val fuelStr = order.fuelCost?.let { "Rs ${formatNum(it)}" } ?: "N/A"
                val profitStr = order.netProfit?.let { "Rs ${formatNum(it)}" } ?: "N/A"

                canvas.drawText(dateStr, margin + 6f, y + 10f, rowTextPaint)
                canvas.drawText(order.platform.displayName, margin + 88f, y + 10f, rowTextPaint)
                canvas.drawText(order.status.name, margin + 144f, y + 10f, rowTextPaint)
                canvas.drawText(fareStr, margin + 214f, y + 10f, rowTextPaint)
                canvas.drawText(distStr, margin + 272f, y + 10f, rowTextPaint)
                canvas.drawText(fuelStr, margin + 332f, y + 10f, rowTextPaint)
                canvas.drawText(profitStr, margin + 390f, y + 10f, rowTextPaint)
                canvas.drawText(order.tier.name, margin + 455f, y + 10f, rowTextPaint)

                y += 18f
                canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
                y += 4f
            }
        }

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    /**
     * Generates a genuine OOXML Excel (.xlsx) workbook using standard ZIP entries so it opens
     * directly in Microsoft Excel, Google Sheets, and LibreOffice without heavyweight dependencies.
     */
    fun writeExcelXlsxReport(orders: List<AnalyzedOrder>, outputStream: OutputStream) {
        val headers = listOf(
            "Order ID",
            "Date & Time",
            "Platform",
            "Status",
            "Tier",
            "Payment (INR)",
            "Pickup Dist (km)",
            "Drop Dist (km)",
            "Total Dist (km)",
            "Est. Time (min)",
            "Fuel Cost (INR)",
            "Net Profit (INR)",
            "Profit/km (INR)",
            "Profit/hr (INR)",
            "Pickup Location",
            "Drop Location"
        )

        val rowsXml = StringBuilder()
        rowsXml.append(buildRowXml(1, headers, isHeader = true))

        orders.forEachIndexed { index, order ->
            val rowNum = index + 2
            val values = listOf(
                order.id.toString(),
                dateFormatter.format(Date(order.detectedAtMillis)),
                order.platform.displayName,
                order.status.name,
                order.tier.name,
                order.totalPayment?.let { formatNum(it) } ?: "Unavailable",
                order.pickupDistanceKm?.let { formatNum(it) } ?: "Unavailable",
                order.dropDistanceKm?.let { formatNum(it) } ?: "Unavailable",
                order.totalDistanceKm?.let { formatNum(it) } ?: "Unavailable",
                order.estimatedMinutes?.toString() ?: "Unavailable",
                order.fuelCost?.let { formatNum(it) } ?: "Unavailable",
                order.netProfit?.let { formatNum(it) } ?: "Unavailable",
                order.profitPerKm?.let { formatNum(it) } ?: "Unavailable",
                order.profitPerHour?.let { formatNum(it) } ?: "Unavailable",
                order.pickupLocation ?: "Unavailable",
                order.dropLocation ?: "Unavailable"
            )
            rowsXml.append(buildRowXml(rowNum, values, isHeader = false))
        }

        val sheetXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <sheetData>
                $rowsXml
              </sheetData>
            </worksheet>
        """.trimIndent()

        val contentTypesXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
              <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
              <Default Extension="xml" ContentType="application/xml"/>
              <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
              <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
              <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
            </Types>
        """.trimIndent()

        val relsXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
              <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
            </Relationships>
        """.trimIndent()

        val workbookXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                      xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
              <sheets>
                <sheet name="Order History" sheetId="1" r:id="rId1"/>
              </sheets>
            </workbook>
        """.trimIndent()

        val workbookRelsXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
              <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
              <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
            </Relationships>
        """.trimIndent()

        val stylesXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <fonts count="2">
                <font><sz val="11"/><name val="Calibri"/></font>
                <font><b/><sz val="11"/><name val="Calibri"/></font>
              </fonts>
              <fills count="2">
                <fill><patternFill patternType="none"/></fill>
                <fill><patternFill patternType="gray125"/></fill>
              </fills>
              <borders count="1">
                <border><left/><right/><top/><bottom/><diagonal/></border>
              </borders>
              <cellStyleXfs count="1">
                <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
              </cellStyleXfs>
              <cellXfs count="2">
                <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
              </cellXfs>
            </styleSheet>
        """.trimIndent()

        ZipOutputStream(outputStream).use { zip ->
            addZipEntry(zip, "[Content_Types].xml", contentTypesXml)
            addZipEntry(zip, "_rels/.rels", relsXml)
            addZipEntry(zip, "xl/workbook.xml", workbookXml)
            addZipEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml)
            addZipEntry(zip, "xl/styles.xml", stylesXml)
            addZipEntry(zip, "xl/worksheets/sheet1.xml", sheetXml)
        }
    }

    fun shareExportedFile(
        context: Context,
        orders: List<AnalyzedOrder>,
        isPdf: Boolean
    ): Intent {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = if (isPdf) "RiderReport_$timestamp.pdf" else "RiderReport_$timestamp.xlsx"
        val file = File(exportDir, fileName)

        FileOutputStream(file).use { out ->
            if (isPdf) {
                writePdfReport(orders, out)
            } else {
                writeExcelXlsxReport(orders, out)
            }
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = if (isPdf) {
            "application/pdf"
        } else {
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Rider Management Order Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun buildRowXml(rowNum: Int, cells: List<String>, isHeader: Boolean): String {
        val sb = StringBuilder()
        sb.append("<row r=\"$rowNum\">")
        cells.forEachIndexed { colIndex, value ->
            val colRef = columnName(colIndex) + rowNum
            val numericVal = if (!isHeader) value.toDoubleOrNull() else null
            if (numericVal != null) {
                sb.append("<c r=\"$colRef\" s=\"0\"><v>$numericVal</v></c>")
            } else {
                val style = if (isHeader) "1" else "0"
                sb.append("<c r=\"$colRef\" t=\"inlineStr\" s=\"$style\"><is><t>${escapeXml(value)}</t></is></c>")
            }
        }
        sb.append("</row>")
        return sb.toString()
    }

    private fun columnName(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun addZipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun formatNum(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", value)
        }
    }
}

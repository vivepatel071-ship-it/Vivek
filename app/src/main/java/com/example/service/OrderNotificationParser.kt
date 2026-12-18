package com.example.service

import com.example.model.PlatformType

data class ParsedOrderResult(
    val platform: PlatformType,
    val rawTitle: String,
    val rawBody: String,
    val totalPayment: Double?,
    val pickupDistanceKm: Double?,
    val dropDistanceKm: Double?,
    val totalDistanceKm: Double?,
    val estimatedMinutes: Int?,
    val pickupLocation: String?,
    val dropLocation: String?
)

object OrderNotificationParser {

    private val fareRegex = Regex(
        pattern = "(?:₹|rs\\.?|inr)\\s*([0-9]+(?:,[0-9]{2,3})*(?:\\.[0-9]{1,2})?)",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val pickupDistRegex = Regex(
        pattern = "(?:pickup|pick[- ]?up|to pickup|away)\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|kms|kilometers?|m)\\b|([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|kms)\\s*(?:away|to pickup)",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val dropDistRegex = Regex(
        pattern = "(?:drop|trip|delivery|ride|dist(?:ance)?)\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|kms|kilometers?)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val totalDistRegex = Regex(
        pattern = "(?:total(?:\\s*dist(?:ance)?)?)\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|kms|kilometers?)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val genericKmRegex = Regex(
        pattern = "([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|kms|kilometers?)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val hourMinRegex = Regex(
        pattern = "([0-9]+)\\s*(?:hr|hrs|hour|hours)\\s*(?:([0-9]+)\\s*(?:min|mins|m|minutes?))?",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val minOnlyRegex = Regex(
        pattern = "([0-9]+)\\s*(?:min|mins|minute|minutes)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val pickupLocationRegex = Regex(
        pattern = "(?:pickup|pick[- ]?up|from)\\s*[:\\-]\\s*([^|\\n;]+?)(?=\\s+(?:drop|to|dist|fare|₹|rs\\.?|$)|[|\\n;]|$)",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val dropLocationRegex = Regex(
        pattern = "(?:drop(?:\\s*off)?|destination|deliver\\s*to|to)\\s*[:\\-]\\s*([^|\\n;]+?)(?=\\s+(?:dist|fare|eta|time|₹|rs\\.?|$)|[|\\n;]|$)",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val arrowRouteRegex = Regex(
        pattern = "([A-Za-z0-9 ,.&/-]{3,40})\\s*(?:->|→|to)\\s*([A-Za-z0-9 ,.&/-]{3,40})",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val orderIntentKeywords = listOf(
        "order", "ride", "trip", "delivery", "pickup", "pick-up", "drop",
        "earning", "fare", "payout", "accept", "request", "package", "parcel",
        "km", "₹", "rs", "inr", "min"
    )

    private val noiseKeywords = listOf(
        "battery optimization", "app update", "rate your experience",
        "weekly statement", "referral", "offer unlocked", "promo"
    )

    fun identifyPlatform(packageName: String): PlatformType? {
        return PlatformType.entries.firstOrNull { platform ->
            platform.primaryPackages.any { pkg -> pkg.equals(packageName, ignoreCase = true) }
        }
    }

    fun parse(
        packageName: String,
        title: String,
        body: String
    ): ParsedOrderResult? {
        val platform = identifyPlatform(packageName) ?: return null
        val combined = listOf(title.trim(), body.trim())
            .filter { it.isNotBlank() }
            .joinToString("\n")
        if (combined.isBlank()) return null

        val lower = combined.lowercase()
        val hasNoise = noiseKeywords.any { lower.contains(it) } &&
            fareRegex.find(combined) == null &&
            genericKmRegex.find(combined) == null
        if (hasNoise) return null

        val hasOrderSignal = orderIntentKeywords.any { lower.contains(it) }
        if (!hasOrderSignal) return null

        val fare = fareRegex.find(combined)
            ?.groupValues?.getOrNull(1)
            ?.replace(",", "")
            ?.toDoubleOrNull()

        val pickupKm = extractPickupDistance(combined)
        val dropKm = extractDropDistance(combined)
        val explicitTotalKm = totalDistRegex.find(combined)?.groupValues?.getOrNull(1)?.toDoubleOrNull()

        val totalKm = when {
            explicitTotalKm != null -> explicitTotalKm
            pickupKm != null && dropKm != null -> round2(pickupKm + dropKm)
            dropKm != null -> dropKm
            pickupKm != null -> null // Do not assume pickup distance alone is full trip distance
            else -> {
                val allKms = genericKmRegex.findAll(combined)
                    .mapNotNull { it.groupValues[1].toDoubleOrNull() }
                    .toList()
                when (allKms.size) {
                    1 -> allKms[0]
                    2 -> round2(allKms[0] + allKms[1])
                    else -> allKms.firstOrNull()
                }
            }
        }

        val minutes = extractEstimatedMinutes(combined)
        val (pickupLoc, dropLoc) = extractLocations(combined)

        // Require at least one concrete order data point (fare, distance, time, or locations)
        if (fare == null && totalKm == null && pickupKm == null && minutes == null &&
            pickupLoc == null && dropLoc == null
        ) {
            return null
        }

        return ParsedOrderResult(
            platform = platform,
            rawTitle = title.trim(),
            rawBody = body.trim(),
            totalPayment = fare,
            pickupDistanceKm = pickupKm,
            dropDistanceKm = dropKm,
            totalDistanceKm = totalKm,
            estimatedMinutes = minutes,
            pickupLocation = pickupLoc,
            dropLocation = dropLoc
        )
    }

    private fun extractPickupDistance(text: String): Double? {
        val match = pickupDistRegex.find(text) ?: return null
        val rawNum = match.groupValues.drop(1).firstOrNull { it.isNotBlank() } ?: return null
        val value = rawNum.toDoubleOrNull() ?: return null
        val matchedSlice = match.value.lowercase()
        return if (matchedSlice.endsWith("m") && !matchedSlice.endsWith("km")) {
            round2(value / 1000.0)
        } else {
            value
        }
    }

    private fun extractDropDistance(text: String): Double? {
        val match = dropDistRegex.find(text) ?: return null
        return match.groupValues.getOrNull(1)?.toDoubleOrNull()
    }

    private fun extractEstimatedMinutes(text: String): Int? {
        val hm = hourMinRegex.find(text)
        if (hm != null) {
            val hours = hm.groupValues[1].toIntOrNull() ?: 0
            val mins = hm.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            val total = hours * 60 + mins
            if (total > 0) return total
        }
        val m = minOnlyRegex.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return if (m != null && m > 0) m else null
    }

    private val numericMetricPrefixRegex = Regex(
        pattern = "^[0-9]+(?:\\.[0-9]+)?\\s*(?:km|kms|kilometers?|m|min|mins|hr|hrs)\\b.*",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private fun extractLocations(text: String): Pair<String?, String?> {
        val pickup = pickupLocationRegex.findAll(text)
            .mapNotNull { cleanLocationCandidate(it.groupValues.getOrNull(1)) }
            .firstOrNull()
        val drop = dropLocationRegex.findAll(text)
            .mapNotNull { cleanLocationCandidate(it.groupValues.getOrNull(1)) }
            .firstOrNull()
        if (pickup != null || drop != null) {
            return pickup to drop
        }
        val arrow = arrowRouteRegex.find(text)
        if (arrow != null) {
            val from = cleanLocationCandidate(arrow.groupValues[1])
            val to = cleanLocationCandidate(arrow.groupValues[2])
            return from to to
        }
        return null to null
    }

    private fun cleanLocationCandidate(raw: String?): String? {
        val trimmed = raw
            ?.substringBefore("•")
            ?.trim()
            ?.takeIf { it.length >= 2 }
            ?: return null
        if (numericMetricPrefixRegex.matches(trimmed)) return null
        return trimmed
    }

    private fun round2(v: Double): Double = kotlin.math.round(v * 100.0) / 100.0
}

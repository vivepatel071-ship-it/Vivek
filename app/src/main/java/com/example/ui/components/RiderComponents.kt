package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnalyzedOrder
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.ui.AppStrings
import com.example.ui.theme.LocalTierColors
import com.example.ui.theme.PorterAccent
import com.example.ui.theme.RapidoAccent
import com.example.ui.theme.UberAccent
import com.example.ui.theme.UberAccentDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlatformBadge(
    platform: PlatformType,
    modifier: Modifier = Modifier
) {
    val tierColors = LocalTierColors.current
    val (bgColor, fgColor, icon) = when (platform) {
        PlatformType.UBER -> Triple(
            if (tierColors.isDark) UberAccentDark else UberAccent,
            if (tierColors.isDark) Color(0xFF0F172A) else Color.White,
            Icons.Default.ElectricBolt
        )
        PlatformType.RAPIDO -> Triple(
            RapidoAccent,
            Color(0xFF111827),
            Icons.Default.TwoWheeler
        )
        PlatformType.PORTER -> Triple(
            PorterAccent,
            Color.White,
            Icons.Default.LocalShipping
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "${platform.displayName} logo",
            tint = fgColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = platform.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = fgColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun tierStyle(tier: RecommendationTier): Triple<Color, Color, Color> {
    val c = LocalTierColors.current
    return when (tier) {
        RecommendationTier.GREEN -> Triple(c.greenText, c.greenBg, c.greenBorder)
        RecommendationTier.YELLOW -> Triple(c.yellowText, c.yellowBg, c.yellowBorder)
        RecommendationTier.RED -> Triple(c.redText, c.redBg, c.redBorder)
    }
}

@Composable
fun OrderAnalysisCard(
    order: AnalyzedOrder,
    strings: AppStrings,
    onOpenPlatform: () -> Unit,
    onNavigateRoute: () -> Unit,
    onNavigatePickup: () -> Unit,
    onNavigateDrop: () -> Unit,
    onCompleteClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accentColor, bgTint, borderColor) = tierStyle(order.tier)
    val tierTitle = when (order.tier) {
        RecommendationTier.GREEN -> strings.bestOrderBadge
        RecommendationTier.YELLOW -> strings.averageOrderBadge
        RecommendationTier.RED -> strings.lowProfitBadge
    }
    val timeLabel = remember(order.detectedAtMillis) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(order.detectedAtMillis))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}")
            .clickable(onClick = onOpenPlatform),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tier Strip Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgTint)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tierTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Platform + Partial badge + Fare
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlatformBadge(platform = order.platform)
                        if (order.isPartialData) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = strings.partialDataBadge,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.partialDataBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.totalPayment,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = order.totalPayment?.let { "₹${formatCompact(it)}" }
                                ?: strings.unavailable,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Pickup & Drop Locations if available
                if (order.pickupLocation != null || order.dropLocation != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = strings.pickupLabel,
                                    tint = accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${strings.pickupLabel}: ${order.pickupLocation ?: strings.unavailable}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = strings.dropLabel,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${strings.dropLabel}: ${order.dropLocation ?: strings.unavailable}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Key 3-column metrics grid (Pickup, Drop, Total Distance + Time + Fuel + Net Profit + /km + /hr)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = strings.pickupDist,
                        value = order.pickupDistanceKm?.let { "${formatCompact(it)} km" }
                            ?: strings.unavailable,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = strings.dropDist,
                        value = order.dropDistanceKm?.let { "${formatCompact(it)} km" }
                            ?: strings.unavailable,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = strings.totalDist,
                        value = order.totalDistanceKm?.let { "${formatCompact(it)} km" }
                            ?: strings.unavailable,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = strings.estTime,
                        value = order.estimatedMinutes?.let { "$it min" } ?: strings.unavailable,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = strings.estFuelCost,
                        value = order.fuelCost?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = strings.estNetProfit,
                        value = order.netProfit?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                        highlightColor = if (order.netProfit != null) accentColor else null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = strings.profitPerKm,
                        value = order.profitPerKm?.let { "₹${formatCompact(it)}/km" }
                            ?: strings.unavailable,
                        highlightColor = if (order.profitPerKm != null) accentColor else null,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = strings.profitPerHour,
                        value = order.profitPerHour?.let { "₹${formatCompact(it)}/hr" }
                            ?: strings.unavailable,
                        highlightColor = if (order.profitPerHour != null) accentColor else null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.manualAcceptReminder,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                // Primary CTA: Open Original Platform App + Google Maps
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenPlatform,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("open_platform_${order.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.openApp} (${order.platform.displayName})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateRoute,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_maps_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = strings.routeOnMaps, maxLines = 1)
                    }
                }

                // Secondary row: Pickup/Drop map shortcuts + Complete/Skip
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (order.pickupLocation != null) {
                        TextButton(
                            onClick = onNavigatePickup,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.navPickup, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (order.dropLocation != null) {
                        TextButton(
                            onClick = onNavigateDrop,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.navDrop, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onSkipClick,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.skipOrder)
                    }
                    Button(
                        onClick = onCompleteClick,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.markCompleted)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightColor: Color? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ManualRideEntryDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (PlatformType, Double, Double, Int, String?, String?) -> Unit
) {
    var selectedPlatform by remember { mutableStateOf(PlatformType.UBER) }
    var paymentText by remember { mutableStateOf("") }
    var distanceText by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("") }
    var pickupText by remember { mutableStateOf("") }
    var dropText by remember { mutableStateOf("") }

    val paymentVal = paymentText.toDoubleOrNull()
    val distanceVal = distanceText.toDoubleOrNull()
    val minutesVal = minutesText.toIntOrNull()
    val isValid = paymentVal != null && paymentVal > 0 && distanceVal != null && distanceVal > 0 && minutesVal != null && minutesVal > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.logManualRide) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlatformType.entries.forEach { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = { selectedPlatform = platform },
                            label = { Text(platform.displayName) }
                        )
                    }
                }
                OutlinedTextField(
                    value = paymentText,
                    onValueChange = { paymentText = it },
                    label = { Text("${strings.totalPayment} (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = distanceText,
                        onValueChange = { distanceText = it },
                        label = { Text("${strings.totalDist} (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it },
                        label = { Text("${strings.estTime} (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = pickupText,
                    onValueChange = { pickupText = it },
                    label = { Text("${strings.pickupLabel} (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dropText,
                    onValueChange = { dropText = it },
                    label = { Text("${strings.dropLabel} (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    if (isValid) {
                        onConfirm(
                            selectedPlatform,
                            paymentVal!!,
                            distanceVal!!,
                            minutesVal!!,
                            pickupText.ifBlank { null },
                            dropText.ifBlank { null }
                        )
                    }
                }
            ) {
                Text(strings.markCompleted)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.skipOrder)
            }
        }
    )
}

@Composable
fun CompleteOrderDialog(
    order: AnalyzedOrder,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (Double?, Double?, Int?) -> Unit
) {
    var paymentText by remember { mutableStateOf(order.totalPayment?.toString().orEmpty()) }
    var distText by remember { mutableStateOf(order.totalDistanceKm?.toString().orEmpty()) }
    var minsText by remember { mutableStateOf(order.estimatedMinutes?.toString().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${order.platform.displayName} • ${strings.markCompleted}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = paymentText,
                    onValueChange = { paymentText = it },
                    label = { Text("${strings.totalPayment} (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = distText,
                    onValueChange = { distText = it },
                    label = { Text("${strings.totalDist} (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minsText,
                    onValueChange = { minsText = it },
                    label = { Text("${strings.estTime} (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        paymentText.toDoubleOrNull(),
                        distText.toDoubleOrNull(),
                        minsText.toIntOrNull()
                    )
                }
            ) {
                Text(strings.markCompleted)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.skipOrder)
            }
        }
    )
}

fun formatCompact(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

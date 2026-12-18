package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AnalyzedOrder
import com.example.model.PlatformType
import com.example.ui.AppStrings
import com.example.ui.RiderUiState
import com.example.ui.components.PlatformBadge
import com.example.ui.components.formatCompact
import com.example.ui.components.tierStyle
import com.example.ui.theme.LocalTierColors

@Composable
fun CompareOrdersScreen(
    state: RiderUiState,
    strings: AppStrings,
    onSelectPair: (Long?, Long?) -> Unit,
    onOpenPlatform: (PlatformType) -> Unit,
    modifier: Modifier = Modifier
) {
    val orders = state.liveOrders
    val tierColors = LocalTierColors.current

    val firstOrder = orders.firstOrNull { it.id == state.selectedCompareIds.first }
        ?: orders.getOrNull(0)
    val secondOrder = orders.firstOrNull { it.id == state.selectedCompareIds.second && it.id != firstOrder?.id }
        ?: orders.firstOrNull { it.id != firstOrder?.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Text(
                    text = strings.compareHeadline,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.compareSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (orders.size < 2 || firstOrder == null || secondOrder == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = strings.needTwoOrders,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Order Pickers
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Order A", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            orders.forEach { order ->
                                val fareLabel = order.totalPayment?.let { "₹${formatCompact(it)}" } ?: "N/A"
                                FilterChip(
                                    selected = order.id == firstOrder.id,
                                    onClick = { onSelectPair(order.id, secondOrder.id) },
                                    label = { Text("${order.platform.displayName} • $fareLabel") }
                                )
                            }
                        }
                        Text("Order B", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            orders.filter { it.id != firstOrder.id }.forEach { order ->
                                val fareLabel = order.totalPayment?.let { "₹${formatCompact(it)}" } ?: "N/A"
                                FilterChip(
                                    selected = order.id == secondOrder.id,
                                    onClick = { onSelectPair(firstOrder.id, order.id) },
                                    label = { Text("${order.platform.displayName} • $fareLabel") }
                                )
                            }
                        }
                    }
                }
            }

            // Winner Banner
            val winner = pickWinner(firstOrder, secondOrder)
            item {
                val (winnerAccent, winnerBg, winnerBorder) = tierStyle(winner.tier)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = winnerBg),
                    border = BorderStroke(1.5.dp, winnerBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = strings.winnerLabel,
                                tint = winnerAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.winnerLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = winnerAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${winner.platform.displayName} • ${
                                        winner.netProfit?.let { "${strings.estNetProfit}: ₹${formatCompact(it)}" }
                                            ?: winner.totalPayment?.let { "${strings.totalPayment}: ₹${formatCompact(it)}" }
                                            ?: strings.unavailable
                                    }",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Button(
                            onClick = { onOpenPlatform(winner.platform) },
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = winnerAccent)
                        ) {
                            Text(strings.openApp)
                        }
                    }
                }
            }

            // Comparison Matrix Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            BoxHeader(order = firstOrder, modifier = Modifier.weight(1f))
                            BoxHeader(order = secondOrder, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()

                        CompareMetricRow(
                            label = strings.totalPayment,
                            valA = firstOrder.totalPayment?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            valB = secondOrder.totalPayment?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            winnerSide = compareHigherBetter(firstOrder.totalPayment, secondOrder.totalPayment),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.totalDist,
                            valA = firstOrder.totalDistanceKm?.let { "${formatCompact(it)} km" } ?: strings.unavailable,
                            valB = secondOrder.totalDistanceKm?.let { "${formatCompact(it)} km" } ?: strings.unavailable,
                            winnerSide = compareLowerBetter(firstOrder.totalDistanceKm, secondOrder.totalDistanceKm),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.estTime,
                            valA = firstOrder.estimatedMinutes?.let { "$it min" } ?: strings.unavailable,
                            valB = secondOrder.estimatedMinutes?.let { "$it min" } ?: strings.unavailable,
                            winnerSide = compareLowerBetter(
                                firstOrder.estimatedMinutes?.toDouble(),
                                secondOrder.estimatedMinutes?.toDouble()
                            ),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.estFuelCost,
                            valA = firstOrder.fuelCost?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            valB = secondOrder.fuelCost?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            winnerSide = compareLowerBetter(firstOrder.fuelCost, secondOrder.fuelCost),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.estNetProfit,
                            valA = firstOrder.netProfit?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            valB = secondOrder.netProfit?.let { "₹${formatCompact(it)}" } ?: strings.unavailable,
                            winnerSide = compareHigherBetter(firstOrder.netProfit, secondOrder.netProfit),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.profitPerKm,
                            valA = firstOrder.profitPerKm?.let { "₹${formatCompact(it)}/km" } ?: strings.unavailable,
                            valB = secondOrder.profitPerKm?.let { "₹${formatCompact(it)}/km" } ?: strings.unavailable,
                            winnerSide = compareHigherBetter(firstOrder.profitPerKm, secondOrder.profitPerKm),
                            greenColor = tierColors.greenText
                        )
                        CompareMetricRow(
                            label = strings.profitPerHour,
                            valA = firstOrder.profitPerHour?.let { "₹${formatCompact(it)}/hr" } ?: strings.unavailable,
                            valB = secondOrder.profitPerHour?.let { "₹${formatCompact(it)}/hr" } ?: strings.unavailable,
                            winnerSide = compareHigherBetter(firstOrder.profitPerHour, secondOrder.profitPerHour),
                            greenColor = tierColors.greenText
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenPlatform(firstOrder.platform) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(firstOrder.platform.displayName)
                            }
                            Button(
                                onClick = { onOpenPlatform(secondOrder.platform) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(secondOrder.platform.displayName)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxHeader(order: AnalyzedOrder, modifier: Modifier = Modifier) {
    val (accent, bg, _) = tierStyle(order.tier)
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlatformBadge(platform = order.platform)
        Spacer(modifier = Modifier.height(4.dp))
        Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
            Text(
                text = order.tier.name,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CompareMetricRow(
    label: String,
    valA: String,
    valB: String,
    winnerSide: Int, // -1 = A, 1 = B, 0 = tie/unknown
    greenColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valA,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (winnerSide == -1) FontWeight.Bold else FontWeight.Normal,
            color = if (winnerSide == -1) greenColor else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (winnerSide == -1) greenColor.copy(alpha = 0.1f) else Color.Transparent)
                .padding(vertical = 4.dp)
        )
        Text(
            text = valB,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (winnerSide == 1) FontWeight.Bold else FontWeight.Normal,
            color = if (winnerSide == 1) greenColor else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (winnerSide == 1) greenColor.copy(alpha = 0.1f) else Color.Transparent)
                .padding(vertical = 4.dp)
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

private fun compareHigherBetter(a: Double?, b: Double?): Int {
    if (a == null && b == null) return 0
    if (a != null && b == null) return -1
    if (a == null && b != null) return 1
    return when {
        a!! > b!! -> -1
        b > a -> 1
        else -> 0
    }
}

private fun compareLowerBetter(a: Double?, b: Double?): Int {
    if (a == null && b == null) return 0
    if (a != null && b == null) return -1
    if (a == null && b != null) return 1
    return when {
        a!! < b!! -> -1
        b < a -> 1
        else -> 0
    }
}

private fun pickWinner(a: AnalyzedOrder, b: AnalyzedOrder): AnalyzedOrder {
    if (a.tier.sortWeight != b.tier.sortWeight) {
        return if (a.tier.sortWeight < b.tier.sortWeight) a else b
    }
    val profitA = a.netProfit ?: a.totalPayment ?: Double.MIN_VALUE
    val profitB = b.netProfit ?: b.totalPayment ?: Double.MIN_VALUE
    return if (profitA >= profitB) a else b
}

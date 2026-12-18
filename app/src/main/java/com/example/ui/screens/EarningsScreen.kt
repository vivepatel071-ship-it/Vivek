package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PlatformType
import com.example.ui.AppStrings
import com.example.ui.RiderUiState
import com.example.ui.components.PlatformBadge
import com.example.ui.components.formatCompact
import com.example.ui.theme.LocalTierColors
import com.example.ui.theme.PorterAccent
import com.example.ui.theme.RapidoAccent

@Composable
fun EarningsScreen(
    state: RiderUiState,
    strings: AppStrings,
    onOpenManualRideDialog: () -> Unit,
    onEditTargetsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = state.earningsSummary
    val config = state.vehicleConfig
    val tierColors = LocalTierColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Manual Ride CTA
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.navEarnings,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = onOpenManualRideDialog,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("log_manual_ride_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.logManualRide)
                }
            }
        }

        // Today / Weekly / Monthly Earnings Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PeriodEarningCard(
                    title = strings.todayEarnings,
                    amount = summary.todayEarnings,
                    target = config.dailyTarget,
                    accent = tierColors.greenText,
                    modifier = Modifier.weight(1f)
                )
                PeriodEarningCard(
                    title = strings.weeklyEarnings,
                    amount = summary.weeklyEarnings,
                    target = config.weeklyTarget,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                PeriodEarningCard(
                    title = strings.monthlyEarnings,
                    amount = summary.monthlyEarnings,
                    target = config.monthlyTarget,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPI Summary Grid (Completed, Total Km, Fuel Expense, Net Profit)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        icon = Icons.Default.TaskAlt,
                        label = strings.completedOrders,
                        value = summary.totalCompletedOrders.toString(),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        icon = Icons.Default.DirectionsCar,
                        label = strings.totalKm,
                        value = "${formatCompact(summary.totalKilometres)} km",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        icon = Icons.Default.LocalGasStation,
                        label = strings.fuelExpense,
                        value = "₹${formatCompact(summary.totalFuelExpenses)}",
                        accent = tierColors.yellowText,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        icon = Icons.Default.Savings,
                        label = strings.netProfit,
                        value = "₹${formatCompact(summary.totalNetProfit)}",
                        accent = tierColors.greenText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Targets Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.earningTargets,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = onEditTargetsClick,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.navSettings)
                        }
                    }

                    TargetProgressRow(
                        label = strings.todayEarnings,
                        current = summary.todayEarnings,
                        target = config.dailyTarget,
                        barColor = tierColors.greenText
                    )
                    TargetProgressRow(
                        label = strings.weeklyEarnings,
                        current = summary.weeklyEarnings,
                        target = config.weeklyTarget,
                        barColor = MaterialTheme.colorScheme.secondary
                    )
                    TargetProgressRow(
                        label = strings.monthlyEarnings,
                        current = summary.monthlyEarnings,
                        target = config.monthlyTarget,
                        barColor = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // Platform-wise Earnings Breakdown
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.platformWiseEarnings,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val maxGross = summary.platformBreakdowns.maxOfOrNull { it.grossEarnings }
                        ?.coerceAtLeast(1.0) ?: 1.0

                    summary.platformBreakdowns.forEach { breakdown ->
                        val barColor = when (breakdown.platform) {
                            PlatformType.UBER -> MaterialTheme.colorScheme.primary
                            PlatformType.RAPIDO -> RapidoAccent
                            PlatformType.PORTER -> PorterAccent
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PlatformBadge(platform = breakdown.platform)
                                    Text(
                                        text = "${breakdown.completedCount} rides • ${formatCompact(breakdown.totalKilometres)} km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹${formatCompact(breakdown.grossEarnings)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${strings.netProfit}: ₹${formatCompact(breakdown.netProfit)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tierColors.greenText
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (breakdown.grossEarnings / maxGross).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = barColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodEarningCard(
    title: String,
    amount: Double,
    target: Double,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val pct = if (target > 0) ((amount / target) * 100).toInt().coerceIn(0, 999) else 0
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "₹${formatCompact(amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$pct% goal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KpiStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TargetProgressRow(
    label: String,
    current: Double,
    target: Double,
    barColor: Color
) {
    val safeTarget = target.coerceAtLeast(1.0)
    val progress = (current / safeTarget).toFloat().coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "₹${formatCompact(current)} / ₹${formatCompact(target)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = barColor
        )
    }
}

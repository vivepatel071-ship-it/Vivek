package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnalyzedOrder
import com.example.model.LiveSortOption
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.ui.AppStrings
import com.example.ui.RiderUiState
import com.example.ui.components.OrderAnalysisCard
import com.example.ui.theme.LocalTierColors

@Composable
fun LiveOrdersScreen(
    state: RiderUiState,
    strings: AppStrings,
    onSortChanged: (LiveSortOption) -> Unit,
    onEnableNotificationAccess: () -> Unit,
    onOpenPlatform: (PlatformType) -> Unit,
    onNavigateRoute: (AnalyzedOrder) -> Unit,
    onNavigatePickup: (AnalyzedOrder) -> Unit,
    onNavigateDrop: (AnalyzedOrder) -> Unit,
    onCompleteOrder: (AnalyzedOrder) -> Unit,
    onSkipOrder: (AnalyzedOrder) -> Unit,
    onClearLiveOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    var platformFilter by remember { mutableStateOf<PlatformType?>(null) }
    val filteredOrders = remember(state.liveOrders, platformFilter) {
        if (platformFilter == null) state.liveOrders
        else state.liveOrders.filter { it.platform == platformFilter }
    }
    val tierColors = LocalTierColors.current

    val greenCount = state.liveOrders.count { it.tier == RecommendationTier.GREEN }
    val yellowCount = state.liveOrders.count { it.tier == RecommendationTier.YELLOW }
    val redCount = state.liveOrders.count { it.tier == RecommendationTier.RED }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.liveOrdersHeadline,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.liveOrdersSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.liveOrders.isNotEmpty()) {
                        TextButton(
                            onClick = onClearLiveOrders,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = strings.clearLiveOrders,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.clearLiveOrders)
                        }
                    }
                }

                // Tier Counts Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierCountPill(
                        label = "GREEN: $greenCount",
                        textColor = tierColors.greenText,
                        bgColor = tierColors.greenBg,
                        modifier = Modifier.weight(1f)
                    )
                    TierCountPill(
                        label = "YELLOW: $yellowCount",
                        textColor = tierColors.yellowText,
                        bgColor = tierColors.yellowBg,
                        modifier = Modifier.weight(1f)
                    )
                    TierCountPill(
                        label = "RED: $redCount",
                        textColor = tierColors.redText,
                        bgColor = tierColors.redBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Sort Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sortOptions = listOf(
                        LiveSortOption.BEST_PROFIT to strings.sortBestProfit,
                        LiveSortOption.HIGHEST_FARE to strings.sortHighestFare,
                        LiveSortOption.SHORTEST_DISTANCE to strings.sortShortestDist,
                        LiveSortOption.NEWEST to strings.sortNewest
                    )
                    sortOptions.forEach { (option, label) ->
                        FilterChip(
                            selected = state.sortOption == option,
                            onClick = { onSortChanged(option) },
                            label = { Text(label) }
                        )
                    }
                }

                // Platform Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = platformFilter == null,
                        onClick = { platformFilter = null },
                        label = { Text(strings.filterAll) }
                    )
                    PlatformType.entries.forEach { platform ->
                        FilterChip(
                            selected = platformFilter == platform,
                            onClick = { platformFilter = platform },
                            label = { Text(platform.displayName) }
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_orders_1797580190722),
                            contentDescription = strings.noLiveOrdersTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = strings.noLiveOrdersTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.noLiveOrdersDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (!state.notificationAccessEnabled) {
                            Button(
                                onClick = onEnableNotificationAccess,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("live_enable_notif_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.enableNotifAccess)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlatformType.entries.forEach { platform ->
                                    OutlinedButton(
                                        onClick = { onOpenPlatform(platform) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text(platform.displayName, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                OrderAnalysisCard(
                    order = order,
                    strings = strings,
                    onOpenPlatform = { onOpenPlatform(order.platform) },
                    onNavigateRoute = { onNavigateRoute(order) },
                    onNavigatePickup = { onNavigatePickup(order) },
                    onNavigateDrop = { onNavigateDrop(order) },
                    onCompleteClick = { onCompleteOrder(order) },
                    onSkipClick = { onSkipOrder(order) },
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }
        }
    }
}

@Composable
private fun TierCountPill(
    label: String,
    textColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

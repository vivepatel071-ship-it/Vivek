package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnalyzedOrder
import com.example.model.PlatformConnectionStatus
import com.example.model.PlatformType
import com.example.model.RecommendationTier
import com.example.ui.AppStrings
import com.example.ui.RiderUiState
import com.example.ui.components.OrderAnalysisCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.formatCompact
import com.example.ui.theme.LocalTierColors

@Composable
fun HomeScreen(
    state: RiderUiState,
    strings: AppStrings,
    onEnableNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onOpenPlatform: (PlatformType) -> Unit,
    onOpenPlayStore: (String) -> Unit,
    onViewAllLiveOrders: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateRoute: (AnalyzedOrder) -> Unit,
    onNavigatePickup: (AnalyzedOrder) -> Unit,
    onNavigateDrop: (AnalyzedOrder) -> Unit,
    onCompleteOrder: (AnalyzedOrder) -> Unit,
    onSkipOrder: (AnalyzedOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    val tierColors = LocalTierColors.current
    val bestLiveOrder = state.liveOrders.firstOrNull()
    val dailyTarget = state.vehicleConfig.dailyTarget.coerceAtLeast(1.0)
    val dailyProgress = (state.earningsSummary.todayEarnings / dailyTarget).toFloat().coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rider_hero_1797580188670),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(195.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(195.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xBB090E1A),
                                        Color(0xEA090E1A)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                Surface(
                                    color = if (state.notificationAccessEnabled) {
                                        Color(0xFF065F46)
                                    } else {
                                        Color(0xFF991B1B)
                                    },
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (state.notificationAccessEnabled) {
                                                        Color(0xFF34D399)
                                                    } else {
                                                        Color(0xFFFCA5A5)
                                                    }
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (state.notificationAccessEnabled) "ACTIVE" else "SETUP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = strings.todayEarnings,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFCBD5E1)
                                        )
                                        Text(
                                            text = "₹${formatCompact(state.earningsSummary.todayEarnings)}",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${strings.dailyTargetLabel}: ₹${dailyTarget.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF5EEAD4)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { dailyProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = Color(0xFF10B981),
                                    trackColor = Color(0x33FFFFFF)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notification Access & Permission Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (state.notificationAccessEnabled) {
                        tierColors.greenBorder
                    } else {
                        tierColors.yellowBorder
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (state.notificationAccessEnabled) {
                                tierColors.greenBg
                            } else {
                                tierColors.yellowBg
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.notificationAccessEnabled) {
                                        Icons.Default.NotificationsActive
                                    } else {
                                        Icons.Default.NotificationsOff
                                    },
                                    contentDescription = strings.notifAccessTitle,
                                    tint = if (state.notificationAccessEnabled) {
                                        tierColors.greenText
                                    } else {
                                        tierColors.yellowText
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.notifAccessTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (state.notificationAccessEnabled) {
                                    strings.notifAccessActive
                                } else {
                                    strings.notifAccessInactive
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = onEnableNotificationAccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("enable_notification_access_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.notificationAccessEnabled) {
                                tierColors.greenText
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    ) {
                        Icon(
                            imageVector = if (state.notificationAccessEnabled) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.NotificationsActive
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.enableNotifAccess,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (!state.postNotificationsGranted) {
                        OutlinedButton(
                            onClick = onRequestPostNotificationPermission,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_post_notifications_button")
                        ) {
                            Text(strings.notifPermissionBtn)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.noPasswordNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Top Recommended Live Order Preview (or Beginner Guide if empty)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (bestLiveOrder != null) {
                        "${strings.winnerLabel} (${state.liveOrders.size})"
                    } else {
                        strings.beginnerGuideTitle
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (state.liveOrders.isNotEmpty()) {
                    TextButton(
                        onClick = onViewAllLiveOrders,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.navLiveOrders)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.navSettings)
                    }
                }
            }
        }

        if (bestLiveOrder != null) {
            item {
                OrderAnalysisCard(
                    order = bestLiveOrder,
                    strings = strings,
                    onOpenPlatform = { onOpenPlatform(bestLiveOrder.platform) },
                    onNavigateRoute = { onNavigateRoute(bestLiveOrder) },
                    onNavigatePickup = { onNavigatePickup(bestLiveOrder) },
                    onNavigateDrop = { onNavigateDrop(bestLiveOrder) },
                    onCompleteClick = { onCompleteOrder(bestLiveOrder) },
                    onSkipClick = { onSkipOrder(bestLiveOrder) },
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }
        } else {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.beginnerStep1, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.beginnerStep2, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.beginnerStep3, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.beginnerStep4, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Separate Platform Connection Cards: Uber, Rapido, Porter
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.platformConnections,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.platformPrivacyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.platformStatuses.forEach { status ->
                    PlatformConnectionCard(
                        status = status,
                        notificationAccessEnabled = state.notificationAccessEnabled,
                        strings = strings,
                        onOpenApp = { onOpenPlatform(status.platform) },
                        onInstallApp = { onOpenPlayStore(status.platform.storePackage) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlatformConnectionCard(
    status: PlatformConnectionStatus,
    notificationAccessEnabled: Boolean,
    strings: AppStrings,
    onOpenApp: () -> Unit,
    onInstallApp: () -> Unit
) {
    val tierColors = LocalTierColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("platform_card_${status.platform.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlatformBadge(platform = status.platform)
                    Surface(
                        color = if (status.isInstalled) tierColors.greenBg else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (status.isInstalled) strings.installed else strings.notInstalled,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status.isInstalled) tierColors.greenText else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (notificationAccessEnabled) tierColors.greenText else tierColors.yellowText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.detectedCountLabel}: ${status.detectedOrderCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (status.isInstalled) {
                OutlinedButton(
                    onClick = onOpenApp,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(strings.openApp)
                }
            } else {
                OutlinedButton(
                    onClick = onInstallApp,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(strings.installPlayStore)
                }
            }
        }
    }
}

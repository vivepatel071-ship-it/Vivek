package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.AlertConfig
import com.example.model.AnalyzedOrder
import com.example.model.AppLanguage
import com.example.model.RecommendationTier

object OrderAlertNotifier {

    const val CHANNEL_BEST = "best_orders_channel"
    const val CHANNEL_AVERAGE = "average_orders_channel"
    const val CHANNEL_LOW = "low_orders_channel"
    const val CHANNEL_MONITOR = "monitor_service_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val bestChannel = NotificationChannel(
            CHANNEL_BEST,
            "Best Orders (Green)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "High-profit order alerts from Uber, Rapido & Porter"
            enableVibration(true)
        }

        val averageChannel = NotificationChannel(
            CHANNEL_AVERAGE,
            "Average Orders (Yellow)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Moderate-profit order alerts"
            enableVibration(true)
        }

        val lowChannel = NotificationChannel(
            CHANNEL_LOW,
            "Low-Profit Orders (Red)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Low-profit or loss-making order alerts"
            enableVibration(false)
        }

        val monitorChannel = NotificationChannel(
            CHANNEL_MONITOR,
            "Background Order Monitor",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Shows when Rider Management background monitoring is active"
            setShowBadge(false)
        }

        manager.createNotificationChannels(
            listOf(bestChannel, averageChannel, lowChannel, monitorChannel)
        )
    }

    fun notifyOrder(
        context: Context,
        order: AnalyzedOrder,
        alertConfig: AlertConfig,
        language: AppLanguage
    ) {
        val shouldAlert = when (order.tier) {
            RecommendationTier.GREEN -> alertConfig.alertOnGreen
            RecommendationTier.YELLOW -> alertConfig.alertOnYellow
            RecommendationTier.RED -> alertConfig.alertOnRed
        }
        if (!shouldAlert) return

        ensureChannels(context)

        if (alertConfig.vibrationEnabled) {
            triggerVibration(context, order.tier)
        }
        if (alertConfig.soundEnabled && order.tier == RecommendationTier.GREEN) {
            playAlertTone(context)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val channelId = when (order.tier) {
            RecommendationTier.GREEN -> CHANNEL_BEST
            RecommendationTier.YELLOW -> CHANNEL_AVERAGE
            RecommendationTier.RED -> CHANNEL_LOW
        }

        val tierLabel = when (order.tier) {
            RecommendationTier.GREEN -> if (language == AppLanguage.HINDI) "बेस्ट ऑर्डर (GREEN)" else "BEST ORDER (GREEN)"
            RecommendationTier.YELLOW -> if (language == AppLanguage.HINDI) "औसत ऑर्डर (YELLOW)" else "AVERAGE ORDER (YELLOW)"
            RecommendationTier.RED -> if (language == AppLanguage.HINDI) "कम मुनाफा (RED)" else "LOW PROFIT (RED)"
        }

        val fareText = order.totalPayment?.let { "₹${it.toInt()}" }
            ?: if (language == AppLanguage.HINDI) "किराया उपलब्ध नहीं" else "Fare unavailable"
        val profitText = order.netProfit?.let {
            val prefix = if (language == AppLanguage.HINDI) "शुद्ध लाभ" else "Net"
            "$prefix ₹${it.toInt()}"
        } ?: if (language == AppLanguage.HINDI) "लाभ अधूरा डेटा" else "Profit partial"
        val distText = order.totalDistanceKm?.let { "${it} km" } ?: "Distance N/A"

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            order.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${order.platform.displayName} • $tierLabel")
            .setContentText("$fareText • $distText • $profitText")
            .setPriority(
                when (order.tier) {
                    RecommendationTier.GREEN -> NotificationCompat.PRIORITY_HIGH
                    RecommendationTier.YELLOW -> NotificationCompat.PRIORITY_DEFAULT
                    RecommendationTier.RED -> NotificationCompat.PRIORITY_LOW
                }
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .apply {
                if (!alertConfig.soundEnabled) {
                    setSilent(true)
                }
            }
            .build()

        NotificationManagerCompat.from(context).notify(
            (order.id.toInt() and 0x7FFF) + 1000,
            notification
        )
    }

    fun triggerTestAlert(
        context: Context,
        tier: RecommendationTier,
        alertConfig: AlertConfig,
        language: AppLanguage
    ) {
        ensureChannels(context)
        if (alertConfig.vibrationEnabled) {
            triggerVibration(context, tier)
        }
        if (alertConfig.soundEnabled) {
            playAlertTone(context)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val channelId = when (tier) {
            RecommendationTier.GREEN -> CHANNEL_BEST
            RecommendationTier.YELLOW -> CHANNEL_AVERAGE
            RecommendationTier.RED -> CHANNEL_LOW
        }
        val title = when (tier) {
            RecommendationTier.GREEN -> if (language == AppLanguage.HINDI) "टेस्ट अलर्ट: बेस्ट ऑर्डर (GREEN)" else "Test Alert: Best Order (GREEN)"
            RecommendationTier.YELLOW -> if (language == AppLanguage.HINDI) "टेस्ट अलर्ट: औसत ऑर्डर (YELLOW)" else "Test Alert: Average Order (YELLOW)"
            RecommendationTier.RED -> if (language == AppLanguage.HINDI) "टेस्ट अलर्ट: कम मुनाफा (RED)" else "Test Alert: Low Profit (RED)"
        }
        val body = if (language == AppLanguage.HINDI) {
            "ध्वनि और नोटिफिकेशन अलर्ट सही से काम कर रहे हैं।"
        } else {
            "Sound and notification alerts are working properly."
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(9001 + tier.ordinal, notification)
    }

    private fun playAlertTone(context: Context) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(context, uri)?.play()
        } catch (_: Exception) {
            // Ignore ringtone errors on devices without audio output
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerVibration(context: Context, tier: RecommendationTier) {
        try {
            val pattern = when (tier) {
                RecommendationTier.GREEN -> longArrayOf(0, 180, 90, 220)
                RecommendationTier.YELLOW -> longArrayOf(0, 160)
                RecommendationTier.RED -> longArrayOf(0, 80)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    vibrator?.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {
            // Ignore vibrator errors on virtual devices
        }
    }
}

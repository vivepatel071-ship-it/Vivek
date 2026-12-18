package com.example.service

import android.app.Notification
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.RiderManagementApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class RiderNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val packageName = sbn.packageName ?: return
        if (OrderNotificationParser.identifyPlatform(packageName) == null) return

        val extras: Bundle = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString() }
            .orEmpty()

        val combinedBody = listOf(bigText, text, subText, textLines)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("\n")

        val parsed = OrderNotificationParser.parse(
            packageName = packageName,
            title = title,
            body = combinedBody
        ) ?: return

        val dedupKey = "${packageName}|${title.trim()}|${combinedBody.trim()}".hashCode().toString()
        val app = applicationContext as? RiderManagementApp ?: return

        serviceScope.launch {
            val inserted = app.container.orderRepository.ingestParsedNotification(
                notificationKey = dedupKey,
                parsed = parsed
            )
            if (inserted != null) {
                val alertConfig = app.container.preferencesRepository.getAlertConfigOnce()
                val language = app.container.preferencesRepository.getLanguageOnce()
                OrderAlertNotifier.notifyOrder(
                    context = applicationContext,
                    order = inserted,
                    alertConfig = alertConfig,
                    language = language
                )
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}

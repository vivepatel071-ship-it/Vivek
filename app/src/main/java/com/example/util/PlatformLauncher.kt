package com.example.util

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.model.PlatformType
import com.example.service.RiderNotificationListenerService

sealed class LaunchResult {
    data class OpenedApp(val packageName: String) : LaunchResult()
    data class OpenedDeepLink(val uri: String) : LaunchResult()
    data class AppNotInstalled(val platform: PlatformType, val storePackage: String) : LaunchResult()
}

object PlatformLauncher {

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        if (enabledPackages.contains(context.packageName)) return true

        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        val cn = ComponentName(context, RiderNotificationListenerService::class.java)
        return flat.contains(cn.flattenToString()) || flat.contains(cn.flattenToShortString())
    }

    fun isPostNotificationsGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(fallback)
        }
    }

    fun findInstalledPackage(context: Context, platform: PlatformType): String? {
        val pm = context.packageManager
        for (pkg in platform.primaryPackages) {
            if (pm.getLaunchIntentForPackage(pkg) != null) {
                return pkg
            }
        }
        return null
    }

    fun openPlatformApp(context: Context, platform: PlatformType): LaunchResult {
        val pm = context.packageManager

        // 1. Try installed package launch intent
        for (pkg in platform.primaryPackages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return LaunchResult.OpenedApp(pkg)
            }
        }

        // 2. Try supported deep link scheme
        for (scheme in platform.deepLinkSchemes) {
            val deepIntent = Intent(Intent.ACTION_VIEW, Uri.parse(scheme)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (deepIntent.resolveActivity(pm) != null) {
                context.startActivity(deepIntent)
                return LaunchResult.OpenedDeepLink(scheme)
            }
        }

        return LaunchResult.AppNotInstalled(platform, platform.storePackage)
    }

    fun openPlayStoreForPlatform(context: Context, storePackage: String) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$storePackage")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$storePackage")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                // No Play Store or browser installed
            }
        }
    }
}

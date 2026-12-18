package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object MapsLauncher {

    private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

    fun navigateToLocation(context: Context, locationQuery: String): Boolean {
        if (locationQuery.isBlank()) return false
        val encoded = Uri.encode(locationQuery)
        val navIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=$encoded")
        ).apply {
            setPackage(GOOGLE_MAPS_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStart(context, navIntent)) return true

        val geoIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:0,0?q=$encoded")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStart(context, geoIntent)) return true

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStart(context, webIntent)
    }

    fun openRoute(
        context: Context,
        pickupLocation: String?,
        dropLocation: String?
    ): Boolean {
        val origin = pickupLocation?.trim().orEmpty()
        val destination = dropLocation?.trim().orEmpty()
        if (origin.isBlank() && destination.isBlank()) {
            val mapsLaunch = context.packageManager.getLaunchIntentForPackage(GOOGLE_MAPS_PACKAGE)
            if (mapsLaunch != null) {
                mapsLaunch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return tryStart(context, mapsLaunch)
            }
            return tryStart(
                context,
                Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }

        if (origin.isBlank()) return navigateToLocation(context, destination)
        if (destination.isBlank()) return navigateToLocation(context, origin)

        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                "&origin=${Uri.encode(origin)}" +
                "&destination=${Uri.encode(destination)}"
        )

        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(GOOGLE_MAPS_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStart(context, mapsIntent)) return true

        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStart(context, browserIntent)
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}

package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object LocationUtils {
    const val TETOUAN_CENTER_LAT = 35.57038
    const val TETOUAN_CENTER_LON = -5.36899

    /** Calculates great-circle distance in meters using the Haversine formula. */
    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * asin(sqrt(a))
        return earthRadius * c
    }

    fun formatDistance(meters: Double): String {
        return if (meters < 1000.0) {
            "${meters.toInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", meters / 1000.0)
        }
    }

    /** Calculates initial forward azimuth bearing in degrees [0, 360). */
    fun bearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dLambda = Math.toRadians(lon2 - lon1)
        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        val theta = Math.toDegrees(atan2(y, x))
        return (theta + 360.0) % 360.0
    }

    /** Converts a bearing in degrees to a short 8-wind cardinal label. */
    fun compassDirection(bearing: Double): String {
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((bearing % 360.0) + 360.0) % 360.0 / 45.0).roundToInt() % 8
        return directions[index]
    }

    /** Estimates walking duration in minutes at ~4.8 km/h (80 m/min). */
    fun estimateWalkMinutes(meters: Double): Int =
        (meters / 80.0).roundToInt().coerceAtLeast(1)

    /** Zero-permission external navigation handoff using standard geo: URI. */
    fun openDirections(context: Context, lat: Double, lon: Double, label: String) {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($encodedLabel)")
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse("https://www.openstreetmap.org/directions?to=$lat,$lon")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }

    /** Zero-permission dialer handoff for verified phone numbers. */
    fun openDialer(context: Context, phone: String) {
        val sanitized = phone.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

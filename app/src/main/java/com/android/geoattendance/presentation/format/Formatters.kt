package com.android.geoattendance.presentation.format

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Locale.US keeps "." as the decimal separator, so "lat, long" stays unambiguous.
fun formatCoordinates(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.5f, %.5f", latitude, longitude)

fun LocalTime.formatTime(): String = DateTimeFormatter.ofPattern("h:mm a").format(this)

fun formatTime(epochMillis: Long): String =
    epochMillis.toLocalDateTime().toLocalTime().formatTime()

fun formatDateTime(epochMillis: Long): String =
    DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a").format(epochMillis.toLocalDateTime())

private fun Long.toLocalDateTime() =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

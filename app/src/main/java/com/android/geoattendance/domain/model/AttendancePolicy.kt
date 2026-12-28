package com.android.geoattendance.domain.model

import java.time.LocalTime

data class AttendancePolicy(
    val startTime: LocalTime = LocalTime.of(6, 0),
    val endTime: LocalTime = LocalTime.of(11, 0),
    val radiusInMeters: Double = 50.0
) {
    fun isOpenAt(time: LocalTime): Boolean = time >= startTime && time < endTime

    fun isWithinRadius(distanceInMeters: Double): Boolean = distanceInMeters <= radiusInMeters

    fun isAccurateEnough(location: CurrentLocation): Boolean =
        location.accuracyInMeters == null || location.accuracyInMeters <= radiusInMeters
}

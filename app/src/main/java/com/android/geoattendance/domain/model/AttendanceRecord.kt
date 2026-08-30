package com.android.geoattendance.domain.model

data class AttendanceRecord(
    val id: Long = 0,
    val markedAt: Long,
    val officeLatitude: Double,
    val officeLongitude: Double,
    val userLatitude: Double?,
    val userLongitude: Double?,
    val distanceInMeters: Double?,
    val accuracyInMeters: Float?,
    val status: AttendanceStatus
)

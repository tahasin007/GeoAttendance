package com.android.geoattendance.domain.model

data class AttendanceEligibility(
    val status: AttendanceStatus,
    val canSucceed: Boolean,
    val reason: AttendanceEligibilityReason,
    val distanceInMeters: Double?
)

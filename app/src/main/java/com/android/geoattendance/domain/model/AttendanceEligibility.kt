package com.android.geoattendance.domain.model

data class AttendanceEligibility(
    val reason: AttendanceEligibilityReason,
    val distanceInMeters: Double? = null
) {
    val canMark: Boolean get() = reason == AttendanceEligibilityReason.ELIGIBLE
}

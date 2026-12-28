package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.domain.model.AttendanceEligibilityReason
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.presentation.format.formatTime
import kotlin.math.roundToInt

fun AttendanceEligibilityReason.displayMessage(policy: AttendancePolicy): String = when (this) {
    AttendanceEligibilityReason.ELIGIBLE -> "You can mark attendance"
    AttendanceEligibilityReason.OFFICE_NOT_SET -> "Office location is not set"
    AttendanceEligibilityReason.PERMISSION_REQUIRED -> "Location permission is required"
    AttendanceEligibilityReason.LOCATION_DISABLED -> "Turn on device location to continue"
    AttendanceEligibilityReason.LOCATION_LOADING -> "Finding your current position…"
    AttendanceEligibilityReason.LOCATION_UNAVAILABLE -> "Current location is unavailable"
    AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME ->
        "Attendance is only allowed between ${policy.startTime.formatTime()} and ${policy.endTime.formatTime()}"

    AttendanceEligibilityReason.OUT_OF_RANGE ->
        "You are outside the ${policy.radiusInMeters.roundToInt()} m office radius"

    AttendanceEligibilityReason.ALREADY_MARKED_TODAY -> "Attendance is already marked for today"
}

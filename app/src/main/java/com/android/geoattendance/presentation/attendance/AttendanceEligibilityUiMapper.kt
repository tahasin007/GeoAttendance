package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.domain.model.AttendanceEligibilityReason

fun AttendanceEligibilityReason.displayMessage(): String = when (this) {
    AttendanceEligibilityReason.ELIGIBLE -> "You can mark attendance"
    AttendanceEligibilityReason.OFFICE_NOT_SET -> "Office location is not set"
    AttendanceEligibilityReason.PERMISSION_REQUIRED -> "Location permission is required"
    AttendanceEligibilityReason.LOCATION_DISABLED -> "Turn on device location to continue"
    AttendanceEligibilityReason.LOCATION_UNAVAILABLE -> "Current location is unavailable"
    AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME ->
        "Attendance is only allowed between 6:00 AM and 11:00 AM"

    AttendanceEligibilityReason.OUT_OF_RANGE -> "You are outside the 50m office radius"
    AttendanceEligibilityReason.ALREADY_MARKED_TODAY ->
        "Attendance is already marked for today"
}

package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.domain.model.AttendanceStatus

fun AttendanceStatus.displayName(): String = when (this) {
    AttendanceStatus.SUCCESS -> "Success"
    AttendanceStatus.FAILED_OUT_OF_RANGE -> "Out of range"
    AttendanceStatus.FAILED_LOCATION_UNAVAILABLE -> "Location unavailable"
    AttendanceStatus.FAILED_PERMISSION_DENIED -> "Permission denied"
    AttendanceStatus.FAILED_OUTSIDE_ALLOWED_TIME -> "Outside allowed time"
}

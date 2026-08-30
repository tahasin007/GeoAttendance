package com.android.geoattendance.domain.model

enum class AttendanceStatus {
    SUCCESS,
    FAILED_OUT_OF_RANGE,
    FAILED_LOCATION_UNAVAILABLE,
    FAILED_PERMISSION_DENIED,
    FAILED_OUTSIDE_ALLOWED_TIME
}

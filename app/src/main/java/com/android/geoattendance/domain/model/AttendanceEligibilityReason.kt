package com.android.geoattendance.domain.model

enum class AttendanceEligibilityReason {
    ELIGIBLE,
    OFFICE_NOT_SET,
    PERMISSION_REQUIRED,
    LOCATION_DISABLED,
    LOCATION_UNAVAILABLE,
    OUTSIDE_ALLOWED_TIME,
    OUT_OF_RANGE,
    ALREADY_MARKED_TODAY
}

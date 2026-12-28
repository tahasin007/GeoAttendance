package com.android.geoattendance.domain.model

/** [attemptStatus] is what an attempt is saved as, or null when no attempt should be saved. */
enum class AttendanceEligibilityReason(val attemptStatus: AttendanceStatus?) {
    ELIGIBLE(AttendanceStatus.SUCCESS),
    OFFICE_NOT_SET(null),
    ALREADY_MARKED_TODAY(null),
    PERMISSION_REQUIRED(AttendanceStatus.FAILED_PERMISSION_DENIED),
    LOCATION_DISABLED(AttendanceStatus.FAILED_LOCATION_UNAVAILABLE),
    LOCATION_LOADING(AttendanceStatus.FAILED_LOCATION_UNAVAILABLE),
    LOCATION_UNAVAILABLE(AttendanceStatus.FAILED_LOCATION_UNAVAILABLE),
    OUTSIDE_ALLOWED_TIME(AttendanceStatus.FAILED_OUTSIDE_ALLOWED_TIME),
    OUT_OF_RANGE(AttendanceStatus.FAILED_OUT_OF_RANGE)
}

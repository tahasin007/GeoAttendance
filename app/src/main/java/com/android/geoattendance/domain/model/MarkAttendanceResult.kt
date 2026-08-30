package com.android.geoattendance.domain.model

sealed interface MarkAttendanceResult {
    data class Saved(val status: AttendanceStatus) : MarkAttendanceResult
    data object AlreadyMarkedToday : MarkAttendanceResult
}

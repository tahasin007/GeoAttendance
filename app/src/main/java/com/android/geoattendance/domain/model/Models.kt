package com.android.geoattendance.domain.model

data class OfficeLocation(val latitude: Double, val longitude: Double)

data class CurrentLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyInMeters: Float?
)

enum class AttendanceStatus {
    SUCCESS,
    FAILED_OUT_OF_RANGE,
    FAILED_LOCATION_UNAVAILABLE,
    FAILED_PERMISSION_DENIED,
    FAILED_OUTSIDE_ALLOWED_TIME
}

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

sealed interface LocationState {
    data object PermissionDenied : LocationState
    data object Disabled : LocationState
    data object Unavailable : LocationState
    data object Loading : LocationState
    data class Available(val location: CurrentLocation) : LocationState
}

data class AttendanceEligibility(
    val status: AttendanceStatus,
    val canSucceed: Boolean,
    val reason: String,
    val distanceInMeters: Double?
)

sealed interface MarkAttendanceResult {
    data class Saved(val status: AttendanceStatus) : MarkAttendanceResult
    data object AlreadyMarkedToday : MarkAttendanceResult
}

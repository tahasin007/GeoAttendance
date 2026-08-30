package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceEligibility
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.time.TimeProvider
import java.time.LocalTime
import javax.inject.Inject

class CheckAttendanceEligibilityUseCase @Inject constructor(private val timeProvider: TimeProvider) {
    operator fun invoke(
        permissionGranted: Boolean,
        locationState: LocationState,
        office: OfficeLocation?
    ): AttendanceEligibility {
        if (!permissionGranted || locationState is LocationState.PermissionDenied) {
            return failure(
                AttendanceStatus.FAILED_PERMISSION_DENIED,
                "Location permission is required"
            )
        }
        val current = (locationState as? LocationState.Available)?.location
            ?: return failure(
                AttendanceStatus.FAILED_LOCATION_UNAVAILABLE,
                if (locationState is LocationState.Disabled) "Turn on device location to continue" else "Current location is unavailable"
            )
        val now = timeProvider.now().atZone(timeProvider.zoneId()).toLocalTime()
        if (now !in START_TIME..<END_TIME) {
            return failure(
                AttendanceStatus.FAILED_OUTSIDE_ALLOWED_TIME,
                "Attendance is only allowed between 6:00 AM and 10:00 AM"
            )
        }
        if (office == null) {
            return failure(
                AttendanceStatus.FAILED_LOCATION_UNAVAILABLE,
                "Office location is not set"
            )
        }
        val distance = distanceMeters(office, current)
        return if (distance > MAX_DISTANCE_METERS) {
            AttendanceEligibility(
                AttendanceStatus.FAILED_OUT_OF_RANGE,
                false,
                "You are outside the 50m office radius",
                distance
            )
        } else {
            AttendanceEligibility(
                AttendanceStatus.SUCCESS,
                true,
                "You can mark attendance",
                distance
            )
        }
    }

    private fun failure(status: AttendanceStatus, reason: String) =
        AttendanceEligibility(status, false, reason, null)

    companion object {
        val START_TIME: LocalTime = LocalTime.of(6, 0)
        val END_TIME: LocalTime = LocalTime.of(10, 0)
        const val MAX_DISTANCE_METERS = 50.0
    }
}

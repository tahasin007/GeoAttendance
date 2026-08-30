package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceEligibility
import com.android.geoattendance.domain.model.AttendanceEligibilityReason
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
                AttendanceEligibilityReason.PERMISSION_REQUIRED
            )
        }
        val current = (locationState as? LocationState.Available)?.location
            ?: return failure(
                AttendanceStatus.FAILED_LOCATION_UNAVAILABLE,
                if (locationState is LocationState.Disabled) {
                    AttendanceEligibilityReason.LOCATION_DISABLED
                } else {
                    AttendanceEligibilityReason.LOCATION_UNAVAILABLE
                }
            )
        val now = timeProvider.now().atZone(timeProvider.zoneId()).toLocalTime()
        if (now !in START_TIME..<END_TIME) {
            return failure(
                AttendanceStatus.FAILED_OUTSIDE_ALLOWED_TIME,
                AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME
            )
        }
        if (office == null) {
            return failure(
                AttendanceStatus.FAILED_LOCATION_UNAVAILABLE,
                AttendanceEligibilityReason.OFFICE_NOT_SET
            )
        }
        val distance = distanceMeters(office, current)
        return if (distance > MAX_DISTANCE_METERS) {
            AttendanceEligibility(
                AttendanceStatus.FAILED_OUT_OF_RANGE,
                false,
                AttendanceEligibilityReason.OUT_OF_RANGE,
                distance
            )
        } else {
            AttendanceEligibility(
                AttendanceStatus.SUCCESS,
                true,
                AttendanceEligibilityReason.ELIGIBLE,
                distance
            )
        }
    }

    private fun failure(
        status: AttendanceStatus,
        reason: AttendanceEligibilityReason
    ) =
        AttendanceEligibility(status, false, reason, null)

    companion object {
        val START_TIME: LocalTime = LocalTime.of(6, 0)
        val END_TIME: LocalTime = LocalTime.of(11, 0)
        const val MAX_DISTANCE_METERS = 50.0
    }
}

package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceEligibility
import com.android.geoattendance.domain.model.AttendanceEligibilityReason
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.time.TimeProvider
import javax.inject.Inject

class CheckAttendanceEligibilityUseCase @Inject constructor(
    private val policy: AttendancePolicy,
    private val timeProvider: TimeProvider
) {
    operator fun invoke(
        office: OfficeLocation?,
        locationState: LocationState,
        alreadyMarkedToday: Boolean
    ): AttendanceEligibility {
        val location = (locationState as? LocationState.Available)?.location
        val distance = if (office != null && location != null) distanceMeters(office, location) else null
        val now = timeProvider.now().atZone(timeProvider.zoneId()).toLocalTime()

        val reason = when {
            office == null -> AttendanceEligibilityReason.OFFICE_NOT_SET
            alreadyMarkedToday -> AttendanceEligibilityReason.ALREADY_MARKED_TODAY
            distance == null -> locationState.missingLocationReason()
            !policy.isOpenAt(now) -> AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME
            !policy.isWithinRadius(distance) -> AttendanceEligibilityReason.OUT_OF_RANGE
            else -> AttendanceEligibilityReason.ELIGIBLE
        }
        return AttendanceEligibility(reason, distance)
    }

    private fun LocationState.missingLocationReason() = when (this) {
        LocationState.PermissionDenied -> AttendanceEligibilityReason.PERMISSION_REQUIRED
        LocationState.Disabled -> AttendanceEligibilityReason.LOCATION_DISABLED
        LocationState.Loading -> AttendanceEligibilityReason.LOCATION_LOADING
        LocationState.Unavailable,
        is LocationState.Available -> AttendanceEligibilityReason.LOCATION_UNAVAILABLE
    }
}

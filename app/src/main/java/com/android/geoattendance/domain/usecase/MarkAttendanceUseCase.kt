package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.MarkAttendanceResult
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.time.TimeProvider
import javax.inject.Inject

class MarkAttendanceUseCase @Inject constructor(
    private val repository: AttendanceRepository,
    private val locationRepository: LocationRepository,
    private val eligibilityUseCase: CheckAttendanceEligibilityUseCase,
    private val timeProvider: TimeProvider
) {
    suspend operator fun invoke(
        office: OfficeLocation,
        permissionGranted: Boolean
    ): MarkAttendanceResult {
        val today = timeProvider.todayEpochRange()
        if (
            repository.hasSuccessfulAttendanceBetween(
                startInclusive = today.startInclusive,
                endExclusive = today.endExclusive
            )
        ) {
            return MarkAttendanceResult.AlreadyMarkedToday
        }
        val currentLocationState = locationRepository.getCurrentLocationState(permissionGranted)
        val eligibility = eligibilityUseCase(permissionGranted, currentLocationState, office)
        val current = (currentLocationState as? LocationState.Available)?.location
        repository.addAttendance(
            AttendanceRecord(
                markedAt = timeProvider.now().toEpochMilli(),
                officeLatitude = office.latitude,
                officeLongitude = office.longitude,
                userLatitude = current?.latitude,
                userLongitude = current?.longitude,
                distanceInMeters = eligibility.distanceInMeters,
                accuracyInMeters = current?.accuracyInMeters,
                status = eligibility.status
            )
        )
        return MarkAttendanceResult.Saved(eligibility.status)
    }
}

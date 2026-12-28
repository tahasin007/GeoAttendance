package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.MarkAttendanceResult
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.time.TimeProvider
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class MarkAttendanceUseCase @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val locationRepository: LocationRepository,
    private val observeTodayAttendance: ObserveTodayAttendanceUseCase,
    private val checkEligibility: CheckAttendanceEligibilityUseCase,
    private val timeProvider: TimeProvider
) {
    suspend operator fun invoke(office: OfficeLocation): MarkAttendanceResult {
        val locationState = locationRepository.getCurrentLocation()
        val alreadyMarkedToday = observeTodayAttendance().first() != null
        val eligibility = checkEligibility(office, locationState, alreadyMarkedToday)
        val status = eligibility.reason.attemptStatus
            ?: return MarkAttendanceResult.AlreadyMarkedToday
        val location = (locationState as? LocationState.Available)?.location

        attendanceRepository.addAttendance(
            AttendanceRecord(
                markedAt = timeProvider.now().toEpochMilli(),
                officeLatitude = office.latitude,
                officeLongitude = office.longitude,
                userLatitude = location?.latitude,
                userLongitude = location?.longitude,
                distanceInMeters = eligibility.distanceInMeters,
                accuracyInMeters = location?.accuracyInMeters,
                status = status
            )
        )
        return MarkAttendanceResult.Saved(status)
    }
}

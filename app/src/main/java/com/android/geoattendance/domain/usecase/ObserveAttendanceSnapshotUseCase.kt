package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceSnapshot
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.repository.OfficeLocationRepository
import com.android.geoattendance.domain.time.ticks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ObserveAttendanceSnapshotUseCase @Inject constructor(
    private val officeRepository: OfficeLocationRepository,
    private val locationRepository: LocationRepository,
    private val observeTodayAttendance: ObserveTodayAttendanceUseCase,
    private val checkEligibility: CheckAttendanceEligibilityUseCase
) {
    operator fun invoke(): Flow<AttendanceSnapshot> = combine(
        officeRepository.observeOfficeLocation(),
        locationRepository.observeLocation(),
        observeTodayAttendance(),
        ticks()
    ) { office, locationState, todayAttendance, _ ->
        AttendanceSnapshot(
            office = office,
            locationState = locationState,
            todayAttendance = todayAttendance,
            eligibility = checkEligibility(office, locationState, todayAttendance != null)
        )
    }
}

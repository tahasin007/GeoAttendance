package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.repository.LocationRepository
import javax.inject.Inject

class SetOfficeLocationUseCase @Inject constructor(
    private val repository: AttendanceRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(permissionGranted: Boolean): Boolean {
        val location = locationRepository.getCurrentLocation(permissionGranted) ?: return false
        repository.setOfficeLocation(OfficeLocation(location.latitude, location.longitude))
        return true
    }
}

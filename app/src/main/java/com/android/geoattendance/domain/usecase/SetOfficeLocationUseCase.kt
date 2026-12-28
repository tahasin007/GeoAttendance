package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.repository.OfficeLocationRepository
import javax.inject.Inject

class SetOfficeLocationUseCase @Inject constructor(
    private val officeRepository: OfficeLocationRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): Boolean {
        val location = (locationRepository.getCurrentLocation() as? LocationState.Available)?.location
            ?: return false
        officeRepository.setOfficeLocation(OfficeLocation(location.latitude, location.longitude))
        return true
    }
}

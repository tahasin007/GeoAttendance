package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCurrentLocationUseCase @Inject constructor(private val repository: LocationRepository) {
    operator fun invoke(permissionGranted: Boolean): Flow<LocationState> =
        repository.observeLocation(permissionGranted)
}

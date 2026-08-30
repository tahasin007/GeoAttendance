package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ObserveDistanceFromOfficeUseCase @Inject constructor() {
    operator fun invoke(
        office: Flow<OfficeLocation?>,
        location: Flow<LocationState>
    ): Flow<Double?> = combine(office, location) { savedOffice, current ->
        if (savedOffice != null && current is LocationState.Available) {
            distanceMeters(savedOffice, current.location)
        } else null
    }
}

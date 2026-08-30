package com.android.geoattendance.domain.repository

import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.LocationState
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun observeLocation(permissionGranted: Boolean): Flow<LocationState>
    suspend fun getCurrentLocation(permissionGranted: Boolean): CurrentLocation?
    suspend fun getCurrentLocationState(permissionGranted: Boolean): LocationState
}

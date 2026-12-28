package com.android.geoattendance.domain.repository

import com.android.geoattendance.domain.model.LocationState
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun observeLocation(): Flow<LocationState>
    suspend fun getCurrentLocation(): LocationState
}

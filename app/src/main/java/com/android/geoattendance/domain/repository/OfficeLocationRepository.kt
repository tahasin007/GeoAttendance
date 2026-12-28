package com.android.geoattendance.domain.repository

import com.android.geoattendance.domain.model.OfficeLocation
import kotlinx.coroutines.flow.Flow

interface OfficeLocationRepository {
    fun observeOfficeLocation(): Flow<OfficeLocation?>
    suspend fun setOfficeLocation(location: OfficeLocation)
}

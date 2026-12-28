package com.android.geoattendance.data.repository

import com.android.geoattendance.data.local.OfficeLocationDao
import com.android.geoattendance.data.mapper.toDomain
import com.android.geoattendance.data.mapper.toEntity
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.OfficeLocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfficeLocationRepositoryImpl @Inject constructor(
    private val dao: OfficeLocationDao
) : OfficeLocationRepository {
    override fun observeOfficeLocation(): Flow<OfficeLocation?> = dao.observe().map { it?.toDomain() }

    override suspend fun setOfficeLocation(location: OfficeLocation) = dao.save(location.toEntity())
}

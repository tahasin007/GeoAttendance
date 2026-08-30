package com.android.geoattendance.data.repository

import com.android.geoattendance.data.local.GeoAttendanceDao
import com.android.geoattendance.data.mapper.toDomain
import com.android.geoattendance.data.mapper.toEntity
import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val dao: GeoAttendanceDao
) : AttendanceRepository {
    override fun observeOfficeLocation(): Flow<OfficeLocation?> =
        dao.observeOfficeLocation().map { it?.toDomain() }

    override suspend fun setOfficeLocation(location: OfficeLocation) =
        dao.setOfficeLocation(location.toEntity())

    override fun observeHistory(): Flow<List<AttendanceRecord>> =
        dao.observeAttendanceHistory().map { records -> records.map { it.toDomain() } }

    override suspend fun addAttendance(record: AttendanceRecord) =
        dao.insertAttendance(record.toEntity())

    override suspend fun hasSuccessfulAttendanceBetween(
        startInclusive: Long,
        endExclusive: Long
    ): Boolean = dao.hasSuccessfulAttendanceBetween(startInclusive, endExclusive)
}

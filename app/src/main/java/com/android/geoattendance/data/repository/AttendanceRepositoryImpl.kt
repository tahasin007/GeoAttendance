package com.android.geoattendance.data.repository

import com.android.geoattendance.data.local.AttendanceDao
import com.android.geoattendance.data.mapper.toDomain
import com.android.geoattendance.data.mapper.toEntity
import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val dao: AttendanceDao
) : AttendanceRepository {
    override fun observeHistory(): Flow<List<AttendanceRecord>> =
        dao.observeHistory().map { records -> records.map { it.toDomain() } }

    override fun observeSuccessfulAttendance(
        startInclusive: Long,
        endExclusive: Long
    ): Flow<AttendanceRecord?> =
        dao.observeSuccessfulAttendance(startInclusive, endExclusive).map { it?.toDomain() }

    override suspend fun addAttendance(record: AttendanceRecord) = dao.insert(record.toEntity())
}

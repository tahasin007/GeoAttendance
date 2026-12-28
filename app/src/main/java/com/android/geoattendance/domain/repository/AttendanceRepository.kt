package com.android.geoattendance.domain.repository

import com.android.geoattendance.domain.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

interface AttendanceRepository {
    fun observeHistory(): Flow<List<AttendanceRecord>>
    fun observeSuccessfulAttendance(startInclusive: Long, endExclusive: Long): Flow<AttendanceRecord?>
    suspend fun addAttendance(record: AttendanceRecord)
}

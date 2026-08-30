package com.android.geoattendance.domain.repository

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.OfficeLocation
import kotlinx.coroutines.flow.Flow

interface AttendanceRepository {
    fun observeOfficeLocation(): Flow<OfficeLocation?>
    suspend fun setOfficeLocation(location: OfficeLocation)
    fun observeHistory(): Flow<List<AttendanceRecord>>
    suspend fun addAttendance(record: AttendanceRecord)
    suspend fun hasSuccessfulAttendanceBetween(startInclusive: Long, endExclusive: Long): Boolean
}

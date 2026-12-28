package com.android.geoattendance.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY markedAt DESC, id DESC")
    fun observeHistory(): Flow<List<AttendanceRecordEntity>>

    @Query(
        "SELECT * FROM attendance_records " +
                "WHERE status = 'SUCCESS' AND markedAt >= :startInclusive AND markedAt < :endExclusive " +
                "ORDER BY markedAt LIMIT 1"
    )
    fun observeSuccessfulAttendance(startInclusive: Long, endExclusive: Long): Flow<AttendanceRecordEntity?>

    @Insert
    suspend fun insert(record: AttendanceRecordEntity)
}

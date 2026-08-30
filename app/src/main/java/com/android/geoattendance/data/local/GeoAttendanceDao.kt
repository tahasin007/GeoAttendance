package com.android.geoattendance.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GeoAttendanceDao {
    @Query("SELECT * FROM office_location WHERE id = 1")
    fun observeOfficeLocation(): Flow<OfficeLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setOfficeLocation(location: OfficeLocationEntity)

    @Query("SELECT * FROM attendance_records ORDER BY markedAt DESC, id DESC")
    fun observeAttendanceHistory(): Flow<List<AttendanceRecordEntity>>

    @Insert
    suspend fun insertAttendance(record: AttendanceRecordEntity)

    @Query(
        "SELECT EXISTS(SELECT 1 FROM attendance_records " +
                "WHERE status = 'SUCCESS' AND markedAt >= :startInclusive AND markedAt < :endExclusive)"
    )
    suspend fun hasSuccessfulAttendanceBetween(
        startInclusive: Long,
        endExclusive: Long
    ): Boolean
}

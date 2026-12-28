package com.android.geoattendance.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [OfficeLocationEntity::class, AttendanceRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GeoAttendanceDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun officeLocationDao(): OfficeLocationDao
}

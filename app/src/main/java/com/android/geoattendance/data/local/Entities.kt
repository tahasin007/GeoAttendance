package com.android.geoattendance.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "office_location")
data class OfficeLocationEntity(
    @PrimaryKey val id: Int = 1,
    val latitude: Double,
    val longitude: Double
)

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val markedAt: Long,
    val officeLatitude: Double,
    val officeLongitude: Double,
    val userLatitude: Double?,
    val userLongitude: Double?,
    val distanceInMeters: Double?,
    val accuracyInMeters: Float?,
    val status: String
)

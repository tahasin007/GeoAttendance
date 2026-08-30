package com.android.geoattendance.data.mapper

import com.android.geoattendance.data.local.AttendanceRecordEntity
import com.android.geoattendance.data.local.OfficeLocationEntity
import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.OfficeLocation

fun OfficeLocationEntity.toDomain() = OfficeLocation(latitude, longitude)
fun OfficeLocation.toEntity() = OfficeLocationEntity(latitude = latitude, longitude = longitude)

fun AttendanceRecordEntity.toDomain() = AttendanceRecord(
    id, markedAt, officeLatitude, officeLongitude, userLatitude, userLongitude,
    distanceInMeters, accuracyInMeters, AttendanceStatus.valueOf(status)
)

fun AttendanceRecord.toEntity() = AttendanceRecordEntity(
    id, markedAt, officeLatitude, officeLongitude, userLatitude, userLongitude,
    distanceInMeters, accuracyInMeters, status.name
)

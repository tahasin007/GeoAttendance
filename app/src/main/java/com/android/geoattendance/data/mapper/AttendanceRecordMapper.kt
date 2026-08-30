package com.android.geoattendance.data.mapper

import com.android.geoattendance.data.local.AttendanceRecordEntity
import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.AttendanceStatus

fun AttendanceRecordEntity.toDomain() = AttendanceRecord(
    id = id,
    markedAt = markedAt,
    officeLatitude = officeLatitude,
    officeLongitude = officeLongitude,
    userLatitude = userLatitude,
    userLongitude = userLongitude,
    distanceInMeters = distanceInMeters,
    accuracyInMeters = accuracyInMeters,
    status = AttendanceStatus.valueOf(status)
)

fun AttendanceRecord.toEntity() = AttendanceRecordEntity(
    id = id,
    markedAt = markedAt,
    officeLatitude = officeLatitude,
    officeLongitude = officeLongitude,
    userLatitude = userLatitude,
    userLongitude = userLongitude,
    distanceInMeters = distanceInMeters,
    accuracyInMeters = accuracyInMeters,
    status = status.name
)

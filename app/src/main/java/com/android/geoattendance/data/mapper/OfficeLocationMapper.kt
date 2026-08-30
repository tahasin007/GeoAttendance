package com.android.geoattendance.data.mapper

import com.android.geoattendance.data.local.OfficeLocationEntity
import com.android.geoattendance.domain.model.OfficeLocation

fun OfficeLocationEntity.toDomain() = OfficeLocation(latitude, longitude)

fun OfficeLocation.toEntity() = OfficeLocationEntity(
    latitude = latitude,
    longitude = longitude
)

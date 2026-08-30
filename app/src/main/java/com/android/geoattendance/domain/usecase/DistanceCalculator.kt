package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.OfficeLocation
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

fun distanceMeters(office: OfficeLocation, current: CurrentLocation): Double {
    val earthRadius = 6_371_000.0
    val latitudeDelta = Math.toRadians(current.latitude - office.latitude)
    val longitudeDelta = Math.toRadians(current.longitude - office.longitude)
    val a = sin(latitudeDelta / 2).pow(2) +
            cos(Math.toRadians(office.latitude)) * cos(Math.toRadians(current.latitude)) *
            sin(longitudeDelta / 2).pow(2)
    return earthRadius * 2 * atan2(sqrt(a), sqrt(1 - a))
}

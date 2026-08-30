package com.android.geoattendance.domain.model

data class CurrentLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyInMeters: Float?
)

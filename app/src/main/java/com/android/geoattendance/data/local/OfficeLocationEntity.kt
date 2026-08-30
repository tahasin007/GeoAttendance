package com.android.geoattendance.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "office_location")
data class OfficeLocationEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val latitude: Double,
    val longitude: Double
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

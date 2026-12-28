package com.android.geoattendance.di

import android.content.Context
import androidx.room.Room
import com.android.geoattendance.data.local.AttendanceDao
import com.android.geoattendance.data.local.GeoAttendanceDatabase
import com.android.geoattendance.data.local.OfficeLocationDao
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.time.TimeProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Instant
import java.time.ZoneId
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): GeoAttendanceDatabase =
        Room.databaseBuilder(context, GeoAttendanceDatabase::class.java, "geo_attendance.db")
            .build()

    @Provides
    fun attendanceDao(database: GeoAttendanceDatabase): AttendanceDao = database.attendanceDao()

    @Provides
    fun officeLocationDao(database: GeoAttendanceDatabase): OfficeLocationDao =
        database.officeLocationDao()

    @Provides
    @Singleton
    fun fusedLocationClient(@ApplicationContext context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @Provides
    fun attendancePolicy(): AttendancePolicy = AttendancePolicy()

    @Provides
    @Singleton
    fun timeProvider(): TimeProvider = object : TimeProvider {
        override fun now(): Instant = Instant.now()
        override fun zoneId(): ZoneId = ZoneId.systemDefault()
    }
}

package com.android.geoattendance.di

import com.android.geoattendance.data.repository.AttendanceRepositoryImpl
import com.android.geoattendance.data.repository.FusedLocationRepositoryImpl
import com.android.geoattendance.data.repository.OfficeLocationRepositoryImpl
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.repository.OfficeLocationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(impl: AttendanceRepositoryImpl): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindOfficeLocationRepository(impl: OfficeLocationRepositoryImpl): OfficeLocationRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(impl: FusedLocationRepositoryImpl): LocationRepository
}

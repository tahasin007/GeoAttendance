package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveOfficeLocationUseCase @Inject constructor(private val repository: AttendanceRepository) {
    operator fun invoke(): Flow<OfficeLocation?> = repository.observeOfficeLocation()
}

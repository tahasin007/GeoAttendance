package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAttendanceHistoryUseCase @Inject constructor(private val repository: AttendanceRepository) {
    operator fun invoke(): Flow<List<AttendanceRecord>> = repository.observeHistory()
}

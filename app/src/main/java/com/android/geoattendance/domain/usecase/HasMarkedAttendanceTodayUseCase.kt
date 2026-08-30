package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.time.TimeProvider
import javax.inject.Inject

class HasMarkedAttendanceTodayUseCase @Inject constructor(
    private val repository: AttendanceRepository,
    private val timeProvider: TimeProvider
) {
    suspend operator fun invoke(): Boolean {
        val range = timeProvider.todayEpochRange()
        return repository.hasSuccessfulAttendanceBetween(
            startInclusive = range.startInclusive,
            endExclusive = range.endExclusive
        )
    }
}

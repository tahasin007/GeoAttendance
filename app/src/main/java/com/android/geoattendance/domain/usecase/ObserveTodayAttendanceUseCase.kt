package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.time.TimeProvider
import com.android.geoattendance.domain.time.ticks
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveTodayAttendanceUseCase @Inject constructor(
    private val repository: AttendanceRepository,
    private val timeProvider: TimeProvider
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<AttendanceRecord?> = ticks()
        .map { timeProvider.todayEpochRange() }
        .distinctUntilChanged()
        .flatMapLatest { repository.observeSuccessfulAttendance(it.startInclusive, it.endExclusive) }
}

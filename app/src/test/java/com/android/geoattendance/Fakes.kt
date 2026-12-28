package com.android.geoattendance

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.domain.repository.AttendanceRepository
import com.android.geoattendance.domain.repository.LocationRepository
import com.android.geoattendance.domain.repository.OfficeLocationRepository
import com.android.geoattendance.domain.time.TimeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

val OFFICE = OfficeLocation(23.74979, 90.38422)
val AT_OFFICE = locationNorthOfOffice(meters = 0.0)

fun locationNorthOfOffice(meters: Double, accuracy: Float? = 10f) = LocationState.Available(
    CurrentLocation(OFFICE.latitude + Math.toDegrees(meters / 6_371_000.0), OFFICE.longitude, accuracy)
)

class FakeTimeProvider(var dateTime: LocalDateTime = at(8, 0)) : TimeProvider {
    override fun now(): Instant = dateTime.atZone(zoneId()).toInstant()
    override fun zoneId(): ZoneId = ZoneId.of("Asia/Dhaka")

    companion object {
        fun at(hour: Int, minute: Int, second: Int = 0): LocalDateTime =
            LocalDateTime.of(2026, 8, 30, hour, minute, second)
    }
}

class FakeAttendanceRepository : AttendanceRepository {
    val records = MutableStateFlow(emptyList<AttendanceRecord>())

    override fun observeHistory(): Flow<List<AttendanceRecord>> = records

    override fun observeSuccessfulAttendance(
        startInclusive: Long,
        endExclusive: Long
    ): Flow<AttendanceRecord?> = records.map { all ->
        all.firstOrNull {
            it.status == AttendanceStatus.SUCCESS && it.markedAt in startInclusive..<endExclusive
        }
    }

    override suspend fun addAttendance(record: AttendanceRecord) = records.update { it + record }
}

class FakeOfficeLocationRepository(office: OfficeLocation? = OFFICE) : OfficeLocationRepository {
    val office = MutableStateFlow(office)
    override fun observeOfficeLocation(): Flow<OfficeLocation?> = office
    override suspend fun setOfficeLocation(location: OfficeLocation) {
        office.value = location
    }
}

class FakeLocationRepository(state: LocationState = AT_OFFICE) : LocationRepository {
    val state = MutableStateFlow(state)
    override fun observeLocation(): Flow<LocationState> = state
    override suspend fun getCurrentLocation(): LocationState = state.value
}

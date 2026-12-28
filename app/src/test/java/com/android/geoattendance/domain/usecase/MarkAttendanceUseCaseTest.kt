package com.android.geoattendance.domain.usecase

import com.android.geoattendance.FakeAttendanceRepository
import com.android.geoattendance.FakeLocationRepository
import com.android.geoattendance.FakeTimeProvider
import com.android.geoattendance.OFFICE
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.MarkAttendanceResult
import com.android.geoattendance.locationNorthOfOffice
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarkAttendanceUseCaseTest {
    private val time = FakeTimeProvider()
    private val attendance = FakeAttendanceRepository()
    private val location = FakeLocationRepository()
    private val markAttendance = MarkAttendanceUseCase(
        attendance,
        location,
        ObserveTodayAttendanceUseCase(attendance, time),
        CheckAttendanceEligibilityUseCase(AttendancePolicy(), time),
        time
    )

    @Test
    fun `only one success is saved per day`() = runTest {
        assertEquals(MarkAttendanceResult.Saved(AttendanceStatus.SUCCESS), markAttendance(OFFICE))
        assertEquals(MarkAttendanceResult.AlreadyMarkedToday, markAttendance(OFFICE))
        assertEquals(1, attendance.records.value.size)

        time.dateTime = time.dateTime.plusDays(1)
        assertEquals(MarkAttendanceResult.Saved(AttendanceStatus.SUCCESS), markAttendance(OFFICE))
    }

    @Test
    fun `failed attempt is saved and does not block a later success`() = runTest {
        location.state.value = locationNorthOfOffice(200.0)
        assertEquals(
            MarkAttendanceResult.Saved(AttendanceStatus.FAILED_OUT_OF_RANGE),
            markAttendance(OFFICE)
        )
        location.state.value = locationNorthOfOffice(5.0)
        assertEquals(MarkAttendanceResult.Saved(AttendanceStatus.SUCCESS), markAttendance(OFFICE))
    }

    @Test
    fun `attempt without a location has no coordinates`() = runTest {
        location.state.value = LocationState.Unavailable
        markAttendance(OFFICE)
        val record = attendance.records.value.single()
        assertEquals(AttendanceStatus.FAILED_LOCATION_UNAVAILABLE, record.status)
        assertNull(record.userLatitude)
        assertNull(record.distanceInMeters)
    }
}

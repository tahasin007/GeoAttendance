package com.android.geoattendance.domain.usecase

import com.android.geoattendance.AT_OFFICE
import com.android.geoattendance.FakeTimeProvider
import com.android.geoattendance.FakeTimeProvider.Companion.at
import com.android.geoattendance.OFFICE
import com.android.geoattendance.domain.model.AttendanceEligibilityReason
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.locationNorthOfOffice
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class CheckAttendanceEligibilityUseCaseTest {
    private fun check(
        office: OfficeLocation? = OFFICE,
        location: LocationState = AT_OFFICE,
        alreadyMarked: Boolean = false,
        time: LocalDateTime = at(8, 0)
    ) = CheckAttendanceEligibilityUseCase(AttendancePolicy(), FakeTimeProvider(time))(
        office, location, alreadyMarked
    )

    @Test
    fun `time window includes 6 AM and excludes 11 AM`() {
        val outside = AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME
        val eligible = AttendanceEligibilityReason.ELIGIBLE
        assertEquals(outside, check(time = at(5, 59, 59)).reason)
        assertEquals(eligible, check(time = at(6, 0)).reason)
        assertEquals(eligible, check(time = at(10, 59, 59)).reason)
        assertEquals(outside, check(time = at(11, 0)).reason)
    }

    @Test
    fun `only locations within 50 meters are eligible`() {
        assertEquals(
            AttendanceEligibilityReason.ELIGIBLE,
            check(location = locationNorthOfOffice(49.9)).reason
        )
        assertEquals(
            AttendanceEligibilityReason.OUT_OF_RANGE,
            check(location = locationNorthOfOffice(50.1)).reason
        )
    }

    @Test
    fun `distance is still reported outside the time window`() {
        val result = check(location = locationNorthOfOffice(120.0), time = at(15, 0))
        assertEquals(AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME, result.reason)
        assertEquals(120.0, result.distanceInMeters!!, 0.01)
    }

    @Test
    fun `missing location is explained`() {
        mapOf(
            LocationState.PermissionDenied to AttendanceEligibilityReason.PERMISSION_REQUIRED,
            LocationState.Disabled to AttendanceEligibilityReason.LOCATION_DISABLED,
            LocationState.Loading to AttendanceEligibilityReason.LOCATION_LOADING,
            LocationState.Unavailable to AttendanceEligibilityReason.LOCATION_UNAVAILABLE
        ).forEach { (state, reason) -> assertEquals(reason, check(location = state).reason) }
    }

    @Test
    fun `missing office and earlier check-in block marking`() {
        assertEquals(AttendanceEligibilityReason.OFFICE_NOT_SET, check(office = null).reason)
        assertEquals(
            AttendanceEligibilityReason.ALREADY_MARKED_TODAY,
            check(alreadyMarked = true).reason
        )
    }
}

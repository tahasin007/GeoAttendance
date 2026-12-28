package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.FakeAttendanceRepository
import com.android.geoattendance.FakeLocationRepository
import com.android.geoattendance.FakeOfficeLocationRepository
import com.android.geoattendance.FakeTimeProvider
import com.android.geoattendance.FakeTimeProvider.Companion.at
import com.android.geoattendance.domain.model.AttendanceEligibilityReason
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.usecase.CheckAttendanceEligibilityUseCase
import com.android.geoattendance.domain.usecase.MarkAttendanceUseCase
import com.android.geoattendance.domain.usecase.ObserveAttendanceSnapshotUseCase
import com.android.geoattendance.domain.usecase.ObserveTodayAttendanceUseCase
import com.android.geoattendance.domain.usecase.SetOfficeLocationUseCase
import com.android.geoattendance.locationNorthOfOffice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val time = FakeTimeProvider()
    private val attendance = FakeAttendanceRepository()
    private val office = FakeOfficeLocationRepository()
    private val location = FakeLocationRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(): AttendanceViewModel {
        val policy = AttendancePolicy()
        val check = CheckAttendanceEligibilityUseCase(policy, time)
        val today = ObserveTodayAttendanceUseCase(attendance, time)
        return AttendanceViewModel(
            ObserveAttendanceSnapshotUseCase(office, location, today, check),
            SetOfficeLocationUseCase(office, location),
            MarkAttendanceUseCase(attendance, location, today, check, time),
            policy
        )
    }

    private fun TestScope.observe(viewModel: AttendanceViewModel) =
        backgroundScope.launch { viewModel.state.collect {} }

    @Test
    fun `double tap marks attendance once and shows today's check-in`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        observe(viewModel)
        runCurrent()
        assertTrue(viewModel.state.value.canMark)

        viewModel.onAction(AttendanceAction.MarkAttendance)
        viewModel.onAction(AttendanceAction.MarkAttendance)
        runCurrent()

        assertEquals(1, attendance.records.value.size)
        assertNotNull(viewModel.state.value.snapshot?.todayAttendance)
        assertFalse(viewModel.state.value.canMark)
        assertFalse(viewModel.state.value.isMarking)
        assertEquals("Attendance marked successfully", viewModel.state.value.message)
    }

    @Test
    fun `eligibility updates when the window closes without a new location`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        observe(viewModel)
        runCurrent()

        time.dateTime = at(11, 0)
        advanceTimeBy(31_000)

        assertEquals(
            AttendanceEligibilityReason.OUTSIDE_ALLOWED_TIME,
            viewModel.state.value.snapshot?.eligibility?.reason
        )
    }

    @Test
    fun `location is only observed while the screen is visible`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        val screen = observe(viewModel)
        runCurrent()
        assertEquals(1, location.state.subscriptionCount.value)

        screen.cancel()
        advanceTimeBy(5_001)
        assertEquals(0, location.state.subscriptionCount.value)
    }

    @Test
    fun `office is not saved without a location`() = runTest(dispatcher) {
        office.office.value = null
        location.state.value = LocationState.Unavailable
        val viewModel = createViewModel()
        observe(viewModel)
        viewModel.onAction(AttendanceAction.SetOfficeLocation)
        runCurrent()

        assertNull(office.office.value)
        assertEquals("Unable to get your current location", viewModel.state.value.message)
        assertFalse(viewModel.state.value.isSettingOffice)
    }

    @Test
    fun `accuracy worse than the radius is flagged`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        observe(viewModel)
        runCurrent()
        assertFalse(viewModel.state.value.hasWeakAccuracy)

        location.state.value = locationNorthOfOffice(0.0, accuracy = 2_000f)
        runCurrent()
        assertTrue(viewModel.state.value.hasWeakAccuracy)
    }
}

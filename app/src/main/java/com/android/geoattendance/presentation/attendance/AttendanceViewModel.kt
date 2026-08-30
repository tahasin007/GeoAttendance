package com.android.geoattendance.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.geoattendance.domain.model.AttendanceEligibilityReason
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.MarkAttendanceResult
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.usecase.CheckAttendanceEligibilityUseCase
import com.android.geoattendance.domain.usecase.HasMarkedAttendanceTodayUseCase
import com.android.geoattendance.domain.usecase.MarkAttendanceUseCase
import com.android.geoattendance.domain.usecase.ObserveCurrentLocationUseCase
import com.android.geoattendance.domain.usecase.ObserveOfficeLocationUseCase
import com.android.geoattendance.domain.usecase.SetOfficeLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    observeOffice: ObserveOfficeLocationUseCase,
    private val observeLocation: ObserveCurrentLocationUseCase,
    private val setOffice: SetOfficeLocationUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val hasMarkedAttendanceToday: HasMarkedAttendanceTodayUseCase,
    private val checkEligibility: CheckAttendanceEligibilityUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(AttendanceUiState())
    val state: StateFlow<AttendanceUiState> = _state.asStateFlow()
    private var locationJob: Job? = null

    init {
        viewModelScope.launch {
            observeOffice().collect { office ->
                _state.update { it.copy(office = office) }
                updateEligibility()
            }
        }
        viewModelScope.launch {
            while (true) {
                _state.update {
                    it.copy(hasMarkedAttendanceToday = hasMarkedAttendanceToday())
                }
                updateEligibility()
                delay(30_000.milliseconds)
            }
        }
    }

    fun onAction(action: AttendanceAction) {
        when (action) {
            is AttendanceAction.PermissionChanged -> updatePermission(action.granted)
            AttendanceAction.SetOfficeLocation -> setOfficeLocation()
            AttendanceAction.MarkAttendance -> mark()
            AttendanceAction.MessageShown -> _state.update { it.copy(message = null) }
        }
    }

    private fun updatePermission(granted: Boolean) {
        if (_state.value.permissionGranted == granted && locationJob?.isActive == true) return
        _state.update { it.copy(permissionGranted = granted) }
        restartLocation()
    }

    private fun restartLocation() {
        locationJob?.cancel()
        val granted = _state.value.permissionGranted
        locationJob = viewModelScope.launch {
            observeLocation(granted).collect { location ->
                _state.update {
                    it.copy(
                        locationState = location,
                        permissionGranted = if (location is LocationState.PermissionDenied) {
                            false
                        } else {
                            it.permissionGranted
                        }
                    )
                }
                updateEligibility()
            }
        }
    }

    private fun updateEligibility() {
        val state = _state.value
        val eligibility = if (state.office == null) null else if (state.hasMarkedAttendanceToday) {
            checkEligibility(state.permissionGranted, state.locationState, state.office).copy(
                canSucceed = false,
                reason = AttendanceEligibilityReason.ALREADY_MARKED_TODAY
            )
        } else {
            checkEligibility(state.permissionGranted, state.locationState, state.office)
        }
        _state.update { it.copy(eligibility = eligibility) }
    }

    private fun setOfficeLocation() {
        if (_state.value.isSettingOffice) return
        viewModelScope.launch {
            _state.update { it.copy(isSettingOffice = true) }
            val saved = setOffice(_state.value.permissionGranted)
            _state.update {
                it.copy(
                    isSettingOffice = false,
                    message = if (saved) "Office location saved" else "Unable to get your current location"
                )
            }
        }
    }

    private fun mark() {
        val snapshot = _state.value
        val office = snapshot.office ?: return
        if (
            snapshot.isMarking ||
            snapshot.hasMarkedAttendanceToday ||
            snapshot.eligibility?.canSucceed != true
        ) return
        viewModelScope.launch {
            _state.update { it.copy(isMarking = true) }
            val result = markAttendance(office, snapshot.permissionGranted)
            _state.update {
                when (result) {
                    MarkAttendanceResult.AlreadyMarkedToday -> it.copy(
                        isMarking = false,
                        hasMarkedAttendanceToday = true,
                        message = "Attendance is already marked for today"
                    )

                    is MarkAttendanceResult.Saved -> it.copy(
                        isMarking = false,
                        hasMarkedAttendanceToday = result.status == AttendanceStatus.SUCCESS || it.hasMarkedAttendanceToday,
                        message = if (result.status == AttendanceStatus.SUCCESS) {
                            "Attendance marked successfully"
                        } else {
                            "Attempt saved: ${result.status.displayName()}"
                        }
                    )
                }
            }
            updateEligibility()
        }
    }
}

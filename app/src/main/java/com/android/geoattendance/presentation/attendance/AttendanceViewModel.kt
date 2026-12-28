package com.android.geoattendance.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.domain.model.MarkAttendanceResult
import com.android.geoattendance.domain.usecase.MarkAttendanceUseCase
import com.android.geoattendance.domain.usecase.ObserveAttendanceSnapshotUseCase
import com.android.geoattendance.domain.usecase.SetOfficeLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    observeSnapshot: ObserveAttendanceSnapshotUseCase,
    private val setOffice: SetOfficeLocationUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    policy: AttendancePolicy
) : ViewModel() {
    private val operations = MutableStateFlow(Operations())

    // WhileSubscribed stops location updates once the screen is no longer visible.
    val state: StateFlow<AttendanceUiState> =
        combine(observeSnapshot(), operations) { snapshot, operations ->
            AttendanceUiState(
                policy = policy,
                snapshot = snapshot,
                isSettingOffice = operations.isSettingOffice,
                isMarking = operations.isMarking,
                message = operations.message
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            AttendanceUiState(policy)
        )

    fun onAction(action: AttendanceAction) {
        when (action) {
            AttendanceAction.SetOfficeLocation -> setOfficeLocation()
            AttendanceAction.MarkAttendance -> mark()
            AttendanceAction.MessageShown -> operations.update { it.copy(message = null) }
        }
    }

    private fun setOfficeLocation() {
        if (operations.value.isSettingOffice) return
        operations.update { it.copy(isSettingOffice = true) }
        viewModelScope.launch {
            try {
                val saved = setOffice()
                showMessage(
                    if (saved) "Office location saved" else "Unable to get your current location"
                )
            } finally {
                operations.update { it.copy(isSettingOffice = false) }
            }
        }
    }

    private fun mark() {
        val office = state.value.snapshot?.office ?: return
        if (!state.value.canMark || operations.value.isMarking) return
        operations.update { it.copy(isMarking = true) }
        viewModelScope.launch {
            try {
                showMessage(markAttendance(office).displayMessage())
            } finally {
                operations.update { it.copy(isMarking = false) }
            }
        }
    }

    private fun showMessage(message: String) = operations.update { it.copy(message = message) }

    private fun MarkAttendanceResult.displayMessage(): String = when (this) {
        MarkAttendanceResult.AlreadyMarkedToday -> "Attendance is already marked for today"
        is MarkAttendanceResult.Saved -> if (status == AttendanceStatus.SUCCESS) {
            "Attendance marked successfully"
        } else {
            "Attempt saved: ${status.displayName()}"
        }
    }

    private data class Operations(
        val isSettingOffice: Boolean = false,
        val isMarking: Boolean = false,
        val message: String? = null
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

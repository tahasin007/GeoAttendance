package com.android.geoattendance.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.geoattendance.domain.usecase.ObserveAttendanceHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AttendanceHistoryViewModel @Inject constructor(
    observeHistory: ObserveAttendanceHistoryUseCase
) : ViewModel() {
    val state: StateFlow<AttendanceHistoryUiState> = observeHistory()
        .map { AttendanceHistoryUiState.Loaded(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AttendanceHistoryUiState.Loading
        )
}

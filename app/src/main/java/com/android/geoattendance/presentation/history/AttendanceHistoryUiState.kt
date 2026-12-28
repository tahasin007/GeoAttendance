package com.android.geoattendance.presentation.history

import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.AttendanceStatus

sealed interface AttendanceHistoryUiState {
    data object Loading : AttendanceHistoryUiState

    data class Loaded(val records: List<AttendanceRecord>) : AttendanceHistoryUiState {
        val successCount: Int = records.count { it.status == AttendanceStatus.SUCCESS }
        val failedCount: Int = records.size - successCount
    }
}

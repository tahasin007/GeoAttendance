package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.domain.model.AttendanceEligibility
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation

data class AttendanceUiState(
    val office: OfficeLocation? = null,
    val locationState: LocationState = LocationState.PermissionDenied,
    val permissionGranted: Boolean = false,
    val eligibility: AttendanceEligibility? = null,
    val isSettingOffice: Boolean = false,
    val isMarking: Boolean = false,
    val hasMarkedAttendanceToday: Boolean = false,
    val message: String? = null
)

package com.android.geoattendance.presentation.attendance

import com.android.geoattendance.domain.model.AttendancePolicy
import com.android.geoattendance.domain.model.AttendanceSnapshot
import com.android.geoattendance.domain.model.LocationState

/** [snapshot] is null until the first data has loaded. */
data class AttendanceUiState(
    val policy: AttendancePolicy = AttendancePolicy(),
    val snapshot: AttendanceSnapshot? = null,
    val isSettingOffice: Boolean = false,
    val isMarking: Boolean = false,
    val message: String? = null
) {
    val canMark: Boolean get() = snapshot?.eligibility?.canMark == true && !isMarking

    val hasWeakAccuracy: Boolean
        get() = (snapshot?.locationState as? LocationState.Available)
            ?.let { !policy.isAccurateEnough(it.location) } == true
}

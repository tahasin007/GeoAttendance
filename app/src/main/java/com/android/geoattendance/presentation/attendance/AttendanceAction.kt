package com.android.geoattendance.presentation.attendance

sealed interface AttendanceAction {
    data class PermissionChanged(val granted: Boolean) : AttendanceAction
    data object SetOfficeLocation : AttendanceAction
    data object MarkAttendance : AttendanceAction
    data object MessageShown : AttendanceAction
}

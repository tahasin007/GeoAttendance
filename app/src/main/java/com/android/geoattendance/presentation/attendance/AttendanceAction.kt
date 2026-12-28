package com.android.geoattendance.presentation.attendance

sealed interface AttendanceAction {
    data object SetOfficeLocation : AttendanceAction
    data object MarkAttendance : AttendanceAction
    data object MessageShown : AttendanceAction
}

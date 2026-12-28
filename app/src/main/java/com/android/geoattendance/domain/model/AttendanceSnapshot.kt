package com.android.geoattendance.domain.model

data class AttendanceSnapshot(
    val office: OfficeLocation?,
    val locationState: LocationState,
    val todayAttendance: AttendanceRecord?,
    val eligibility: AttendanceEligibility
)

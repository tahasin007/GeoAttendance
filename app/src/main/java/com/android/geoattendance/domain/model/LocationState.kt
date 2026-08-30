package com.android.geoattendance.domain.model

sealed interface LocationState {
    data object PermissionDenied : LocationState
    data object Disabled : LocationState
    data object Unavailable : LocationState
    data object Loading : LocationState
    data class Available(val location: CurrentLocation) : LocationState
}

package com.android.geoattendance.presentation.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.model.OfficeLocation
import com.android.geoattendance.presentation.components.ButtonLabel
import com.android.geoattendance.presentation.components.GradientHeroCard
import com.android.geoattendance.presentation.components.Pill
import com.android.geoattendance.presentation.components.SectionCard
import com.android.geoattendance.presentation.components.TopBarTitle
import com.android.geoattendance.presentation.format.formatCoordinates
import com.android.geoattendance.presentation.format.formatTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AttendanceScreen(
    state: AttendanceUiState,
    snackbarHostState: SnackbarHostState,
    onHistory: () -> Unit,
    onSetOffice: () -> Unit,
    onMark: () -> Unit,
    onPermission: () -> Unit,
    onLocationSettings: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { TopBarTitle("GeoAttendance", "Office check-in") },
                actions = {
                    IconButton(onClick = onHistory) {
                        Icon(Icons.Default.History, "Attendance history")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusCard(state)
            OfficeCard(
                office = state.snapshot?.office,
                isSaving = state.isSettingOffice,
                onSetOffice = onSetOffice
            )
            CurrentLocationCard(
                locationState = state.snapshot?.locationState ?: LocationState.Loading,
                hasWeakAccuracy = state.hasWeakAccuracy,
                onPermission = onPermission,
                onLocationSettings = onLocationSettings
            )
            Button(
                onClick = onMark,
                enabled = state.canMark,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                ButtonLabel("Mark Attendance", Icons.Default.CheckCircle, state.isMarking)
            }
            Text(
                with(state.policy) {
                    "Attendance is open from ${startTime.formatTime()} to ${endTime.formatTime()} " +
                            "while you are within ${radiusInMeters.roundToInt()} m of the saved office."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatusCard(state: AttendanceUiState) {
    val snapshot = state.snapshot
    val todayAttendance = snapshot?.todayAttendance
    val distance = snapshot?.eligibility?.distanceInMeters
    val canMark = snapshot?.eligibility?.canMark == true

    GradientHeroCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                "Live office distance",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        Text(
            when {
                snapshot == null -> "Loading…"
                snapshot.office == null -> "Set your office location"
                distance != null -> "${distance.roundToInt()} m away"
                else -> "Waiting for location"
            },
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
        if (snapshot != null) {
            Text(
                snapshot.eligibility.reason.displayMessage(state.policy),
                color = Color.White.copy(alpha = .9f)
            )
            Pill(
                when {
                    todayAttendance != null -> "Checked in at ${formatTime(todayAttendance.markedAt)}"
                    canMark -> "Ready to mark"
                    else -> "Not eligible now"
                },
                positive = todayAttendance != null || canMark
            )
        }
    }
}

@Composable
private fun OfficeCard(office: OfficeLocation?, isSaving: Boolean, onSetOffice: () -> Unit) {
    SectionCard(
        "Office location",
        if (office == null) "No office saved on this device" else "Saved locally on this device",
        Icons.Default.Business
    ) {
        office?.let {
            Text(
                formatCoordinates(it.latitude, it.longitude),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Button(onClick = onSetOffice, enabled = !isSaving, modifier = Modifier.fillMaxWidth()) {
            ButtonLabel(
                if (office == null) "Set Office Location" else "Update Office Location",
                Icons.Default.MyLocation,
                isSaving
            )
        }
    }
}

@Composable
private fun CurrentLocationCard(
    locationState: LocationState,
    hasWeakAccuracy: Boolean,
    onPermission: () -> Unit,
    onLocationSettings: () -> Unit
) {
    SectionCard("Current location", locationState.description(), Icons.Default.GpsFixed) {
        when (locationState) {
            is LocationState.Available -> LocationDetails(locationState.location, hasWeakAccuracy)

            LocationState.PermissionDenied -> OutlinedButton(
                onClick = onPermission,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Grant Location Permission") }

            LocationState.Disabled -> OutlinedButton(
                onClick = onLocationSettings,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open Location Settings") }

            LocationState.Loading, LocationState.Unavailable -> Unit
        }
    }
}

@Composable
private fun LocationDetails(location: CurrentLocation, hasWeakAccuracy: Boolean) {
    Text(formatCoordinates(location.latitude, location.longitude))
    location.accuracyInMeters?.let { accuracy ->
        Text(
            "Accuracy: ±${accuracy.roundToInt()} m",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (hasWeakAccuracy) {
        Text(
            "Weak accuracy: the distance may be wrong. Move to an open area and allow precise location.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

private fun LocationState.description(): String = when (this) {
    LocationState.PermissionDenied -> "Location permission is required"
    LocationState.Disabled -> "Device location is turned off"
    LocationState.Unavailable -> "Current location is unavailable"
    LocationState.Loading -> "Finding your current position…"
    is LocationState.Available -> "Location updates are active"
}

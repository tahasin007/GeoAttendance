package com.android.geoattendance.presentation.attendance

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.presentation.components.GradientHeroCard
import com.android.geoattendance.presentation.components.Pill
import com.android.geoattendance.presentation.components.SectionCard
import kotlin.math.roundToInt

@Composable
fun AttendanceRoute(
    onHistory: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }

    fun hasPermission(): Boolean = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionRequested = true
        viewModel.onAction(AttendanceAction.PermissionChanged(result.values.any { it }))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAction(AttendanceAction.PermissionChanged(hasPermission()))
                viewModel.onAction(AttendanceAction.RefreshLocation)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onAction(AttendanceAction.MessageShown)
        }
    }

    val activity = context as? Activity
    val permanentlyDenied = permissionRequested && !hasPermission() && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) &&
            !ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

    AttendanceScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onHistory = onHistory,
        onSetOffice = {
            if (hasPermission()) viewModel.onAction(AttendanceAction.SetOfficeLocation)
            else permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        },
        onMark = { viewModel.onAction(AttendanceAction.MarkAttendance) },
        onPermission = {
            if (permanentlyDenied) {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri()
                    )
                )
            } else permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        },
        onLocationSettings = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendanceScreen(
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
                title = {
                    Column {
                        Text("GeoAttendance"); Text(
                        "Office check-in",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    }
                },
                actions = {
                    IconButton(onClick = onHistory) {
                        Icon(
                            Icons.Default.History,
                            "Attendance history"
                        )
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
            val distance = state.eligibility?.distanceInMeters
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
                        state.office == null -> "Set your office location"
                        distance != null -> "${distance.roundToInt()} m away"
                        else -> "Waiting for location"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    state.eligibility?.reason ?: "Office location is not set",
                    color = Color.White.copy(alpha = .9f)
                )
                Pill(
                    if (state.eligibility?.canSucceed == true) "Ready to mark" else "Not eligible now",
                    state.eligibility?.canSucceed == true
                )
            }

            SectionCard(
                "Office location",
                if (state.office == null) "No office saved on this device" else "Saved locally on this device",
                Icons.Default.Business
            ) {
                state.office?.let {
                    Text(
                        "${it.latitude.formatCoordinate()}, ${it.longitude.formatCoordinate()}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Button(
                    onClick = onSetOffice,
                    enabled = !state.isSettingOffice,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isSettingOffice) CircularProgressIndicator(
                        Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    ) else Icon(Icons.Default.MyLocation, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.office == null) "Set Office Location" else "Update Office Location")
                }
            }

            SectionCard(
                "Current location",
                locationDescription(state.locationState),
                Icons.Default.GpsFixed
            ) {
                val current = (state.locationState as? LocationState.Available)?.location
                current?.let {
                    Text("${it.latitude.formatCoordinate()}, ${it.longitude.formatCoordinate()}")
                    it.accuracyInMeters?.let { accuracy ->
                        Text(
                            "Accuracy: ±${accuracy.roundToInt()} m",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                when {
                    !state.permissionGranted -> OutlinedButton(
                        onClick = onPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Grant Location Permission") }

                    state.locationState is LocationState.Disabled -> OutlinedButton(
                        onClick = onLocationSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Open Location Settings") }
                }
            }

            Button(
                onClick = onMark,
                enabled = state.office != null && !state.isMarking && !state.hasMarkedAttendanceToday,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isMarking) CircularProgressIndicator(
                    Modifier.size(20.dp),
                    strokeWidth = 2.dp
                ) else Icon(Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp)); Text("Mark Attendance")
            }
            Text(
                "Attendance succeeds from 6:00 AM to 10:00 AM while you are within 50 m of the saved office.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

private fun locationDescription(state: LocationState): String = when (state) {
    LocationState.PermissionDenied -> "Location permission is required"
    LocationState.Disabled -> "Device location is turned off"
    LocationState.Unavailable -> "Current location is unavailable"
    LocationState.Loading -> "Finding your current position…"
    is LocationState.Available -> "Location updates are active"
}

private fun Double.formatCoordinate() = "%.6f".format(this)

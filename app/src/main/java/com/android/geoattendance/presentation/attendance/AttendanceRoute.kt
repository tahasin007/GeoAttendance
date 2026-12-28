package com.android.geoattendance.presentation.attendance

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AttendanceRoute(
    onHistory: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    var setOfficeWhenGranted by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionRequested = true
        if (setOfficeWhenGranted && result.values.any { it }) {
            viewModel.onAction(AttendanceAction.SetOfficeLocation)
        }
        setOfficeWhenGranted = false
    }

    // Android ignores further requests once permission is permanently denied, so use app settings.
    fun requestPermission(setOfficeAfterwards: Boolean) {
        if (permissionRequested && context.isLocationPermissionPermanentlyDenied()) {
            context.openAppSettings()
        } else {
            setOfficeWhenGranted = setOfficeAfterwards
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onAction(AttendanceAction.MessageShown)
        }
    }

    AttendanceScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onHistory = onHistory,
        onSetOffice = {
            if (context.hasLocationPermission()) {
                viewModel.onAction(AttendanceAction.SetOfficeLocation)
            } else {
                requestPermission(setOfficeAfterwards = true)
            }
        },
        onMark = { viewModel.onAction(AttendanceAction.MarkAttendance) },
        onPermission = { requestPermission(setOfficeAfterwards = false) },
        onLocationSettings = {
            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
    )
}

private fun Context.openAppSettings() = startActivity(
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
)

private fun Context.hasLocationPermission(): Boolean = LOCATION_PERMISSIONS.any {
    ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
}

private fun Context.isLocationPermissionPermanentlyDenied(): Boolean =
    this is Activity && !hasLocationPermission() && LOCATION_PERMISSIONS.none {
        ActivityCompat.shouldShowRequestPermissionRationale(this, it)
    }

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

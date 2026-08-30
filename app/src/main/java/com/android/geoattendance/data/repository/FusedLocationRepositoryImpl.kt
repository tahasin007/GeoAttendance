package com.android.geoattendance.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.repository.LocationRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class FusedLocationRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationRepository {

    @SuppressLint("MissingPermission")
    override fun observeLocation(permissionGranted: Boolean): Flow<LocationState> = callbackFlow {
        if (!permissionGranted || !hasPermission()) {
            trySend(LocationState.PermissionDenied)
            close()
            return@callbackFlow
        }
        if (!isLocationEnabled()) {
            trySend(LocationState.Disabled)
            close()
            return@callbackFlow
        }

        trySend(LocationState.Loading)
        var hasDeliveredLocation = false
        var accessWasBlocked = false
        val unavailableJob = launch {
            delay(INITIAL_LOCATION_TIMEOUT_MILLIS.milliseconds)
            if (!hasDeliveredLocation) trySend(LocationState.Unavailable)
        }
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL_MILLIS
        )
            .setMinUpdateIntervalMillis(MIN_LOCATION_UPDATE_INTERVAL_MILLIS)
            .setWaitForAccurateLocation(false)
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (!hasPermission()) {
                    accessWasBlocked = true
                    trySend(LocationState.PermissionDenied)
                    return
                }
                if (!isLocationEnabled()) {
                    accessWasBlocked = true
                    trySend(LocationState.Disabled)
                    return
                }
                val location = result.lastLocation ?: return
                accessWasBlocked = false
                hasDeliveredLocation = true
                unavailableJob.cancel()
                trySend(LocationState.Available(location.toDomain()))
            }
        }

        val accessMonitorJob = launch {
            while (true) {
                delay(LOCATION_ACCESS_CHECK_INTERVAL_MILLIS)
                when {
                    !hasPermission() -> {
                        accessWasBlocked = true
                        trySend(LocationState.PermissionDenied)
                    }
                    !isLocationEnabled() -> {
                        accessWasBlocked = true
                        trySend(LocationState.Disabled)
                    }
                    accessWasBlocked -> {
                        accessWasBlocked = false
                        trySend(LocationState.Loading)
                    }
                }
            }
        }

        try {
            client.requestLocationUpdates(request, callback, context.mainLooper)
        } catch (_: SecurityException) {
            trySend(LocationState.PermissionDenied)
            close()
        }

        awaitClose {
            unavailableJob.cancel()
            accessMonitorJob.cancel()
            client.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(permissionGranted: Boolean): CurrentLocation? {
        return (getCurrentLocationState(permissionGranted) as? LocationState.Available)?.location
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocationState(permissionGranted: Boolean): LocationState {
        if (!permissionGranted || !hasPermission()) return LocationState.PermissionDenied
        if (!isLocationEnabled()) return LocationState.Disabled
        return try {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .await()
                ?.let { LocationState.Available(it.toDomain()) }
                ?: LocationState.Unavailable
        } catch (_: SecurityException) {
            LocationState.PermissionDenied
        } catch (_: Exception) {
            LocationState.Unavailable
        }
    }

    private fun isLocationEnabled(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

    private fun android.location.Location.toDomain() = CurrentLocation(
        latitude = latitude,
        longitude = longitude,
        accuracyInMeters = accuracy
    )

    private companion object {
        const val LOCATION_UPDATE_INTERVAL_MILLIS = 5_000L
        const val MIN_LOCATION_UPDATE_INTERVAL_MILLIS = 2_000L
        const val INITIAL_LOCATION_TIMEOUT_MILLIS = 15_000L
        const val LOCATION_ACCESS_CHECK_INTERVAL_MILLIS = 1_000L
    }
}

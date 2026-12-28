package com.android.geoattendance.data.repository

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.android.geoattendance.data.location.LocationAccess
import com.android.geoattendance.data.location.LocationAccessChecker
import com.android.geoattendance.domain.model.CurrentLocation
import com.android.geoattendance.domain.model.LocationState
import com.android.geoattendance.domain.repository.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class FusedLocationRepositoryImpl @Inject constructor(
    private val client: FusedLocationProviderClient,
    private val accessChecker: LocationAccessChecker
) : LocationRepository {

    override fun observeLocation(): Flow<LocationState> =
        accessChecker.observe().flatMapLatest { access ->
            access.blockedState()?.let { flowOf(it) } ?: locationUpdates()
        }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationState {
        accessChecker.current().blockedState()?.let { return it }
        val cancellation = CancellationTokenSource()
        return try {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
                .await(cancellation)
                ?.let { LocationState.Available(it.toDomain()) }
                ?: LocationState.Unavailable
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            LocationState.PermissionDenied
        } catch (_: Exception) {
            LocationState.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private fun locationUpdates(): Flow<LocationState> = callbackFlow {
        trySend(LocationState.Loading)
        val firstFixTimeout = launch {
            delay(FIRST_FIX_TIMEOUT)
            trySend(LocationState.Unavailable)
        }
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                firstFixTimeout.cancel()
                trySend(LocationState.Available(location.toDomain()))
            }
        }
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, UPDATE_INTERVAL_MILLIS)
            .setMinUpdateIntervalMillis(MIN_UPDATE_INTERVAL_MILLIS)
            .setWaitForAccurateLocation(false)
            .build()

        try {
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            firstFixTimeout.cancel()
            trySend(LocationState.PermissionDenied)
        }
        awaitClose { client.removeLocationUpdates(callback) }
    }

    private fun LocationAccess.blockedState(): LocationState? = when (this) {
        LocationAccess.PERMISSION_DENIED -> LocationState.PermissionDenied
        LocationAccess.DISABLED -> LocationState.Disabled
        LocationAccess.APPROXIMATE, LocationAccess.PRECISE -> null
    }

    private fun Location.toDomain() = CurrentLocation(
        latitude = latitude,
        longitude = longitude,
        accuracyInMeters = if (hasAccuracy()) accuracy else null
    )

    private companion object {
        const val UPDATE_INTERVAL_MILLIS = 5_000L
        const val MIN_UPDATE_INTERVAL_MILLIS = 2_000L
        val FIRST_FIX_TIMEOUT = 15.seconds
    }
}

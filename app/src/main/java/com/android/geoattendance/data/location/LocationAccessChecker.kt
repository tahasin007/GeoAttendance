package com.android.geoattendance.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

enum class LocationAccess { PERMISSION_DENIED, DISABLED, APPROXIMATE, PRECISE }

class LocationAccessChecker @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun current(): LocationAccess {
        val precise = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        val approximate = isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        return when {
            !precise && !approximate -> LocationAccess.PERMISSION_DENIED
            !isLocationEnabled() -> LocationAccess.DISABLED
            precise -> LocationAccess.PRECISE
            else -> LocationAccess.APPROXIMATE
        }
    }

    // Android has no callback for permission changes, so access is polled while observed.
    fun observe(): Flow<LocationAccess> = flow {
        while (true) {
            emit(current())
            delay(CHECK_INTERVAL)
        }
    }.distinctUntilChanged()

    private fun isLocationEnabled(): Boolean = LocationManagerCompat.isLocationEnabled(
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    )

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private companion object {
        val CHECK_INTERVAL = 1.seconds
    }
}

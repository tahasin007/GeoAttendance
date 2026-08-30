package com.android.geoattendance.domain.time

import java.time.Instant
import java.time.ZoneId

interface TimeProvider {
    fun now(): Instant
    fun zoneId(): ZoneId
}

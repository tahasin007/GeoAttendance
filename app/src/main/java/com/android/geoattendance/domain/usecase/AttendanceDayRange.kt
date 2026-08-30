package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.time.TimeProvider

internal data class EpochRange(
    val startInclusive: Long,
    val endExclusive: Long
)

internal fun TimeProvider.todayEpochRange(): EpochRange {
    val today = now().atZone(zoneId()).toLocalDate()
    val start = today.atStartOfDay(zoneId()).toInstant().toEpochMilli()
    val endExclusive = today.plusDays(1).atStartOfDay(zoneId()).toInstant().toEpochMilli()
    return EpochRange(startInclusive = start, endExclusive = endExclusive)
}

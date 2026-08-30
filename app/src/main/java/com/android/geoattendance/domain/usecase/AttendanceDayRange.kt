package com.android.geoattendance.domain.usecase

import com.android.geoattendance.domain.time.TimeProvider

internal fun TimeProvider.todayEpochRange(): LongRange {
    val today = now().atZone(zoneId()).toLocalDate()
    val start = today.atStartOfDay(zoneId()).toInstant().toEpochMilli()
    val endExclusive = today.plusDays(1).atStartOfDay(zoneId()).toInstant().toEpochMilli()
    return start until endExclusive
}

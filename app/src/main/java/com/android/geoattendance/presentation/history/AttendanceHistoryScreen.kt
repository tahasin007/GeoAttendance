package com.android.geoattendance.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.android.geoattendance.domain.model.AttendanceRecord
import com.android.geoattendance.domain.model.AttendanceStatus
import com.android.geoattendance.presentation.attendance.displayName
import com.android.geoattendance.presentation.components.GradientHeroCard
import com.android.geoattendance.presentation.components.Pill
import com.android.geoattendance.presentation.components.TopBarTitle
import com.android.geoattendance.presentation.format.formatCoordinates
import com.android.geoattendance.presentation.format.formatDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AttendanceHistoryScreen(state: AttendanceHistoryUiState, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                title = { TopBarTitle("Attendance history", "Your submitted attempts") }
            )
        }
    ) { padding ->
        when (state) {
            AttendanceHistoryUiState.Loading -> Unit
            is AttendanceHistoryUiState.Loaded -> if (state.records.isEmpty()) {
                EmptyHistory(Modifier.padding(padding))
            } else {
                HistoryList(state, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                Icons.Default.History,
                null,
                Modifier
                    .padding(20.dp)
                    .size(38.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(18.dp))
        Text("No attendance attempts yet", style = MaterialTheme.typography.titleLarge)
        Text(
            "Only attempts you submit will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HistoryList(history: AttendanceHistoryUiState.Loaded, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientHeroCard {
                Text(
                    "Attempt overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HistoryMetric("Successful", history.successCount, Modifier.weight(1f))
                    HistoryMetric("Failed", history.failedCount, Modifier.weight(1f))
                }
            }
        }
        items(history.records, key = { it.id }) { AttendanceRecordCard(it) }
    }
}

@Composable
private fun HistoryMetric(label: String, value: Int, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(18.dp), color = Color.Black.copy(alpha = .18f)) {
        Column(Modifier.padding(14.dp)) {
            Text(
                value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = .9f)
            )
        }
    }
}

@Composable
private fun AttendanceRecordCard(record: AttendanceRecord) {
    val success = record.status == AttendanceStatus.SUCCESS
    ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(record.status.displayName(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatDateTime(record.markedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Pill(if (success) "SUCCESS" else "FAILED", positive = success)
            }
            HorizontalDivider()
            DetailRow("Office", formatCoordinates(record.officeLatitude, record.officeLongitude))
            DetailRow(
                "Your location",
                if (record.userLatitude != null && record.userLongitude != null) {
                    formatCoordinates(record.userLatitude, record.userLongitude)
                } else {
                    "Unavailable"
                }
            )
            DetailRow(
                "Distance",
                record.distanceInMeters?.let { "${it.roundToInt()} m" } ?: "Unavailable"
            )
            DetailRow(
                "Accuracy",
                record.accuracyInMeters?.let { "±${it.roundToInt()} m" } ?: "Unavailable"
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.LocationOn,
            null,
            Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            label,
            Modifier
                .padding(start = 7.dp)
                .weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

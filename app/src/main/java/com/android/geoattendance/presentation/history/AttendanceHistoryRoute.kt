package com.android.geoattendance.presentation.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AttendanceHistoryRoute(
    onBack: () -> Unit,
    viewModel: AttendanceHistoryViewModel = hiltViewModel()
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    AttendanceHistoryScreen(records = history, onBack = onBack)
}

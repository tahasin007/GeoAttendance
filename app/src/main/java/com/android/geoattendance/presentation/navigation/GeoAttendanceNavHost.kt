package com.android.geoattendance.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.android.geoattendance.presentation.attendance.AttendanceRoute
import com.android.geoattendance.presentation.history.AttendanceHistoryRoute

private const val ATTENDANCE = "attendance"
private const val HISTORY = "history"

@Composable
fun GeoAttendanceNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = ATTENDANCE) {
        composable(ATTENDANCE) {
            AttendanceRoute(onHistory = {
                navController.navigate(HISTORY) {
                    launchSingleTop = true
                }
            })
        }
        composable(HISTORY) {
            AttendanceHistoryRoute(onBack = {
                // A plain popBackStack() on a double tap would also pop the start screen.
                navController.popBackStack(ATTENDANCE, inclusive = false)
            })
        }
    }
}

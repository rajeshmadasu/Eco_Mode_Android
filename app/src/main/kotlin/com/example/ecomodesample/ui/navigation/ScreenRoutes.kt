package com.example.ecomodesample.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    data object LiveWidget : Screen("live_widget", "Live Widget", Icons.Filled.Eco)
    data object Telemetry : Screen("telemetry", "Telemetry", Icons.Filled.Memory)
    data object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
}

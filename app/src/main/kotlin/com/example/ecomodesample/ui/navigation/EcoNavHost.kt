package com.example.ecomodesample.ui.navigation

import com.example.ecomodesample.ui.theme.liquidBackdrop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.ecomodesample.ui.components.TelemetryIcon
import com.example.ecomodesample.ui.components.TelemetrySymbol
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ecomodesample.mvi.EcoIntent
import com.example.ecomodesample.mvi.EcoUiState
import com.example.ecomodesample.ui.EcoScreen
import com.example.ecomodesample.ui.screens.EcoLiveWidgetScreen
import com.example.ecomodesample.ui.screens.SettingsScreen
import com.example.ecomodesample.ui.screens.TelemetryDetailsScreen
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun EcoNavHost(
    state: EcoUiState,
    effectFlow: SharedFlow<com.example.ecomodesample.mvi.EcoUiEffect>,
    onIntent: (EcoIntent) -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Dashboard,
        Screen.LiveWidget,
        Screen.Telemetry,
        Screen.Settings
    )

    Scaffold(
        modifier = Modifier.liquidBackdrop(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .52f)) {
                val navBackStackEntry = navController.currentBackStackEntryAsState().value
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            if (screen == Screen.Telemetry && currentRoute == screen.route) {
                                TelemetryIcon(TelemetrySymbol.Chip, LocalContentColor.current)
                            } else {
                                Icon(screen.icon, contentDescription = screen.title)
                            }
                        },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                EcoScreen(
                    state = state,
                    effectFlow = effectFlow,
                    onIntent = onIntent
                )
            }
            composable(Screen.LiveWidget.route) {
                EcoLiveWidgetScreen()
            }
            composable(Screen.Telemetry.route) {
                TelemetryDetailsScreen(state = state)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    state = state,
                    onIntent = onIntent
                )
            }
        }
    }
}

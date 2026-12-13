package com.rdoidflow.ecomode.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdoidflow.ecomode.mvi.EcoUiState
import com.rdoidflow.ecomode.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetryDetailsScreen(state: EcoUiState) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Telemetry Deep Dive", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .24f),
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            item { BatteryTelemetryCard(info = state.batteryInfo) }
            item { MemoryTelemetryCard(info = state.memoryInfo) }
            item { ThermalTelemetryCard(info = state.thermalInfo) }
            item { NetworkTelemetryCard(info = state.networkInfo) }
            item { DeviceTelemetryCard(info = state.deviceInfo) }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

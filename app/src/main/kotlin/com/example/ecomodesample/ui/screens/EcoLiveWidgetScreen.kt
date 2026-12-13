package com.example.ecomodesample.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecomodesample.di.EcoManagerProvider
import com.example.ecomodesample.ui.components.BatteryTelemetryCard
import com.example.ecomodesample.ui.components.EcoLiveMonitorCard
import com.example.ecomodesample.ui.components.NetworkTelemetryCard
import com.example.flutter_ecomode.EcoStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoLiveWidgetScreen() {
    val context = LocalContext.current
    val ecoManager = remember { EcoManagerProvider.getInstance(context) }
    var ecoStatus by remember { mutableStateOf<EcoStatus?>(null) }

    DisposableEffect(ecoManager) {
        ecoStatus = ecoManager.getEcoStatus()
        val listener = com.example.flutter_ecomode.EcoStatusListener { status ->
            ecoStatus = status
        }
        ecoManager.addListener(listener)
        onDispose {
            ecoManager.removeListener(listener)
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Live Widget & Telemetry Demo", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "This screen showcases the live custom Eco widget along with dynamic Battery and Network telemetry cards reacting to real-time mode changes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { EcoLiveMonitorCard(manager = ecoManager) }
            item { BatteryTelemetryCard(info = ecoStatus?.battery) }
            item { NetworkTelemetryCard(info = ecoStatus?.network) }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

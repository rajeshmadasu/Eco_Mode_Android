package com.example.ecomodesample.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecomodesample.mvi.EcoIntent
import com.example.ecomodesample.mvi.EcoUiState
import com.example.ecomodesample.ui.components.ConfigDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: EcoUiState,
    onIntent: (EcoIntent) -> Unit
) {
    if (state.isConfigDialogVisible) {
        ConfigDialog(
            initialConfig = state.config,
            onDismiss = { onIntent(EcoIntent.HideConfigDialog) },
            onApply = { newConfig -> onIntent(EcoIntent.ApplyNewConfig(newConfig)) },
            onResetDefault = { onIntent(EcoIntent.ResetConfigToDefault) }
        )
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Eco Configuration", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .24f),
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Eco Mode Engine Configuration",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Customize thresholds for battery, thermal limits, memory pressure, and polling interval.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onIntent(EcoIntent.ShowConfigDialog) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Configuration Dialog")
            }
        }
    }
}

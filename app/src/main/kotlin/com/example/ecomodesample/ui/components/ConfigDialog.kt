package com.example.ecomodesample.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.flutter_ecomode.EcoConfig
import java.util.Locale

@Composable
fun ConfigDialog(
    initialConfig: EcoConfig,
    onDismiss: () -> Unit,
    onApply: (EcoConfig) -> Unit,
    onResetDefault: () -> Unit
) {
    var batteryEco by remember { mutableFloatStateOf(initialConfig.batteryEcoThreshold.toFloat()) }
    var batteryExtreme by remember { mutableFloatStateOf(initialConfig.batteryExtremeThreshold.toFloat()) }
    var memoryEco by remember { mutableFloatStateOf(initialConfig.memoryEcoPercent.toFloat()) }
    var memoryExtreme by remember { mutableFloatStateOf(initialConfig.memoryExtremePercent.toFloat()) }
    var thermalEco by remember { mutableFloatStateOf(initialConfig.thermalEcoTemperatureCelsius.toFloat()) }
    var thermalExtreme by remember { mutableFloatStateOf(initialConfig.thermalExtremeTemperatureCelsius.toFloat()) }
    var networkSlowThreshold by remember { mutableFloatStateOf(initialConfig.networkSlowThresholdKbps.toFloat()) }
    var enableNetworkScoring by remember { mutableStateOf(initialConfig.enableNetworkScoring) }
    var pollingInterval by remember { mutableFloatStateOf(initialConfig.pollingIntervalMillis.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Configure Eco Thresholds",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Battery Thresholds
                Text("Battery Eco Threshold: ${batteryEco.toInt()}%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = batteryEco,
                    onValueChange = {
                        batteryEco = it
                        if (batteryExtreme > batteryEco) batteryExtreme = batteryEco
                    },
                    valueRange = 1f..100f
                )

                Text("Battery Extreme Threshold: ${batteryExtreme.toInt()}%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = batteryExtreme,
                    onValueChange = { batteryExtreme = it.coerceAtMost(batteryEco) },
                    valueRange = 0f..batteryEco
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Memory Thresholds
                Text("Memory Eco Percent: ${memoryEco.toInt()}%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = memoryEco,
                    onValueChange = {
                        memoryEco = it
                        if (memoryExtreme < memoryEco) memoryExtreme = memoryEco
                    },
                    valueRange = 1f..100f
                )

                Text("Memory Extreme Percent: ${memoryExtreme.toInt()}%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = memoryExtreme,
                    onValueChange = { memoryExtreme = it.coerceAtLeast(memoryEco) },
                    valueRange = memoryEco..100f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Thermal Thresholds
                Text(String.format(Locale.getDefault(), "Thermal Eco: %.1f °C", thermalEco), fontWeight = FontWeight.SemiBold)
                Slider(
                    value = thermalEco,
                    onValueChange = {
                        thermalEco = it
                        if (thermalExtreme < thermalEco) thermalExtreme = thermalEco
                    },
                    valueRange = 30f..60f
                )

                Text(String.format(Locale.getDefault(), "Thermal Extreme: %.1f °C", thermalExtreme), fontWeight = FontWeight.SemiBold)
                Slider(
                    value = thermalExtreme,
                    onValueChange = { thermalExtreme = it.coerceAtLeast(thermalEco) },
                    valueRange = thermalEco..70f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Network Thresholds
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enable Network Scoring",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = enableNetworkScoring,
                        onCheckedChange = { enableNetworkScoring = it }
                    )
                }

                if (enableNetworkScoring) {
                    val slowMbps = networkSlowThreshold / 1000f
                    Text(
                        text = String.format(Locale.getDefault(), "Slow Network Threshold: %.1f Mbps (%d Kbps)", slowMbps, networkSlowThreshold.toInt()),
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = networkSlowThreshold,
                        onValueChange = { networkSlowThreshold = it },
                        valueRange = 100f..10000f,
                        steps = 98
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Polling Interval
                Text("Polling Interval: ${(pollingInterval / 1000).toInt()} sec (${pollingInterval.toLong()} ms)", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = pollingInterval,
                    onValueChange = { pollingInterval = it },
                    valueRange = 1000f..10000f,
                    steps = 8
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val updated = EcoConfig(
                        batteryEcoThreshold = batteryEco.toInt(),
                        batteryExtremeThreshold = batteryExtreme.toInt(),
                        memoryEcoPercent = memoryEco.toInt(),
                        memoryExtremePercent = memoryExtreme.toInt(),
                        thermalEcoTemperatureCelsius = thermalEco.toDouble(),
                        thermalExtremeTemperatureCelsius = thermalExtreme.toDouble(),
                        networkSlowThresholdKbps = networkSlowThreshold.toInt(),
                        enableNetworkScoring = enableNetworkScoring,
                        pollingIntervalMillis = pollingInterval.toLong()
                    )
                    onApply(updated)
                }
            ) {
                Text("Apply & Save")
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onResetDefault) {
                    Text("Reset Default")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

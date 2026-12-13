package com.example.ecomodesample.ui.components

import com.example.ecomodesample.ui.theme.GlassCard

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecomodesample.di.EcoManagerProvider
import com.example.ecomodesample.ui.theme.EcoBlue
import com.example.ecomodesample.ui.theme.EcoGreen
import com.example.ecomodesample.ui.theme.EcoOrange
import com.example.ecomodesample.ui.theme.EcoRed
import com.example.flutter_ecomode.ChargingState
import com.example.flutter_ecomode.EcoMode
import com.example.flutter_ecomode.EcoModeManager
import com.example.flutter_ecomode.EcoStatus
import java.util.Locale

/**
 * Custom Widget (Part 2): Capable of listening or getting the state of Eco Mode Kit directly.
 * Displays detailed Eco Score, Mode, Telemetry Metrics, and Reasons as requested.
 */
@Composable
fun EcoLiveMonitorCard(
    modifier: Modifier = Modifier,
    manager: EcoModeManager? = null
) {
    val context = LocalContext.current
    val ecoManager = remember(manager, context) {
        manager ?: EcoManagerProvider.getInstance(context)
    }

    var ecoStatus by remember { mutableStateOf<EcoStatus?>(null) }
    var isLiveActive by remember { mutableStateOf(false) }

    DisposableEffect(ecoManager) {
        ecoStatus = ecoManager.getEcoStatus()
        val listener = com.example.flutter_ecomode.EcoStatusListener { status ->
            ecoStatus = status
        }
        ecoManager.addListener(listener)

        onDispose {
            ecoManager.removeListener(listener)
            ecoManager.stopMonitoring()
        }
    }

    val mode = ecoStatus?.mode ?: EcoMode.NORMAL
    val score = ecoStatus?.score ?: 72
    val battery = ecoStatus?.battery
    val memory = ecoStatus?.memory
    val network = ecoStatus?.network
    val reasons = ecoStatus?.reasons ?: listOf("Battery healthy", "Thermal healthy", "Memory healthy")

    val (modeColor, modeEmoji, modeText) = when (mode) {
        EcoMode.NORMAL -> Triple(EcoGreen, "🟢", "NORMAL")
        EcoMode.BALANCED -> Triple(EcoBlue, "🔵", "BALANCED")
        EcoMode.ECO -> Triple(EcoOrange, "🟠", "ECO")
        EcoMode.EXTREME_ECO -> Triple(EcoRed, "🔴", "EXTREME ECO")
    }

    val animatedColor by animateColorAsState(targetValue = modeColor, label = "ModeColorAnim")

    GlassCard(tint = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header & Live Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = animatedColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ECO MODE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = if (isLiveActive) "Live Listening Active" else "Paused (Tap switch to live)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { ecoStatus = ecoManager.getEcoStatus() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Switch(
                        checked = isLiveActive,
                        onCheckedChange = { checked ->
                            isLiveActive = checked
                            if (checked) ecoManager.startMonitoring()
                            else ecoManager.stopMonitoring()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Score and Mode Center Display
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = animatedColor
                )
                Text(
                    text = "ECO SCORE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = modeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "$modeEmoji $modeText",
                        color = modeColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Metrics Table
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(label = "Battery", value = "${battery?.levelPercent ?: 78}%")
                MetricRow(label = "Charging", value = if (battery?.chargingState == ChargingState.CHARGING) "Yes" else "No")
                MetricRow(label = "Temperature", value = String.format(Locale.getDefault(), "%.1f°C", battery?.temperatureCelsius ?: 34.2))
                MetricRow(label = "RAM", value = String.format(Locale.getDefault(), "%.0f%%", memory?.usedPercent ?: 61.0))
                MetricRow(label = "Network", value = network?.transport?.name ?: "WiFi")
                MetricRow(label = "Power Saver", value = if (battery?.powerSaveMode == true) "ON" else "OFF")
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Reasons / Drivers Section
            Text(
                text = "Reasons",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val displayReasons = if (reasons.isEmpty()) listOf("Battery healthy", "Thermal healthy", "Memory healthy") else reasons
                displayReasons.forEach { reason ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "✓ ",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

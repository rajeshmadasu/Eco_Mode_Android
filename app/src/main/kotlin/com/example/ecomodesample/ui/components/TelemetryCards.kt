package com.example.ecomodesample.ui.components

import com.example.ecomodesample.ui.theme.GlassCard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecomodesample.ui.theme.BatteryGreenDark
import com.example.ecomodesample.ui.theme.BatteryGreenIcon
import com.example.ecomodesample.ui.theme.BatteryGreenLight
import com.example.ecomodesample.ui.theme.DeviceAmberDark
import com.example.ecomodesample.ui.theme.DeviceAmberIcon
import com.example.ecomodesample.ui.theme.DeviceAmberLight
import com.example.ecomodesample.ui.theme.EcoGreen
import com.example.ecomodesample.ui.theme.EcoOrange
import com.example.ecomodesample.ui.theme.EcoRed
import com.example.ecomodesample.ui.theme.MemoryBlueDark
import com.example.ecomodesample.ui.theme.MemoryBlueIcon
import com.example.ecomodesample.ui.theme.MemoryBlueLight
import com.example.ecomodesample.ui.theme.NetworkVioletDark
import com.example.ecomodesample.ui.theme.NetworkVioletIcon
import com.example.ecomodesample.ui.theme.NetworkVioletLight
import com.example.ecomodesample.ui.theme.ThermalOrangeDark
import com.example.ecomodesample.ui.theme.ThermalOrangeIcon
import com.example.ecomodesample.ui.theme.ThermalOrangeLight
import com.example.flutter_ecomode.BatteryInfo
import com.example.flutter_ecomode.DeviceInfo
import com.example.flutter_ecomode.MemoryInfo
import com.example.flutter_ecomode.NetworkInfo
import com.example.flutter_ecomode.ThermalInfo
import java.util.Locale

@Composable
private fun TelemetryCardHeader(
    title: String,
    symbol: TelemetrySymbol,
    tint: Color,
    level: Float = 1f
) {
    val iconTint = if (MaterialTheme.colorScheme.surface.luminance() < .5f) {
        lerp(tint, Color.White, .48f)
    } else tint
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(color = iconTint.copy(alpha = 0.15f), shape = CircleShape)
        ) {
            TelemetryIcon(symbol, iconTint, level)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun TelemetryRow(
    label: String,
    value: String,
    isWarning: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (isWarning) EcoRed else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun BatteryTelemetryCard(
    info: BatteryInfo?,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) BatteryGreenDark else BatteryGreenLight

    GlassCard(tint = cardBg, modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            TelemetryCardHeader("Battery Telemetry", TelemetrySymbol.Battery,
                BatteryGreenIcon, (info?.levelPercent ?: 0) / 100f
            )
            if (info != null) {
                TelemetryRow("Level", "${info.levelPercent}%", isWarning = info.levelPercent <= 15)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (info.levelPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        info.levelPercent <= 15 -> EcoRed
                        info.levelPercent <= 30 -> EcoOrange
                        else -> EcoGreen
                    },
                    trackColor = BatteryGreenIcon.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetryRow("Charging State", info.chargingState.name)
                TelemetryRow("Power Save Mode", if (info.powerSaveMode) "ON (Enabled)" else "OFF", isWarning = info.powerSaveMode)
                TelemetryRow("Temperature", "${info.temperatureCelsius} °C", isWarning = info.temperatureCelsius >= 42.0)
                TelemetryRow("Plugged", when (info.plugged) {
                    1 -> "AC Charger"
                    2 -> "USB Port"
                    4 -> "Wireless"
                    else -> "Battery / Unplugged"
                })
            } else {
                Text("No battery info available", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun MemoryTelemetryCard(
    info: MemoryInfo?,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) MemoryBlueDark else MemoryBlueLight

    GlassCard(tint = cardBg, modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            TelemetryCardHeader("Memory Telemetry", TelemetrySymbol.Chip, MemoryBlueIcon)
            if (info != null) {
                val usedMb = info.usedBytes / (1024 * 1024)
                val totalMb = info.totalBytes / (1024 * 1024)
                val availableMb = info.availableBytes / (1024 * 1024)

                TelemetryRow("RAM Usage", "${info.usedPercent.toInt()}% ($usedMb MB / $totalMb MB)", isWarning = info.usedPercent >= 80)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (info.usedPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        info.usedPercent >= 92 -> EcoRed
                        info.usedPercent >= 80 -> EcoOrange
                        else -> EcoGreen
                    },
                    trackColor = MemoryBlueIcon.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetryRow("Available RAM", "$availableMb MB")
                TelemetryRow("System Low Memory Flag", if (info.lowMemory) "YES (CRITICAL)" else "No", isWarning = info.lowMemory)
            } else {
                Text("No memory info available", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ThermalTelemetryCard(
    info: ThermalInfo?,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) ThermalOrangeDark else ThermalOrangeLight

    GlassCard(tint = cardBg, modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            TelemetryCardHeader("Thermal Status", TelemetrySymbol.Thermometer,
                ThermalOrangeIcon, info?.rawStatus?.takeIf { it in 0..6 }?.let { (it + 1) / 7f } ?: 0f
            )
            if (info != null) {
                TelemetryRow(
                    label = "Thermal Status",
                    value = "${info.status.name} (${info.label})",
                    isWarning = info.status.name != "NONE" && info.status.name != "LIGHT" && info.status.name != "UNKNOWN"
                )
                TelemetryRow("Raw Status Code", info.rawStatus.toString())
            } else {
                Text("No thermal info available", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun NetworkTelemetryCard(
    info: NetworkInfo?,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) NetworkVioletDark else NetworkVioletLight

    GlassCard(tint = cardBg, modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            TelemetryCardHeader("Network Telemetry", TelemetrySymbol.Network,
                NetworkVioletIcon, if (info?.connected == true) 1f else 0f
            )
            if (info != null) {
                TelemetryRow("Connected", if (info.connected) "Yes" else "No", isWarning = !info.connected)
                TelemetryRow("Transport", info.transport.name)
                TelemetryRow("Metered Network", if (info.metered) "Yes (Cellular/Hotspot)" else "No", isWarning = info.metered)
                TelemetryRow("Validated", if (info.validated) "Yes (Internet Access)" else "No")
                if (info.downstreamBandwidthKbps > 0) {
                    val downMbps = info.downstreamBandwidthKbps / 1000.0
                    TelemetryRow("Estimated Downstream", String.format(Locale.getDefault(), "%.1f Mbps (%d Kbps)", downMbps, info.downstreamBandwidthKbps))
                }
                if (info.upstreamBandwidthKbps > 0) {
                    val upMbps = info.upstreamBandwidthKbps / 1000.0
                    TelemetryRow("Estimated Upstream", String.format(Locale.getDefault(), "%.1f Mbps (%d Kbps)", upMbps, info.upstreamBandwidthKbps))
                }
                TelemetryRow("Network Congested", if (!info.notCongested) "YES (CONGESTED)" else "No", isWarning = !info.notCongested)
            } else {
                Text("No network info available", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun DeviceTelemetryCard(
    info: DeviceInfo?,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) DeviceAmberDark else DeviceAmberLight

    GlassCard(tint = cardBg, modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            TelemetryCardHeader("Device Specifications", TelemetrySymbol.Device, DeviceAmberIcon)
            if (info != null) {
                val ramGb = info.totalRamBytes / (1024 * 1024 * 1024.0)
                TelemetryRow("Model", "${info.manufacturer} ${info.model} (${info.brand})")
                TelemetryRow("Android SDK Level", "API ${info.sdkInt}")
                TelemetryRow("CPU Core Count", "${info.availableProcessors} Cores")
                TelemetryRow("Total Hardware RAM", String.format(Locale.getDefault(), "%.2f GB", ramGb))
            } else {
                Text("No device info available", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

package com.example.ecomodesample.mvi

import com.example.flutter_ecomode.BatteryInfo
import com.example.flutter_ecomode.DeviceInfo
import com.example.flutter_ecomode.EcoConfig
import com.example.flutter_ecomode.EcoStatus
import com.example.flutter_ecomode.MemoryInfo
import com.example.flutter_ecomode.NetworkInfo
import com.example.flutter_ecomode.ThermalInfo

/**
 * MVI Contract for the Eco Mode Sample Application.
 *
 * Demonstrates strict unidirectional data flow:
 * - EcoUiState: Immutable snapshot of all screen data.
 * - EcoIntent: Actions initiated by user or system events.
 * - EcoUiEffect: One-shot events (e.g., Toast notifications, alerts).
 */

data class EcoLogEntry(
    val timestamp: String,
    val message: String
)

data class EcoUiState(
    val isMonitoring: Boolean = false,
    val status: EcoStatus? = null,
    val config: EcoConfig = EcoConfig(),
    val batteryInfo: BatteryInfo? = null,
    val memoryInfo: MemoryInfo? = null,
    val thermalInfo: ThermalInfo? = null,
    val networkInfo: NetworkInfo? = null,
    val deviceInfo: DeviceInfo? = null,
    val isConfigDialogVisible: Boolean = false,
    val isDarkTheme: Boolean? = true,
    val logs: List<EcoLogEntry> = emptyList()
)

sealed interface EcoIntent {
    data object ToggleMonitoring : EcoIntent
    data object RefreshSync : EcoIntent
    data object RefreshAsync : EcoIntent
    data object ShowConfigDialog : EcoIntent
    data object HideConfigDialog : EcoIntent
    data class ApplyNewConfig(val newConfig: EcoConfig) : EcoIntent
    data object ResetConfigToDefault : EcoIntent
    data object ClearLogs : EcoIntent
    data object ToggleTheme : EcoIntent
}

sealed interface EcoUiEffect {
    data class ShowSnackbar(val message: String) : EcoUiEffect
}

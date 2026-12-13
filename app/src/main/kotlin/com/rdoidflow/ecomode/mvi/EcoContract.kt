package com.rdoidflow.ecomode.mvi

import com.rdoidflow.ecomode.kit.BatteryInfo
import com.rdoidflow.ecomode.kit.DeviceInfo
import com.rdoidflow.ecomode.kit.EcoConfig
import com.rdoidflow.ecomode.kit.EcoStatus
import com.rdoidflow.ecomode.kit.MemoryInfo
import com.rdoidflow.ecomode.kit.NetworkInfo
import com.rdoidflow.ecomode.kit.ThermalInfo

/**
 * MVI Contract for the Eco Mode Android demo.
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

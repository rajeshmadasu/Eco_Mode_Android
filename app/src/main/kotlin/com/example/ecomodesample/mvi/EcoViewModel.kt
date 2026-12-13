package com.example.ecomodesample.mvi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flutter_ecomode.EcoConfig
import com.example.flutter_ecomode.EcoModeManager
import com.example.flutter_ecomode.EcoStatusListener
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EcoViewModel(application: Application) : AndroidViewModel(application) {

    private val ecoMode: EcoModeManager = EcoModeManager.create(application)

    private val _uiState = MutableStateFlow(EcoUiState())
    val uiState: StateFlow<EcoUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<EcoUiEffect>()
    val effect: SharedFlow<EcoUiEffect> = _effect.asSharedFlow()

    private val statusListener = EcoStatusListener { status ->
        val timestamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        val logMessage = "Listener Event: Score=${status.score}, Mode=${status.mode}, Reasons=${status.reasons}"
        _uiState.update { currentState ->
            currentState.copy(
                status = status,
                batteryInfo = status.battery,
                memoryInfo = status.memory,
                thermalInfo = status.thermal,
                networkInfo = status.network,
                logs = listOf(EcoLogEntry(timestamp, logMessage)) + currentState.logs
            )
        }
    }

    init {
        ecoMode.addListener(statusListener)
        refreshAllTelemetry()
        ecoMode.startMonitoring()
        _uiState.update { it.copy(isMonitoring = true) }
        appendLog("EcoModeManager initialized & dynamic background monitoring started.")
    }

    fun processIntent(intent: EcoIntent) {
        when (intent) {
            is EcoIntent.ToggleMonitoring -> handleToggleMonitoring()
            is EcoIntent.RefreshSync -> handleRefreshSync()
            is EcoIntent.RefreshAsync -> handleRefreshAsync()
            is EcoIntent.ShowConfigDialog -> _uiState.update { it.copy(isConfigDialogVisible = true) }
            is EcoIntent.HideConfigDialog -> _uiState.update { it.copy(isConfigDialogVisible = false) }
            is EcoIntent.ApplyNewConfig -> handleApplyNewConfig(intent.newConfig)
            is EcoIntent.ResetConfigToDefault -> handleApplyNewConfig(EcoConfig())
            is EcoIntent.ClearLogs -> _uiState.update { it.copy(logs = emptyList()) }
            is EcoIntent.ToggleTheme -> handleToggleTheme()
        }
    }

    private fun handleToggleTheme() {
        val current = _uiState.value.isDarkTheme ?: false
        val newTheme = !current
        _uiState.update { it.copy(isDarkTheme = newTheme) }
        val modeStr = if (newTheme) "Dark" else "Light"
        appendLog("Switched UI theme to $modeStr mode.")
        emitSnackbar("Theme changed to $modeStr mode")
    }

    private fun handleToggleMonitoring() {
        if (ecoMode.isMonitoring()) {
            ecoMode.stopMonitoring()
            _uiState.update { it.copy(isMonitoring = false) }
            appendLog("Monitoring stopped.")
            emitSnackbar("EcoMode background monitoring stopped")
        } else {
            ecoMode.startMonitoring()
            _uiState.update { it.copy(isMonitoring = true) }
            appendLog("Monitoring started (polling every ${ecoMode.getConfig().pollingIntervalMillis} ms).")
            emitSnackbar("EcoMode background monitoring started")
        }
    }

    private fun handleRefreshSync() {
        val status = ecoMode.getEcoStatus()
        _uiState.update {
            it.copy(
                status = status,
                batteryInfo = ecoMode.getBatteryInfo(),
                memoryInfo = ecoMode.getMemoryInfo(),
                thermalInfo = ecoMode.getThermalInfo(),
                networkInfo = ecoMode.getNetworkInfo(),
                deviceInfo = ecoMode.getDeviceInfo()
            )
        }
        appendLog("Sync Refresh: Score=${status.score}, Mode=${status.mode}")
        emitSnackbar("Synchronous status refreshed")
    }

    private fun handleRefreshAsync() {
        appendLog("Requesting async status...")
        ecoMode.getEcoStatusAsync { status ->
            _uiState.update {
                it.copy(
                    status = status,
                    batteryInfo = status.battery,
                    memoryInfo = status.memory,
                    thermalInfo = status.thermal,
                    networkInfo = status.network,
                    deviceInfo = ecoMode.getDeviceInfo()
                )
            }
            appendLog("Async Refresh Callback: Score=${status.score}, Mode=${status.mode}")
            emitSnackbar("Asynchronous status refreshed on Main Thread")
        }
    }

    private fun handleApplyNewConfig(newConfig: EcoConfig) {
        ecoMode.updateConfig(newConfig)
        val refreshedStatus = ecoMode.getEcoStatus()
        _uiState.update {
            it.copy(
                config = newConfig,
                status = refreshedStatus,
                isConfigDialogVisible = false
            )
        }
        appendLog("Configuration updated: Polling=${newConfig.pollingIntervalMillis}ms, Battery Eco=${newConfig.batteryEcoThreshold}%")
        emitSnackbar("Configuration updated successfully")
    }

    private fun refreshAllTelemetry() {
        val status = ecoMode.getEcoStatus()
        _uiState.update {
            it.copy(
                config = ecoMode.getConfig(),
                status = status,
                batteryInfo = ecoMode.getBatteryInfo(),
                memoryInfo = ecoMode.getMemoryInfo(),
                thermalInfo = ecoMode.getThermalInfo(),
                networkInfo = ecoMode.getNetworkInfo(),
                deviceInfo = ecoMode.getDeviceInfo(),
                isMonitoring = ecoMode.isMonitoring()
            )
        }
    }

    private fun appendLog(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        _uiState.update { state ->
            state.copy(logs = listOf(EcoLogEntry(timestamp, message)) + state.logs)
        }
    }

    private fun emitSnackbar(message: String) {
        viewModelScope.launch {
            _effect.emit(EcoUiEffect.ShowSnackbar(message))
        }
    }

    override fun onCleared() {
        super.onCleared()
        ecoMode.removeListener(statusListener)
        ecoMode.close()
    }
}

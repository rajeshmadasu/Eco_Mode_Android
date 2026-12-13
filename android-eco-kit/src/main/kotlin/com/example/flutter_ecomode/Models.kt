package com.example.flutter_ecomode

enum class EcoMode { NORMAL, BALANCED, ECO, EXTREME_ECO }
enum class ChargingState { UNKNOWN, CHARGING, DISCHARGING, FULL, NOT_CHARGING }
enum class NetworkTransport { NONE, WIFI, CELLULAR, ETHERNET, BLUETOOTH, VPN, OTHER }
enum class ThermalStatus { NONE, LIGHT, MODERATE, SEVERE, CRITICAL, EMERGENCY, SHUTDOWN, UNKNOWN }

data class BatteryInfo(
    val levelPercent: Int,
    val chargingState: ChargingState,
    val powerSaveMode: Boolean,
    val temperatureCelsius: Double,
    val health: Int,
    val plugged: Int
)

data class MemoryInfo(
    val totalBytes: Long,
    val availableBytes: Long,
    val lowMemory: Boolean
) {
    val usedBytes get() = (totalBytes - availableBytes).coerceAtLeast(0)
    val usedPercent get() =
        if (totalBytes <= 0) 0.0
        else (usedBytes.toDouble() / totalBytes * 100.0).coerceIn(0.0, 100.0)
}

data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val brand: String,
    val sdkInt: Int,
    val availableProcessors: Int,
    val totalRamBytes: Long
)

data class NetworkInfo(
    val connected: Boolean,
    val transport: NetworkTransport,
    val metered: Boolean,
    val validated: Boolean,
    val downstreamBandwidthKbps: Int = 0,
    val upstreamBandwidthKbps: Int = 0,
    val notCongested: Boolean = true
)

data class ThermalInfo(
    val status: ThermalStatus,
    val rawStatus: Int,
    val label: String
)

data class EcoConfig(
    val batteryEcoThreshold: Int = 30,
    val batteryExtremeThreshold: Int = 15,
    val thermalEcoTemperatureCelsius: Double = 42.0,
    val thermalExtremeTemperatureCelsius: Double = 48.0,
    val memoryEcoPercent: Int = 80,
    val memoryExtremePercent: Int = 92,
    val networkSlowThresholdKbps: Int = 1_000,
    val enableNetworkScoring: Boolean = true,
    val balancedScore: Int = 70,
    val ecoScore: Int = 45,
    val extremeEcoScore: Int = 25,
    val pollingIntervalMillis: Long = 5_000L
) {
    init {
        require(batteryEcoThreshold in 1..100)
        require(batteryExtremeThreshold in 0..batteryEcoThreshold)
        require(memoryEcoPercent in 1..100)
        require(memoryExtremePercent in memoryEcoPercent..100)
        require(networkSlowThresholdKbps >= 0)
        require(balancedScore in 1..100)
        require(ecoScore in 1 until balancedScore)
        require(extremeEcoScore in 0 until ecoScore)
        require(pollingIntervalMillis >= 1_000L)
    }
}

data class EcoStatus(
    val score: Int,
    val mode: EcoMode,
    val reasons: List<String>,
    val battery: BatteryInfo,
    val memory: MemoryInfo,
    val thermal: ThermalInfo,
    val network: NetworkInfo,
    val timestampMillis: Long = System.currentTimeMillis()
)

fun interface EcoStatusListener {
    fun onEcoStatusChanged(status: EcoStatus)
}

package com.example.flutter_ecomode

internal class EcoScoreEngine(private var config: EcoConfig) {
    fun updateConfig(config: EcoConfig) { this.config = config }

    fun calculate(battery: BatteryInfo, memory: MemoryInfo, thermal: ThermalInfo, network: NetworkInfo): EcoStatus {
        var score = 100
        val reasons = mutableListOf<String>()

        if (battery.levelPercent in 0..config.batteryExtremeThreshold) {
            score -= 35; reasons += "battery_very_low"
        } else if (battery.levelPercent in 0..config.batteryEcoThreshold) {
            score -= 20; reasons += "battery_low"
        }
        if (battery.powerSaveMode) { score -= 20; reasons += "android_power_save" }

        if (battery.temperatureCelsius >= config.thermalExtremeTemperatureCelsius) {
            score -= 30; reasons += "battery_hot"
        } else if (battery.temperatureCelsius >= config.thermalEcoTemperatureCelsius) {
            score -= 15; reasons += "battery_warm"
        }

        if (memory.usedPercent >= config.memoryExtremePercent) {
            score -= 20; reasons += "memory_pressure_high"
        } else if (memory.usedPercent >= config.memoryEcoPercent) {
            score -= 10; reasons += "memory_pressure"
        }

        when (thermal.status) {
            ThermalStatus.CRITICAL, ThermalStatus.EMERGENCY, ThermalStatus.SHUTDOWN -> {
                score -= 35; reasons += "thermal_critical"
            }
            ThermalStatus.SEVERE -> { score -= 25; reasons += "thermal_severe" }
            ThermalStatus.MODERATE -> { score -= 12; reasons += "thermal_moderate" }
            ThermalStatus.LIGHT -> { score -= 5; reasons += "thermal_light" }
            else -> Unit
        }

        if (config.enableNetworkScoring) {
            if (!network.connected) {
                score -= 15; reasons += "network_disconnected"
            } else {
                if (network.metered) { score -= 5; reasons += "metered_network" }
                if (network.downstreamBandwidthKbps in 1 until config.networkSlowThresholdKbps) {
                    score -= 10; reasons += "network_slow"
                }
                if (!network.notCongested) { score -= 10; reasons += "network_congested" }
            }
        } else {
            if (network.metered) reasons += "metered_network"
        }

        score = score.coerceIn(0, 100)
        val mode = when {
            score <= config.extremeEcoScore -> EcoMode.EXTREME_ECO
            score <= config.ecoScore -> EcoMode.ECO
            score <= config.balancedScore -> EcoMode.BALANCED
            else -> EcoMode.NORMAL
        }
        return EcoStatus(score, mode, reasons.distinct(), battery, memory, thermal, network)
    }
}

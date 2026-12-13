package com.example.flutter_ecomode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EcoScoreEngineTest {
    @Test fun normalDeviceProducesNormalMode() {
        val status = EcoScoreEngine(EcoConfig()).calculate(
            BatteryInfo(90, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(true, NetworkTransport.WIFI, false, true)
        )
        assertEquals(100, status.score)
        assertEquals(EcoMode.NORMAL, status.mode)
    }

    @Test fun lowBatteryEntersEcoRange() {
        val status = EcoScoreEngine(EcoConfig()).calculate(
            BatteryInfo(10, ChargingState.DISCHARGING, true, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(true, NetworkTransport.CELLULAR, true, true)
        )
        assertTrue(status.score <= 45)
        assertTrue(status.mode == EcoMode.ECO || status.mode == EcoMode.EXTREME_ECO)
        assertTrue(status.reasons.contains("battery_very_low"))
    }

    @Test fun thermalSevereReducesScore() {
        val status = EcoScoreEngine(EcoConfig()).calculate(
            BatteryInfo(80, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.SEVERE, 3, "severe"),
            NetworkInfo(true, NetworkTransport.WIFI, false, true)
        )
        assertEquals(75, status.score)
        assertTrue(status.reasons.contains("thermal_severe"))
    }

    @Test fun slowNetworkReducesScore() {
        val status = EcoScoreEngine(EcoConfig(networkSlowThresholdKbps = 2_000)).calculate(
            BatteryInfo(90, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(true, NetworkTransport.CELLULAR, false, true, downstreamBandwidthKbps = 500)
        )
        assertEquals(90, status.score)
        assertTrue(status.reasons.contains("network_slow"))
    }

    @Test fun disconnectedNetworkReducesScore() {
        val status = EcoScoreEngine(EcoConfig()).calculate(
            BatteryInfo(90, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(false, NetworkTransport.NONE, false, false)
        )
        assertEquals(85, status.score)
        assertTrue(status.reasons.contains("network_disconnected"))
    }

    @Test fun congestedNetworkReducesScore() {
        val status = EcoScoreEngine(EcoConfig()).calculate(
            BatteryInfo(90, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(true, NetworkTransport.WIFI, false, true, notCongested = false)
        )
        assertEquals(90, status.score)
        assertTrue(status.reasons.contains("network_congested"))
    }

    @Test fun disabledNetworkScoringIgnoresPenalties() {
        val status = EcoScoreEngine(EcoConfig(enableNetworkScoring = false)).calculate(
            BatteryInfo(90, ChargingState.DISCHARGING, false, 30.0, 2, 0),
            MemoryInfo(8000, 4000, false),
            ThermalInfo(ThermalStatus.NONE, 0, "none"),
            NetworkInfo(false, NetworkTransport.NONE, true, false, downstreamBandwidthKbps = 100, notCongested = false)
        )
        assertEquals(100, status.score)
        assertTrue(status.reasons.contains("metered_network"))
    }
}

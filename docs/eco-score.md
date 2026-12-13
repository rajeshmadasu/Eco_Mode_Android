# Eco Score & Scoring Algorithm

The **Eco Score Engine** (`EcoScoreEngine`) evaluates system telemetry and calculates a numeric health score from `0` to `100`, categorizing the device into one of four operational modes.

---

## Operational Modes

| Score Range | Mode | Description & Recommended App Behavior |
| :--- | :--- | :--- |
| **71 – 100** | `NORMAL` | Optimal system resources. Full background sync, high-fidelity animations, and pre-fetching enabled. |
| **46 – 70** | `BALANCED` | Mild resource load. Consider reducing background polling frequency and deferring non-essential syncs. |
| **26 – 45** | `ECO` | Resource pressure detected (low battery, warm temperature, or high RAM). Defer heavy network or compute operations. |
| **0 – 25** | `EXTREME_ECO` | Critical low resources or severe thermal throttling. Restrict app to immediate user-driven actions only. |

---

## Scoring Penalties & Active Drivers (`reasons`)

Starting from a base score of `100`, the engine deducts points and logs active driver reasons based on telemetry thresholds:

1. **Battery Telemetry**:
   - Level ≤ Extreme Threshold (default 15%): `-35 pts` (`battery_very_low`)
   - Level ≤ Eco Threshold (default 30%): `-20 pts` (`battery_low`)
   - Android System Power Save Mode enabled: `-20 pts` (`android_power_save`)

2. **Thermal Telemetry**:
   - Temperature ≥ Extreme Temperature (48°C): `-30 pts` (`battery_hot`)
   - Temperature ≥ Eco Temperature (42°C): `-15 pts` (`battery_warm`)
   - System Thermal Status (`CRITICAL`, `EMERGENCY`, `SHUTDOWN`): `-35 pts` (`thermal_critical`)
   - Thermal Status (`SEVERE`): `-25 pts` (`thermal_severe`)
   - Thermal Status (`MODERATE`): `-12 pts` (`thermal_moderate`)
   - Thermal Status (`LIGHT`): `-5 pts` (`thermal_light`)

3. **Memory Telemetry**:
   - RAM Usage ≥ Extreme Percent (92%): `-20 pts` (`memory_pressure_high`)
   - RAM Usage ≥ Eco Percent (80%): `-10 pts` (`memory_pressure`)

4. **Network Telemetry** (when enabled):
   - Disconnected: `-15 pts` (`network_disconnected`)
   - Metered Network: `-5 pts` (`metered_network`)
   - Slow Downstream (< 1 Mbps): `-10 pts` (`network_slow`)
   - Network Congested: `-10 pts` (`network_congested`)

---

## Healthy Status Indicators
When all telemetry metrics are optimal and no penalty thresholds are breached, the `reasons` list is populated with positive health assertions (e.g., `Battery healthy`, `Thermal healthy`, `Memory healthy`) for transparent UI feedback.

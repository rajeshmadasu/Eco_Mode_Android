# Configuration Guide (`EcoConfig`)

The `EcoConfig` data class allows you to customize scoring thresholds, thermal limits, memory pressure triggers, network scoring, and background polling intervals.

---

## Default Configuration Parameters

```kotlin
data class EcoConfig(
    val batteryEcoThreshold: Int = 30,                  // Triggers ECO mode when battery ≤ 30%
    val batteryExtremeThreshold: Int = 15,              // Triggers EXTREME_ECO mode when battery ≤ 15%
    val thermalEcoTemperatureCelsius: Double = 42.0,    // Triggers ECO mode when temperature ≥ 42°C
    val thermalExtremeTemperatureCelsius: Double = 48.0,// Triggers EXTREME_ECO mode when temperature ≥ 48°C
    val memoryEcoPercent: Int = 80,                     // Triggers ECO mode when RAM usage ≥ 80%
    val memoryExtremePercent: Int = 92,                 // Triggers EXTREME_ECO mode when RAM usage ≥ 92%
    val networkSlowThresholdKbps: Int = 1_000,          // Downstream bandwidth threshold for slow network (1 Mbps)
    val enableNetworkScoring: Boolean = true,           // Whether network conditions affect the eco score
    val balancedScore: Int = 70,                        // Score threshold for BALANCED mode (score ≤ 70)
    val ecoScore: Int = 45,                             // Score threshold for ECO mode (score ≤ 45)
    val extremeEcoScore: Int = 25,                      // Score threshold for EXTREME_ECO mode (score ≤ 25)
    val pollingIntervalMillis: Long = 5_000L            // Background monitoring polling interval (minimum 1,000ms)
)
```

---

## Updating Configuration at Runtime

You can update the configuration dynamically using `EcoModeManager.updateConfig()`:

```kotlin
val customConfig = EcoConfig(
    batteryEcoThreshold = 40,
    pollingIntervalMillis = 10_000L // Poll every 10 seconds
)

ecoModeManager.updateConfig(customConfig)
```

---

## Validation Rules
`EcoConfig` enforces strict validation invariants upon initialization:
- `batteryEcoThreshold` must be between `1` and `100`.
- `batteryExtremeThreshold` must be between `0` and `batteryEcoThreshold`.
- `memoryEcoPercent` must be between `1` and `100`.
- `memoryExtremePercent` must be between `memoryEcoPercent` and `100`.
- Score thresholds must be strictly ordered: `100 > balancedScore > ecoScore > extremeEcoScore >= 0`.
- `pollingIntervalMillis` must be at least `1,000L` (1 second).

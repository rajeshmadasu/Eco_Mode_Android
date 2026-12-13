# Eco Actions & Optimization Advisor Reference

When integrating the **Eco Mode Kit** into your application, you can use the computed `EcoStatus.mode` (`NORMAL`, `BALANCED`, `ECO`, `EXTREME_ECO`) to dynamically adjust your app's resource consumption, background polling, network sync frequency, and UI fidelity.

---

## Recommended Pattern (`when (status.mode)`)

```kotlin
when (status.mode) {
    EcoMode.NORMAL -> {
        enableAnimations()
        preloadImages()
        syncFrequently()
    }

    EcoMode.BALANCED -> {
        reduceBackgroundWork()
    }

    EcoMode.ECO -> {
        deferNonCriticalWork()
        reduceImageQuality()
    }

    EcoMode.EXTREME_ECO -> {
        performCriticalWorkOnly()
    }
}
```

---

## Optimization Breakdown by Mode

### 1. `EcoMode.NORMAL` (Score 71–100)
- **State**: Optimal device resources (battery high, temperature normal, ample RAM).
- **Actions**:
  - Enable high-fidelity animations and transitions.
  - Preload images and cache resources aggressively.
  - Sync data frequently with backend services.

### 2. `EcoMode.BALANCED` (Score 46–70)
- **State**: Mild resource pressure or moderate background load.
- **Actions**:
  - Reduce non-essential background polling frequency.
  - Maintain normal animations and sync frequency unless deeper resource pressure occurs.

### 3. `EcoMode.ECO` (Score 26–45)
- **State**: Resource pressure detected (low battery, warm thermal state, or high RAM usage).
- **Actions**:
  - Defer heavy background sync tasks and pre-fetching.
  - Reduce image thumbnail quality and network payload sizes.
  - Throttling polling intervals.

### 4. `EcoMode.EXTREME_ECO` (Score 0–25)
- **State**: Critical low battery, severe thermal throttling, or critical memory pressure.
- **Actions**:
  - Restrict application behavior to user-driven critical operations only.
  - Disable all non-essential UI animations.
  - Suspend non-critical background network calls and telemetry logging.

# Architecture Overview

**Eco Mode Android** follows clean architectural principles, separating low-level platform telemetry retrieval, scoring calculation, and public-facing manager orchestration.

---

## Component Diagram

```mermaid
graph TD
    A[Client App / ViewModel / Composable] -->|Calls / Listens| B(EcoModeManager)
    B -->|Fetches Raw Data| C[DeviceTelemetry]
    B -->|Calculates Score| D[EcoScoreEngine]
    C -->|Queries Android APIs| E[BatteryManager / PowerManager / ConnectivityManager / StatFs / Thermal]
    D -->|Outputs| F[EcoStatus]
    B -->|Emits to Listeners| G[EcoStatusListener]
```

---

## Core Classes & Modules

1. **`DeviceTelemetry` (`android-eco-kit`)**:
   - Encapsulates Android system service queries (`Context.BATTERY_SERVICE`, `POWER_SERVICE`, `CONNECTIVITY_SERVICE`, `ACTIVITY_SERVICE`, `POWER_SERVICE`).
   - Retrieves `BatteryInfo`, `MemoryInfo`, `ThermalInfo`, `NetworkInfo`, and `DeviceInfo`.

2. **`EcoScoreEngine` (`android-eco-kit`)**:
   - Pure Kotlin logic class responsible for computing `EcoScore`, `EcoMode`, and active driver reasons (`reasons`) based on `EcoConfig`.

3. **`EcoModeManager` (`android-eco-kit`)**:
   - Main thread-safe entry point managing background execution (`ExecutorService`, `Handler`), polling intervals (`startMonitoring` / `stopMonitoring`), and thread safety (`CopyOnWriteArraySet` for listeners).

4. **`EcoManagerProvider` & Coroutine Extensions (`app`)**:
   - Provides clean singleton instantiation and reactive coroutine flow integration (`statusFlow()`) for Jetpack Compose applications.

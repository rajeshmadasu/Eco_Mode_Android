# flutter-eco-mode Android/Kotlin 1.0.1

This is the native Android/Kotlin version of the requested library.

It has **no Flutter dependency** and can be used from Kotlin or Java Android applications.

## Features

- Battery level and charging state
- Android Battery Saver / Power Save detection
- Battery temperature
- Android thermal status on API 29+
- Memory pressure
- CPU core count and device information
- Network transport, metered and validated state
- 0-100 eco score
- NORMAL / BALANCED / ECO / EXTREME_ECO modes
- Configurable thresholds
- Synchronous and asynchronous status APIs
- Listener-based monitoring
- Maven publishing and AAR generation

## Kotlin usage

```kotlin
val ecoMode = EcoModeManager.create(this)

ecoMode.addListener(EcoStatusListener { status ->
    when (status.mode) {
        EcoMode.NORMAL -> { /* normal behavior */ }
        EcoMode.BALANCED -> { /* reduce non-critical work */ }
        EcoMode.ECO -> { /* defer expensive work */ }
        EcoMode.EXTREME_ECO -> { /* critical work only */ }
    }
})

ecoMode.startMonitoring()
```

One-shot:

```kotlin
val status = ecoMode.getEcoStatus()

Log.d("EcoMode", "score=${status.score}")
Log.d("EcoMode", "mode=${status.mode}")
Log.d("EcoMode", "reasons=${status.reasons}")
```

Individual telemetry:

```kotlin
ecoMode.getBatteryInfo()
ecoMode.getMemoryInfo()
ecoMode.getDeviceInfo()
ecoMode.getNetworkInfo()
ecoMode.getThermalInfo()
```

Async:

```kotlin
ecoMode.getEcoStatusAsync { status ->
    // Main thread callback
}
```

Configuration:

```kotlin
val ecoMode = EcoModeManager.create(
    this,
    EcoConfig(
        batteryEcoThreshold = 30,
        batteryExtremeThreshold = 15,
        thermalEcoTemperatureCelsius = 42.0,
        thermalExtremeTemperatureCelsius = 48.0,
        memoryEcoPercent = 80,
        memoryExtremePercent = 92,
        pollingIntervalMillis = 5_000L
    )
)
```

## Build

```bash
./gradlew :eco-mode:test
./gradlew :eco-mode:assembleRelease
```

AAR:

```text
eco-mode/build/outputs/aar/eco-mode-release.aar
```

Local Maven:

```bash
./gradlew :eco-mode:publishReleasePublicationToMavenLocal
```

Then:

```kotlin
repositories { mavenLocal() }

dependencies {
    implementation("com.example:flutter-eco-mode:1.0.1")
}
```

## Design

The library is an application-level adaptive signal. It does not change Android system Battery Saver settings.

The score is a heuristic, not a direct measurement of energy consumption. Calibrate it against your application's workload before using it for automated product decisions.

## Android baseline

- minSdk 23
- compileSdk 36
- Java 17
- Kotlin 2.3.20
- Android Gradle Plugin 8.13.2

For a long-term native-only product, consider eventually renaming the artifact from `flutter-eco-mode` to `eco-mode-android`; the current name is retained to match the requested product name.

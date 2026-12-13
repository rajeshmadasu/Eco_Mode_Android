# Eco Mode Android

Eco Mode Android 1.0.1 is a native Kotlin library for Android apps written in Kotlin or Java. It combines battery, thermal, memory and network signals into an Eco Score and recommends an operating mode. The `:app` module demonstrates the library in Jetpack Compose.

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
./gradlew :android-eco-kit:test
./gradlew :android-eco-kit:assembleRelease
```

AAR:

```text
android-eco-kit/build/outputs/aar/android-eco-kit-release.aar
```

Local Maven:

```bash
./gradlew :android-eco-kit:publishReleasePublicationToMavenLocal
```

Then:

```kotlin
repositories { mavenLocal() }

dependencies {
    implementation("com.example:eco-mode-android:1.0.1")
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

The Maven artifact is now `eco-mode-android`. Existing Kotlin and Java imports are unchanged.

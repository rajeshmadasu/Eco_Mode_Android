# Getting Started with Android Eco Mode Kit

The **Eco Mode Kit** is a lightweight, high-performance Android library designed to monitor device telemetry (Battery, Memory, Thermal status, and Network conditions) and compute a real-time **Eco Score** and **Eco Mode** to optimize your app's power consumption and background resource usage.

---

## Installation

Add the `:android-eco-kit` library module to your project dependency in `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":android-eco-kit"))
}
```

---

## Quick Initialization

Initialize `EcoModeManager` using the factory method in your Application class, ViewModel, or Activity:

```kotlin
import com.example.flutter_ecomode.EcoModeManager
import com.example.flutter_ecomode.EcoConfig

// Create instance with default configuration
val ecoModeManager = EcoModeManager.create(context)
```

---

## Basic Usage

### 1. Synchronous Telemetry & Status Check
```kotlin
val status = ecoModeManager.getEcoStatus()
val score = status.score // 0 to 100
val mode = status.mode   // NORMAL, BALANCED, ECO, EXTREME_ECO

println("Current Eco Score: $score ($mode)")
```

### 2. Asynchronous Status Check
```kotlin
ecoModeManager.getEcoStatusAsync { status ->
    // Executed on Main Thread safely
    updateUi(status)
}
```

### 3. Real-Time Background Monitoring & Listeners
```kotlin
val listener = EcoStatusListener { status ->
    // Triggered periodically based on polling interval
    println("Eco status changed: Score = ${status.score}, Mode = ${status.mode}")
}

// Register listener
ecoModeManager.addListener(listener)

// Start background monitoring (default polling interval: 5 seconds)
ecoModeManager.startMonitoring()

// Stop monitoring when done
// ecoModeManager.stopMonitoring()
// ecoModeManager.removeListener(listener)
// ecoModeManager.close()
```

### 4. Kotlin Coroutine Flow Integration
If you prefer reactive streams with Jetpack Compose or Coroutines, collect updates via `callbackFlow`:

```kotlin
fun EcoModeManager.statusFlow(): Flow<EcoStatus> = callbackFlow {
    val listener = EcoStatusListener { trySend(it) }
    addListener(listener)
    trySend(getEcoStatus())
    awaitClose { removeListener(listener) }
}
```

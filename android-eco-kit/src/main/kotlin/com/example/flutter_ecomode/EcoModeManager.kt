package com.example.flutter_ecomode

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class EcoModeManager private constructor(
    context: Context,
    initialConfig: EcoConfig = EcoConfig()
) {
    companion object {
        @JvmStatic
        fun create(context: Context, config: EcoConfig = EcoConfig()): EcoModeManager =
            EcoModeManager(context.applicationContext, config)
    }

    private val telemetry = DeviceTelemetry(context)
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArraySet<EcoStatusListener>()
    private val monitoring = AtomicBoolean(false)
    private var config = initialConfig
    private val scoreEngine = EcoScoreEngine(initialConfig)

    private val monitorRunnable = object : Runnable {
        override fun run() {
            if (!monitoring.get()) return
            refreshAsync()
            mainHandler.postDelayed(this, config.pollingIntervalMillis.coerceAtLeast(1_000L))
        }
    }

    @Synchronized
    fun updateConfig(newConfig: EcoConfig) {
        config = newConfig
        scoreEngine.updateConfig(newConfig)
        if (monitoring.get()) {
            mainHandler.removeCallbacks(monitorRunnable)
            mainHandler.post(monitorRunnable)
        }
    }

    fun getConfig(): EcoConfig = config
    fun getBatteryInfo(): BatteryInfo = telemetry.batteryInfo()
    fun getMemoryInfo(): MemoryInfo = telemetry.memoryInfo()
    fun getDeviceInfo(): DeviceInfo = telemetry.deviceInfo()
    fun getNetworkInfo(): NetworkInfo = telemetry.networkInfo()
    fun getThermalInfo(): ThermalInfo = telemetry.thermalInfo()

    fun getEcoStatus(): EcoStatus = scoreEngine.calculate(
        telemetry.batteryInfo(), telemetry.memoryInfo(),
        telemetry.thermalInfo(), telemetry.networkInfo()
    )

    fun getEcoStatusAsync(callback: (EcoStatus) -> Unit) {
        executor.execute {
            val status = getEcoStatus()
            mainHandler.post { callback(status) }
        }
    }

    fun addListener(listener: EcoStatusListener) { listeners += listener }
    fun removeListener(listener: EcoStatusListener) { listeners -= listener }

    fun startMonitoring() {
        if (!monitoring.compareAndSet(false, true)) return
        mainHandler.removeCallbacks(monitorRunnable)
        mainHandler.post(monitorRunnable)
    }

    fun stopMonitoring() {
        if (!monitoring.compareAndSet(true, false)) return
        mainHandler.removeCallbacks(monitorRunnable)
    }

    fun isMonitoring(): Boolean = monitoring.get()

    fun close() {
        stopMonitoring()
        listeners.clear()
        executor.shutdownNow()
    }

    private fun refreshAsync() {
        executor.execute {
            val status = getEcoStatus()
            mainHandler.post {
                listeners.forEach { it.onEcoStatusChanged(status) }
            }
        }
    }
}

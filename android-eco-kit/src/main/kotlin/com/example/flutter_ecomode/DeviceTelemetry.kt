package com.example.flutter_ecomode

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager

internal class DeviceTelemetry(context: Context) {
    private val appContext = context.applicationContext

    fun batteryInfo(): BatteryInfo {
        val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val normalized = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> ChargingState.CHARGING
            BatteryManager.BATTERY_STATUS_FULL -> ChargingState.FULL
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> ChargingState.NOT_CHARGING
            BatteryManager.BATTERY_STATUS_DISCHARGING -> ChargingState.DISCHARGING
            else -> ChargingState.UNKNOWN
        }
        val temperature = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
        val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, 0) ?: 0
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        return BatteryInfo(normalized, charging, powerManager.isPowerSaveMode, temperature, health, plugged)
    }

    fun memoryInfo(): MemoryInfo {
        val manager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        return MemoryInfo(info.totalMem, info.availMem, info.lowMemory)
    }

    fun deviceInfo(): DeviceInfo = DeviceInfo(
        Build.MANUFACTURER, Build.MODEL, Build.BRAND, Build.VERSION.SDK_INT,
        Runtime.getRuntime().availableProcessors(), memoryInfo().totalBytes
    )

    fun networkInfo(): NetworkInfo {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return NetworkInfo(false, NetworkTransport.NONE, manager.isActiveNetworkMetered, false)
        val capabilities = manager.getNetworkCapabilities(network)
            ?: return NetworkInfo(false, NetworkTransport.NONE, manager.isActiveNetworkMetered, false)
        val transport = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.CELLULAR
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransport.ETHERNET
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> NetworkTransport.BLUETOOTH
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkTransport.VPN
            else -> NetworkTransport.OTHER
        }
        val notCongested = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_CONGESTED)
        } else {
            true
        }
        return NetworkInfo(
            connected = true,
            transport = transport,
            metered = manager.isActiveNetworkMetered,
            validated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            downstreamBandwidthKbps = capabilities.linkDownstreamBandwidthKbps,
            upstreamBandwidthKbps = capabilities.linkUpstreamBandwidthKbps,
            notCongested = notCongested
        )
    }

    fun thermalInfo(): ThermalInfo {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return ThermalInfo(ThermalStatus.UNKNOWN, -1, "unknown")
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        val raw = powerManager.currentThermalStatus
        val status = when (raw) {
            PowerManager.THERMAL_STATUS_NONE -> ThermalStatus.NONE
            PowerManager.THERMAL_STATUS_LIGHT -> ThermalStatus.LIGHT
            PowerManager.THERMAL_STATUS_MODERATE -> ThermalStatus.MODERATE
            PowerManager.THERMAL_STATUS_SEVERE -> ThermalStatus.SEVERE
            PowerManager.THERMAL_STATUS_CRITICAL -> ThermalStatus.CRITICAL
            PowerManager.THERMAL_STATUS_EMERGENCY -> ThermalStatus.EMERGENCY
            PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalStatus.SHUTDOWN
            else -> ThermalStatus.UNKNOWN
        }
        return ThermalInfo(status, raw, status.name.lowercase())
    }
}

package com.example.ecomodesample.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EcoGreen = Color(0xFF2E7D32)
val EcoBlue = Color(0xFF0288D1)
val EcoOrange = Color(0xFFED6C02)
val EcoRed = Color(0xFFD32F2F)

// Telemetry Card Accent Colors (Light & Dark friendly)
val BatteryGreenLight = Color(0xFFE8F5E9)
val BatteryGreenDark = Color(0xFF1B3822)
val BatteryGreenIcon = Color(0xFF2E7D32)

val MemoryBlueLight = Color(0xFFE3F2FD)
val MemoryBlueDark = Color(0xFF0D2D4A)
val MemoryBlueIcon = Color(0xFF1565C0)

val ThermalOrangeLight = Color(0xFFFFF3E0)
val ThermalOrangeDark = Color(0xFF422100)
val ThermalOrangeIcon = Color(0xFFE65100)

val NetworkVioletLight = Color(0xFFF3E5F5)
val NetworkVioletDark = Color(0xFF35123D)
val NetworkVioletIcon = Color(0xFF7B1FA2)

val DeviceAmberLight = Color(0xFFE0F2F1)
val DeviceAmberDark = Color(0xFF00363A)
val DeviceAmberIcon = Color(0xFF00695C)

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A60),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF74F8E5),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF4A635F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E3),
    onSecondaryContainer = Color(0xFF051F1C),
    tertiary = Color(0xFF4B607C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD3E4FF),
    onTertiaryContainer = Color(0xFF041C35),
    background = Color(0xFFF4FBF9),
    onBackground = Color(0xFF161D1B),
    surface = Color(0xFFF4FBF9),
    onSurface = Color(0xFF161D1B),
    surfaceVariant = Color(0xFFDAE5E1),
    onSurfaceVariant = Color(0xFF3F4947),
    outline = Color(0xFF6F7977)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF53DBC9),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFF74F8E5),
    secondary = Color(0xFFB1CCC7),
    onSecondary = Color(0xFF1C3531),
    secondaryContainer = Color(0xFF334B47),
    onSecondaryContainer = Color(0xFFCCE8E3),
    tertiary = Color(0xFFB3C8E8),
    onTertiary = Color(0xFF1C314B),
    tertiaryContainer = Color(0xFF334863),
    onTertiaryContainer = Color(0xFFD3E4FF),
    background = Color(0xFF0E1513),
    onBackground = Color(0xFFDDE4E1),
    surface = Color(0xFF0E1513),
    onSurface = Color(0xFFDDE4E1),
    surfaceVariant = Color(0xFF3F4947),
    onSurfaceVariant = Color(0xFFBEC9C5),
    outline = Color(0xFF889390)
)

@Composable
fun EcoSampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

package com.example.ecomodesample.ui.components

import com.example.ecomodesample.ui.theme.GlassCard
import com.example.ecomodesample.ui.theme.liquidGauge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Speed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecomodesample.ui.theme.EcoBlue
import com.example.ecomodesample.ui.theme.EcoGreen
import com.example.ecomodesample.ui.theme.EcoOrange
import com.example.ecomodesample.ui.theme.EcoRed
import com.example.flutter_ecomode.EcoMode
import com.example.flutter_ecomode.EcoStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcoScoreCard(
    status: EcoStatus?,
    modifier: Modifier = Modifier
) {
    val score = status?.score ?: 100
    val mode = status?.mode ?: EcoMode.NORMAL
    val reasons = status?.reasons ?: emptyList()

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (accent, modeText) = when (mode) {
        EcoMode.NORMAL -> EcoGreen to "NORMAL"
        EcoMode.BALANCED -> EcoBlue to "BALANCED"
        EcoMode.ECO -> EcoOrange to "ECO"
        EcoMode.EXTREME_ECO -> EcoRed to "EXTREME ECO"
    }

    val modeColor = if (isDark) androidx.compose.ui.graphics.lerp(accent, Color.White, .48f) else accent
    val cardBgColor = if (isDark) modeColor.copy(alpha = 0.22f) else modeColor.copy(alpha = 0.12f)

    GlassCard(tint = cardBgColor, modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Score",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Eco Score & Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = modeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = modeText,
                        color = modeColor,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(90.dp).liquidGauge(score / 100f, modeColor)
                ) {
                    CircularProgressIndicator(
                        progress = { (score / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.size(90.dp),
                        color = modeColor,
                        trackColor = modeColor.copy(alpha = 0.2f),
                        strokeWidth = 8.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/ 100",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column {
                    Text(
                        text = when (mode) {
                            EcoMode.NORMAL -> "Optimal system resources. Full background & high-fidelity features enabled."
                            EcoMode.BALANCED -> "Mild resource load. Consider throttling non-essential background tasks."
                            EcoMode.ECO -> "Resource pressure detected. Defer heavy network or compute operations."
                            EcoMode.EXTREME_ECO -> "Critical low resources / high thermal. Restrict to critical operations only."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    status?.timestampMillis?.let { timestamp ->
                        Spacer(modifier = Modifier.height(6.dp))
                        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
                        Text(
                            text = "Last updated at $timeStr",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Active Eco Drivers / Reasons:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            val displayReasons = if (reasons.isEmpty()) listOf("Battery healthy", "Thermal healthy", "Memory healthy") else reasons

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                displayReasons.forEach { reason ->
                    AssistChip(
                        onClick = {},
                        label = { Text(reason, fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = modeColor.copy(alpha = 0.1f),
                            labelColor = modeColor
                        )
                    )
                }
            }
        }
    }
}

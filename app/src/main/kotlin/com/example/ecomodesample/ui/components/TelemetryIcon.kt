package com.example.ecomodesample.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

internal enum class TelemetrySymbol { Battery, Chip, Thermometer, Network, Device }

@Composable
internal fun TelemetryIcon(symbol: TelemetrySymbol, color: Color, level: Float = 1f) {
    val progress = remember(symbol) { Animatable(0f) }
    LaunchedEffect(symbol, level) {
        val target = level.coerceIn(0f, 1f)
        if (symbol == TelemetrySymbol.Thermometer && progress.value == 0f && target > 0f) {
            progress.animateTo(target, keyframes {
                durationMillis = 1200
                1f at 550
            })
        } else {
            progress.animateTo(target, tween(900))
        }
    }

    Canvas(Modifier.size(24.dp)) {
        scale(size.minDimension / 24f, pivot = Offset.Zero) {
            val fraction = progress.value
            val track = color.copy(alpha = .24f)
            val outline = Stroke(width = 1.8f, cap = StrokeCap.Round)
            when (symbol) {
                TelemetrySymbol.Battery -> {
                    drawRoundRect(color, Offset(6f, 4f), Size(12f, 18f), CornerRadius(2f), style = outline)
                    drawLine(color, Offset(10f, 1.5f), Offset(14f, 1.5f), 2f, StrokeCap.Round)
                    val height = 14f * fraction
                    drawRoundRect(color, Offset(8f, 20f - height), Size(8f, height), CornerRadius(1f))
                }
                TelemetrySymbol.Network -> {
                    val origin = Offset(12f, 19f)
                    drawCircle(if (fraction > 0f) color else track, 1.8f, origin)
                    for (index in 0..2) {
                        val radius = 5.5f + index * 4f
                        val strength = (fraction * 3f - index).coerceIn(0f, 1f)
                        drawArc(
                            color.copy(alpha = .22f + .78f * strength), 225f, 90f, false,
                            origin - Offset(radius, radius), Size(radius * 2, radius * 2),
                            style = Stroke(2.3f, cap = StrokeCap.Round)
                        )
                    }
                    if (level == 0f) {
                        drawLine(color, Offset(4f, 3f), Offset(20f, 20f), 2f, StrokeCap.Round)
                    }
                }
                TelemetrySymbol.Thermometer -> {
                    drawRoundRect(color, Offset(8f, 2f), Size(6f, 17f), CornerRadius(3f), style = outline)
                    drawCircle(color, 4.5f, Offset(11f, 17.5f))
                    drawLine(color, Offset(11f, 17f), Offset(11f, 17f - 12f * fraction), 2.5f, StrokeCap.Round)
                    repeat(3) { i ->
                        val y = 4f + i * 3.5f
                        drawLine(color, Offset(17f, y), Offset(20f, y), 1.6f, StrokeCap.Round)
                    }
                }
                TelemetrySymbol.Chip -> drawChip(color, fraction)
                TelemetrySymbol.Device -> {
                    drawRoundRect(color, Offset(2f, 3f), Size(20f, 14f), CornerRadius(2f), style = outline)
                    drawLine(color, Offset(12f, 17f), Offset(12f, 21f), 2f)
                    drawLine(color, Offset(7f, 21f), Offset(17f, 21f), 2f, StrokeCap.Round)
                    drawRect(track, Offset(4f, 5f), Size(16f, 10f))
                    val y = 5f + 10f * fraction
                    drawLine(color.copy(alpha = 1f - fraction), Offset(4f, y), Offset(20f, y), 2f)
                    drawRect(color.copy(alpha = .48f), Offset(4f, 5f), Size(16f, y - 5f))
                }
            }
        }
    }
}

private fun DrawScope.drawChip(color: Color, progress: Float) {
    val corners = listOf(Offset(5f, 5f), Offset(19f, 5f), Offset(19f, 19f), Offset(5f, 19f))
    corners.forEachIndexed { index, start ->
        val end = corners[(index + 1) % 4]
        val amount = (progress * 6f - index).coerceIn(0f, 1f)
        drawLine(color.copy(alpha = .22f), start, end, 2f)
        drawLine(color, start, start + (end - start) * amount, 2f, StrokeCap.Round)
    }
    val pin = (progress * 3f - 2f).coerceIn(0f, 1f) * 3f
    for (i in 8..16 step 4) {
        val p = i.toFloat()
        drawLine(color, Offset(p, 5f), Offset(p, 5f - pin), 2f)
        drawLine(color, Offset(p, 19f), Offset(p, 19f + pin), 2f)
        drawLine(color, Offset(5f, p), Offset(5f - pin, p), 2f)
        drawLine(color, Offset(19f, p), Offset(19f + pin, p), 2f)
    }
    drawRoundRect(color.copy(alpha = progress), Offset(8f, 8f), Size(8f, 8f), CornerRadius(1f))
}

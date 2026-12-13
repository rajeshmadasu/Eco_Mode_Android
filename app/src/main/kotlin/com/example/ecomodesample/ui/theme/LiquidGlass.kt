package com.example.ecomodesample.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
internal fun Modifier.liquidBackdrop(): Modifier {
    val dark = MaterialTheme.colorScheme.background.luminance() < .5f
    val base = if (dark) Color(0xFF102F37) else Color(0xFFF8FCFC)
    val mint = if (dark) Color(0xFF18796F) else Color(0xFFA2EFDC)
    val blue = if (dark) Color(0xFF205461) else Color(0xFFC7E9ED)
    return drawWithCache {
        val sea = Brush.radialGradient(
            listOf(mint, Color.Transparent), Offset(size.width, size.height * .12f), size.width
        )
        val sky = Brush.radialGradient(
            listOf(blue, Color.Transparent), Offset(0f, size.height * .64f), size.width
        )
        onDrawBehind {
            drawRect(base)
            drawRect(sea)
            drawRect(sky)
        }
    }
}

@Composable
internal fun GlassCard(
    tint: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < .5f
    val shape = RoundedCornerShape(21.dp)
    val light = Color.White.copy(alpha = if (dark) .38f else .94f)
    val rim = Brush.linearGradient(listOf(light, Color.White.copy(.08f), light.copy(if (dark) .18f else .64f)))
    val pane = Brush.linearGradient(
        0f to Color.White.copy(if (dark) .12f else .56f),
        .42f to Color.White.copy(if (dark) .035f else .18f),
        1f to tint.copy(alpha = tint.alpha * .28f)
    )
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(surface.copy(alpha = if (dark) .38f else .30f))
            .background(pane)
            .border(.75.dp, rim, shape),
        content = content
    )
}

internal fun Modifier.liquidGauge(level: Float, color: Color) = clip(CircleShape).drawWithCache {
    val w = size.width
    val h = size.height
    val y = h * (1f - level.coerceIn(0f, 1f))
    val wave = minOf(h * .16f, y, h - y)
    val water = Path().apply {
        moveTo(0f, y)
        cubicTo(w * .4f, y - wave, w * .6f, y + wave, w, y)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    val fill = Brush.verticalGradient(listOf(color.copy(.12f), color.copy(.35f)), startY = y, endY = h + 1f)
    val gloss = Brush.radialGradient(
        listOf(Color.White.copy(.42f), Color.Transparent), Offset(w * .32f, h * .18f), w * .42f
    )
    onDrawBehind {
        drawPath(water, fill)
        drawRect(gloss)
    }
}

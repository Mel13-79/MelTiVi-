package com.example.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val BackdropTop = Color(0xFF04121A)
private val BackdropBottom = Color(0xFF0A2B3A)
private val GlowInner = Color(0xFF5CC8E6)
private val GlowOuter = Color(0xFF1E7C99)

/** Фон в стиле баннера MelTiVi: тёмный сине-зелёный градиент и мягкое свечение в правом нижнем углу. */
fun Modifier.meltiviBackdrop(): Modifier = drawBehind {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(BackdropTop, BackdropBottom),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(GlowInner.copy(alpha = 0.30f), GlowOuter.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(size.width, size.height),
            radius = size.maxDimension * 0.6f
        )
    )
}

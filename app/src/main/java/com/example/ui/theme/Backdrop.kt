package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Фон в стиле баннера MelTiVi: градиент из основного фона темы к его светлому варианту
 * и мягкое свечение акцентным цветом в правом нижнем углу.
 */
@Composable
fun Modifier.meltiviBackdrop(): Modifier {
    val current = palette
    val glowInner = current.accent
    val glowOuter = current.accentPressed
    return drawBehind {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(current.background, current.card),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowInner.copy(alpha = 0.30f),
                    glowOuter.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(size.width, size.height),
                radius = size.maxDimension * 0.6f
            )
        )
    }
}

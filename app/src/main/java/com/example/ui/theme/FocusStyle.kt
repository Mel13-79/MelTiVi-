package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Единый стиль фокуса пульта: полупрозрачная заливка WarmOrange и рамка 2.dp.
 * Применять после clip по форме компонента; без фокуса модификатор ничего не меняет.
 */
@Composable
fun Modifier.focusBorder(isFocused: Boolean, shape: Shape): Modifier {
    if (!isFocused) return this
    return this
        .background(WarmOrange.copy(alpha = 0.25f), shape)
        .border(2.dp, WarmOrange, shape)
}

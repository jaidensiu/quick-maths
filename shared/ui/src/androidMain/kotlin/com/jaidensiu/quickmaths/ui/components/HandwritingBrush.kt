package com.jaidensiu.quickmaths.ui.components

import androidx.ink.brush.Brush
import androidx.ink.brush.StockBrushes

internal fun handwritingBrush(color: Int, widthPx: Float): Brush = Brush.createWithColorIntArgb(
    family = StockBrushes.marker(),
    colorIntArgb = color,
    size = widthPx,
    epsilon = 0.1f,
)

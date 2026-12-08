package com.jaidensiu.quickmaths.ui.components

import androidx.compose.ui.graphics.Path
import com.jaidensiu.quickmaths.domain.HandwritingPoint

internal fun List<HandwritingPoint>.toSmoothedPath(): Path {
    val path = Path()
    val first = firstOrNull() ?: return path
    path.moveTo(x = first.x, y = first.y)
    var last = first
    for (i in 1 until size) {
        val point = this[i]
        path.quadraticTo(
            x1 = last.x,
            y1 = last.y,
            x2 = (last.x + point.x) / 2f,
            y2 = (last.y + point.y) / 2f,
        )
        last = point
    }
    path.lineTo(x = last.x, y = last.y)
    return path
}

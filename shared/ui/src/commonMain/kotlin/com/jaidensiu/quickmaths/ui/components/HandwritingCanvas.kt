package com.jaidensiu.quickmaths.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.jaidensiu.quickmaths.domain.HandwritingStroke

@Composable
internal expect fun HandwritingCanvas(
    strokes: List<HandwritingStroke>,
    questionNumber: Int,
    onStrokeFinished: (HandwritingStroke) -> List<HandwritingStroke>,
    modifier: Modifier,
    onStrokeStarted: () -> Unit,
    onStrokeMoved: (speedPxPerMs: Float) -> Unit,
    onStrokeCancelled: () -> Unit,
    strokeWidth: Dp,
    strokeColor: Color,
)

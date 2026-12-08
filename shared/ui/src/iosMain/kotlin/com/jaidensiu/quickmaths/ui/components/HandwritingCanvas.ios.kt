@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.jaidensiu.quickmaths.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.jaidensiu.quickmaths.domain.HandwritingPoint
import com.jaidensiu.quickmaths.domain.HandwritingStroke
import kotlin.math.hypot
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectMake
import platform.QuartzCore.CAShapeLayer
import platform.QuartzCore.CATransaction
import platform.QuartzCore.kCALineCapRound
import platform.QuartzCore.kCALineJoinRound
import platform.UIKit.UIBezierPath
import platform.UIKit.UIColor
import platform.UIKit.UIEvent
import platform.UIKit.UITouch
import platform.UIKit.UIView

@Composable
internal actual fun HandwritingCanvas(
    strokes: List<HandwritingStroke>,
    questionNumber: Int,
    onStrokeFinished: (HandwritingStroke) -> List<HandwritingStroke>,
    modifier: Modifier,
    onStrokeStarted: () -> Unit,
    onStrokeMoved: (speedPxPerMs: Float) -> Unit,
    onStrokeCancelled: () -> Unit,
    strokeWidth: Dp,
    strokeColor: Color,
) {
    val pixelScale = LocalDensity.current.density.toDouble()
    val background = MaterialTheme.colorScheme.background
    val view = remember { InkView() }

    // Apply the ink state before Compose presents the question. UIKitView updates can lag a frame.
    SideEffect {
        view.updateQuestion(questionNumber)
        view.onStrokeStarted = onStrokeStarted
        view.onStrokeMoved = onStrokeMoved
        view.onStrokeFinished = onStrokeFinished
        view.onStrokeCancelled = onStrokeCancelled
        view.updateStyle(strokeWidth.value.toDouble(), strokeColor, background)
        view.updateStrokes(strokes, pixelScale)
    }

    UIKitView(
        factory = { view },
        modifier = modifier.fillMaxSize().clipToBounds(),
        onRelease = { it.cancelStroke() },
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative,
            isNativeAccessibilityEnabled = false,
        ),
    )
}

/** Uses native touch samples and updates the live ink independently of Compose. */
private class InkView : UIView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var onStrokeStarted: () -> Unit = {}
    var onStrokeMoved: (Float) -> Unit = {}
    var onStrokeFinished: (HandwritingStroke) -> List<HandwritingStroke> = { emptyList() }
    var onStrokeCancelled: () -> Unit = {}

    private val finishedLayer = CAShapeLayer()
    private val activeLayer = CAShapeLayer()
    private var questionNumber: Int? = null
    private var ownerStrokes = emptyList<HandwritingStroke>()
    private var pixelScale = 1.0
    private var inkColor = Color.Unspecified
    private var canvasColor = Color.Unspecified
    private var activeTouch: UITouch? = null
    private val points = mutableListOf<HandwritingPoint>()
    private var lastMove: HandwritingPoint? = null

    init {
        clipsToBounds = true
        for (inkLayer in listOf(finishedLayer, activeLayer)) {
            inkLayer.fillColor = null
            inkLayer.lineCap = kCALineCapRound
            inkLayer.lineJoin = kCALineJoinRound
            layer.addSublayer(inkLayer)
        }
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        withoutAnimation {
            finishedLayer.frame = bounds
            activeLayer.frame = bounds
        }
    }

    fun updateStyle(width: Double, color: Color, background: Color) {
        if (canvasColor != background) {
            canvasColor = background
            backgroundColor = background.toUIColor()
        }
        if (inkColor == color && activeLayer.lineWidth == width) return
        inkColor = color
        val cgColor = color.toUIColor().CGColor
        withoutAnimation {
            finishedLayer.strokeColor = cgColor
            finishedLayer.lineWidth = width
            activeLayer.strokeColor = cgColor
            activeLayer.lineWidth = width
        }
    }

    fun updateQuestion(number: Int) {
        if (questionNumber != number) {
            cancelStroke()
            questionNumber = number
        }
    }

    fun updateStrokes(strokes: List<HandwritingStroke>, scale: Double) {
        if (ownerStrokes === strokes && pixelScale == scale) return
        if (pixelScale != scale) {
            cancelStroke()
            pixelScale = scale
        }
        ownerStrokes = strokes
        val path = if (strokes.isEmpty()) {
            null
        } else {
            UIBezierPath().apply {
                for (stroke in strokes) {
                    appendStroke(stroke.points)
                }
            }
        }
        withoutAnimation {
            finishedLayer.contentsScale = scale
            activeLayer.contentsScale = scale
            finishedLayer.path = path?.CGPath
        }
    }

    override fun touchesBegan(touches: Set<*>, withEvent: UIEvent?) {
        if (activeTouch != null) return
        val touch = touches.filterIsInstance<UITouch>().firstOrNull() ?: return
        activeTouch = touch
        val point = pointFor(touch)
        points.add(point)
        lastMove = point
        renderActiveStroke(points)
        onStrokeStarted()
    }

    override fun touchesMoved(touches: Set<*>, withEvent: UIEvent?) {
        val touch = activeTouch ?: return
        if (touch !in touches) return
        val current = appendSamples(touch, withEvent)

        // Predicted points are only drawn on the live layer. Recognition receives measured samples.
        val predicted = mutableListOf<HandwritingPoint>()
        var lastTime = points.last().timeMillis
        for (sample in withEvent?.predictedTouchesForTouch(touch).orEmpty()) {
            if (sample !is UITouch) continue
            val prediction = pointFor(sample)
            if (prediction.timeMillis <= lastTime) continue
            predicted.add(prediction)
            lastTime = prediction.timeMillis
        }
        renderActiveStroke(points + predicted)

        val previous = lastMove ?: return
        val elapsedMs = current.timeMillis - previous.timeMillis
        if (elapsedMs > 0) {
            lastMove = current
            onStrokeMoved(hypot(current.x - previous.x, current.y - previous.y) / elapsedMs)
        }
    }

    override fun touchesEnded(touches: Set<*>, withEvent: UIEvent?) {
        val touch = activeTouch ?: return
        if (touch !in touches) return
        appendSamples(touch, withEvent)
        val stroke = HandwritingStroke(points.toList())
        resetStroke()
        // Draw the authoritative state before the next Compose update to avoid a gap at lift-off.
        updateStrokes(onStrokeFinished(stroke), pixelScale)
    }

    override fun touchesCancelled(touches: Set<*>, withEvent: UIEvent?) {
        if (activeTouch in touches) cancelStroke()
    }

    fun cancelStroke() {
        if (activeTouch == null) return
        resetStroke()
        onStrokeCancelled()
    }

    private fun appendSamples(touch: UITouch, event: UIEvent?): HandwritingPoint {
        for (sample in event?.coalescedTouchesForTouch(touch).orEmpty()) {
            if (sample is UITouch) appendPoint(pointFor(sample))
        }
        return pointFor(touch).also(::appendPoint)
    }

    private fun appendPoint(point: HandwritingPoint) {
        val last = points.last()
        if (point != last && point.timeMillis >= last.timeMillis) {
            points.add(point)
        }
    }

    private fun pointFor(touch: UITouch) = touch.preciseLocationInView(this).useContents {
        HandwritingPoint(
            x = (x * pixelScale).toFloat(),
            y = (y * pixelScale).toFloat(),
            timeMillis = (touch.timestamp * 1000).toLong(),
        )
    }

    private fun renderActiveStroke(samples: List<HandwritingPoint>) {
        val path = UIBezierPath().apply { appendStroke(samples) }
        withoutAnimation { activeLayer.path = path.CGPath }
    }

    private fun UIBezierPath.appendStroke(samples: List<HandwritingPoint>) {
        val first = samples.firstOrNull() ?: return
        moveToPoint(CGPointMake(first.x / pixelScale, first.y / pixelScale))
        if (samples.all { it.x == first.x && it.y == first.y }) {
            // A short segment with round caps gives stationary taps a visible dot.
            addLineToPoint(CGPointMake(first.x / pixelScale + 0.01, first.y / pixelScale))
            return
        }
        for (i in 1 until samples.lastIndex) {
            val point = samples[i]
            val next = samples[i + 1]
            addQuadCurveToPoint(
                CGPointMake(
                    (point.x + next.x) / (2 * pixelScale),
                    (point.y + next.y) / (2 * pixelScale),
                ),
                controlPoint = CGPointMake(point.x / pixelScale, point.y / pixelScale),
            )
        }
        val last = samples.last()
        addLineToPoint(CGPointMake(last.x / pixelScale, last.y / pixelScale))
    }

    private fun resetStroke() {
        activeTouch = null
        lastMove = null
        points.clear()
        withoutAnimation { activeLayer.path = null }
    }
}

private fun Color.toUIColor(): UIColor {
    val srgb = convert(ColorSpaces.Srgb)
    return UIColor.colorWithRed(
        srgb.red.toDouble(),
        srgb.green.toDouble(),
        srgb.blue.toDouble(),
        srgb.alpha.toDouble(),
    )
}

private inline fun withoutAnimation(update: () -> Unit) {
    CATransaction.begin()
    CATransaction.setDisableActions(true)
    try {
        update()
    } finally {
        CATransaction.commit()
    }
}

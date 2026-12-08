package com.jaidensiu.quickmaths.data.handwriting

import androidx.tracing.traceAsync
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import com.google.mlkit.vision.digitalink.recognition.RecognitionContext
import com.google.mlkit.vision.digitalink.recognition.WritingArea
import com.jaidensiu.quickmaths.domain.HandwritingPoint
import com.jaidensiu.quickmaths.platform.InkRecognizer
import com.jaidensiu.quickmaths.platform.selectRecognizedNumber
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Singleton
class NumberRecognizer @Inject constructor() : InkRecognizer {
    private val model = DigitalInkRecognitionModel
        .builder(DigitalInkRecognitionModelIdentifier.EN_US)
        .build()
    private val recognizer = DigitalInkRecognition.getClient(
        DigitalInkRecognizerOptions.builder(model).build(),
    )
    private val prepareMutex = Mutex()
    private var isPrepared = false

    /** Async trace cookie: a cancelled recognition can still be finishing when the next starts. */
    private val recognizeCookie = AtomicInteger()

    /** Outlives a timed-out prepare(), so a retry waits on it instead of starting over. */
    private var download: Task<Void>? = null

    override suspend fun isModelDownloaded(): Boolean {
        return isPrepared || RemoteModelManager.getInstance().isModelDownloaded(model).await()
    }

    override suspend fun prepare() {
        traceAsync(methodName = "NumberRecognizer.prepare", cookie = 0) {
            prepareMutex.withLock {
                if (isPrepared) {
                    return@withLock
                }
                val task = download?.takeUnless { it.isComplete && !it.isSuccessful }
                    ?: RemoteModelManager.getInstance()
                        .download(model, DownloadConditions.Builder().build())
                        .also { download = it }
                // ML Kit's download can wait indefinitely (e.g. offline), so bound it.
                try {
                    withTimeout(timeMillis = DOWNLOAD_TIMEOUT_MS) { task.await() }
                } catch (error: TimeoutCancellationException) {
                    // Rethrown as a plain exception: callers treat CancellationException as a cancel.
                    throw TimeoutException(
                        "Model download didn't finish within ${DOWNLOAD_TIMEOUT_MS}ms",
                    )
                }
                warmUp()
                isPrepared = true
            }
        }
    }

    override suspend fun recognize(
        strokes: List<List<HandwritingPoint>>,
        writingAreaWidth: Float?,
        writingAreaHeight: Float?,
    ): String {
        return traceAsync(
            methodName = "NumberRecognizer.recognize",
            cookie = recognizeCookie.incrementAndGet(),
        ) {
            val ink = Ink.builder().apply {
                strokes.forEach { points ->
                    addStroke(
                        Ink.Stroke.builder().apply {
                            points.forEach {
                                addPoint(Ink.Point.create(it.x, it.y, it.timeMillis))
                            }
                        }.build(),
                    )
                }
            }.build()
            val context = RecognitionContext.builder()
                .setPreContext("")
                .apply {
                    if (writingAreaWidth != null && writingAreaHeight != null) {
                        setWritingArea(WritingArea(writingAreaWidth, writingAreaHeight))
                    }
                }
                .build()
            val result = recognizer.recognize(ink, context).await()
            selectRecognizedNumber(result.candidates.map { it.text })
        }
    }

    private suspend fun warmUp() {
        traceAsync(methodName = "NumberRecognizer.warmUp", cookie = 0) {
            val stroke = Ink.Stroke.builder().apply {
                addPoint(Ink.Point.create(0f, 0f, 0L))
                addPoint(Ink.Point.create(1f, 1f, 16L))
            }.build()
            recognizer.recognize(Ink.builder().addStroke(stroke).build()).await()
        }
    }

    private companion object {
        const val DOWNLOAD_TIMEOUT_MS = 120_000L
    }
}

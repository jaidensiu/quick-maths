package com.jaidensiu.quickmaths.platform

import com.jaidensiu.quickmaths.domain.HandwritingPoint
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** The Swift host owns ML Kit and reports results through these callbacks. */
interface IosInkEngine {
    fun isModelDownloaded(): Boolean
    fun prepare(completion: IosInkPreparation)
    fun recognize(ink: IosInk, completion: IosInkRecognition)
}

class IosInk internal constructor(
    val strokes: List<IosInkStroke>,
    val width: Float,
    val height: Float,
)

class IosInkStroke internal constructor(val points: List<HandwritingPoint>)

class IosInkPreparation internal constructor(private val complete: (Result<Unit>) -> Unit) {
    fun succeed() = complete(Result.success(Unit))
    fun fail(message: String) = complete(Result.failure(IllegalStateException(message)))
}

class IosInkRecognition internal constructor(private val complete: (Result<List<String>>) -> Unit) {
    fun succeed(candidates: List<String>) = complete(Result.success(candidates))
    fun fail(message: String) = complete(Result.failure(IllegalStateException(message)))
}

internal class IosInkRecognizer(private val engine: IosInkEngine) : InkRecognizer {
    override suspend fun isModelDownloaded(): Boolean = engine.isModelDownloaded()

    override suspend fun prepare() {
        withTimeoutOrNull(130_000L) {
            suspendCancellableCoroutine<Unit> { continuation ->
                engine.prepare(IosInkPreparation { continuation.resumeWith(it) })
            }
        } ?: error("Handwriting model preparation timed out")
    }

    override suspend fun recognize(
        strokes: List<List<HandwritingPoint>>,
        writingAreaWidth: Float?,
        writingAreaHeight: Float?,
    ): String = withTimeoutOrNull(5_000L) {
        suspendCancellableCoroutine<String> { continuation ->
            val ink = IosInk(
                strokes.map(::IosInkStroke),
                writingAreaWidth ?: 0f,
                writingAreaHeight ?: 0f,
            )
            engine.recognize(
                ink,
                IosInkRecognition { result ->
                    result.fold(
                        onSuccess = { continuation.resume(selectRecognizedNumber(it)) },
                        onFailure = continuation::resumeWithException,
                    )
                },
            )
        }
    } ?: error("Handwriting recognition timed out")
}

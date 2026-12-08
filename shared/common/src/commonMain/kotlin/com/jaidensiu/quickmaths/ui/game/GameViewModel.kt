package com.jaidensiu.quickmaths.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaidensiu.quickmaths.domain.HandwritingStroke
import com.jaidensiu.quickmaths.domain.MathQuestion
import com.jaidensiu.quickmaths.platform.BestTimes
import com.jaidensiu.quickmaths.platform.GameAudio
import com.jaidensiu.quickmaths.platform.InkRecognizer
import com.jaidensiu.quickmaths.platform.logWarning
import com.jaidensiu.quickmaths.platform.monotonicTimeMillis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val recognizer: InkRecognizer,
    private val bestTimeRepository: BestTimes,
    private val soundManager: GameAudio,
) : ViewModel() {
    private val _state = MutableStateFlow(value = GameState(question = MathQuestion.random()))
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val startTimeMs = monotonicTimeMillis()
    private var totalPausedMs = 0L
    private var pauseStartedAtMs = 0L
    private var writingAreaWidth: Float? = null
    private var writingAreaHeight: Float? = null
    private var recognitionJob: Job? = null
    private var pencilIdleJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                recognizer.prepare()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                logWarning(
                    TAG,
                    "Recognizer preparation failed; recognition may be unavailable",
                    error,
                )
            }
        }
    }

    fun onCanvasSizeChanged(width: Int, height: Int) {
        writingAreaWidth = width.toFloat()
        writingAreaHeight = height.toFloat()
    }

    fun onStrokeStarted() {
        recognitionJob?.cancel()
        soundManager.startPencil()
        scheduleIdleMute()
    }

    fun onStrokeMoved(speedPxPerMs: Float) {
        if (speedPxPerMs < PENCIL_MIN_SPEED_PX_PER_MS) {
            return
        }
        soundManager.updatePencilSpeed(speedPxPerMs = speedPxPerMs)
        scheduleIdleMute()
    }

    private fun scheduleIdleMute() {
        pencilIdleJob?.cancel()
        pencilIdleJob = viewModelScope.launch {
            delay(timeMillis = PENCIL_IDLE_TIMEOUT_MS)
            soundManager.mutePencil()
        }
    }

    fun onStrokeFinished(stroke: HandwritingStroke): List<HandwritingStroke> {
        stopPencil()
        val current = _state.value
        if (current.isPaused || current.isFinished) {
            return current.strokes
        }
        val strokes = current.strokes + stroke
        _state.update { it.copy(strokes = strokes) }
        recognize(strokes = strokes)
        return _state.value.strokes
    }

    /** Re-reads every stroke written so far, superseding any read still in flight. */
    private fun recognize(strokes: List<HandwritingStroke>) {
        recognitionJob?.cancel()
        recognitionJob = viewModelScope.launch {
            val text = try {
                recognizer.recognize(
                    strokes = strokes.map { it.points },
                    writingAreaWidth = writingAreaWidth,
                    writingAreaHeight = writingAreaHeight,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                logWarning(
                    TAG,
                    "Handwriting recognition failed for ${strokes.size} stroke(s)",
                    error,
                )
                _state.update { it.copy(recognizedText = "?") }
                return@launch
            }
            _state.update { it.copy(recognizedText = text.ifBlank { "?" }) }
            checkAnswer(text = text)
        }
    }

    fun onStrokeCancelled() {
        stopPencil()
    }

    fun onPause() {
        if (_state.value.isPaused || _state.value.isFinished) {
            return
        }
        pauseStartedAtMs = monotonicTimeMillis()
        recognitionJob?.cancel()
        stopPencil()
        _state.update { it.copy(isPaused = true) }
    }

    fun onResume() {
        val current = _state.value
        if (!current.isPaused) {
            return
        }
        totalPausedMs += monotonicTimeMillis() - pauseStartedAtMs
        _state.update { it.copy(isPaused = false) }
        // onPause cancelled any read in flight; re-read what's on the canvas.
        if (current.strokes.isNotEmpty()) {
            recognize(strokes = current.strokes)
        }
    }

    fun onClear() {
        recognitionJob?.cancel()
        _state.update { it.copy(strokes = emptyList(), recognizedText = "") }
    }

    private fun checkAnswer(text: String) {
        val question = _state.value.question ?: return
        if (text.trim() != question.answer.toString()) {
            return
        }
        _state.update { current ->
            if (current.questionNumber >= current.totalQuestions) {
                current.copy(
                    question = null,
                    isFinished = true,
                    elapsedTimeMs = monotonicTimeMillis() - startTimeMs - totalPausedMs,
                    recognizedText = "",
                    strokes = emptyList(),
                )
            } else {
                current.copy(
                    question = MathQuestion.random(),
                    questionNumber = current.questionNumber + 1,
                    recognizedText = "",
                    strokes = emptyList(),
                )
            }
        }
        val finished = _state.value
        if (finished.isFinished) {
            bestTimeRepository.recordTime(timeMs = finished.elapsedTimeMs)
        } else {
            soundManager.playCorrect()
        }
    }

    private fun stopPencil() {
        pencilIdleJob?.cancel()
        soundManager.stopPencil()
    }

    override fun onCleared() {
        stopPencil()
    }

    private companion object {
        const val TAG = "GameViewModel"
        const val PENCIL_MIN_SPEED_PX_PER_MS = 0.01f
        const val PENCIL_IDLE_TIMEOUT_MS = 50L
    }
}

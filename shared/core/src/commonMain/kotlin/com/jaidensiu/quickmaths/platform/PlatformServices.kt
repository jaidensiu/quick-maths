package com.jaidensiu.quickmaths.platform

import com.jaidensiu.quickmaths.domain.HandwritingPoint
import com.jaidensiu.quickmaths.domain.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface InkRecognizer {
    suspend fun isModelDownloaded(): Boolean
    suspend fun prepare()
    suspend fun recognize(
        strokes: List<List<HandwritingPoint>>,
        writingAreaWidth: Float?,
        writingAreaHeight: Float?,
    ): String
}

interface Connectivity {
    val isOnline: Flow<Boolean>
    fun isCurrentlyOnline(): Boolean
}

interface BestTimes {
    val bestTimeMs: Flow<Long?>
    fun recordTime(timeMs: Long)
}

interface ThemeSettings {
    val theme: StateFlow<ThemePreference>
    suspend fun setTheme(theme: ThemePreference)
}

interface GameAudio {
    fun onAppForegrounded()
    fun onAppBackgrounded()
    fun startMusic()
    fun pauseMusic()
    fun playTick()
    fun playCorrect()
    fun startPencil()
    fun updatePencilSpeed(speedPxPerMs: Float)
    fun mutePencil()
    fun stopPencil()
}

expect fun monotonicTimeMillis(): Long

expect fun logWarning(tag: String, message: String, error: Throwable)

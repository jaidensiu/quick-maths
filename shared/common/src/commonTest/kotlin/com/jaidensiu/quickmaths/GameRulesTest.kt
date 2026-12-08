package com.jaidensiu.quickmaths

import com.jaidensiu.quickmaths.platform.selectRecognizedNumber
import com.jaidensiu.quickmaths.ui.shared.formatElapsedTime
import kotlin.test.Test
import kotlin.test.assertEquals

class GameRulesTest {
    @Test
    fun selectsNumericInkCandidateBeforeFallingBackToTheTopCandidate() {
        assertEquals("10", selectRecognizedNumber(listOf("answer 4", " l O ")))
        assertEquals("42", selectRecognizedNumber(listOf("answer 42", "unknown")))
        assertEquals("", selectRecognizedNumber(emptyList()))
    }

    @Test
    fun elapsedTimeRoundsAcrossMinuteBoundaries() {
        assertEquals("59.99s", 59_994L.formatElapsedTime())
        assertEquals("1:00.00", 59_995L.formatElapsedTime())
        assertEquals("2:00.00", 119_995L.formatElapsedTime())
    }
}

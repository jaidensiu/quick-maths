package com.jaidensiu.quickmaths.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameModeTest {
    @Test
    fun questionsUseOnlyTheOperationsForTheSelectedMode() {
        for (mode in GameMode.entries) {
            val random = Random(42)
            val questions = List(200) { MathQuestion.random(mode, random) }
            val expected = mode.operation?.let { setOf(it) } ?: Operation.entries.toSet()
            assertEquals(expected, questions.map { it.operation }.toSet())
            for (question in questions) {
                assertTrue(question.answer >= 0)
                if (question.operation == Operation.DIVISION) {
                    assertEquals(0, question.left % question.right)
                }
            }
        }
    }

    @Test
    fun eachModeHasItsOwnRecordAndMixedKeepsTheOriginalKey() {
        assertEquals("best_time_ms", GameMode.MIXED.bestTimeKey)
        assertEquals(GameMode.entries.size, GameMode.entries.distinctBy { it.bestTimeKey }.size)
    }
}

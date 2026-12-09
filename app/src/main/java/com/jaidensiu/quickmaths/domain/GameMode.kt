package com.jaidensiu.quickmaths.domain

import androidx.annotation.Keep

@Keep
enum class GameMode(val label: String, val operation: Operation?, val bestTimeKey: String) {
    MIXED("Mixed", null, "best_time_ms"),
    ADDITION("Addition", Operation.ADDITION, "best_addition_ms"),
    SUBTRACTION("Subtraction", Operation.SUBTRACTION, "best_subtraction_ms"),
    MULTIPLICATION("Multiplication", Operation.MULTIPLICATION, "best_multiplication_ms"),
    DIVISION("Division", Operation.DIVISION, "best_division_ms"),
}

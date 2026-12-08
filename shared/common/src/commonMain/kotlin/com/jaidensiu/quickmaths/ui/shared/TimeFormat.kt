package com.jaidensiu.quickmaths.ui.shared

/**
 * Formats a duration in milliseconds as `SS.cc s` under a minute and `M:SS.cc` above. Rounds to
 * centiseconds as an integer first so the carry into minutes is exact (no `60.00s` or `1:60.00`).
 */
fun Long.formatElapsedTime(): String {
    val millis = coerceAtLeast(0L)
    val totalCentis = millis / 10L + (millis % 10L + 5L) / 10L
    val minutes = totalCentis / 6_000L
    val seconds = totalCentis % 6_000L / 100L
    val centis = (totalCentis % 100L).toString().padStart(2, '0')
    return if (minutes > 0) {
        "$minutes:${seconds.toString().padStart(2, '0')}.$centis"
    } else {
        "$seconds.${centis}s"
    }
}

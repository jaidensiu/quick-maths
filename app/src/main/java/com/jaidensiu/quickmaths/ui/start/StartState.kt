package com.jaidensiu.quickmaths.ui.start

import com.jaidensiu.quickmaths.domain.GameMode
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

sealed interface StartEvent : CircuitUiEvent {
    data class SelectMode(val mode: GameMode) : StartEvent
    data object Play : StartEvent
    data object Settings : StartEvent
    data object Retry : StartEvent
}

enum class ModelStatus {
    LOADING,
    OFFLINE,
    READY,
    ERROR,
}

data class StartState(
    val modelStatus: ModelStatus = ModelStatus.LOADING,
    val mode: GameMode = GameMode.MIXED,
    val bestTimeMs: Long? = null,
    val eventSink: (StartEvent) -> Unit,
) : CircuitUiState {
    val canStart: Boolean get() = modelStatus == ModelStatus.READY
}

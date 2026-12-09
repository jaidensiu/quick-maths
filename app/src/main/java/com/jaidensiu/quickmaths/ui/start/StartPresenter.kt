package com.jaidensiu.quickmaths.ui.start

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.jaidensiu.quickmaths.domain.GameMode
import com.slack.circuit.runtime.presenter.Presenter

internal class StartPresenter(
    private val viewModel: StartViewModel,
    private val onPlay: (GameMode) -> Unit,
    private val onSettings: () -> Unit,
) : Presenter<StartState> {
    @Composable
    override fun present(): StartState {
        var mode by rememberSaveable { mutableStateOf(GameMode.MIXED) }
        val status by viewModel.modelStatus.collectAsStateWithLifecycle()
        val bestTimes by viewModel.bestTimes.collectAsStateWithLifecycle(initialValue = emptyMap())
        val play = dropUnlessResumed { if (status == ModelStatus.READY) onPlay(mode) }

        return StartState(status, mode, bestTimes[mode]) { event ->
            when (event) {
                is StartEvent.SelectMode -> mode = event.mode
                StartEvent.Play -> play()
                StartEvent.Settings -> onSettings()
                StartEvent.Retry -> viewModel.onRetry()
            }
        }
    }
}

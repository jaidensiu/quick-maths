package com.jaidensiu.quickmaths.ui.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaidensiu.quickmaths.platform.BestTimes
import com.jaidensiu.quickmaths.platform.Connectivity
import com.jaidensiu.quickmaths.platform.InkRecognizer
import com.jaidensiu.quickmaths.platform.logWarning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StartViewModel(
    private val recognizer: InkRecognizer,
    private val bestTimeRepository: BestTimes,
    private val networkMonitor: Connectivity,
) : ViewModel() {
    private val _state = MutableStateFlow(value = StartState())
    val state: StateFlow<StartState> = _state.asStateFlow()
    private var prepareJob: Job? = null

    init {
        prepareModel()
        viewModelScope.launch {
            bestTimeRepository.bestTimeMs.collect { bestTimeMs ->
                _state.update { it.copy(bestTimeMs = bestTimeMs) }
            }
        }
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                when {
                    online && _state.value.modelStatus == ModelStatus.OFFLINE -> prepareModel()

                    // ML Kit's download task doesn't fail when the network drops;
                    // it silently waits, so surface the offline state ourselves.
                    !online && _state.value.modelStatus == ModelStatus.LOADING &&
                        !recognizer.isModelDownloaded() ->
                        _state.update { it.copy(modelStatus = ModelStatus.OFFLINE) }
                }
            }
        }
    }

    fun onRetry() {
        if (_state.value.modelStatus == ModelStatus.ERROR) {
            prepareModel()
        }
    }

    private fun prepareModel() {
        // Supersede an older attempt so it can't overwrite this one's status when it times out.
        prepareJob?.cancel()
        prepareJob = viewModelScope.launch {
            _state.update { it.copy(modelStatus = ModelStatus.LOADING) }
            val status = try {
                if (!recognizer.isModelDownloaded() && !networkMonitor.isCurrentlyOnline()) {
                    ModelStatus.OFFLINE
                } else {
                    recognizer.prepare()
                    ModelStatus.READY
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val online = networkMonitor.isCurrentlyOnline()
                logWarning(TAG, "Handwriting model preparation failed (online=$online)", error)
                if (online) ModelStatus.ERROR else ModelStatus.OFFLINE
            }
            _state.update { it.copy(modelStatus = status) }
        }
    }

    private companion object {
        const val TAG = "StartViewModel"
    }
}

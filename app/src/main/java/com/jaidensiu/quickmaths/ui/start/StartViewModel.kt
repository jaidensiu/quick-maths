package com.jaidensiu.quickmaths.ui.start

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaidensiu.quickmaths.data.device.NetworkMonitor
import com.jaidensiu.quickmaths.data.handwriting.NumberRecognizer
import com.jaidensiu.quickmaths.data.prefs.BestTimeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class StartViewModel @Inject constructor(
    private val recognizer: NumberRecognizer,
    bestTimeRepository: BestTimeRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val _modelStatus = MutableStateFlow(ModelStatus.LOADING)
    val modelStatus: StateFlow<ModelStatus> = _modelStatus.asStateFlow()
    val bestTimes = bestTimeRepository.bestTimes
    private var prepareJob: Job? = null

    init {
        prepareModel()
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                when {
                    online && _modelStatus.value == ModelStatus.OFFLINE -> prepareModel()

                    // ML Kit's download task doesn't fail when the network drops;
                    // it silently waits, so surface the offline state ourselves.
                    !online &&
                        _modelStatus.value == ModelStatus.LOADING &&
                        !recognizer.isModelDownloaded() ->
                        _modelStatus.value = ModelStatus.OFFLINE
                }
            }
        }
    }

    fun onRetry() {
        if (_modelStatus.value == ModelStatus.ERROR) {
            prepareModel()
        }
    }

    private fun prepareModel() {
        // Supersede an older attempt so it can't overwrite this one's status when it times out.
        prepareJob?.cancel()
        prepareJob = viewModelScope.launch {
            if (!recognizer.isModelDownloaded() && !networkMonitor.isCurrentlyOnline()) {
                _modelStatus.value = ModelStatus.OFFLINE
                return@launch
            }
            _modelStatus.value = ModelStatus.LOADING
            val status = try {
                recognizer.prepare()
                ModelStatus.READY
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val online = networkMonitor.isCurrentlyOnline()
                Log.w(TAG, "Handwriting model preparation failed (online=$online)", error)
                if (online) ModelStatus.ERROR else ModelStatus.OFFLINE
            }
            _modelStatus.value = status
        }
    }

    private companion object {
        const val TAG = "StartViewModel"
    }
}

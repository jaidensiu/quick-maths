package com.jaidensiu.quickmaths.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaidensiu.quickmaths.platform.BestTimes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ResultsViewModel(bestTimeRepository: BestTimes) : ViewModel() {
    val bestTimeMs: StateFlow<Long?> = bestTimeRepository.bestTimeMs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = null,
        )
}

package com.jaidensiu.quickmaths.ui.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jaidensiu.quickmaths.data.prefs.BestTimeRepository
import com.jaidensiu.quickmaths.navigation.AppRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ResultsViewModel @Inject constructor(
    bestTimeRepository: BestTimeRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val mode = savedStateHandle.toRoute<AppRoute.Results>().mode
    val bestTimeMs: StateFlow<Long?> = bestTimeRepository.bestTimes.map { it[mode] }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = null,
        )
}

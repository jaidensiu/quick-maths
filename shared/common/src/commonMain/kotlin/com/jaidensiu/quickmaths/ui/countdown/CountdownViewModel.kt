package com.jaidensiu.quickmaths.ui.countdown

import androidx.lifecycle.ViewModel
import com.jaidensiu.quickmaths.platform.GameAudio

class CountdownViewModel(private val soundManager: GameAudio) : ViewModel() {
    fun onCountShown() {
        soundManager.playTick()
    }
}

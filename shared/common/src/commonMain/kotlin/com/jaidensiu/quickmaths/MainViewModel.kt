package com.jaidensiu.quickmaths

import androidx.lifecycle.ViewModel
import com.jaidensiu.quickmaths.domain.ThemePreference
import com.jaidensiu.quickmaths.platform.GameAudio
import com.jaidensiu.quickmaths.platform.ThemeSettings
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(themeRepository: ThemeSettings, private val soundManager: GameAudio) :
    ViewModel() {
    val theme: StateFlow<ThemePreference> = themeRepository.theme

    private var isAppForegrounded = false
    private var isMusicAllowed = true

    fun onAppForegrounded() {
        isAppForegrounded = true
        soundManager.onAppForegrounded()
        updateMusic()
    }

    fun onAppBackgrounded() {
        isAppForegrounded = false
        updateMusic()
        soundManager.stopPencil()
        soundManager.onAppBackgrounded()
    }

    fun onMusicAllowedChanged(allowed: Boolean) {
        isMusicAllowed = allowed
        updateMusic()
    }

    private fun updateMusic() {
        if (isAppForegrounded && isMusicAllowed) {
            soundManager.startMusic()
        } else {
            soundManager.pauseMusic()
        }
    }
}

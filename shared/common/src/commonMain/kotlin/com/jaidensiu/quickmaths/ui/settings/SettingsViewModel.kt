package com.jaidensiu.quickmaths.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaidensiu.quickmaths.domain.ThemePreference
import com.jaidensiu.quickmaths.platform.ThemeSettings
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val themeRepository: ThemeSettings) : ViewModel() {
    val theme = themeRepository.theme

    fun onThemeSelected(theme: ThemePreference) {
        viewModelScope.launch {
            themeRepository.setTheme(theme = theme)
        }
    }
}

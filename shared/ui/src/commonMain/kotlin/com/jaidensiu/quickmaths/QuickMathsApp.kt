package com.jaidensiu.quickmaths

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jaidensiu.quickmaths.navigation.QuickMathsNavHost
import com.jaidensiu.quickmaths.platform.BestTimes
import com.jaidensiu.quickmaths.platform.Connectivity
import com.jaidensiu.quickmaths.platform.GameAudio
import com.jaidensiu.quickmaths.platform.InkRecognizer
import com.jaidensiu.quickmaths.platform.ThemeSettings
import com.jaidensiu.quickmaths.ui.theme.QuickMathsTheme

@Composable
fun QuickMathsApp(
    recognizer: InkRecognizer,
    bestTimes: BestTimes,
    themeSettings: ThemeSettings,
    connectivity: Connectivity,
    audio: GameAudio,
) {
    val appModel = viewModel { MainViewModel(themeSettings, audio) }
    val theme by appModel.theme.collectAsStateWithLifecycle()
    LifecycleStartEffect(appModel) {
        appModel.onAppForegrounded()
        onStopOrDispose { appModel.onAppBackgrounded() }
    }

    QuickMathsTheme(themePreference = theme) {
        QuickMathsNavHost(
            recognizer = recognizer,
            bestTimes = bestTimes,
            themeSettings = themeSettings,
            connectivity = connectivity,
            audio = audio,
            onMusicAllowedChanged = appModel::onMusicAllowedChanged,
        )
    }
}

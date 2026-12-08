package com.jaidensiu.quickmaths

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jaidensiu.quickmaths.data.audio.SoundManager
import com.jaidensiu.quickmaths.data.device.NetworkMonitor
import com.jaidensiu.quickmaths.data.handwriting.NumberRecognizer
import com.jaidensiu.quickmaths.data.prefs.BestTimeRepository
import com.jaidensiu.quickmaths.data.prefs.ThemeRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var recognizer: NumberRecognizer

    @Inject
    lateinit var bestTimes: BestTimeRepository

    @Inject
    lateinit var themeSettings: ThemeRepository

    @Inject
    lateinit var connectivity: NetworkMonitor

    @Inject
    lateinit var audio: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickMathsApp(recognizer, bestTimes, themeSettings, connectivity, audio)
        }
    }
}

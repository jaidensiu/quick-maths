@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.jaidensiu.quickmaths

import androidx.compose.ui.window.ComposeUIViewController
import com.jaidensiu.quickmaths.platform.GameAudio
import com.jaidensiu.quickmaths.platform.IosInkEngine
import com.jaidensiu.quickmaths.platform.IosNetworkStatus
import com.jaidensiu.quickmaths.platform.IosPlatformServices
import platform.UIKit.UIViewController

fun mainViewController(
    inkEngine: IosInkEngine,
    audio: GameAudio,
    networkStatus: IosNetworkStatus,
): UIViewController {
    val services = IosPlatformServices(inkEngine, networkStatus)
    return ComposeUIViewController {
        QuickMathsApp(
            services.recognizer,
            services.bestTimes,
            services.themeSettings,
            services.connectivity,
            audio,
        )
    }
}

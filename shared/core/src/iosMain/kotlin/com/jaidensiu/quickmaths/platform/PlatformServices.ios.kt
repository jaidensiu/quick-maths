@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.jaidensiu.quickmaths.platform

import com.jaidensiu.quickmaths.domain.ThemePreference
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSLog
import platform.Foundation.NSNumber
import platform.Foundation.NSUserDefaults

private val clockOrigin = TimeSource.Monotonic.markNow()

actual fun monotonicTimeMillis(): Long = clockOrigin.elapsedNow().inWholeMilliseconds

actual fun logWarning(tag: String, message: String, error: Throwable) {
    NSLog("%@: %@ (%@)", tag, message, error.message ?: error.toString())
}

/** Swift's NWPathMonitor reports changes on the main queue. */
class IosNetworkStatus {
    internal val online = MutableStateFlow(true)

    fun setOnline(online: Boolean) {
        this.online.value = online
    }
}

internal class IosConnectivity(private val networkStatus: IosNetworkStatus) : Connectivity {
    override val isOnline = networkStatus.online.asStateFlow()

    override fun isCurrentlyOnline(): Boolean = isOnline.value
}

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
class IosPlatformServices(inkEngine: IosInkEngine, networkStatus: IosNetworkStatus) {
    private val preferences = IosPreferences()
    val recognizer: InkRecognizer = IosInkRecognizer(inkEngine)
    val connectivity: Connectivity = IosConnectivity(networkStatus)
    val bestTimes: BestTimes = preferences
    val themeSettings: ThemeSettings = preferences
}

/** Uses the same preference keys as the original iOS app. Accessed on the main thread. */
internal class IosPreferences(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : BestTimes,
    ThemeSettings {
    private val savedBestTime = MutableStateFlow(
        (defaults.objectForKey(BEST_TIME_KEY) as? NSNumber)?.longLongValue,
    )
    private val savedTheme = MutableStateFlow(
        defaults.stringForKey(THEME_KEY)?.let { stored ->
            ThemePreference.entries.firstOrNull { it.name.equals(stored, ignoreCase = true) }
        } ?: ThemePreference.SYSTEM,
    )

    override val bestTimeMs = savedBestTime.asStateFlow()
    override val theme = savedTheme.asStateFlow()

    override fun recordTime(timeMs: Long) {
        val current = savedBestTime.value
        if (current == null || timeMs < current) {
            defaults.setObject(NSNumber(longLong = timeMs), forKey = BEST_TIME_KEY)
            savedBestTime.value = timeMs
        }
    }

    override suspend fun setTheme(theme: ThemePreference) {
        defaults.setObject(theme.name.lowercase(), forKey = THEME_KEY)
        savedTheme.value = theme
    }

    private companion object {
        const val BEST_TIME_KEY = "best_time_ms"
        const val THEME_KEY = "theme_preference"
    }
}

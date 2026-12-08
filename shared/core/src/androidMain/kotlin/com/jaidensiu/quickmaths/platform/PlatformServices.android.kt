package com.jaidensiu.quickmaths.platform

import android.os.SystemClock
import android.util.Log

actual fun monotonicTimeMillis(): Long = SystemClock.elapsedRealtime()

actual fun logWarning(tag: String, message: String, error: Throwable) {
    Log.w(tag, message, error)
}

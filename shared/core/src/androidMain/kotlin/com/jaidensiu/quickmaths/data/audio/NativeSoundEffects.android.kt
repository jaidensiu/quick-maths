package com.jaidensiu.quickmaths.data.audio

import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean

internal actual fun initializeNativeSoundEffects(): Int = AndroidSfxBindings.initialize()

internal actual fun sendNativeSoundCommand(command: Int, value: Float): Int =
    AndroidSfxBindings.send(command, value)

private object AndroidSfxBindings {
    private val available = AtomicBoolean(
        try {
            System.loadLibrary("quickmaths_audio")
            true
        } catch (error: UnsatisfiedLinkError) {
            Log.w("SoundEffects", "Native audio library unavailable; sound effects disabled", error)
            false
        },
    )

    fun initialize(): Int = callIfAvailable { nativeInitialize() }

    fun send(command: Int, value: Float): Int = callIfAvailable { nativeSend(command, value) }

    private inline fun callIfAvailable(call: () -> Int): Int {
        if (!available.get()) return 0
        return try {
            call()
        } catch (error: UnsatisfiedLinkError) {
            if (available.getAndSet(false)) {
                Log.w(
                    "SoundEffects",
                    "Native audio binding unavailable; sound effects disabled",
                    error,
                )
            }
            0
        }
    }

    private external fun nativeInitialize(): Int
    private external fun nativeSend(command: Int, value: Float): Int
}

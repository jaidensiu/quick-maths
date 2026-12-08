@file:OptIn(ExperimentalForeignApi::class)

package com.jaidensiu.quickmaths.data.audio

import com.jaidensiu.quickmaths.audio.cinterop.qm_audio_initialize
import com.jaidensiu.quickmaths.audio.cinterop.qm_audio_send
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun initializeNativeSoundEffects(): Int = qm_audio_initialize()

internal actual fun sendNativeSoundCommand(command: Int, value: Float): Int =
    qm_audio_send(command, value)

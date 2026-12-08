package com.jaidensiu.quickmaths.data.audio

import com.jaidensiu.quickmaths.platform.logWarning
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Process-wide sound effects. The music player and app lifecycle are supplied by each host. */
class NativeSoundEffects {
    private val engine = SoundEffectsEngine

    fun setActive(active: Boolean) =
        engine.send(if (active) SoundCommand.Activate else SoundCommand.Deactivate)

    fun playTick() = engine.send(SoundCommand.Tick)
    fun playCorrect() = engine.send(SoundCommand.Correct)
    fun startPencil() = engine.send(SoundCommand.PencilStart)
    fun updatePencilSpeed(speedPxPerMs: Float) = engine.send(SoundCommand.PencilSpeed, speedPxPerMs)
    fun mutePencil() = engine.send(SoundCommand.PencilMute)
    fun stopPencil() = engine.send(SoundCommand.PencilStop)
}

// These IDs match QmAudioCommand in core/include/quickmaths_audio.h.
private enum class SoundCommand(val id: Int) {
    Activate(0),
    Deactivate(1),
    Tick(2),
    Correct(3),
    PencilStart(4),
    PencilSpeed(5),
    PencilMute(6),
    PencilStop(7),
}

private object SoundEffectsEngine {
    private val lastFailure = MutableStateFlow<Pair<String, Int>?>(null)

    init {
        CoroutineScope(Dispatchers.Default).launch {
            val status = initializeNativeSoundEffects()
            if (status != 0) reportFailure("initialize", status)
        }
    }

    fun send(command: SoundCommand, value: Float = 0f) {
        val status = sendNativeSoundCommand(command.id, value)
        if (status != 0) reportFailure(command.name, status)
    }

    private fun reportFailure(operation: String, status: Int) {
        val failure = operation to status
        val previous = lastFailure.value
        if (previous != failure && lastFailure.compareAndSet(previous, failure)) {
            logWarning(
                "SoundEffects",
                "Audio operation failed: $operation",
                IllegalStateException("miniaudio status $status"),
            )
        }
    }
}

internal expect fun initializeNativeSoundEffects(): Int

internal expect fun sendNativeSoundCommand(command: Int, value: Float): Int

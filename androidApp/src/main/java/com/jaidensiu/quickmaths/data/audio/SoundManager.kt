package com.jaidensiu.quickmaths.data.audio

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.jaidensiu.quickmaths.R
import com.jaidensiu.quickmaths.platform.GameAudio
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Singleton
class SoundManager @Inject constructor(@param:ApplicationContext private val context: Context) :
    GameAudio {
    private val soundEffects = NativeSoundEffects()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var musicPlayer: ExoPlayer? = null
    private var pendingBackgroundStop: Job? = null

    override fun playCorrect() = soundEffects.playCorrect()
    override fun playTick() = soundEffects.playTick()
    override fun startPencil() = soundEffects.startPencil()
    override fun updatePencilSpeed(speedPxPerMs: Float) =
        soundEffects.updatePencilSpeed(speedPxPerMs)
    override fun mutePencil() = soundEffects.mutePencil()
    override fun stopPencil() = soundEffects.stopPencil()

    override fun onAppForegrounded() {
        pendingBackgroundStop?.cancel()
        pendingBackgroundStop = null
        soundEffects.setActive(true)
    }

    override fun onAppBackgrounded() {
        pendingBackgroundStop?.cancel()
        pendingBackgroundStop = scope.launch {
            delay(duration = STREAM_RELEASE_DELAY_MS.milliseconds)
            soundEffects.setActive(false)
        }
    }

    override fun startMusic() {
        val player = musicPlayer ?: createMusicPlayer().also { musicPlayer = it }
        player.play()
    }

    override fun pauseMusic() {
        musicPlayer?.pause()
    }

    private fun createMusicPlayer(): ExoPlayer = ExoPlayer.Builder(context).build().apply {
        setAudioAttributes(
            Media3AudioAttributes.Builder()
                .setUsage(C.USAGE_GAME)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build(),
            true,
        )
        addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Log.w(TAG, "Music playback error", error)
            }
        })
        setMediaItem(
            MediaItem.fromUri(
                "android.resource://${context.packageName}/${R.raw.music_game}".toUri(),
            ),
        )
        repeatMode = Player.REPEAT_MODE_ONE
        volume = MUSIC_VOLUME
        prepare()
    }

    private companion object {
        const val TAG = "SoundManager"

        const val MUSIC_VOLUME = 0.35f
        const val STREAM_RELEASE_DELAY_MS = 300L
    }
}

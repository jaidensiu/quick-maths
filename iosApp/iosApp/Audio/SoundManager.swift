import Foundation
import QuickMathsKit

final class SoundManager: NSObject, GameAudio {
    private let music = MusicPlayer()
    private let soundEffects = NativeSoundEffects()
    private var isForeground = false
    private var isGameAudioAllowed = false

    func onAppForegrounded() {
        isForeground = true
        music.setForeground(true)
        updateSoundEffects()
    }

    func onAppBackgrounded() {
        isForeground = false
        music.setForeground(false)
        updateSoundEffects()
    }

    func startMusic() {
        isGameAudioAllowed = false
        updateSoundEffects()
        music.setAllowed(true)
    }

    func pauseMusic() {
        music.setAllowed(false)
        isGameAudioAllowed = true
        updateSoundEffects()
    }

    func playTick() { soundEffects.playTick() }
    func playCorrect() { soundEffects.playCorrect() }
    func startPencil() { soundEffects.startPencil() }
    func updatePencilSpeed(speedPxPerMs: Float) { soundEffects.updatePencilSpeed(speedPxPerMs: speedPxPerMs) }
    func mutePencil() { soundEffects.mutePencil() }
    func stopPencil() { soundEffects.stopPencil() }

    private func updateSoundEffects() {
        soundEffects.setActive(active: isForeground && isGameAudioAllowed)
    }
}

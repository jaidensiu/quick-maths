import CoreGraphics
import Foundation
import QuickMathsKit

final class SoundManager: NSObject, GameAudio {
    private let music = MusicPlayer()
    private let tick = SoundEffect(resource: "Tick")
    private let correct = SoundEffect(resource: "Correct")
    private let pencil = PencilSound()

    func onAppForegrounded() {
        music.setForeground(true)
        pencil.setForeground(true)
    }

    func onAppBackgrounded() {
        music.setForeground(false)
        pencil.setForeground(false)
    }

    func startMusic() {
        pencil.setEnabled(false)
        music.setAllowed(true)
    }

    func pauseMusic() {
        music.setAllowed(false)
        pencil.setEnabled(true)
    }

    func playTick() { tick.play() }
    func playCorrect() { correct.play() }
    func startPencil() { pencil.start() }
    func updatePencilSpeed(speedPxPerMs: Float) { pencil.updateSpeed(pxPerMs: CGFloat(speedPxPerMs)) }
    func mutePencil() { pencil.mute() }
    func stopPencil() { pencil.stop() }
}

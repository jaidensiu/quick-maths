import Network
import QuickMathsKit
import SwiftUI
import UIKit

@MainActor
struct ContentView: UIViewControllerRepresentable {
    let services: IosServices

    func makeUIViewController(context: Context) -> UIViewController {
        services.makeViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

@MainActor
final class IosServices {
    private let recognizer = InkEngine(recognizer: NumberRecognizer())
    private let audio = SoundManager()
    private let networkStatus = IosNetworkStatus()
    private let monitor = NWPathMonitor()

    init() {
        monitor.pathUpdateHandler = { [weak networkStatus] path in
            networkStatus?.setOnline(online: path.status == .satisfied)
        }
        monitor.start(queue: .main)
    }

    func makeViewController() -> UIViewController {
        MainViewControllerKt.mainViewController(
            inkEngine: recognizer,
            audio: audio,
            networkStatus: networkStatus
        )
    }

    deinit {
        monitor.cancel()
    }
}

private final class InkEngine: NSObject, IosInkEngine {
    private let recognizer: NumberRecognizer

    init(recognizer: NumberRecognizer) {
        self.recognizer = recognizer
    }

    func isModelDownloaded() -> Bool {
        MainActor.assumeIsolated { recognizer.isModelDownloaded }
    }

    func prepare(completion: IosInkPreparation) {
        Task { @MainActor in
            do {
                try await recognizer.prepare()
                completion.succeed()
            } catch {
                completion.fail(message: error.localizedDescription)
            }
        }
    }

    func recognize(ink: IosInk, completion: IosInkRecognition) {
        Task { @MainActor in
            do {
                completion.succeed(candidates: try await recognizer.recognize(ink))
            } catch {
                completion.fail(message: error.localizedDescription)
            }
        }
    }
}

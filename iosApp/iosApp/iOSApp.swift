import SwiftUI

@main
@MainActor
struct iOSApp: App {
    private let services = IosServices()

    var body: some Scene {
        WindowGroup {
            ContentView(services: services)
                .ignoresSafeArea()
        }
    }
}

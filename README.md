# Quick Maths

Release on the Google Play Store is coming soon... But feel free to join my closed testing group [here](https://groups.google.com/g/quick-maths-closed-testers) and test it out!

## Architecture

```mermaid
flowchart TD
    accTitle: Quick Maths architecture
    accDescr: Android and iOS host shared Compose screens. Native ink views send strokes to shared gameplay, which calls on-device handwriting recognition. The platforms play sound effects through one C++ miniaudio engine and use their own music players.

    android["Android app"] --> screens
    ios["iOS app"] --> screens

    subgraph ui [":shared:ui"]
        screens["Compose Multiplatform screens and navigation"]
        screens --> androidInk["Android ink view (Jetpack Ink)"]
        screens --> iosInk["iOS ink view (UIKit and Core Animation)"]
    end

    subgraph common [":shared:common"]
        gameplay["Game rules, timer, and ViewModels"]
    end

    subgraph kotlinCore [":shared:core"]
        services["Kotlin platform interfaces"]
        sfx["Shared sound effects API"]
    end

    screens --> gameplay
    androidInk -->|Strokes| gameplay
    iosInk -->|Strokes| gameplay
    gameplay --> services
    services -->|Handwriting| recognition["On-device ML Kit Digital Ink"]
    services -->|Audio| soundManagers["Android and iOS sound managers"]
    soundManagers -->|Music| music["Media3 ExoPlayer (Android) and AVFoundation (iOS)"]
    soundManagers -->|Sound effects| sfx
    sfx -->|Android JNI| audioCore["core/ (C++ and miniaudio)"]
    sfx -->|iOS C interop| audioCore
```

## Development

- `:androidApp` is the Android application module and supplies Media3 music playback.
- `:shared:ui` owns the Compose screens, navigation, and ink views. Android uses front-buffered Jetpack Ink.
  iOS draws UIKit touch samples with Core Animation shape layers.
- `:shared:common` owns gameplay, screen state, and ViewModels.
- `:shared:core` owns the platform interfaces, Android JNI and iOS C interop for sound effects, and the iOS recognition bridge.
- `core/` plays the shared pencil, tick, and correct-answer effects through miniaudio.
- `iosApp/` is the Xcode host for the shared UI and supplies ML Kit Digital Ink, AVFoundation music, and reachability.

CMake fetches the pinned miniaudio source the first time it configures each native build directory.

### Android

Run `./gradlew :androidApp:assembleDebug` or run the `androidApp` configuration in Android Studio.

### iOS

Use full Xcode, JDK 21 or newer, and CMake 3.22.1 or newer. Open the Xcode project.

```sh
open iosApp/iosApp.xcodeproj
```

Select the **iosApp** scheme and an iPhone, iPad, or Apple silicon simulator running iOS 17 or later. Set your
signing team in Xcode for a device build. Xcode builds and links the shared Kotlin framework, resolves the
[community SwiftPM package for ML Kit](https://github.com/d-date/google-mlkit-swiftpm/tree/9.0.4), and fetches
the package's checksum-pinned resource bundles on the first build.

The first game requires an internet connection to download the on-device handwriting model. After the model
downloads, check that you can start a game offline, answer by writing on the canvas, and see your best time
after completing a round.

## TODO

- Add analytics

## Resources
- Icons from [Flaticon by Freepik](https://www.flaticon.com/)

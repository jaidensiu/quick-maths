# Quick Maths

Release on the Google Play Store is coming soon... But feel free to join my closed testing group [here](https://groups.google.com/g/quick-maths-closed-testers) and test it out!

## Development

- `:androidApp` is the Android application module. It keeps the existing package, preferences, and Oboe audio.
- `:shared:ui` owns the Compose screens, navigation, and ink views. Android uses front-buffered Jetpack Ink.
  iOS draws UIKit touch samples with Core Animation shape layers.
- `:shared:common` owns gameplay, screen state, and ViewModels.
- `:shared:core` owns the platform interfaces, Android audio JNI wrapper, and iOS recognition bridge.
- `iosApp/` is the Xcode host for the shared UI and supplies ML Kit Digital Ink, AVFoundation audio, and reachability.

### Android

Run `./gradlew :androidApp:assembleDebug` or run the `androidApp` configuration in Android Studio.

### iOS

Use full Xcode and JDK 21 or newer. Open the Xcode project.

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

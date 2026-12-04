# screen-guard-checker
A device-aware native app to measure how much a screen protector’s black border obscures the active display.

## Current step

The Kotlin Android foundation includes a launch screen explaining the proposed test.
It does not draw a measurement outline or report coverage yet.

The target obstruction is a protector's uniformly thicker black frame covering strips
of active display, not an irregular notch in the protector.

## Development

- Android 12 / API 31 or newer device or emulator.
- JDK 17.
- Android SDK Platform 36 and Build Tools 35.0.0.
- Gradle 8.13 via the included wrapper; Android Gradle Plugin 8.13.2; Kotlin 2.2.21.

Open this repository in Android Studio and let it locate the SDK, or create an
ignored `local.properties` file containing `sdk.dir=/absolute/path/to/Android/sdk`.
Set `JAVA_HOME` to your JDK 17 installation when building from a terminal.

```sh
./gradlew :app:assembleDebug :app:lintDebug
./gradlew :app:installDebug
```

Launch **Screen Guard Checker** on the device. Confirm that the introduction is
readable in portrait and landscape, including with large system text, and that it
does not overlap system bars or the camera cutout. Installation requires a running
emulator or a connected device with USB debugging enabled.

## Planned review steps

1. Android foundation and launch screen (current).
2. Read device geometry and draw a full-screen outline, with explicit handling of missing geometry.
3. Adjust outline offsets and find the visibility threshold independently for each edge.
4. Validate physical scale and report approximate millimetres with appropriate precision.

The outline should be offset consistently into the usable display, rather than
scaled proportionally. Camera-hole outlines move away from the hole as the outer
display outline moves inward. Reported geometry and physical scale must be verified
on supported devices before claiming measurement accuracy.

Each step stops for review. Changes remain uncommitted and unpushed unless explicitly requested.

# Screen Guard Checker

A native Kotlin Android app that helps you check whether a screen protector's
black border covers the display.

Start the edge check and look for the white line along all four straight edges.
If a line is missing, the protector may be reducing the visible display area.
The app draws four white lines, each one rendering pixel thick, on the outermost
rows and columns of the display. Rounded corners and camera cutouts can interrupt
the lines. Focus on the straight edges when answering. Rendering pixels can differ
from physical panel pixels.

## Build and test

Use JDK 17, Android SDK Platform 36 and Build Tools 35.0.0. Run the app on an
Android 12 (API 31) or newer device or emulator. Set `ANDROID_HOME` or add
`sdk.dir=/absolute/path/to/sdk` to an ignored `local.properties` file. Android
Studio is optional.

```sh
./gradlew :app:assembleDebug :app:lintDebug
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

The tests cover the one-pixel perimeter and the check flow, including both
answers and retrying the check.

# Rhino Android Demo

A minimal Android application that executes JavaScript locally using
[Mozilla Rhino](https://github.com/mozilla/rhino) 1.9.3.

The app runs a small JavaScript program, calculates the sum and average of an
array, and displays the result in a `TextView`.

## Features

- Executes JavaScript inside an Android app
- Uses Rhino 1.9.3
- Runs Rhino in interpreted mode for Android compatibility
- Displays JavaScript results directly in the UI
- Uses a programmatic `TextView`, so no layout XML is required
- Supports Android 8.0 (API 26) and newer

## Requirements

- Android Studio
- JDK 17
- Android SDK 36
- Android device or emulator running API 26 or newer

## Project Configuration

| Setting | Value |
|---|---|
| Language | Kotlin |
| Minimum SDK | 26 |
| Target SDK | 36 |
| Compile SDK | 36 |
| Rhino version | 1.9.3 |
| Java compatibility | 17 |

## Getting Started

1. Clone or download the project.
2. Open the project folder in Android Studio.
3. Allow Gradle to sync and download the dependencies.
4. Connect an Android device or start an emulator.
5. Click **Run**.

You can also build from the command line:

```bash
./gradlew assembleDebug
```

The debug APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Dependencies

The project uses a Gradle version catalog. Add the Rhino dependency to
`gradle/libs.versions.toml`:

```toml
[versions]
rhino = "1.9.1"

[libraries]
rhino = { module = "org.mozilla:rhino", version.ref = "rhino" }
```

Then reference it in `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.rhino)
}
```

## Project Structure

```text
RhinoDemo/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    └── src/
        └── main/
            ├── AndroidManifest.xml
            └── java/
                └── com/
                    └── example/
                        └── rhinodemo/
                            └── MainActivity.kt
```

## How It Works

The app creates a Rhino context and initializes a standard JavaScript scope:

```kotlin
val context = RhinoContext.enter()
context.optimizationLevel = -1

val scope = context.initStandardObjects()
```

The script is then evaluated with `evaluateString()`:

```kotlin
val result = context.evaluateString(
    scope,
    source,
    "example.js",
    1,
    null
)
```

Finally, the result is converted to a string and displayed:

```kotlin
RhinoContext.toString(result)
```

The Rhino context is always released in a `finally` block:

```kotlin
finally {
    RhinoContext.exit()
}
```

## Why Interpreted Mode?

Android cannot generate or load the JVM bytecode that Rhino's optimizing mode
produces. For this reason, the app sets:

```kotlin
context.optimizationLevel = -1
```

This forces Rhino to run in interpreted mode, which is required for Android.

## Example JavaScript

The demo executes the following script:

```javascript
var values =;[1][2][3][4]
var total = 0;

for (var i = 0; i < values.length; i++) {
    total += values[i];
}

'Rhino ' + '1.9.1' + '\n' +
'Sum: ' + total + '\n' +
'Average: ' + (total / values.length);
```

Expected output:

```text
Rhino 1.9.1
Sum: 10
Average: 2.5
```

## Customizing the Script

Replace the `script` string in `MainActivity.kt` with your own JavaScript:

```kotlin
val script = """
    var message = 'Hello from JavaScript';
    message.toUpperCase();
""".trimIndent()
```

The final expression in the script is returned as the result.

## Running JavaScript in the Background

The example executes JavaScript on the main thread because the script is very
small. For longer-running scripts, use a background thread and return the result
to the UI thread:

```kotlin
Thread {
    val output = executeJavaScript(script)

    runOnUiThread {
        textView.text = output
    }
}.start()
```

## Troubleshooting

### Theme resource not found

If the build fails with:

```text
resource style/Theme.Material.Light.NoActionBar not found
```

use the platform-qualified theme name in `AndroidManifest.xml`:

```xml
android:theme="@android:style/Theme.Material.Light.NoActionBar"
```

The `@android:` prefix is required because this theme is provided by the
Android framework, not by the app's own resources.

### JavaScript execution error

If the script throws an exception, the app catches `RhinoException` and displays
the error details in the `TextView`.

### Unsupported JavaScript features

Rhino is not a browser environment. Browser APIs such as `document`, `window`,
`fetch`, and `localStorage` are not available. Only the JavaScript language and
the objects you explicitly expose to the Rhino scope can be used.

## Notes

- Rhino runs entirely on the device and does not require a WebView.
- The example does not expose Android APIs to JavaScript.
- To call Android code from JavaScript, add custom Java or Kotlin functions to
  the Rhino scope.
- Avoid running untrusted JavaScript with access to sensitive app data.

## License

Add your preferred project license here.

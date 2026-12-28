# SPEC.md — Rhino Android JavaScript Demo

## 1. Project Summary

Generate a minimal, complete Android application written in Kotlin that executes
JavaScript locally using Mozilla Rhino.

The application must run a small JavaScript program, calculate the sum and
average of an array, and display the result in a `TextView`.

The project must compile and run without requiring a WebView, a JavaScript
engine bundled with Android, or an internet connection.

## 2. Primary Goal

Create an Android application that demonstrates how to:

1. Add Rhino 1.9.1 as a Gradle dependency using a version catalog.
2. Enter a Rhino execution context.
3. Configure Rhino for Android compatibility.
4. Evaluate a JavaScript string.
5. Convert the JavaScript result to a Kotlin string.
6. Display the result in an Android `TextView`.
7. Properly release the Rhino context after execution.

## 3. Required Technology Stack

| Item | Required value |
|---|---|
| Language | Kotlin |
| Build system | Gradle with Kotlin DSL |
| Android Gradle Plugin | Compatible with compileSdk 36 |
| Compile SDK | 36 |
| Minimum SDK | 26 |
| Target SDK | 36 |
| Java compatibility | Java 17 |
| JavaScript engine | Mozilla Rhino |
| Rhino version | 1.9.1 |
| Dependency notation | `implementation(libs.rhino)` |
| UI framework | Android Views |
| Layout | Programmatic, no XML layout |
| Package name | `com.example.rhinodemo` |

## 4. Required Project Structure

Generate the following files:

```text
RhinoDemo/
├── README.md
├── SPEC.md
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

The Gradle wrapper files may be described as generated files, but the generated
project must be able to build with the supplied Gradle configuration.

## 5. Version Catalog Requirements

Create `gradle/libs.versions.toml`.

It must contain:

```toml
[versions]
rhino = "1.9.1"

[libraries]
rhino = { module = "org.mozilla:rhino", version.ref = "rhino" }
```

The app module must use:

```kotlin
implementation(libs.rhino)
```

Do not use a hard-coded dependency string such as:

```kotlin
implementation("org.mozilla:rhino:1.9.1")
```

## 6. App Module Build Configuration

Create `app/build.gradle.kts` using Kotlin DSL.

It must include:

- The Android application plugin.
- The Kotlin Android plugin.
- Namespace `com.example.rhinodemo`.
- `compileSdk = 36`.
- `minSdk = 26`.
- `targetSdk = 36`.
- Java source and target compatibility set to Java 17.
- Kotlin JVM target set to 17.
- `implementation(libs.rhino)`.

Required structure:

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.rhinodemo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.rhinodemo"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.rhino)
}
```

## 7. Root Build Configuration

Create a root `build.gradle.kts` that declares the Android application and
Kotlin Android plugins without applying them to the root project.

Use plugin declarations compatible with the Android Gradle Plugin version
selected for compileSdk 36.

Do not place app dependencies in the root build file.

## 8. Gradle Settings

Create `settings.gradle.kts` that:

- Declares the project name.
- Includes the `:app` module.
- Configures `google()` and `mavenCentral()` repositories using
  `dependencyResolutionManagement`.
- Uses `RepositoriesMode.FAIL_ON_PROJECT_REPOS`.

## 9. Android Manifest Requirements

Create `app/src/main/AndroidManifest.xml`.

It must:

- Declare the application.
- Set the label to `Rhino Demo`.
- Use the platform theme:

```xml
android:theme="@android:style/Theme.Material.Light.NoActionBar"
```

- Declare `MainActivity`.
- Set `android:exported="true"`.
- Include the MAIN action and LAUNCHER category intent filter.

Do not use:

```xml
android:theme="@style/Theme.Material.Light.NoActionBar"
```

The `@android:` prefix is required because the theme is provided by the Android
framework, not by the app.

## 10. MainActivity Requirements

Create:

```text
app/src/main/java/com/example/rhinodemo/MainActivity.kt
```

### 10.1 Class Declaration

`MainActivity` must extend `android.app.Activity`.

Do not require AndroidX or AppCompat for this minimal example.

### 10.2 Imports

Import:

```kotlin
import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import org.mozilla.javascript.Context as RhinoContext
import org.mozilla.javascript.RhinoException
```

The alias `RhinoContext` is required to avoid a naming conflict with
`android.content.Context`.

### 10.3 User Interface

Create a `TextView` programmatically.

Requirements:

- Text size of 18sp.
- Padding of 48 pixels on all sides.
- Set the `TextView` as the activity content view.
- Do not create or reference a layout XML file.

### 10.4 JavaScript Program

The app must execute this JavaScript logic:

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

The Kotlin source may place this script inside a Kotlin raw string with
`trimIndent()`.

Expected displayed output:

```text
Rhino 1.9.1
Sum: 10
Average: 2.5
```

### 10.5 JavaScript Execution Function

Implement a private function:

```kotlin
private fun executeJavaScript(source: String): String
```

It must perform the following steps:

1. Call `RhinoContext.enter()`.
2. Set `context.optimizationLevel = -1`.
3. Call `context.initStandardObjects()`.
4. Call `context.evaluateString(...)` with:
   - The initialized scope.
   - The JavaScript source.
   - The source name `"example.js"`.
   - Starting line number `1`.
   - A null security domain.
5. Convert the result using `RhinoContext.toString(result)`.
6. Catch `RhinoException` and return a readable error message.
7. Call `RhinoContext.exit()` in a `finally` block.

Reference implementation:

```kotlin
private fun executeJavaScript(source: String): String {
    val context = RhinoContext.enter()

    return try {
        context.optimizationLevel = -1

        val scope = context.initStandardObjects()

        val result = context.evaluateString(
            scope,
            source,
            "example.js",
            1,
            null
        )

        RhinoContext.toString(result)
    } catch (e: RhinoException) {
        "JavaScript error:\n${e.details()}"
    } finally {
        RhinoContext.exit()
    }
}
```

### 10.6 Error Handling

The app must not crash when the JavaScript contains a syntax or runtime error.

When a `RhinoException` occurs:

- Catch the exception.
- Display `JavaScript error:` followed by the exception details.
- Still release the Rhino context through the `finally` block.

## 11. Android Compatibility Requirement

Android cannot load JVM bytecode generated by Rhino's optimizing compiler.
Therefore, the implementation must explicitly use interpreted mode:

```kotlin
context.optimizationLevel = -1
```

This line is mandatory.

Do not remove it or replace it with a positive optimization level.

## 12. Threading Requirements

The example may run the small script on the main thread.

If the implementation adds background execution, it must:

- Execute Rhino on a background thread.
- Return the result to the main thread using `runOnUiThread`.
- Never update the `TextView` directly from a background thread.

## 13. README Requirements

Generate a `README.md` that includes:

- Project title and description.
- Features.
- Requirements.
- Project structure.
- Dependency configuration.
- Build and run instructions.
- Explanation of interpreted mode.
- Example JavaScript and expected output.
- Troubleshooting section.
- Notes about browser APIs not being available.

The README must state that Rhino is not a browser and that APIs such as
`document`, `window`, `fetch`, and `localStorage` are unavailable.

## 14. Functional Acceptance Criteria

The generated project is accepted only if all conditions below are true:

- [ ] The project uses Kotlin.
- [ ] The project uses Gradle Kotlin DSL.
- [ ] `compileSdk` is 36.
- [ ] `minSdk` is 26.
- [ ] `targetSdk` is 36.
- [ ] Java compatibility is 17.
- [ ] Rhino version is exactly 1.9.1.
- [ ] The app dependency is declared as `implementation(libs.rhino)`.
- [ ] `libs.rhino` resolves to `org.mozilla:rhino:1.9.1`.
- [ ] The manifest uses `@android:style/Theme.Material.Light.NoActionBar`.
- [ ] `MainActivity` extends `android.app.Activity`.
- [ ] The UI is created programmatically without layout XML.
- [ ] Rhino runs with `optimizationLevel = -1`.
- [ ] The Rhino context is released in a `finally` block.
- [ ] JavaScript errors are caught and displayed.
- [ ] The expected output is `Rhino 1.9.1`, `Sum: 10`, and `Average: 2.5`.
- [ ] The project builds successfully with `./gradlew assembleDebug`.

## 15. Build Verification

The generated project must pass:

```bash
./gradlew clean assembleDebug
```

A successful build must produce:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 16. Runtime Verification

After installing the APK on an API 26 or newer device or emulator, launching the
app must display:

```text
Rhino 1.9.1
Sum: 10
Average: 2.5
```

No network connection is required.

## 17. Out of Scope

Do not implement:

- WebView-based JavaScript execution.
- Remote script loading.
- JavaScript-to-Android API bindings.
- JavaScript console bridging.
- Persistent script storage.
- A JavaScript editor.
- Background services.
- Internet permission.
- AndroidX or AppCompat unless required by the selected Gradle setup.
- A custom application theme.
- XML layout files.

## 18. Constraints for the Generating LLM

When generating the project:

1. Produce complete file contents, not pseudocode.
2. Use Kotlin, not Java, for `MainActivity`.
3. Use Gradle Kotlin DSL for all Gradle files.
4. Keep the project minimal and directly buildable.
5. Do not omit imports.
6. Do not omit the Rhino context cleanup.
7. Do not change the required SDK versions.
8. Do not change the required Rhino version.
9. Do not replace `implementation(libs.rhino)` with a direct dependency string.
10. Explain any file that must be generated locally rather than committed.

## 19. Definition of Done

The task is complete when:

- All required files exist.
- The project compiles with the specified SDK and Java versions.
- The app launches without crashing.
- The JavaScript executes successfully.
- The expected result appears in the `TextView`.
- The README documents the setup, behavior, and troubleshooting steps.

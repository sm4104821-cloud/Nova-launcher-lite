# NOVA Launcher Lite — Android shell

This repository now contains the first native Android application shell.

## Project layout

- `app/`: Android application module.
- `MainActivity.kt`: native Activity hosting the local launcher UI in Android WebView.
- `app/src/main/assets/index.html`: packaged copy of the launcher interface.
- `settings.gradle.kts`, root and app Gradle files: Android/Kotlin build configuration.

## Build requirements

- Android Studio with Android SDK Platform 35.
- JDK 17.
- Gradle 8.9 or a compatible Gradle version for Android Gradle Plugin 8.7.3.

Open the repository root in Android Studio and allow Gradle sync. A Gradle wrapper is not included yet.

## Current limitations

This is an Android app shell, not a working Minecraft Java launcher. The WebView displays the local UI. It does not yet provision a Java runtime, download Minecraft assets/libraries, install Fabric, import JAR mods into a game instance, authenticate Microsoft/Ely.by, or start the game process.

The Android app uses WebViewAssetLoader so the UI is loaded from packaged app assets under an appassets origin, rather than granting broad file access to the WebView.

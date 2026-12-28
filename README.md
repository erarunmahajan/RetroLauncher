# RetroLauncher

RetroLauncher is a lightweight Android home-screen launcher based on the supplied Java project.

## Features
- Minimalist monochrome retro interface with dark and light themes
- Clock and date on the launcher landing screen
- Hold-to-enter launcher screen (not an Android security lock screen)
- Phone, messaging and camera shortcuts
- App drawer with live search
- Swipe up from Home for apps; swipe down for controls
- Flashlight toggle (requests camera permission when needed)
- Shortcuts to Wi-Fi, Bluetooth, sound, display and Android settings
- Optional notification display after granting Android notification-listener access
- Default home-app settings shortcut

## Build the APK
Requirements: Android Studio or JDK 17 + Android SDK, with Android Gradle Plugin 8.5.2.

1. Open this folder in Android Studio.
2. Allow Gradle sync and install Android SDK 34 if prompted.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

You can also push this project to GitHub and run the included **Build APK** workflow. It uploads the debug APK as a workflow artifact.

## Install and set as launcher
Install the APK, press Home, and choose RetroLauncher. You can also open Launcher Settings > Android Home Settings to change the default home app.

## Permissions and limitations
- Notification access is optional and must be granted manually in Android settings.
- Camera permission is requested only when you enable the flashlight.
- Wi-Fi and Bluetooth controls open Android's system settings; Android restricts third-party apps from silently toggling these radios on modern versions.
- Android's real secure lock screen is still managed by the operating system. The launcher screen's hold-to-enter interaction is a visual launcher entry screen, not device authentication.
- Compatibility depends on device vendor customisations and Android version.

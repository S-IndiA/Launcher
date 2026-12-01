# mini-Launcher

A minimalist, category-first Android launcher designed to eliminate app-drawer clutter.

> **Note:** This is an AI-generated launcher built around the creator's personal workflow and needs.

## Quick Download (Android APK)

1. Go to [**Releases**](https://github.com/S-IndiA/mini-Launcher/releases/latest) (or the latest run under [**Actions**](https://github.com/S-IndiA/mini-Launcher/actions) → `mini-Launcher-APK`).
2. Download **`mini-Launcher.apk`** on your Android phone.
3. Open the downloaded file and allow installation from your browser/files app if prompted.
4. Launch **mini-Launcher** to pick your wallpaper, auto-organize your app categories, and optionally choose your main Home apps.

## Core Philosophy

- **Clean Home Screen:** Displays only your clock/date and up to 20 user-selected main apps (bottom-aligned, left-to-right, alphabetical top-to-bottom), or stays completely empty if skipped.
- **Category-First App Drawer:** Automatically organizes apps into Google-aligned use-case folders (e.g., *Finance & Banking*, *Shopping*, *Communication*, *Maps & Travel*) with unique folder icons, instant search, List/Grid toggle, and swipe-down to close.
- **Wallpaper & Minimal Icon Packs:** Supports your Android device wallpaper, custom gallery images, or pure black, plus **Noir (White on Black)** and **Ivory (Black on White)** minimal icon packs.
- **Gestures & Auto-Updates:** Configurable Home gestures (*Swipe Up*, *Swipe Down*, *Double Tap*, *Swipe Left*, *Swipe Right*) and built-in GitHub Releases auto-update checking in Settings.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Android Gradle Plugin 9.5 / Gradle 9.6
- Min SDK 26 (Android 8.0) · Target SDK 35 (Android 15)

## Building

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## License

Licensed under the [MIT License](LICENSE) — free of charge for both the creator and users to use, modify, and distribute.

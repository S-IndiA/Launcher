# Foldr Launcher

A minimalist, category-first Android launcher designed to eliminate app-drawer clutter.

> **Note:** This is an AI-generated launcher built around the creator's personal workflow and needs.

## Quick Download (Android APK)

1. Go to [**Releases**](https://github.com/S-IndiA/Launcher/releases/latest) (or the latest run under [**Actions**](https://github.com/S-IndiA/Launcher/actions) → `Foldr-Launcher-APK`).
2. Download **`Foldr-Launcher.apk`** on your Android phone.
3. Open the downloaded file and allow installation from your browser/files app if prompted.
4. Launch **Foldr Launcher** to walk through the quick category setup and optionally set it as your default Home app.

## Core Philosophy

- **Minimalist Home Screen:** A quiet clock/date header, optional pinned essentials, and direct access to your folders—no widgets, badges, or visual noise.
- **Category-First App Drawer:** Apps are organized into collapsible use-case folders (e.g., *Banking & Finance*, *Shopping*, *Communication*, *Travel & Maps*) rather than an endless icon grid.
- **Guided Setup:** On first launch, Foldr walks you through customizing your folders and categorizing your installed apps by their core nature, with smart suggestions and one-tap hiding for bloatware.
- **Built-in Settings Access:** Foldr appears in the app drawer itself; tapping it opens the launcher settings menu (including a pure text-only drawer mode, category management, hidden apps, and default-launcher setup).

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

# Cod3uchiha Privacy Display

A software privacy-display utility for Samsung Galaxy S10 (SM-G973U) and other compatible Android devices.

## Features
- Quick Settings tile with enabled/disabled state.
- Long-press the tile to open app settings.
- Automatic activation controls.
- Per-app selection using Android Accessibility Service app-change detection.
- Maximum privacy mode (stronger software overlay/filter settings).

## Important hardware limitation
This app provides software-based screen dimming/filtering and privacy effects. It cannot change the AMOLED panel's physical viewing angle or reproduce Samsung's hardware-level Privacy Display feature.

## Build
Open this project in Android Studio and build the `app` module. GitHub Actions builds a debug APK on pushes and pull requests.

## Permissions and setup
Enable the app's Accessibility Service only if you want automatic per-app activation. Add the Privacy Display tile to Quick Settings manually after installation.

## Device target
Designed initially for the Samsung Galaxy S10 SM-G973U running Android 12. Compatibility with other Android versions/devices is not guaranteed.

## Status
Initial source scaffold. The project has not yet been compiled or device-tested; review and test on-device before relying on it.
